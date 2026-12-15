# Nexo Media

App Android TV nativo (Kotlin + Compose para TV + Media3) para **Amazon Fire TV Stick 4K Max**: catálogo unificado, navegação por controle remoto e reprodução **somente de mídia autorizada**. Independente do robô Nexo (integração opcional, fase F6).

> **Estado honesto (14/12/2026):** domínio e provedor de demonstração **implementados e testados (51/51)**. O módulo Android (`app/`) está **escrito mas nunca foi compilado** — o ambiente de autoria não tinha acesso ao Maven/Google/Gradle. Não há APK, nada foi testado em Fire Stick e as URLs de mídia demo nunca foram acessadas. Veja `docs/RELATORIO-DE-TESTES.md`.

## Estrutura
```
core/domain/        regras puras (Kotlin/JVM): modelos, ProviderRegistry, PlaybackPolicy, PlaybackService,
                    catálogo+cache, casos de uso (Home/Busca/Detalhes), catálogo mock       ← testado
providers/demo/     provedor de demonstração (mídia aberta CC BY)                            ← testado
app/                Compose TV, ViewModels, Media3, TMDB (OkHttp), rede com política          ← NÃO compilado
tools/local-verify/ verificação sem Gradle (só kotlinc) — usada neste ambiente
docs/               spec original (docs/spec), ADRs, backlog, relatório, guia Fire TV, licenças
.github/workflows/  CI (Gradle: testes, lint, assembleDebug)
```

## Como construir (na sua máquina — JDK 17 + Android SDK)
```bash
./gradlew :core:domain:test :providers:demo:test      # JVM puro
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
**Primeiro passo obrigatório (F0-03):** as versões em `gradle/libs.versions.toml` são de memória e não foram resolvidas; atualize-as para as estáveis atuais e corrija eventuais erros de compilação do `app/` (esperados: é código nunca compilado). Veja ADR-008.

Sem rede você ainda pode rodar o domínio: `KOTLIN_HOME=<kotlinc>/libexec/kotlin tools/local-verify/run.sh`.

## Configuração
- **Sem credenciais:** catálogo mock offline com 12 títulos; 2 deles (Big Buck Bunny, Sintel-trailer) têm fonte de demonstração. Os demais são fictícios e mostram "sem fonte" (RF03).
- **TMDB opcional:** coloque `TMDB_READ_TOKEN=<token v4 de leitura>` em `~/.gradle/gradle.properties` (ou `local.properties`, ou variável de ambiente). Nunca no Git. O token fica no APK (ADR-009). Atribuição exibida na Home; logo do TMDB pendente.

## Instalação e teste no Fire Stick
Ver `docs/GUIA-FIRE-TV.md` (ADB por rede + checklist de testes físicos).

## Limitações / não faz
Sem DRM, sem streams não autorizados, sem servidor. Catálogo ≠ vídeo. Sem favoritos/histórico/episódios/legendas (F4), Jellyfin/apps oficiais (F5), Nexo (F6).
