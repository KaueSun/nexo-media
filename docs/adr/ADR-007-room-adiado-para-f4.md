# ADR-007 — Cache em memória no MVP; Room na F4
**Status:** proposta (desvia da DAS §2). O cache do MVP é `InMemoryCatalogCache` (LRU, limite de entradas) atrás da porta `CatalogCache`. Room entra na F4 (favoritos/progresso/episódios), onde persistência é requisito (RF08–RF10), e pode então implementar a mesma porta.
**Motivo:** reduzir superfície não verificável (KSP/Room) enquanto o build Android não foi executado. **Consequência:** sem catálogo offline após reiniciar o app (RF04 "mock offline" continua atendido pelo `MockCatalogRemote`).
