"""Contracts for Robolectric's test-only artifact download reliability."""

import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORKFLOWS = ROOT / ".github/workflows"
MIRROR = "https://maven-central.storage-download.googleapis.com/maven2/"
CACHE_KEY_INPUTS = "hashFiles('app-android/build.gradle.kts', 'app-android/src/test/**/*.kt')"


def job_text(workflow: str, job: str) -> str:
    match = re.search(
        rf"(?ms)^  {re.escape(job)}:\n(.*?)(?=^  [A-Za-z_][\w-]*:\n|\Z)",
        workflow,
    )
    if match is None:
        raise AssertionError(f"missing job {job}")
    return match.group(1)


class RobolectricCiTest(unittest.TestCase):
    def test_android_test_jvms_use_the_maven_central_mirror(self):
        gradle = (ROOT / "app-android/build.gradle.kts").read_text()
        self.assertIn("tasks.withType<Test>().configureEach", gradle)
        self.assertRegex(
            gradle,
            r"systemProperty\(\s*\"robolectric\.dependency\.repo\.url\"",
        )
        self.assertIn(MIRROR, gradle)

    def test_android_build_jobs_cache_robolectric_artifacts(self):
        jobs = {
            "ci.yml": "build-and-test",
            "build-apk.yml": "build",
            "beta-release.yml": "apk",
        }
        for filename, job in jobs.items():
            with self.subTest(workflow=filename, job=job):
                text = job_text((WORKFLOWS / filename).read_text(), job)
                self.assertIn("uses: actions/cache@v6", text)
                self.assertIn("path: ~/.m2/repository/org/robolectric", text)
                self.assertIn(CACHE_KEY_INPUTS, text)
                self.assertIn("${{ runner.os }}-robolectric-", text)

    def test_extraction_health_keeps_non_pass_verdicts_non_zero(self):
        workflow = (WORKFLOWS / "extraction-health.yml").read_text()
        final_gate = workflow.split(
            "- name: Keep the check non-zero when live health is unverified", 1
        )[1]
        self.assertIn("ENVIRONMENT_BLOCKED)", final_gate)
        self.assertIn("UNAVAILABLE)", final_gate)
        self.assertIn("exit 2", final_gate)
        self.assertIn("exit 3", final_gate)
        self.assertIn("exit 1", final_gate)


if __name__ == "__main__":
    unittest.main()
