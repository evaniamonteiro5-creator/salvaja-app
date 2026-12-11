#!/bin/bash
# Teste automático num celular virtual: abre o app, pesquisa, compartilha um link e tira prints.
PKG=com.monteirosincera.salvaja
mkdir -p prints
N=0
print() {
  N=$((N+1)); adb exec-out screencap -p > "prints/$N-$1.png"
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml prints/ui.xml >/dev/null 2>&1
  echo "=== TELA $N ($1): $(python3 scripts/textos.py prints/ui.xml)"
  adb shell pidof $PKG >/dev/null || echo "=== APP FECHOU em $1"
}
tocar() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml prints/ui.xml >/dev/null 2>&1
  p=$(python3 scripts/toque.py prints/ui.xml "$1"); echo "tocar '$1' -> $p"
  [ -n "$p" ] && adb shell input tap $p
}
adb install -r app/build/outputs/apk/debug/app-x86_64-debug.apk
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS 2>/dev/null
adb logcat -c
adb shell am start -W -n $PKG/.MainActivity
sleep 30; print abriu
tocar "Pesquise"; sleep 2
adb shell input text "musica%sfunk"; sleep 1; print digitou
adb shell input keyevent 66; sleep 20; print enter
adb shell am start -n $PKG/.MainActivity --es salvaja_pesquisa "musica funk"; sleep 25; print pesquisa
tocar "TikTok"; sleep 20; print tiktok
adb shell am start -a android.intent.action.SEND -t text/plain \
  --es android.intent.extra.TEXT "${LINK_TESTE:-https://vimeo.com/76979871}" -n $PKG/.MainActivity
sleep 60; print qualidade
tocar "MP4"; sleep 90; print baixou
tocar "Downloads"; sleep 3; print aba_downloads
tocar "Vídeos"; sleep 3; print videos
tocar "Música"; sleep 3; print musica
echo "=== CRASH:"; adb logcat -d -b crash | head -80
echo "=== LOG DO APP:"; adb logcat -d | grep -iE "SalvaJa|youtubedl|python|ffmpeg|Exception|Caused" | grep -v uiautomator | tail -80
# guarda os prints num ramo do repositório para análise
git config user.name "teste-automatico"; git config user.email "teste@salvaja"
git checkout --orphan prints-teste >/dev/null 2>&1
git rm -rq --cached . >/dev/null 2>&1
rm -f prints/ui.xml
git add prints/*.png && git commit -qm "prints do teste" && git push -fq origin prints-teste && echo "prints enviados"
exit 0
