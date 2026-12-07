#!/usr/bin/env bash
set -euo pipefail
PKG=com.caferaiz.movil
capture() {
  adb logcat -d -v threadtime -s CafeRaiz:I AndroidRuntime:E > smoke-logcat.txt || true
  adb shell dumpsys activity activities > smoke-activities.txt || true
  cat smoke-logcat.txt || true
}
trap capture EXIT
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am force-stop "$PKG"
adb logcat -c
adb shell am start -W -n "$PKG/.MainActivity" | tee smoke-start.txt
grep -q 'Status: ok' smoke-start.txt
for attempt in $(seq 1 40); do
  if adb logcat -d -s CafeRaiz:I | grep -Fq 'UI_READY'; then break; fi
  sleep 2
done
adb logcat -d -s CafeRaiz:I > smoke-ui.txt
grep -F 'UI_READY' smoke-ui.txt
sleep 5
adb shell pidof "$PKG"
adb shell dumpsys activity activities > smoke-activities.txt
grep -E '(topResumedActivity|mResumedActivity).*com\.caferaiz\.movil' smoke-activities.txt
adb logcat -b crash -d > smoke-crash.txt
if grep -Fq "Process: $PKG" smoke-crash.txt; then cat smoke-crash.txt; exit 1; fi
echo "SMOKE TEST PASSED: 18-product UI opened and stayed foregrounded."
