# Documento de Arquitetura de Software (DAS)

**Projeto:** Nexo Media · **Versão:** 0.1 · proposta técnica

## 1. Visão arquitetural

Aplicativo Android nativo com arquitetura modular, MVVM e separação entre apresentação, domínio e infraestrutura. Implementar uma aplicação local primeiro; não criar backend obrigatório até existir necessidade demonstrada (proteção de credenciais de serviço, sincronização ou integração remota). Os provedores são adaptadores compilados e revisados, não scripts ou APKs baixados dinamicamente.

```mermaid
flowchart TD
    R[Controle remoto] --> UI[Interface TV / ViewModels]
    UI --> D[Casos de uso / domínio]
    D --> C[Repositório de catálogo]
    C --> T[API de metadados]
    C --> L[Room / cache]
    D --> P[Registry de provedores]
    P --> M[Fonte autorizada de teste]
    P --> J[Jellyfin opcional]
    P --> O[Aplicativos oficiais]
    D --> X[Media3 ExoPlayer / launcher]
    M --> X
    J --> X
    O --> X
    N[Nexo - futuro] --> A[Gateway LAN autenticado]
    A --> D
```

Metadados e reprodução são fluxos distintos. O catálogo pode conter títulos sem fonte disponível. O player recebe somente descritores aprovados pelo adaptador e pela política de validação; links para apps oficiais são tratados pelo launcher, não pelo player.

## 2. Stack proposta

| Camada | Tecnologia |
|---|---|
| Linguagem / build | Kotlin, Gradle Kotlin DSL, Android SDK |
| TV UI | Jetpack Compose para TV, com validação de foco no dispositivo |
| Estado | ViewModel, StateFlow, coroutines |
| Player | AndroidX Media3 ExoPlayer |
| HTTP / JSON | OkHttp + Retrofit ou Ktor Client (escolher um após spike), serialização Kotlin |
| Persistência | Room, DataStore; Coil para imagens |
| Injeção | Manual no MVP; avaliar Hilt se a complexidade justificar |
| Catálogo | TMDB, mediante credencial e termos; fixtures locais sem credencial |
| Provedores | Teste autorizado, Jellyfin opcional, links oficiais verificados |
| Testes | JUnit, kotlinx-coroutines-test, MockWebServer, Compose UI tests |
| CI | GitHub Actions com JDK/SDK fixados e build/testes/lint |

Min SDK inicial sugerido: 28 ou superior conforme dependências; aparelho-alvo API 30. Definir compile/target SDK compatíveis com toolchain atual e regras de distribuição; não fixar versões arbitrárias antes da validação. Sem dependência obrigatória de Google Play Services.

## 3. Estrutura de repositório

```text
nexo-media/
  app/                     # composição e inicialização
  core/domain/             # entidades, portas, casos de uso Kotlin
  core/data/               # Room, cache, catálogo HTTP
  core/playback/           # Media3 e launcher de apps oficiais
  core/providers/          # registry, validação e contratos
  providers/demo/          # fixtures e mídia autorizada de teste
  providers/jellyfin/      # fase posterior
  feature/home/            # UI e ViewModel
  feature/search/
  feature/details/
  feature/player/
  feature/library/         # fase posterior
  feature/settings/
  integration/nexo/        # fase futura; inicialmente interfaces
  docs/                    # ERS, arquitetura, backlog e ADRs
  .github/workflows/
```

Para reduzir complexidade inicial, o primeiro commit pode agrupar features em `app` e extrair módulos conforme testes e fronteiras evoluírem; manter dependências de domínio independentes do Android. Nenhum provedor depende diretamente da interface de TV.

## 4. Contratos de domínio

Exemplo conceitual Kotlin, não implementação compilada:

```kotlin
interface ContentProvider {
    val id: String
    suspend fun availability(key: MediaKey): ProviderAvailability
    suspend fun resolve(offerId: String): PlaybackResult
}

data class MediaKey(
    val catalogId: String,
    val season: Int? = null,
    val episode: Int? = null
)

sealed interface PlaybackResult {
    data class Native(val uri: String, val mimeType: String?) : PlaybackResult
    data class OfficialApp(val approvedUri: String) : PlaybackResult
    data class Unavailable(val reason: String) : PlaybackResult
}
```

`ProviderAvailability` deve distinguir disponível, assinatura exigida, indisponível e erro temporário. O domínio não presume que um título TMDB esteja em determinado provedor; cada adaptador mapeia IDs de maneira verificável. Identificadores e ofertas não carregam tokens em logs. Cabeçalhos e autenticação do player, quando necessários, são configurados por adaptador legítimo, sem contornar restrições. DRM licenciado só em fase dedicada mediante autorização e suporte oficial.

O registry mantém lista explícita de adaptadores habilitados. Consultas em paralelo com concorrência limitada, timeout por provedor, cancelamento e falhas isoladas (`supervisorScope` ou equivalente). Não executar código de terceiros vindo da rede. `PlaybackPolicy` valida esquema, host, redirecionamentos e contexto. Para biblioteca LAN, permitir somente endpoint explicitamente cadastrado; HTTPS sempre que possível; exceções locais limitadas e visíveis, nunca habilitar cleartext global.

## 5. Fluxo de reprodução

```mermaid
sequenceDiagram
    actor U as Usuário
    participant UI as TV UI
    participant D as Domínio
    participant P as Provedor
    participant M as Player/Launcher
    U->>UI: Selecionar título e fonte
    UI->>D: Solicitar reprodução
    D->>P: Resolver oferta autorizada
    P-->>D: Stream, app oficial ou indisponível
    D->>D: Validar resultado e política
    alt Stream permitido
        D->>M: Preparar Media3
        M-->>UI: Estado e controles
    else App oficial
        D->>M: Abrir destino verificado
    else Falha
        D-->>UI: Mensagem e alternativa
    end
```

## 6. Modelo de dados local

| Entidade | Campos essenciais |
|---|---|
| CatalogItem | catalogId (PK), type, title, year, synopsis, posterPath, fetchedAt |
| Episode | episodeId (PK), catalogId (FK), season, number, title |
| Favorite | mediaKey (PK), addedAt |
| WatchProgress | mediaKey (PK), positionMs, durationMs, updatedAt, completed |
| ProviderConfig | providerId (PK), enabled, endpoint opcional, updatedAt |
| AvailabilityCache | mediaKey + providerId (PK), state, expiry |
| PairedDevice (futuro) | deviceId (PK), label, publicKey/credentialRef, revokedAt |

Credenciais ficam fora das tabelas comuns; não armazenar URLs temporárias de reprodução desnecessariamente. Versões e migrações de schema testadas. Definir expiração do cache por fornecedor e termos; favoritos e progresso independentes de limpeza de cache.

## 7. Integração com Nexo (fase futura)

Gateway na LAN, habilitado explicitamente, com pareamento via código temporário e confirmação na TV. Preferir transporte autenticado e criptografado; validar a viabilidade de certificado e descoberta no Fire OS. Comandos estruturados: `SEARCH`, `OPEN_TITLE`, `PLAY`, `PAUSE`, `SEEK`, `GET_STATE`. Cada mensagem possui versão, ID único, tipo, payload validado, validade curta e autenticação; rejeitar repetição, comandos desconhecidos e mídia sem fonte autorizada. Limite de frequência, revogação e log mínimo. Nexo não recebe credenciais dos provedores. Não executar shell, ADB, URLs arbitrárias ou ações fora da lista permitida. Sem porta pública; se o app estiver fechado, informar indisponibilidade, salvo mecanismo oficial validado.

## 8. Segurança, desempenho e operação

- Sem WebView como player padrão; não executar JS de fonte remota. Dependências fixadas, revisão de permissões, validação de JSON e URIs e limites de rede.
- Segredos fora do Git e logs; credenciais embarcadas não são verdadeiramente secretas. Para distribuição, considerar proxy backend se os termos e risco exigirem.
- Cache de imagens com limites, paginação, loading incremental; liberar player e recursos no ciclo de vida; restaurar foco e posição.
- Timeouts e retries limitados apenas para operações idempotentes; mensagens de erro sem detalhes sensíveis; métricas locais opcionais.
- Segurança de provedores não substitui licenciamento; não adicionar mecanismos de evasão de DRM ou bloqueios.

## 9. ADRs iniciais

| ID | Decisão proposta | Motivação / trade-off |
|---|---|---|
| ADR-001 | Android nativo em Kotlin | Menos dependência de navegador; requer testes de TV específicos |
| ADR-002 | Metadados separados de playback | Catálogo amplo não implica acesso ao vídeo |
| ADR-003 | Adaptadores estáticos e independentes | Isolamento e auditabilidade; novo provedor requer build revisado |
| ADR-004 | Local-first, sem backend obrigatório | Menor custo e operação; sincronização e segredos de distribuição ficam para depois |
| ADR-005 | Nexo opcional | TV funcional sem robô; integração LAN exige pareamento e validação |
| ADR-006 | TDD e testes em aparelho físico | Contratos e foco são verificáveis; emulador não substitui Fire OS real |
