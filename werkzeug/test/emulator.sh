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
set +ex
schleife(){ F=0
for i in $(seq 1 15); do
  adb shell am force-stop at.khrechner.app; sleep 2; adb logcat -b all -c
  adb shell am start -W -n at.khrechner.app/.MainActivity >/dev/null; sleep 9
  P=$(adb shell pidof at.khrechner.app | tr -d '\r')
  echo "ERG $1 $i pid=$P"
  if [ -z "$P" ]; then F=$((F+1)); [ $F -le 2 ] && adb logcat -d -b main,system,crash,events | grep -iE "khrechner|AndroidRuntime|DEBUG  |am_kill|am_proc_died|am_crash|lowmemory|lmkd|webview|chromium|Fatal" | tail -70; fi
done; echo "ERG $1 Abstuerze: $F von 15"; }
schleife neu
adb install -r alt.apk && schleife alt
exit 0
