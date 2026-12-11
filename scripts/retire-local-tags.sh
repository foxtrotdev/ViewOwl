#!/bin/sh
# Retire only the known pre-GitHub annotated tags. Keep their original objects locally.
set -eu
app_dir=$(cd "$(dirname "$0")/.." && pwd)
mcp_dir=${1:-"$app_dir/../my-developer-assistant-mcp"}

retire() (
    cd "$1"
    while read -r name expected; do
        ref="refs/tags/$name"
        actual=$(git rev-parse --verify --quiet "$ref") || continue
        if [ "$actual" != "$expected" ]; then
            echo "Keeping $ref: object differs from the pre-GitHub tag." >&2
            continue
        fi
        backup="refs/archive/pre-github-tags/$name"
        if saved=$(git rev-parse --verify --quiet "$backup"); then
            [ "$saved" = "$expected" ] || exit 1
            printf 'verify %s %s\n' "$backup" "$expected"
        else
            printf 'create %s %s\n' "$backup" "$expected"
        fi
        printf 'delete %s %s\n' "$ref" "$expected"
    done > "$transactions"
    git update-ref --stdin < "$transactions"
)

transactions=$(mktemp)
trap 'rm -f "$transactions"' EXIT
retire "$app_dir" <<'TAGS'
v0.1.0-mvp db2c91640333f8c90d78ecc83d221303c0ce7ff7
v0.2.0-overlay fcfb5147e90610110e0ebd0e642337b0e5b9ea2b
v0.2.1-s21 582a8ec0157167bf5c8b9d9ba5b9782c5c07af82
v1.0.0 f54dc1c99ff17b72e90b2c53394d48d4979906d0
v1.1.0 2e15ab7facad6e584d6c669e9f1cb834c06d003d
v1.2.0 f77a45dfbbeec4582b01239a2e99fdf92bceeed0
v1.3.0 f26610eba2b89b8f35da39285fea777325090a30
v1.4.0 39f22fdafb81e864150b3f9d15e329ceecf9a542
TAGS
retire "$mcp_dir" <<'TAGS'
v0.1.0 07bdbeac3dda3bfb3d467f80d8b01f0fa622b117
v0.2.0 43e51648fd1cc8d05823093aa9150d7ef97200dc
v0.3.0 ca14f937b015e34ae038dca5c5b0a2b654264834
TAGS
