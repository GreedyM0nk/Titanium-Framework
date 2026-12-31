import argparse
import json
import os
from collections import Counter, defaultdict
from pathlib import Path
from urllib.parse import urlsplit


FAILURE_STATUSES = {"ambiguous", "error", "failed", "pending", "undefined", "unknown"}
SCENARIO_TYPES = {"scenario", "scenario_outline"}


def load_features(results_path):
    path = Path(results_path)
    if not path.is_file():
        return [], "Cucumber results were not produced; the scenarios may not have started."

    try:
        with path.open(encoding="utf-8") as results_file:
            features = json.load(results_file)
    except (OSError, json.JSONDecodeError):
        return [], "Cucumber results could not be read."

    if not isinstance(features, list):
        return [], "Cucumber results have an unexpected format."
    return features, None


def _items(value):
    return value if isinstance(value, list) else []


def _status(item):
    result = item.get("result") if isinstance(item, dict) else None
    status = result.get("status") if isinstance(result, dict) else None
    return status.lower() if isinstance(status, str) else "unknown"


def _scenario_status(element):
    statuses = []
    for step in _items(element.get("steps")):
        statuses.append(_status(step))
    for hook in _items(element.get("before")) + _items(element.get("after")):
        statuses.append(_status(hook))

    if not statuses or any(status in FAILURE_STATUSES for status in statuses):
        return "failed"
    if any(status not in {"passed", "skipped"} for status in statuses):
        return "failed"
    if "skipped" in statuses:
        return "skipped"
    return "passed"


def collect_scenarios(features):
    scenarios = []
    for feature in features:
        if not isinstance(feature, dict):
            continue
        module = feature.get("name") or feature.get("uri") or "Unspecified feature"
        for element in _items(feature.get("elements")):
            if not isinstance(element, dict) or element.get("type") not in SCENARIO_TYPES:
                continue
            scenarios.append(
                {
                    "module": module,
                    "name": element.get("name") or "Unnamed scenario",
                    "status": _scenario_status(element),
                }
            )
    return scenarios


def _safe_site_url(value):
    if not value:
        return "Not configured"
    try:
        parsed = urlsplit(value)
        if parsed.scheme and parsed.hostname:
            host = parsed.hostname
            if parsed.port:
                host = f"{host}:{parsed.port}"
            return f"{parsed.scheme}://{host}"
    except ValueError:
        pass
    return "Configured (details omitted)"


def _markdown_cell(value):
    return str(value).replace("|", "\\|").replace("\r", " ").replace("\n", " ")


def _pass_percentage(passed, failed):
    executed = passed + failed
    if executed == 0:
        return "N/A"
    return f"{passed / executed * 100:.1f}%"


def render_summary(
    scenarios,
    result_note=None,
    job_status="unknown",
    test_step_status="unknown",
    browser="unknown",
    site_url="",
    headless="unknown",
    java_version="unknown",
    run_url="",
):
    totals = Counter(scenario["status"] for scenario in scenarios)
    passed = totals["passed"]
    failed = totals["failed"]
    skipped = totals["skipped"]
    modules = defaultdict(Counter)
    for scenario in scenarios:
        modules[scenario["module"]][scenario["status"]] += 1

    lines = [
        "# Smoke test report",
        "",
        f"**Run status:** {_markdown_cell(job_status)}  ",
        f"**SecureBank test step:** {_markdown_cell(test_step_status)}",
        "",
        "## Run configuration",
        "",
        "| Setting | Value |",
        "| --- | --- |",
        f"| Browser | {_markdown_cell(browser)} |",
        f"| Target | {_markdown_cell(_safe_site_url(site_url))} |",
        f"| Headless | {_markdown_cell(headless)} |",
        f"| Java | {_markdown_cell(java_version)} |",
        "",
        "## Results",
        "",
        "| Scenarios | Passed | Failed | Skipped | Pass percentage |",
        "| ---: | ---: | ---: | ---: | ---: |",
        f"| {len(scenarios)} | {passed} | {failed} | {skipped} | {_pass_percentage(passed, failed)} |",
        "",
        "Pass percentage is `passed / (passed + failed)`; skipped scenarios are reported separately.",
        "",
        "## Feature / module breakdown",
        "",
        "| Feature / module | Scenarios | Passed | Failed | Skipped | Pass percentage |",
        "| --- | ---: | ---: | ---: | ---: | ---: |",
    ]

    if modules:
        for module, counts in sorted(modules.items()):
            module_passed = counts["passed"]
            module_failed = counts["failed"]
            module_skipped = counts["skipped"]
            lines.append(
                f"| {_markdown_cell(module)} | {sum(counts.values())} | {module_passed} | "
                f"{module_failed} | {module_skipped} | {_pass_percentage(module_passed, module_failed)} |"
            )
    else:
        lines.append("| No scenarios reported | 0 | 0 | 0 | 0 | N/A |")

    lines.extend(["", "## Scenario details", "", "| Feature / module | Scenario | Status |", "| --- | --- | --- |"])
    if scenarios:
        for scenario in scenarios:
            lines.append(
                f"| {_markdown_cell(scenario['module'])} | {_markdown_cell(scenario['name'])} | "
                f"{_markdown_cell(scenario['status'])} |"
            )
    else:
        lines.append("| - | No scenarios reported | Not run |")

    if result_note:
        lines.extend(["", f"> {result_note}"])
    if run_url:
        lines.extend(["", f"[Open this workflow run]({run_url})"])
    lines.extend(["", "Account names and passwords are intentionally excluded from this summary."])
    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser(description="Write a concise Cucumber summary to GitHub Actions.")
    parser.add_argument("--results", default="target/cucumber-report/cucumber.json")
    args = parser.parse_args()

    features, note = load_features(args.results)
    summary = render_summary(
        collect_scenarios(features),
        result_note=note,
        job_status=os.environ.get("JOB_STATUS", "unknown"),
        test_step_status=os.environ.get("TEST_STEP_STATUS", "unknown"),
        browser=os.environ.get("BROWSER", "unknown"),
        site_url=os.environ.get("SITE_URL", ""),
        headless=os.environ.get("HEADLESS", "unknown"),
        java_version=os.environ.get("JAVA_VERSION", "unknown"),
        run_url=os.environ.get("RUN_URL", ""),
    )

    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with Path(summary_path).open("a", encoding="utf-8") as summary_file:
            summary_file.write(summary)
    else:
        print(summary, end="")


if __name__ == "__main__":
    main()
