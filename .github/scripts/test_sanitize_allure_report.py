import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


SANITIZER = Path(__file__).with_name("sanitize-allure-report.py")


class SanitizeAllureReportTests(unittest.TestCase):
    def test_removes_attachments_and_private_runner_metadata(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            root = Path(temporary_directory)
            source = root / "report"
            destination = root / "public-report"
            results = source / "data" / "test-results"
            attachments = results / "attachments"
            attachments.mkdir(parents=True)
            (source / "index.html").write_text("<html></html>", encoding="utf-8")
            (attachments / "private.png").write_bytes(b"private")

            result = {
                "labels": [
                    {"name": "host", "value": "developer-host"},
                    {"name": "thread", "value": "developer@example.test-worker"},
                    {
                        "name": "gherkin_uri",
                        "value": "file:///Users/developer/private-workspace/Feature.feature",
                    },
                ],
                "groupedLabels": {
                    "host": ["developer-host"],
                    "thread": ["developer@example.test-worker"],
                },
                "searchLabels": (
                    "tag:gui host:developer-host developer-host "
                    "thread:developer@example.test-worker developer@example.test-worker "
                    "gherkin_uri:file:///Users/developer/private-workspace/Feature.feature"
                ),
                "attachments": [{"name": "private.png"}],
            }
            (results / "result.json").write_text(json.dumps(result), encoding="utf-8")

            subprocess.run(
                [sys.executable, str(SANITIZER), str(source), str(destination)],
                check=True,
                capture_output=True,
                text=True,
            )

            sanitized = json.loads(
                (destination / "data" / "test-results" / "result.json").read_text(encoding="utf-8")
            )
            labels = {label["name"]: label["value"] for label in sanitized["labels"]}
            self.assertEqual(labels["host"], "[REDACTED]")
            self.assertEqual(labels["thread"], "[REDACTED]")
            self.assertEqual(labels["gherkin_uri"], "[REDACTED]")
            self.assertEqual(sanitized["groupedLabels"]["host"], "[REDACTED]")
            self.assertIn("host:[REDACTED]", sanitized["searchLabels"])
            self.assertIn("thread:[REDACTED]", sanitized["searchLabels"])
            self.assertFalse((destination / "data" / "test-results" / "attachments").exists())

            public_content = "\n".join(
                path.read_text(encoding="utf-8", errors="ignore")
                for path in destination.rglob("*")
                if path.is_file()
            )
            self.assertNotIn("developer-host", public_content)
            self.assertNotIn("developer@example.test", public_content)
            self.assertNotIn("private-workspace", public_content)


if __name__ == "__main__":
    unittest.main()
