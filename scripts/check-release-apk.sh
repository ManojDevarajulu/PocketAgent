#!/usr/bin/env bash
# Run on the APK before attaching it to a GitHub release.
# Usage: scripts/check-release-apk.sh <apk>      (needs ANDROID_HOME)
set -euo pipefail
apk="$1"
tools="$(ls -d "${ANDROID_HOME:?set ANDROID_HOME}"/build-tools/* | sort -V | tail -1)"
aapt2="$tools/aapt2"; [ -x "$aapt2" ] || aapt2="$tools/aapt2.exe"
apksigner="$tools/apksigner"; [ -f "$tools/apksigner.bat" ] && apksigner="$tools/apksigner.bat"

badging="$("$aapt2" dump badging "$apk")"
if grep -qE "^(application-debuggable|testOnly=)" <<<"$badging"; then
  echo "error: $apk is debuggable or test-only. Build it with: ./gradlew :app:assembleRelease" >&2
  exit 1
fi
if ! certs="$("$apksigner" verify --print-certs "$apk" 2>/dev/null)"; then
  echo "error: $apk is not signed. See docs/RELEASING.md." >&2
  exit 1
fi
if grep -q "CN=Android Debug" <<<"$certs"; then
  echo "error: $apk is signed with Android's debug key." >&2
  exit 1
fi
head -1 <<<"$badging"
grep "certificate SHA-256" <<<"$certs"
sha256sum "$apk"
