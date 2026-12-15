# Prompt para o Codex — Nexo Media

Atue como engenheiro de software sênior especializado em Android TV, Kotlin, segurança e TDD. Crie um projeto independente, provisoriamente chamado Nexo Media, para Amazon Fire TV Stick 4K Max. Não modifique o repositório do robô Nexo. Leia os documentos ERS, arquitetura e plano de testes anexos antes de implementar. Registre alterações de decisões em ADRs.

## Objetivo
Criar uma central de entretenimento nativa com interface de streaming, navegação pelo controle remoto, catálogo unificado, reprodução de mídias autorizadas e integração futura com Nexo. Não depender de Chrome nem armazenar filmes completos. Separar catálogo, disponibilidade e playback.

## Requisitos técnicos
- Kotlin, Android SDK, Gradle, Compose para TV, MVVM, StateFlow, coroutines, Media3 ExoPlayer, Room e HTTP client. Verifique versões compatíveis com Fire OS 8/API 30 e com as ferramentas locais. Não depender de Google Play Services.
- Arquitetura modular, com domínio independente, catálogo/cache, registry de provedores, adaptadores estáticos, player, UI e integração futura com Nexo. Cada provedor deve implementar contrato comum de disponibilidade e resolução de mídia; falhas, timeouts e desabilitação não podem quebrar outros provedores.
- Home, pesquisa, detalhes, estados de carregamento/erro, foco visível, D-pad, botão voltar e player nativo. Catálogo mock funcional sem credenciais; TMDB opcional com atribuição adequada. Use mídia de teste autorizada e verifique seus termos; não confunda metadados com vídeo disponível.
- Nenhuma integração que contorne DRM ou restrições. Validar URLs, hosts e redirecionamentos, não executar código remoto, proteger credenciais e limitar cache. Sem servidor obrigatório no MVP. Nexo será opcional, com pareamento e autenticação local em fase posterior.

## Execução
1. Inspecione o ambiente e confirme que o diretório é o projeto novo; não sobrescreva outros projetos. Crie documentação, plano curto, ADRs e backlog priorizado.
2. Implemente F0 e F1 primeiro, com TDD: teste falhando, implementação mínima, refatoração. Crie CI e fixtures locais.
3. Implemente F2 e F3 incrementalmente: catálogo, registry e playback. Use apenas fontes permitidas. Teste erros, isolamento, cancelamento e navegação por controle.
4. Execute os comandos de build, lint e testes disponíveis. Corrija regressões; registre resultados reais, não invente validações. Gere APK debug se o ambiente permitir.
5. Documente instalação, configuração, limitações, decisões e como testar no Fire Stick físico. Entregue estrutura do repositório, resumo de arquivos alterados, comandos, evidências, riscos e próximos passos. Não publique nem faça deploy sem autorização.
6. Após o MVP validado, proponha F4–F7 conforme backlog, sem implementar integração Nexo antes da base estável. Priorize desempenho, simplicidade, segurança e manutenibilidade.

Comece pela F0 e avance nas fases do MVP na medida em que os testes e o ambiente permitirem. Se faltar credencial ou hardware, continue com mock e emulador quando disponível, documentando precisamente o bloqueio. Não declare a aplicação pronta para uso real sem validação no aparelho.
