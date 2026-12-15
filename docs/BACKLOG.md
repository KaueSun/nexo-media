# Backlog priorizado

Legenda: ✅ feito e verificado · 🟡 escrito, **não verificado** (precisa de build/aparelho) · ⏳ não iniciado

## F0 — Fundação
| ID | Item | Status |
|---|---|---|
| F0-01 | Estrutura Gradle multi-módulo, `.gitignore`, wrapper | 🟡 (wrapper baixado; Gradle nunca rodou) |
| F0-02 | CI GitHub Actions | 🟡 não executado |
| F0-03 | **Spike de versões/compatibilidade Fire OS 8 + Compose TV** (atualizar `libs.versions.toml`, compilar `app/`) | ⏳ **próximo passo** |
| F0-04 | Mock local sem credenciais | ✅ `MockCatalogRemote` (testado) |
| F0-05 | Confirmar modelo/versão do Fire OS e habilitar instalação do APK | ⏳ (depende do aparelho) |
| F0-06 | Repositório Git inicial / primeiro commit | ⏳ (decisão sua: onde hospedar) |
## F1 — Navegação
| F1-01 | Home com trilhos, busca, detalhes, foco D-pad, voltar | 🟡 escrito |
| F1-02 | Restauração de foco/rolagem (T08) | 🟡 escrito |
| F1-03 | Testes de UI Compose (foco) | ⏳ |
## F2 — Catálogo
| F2-01 | Repositório + cache LRU + fallback offline | ✅ |
| F2-02 | TMDB (Bearer, limite de resposta, cancelamento) | 🟡 testes MockWebServer escritos, não rodados |
| F2-03 | Persistir cache (Room) | ⏳ F4 (ADR-007) |
## F3 — Provedores e playback
| F3-01 | Registry com isolamento, timeout, concorrência | ✅ |
| F3-02 | PlaybackPolicy (esquema/host/redirect) | ✅ |
| F3-03 | Provedor demo | ✅ lógica · ⚠️ URLs nunca acessadas |
| F3-04 | Media3 + rede com política + estados de erro | 🟡 escrito |
| F3-05 | Validar MP4/HLS reais no aparelho (T09) | ⏳ |
## F4–F7 (propostos, não implementados)
- **F4** Room: favoritos, histórico, progresso por episódio, retomada, legendas/áudio; implementar `CatalogCache` persistente.
- **F5** Jellyfin opcional (endpoint cadastrado, HTTPS preferido) e launcher de apps oficiais com verificação.
- **F6** Nexo: gateway LAN autenticado, pareamento por código + confirmação na TV, comandos versionados com expiração/anti-replay, revogação. **Só após MVP validado.**
- **F7** Desempenho (RNF03/05 medidos), acessibilidade, strings.xml/i18n, minificação, varredura de segredos (T18), auditoria de licenças, checklist físico completo.

## Dívidas conhecidas
- Logo/atribuição TMDB completos. · Strings fora de `strings.xml`. · Sem `ProGuard`. · Busca sem botão "tentar de novo". · IP literal contorna o `Dns` (ADR-010).
