#!/usr/bin/env bash
# Ambiente descartável do GitHub Actions. Usa o APK já verificado no mesmo job.
set -euo pipefail
: "${ANDROID_HOME:?SDK Android ausente}"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
mkdir -p build/evidencias
# O pacote TV x86 de API 30 pede licença de prévia. Usar imagem Android estável
# em paisagem com entrada de teclado e controle, sem aceitar termos de prévia.
image='system-images;android-30;default;x86_64'
echo "Imagem selecionada: $image"
sdkmanager "$image" 'emulator'
export ANDROID_AVD_HOME="$RUNNER_TEMP/avds"
mkdir -p "$ANDROID_AVD_HOME"
echo no | avdmanager create avd -n nexo -k "$image" -p "$ANDROID_AVD_HOME/nexo.avd" -f
cat >> "$ANDROID_AVD_HOME/nexo.avd/config.ini" <<'AVD'
hw.lcd.width=1280
hw.lcd.height=720
hw.lcd.density=213
hw.dPad=yes
hw.keyboard=yes
hw.mainKeys=yes
AVD
if [[ -e /dev/kvm && ! -w /dev/kvm ]]; then
  sudo chgrp "$(id -gn)" /dev/kvm
  sudo chmod g+rw /dev/kvm
fi
emulator -avd nexo -no-snapshot -no-window -no-audio -no-boot-anim -gpu swiftshader_indirect -cores 2 -memory 2048 -camera-back none -camera-front none >build/evidencias/emulador.log 2>&1 &
emu=$!
function salvar_evidencias() {
  if adb get-state >/dev/null 2>&1; then
    adb exec-out screencap -p > build/evidencias/tela.png || true
    adb logcat -d -s AndroidRuntime:E TestRunner:I ExoPlayerImplInternal:E > build/evidencias/testes.log || true
    adb emu kill || true
  fi
  if [[ -f build/evidencias/testes.log ]]; then tail -60 build/evidencias/testes.log; fi
  tail -20 build/evidencias/emulador.log
}
trap salvar_evidencias EXIT
for step in {1..150}; do
  kill -0 "$emu" || exit 1
  if [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]]; then break; fi
  sleep 2
done
test "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1
adb shell getprop ro.build.fingerprint
adb shell input keyevent 82
adb shell wm dismiss-keyguard
adb shell input keyevent KEYCODE_DPAD_DOWN
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e testarMidia true br.nexo.media.test/androidx.test.runner.AndroidJUnitRunner | tee build/evidencias/instrumentacao.txt
grep -Eq 'OK \([1-9][0-9]* tests?\)' build/evidencias/instrumentacao.txt
