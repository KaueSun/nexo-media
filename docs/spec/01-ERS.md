# Especificação de Requisitos de Software (ERS)

**Projeto:** Nexo Media (nome provisório) · **Versão:** 0.1

## 1. Objetivo e escopo

Centralizar a descoberta de filmes e séries em uma interface de TV rápida, acessível pelo controle remoto, sem depender do navegador. Reproduzir streams autorizados nativamente e, quando adequado, encaminhar o usuário para aplicativos oficiais. Preparar integração futura com o robô Nexo, sem tornar o robô obrigatório.

**Ator principal:** usuário doméstico do Fire TV. **Atores externos:** serviço de metadados, provedores de mídia autorizados, aplicativo oficial de streaming, servidor pessoal opcional e Nexo (fase futura).

**Fora do MVP:** redistribuição de mídia, obtenção de streams protegidos ou não autorizados, contorno de DRM, cobrança, multiusuário remoto, sincronização em nuvem e publicação comercial. O catálogo não implica licença de reprodução. Não armazenar filmes inteiros por padrão.

## 2. Requisitos funcionais

| ID | Requisito | Prioridade | Aceite |
|---|---|---|---|
| RF01 | Tela inicial com trilhos de títulos | P0 | Navegação D-pad sem toque; título abre detalhes |
| RF02 | Busca por nome de filme/série | P0 | Resultados relevantes e estados vazio/erro/carregando |
| RF03 | Detalhes: capa, sinopse, ano e disponibilidade | P0 | Metadados não são confundidos com acesso ao vídeo |
| RF04 | Catálogo remoto (TMDB, sujeito aos termos) e cache | P0 | Mock offline funciona; API real com configuração válida |
| RF05 | Registro modular de provedores | P0 | Ativar/desativar adaptador sem alterar UI ou player |
| RF06 | Reprodução nativa de mídia autorizada | P0 | Play, pause, seek quando suportado, voltar; erros compreensíveis |
| RF07 | Tratamento de fonte indisponível | P0 | Não trava; exibe indisponibilidade e alternativas legítimas quando houver |
| RF08 | Favoritos persistentes | P1 | Permanecem após reiniciar o app |
| RF09 | Histórico e retomada | P1 | Retoma posição salva quando o stream permitir |
| RF10 | Séries, temporadas e episódios | P1 | Seleciona episódio e salva progresso individual |
| RF11 | Áudio e legendas | P1 | Seletor visível quando houver faixas suportadas |
| RF12 | Disponibilidade externa | P1 | Abre app oficial/loja quando suportado; nunca promete reprodução externa |
| RF13 | Biblioteca pessoal opcional | P1 | Integra serviço autorizado, como Jellyfin, se configurado |
| RF14 | Configurações e estado dos provedores | P1 | Habilita/desabilita e apresenta estado sem expor segredos |
| RF15 | Comandos do Nexo pela LAN | P2 | Pareamento explícito, comandos autenticados e resposta de estado |
| RF16 | Recomendações simples | P2 | Baseadas no histórico local e preferências; opção de limpar dados |
| RF17 | Controle de volume via Nexo | P2 | Apenas se API/permissões do dispositivo permitirem; caso contrário informar limitação |

P0 = MVP; P1 = pós-MVP; P2 = expansão.

## 3. Requisitos não funcionais

| ID | Meta inicial verificável |
|---|---|
| RNF01 | App Android compatível com API 30 como alvo inicial de execução; confirmar requisitos das dependências e do aparelho. |
| RNF02 | Interface TV landscape; foco visível, ordem previsível, botão voltar consistente e restauração do foco. |
| RNF03 | Meta de primeira tela utilizável em até 3 s com cache aquecido; medir no Fire Stick físico, sem prometer resultado antecipadamente. |
| RNF04 | Evitar bloqueio da thread de UI; paginação, cache de imagens e cancelamento de consultas obsoletas. |
| RNF05 | Iniciar reprodução em até 5 s em cenário de teste controlado, com fonte e rede estáveis; registrar p50/p95 e condições. |
| RNF06 | Uma falha em provedor não pode interromper catálogo, favoritos ou demais provedores. |
| RNF07 | HTTPS para fontes remotas; timeouts, limites de resposta, validação de URIs e logs sem tokens. |
| RNF08 | Persistência local com Room; segredos do usuário protegidos por mecanismo apoiado no Android Keystore quando aplicável. |
| RNF09 | Cache limitado e configurável (meta inicial: 100 MB de imagens/metadados; buffer de mídia gerenciado separadamente). |
| RNF10 | Sem coleta remota de histórico por padrão; permitir limpar histórico/cache e revogar pareamento. |
| RNF11 | Testes automatizados para regras de domínio e contratos; integração e navegação validadas antes de cada release. |
| RNF12 | Atribuição, uso de imagens, links e metadados conforme termos dos fornecedores; autorização de reprodução verificada por provedor. |

## 4. Casos de uso

**UC01 — Descobrir título:** abrir home → navegar ou pesquisar → selecionar → consultar disponibilidade → exibir fontes. Alternativa: serviço fora do ar → catálogo em cache ou mensagem de erro.

**UC02 — Assistir:** escolher fonte autorizada → resolver disponibilidade → abrir player nativo ou aplicativo oficial → controlar mídia. Alternativas: stream incompatível, assinatura exigida, app ausente, timeout → informar ação possível sem travar.

**UC03 — Retomar:** abrir histórico → selecionar título/episódio → buscar fonte ainda disponível → iniciar na posição gravada, se suportado.

**UC04 — Configurar provedor:** abrir configurações → habilitar adaptador suportado → validar conexão → atualizar estado. Falha isolada e possibilidade de desabilitar.

**UC05 — Nexo (futuro):** usuário autoriza pareamento → robô envia comando autenticado → app valida comando e contexto → executa ação permitida → devolve status. Sem pareamento válido, rejeitar.

## 5. Critérios gerais de MVP

APK de debug instalável no aparelho confirmado; navegação por controle sem navegador; catálogo com mock e integração opcional real; ao menos uma mídia autorizada de teste reproduzível; falhas de fontes tratadas; testes executados e limitações registradas. O resultado não é um serviço com todos os filmes comerciais gratuitos.
