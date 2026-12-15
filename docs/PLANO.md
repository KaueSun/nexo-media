# Plano curto
1. **Agora (usuário):** clonar/abrir em máquina com JDK 17 + Android SDK → F0-03 (spike): atualizar versões, `./gradlew build`, corrigir compilação do `app/`.
2. Rodar `:core:domain:test :providers:demo:test` (devem passar como aqui) e `:app:testDebugUnitTest`.
3. `assembleDebug`, instalar no Fire Stick (docs/GUIA-FIRE-TV.md), executar checklist T08–T10, T13, T17.
4. Só então declarar MVP (F0–F3) e planejar F4. Nexo (F6) depois da base estável.
