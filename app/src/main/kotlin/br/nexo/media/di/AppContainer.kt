package br.nexo.media.di

import br.nexo.media.BuildConfig
import br.nexo.media.data.TmdbCatalogRemote
import br.nexo.media.playback.PolicyEnforcingHttp
import br.nexo.media.providers.demo.DemoProvider
import br.nexo.media.domain.CatalogRemote
import br.nexo.media.domain.CatalogRepository
import br.nexo.media.domain.DetailsUseCase
import br.nexo.media.domain.HomeUseCase
import br.nexo.media.domain.InMemoryCatalogCache
import br.nexo.media.domain.MockCatalogRemote
import br.nexo.media.domain.PlaybackPolicy
import br.nexo.media.domain.PlaybackService
import br.nexo.media.domain.ProviderRegistry
import br.nexo.media.domain.SearchUseCase
import br.nexo.media.domain.WithDemoTitlesRemote
import okhttp3.OkHttpClient

/** Injeção manual (ADR: Hilt só se a complexidade justificar). */
class AppContainer {
    private val tmdbActive = BuildConfig.TMDB_READ_TOKEN.isNotBlank()

    private val policy = PlaybackPolicy(approvedHttpsHosts = DemoProvider.APPROVED_HOSTS)

    val registry = ProviderRegistry().apply { register(DemoProvider()) }
    val playbackService = PlaybackService(registry, policy)
    val mediaHttpClient: OkHttpClient = PolicyEnforcingHttp.mediaClient(policy)

    private val remote: CatalogRemote =
        if (tmdbActive) WithDemoTitlesRemote(TmdbCatalogRemote(BuildConfig.TMDB_READ_TOKEN, PolicyEnforcingHttp.apiClient()))
        else MockCatalogRemote(latencyMs = 150)

    private val repository = CatalogRepository(remote, InMemoryCatalogCache())
    val homeUseCase = HomeUseCase(repository)
    val searchUseCase = SearchUseCase(repository)
    val detailsUseCase = DetailsUseCase(repository, registry)

    /** Texto de atribuição exigido pelo TMDB quando a API real está ativa (RNF12). */
    val attribution: String? =
        if (tmdbActive) "Este produto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB."
        else null
    val catalogModeLabel: String = if (tmdbActive) "Catálogo: TMDB" else "Catálogo: demonstração (offline)"
}
