package br.nexo.media.domain

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking

/** Executa um teste suspenso devolvendo Unit (JUnit exige retorno void). */
fun runSuspend(block: suspend CoroutineScope.() -> Unit) {
    runBlocking { block() }
}

class FakeProvider(
    override val id: String,
    private val onAvailability: suspend (MediaKey) -> ProviderAvailability = { ProviderAvailability.Unavailable },
    private val onResolve: suspend (String) -> PlaybackResult = { PlaybackResult.Unavailable("sem oferta") },
) : ContentProvider {
    val availabilityCalls = AtomicInteger(0)

    override suspend fun availability(key: MediaKey): ProviderAvailability {
        availabilityCalls.incrementAndGet()
        return onAvailability(key)
    }

    override suspend fun resolve(offerId: String): PlaybackResult = onResolve(offerId)
}

class FakeCatalogRemote(
    private val onTrending: suspend () -> List<CatalogItem> = { emptyList() },
    private val onSearch: suspend (String) -> List<CatalogItem> = { emptyList() },
    private val onDetails: suspend (String) -> CatalogItem? = { null },
) : CatalogRemote {
    val calls = AtomicInteger(0)
    override suspend fun trending(): List<CatalogItem> { calls.incrementAndGet(); return onTrending() }
    override suspend fun search(query: String): List<CatalogItem> { calls.incrementAndGet(); return onSearch(query) }
    override suspend fun details(catalogId: String): CatalogItem? { calls.incrementAndGet(); return onDetails(catalogId) }
}

fun item(id: String, title: String = id, type: MediaType = MediaType.MOVIE) =
    CatalogItem(catalogId = id, type = type, title = title, year = 2020, synopsis = "Sinopse de $title")
