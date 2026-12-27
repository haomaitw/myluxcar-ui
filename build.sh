#!/bin/bash
# 只檢查能否編譯，不產生安裝檔。
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?請設定 ANDROID_JAR，例如 platforms/android-35/android.jar}"
rm -rf out; mkdir -p out
javac -encoding UTF-8 -source 11 -target 11 -Xlint:-options -cp "$ANDROID_JAR" -d out src/app/myluxcar/ui/*.java
echo "編譯通過"
