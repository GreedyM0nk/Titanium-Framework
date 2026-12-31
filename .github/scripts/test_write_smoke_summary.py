import sys
import tempfile
import unittest
from pathlib import Path


sys.path.insert(0, str(Path(__file__).parent))

from write_smoke_summary import collect_scenarios, load_features, render_summary


def scenario(name, statuses, scenario_type="scenario", hooks=None):
    return {
        "name": name,
        "type": scenario_type,
        "steps": [{"result": {"status": status}} for status in statuses],
        "before": hooks or [],
    }


class SmokeSummaryTests(unittest.TestCase):
    def test_summary_counts_scenarios_by_feature_and_excludes_skipped_from_pass_rate(self):
        features = [
            {
                "name": "SecureBank authentication",
                "elements": [
                    scenario("Dashboard sign-in", ["passed", "passed"]),
                    scenario("Locked account", ["failed", "skipped"]),
                    scenario("Unstarted scenario", ["skipped"]),
                    {"name": "Common background", "type": "background", "steps": []},
                ],
            }
        ]
        scenarios = collect_scenarios(features)

        summary = render_summary(
            scenarios,
            job_status="failure",
            test_step_status="failure",
            browser="firefox",
            site_url="https://qaplayground.com?unused=private",
            headless="true",
            java_version="25",
        )

        self.assertIn("| 3 | 1 | 1 | 1 | 50.0% |", summary)
        self.assertIn("| SecureBank authentication | 3 | 1 | 1 | 1 | 50.0% |", summary)
        self.assertIn("| Dashboard sign-in | passed |", summary)
        self.assertIn("| Locked account | failed |", summary)
        self.assertIn("| Unstarted scenario | skipped |", summary)
        self.assertIn("| Browser | firefox |", summary)
        self.assertIn("| Target | https://qaplayground.com |", summary)
        self.assertNotIn("unused=private", summary)
        self.assertNotIn("bank_sauce", summary)

    def test_failed_setup_hook_marks_scenario_failed(self):
        feature = {
            "name": "Browser setup",
            "elements": [
                scenario("Browser startup", ["skipped"], hooks=[{"result": {"status": "failed"}}])
            ],
        }

        self.assertEqual(collect_scenarios([feature])[0]["status"], "failed")

    def test_incomplete_cucumber_data_is_reported_as_failed(self):
        feature = {
            "name": "Incomplete results",
            "elements": [
                {"name": "Malformed scenario", "type": "scenario", "steps": None, "before": None}
            ],
        }

        self.assertEqual(collect_scenarios([feature])[0]["status"], "failed")

    def test_missing_results_produce_an_explicit_not_run_summary(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            features, note = load_features(Path(temporary_directory) / "missing.json")

        summary = render_summary(collect_scenarios(features), result_note=note)

        self.assertIn("Cucumber results were not produced", summary)
        self.assertIn("| 0 | 0 | 0 | 0 | N/A |", summary)
        self.assertIn("No scenarios reported | Not run", summary)


if __name__ == "__main__":
    unittest.main()
