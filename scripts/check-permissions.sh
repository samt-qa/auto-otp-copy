#!/usr/bin/env bash
# Fails if the APK declares a permission this app must never have (spec §1, §7).
set -euo pipefail

APK="${1:?usage: check-permissions.sh path/to/app.apk}"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)

PERMS=$("$BT/aapt2" dump permissions "$APK")
echo "$PERMS"

FORBIDDEN="android.permission.INTERNET android.permission.READ_SMS android.permission.BIND_ACCESSIBILITY_SERVICE android.permission.QUERY_ALL_PACKAGES"
for p in $FORBIDDEN; do
  if grep -q "name='$p'" <<<"$PERMS"; then
    echo "::error::Forbidden permission found: $p"
    exit 1
  fi
done
echo "OK: no forbidden permissions."
