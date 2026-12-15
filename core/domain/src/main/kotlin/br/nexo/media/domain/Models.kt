package br.nexo.media.domain

enum class MediaType { MOVIE, SERIES }

/** Metadado de catálogo. Existir aqui NÃO significa que haja vídeo disponível (ADR-002). */
data class CatalogItem(
    val catalogId: String,
    val type: MediaType,
    val title: String,
    val year: Int?,
    val synopsis: String,
    val posterUrl: String? = null,
)

data class MediaKey(
    val catalogId: String,
    val season: Int? = null,
    val episode: Int? = null,
)

/** Uma forma concreta de assistir, oferecida por um provedor. */
data class Offer(
    val offerId: String,
    val providerId: String,
    val label: String,
    val attribution: String? = null,
)

sealed interface ProviderAvailability {
    data class Available(val offers: List<Offer>) : ProviderAvailability
    data object SubscriptionRequired : ProviderAvailability
    data object Unavailable : ProviderAvailability
    data class TemporaryError(val reason: String) : ProviderAvailability
}

sealed interface PlaybackResult {
    data class Native(val uri: String, val mimeType: String?) : PlaybackResult
    data class OfficialApp(val approvedUri: String) : PlaybackResult
    data class Unavailable(val reason: String) : PlaybackResult
}

/** Contrato comum de provedores (adaptadores estáticos, compilados e revisados — ADR-003). */
interface ContentProvider {
    val id: String
    suspend fun availability(key: MediaKey): ProviderAvailability
    suspend fun resolve(offerId: String): PlaybackResult
}
