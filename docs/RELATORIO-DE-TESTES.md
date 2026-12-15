# Nexo Media — testes de 15/12/2026

**65 testes passaram, sem falhas nem casos ignorados.** O GitHub Actions gerou o APK de demonstração, verificou sua assinatura e instalou o aplicativo em um emulador Android. A validação física do Fire Stick continua pendente.

[Execução 5 e relatórios](https://github.com/KaueSun/nexo-media/actions/runs/49512244461) · [Código testado](https://github.com/KaueSun/nexo-media/commit/2af732c708bc7c593ce9be0e83bc9e04e4b1bf4f) · [Pacote com APK e SHA256SUMS](https://github.com/KaueSun/nexo-media/actions/runs/49512244461/artifacts/16865730287)

| Suíte | Aprovados | Verificação |
|---|---:|---|
| core/domain | 46 | Catálogo, busca, cache, política e isolamento dos provedores |
| providers/demo | 5 | Resolução das ofertas e integração com o domínio |
| app em JVM | 10 | Cinco testes HTTP e cinco do adaptador TMDB com MockWebServer |
| app em emulador | 4 | Dois testes de navegação, um com MP4 e outro com HLS |

## Artefato e ambiente

- `Nexo-Media-debug.apk`, 30.561.739 bytes. Pacote `br.nexo.media`, minSdk 28 e targetSdk 35. Assinatura de depuração verificada com apksigner, esquema v2.
- SHA-256 do APK extraído e conferido no Windows — `afc962474499dd318966137f686b7b652131ecbaa13a5bddb1b3f28a991e2632`.
- O CI executou `assembleDebug`, `lintDebug` e `assembleDebugAndroidTest` com JDK 17. Consulte [versões](adr/ADR-008-versoes-e-toolchain.md) e [comandos de reprodução](../README.md).
- O [script de emulação](../tools/testar-tv.sh) usou Android 11 padrão, API 30, x86_64, paisagem 1280 × 720, D-pad habilitado e áudio desligado. O runner instalou o APK produzido no próprio job. Os artefatos de CI têm retenção limitada.
- O catálogo de 12 títulos funciona sem token. O cliente TMDB usou respostas simuladas. A API real não foi chamada pela suíte.

## Cobertura da matriz

| Caso | Resultado e limite |
|---|---|
| T01–T03 | Registro duplicado, provedor desativado, exceção e timeout passaram em ProviderRegistryTest. |
| T04–T05 | PlaybackPolicyTest, PlaybackServiceTest e PolicyEnforcingHttpTest cobriram esquemas, hosts, IP literal e redirecionamentos. |
| T06 | CatalogRepositoryTest verificou falha com e sem cache. TmdbCatalogRemoteTest verificou parsing, HTTP 401, JSON inválido, IDs e limite de resposta. |
| T07 | SearchUseCaseTest evitou que uma busca antiga substituísse a atual. Falta digitação com o teclado do Fire OS. |
| T08 | O emulador abriu Busca pelo controle, navegou até Sintel e recuperou o foco ao voltar. Maré Vermelha exibiu indisponibilidade e permitiu retorno. Falta conferir fileiras longas na TV. |
| T09 | Big Buck Bunny tocou em MP4 e HLS. O player reportou reprodução ativa, largura de vídeo positiva e posição acima de 500 ms. O trailer de Sintel respondeu ao teste HTTP. Sua reprodução ainda não foi avaliada. |
| T10 | Falta interromper um stream até esgotar o buffer e avaliar recuperação. |
| T11–T12 | F4. |
| T13 | Falta exercitar a ausência do app oficial. |
| T14–T15 | F6. |
| T16 | Descarte LRU testado em memória. |
| T17 | Em ambos os formatos, a tecla de mídia pausou e retomou. Ao parar a atividade, o teste confirmou playWhenReady falso. Em seguida retomou a atividade e voltou aos detalhes. Falta avaliar áudio e botão Home na TV. |
| T18 | Sem varredura automatizada completa de segredos. |

Veja o [teste instrumentado](../app/src/androidTest/kotlin/br/nexo/media/ControleTvTest.kt) e o [diagnóstico das fontes](LICENCAS-MIDIA-DEMO.md). O trecho MP4 de 10 s substituiu o endereço que retornava 404. Os limites de espera dos testes não medem desempenho. RNF03 e RNF05 aguardam medições no aparelho conforme o [checklist físico](GUIA-FIRE-TV.md).

## Histórico de 14/12/2026

O relatório original registrou 51 aprovações no domínio e provedor com o runner Kotlin de `tools/local-verify`, 329 erros de referência na fase vermelha e uma mutação de `flatMapLatest` para `flatMapConcat` detectada por T07. O CI reexecutou os 51 testes via Gradle e JUnit. A contagem acima não soma novamente os resultados históricos. A mutação não foi repetida no CI.
