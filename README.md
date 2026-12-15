# Nexo Media

Aplicativo Android TV em Kotlin, Compose para TV e Media3. O MVP funciona sem o robô Nexo, sem navegador e sem conta. Visa o Fire TV Stick 4K Max de 2ª geração, com validação física pendente.

O [build 5](https://github.com/KaueSun/nexo-media/actions/runs/49512244461) gerou o [APK de demonstração com SHA256SUMS](https://github.com/KaueSun/nexo-media/actions/runs/49512244461/artifacts/16865730287). Passaram 61 testes na JVM e 4 no emulador Android 11, incluindo reprodução MP4 e HLS. A imagem de teste estava sem áudio.

## Testar na TV

1. Abra o [GitHub Actions](https://github.com/KaueSun/nexo-media/actions/workflows/ci.yml). Escolha uma execução com APK verificado e baixe **Nexo-Media-debug** em **Artifacts**. É necessário entrar com uma conta que tenha acesso ao repositório privado.
2. Extraia o pacote. Mantenha `Nexo-Media-debug.apk` junto de `SHA256SUMS`.
3. Siga o [guia do Fire TV](docs/GUIA-FIRE-TV.md). Ele explica como verificar o modelo, instalar por ADB e registrar resultados. No Windows o [instalador](tools/instalar-fire-tv.ps1) confere o hash e o aparelho.

O [relatório de testes](docs/RELATORIO-DE-TESTES.md) separa resultados de build, testes em JVM, emulação e validação no aparelho.

## O que experimentar

O catálogo de demonstração tem 12 títulos e funciona sem internet. Big Buck Bunny oferece um trecho de 10 segundos em MP4 e uma playlist HLS adaptativa. Sintel oferece um trailer em MP4. Os vídeos são remotos e precisam de conexão. Os outros dez títulos são fictícios e não oferecem reprodução. Veja as [fontes e os créditos](docs/LICENCAS-MIDIA-DEMO.md).

O modo opcional TMDB busca metadados. Ative apenas para testes pessoais com um token v4 em `~/.gradle/gradle.properties`, `local.properties` ou na variável `TMDB_READ_TOKEN`. O valor fica extraível do APK. Não inclua credenciais em commits nem compartilhe builds com token. Falta finalizar a atribuição visual do TMDB antes de distribuir esse modo. O CI entrega a versão de demonstração.

## Compilar e testar

Use JDK 17, Android SDK 35 e Build Tools 35.0.0. No Windows use `.\gradlew.bat` em lugar de `./gradlew`. O primeiro build requer acesso aos repositórios do Gradle, Google e Maven Central.

```bash
./gradlew :core:domain:test :providers:demo:test
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
./gradlew :app:assembleDebugAndroidTest
```

O APK local fica em `app/build/outputs/apk/debug/app-debug.apk`. Em um emulador conectado, use `./gradlew :app:connectedDebugAndroidTest` para navegação e acrescente `-Pandroid.testInstrumentationRunnerArguments.testarMidia=true` para incluir os testes com vídeos externos. O CI usa uma imagem API 30 descartável e instala o mesmo APK verificado na execução.

## Organização

| Caminho | Responsabilidade |
|---|---|
| [core/domain](core/domain) | Catálogo, busca, cache LRU em memória, provedores e política de reprodução |
| [providers/demo](providers/demo) | Ofertas e resolução das amostras autorizadas |
| [app](app) | Home, busca, detalhes, player, cliente HTTP e TMDB opcional |
| [tools](tools) | Instalação, emulador e execução alternativa do domínio com Kotlin |
| [docs](docs) | [Backlog](docs/BACKLOG.md), [especificações](docs/spec), [decisões](docs/adr) e evidências |

Favoritos, histórico, Room, Jellyfin, integração com Nexo e demais itens F4–F7 aguardam validação do MVP.
