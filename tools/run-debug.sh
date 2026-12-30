#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# By default, target one running emulator. Never uninstall or clear app data.
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ $# -gt 1 || ${1:-} == -* ]]; then
    echo "Usage: $0 [device-serial]  (default: one running emulator)" >&2
    exit 2
fi

adb_bin=adb
if ! command -v adb >/dev/null; then
    adb_bin="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}/platform-tools/adb"
fi

serial=${1:-}
if [[ -z $serial ]]; then
    if ! serial=$("$adb_bin" -e get-serialno) || [[ $serial != emulator-* ]]; then
        echo "Start one emulator or specify a serial from adb devices." >&2
        exit 1
    fi
fi
device=("$adb_bin" -s "$serial")
[[ $("${device[@]}" get-state) == device ]] || {
    echo "Device $serial is unavailable or unauthorized." >&2
    exit 1
}

echo "Building 4Sunflower Dev for $serial"
./gradlew :app:assembleDebug
"${device[@]}" install -r app/build/outputs/apk/debug/app-debug.apk
"${device[@]}" shell am start -W -n dev.pr1tea.foursunflower.debug/dev.pr1tea.foursunflower.MainActivity
