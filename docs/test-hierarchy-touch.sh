#!/usr/bin/env bash
set -euo pipefail

serial=${1:?Pass the serial of the dedicated ViewOwl phone emulator.}
evidence=${2:?Pass an evidence directory.}
[[ $serial == emulator-* ]]
mkdir -p "$evidence"

device() { adb -s "$serial" "$@"; }
dump() {
    device shell uiautomator dump /sdcard/viewowl-ui.xml >/dev/null
    device exec-out cat /sdcard/viewowl-ui.xml >"$evidence/$1.xml"
}
value() { xmllint --xpath "string($2)" "$evidence/$1.xml"; }
bounds() { tr -cs '0-9' ' ' <<<"$1" | xargs; }
tap() {
    local left top right bottom
    read -r left top right bottom <<<"$(bounds "$1")"
    device shell input tap "$(((left + right) / 2))" "$(((top + bottom) / 2))"
}
rows() {
    local count
    count=$(value "$1" '(//*[contains(@text," rows")])[1]/@text')
    printf '%s\n' "${count%% *}"
}

# On the Pixel 8, select Mobile network security in the Settings preview first.
device shell am start -W -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.MainActivity >/dev/null
device shell am broadcast --receiver-foreground -a eu.mokrzycki.viewowl.DEBUG_OPEN_REPORT \
    -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.DebugReceiver >/dev/null
dump report
tap "$(value report '(//*[translate(@text,"abcdefghijklmnopqrstuvwxyz","ABCDEFGHIJKLMNOPQRSTUVWXYZ")="HIERARCHY"])[1]/@bounds')"
dump open

collapse=$(value open '(//*[starts-with(@content-desc,"Collapse ")])[1]/@bounds')
if [[ -z $collapse ]]; then
    printf 'FAIL: expected a separately labelled collapse button\n' >&2
    exit 1
fi
[[ -n $(value open '(//*[@text="Mobile network security"])[1]/@bounds') ]]
density=$(device shell wm density | awk 'END {print $NF}')
read -r left top right bottom <<<"$(bounds "$collapse")"
[[ $(((right - left) * 160)) -ge $((48 * density)) ]]
[[ $(((bottom - top) * 160)) -ge $((48 * density)) ]]

tap "$collapse"
dump collapsed
[[ $(rows collapsed) -lt $(rows open) ]]
expand=$(value collapsed '(//*[starts-with(@content-desc,"Expand ")])[1]/@bounds')
[[ -n $expand ]]
read -r left top right bottom <<<"$(bounds "$expand")"
device shell input tap "$((right + 52))" "$(((top + bottom) / 2))"
dump selected
[[ $(rows selected) -eq $(rows collapsed) ]]
expand=$(value selected '(//*[starts-with(@content-desc,"Expand ")])[1]/@bounds')
tap "$expand"
dump expanded
[[ $(rows expanded) -gt $(rows selected) ]]
printf 'PASS: 48 dp branch control, collapse, row selection and re-expand\n'
