#!/usr/bin/env python3
"""Check or publish the two sibling ViewOwl checkouts on the release workstation."""
import argparse
from pathlib import Path
import subprocess
import sys


def output(*args, cwd):
    return subprocess.check_output(args, cwd=cwd, text=True).strip()


def preflight(repo, name, feature):
    branch = output("git", "branch", "--show-current", cwd=repo)
    if branch not in ("main", feature) or output("git", "status", "--porcelain", cwd=repo):
        sys.exit(f"{name}: check out a clean main or {feature} first.")
    subprocess.run(["git", "merge-base", "--is-ancestor", "main", "HEAD"], cwd=repo, check=True)
    if not (repo / ".github/workflows/release.yml").is_file() or not (repo / "scripts").is_dir():
        sys.exit(f"{name}: the checkout does not contain the first-push changes.")
    sha = output("git", "rev-parse", "HEAD", cwd=repo)
    slug = f"foxtrotdev/{name}"
    url = f"https://github.com/{slug}.git"
    if output("gh", "api", f"repos/{slug}", "--jq", ".permissions.push", cwd=repo) != "true":
        sys.exit(f"{slug}: write access required. Check the active GitHub account.")
    actions = subprocess.run(["gh", "api", f"repos/{slug}/actions/permissions", "--jq", ".enabled"],
                             cwd=repo, capture_output=True, text=True)
    if actions.returncode:
        print(f"{slug}: Actions settings could not be read. Verify them in repository Settings.", file=sys.stderr)
    elif actions.stdout.strip() == "false":
        sys.exit(f"{slug}: enable GitHub Actions before the first push.")
    refs = output(*github_git("ls-remote", "--refs", url), cwd=repo)
    published = refs == f"{sha}\trefs/heads/main"
    if refs and not published:
        sys.exit(f"{slug}: the repository already has different refs. Inspect them before continuing.")
    print(f"{repo}: {branch} {sha} -> {slug}/main", flush=True)
    return repo, url, sha, published


def github_git(*args):
    # Use the same credentials for Git as the permission check above.
    return ["git", "-c", "credential.helper=", "-c",
            "credential.https://github.com.helper=!gh auth git-credential", *args]


def check_workflow_scope(repo):
    response = output("gh", "api", "--include", "user", "--jq", ".login", cwd=repo)
    for line in response.splitlines():
        name, _, value = line.partition(":")
        if name.lower() == "x-oauth-scopes" and value.strip():
            if "workflow" not in {scope.strip() for scope in value.split(",")}:
                sys.exit("This token cannot push workflow files. Run: gh auth refresh -h github.com -s workflow")
            return
    print("GitHub did not report OAuth scopes. Verify workflow write permission for this credential.",
          file=sys.stderr)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mode", choices=["check", "push"], default="check", nargs="?")
    parser.add_argument("--mcp-dir", type=Path, help="Path to the companion MCP checkout")
    args = parser.parse_args()
    app = Path(__file__).resolve().parents[1]
    mcp = args.mcp_dir or app.parent / "my-developer-assistant-mcp"
    if not (mcp / "scripts/build-package.sh").is_file():
        parser.error("Provide the updated MCP checkout with --mcp-dir.")
    targets = [preflight(app, "ViewOwl", "feature/inspector-usability"),
               preflight(mcp, "viewowl-mcp", "feature/optional-capture-screenshot")]
    if any(not target[3] for target in targets):
        check_workflow_scope(app)
    for repo, url, sha, published in targets:
        if published:
            print(f"{url}: already at the expected main.")
            continue
        flags = ["--dry-run"] if args.mode == "check" else []
        # The empty lease only permits creation of main, even if another writer races this command.
        cmd = github_git("push", "--no-follow-tags", "--force-with-lease=refs/heads/main:",
                         *flags, url, f"{sha}:refs/heads/main")
        subprocess.run(cmd, cwd=repo, check=True)
        if args.mode == "push":
            actual = output(*github_git("ls-remote", "--refs", url, "refs/heads/main"), cwd=repo)
            if actual != f"{sha}\trefs/heads/main":
                sys.exit(f"{url}: published main could not be verified.")


if __name__ == "__main__":
    try:
        main()
    except subprocess.CalledProcessError as error:
        sys.exit(f"Failed to verify or publish the checkout (exit {error.returncode}). See the command output above.")
