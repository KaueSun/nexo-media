#!/usr/bin/env bash
# Ambiente descartável do GitHub Actions. Usa o APK já verificado no mesmo job.
set -euo pipefail
: "${ANDROID_HOME:?SDK Android ausente}"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
mkdir -p build/evidencias
sdkmanager --list > "$RUNNER_TEMP/pacotes.txt"
# Prioriza TV e só usa Android comum se o repositório não listar uma imagem TV para esta API.
image="$(awk -F ' *\\|' '{gsub(/^ +/,"",$1); print $1}' "$RUNNER_TEMP/pacotes.txt" | grep -E '^system-images;android-30;(android-tv|google-tv|default);x86(_64)?$' | sort -u | awk -F';' '{print ($3=="android-tv"?1:$3=="google-tv"?2:3), ($4=="x86_64"?1:2), $0}' | sort | awk 'NR==1 {print $3}')"
test -n "$image"
echo "Imagem selecionada: $image"
sdkmanager "$image" 'emulator'
echo no | avdmanager create avd -n nexo -k "$image" -f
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
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e testarMidia true br.nexo.media.test/androidx.test.runner.AndroidJUnitRunner | tee build/evidencias/instrumentacao.txt
grep -Eq 'OK \([1-9][0-9]* tests?\)' build/evidencias/instrumentacao.txt
