# Instalar e testar no Fire TV Stick 4K Max
> Nomes de menu variam por versão do Fire OS. Primeiro confirme: **Configurações → Meu Fire TV → Sobre** (modelo e versão do sistema). Os docs assumem 4K Max 2ª geração / Fire OS 8 (Android 11), "conforme identificação na conversa" — **confirmar**.

1. Em **Meu Fire TV → Opções do desenvolvedor**: ativar **Depuração ADB** e **Instalar apps desconhecidos** (se aparecer).
2. Anote o IP (Sobre → Rede). No PC (mesma rede): `adb connect IP:5555` e aceite o aviso na TV.
3. `adb install -r app/build/outputs/apk/debug/app-debug.apk`
4. Abrir: Apps → "Nexo Media", ou `adb shell monkey -p br.nexo.media -c android.intent.category.LAUNCHER 1`
5. Logs: `adb logcat | grep -i nexo` (o app não registra tokens).

## Checklist físico (registrar resultado e data)
- [ ] Abre sem navegador; Home mostra trilhos; foco visível em todos os cartões (T08)
- [ ] Voltar de Detalhes restaura o foco no cartão anterior (T08)
- [ ] Busca: teclado na tela abre com OK; resultado rápido não é sobrescrito por antigo (T07)
- [ ] Big Buck Bunny MP4: play, pause, seek, voltar (T09)
- [ ] Big Buck Bunny HLS (T09) · Sintel trailer (T09)
- [ ] Desligar o Wi-Fi durante o play → mensagem de erro e botão Voltar (T10)
- [ ] Home/ligar outro app durante o play → pausa; ao voltar, estado coerente (T17)
- [ ] Título fictício → "sem fonte" sem travar (RF07)
- [ ] Medir: abertura (RNF03, meta 3 s) e início do vídeo (RNF05, meta 5 s), p50/p95, condições de rede
