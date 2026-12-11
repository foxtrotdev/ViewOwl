#!/usr/bin/env bash
set -euo pipefail

serial=${1:?Pass the serial of a dedicated ViewOwl phone emulator.}
evidence=${2:?Pass an evidence directory.}
package=${3:-eu.mokrzycki.viewowl.debug}
[[ $serial == emulator-* ]]
mkdir -p "$evidence"

device() { adb -s "$serial" "$@"; }
dump() {
    device shell uiautomator dump /sdcard/viewowl-ui.xml >/dev/null
    device exec-out cat /sdcard/viewowl-ui.xml >"$evidence/$1.xml"
}
check_switch() {
    dump "$1"
    local actual
    actual=$(xmllint --xpath 'string(//*[@checkable="true"]/@checked)' "$evidence/$1.xml")
    if [[ $actual != "$2" ]]; then
        printf 'Floating lens switch after %s: expected %s, got %s\n' "$1" "$2" "$actual" >&2
        return 1
    fi
}

device shell wm user-rotation lock 0
device shell am start -W -n "$package/eu.mokrzycki.viewowl.MainActivity"
check_switch before-hide true
device shell am start -W -a android.settings.SETTINGS
device exec-out screencap -p >"$evidence/lens-visible.png"

# The Pixel 8 dock starts at (16 dp, 28% of the display height). Touch its close button.
device shell input tap 231 730
device exec-out screencap -p >"$evidence/lens-hidden.png"
device shell am start -W -n "$package/eu.mokrzycki.viewowl.MainActivity"
check_switch after-hide false

bounds=$(xmllint --xpath 'string(//*[@checkable="true"]/@bounds)' "$evidence/after-hide.xml")
read -r left top right bottom <<<"$(tr -cs '0-9' ' ' <<<"$bounds" | xargs)"
device shell input tap "$(((left + right) / 2))" "$(((top + bottom) / 2))"
check_switch after-restore true
device shell am start -W -a android.settings.SETTINGS
device exec-out screencap -p >"$evidence/lens-restored.png"
printf 'PASS: hide from the floating lens, restore from ViewOwl\n'
