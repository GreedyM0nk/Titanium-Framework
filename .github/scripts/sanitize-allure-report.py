import json
import re
import shutil
import sys
from pathlib import Path


SENSITIVE_KEY = re.compile(
    r"password|passwd|secret|token|authorization|cookie|email|phone|address|"
    r"username|login|request|response|payload|body|query|host|thread|gherkin_uri",
    re.IGNORECASE,
)
EMAIL = re.compile(r"\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}\b", re.IGNORECASE)
URL = re.compile(r"https?://[^\s\"'<>]+", re.IGNORECASE)
FILE_URL = re.compile(r"\bfile:\S+", re.IGNORECASE)
RUNNER_LABEL = re.compile(r"\b(host|thread):(\S+)(?:\s+\2)?", re.IGNORECASE)
BEARER = re.compile(r"\bBearer\s+\S+", re.IGNORECASE)
INLINE_SECRET = re.compile(
    r"\b(password|passwd|secret|token|authorization|cookie)\b(?:\s*[:=]\s*|\s+)"
    r"(?:\"[^\"]*\"|'[^']*'|[^\s,;]+)",
    re.IGNORECASE,
)
TEXT_EXTENSIONS = {".csv", ".html", ".json", ".txt", ".xml"}


def sanitize_text(value):
    value = RUNNER_LABEL.sub(lambda match: f"{match.group(1)}:[REDACTED]", value)
    value = BEARER.sub("Bearer [REDACTED]", value)
    value = INLINE_SECRET.sub(lambda match: f"{match.group(1)}=[REDACTED]", value)
    value = EMAIL.sub("[REDACTED_EMAIL]", value)
    value = URL.sub("[REDACTED_URL]", value)
    return FILE_URL.sub("[REDACTED_FILE_URL]", value)


def sanitize_json(value):
    if isinstance(value, dict):
        label_name = value.get("name")
        redact_label_value = isinstance(label_name, str) and label_name.lower() in {
            "host",
            "thread",
            "gherkin_uri",
        }
        sanitized = {}
        for key, item in value.items():
            if key.lower() == "attachments":
                continue
            if redact_label_value and key.lower() == "value":
                sanitized[key] = "[REDACTED]"
            else:
                sanitized[key] = "[REDACTED]" if SENSITIVE_KEY.search(key) else sanitize_json(item)
        return sanitized
    if isinstance(value, list):
        return [sanitize_json(item) for item in value]
    if isinstance(value, str):
        return sanitize_text(value)
    return value


def sanitize_report(source, destination):
    source = Path(source).resolve()
    destination = Path(destination).resolve()
    if not (source / "index.html").is_file():
        raise ValueError(f"Allure report index not found in {source}")
    if (destination.exists() or destination == source
            or source in destination.parents or destination in source.parents):
        raise ValueError(f"Destination must be a new directory outside the source report: {destination}")

    for path in source.rglob("*"):
        relative = path.relative_to(source)
        if path.is_symlink():
            raise ValueError(f"Symbolic links are not allowed in an Allure report: {path}")
        if "attachments" in (part.lower() for part in relative.parts):
            continue
        target = destination / relative
        if path.is_dir():
            target.mkdir(parents=True, exist_ok=True)
            continue
        target.parent.mkdir(parents=True, exist_ok=True)

        if path.suffix.lower() == ".json":
            with path.open(encoding="utf-8") as file:
                content = sanitize_json(json.load(file))
            target.write_text(json.dumps(content, ensure_ascii=False), encoding="utf-8")
        elif path.suffix.lower() in TEXT_EXTENSIONS:
            target.write_text(sanitize_text(path.read_text(encoding="utf-8")), encoding="utf-8")
        else:
            shutil.copyfile(path, target)


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("Usage: sanitize-allure-report.py <allure-report-dir> <public-report-dir>")
    try:
        sanitize_report(sys.argv[1], sys.argv[2])
    except (OSError, ValueError, json.JSONDecodeError) as error:
        raise SystemExit(f"Could not sanitize Allure report: {error}") from error
