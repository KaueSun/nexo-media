# Relatório de testes — Nexo Media (execução real em 14/12/2026)

## O que foi executado e onde
| Item | Resultado |
|---|---|
| Testes de `core/domain` + `providers/demo` (JVM puro) | **51 de 51 passaram** (comando abaixo) |
| Fase vermelha (TDD) | Testes escritos antes do código: compilação falhou com 329 erros "unresolved reference"; depois a implementação mínima os fez passar |
| Mutação | Trocar `flatMapLatest` por `flatMapConcat` em `SearchUseCase` ⇒ T07 falhou (45/46 na época), restaurado ⇒ verde |
| Módulo `app` (Compose, Media3, TMDB, rede) | **NÃO compilado, NÃO testado** — ver "Bloqueios" |
| `./gradlew build`, lint, `assembleDebug`, APK | **NÃO executados** |
| Fire Stick físico / emulador | **NÃO testados** |

### Comando usado (sem Gradle; só kotlinc 2.5.0 do conda-forge + jars que ele traz)
```
KOTLIN_HOME=<kotlinc>/libexec/kotlin tools/local-verify/run.sh all
```
O runner (`tools/local-verify/`) e o stub de `org.junit.Test` existem **só** por falta de JUnit/Maven neste ambiente. No projeto real, os mesmos arquivos rodam com JUnit via `./gradlew :core:domain:test :providers:demo:test` (não executado).

### Saída
```
PASS  CatalogRepositoryTest.T06 API offline sem cache devolve erro amigavel
PASS  CatalogRepositoryTest.T06 API offline usa cache
PASS  CatalogRepositoryTest.T06 JSON invalido e tratado como falha
PASS  CatalogRepositoryTest.T16 cache respeita o limite e descarta o menos usado
PASS  CatalogRepositoryTest.busca normaliza a consulta para a chave de cache
PASS  CatalogRepositoryTest.cancelamento nao vira falha
PASS  CatalogRepositoryTest.detalhes inexistentes viram falha
PASS  CatalogRepositoryTest.sucesso remoto e guardado em cache
PASS  DetailsUseCaseTest.RF03 titulo so de catalogo nao tem ofertas
PASS  DetailsUseCaseTest.ofertas aparecem e falha de um provedor nao derruba os detalhes
PASS  DetailsUseCaseTest.titulo inexistente vira Failed
PASS  HomeUseCaseTest.falha sem cache vira Failure
PASS  HomeUseCaseTest.monta trilhos por tipo e descarta trilhos vazios
PASS  MockCatalogRemoteTest.busca ignora acentos e caixa
PASS  MockCatalogRemoteTest.catalogo mock tem ids unicos e itens suficientes
PASS  MockCatalogRemoteTest.detalhes de id conhecido e desconhecido
PASS  PlaybackPolicyHostTest.isHostApproved cobre hosts https e de rede local, ignorando caixa
PASS  PlaybackPolicyTest.T04 credenciais embutidas na URI sao rejeitadas
PASS  PlaybackPolicyTest.T04 esquemas perigosos e URIs malformadas sao rejeitados
PASS  PlaybackPolicyTest.T04 host nao aprovado e rejeitado
PASS  PlaybackPolicyTest.T04 http so em host de rede local explicitamente cadastrado
PASS  PlaybackPolicyTest.T04 https em host aprovado e permitido
PASS  PlaybackPolicyTest.T05 downgrade https para http e bloqueado mesmo em host cadastrado
PASS  PlaybackPolicyTest.T05 redirecionamento para host aprovado e permitido
PASS  PlaybackPolicyTest.T05 redirecionamento para host nao autorizado e bloqueado
PASS  PlaybackPolicyTest.app oficial exige esquema e host aprovados
PASS  PlaybackPolicyTest.check valida o descritor Native
PASS  PlaybackServiceTest.T04 host nao aprovado e bloqueado antes do playback
PASS  PlaybackServiceTest.app oficial permitido vira OpenApp
PASS  PlaybackServiceTest.provedor indisponivel ou desabilitado vira Unavailable
PASS  PlaybackServiceTest.stream permitido vira Ready
PASS  ProviderRegistryTest.T01 id duplicado e rejeitado de forma deterministica
PASS  ProviderRegistryTest.T02 provedor desabilitado nao e consultado
PASS  ProviderRegistryTest.T03 excecao em um provedor e isolada e nao vaza detalhes
PASS  ProviderRegistryTest.T03 timeout em um provedor nao afeta os outros
PASS  ProviderRegistryTest.cancelamento do chamador cancela os provedores
PASS  ProviderRegistryTest.concorrencia respeita o limite configurado
PASS  ProviderRegistryTest.resolve de provedor desabilitado, desconhecido ou com falha vira Unavailable
PASS  ProviderRegistryTest.resultados seguem a ordem de registro
PASS  SearchUseCaseTest.T07 resultado antigo nao sobrescreve o atual
PASS  SearchUseCaseTest.consulta vazia volta ao estado Idle
PASS  SearchUseCaseTest.sem resultados vira Empty e falha vira Error
PASS  WithDemoTitlesRemoteTest.busca mistura demo e remoto
PASS  WithDemoTitlesRemoteTest.detalhes roteiam pelo prefixo
PASS  WithDemoTitlesRemoteTest.falha do remoto se propaga para o repositorio decidir
PASS  WithDemoTitlesRemoteTest.trending traz os titulos demo antes dos remotos
PASS  DemoProviderTest.oferta desconhecida nao resolve
PASS  DemoProviderTest.ponta a ponta mock + registry + politica chega em Ready
PASS  DemoProviderTest.titulo de demonstracao tem ofertas MP4 e HLS com atribuicao
PASS  DemoProviderTest.titulo desconhecido ou episodio fica indisponivel
PASS  DemoProviderTest.todas as URIs de demonstracao passam na politica com os hosts aprovados
Total: 51  Passaram: 51  Falharam: 0
```

## Cobertura da matriz T01–T18
| ID | Status | Onde |
|---|---|---|
| T01 ID duplicado | ✅ automatizado, passou | ProviderRegistryTest |
| T02 provedor desabilitado | ✅ passou | ProviderRegistryTest |
| T03 timeout/exceção isolados | ✅ passou | ProviderRegistryTest |
| T04 URI/host inválido | ✅ lógica passou · ⚠️ camada de rede escrita, não executada | PlaybackPolicyTest, PlaybackServiceTest · PolicyEnforcingHttpTest |
| T05 redirecionamento | ✅ regra passou · ⚠️ rede não executada | PlaybackPolicyTest · PolicyEnforcingHttpTest |
| T06 API offline / JSON inválido | ✅ repositório passou · ⚠️ parsing TMDB escrito, não executado | CatalogRepositoryTest · TmdbCatalogRemoteTest |
| T07 buscas rápidas | ✅ passou (e mutação detectada) | SearchUseCaseTest |
| T08 D-pad/voltar/foco | ⚠️ implementado, **não verificado** | HomeScreen/NavigationState |
| T09 MP4/HLS autorizado | ⏳ só o descritor/política validados; reprodução real pendente (hosts inalcançáveis daqui) | DemoProviderTest |
| T10 stream cai durante play | ⚠️ implementado (`onPlayerError`), não verificado | PlayerScreen |
| T11, T12 | ⏳ F4 | — |
| T13 app oficial ausente | ⚠️ implementado (`ActivityNotFoundException`), não verificado | PlayerScreen |
| T14, T15 | ⏳ F6 | — |
| T16 cache limitado | ✅ passou (LRU por entradas; favoritos ainda não existem) | CatalogRepositoryTest |
| T17 background/foreground | ⚠️ implementado (pause em ON_STOP, release ao sair), não verificado | PlayerScreen |
| T18 sem segredos em logs/repo | ⚠️ por construção (sem logging; token fora do Git); sem varredura automatizada | — |

## Bloqueios do ambiente de autoria
- Sem acesso a Maven Central, Google Maven, `services.gradle.org` e `dl.google.com` ⇒ não há Gradle, Android SDK nem dependências AndroidX/Media3.
- `download.blender.org`, `test-streams.mux.dev` e `api.themoviedb.org` inalcançáveis ⇒ **URLs de mídia demo e a API TMDB nunca foram exercitadas**.
- Acessível: conda-forge (kotlinc + coroutines), GitHub (wrapper do Gradle), npm/PyPI.

## Metas da ERS (RNF03/RNF05)
Não medidas (exigem Fire Stick). Nenhum número é afirmado.
