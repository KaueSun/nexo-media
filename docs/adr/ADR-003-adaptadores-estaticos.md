# ADR-003 — Provedores como adaptadores estáticos
**Status:** aceita. Sem scripts/APKs baixados em tempo de execução. `ProviderRegistry` isola falhas (timeout por provedor, `supervisorScope`, semáforo de concorrência, mensagens genéricas sem detalhes do adaptador). Testes T01–T03.
