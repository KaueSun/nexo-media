package br.nexo.media.domain

/**
 * Mantém os títulos de demonstração ("demo-*") sempre acessíveis, mesmo quando o catálogo real (TMDB) está ativo,
 * para que o player possa ser exercitado. Falhas do catálogo real se propagam (o repositório decide cache/erro).
 */
class WithDemoTitlesRemote(
    private val delegate: CatalogRemote,
    private val demo: CatalogRemote = MockCatalogRemote(),
) : CatalogRemote {
    private fun List<CatalogItem>.demoOnly() = filter { it.catalogId.startsWith(DEMO_PREFIX) }

    override suspend fun trending(): List<CatalogItem> = demo.trending().demoOnly() + delegate.trending()
    override suspend fun search(query: String): List<CatalogItem> = demo.search(query).demoOnly() + delegate.search(query)
    override suspend fun details(catalogId: String): CatalogItem? =
        if (catalogId.startsWith(DEMO_PREFIX)) demo.details(catalogId) else delegate.details(catalogId)

    private companion object { const val DEMO_PREFIX = "demo-" }
}
