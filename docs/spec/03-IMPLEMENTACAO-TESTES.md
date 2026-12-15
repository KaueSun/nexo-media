# Plano de implementação e testes — Nexo Media

## Roadmap

| Fase | Entrega | Critério de aceite |
|---|---|---|
| F0 | Projeto Gradle/Kotlin, Git, CI, mock local, confirmação do Fire OS | Build e testes iniciais passam; APK validado quando aparelho disponível |
| F1 | Home, busca, detalhes e foco D-pad | Navegação completa sem mouse ou navegador |
| F2 | Catálogo TMDB opcional, cache e fixtures | Mock funciona sem credenciais; falhas de rede tratadas |
| F3 | Registry, provedor de demonstração autorizado, Media3 | Reprodução nativa, isolamento de falhas e erros compreensíveis |
| F4 | Favoritos, histórico, episódios, progresso e legendas | Persistência após reinício e retomada por episódio |
| F5 | Jellyfin opcional e links de apps oficiais | Adaptadores testados, disponibilidade e fallback claros |
| F6 | Nexo: pareamento LAN e comandos de voz | Autenticação, revogação, rejeição de comandos inválidos |
| F7 | Desempenho, acessibilidade, auditoria e entrega | Checklist validado no aparelho; limitações registradas |

MVP = F0–F3. Segurança e testes desde F0. Aplicar TDD: teste falhando, implementação mínima, refatoração. Commits pequenos e claros.

## Matriz de testes

| ID | Cenário | Resultado esperado |
|---|---|---|
| T01 | ID duplicado no registry | Rejeição determinística |
| T02 | Provedor desabilitado | Não consultado |
| T03 | Timeout ou exceção em um provedor | Outros continuam disponíveis |
| T04 | URI inválida ou host não aprovado | Rejeição antes do playback |
| T05 | Redirecionamento não autorizado | Bloqueio pela política |
| T06 | API offline ou JSON inválido | Cache ou erro amigável |
| T07 | Buscas sucessivas rápidas | Resultado antigo não sobrescreve atual |
| T08 | D-pad e voltar | Foco visível e restaurado |
| T09 | MP4/HLS autorizado | Play, pause, seek quando suportado |
| T10 | Stream indisponível durante reprodução | Estado de erro e opção de retorno |
| T11 | Reinício do app | Favoritos e progresso persistem |
| T12 | Episódios diferentes | Progresso independente |
| T13 | App oficial ausente | Fallback documentado |
| T14 | Nexo não pareado ou revogado | Comando rejeitado |
| T15 | Comando repetido/expirado | Rejeição sem efeito |
| T16 | Cache cheio | Limite respeitado, sem apagar favoritos |
| T17 | Background/foreground | Player e recursos tratados corretamente |
| T18 | Logs e repositório | Sem credenciais, tokens ou dados pessoais desnecessários |

## Verificação e entrega

- Executar testes unitários, integração HTTP simulada, lint e assembleDebug via Gradle; registrar comandos e resultados reais.
- Usar emulador Android TV para UI, mas validar D-pad, áudio, vídeo, rede e ciclo de vida no Fire Stick físico.
- Medir tempo de abertura e início de vídeo em condições documentadas, uso de memória e cache; comparar com metas da ERS.
- Testar catálogo sem credenciais, sem internet e com fonte indisponível. Não confundir metadados com autorização de reprodução.
- Revisar permissões, dependências, segredos e licenças das fontes; registrar pendências e riscos.
- Entregar APK debug, instruções de instalação para o modelo confirmado, README, relatório de testes e ADRs. Não afirmar validação física se ela não ocorreu.

## Riscos

Compatibilidade Fire OS/Compose: spike inicial. Instabilidade de fontes: isolamento e timeouts. Limites de API: cache e paginação. Credenciais embarcadas: proxy opcional se necessário. Integração Nexo: descoberta e transporte autenticado a validar. Catálogo sem vídeo: exibir claramente disponibilidade. Sem licença ou API adequada: não integrar a fonte.
