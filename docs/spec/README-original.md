# Nexo Media — documentação inicial

**Versão:** 0.1 · **Data:** 14/12/2026 · **Nome provisório:** Nexo Media

Aplicativo independente de entretenimento para Amazon Fire TV Stick, com interface para controle remoto, catálogo unificado, reprodução nativa de mídias autorizadas e integração opcional futura com o robô Nexo.

## Documentos

1. `01-ERS.md` — Especificação de Requisitos de Software (SRS/ERS).
2. `02-ARQUITETURA.md` — arquitetura, contratos, dados, segurança e decisões técnicas.
3. `03-IMPLEMENTACAO-TESTES.md` — backlog, fases, estratégia TDD e critérios de entrega.
4. `04-PROMPT-CODEX.md` — prompt completo para iniciar o desenvolvimento.

## Escopo inicial

Fire TV Stick 4K Max (2ª geração, conforme identificação na conversa), Fire OS 8 / Android 11 como alvo de planejamento. Confirmar modelo, versão efetiva do sistema e instalação de APK no aparelho antes de testes físicos. O app deve ser independente do Nexo e funcionar sem ele. Nenhum servidor de vídeo próprio é necessário para o MVP: o aplicativo consome mídia de fontes autorizadas, arquivos de teste ou uma biblioteca pessoal legítima. Metadados de catálogo não dão acesso aos vídeos.

Documentação proposta; código, credenciais, compatibilidade real e testes ainda não implementados ou validados. Não há estimativa comercial nem garantia de cobertura de títulos pagos.
