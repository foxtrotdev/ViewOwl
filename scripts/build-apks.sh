#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

./gradlew --no-daemon check :app:lintRelease :app:assembleDebug :app:assembleRelease

apk_dir=app/build/outputs/apk
release_apk="$apk_dir/release/app-release-unsigned.apk"
if [ -n "${VIEWOWL_KEYSTORE_PATH:-}" ]; then
    release_apk="$apk_dir/release/app-release.apk"
fi
shasum -a 256 "$apk_dir/debug/app-debug.apk" "$release_apk"
