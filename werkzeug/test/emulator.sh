#!/bin/bash
# Startet die Debug-App im Emulator und prüft sie über die Entwickler-Schnittstelle der WebView
set -ex
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell am start -W -n at.khrechner.app/.MainActivity
sleep 25
P=$(adb shell pidof at.khrechner.app | tr -d '\r') || true
adb forward tcp:9333 localabstract:webview_devtools_remote_$P
mkdir -p ergebnis
node werkzeug/test/emulator.mjs 1 || { adb logcat -d | grep -iE "chromium|AndroidRuntime|khrechner" | tail -60; exit 1; }
adb exec-out screencap -p > ergebnis/app.png
adb shell am force-stop at.khrechner.app; sleep 2
adb shell am start -W -n at.khrechner.app/.MainActivity; sleep 12
P=$(adb shell pidof at.khrechner.app | tr -d '\r') || true
adb forward tcp:9333 localabstract:webview_devtools_remote_$P
node werkzeug/test/emulator.mjs 2 || { adb logcat -d -b main,system,crash | grep -iE "chromium|AndroidRuntime|khrechner|DEBUG|libc|lowmemory|am_kill|WebView|crash" | tail -150; exit 1; }
