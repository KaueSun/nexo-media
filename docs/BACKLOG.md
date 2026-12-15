# Backlog do MVP

O [relatório](RELATORIO-DE-TESTES.md) registra os resultados da execução 5. A próxima etapa é o [teste no Fire TV Stick](GUIA-FIRE-TV.md).

| ID | Entrega | Situação em 15/12/2026 |
|---|---|---|
| F0-01 | Projeto multimódulo e wrapper | Verificados no CI |
| F0-02 | GitHub Actions | Build, lint, testes e artefatos concluídos |
| F0-03 | Compatibilidade de versões e compilação | APK gerado e executado no Android API 30. Fire OS pendente |
| F0-04 | Catálogo sem credenciais | Testado em JVM e usado na emulação |
| F0-05 | Modelo, Fire OS e instalação | **Próximo passo no aparelho** |
| F0-06 | Git | Repositório privado criado |
| F1-01 | Home, busca, detalhes e D-pad | Navegação básica passou no emulador. Falta teclado do Fire OS |
| F1-02 | T08 | Foco restaurado na primeira fileira. Testar rolagem e demais fileiras na TV |
| F1-03 | Testes Compose | Quatro testes instrumentados passaram com entrada por teclas |
| F2-01 | Cache LRU e falha de rede | Testado em JVM |
| F2-02 | TMDB opcional | Cinco testes com MockWebServer passaram. Serviço real e atribuição visual pendentes |
| F2-03 | Cache persistente | Adiado para F4 conforme ADR-007 |
| F3-01 | Isolamento de provedores | Testado em JVM |
| F3-02 | Hosts e redirecionamentos | Regras e cliente HTTP testados, inclusive IP literal |
| F3-03 | Provedor demo | Três fontes responderam. MP4 e HLS de Big Buck Bunny tocaram no emulador |
| F3-04 | Media3 e recuperação | Pausa e retomada verificadas em emulação. Falta queda de rede |
| F3-05 | Reprodução no Fire TV | Aguardando o aparelho físico |

## Após o aceite do MVP

- **F4** inclui Room, favoritos, histórico, progresso por episódio, retomada, áudio e legendas.
- **F5** inclui Jellyfin opcional e abertura de aplicativos oficiais com verificação.
- **F6** inclui Nexo opcional, pareamento confirmado na TV, autenticação local, expiração, proteção contra repetição e revogação.
- **F7** inclui otimização, acessibilidade, localização, minificação, auditoria de licenças e varredura de segredos.

Também ficam em aberto a migração dos textos para `strings.xml`, a ação de tentar novamente na busca e a atribuição visual do TMDB.
