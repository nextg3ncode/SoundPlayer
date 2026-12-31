#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle 8.9 is required. Open this folder in Android Studio or install Gradle 8.9." >&2
  exit 1
fi
gradle --version
# Android SDK Platform 35 and Build Tools must already be installed.
gradle assembleDebug
printf '\nAPK: %s\n' "$PWD/app/build/outputs/apk/debug/app-debug.apk"
