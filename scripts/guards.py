#!/usr/bin/env python3
"""Guards that run before code leaves the workstation.

language  tracked text files must be in English
commits   the commits that would be pushed must look intentional, not spam
tests     the project gate (JVM tests, Detekt, Android Lint) must pass
all       language + commits + tests, used by the pre-push hook
"""
import argparse
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

POLISH_DIACRITICS = re.compile("[ąćęłńóśźżĄĆĘŁŃÓŚŹŻ]")
POLISH_WORDS = re.compile(
    r"\b(jest|oraz|przez|dla|może|musi|będzie|które|który|także|tylko|jeszcze|więc|jeśli|albo)\b",
    re.IGNORECASE,
)
TEXT_SUFFIXES = {
    ".kt", ".kts", ".md", ".xml", ".yml", ".yaml", ".py", ".sh",
    ".gradle", ".properties", ".toml", ".json", ".txt", ".cfg",
}
LANG_ALLOWLIST = {"scripts/guards.py", "scripts/test_guards.py"}

SECRET_PATTERNS = [
    ("private key", re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----")),
    ("GitHub token", re.compile(r"\bgh[pousr]_[A-Za-z0-9]{30,}")),
    ("AWS access key", re.compile(r"\bAKIA[0-9A-Z]{16}\b")),
    ("Google API key", re.compile(r"\bAIza[0-9A-Za-z_\-]{35}\b")),
    ("Slack token", re.compile(r"\bxox[baprs]-[0-9A-Za-z-]{10,}")),
    ("Stripe live key", re.compile(r"\bsk_live_[0-9A-Za-z]{20,}")),
    (
        "assigned secret",
        re.compile(r"(?i)\b(api[_-]?key|secret|password|passwd|token)\b\s*[:=]\s*['\"][^'\"\s]{8,}['\"]"),
    ),
]
FORBIDDEN_PATHS = re.compile(
    r"(?i)(\.jks$|\.keystore$|\.p12$|\.pem$|\.key$|(^|/)\.env(\.|$)|(^|/)credentials|id_rsa|(^|/)local\.properties$)",
)

JUNK_SUBJECT = re.compile(
    r"(?i)^(wip|fixup!|squash!|tmp|temp)\b|\b(wip|fixup|squash|tmp|temp|hack|typo)\b",
)
MAX_COMMITS = 5
MAX_FILES_PER_COMMIT = 20


def git(*arguments):
    return subprocess.run(
        ["git", *arguments], cwd=ROOT, capture_output=True, text=True, check=False,
    )


def polish_hits(text):
    """Return the first Polish-looking fragment per line, if any."""
    hits = []
    for number, line in enumerate(text.splitlines(), start=1):
        match = POLISH_DIACRITICS.search(line) or POLISH_WORDS.search(line)
        if match:
            hits.append((number, match.group(0)))
    return hits


def language_guard(verbose=True):
    files = git("ls-files", "-z").stdout.split("\0")
    problems = []
    for name in filter(None, files):
        if name in LANG_ALLOWLIST or Path(name).suffix.lower() not in TEXT_SUFFIXES:
            continue
        try:
            text = (ROOT / name).read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        for number, word in polish_hits(text):
            problems.append(f"{name}:{number}: {word}")
    if verbose:
        for problem in problems:
            print(f"  {problem}")
        print(f"language: {'FAIL' if problems else 'OK'} ({len(problems)} Polish lines)")
    return not problems


def classify_commits(commits):
    """Return (blocking, warnings) for a list of (subject, changed_files)."""
    blocking = []
    warnings = []
    seen = {}
    for subject, files in commits:
        if JUNK_SUBJECT.search(subject):
            blocking.append(f"work-in-progress subject: {subject}")
        seen[subject] = seen.get(subject, 0) + 1
        if files > MAX_FILES_PER_COMMIT:
            warnings.append(f"{files} files in one commit: {subject}")
    for subject, count in seen.items():
        if count > 1:
            blocking.append(f"{count} commits share the subject: {subject}")
    if len(commits) > MAX_COMMITS:
        warnings.append(f"{len(commits)} commits to publish; consider squashing related ones")
    return blocking, warnings


def secrets_in_text(text):
    """Return (line number, rule name) for every secret-looking line."""
    hits = []
    for number, line in enumerate(text.splitlines(), start=1):
        for label, pattern in SECRET_PATTERNS:
            if pattern.search(line):
                hits.append((number, label))
                break
    return hits


def is_forbidden_path(path):
    return bool(FORBIDDEN_PATHS.search(path))


def added_secret_hits(base):
    """Scan the added lines of every commit that would be published."""
    revision = f"{base}..HEAD" if base else "HEAD"
    shas = git("rev-list", revision).stdout.split()
    hits = []
    for sha in shas:
        diff = git("show", "--unified=0", "--format=", sha).stdout
        path = None
        for line in diff.splitlines():
            if line.startswith("+++ b/"):
                path = line[6:]
            elif line.startswith("+++ "):
                path = None
            elif path and line.startswith("+") and not line.startswith("+++"):
                if path in LANG_ALLOWLIST:
                    continue
                for _, label in secrets_in_text(line[1:]):
                    hits.append((path, sha[:7], label))
    return hits


def secrets_guard(verbose=True):
    base = "origin/main"
    if git("rev-parse", "--verify", base).returncode != 0:
        base = ""
    problems = []
    for name in filter(None, git("ls-files", "-z").stdout.split("\0")):
        if is_forbidden_path(name):
            problems.append(f"{name}: forbidden file type")
    for name, sha, label in added_secret_hits(base):
        problems.append(f"{name} ({sha}): possible {label}")
    if verbose:
        for problem in problems:
            print(f"  {problem}")
        print(f"secrets: {'FAIL' if problems else 'OK'} ({len(problems)} findings)")
    return not problems


def commits_to_publish():
    base = "origin/main"
    if git("rev-parse", "--verify", base).returncode != 0:
        base = "main"
    output = git("log", "--format=%H%x1f%s", f"{base}..HEAD").stdout.strip()
    commits = []
    for line in filter(None, output.splitlines()):
        sha, subject = line.split("\x1f", 1)
        changed = git("show", "--numstat", "--format=", sha).stdout.strip().splitlines()
        commits.append((subject, len(changed)))
    return base, commits


def commit_guard(verbose=True):
    base, commits = commits_to_publish()
    if not commits:
        if verbose:
            print(f"commits: nothing to publish ({base}..HEAD is empty)")
        return True
    blocking, warnings = classify_commits(commits)
    if verbose:
        print(f"commits: {len(commits)} on top of {base}")
        for subject, files in commits:
            print(f"  {files:>3} files  {subject}")
        for warning in warnings:
            print(f"  WARN {warning}")
        for problem in blocking:
            print(f"  FAIL {problem}")
        print(f"commits: {'FAIL' if blocking else 'OK'}")
    return not blocking


def tests_guard(verbose=True):
    print("tests: running ./gradlew check :app:lintRelease", flush=True)
    result = subprocess.run(
        ["./gradlew", "--no-daemon", "check", ":app:lintRelease"],
        cwd=ROOT, capture_output=True, text=True, check=False,
    )
    if result.returncode != 0:
        tail = "\n".join(result.stdout.splitlines()[-20:])
        print(tail)
        print("tests: FAIL")
        return False
    if verbose:
        print("tests: OK")
    return True


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "stage", choices=["language", "secrets", "commits", "tests", "all"], default="all", nargs="?",
    )
    args = parser.parse_args()
    guards = {
        "language": language_guard,
        "secrets": secrets_guard,
        "commits": commit_guard,
        "tests": tests_guard,
    }
    if args.stage == "all":
        results = [guard() for guard in guards.values()]
    else:
        results = [guards[args.stage]()]
    if not all(results):
        sys.exit("guards: FAILED, push blocked")
    print("guards: everything green")


if __name__ == "__main__":
    main()
