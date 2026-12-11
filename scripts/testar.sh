#!/bin/bash
# Teste automático num celular virtual: abre o app, pesquisa, compartilha um link e tira prints.
PKG=com.monteirosincera.salvaja
mkdir -p prints
print() { adb exec-out screencap -p > "prints/$1.png"; }
tocar() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml prints/ui.xml >/dev/null 2>&1
  p=$(python3 scripts/toque.py prints/ui.xml "$1"); echo "tocar '$1' -> $p"
  [ -n "$p" ] && adb shell input tap $p
}
adb install -r app/build/outputs/apk/debug/app-x86_64-debug.apk
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS 2>/dev/null
adb logcat -c
adb shell am start -W -n $PKG/.MainActivity
sleep 25; print 1_abriu
tocar "Pesquise"; sleep 2
adb shell input text "musica%sfunk"; sleep 1; print 2_digitou
adb shell input keyevent 66; sleep 20; print 3_pesquisou
adb shell pidof $PKG || echo "APP FECHOU depois da pesquisa"
adb shell am start -W -n $PKG/.MainActivity; sleep 5
adb shell am start -a android.intent.action.SEND -t text/plain \
  --es android.intent.extra.TEXT "https://www.youtube.com/watch?v=jNQXAC9IVRw" -n $PKG/.MainActivity
sleep 45; print 4_qualidade
tocar "360p"; sleep 60; print 5_baixando
tocar "Downloads"; sleep 3; print 6_downloads
adb logcat -d -b crash > prints/crash.txt
adb logcat -d > prints/logcat.txt
grep -iE "FATAL|AndroidRuntime|salvaja" prints/logcat.txt | tail -80 > prints/resumo.txt
cat prints/crash.txt | head -60
exit 0
