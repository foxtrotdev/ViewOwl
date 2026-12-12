#!/usr/bin/env python3
"""Unit tests for the pre-push guard heuristics."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import guards  # noqa: E402


class PolishDetectionTest(unittest.TestCase):
    def test_flags_diacritics_and_common_words(self):
        hits = guards.polish_hits("Sprawdź czy to działa\noraz test")
        self.assertEqual([(1, "ź"), (2, "oraz")], hits)

    def test_accepts_english_text(self):
        self.assertEqual([], guards.polish_hits("Measure draws lines between edges"))


class SecretsTest(unittest.TestCase):
    def test_detects_tokens_and_private_keys(self):
        token = "ghp_" + "A" * 36
        self.assertEqual([(1, "GitHub token")], guards.secrets_in_text(f'token = "{token}"'))
        self.assertEqual([(2, "private key")], guards.secrets_in_text("x\n-----BEGIN RSA PRIVATE KEY-----"))

    def test_ignores_prose_about_secrets(self):
        self.assertEqual([], guards.secrets_in_text("The token is stored in the keystore setting"))

    def test_flags_private_files(self):
        for path in ("keystore/release.jks", "release.keystore", ".env.local", "config/credentials.json"):
            self.assertTrue(guards.is_forbidden_path(path), path)
        for path in ("docs/release.md", "app/src/main/AndroidManifest.xml", "core/model/Key.kt"):
            self.assertFalse(guards.is_forbidden_path(path), path)


class CommitClassificationTest(unittest.TestCase):
    def test_junk_subjects_block(self):
        blocking, _ = guards.classify_commits([("WIP measure", 2), ("fixup! measure", 1)])
        self.assertEqual(2, len(blocking))

    def test_duplicate_subjects_block(self):
        blocking, _ = guards.classify_commits([("fix: border", 1), ("fix: border", 1)])
        self.assertTrue(any("share the subject" in item for item in blocking))

    def test_many_commits_only_warns(self):
        commits = [(f"feat: part {index}", 1) for index in range(6)]
        blocking, warnings = guards.classify_commits(commits)
        self.assertEqual([], blocking)
        self.assertTrue(any("consider squashing" in item for item in warnings))

    def test_large_commit_only_warns(self):
        blocking, warnings = guards.classify_commits([("feat: everything", 25)])
        self.assertEqual([], blocking)
        self.assertTrue(any("25 files" in item for item in warnings))

    def test_clean_history_passes(self):
        blocking, warnings = guards.classify_commits([("feat: measure lines", 4), ("fix: locale", 2)])
        self.assertEqual([], blocking)
        self.assertEqual([], warnings)


if __name__ == "__main__":
    unittest.main()
