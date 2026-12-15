package br.nexo.media.domain

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// ---------- Busca ----------

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Results(val items: List<CatalogItem>, val fromCache: Boolean) : SearchState
    data class Empty(val query: String) : SearchState
    data class Error(val message: String) : SearchState
}

class SearchUseCase(
    private val repository: CatalogRepository,
    private val debounceMs: Long = 300,
) {
    /** flatMapLatest cancela a consulta anterior: um resultado antigo nunca sobrescreve o atual (T07). */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    fun observe(queries: Flow<String>): Flow<SearchState> =
        queries
            .map { it.trim() }
            .distinctUntilChanged()
            .debounce(debounceMs)
            .flatMapLatest { q ->
                if (q.isEmpty()) flowOf<SearchState>(SearchState.Idle)
                else flow<SearchState> {
                    emit(SearchState.Loading)
                    emit(
                        when (val r = repository.search(q)) {
                            is CatalogResult.Success ->
                                if (r.value.isEmpty()) SearchState.Empty(q) else SearchState.Results(r.value, r.fromCache)
                            is CatalogResult.Failure -> SearchState.Error(r.message)
                        }
                    )
                }
            }
}

// ---------- Home ----------

data class CatalogRow(val title: String, val items: List<CatalogItem>)
data class HomeContent(val rows: List<CatalogRow>, val fromCache: Boolean)

class HomeUseCase(private val repository: CatalogRepository) {
    suspend fun load(): CatalogResult<HomeContent> = when (val r = repository.trending()) {
        is CatalogResult.Failure -> r
        is CatalogResult.Success -> {
            val all = r.value
            val rows = listOf(
                CatalogRow("Em alta", all),
                CatalogRow("Filmes", all.filter { it.type == MediaType.MOVIE }),
                CatalogRow("Séries", all.filter { it.type == MediaType.SERIES }),
            ).filter { it.items.isNotEmpty() }
            CatalogResult.Success(HomeContent(rows, r.fromCache), r.fromCache)
        }
    }
}

// ---------- Detalhes ----------

data class DetailsContent(val item: CatalogItem, val outcomes: List<ProviderOutcome>) {
    val offers: List<Offer> get() = outcomes.flatMap { (it.availability as? ProviderAvailability.Available)?.offers.orEmpty() }
    val subscriptionProviders: List<String> get() =
        outcomes.filter { it.availability is ProviderAvailability.SubscriptionRequired }.map { it.providerId }
    val anyProviderFailed: Boolean get() = outcomes.any { it.availability is ProviderAvailability.TemporaryError }
}

sealed interface DetailsResult {
    data class Loaded(val content: DetailsContent) : DetailsResult
    data class Failed(val message: String) : DetailsResult
}

class DetailsUseCase(
    private val repository: CatalogRepository,
    private val registry: ProviderRegistry,
) {
    /** Metadados e disponibilidade são fluxos distintos: falha de provedor não impede mostrar o título. */
    suspend fun load(catalogId: String): DetailsResult =
        when (val r = repository.details(catalogId)) {
            is CatalogResult.Failure -> DetailsResult.Failed(r.message)
            is CatalogResult.Success -> DetailsResult.Loaded(DetailsContent(r.value, registry.availability(MediaKey(catalogId))))
        }
}
