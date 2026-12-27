#!/bin/bash
# Startet die Debug-App im Emulator und prüft sie über die Entwickler-Schnittstelle der WebView
set -ex
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell am start -W -n at.khrechner.app/.MainActivity
sleep 25
P=$(adb shell pidof at.khrechner.app | tr -d '\r')
adb forward tcp:9333 localabstract:webview_devtools_remote_$P
mkdir -p ergebnis
node werkzeug/test/emulator.mjs 1 || { adb logcat -d | grep -iE "chromium|AndroidRuntime|khrechner" | tail -60; exit 1; }
adb exec-out screencap -p > ergebnis/app.png
adb shell am force-stop at.khrechner.app; sleep 2
adb logcat -b all -c
adb shell am start -W -n at.khrechner.app/.MainActivity; sleep 12
P=$(adb shell pidof at.khrechner.app | tr -d '\r') || true
# Beendet sich im frischen Emulator der Google-Play-Dienst, beendet Android die App mit. Nur dann ein zweiter Versuch.
if [ -z "$P" ]; then
  adb logcat -d -b all | grep "Killing.*at.khrechner.app.*depends on provider com.google.android.gms" || { adb logcat -d -b main,system,crash | grep -iE "chromium|AndroidRuntime|khrechner" | tail -60; exit 1; }
  sleep 20; adb shell am start -W -n at.khrechner.app/.MainActivity; sleep 12
  P=$(adb shell pidof at.khrechner.app | tr -d '\r')
fi
adb forward tcp:9333 localabstract:webview_devtools_remote_$P
node werkzeug/test/emulator.mjs 2
