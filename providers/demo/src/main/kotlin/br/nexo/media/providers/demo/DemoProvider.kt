package br.nexo.media.providers.demo

import br.nexo.media.domain.ContentProvider
import br.nexo.media.domain.MediaKey
import br.nexo.media.domain.Offer
import br.nexo.media.domain.PlaybackResult
import br.nexo.media.domain.ProviderAvailability

/**
 * Provedor de demonstração: só mídia aberta (Creative Commons) para exercitar o player.
 * Termos/URLs precisam ser reconferidos antes de qualquer release (ver docs/LICENCAS-MIDIA-DEMO.md).
 */
class DemoProvider : ContentProvider {
    override val id: String = ID

    private data class Media(val catalogId: String, val offerId: String, val label: String, val uri: String, val mime: String, val attribution: String)

    private val media = listOf(
        Media(BIG_BUCK_BUNNY_ID, "demo:bbb:mp4", "MP4 720p · amostra de 10 s", "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4", "video/mp4", BBB_CREDIT),
        Media(BIG_BUCK_BUNNY_ID, "demo:bbb:hls", "HLS adaptativo", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", "application/x-mpegURL", BBB_CREDIT),
        Media(SINTEL_ID, "demo:sintel:trailer", "Trailer 480p", "https://download.blender.org/durian/trailer/sintel_trailer-480p.mp4", "video/mp4", SINTEL_CREDIT),
    )

    override suspend fun availability(key: MediaKey): ProviderAvailability {
        if (key.season != null || key.episode != null) return ProviderAvailability.Unavailable
        val offers = media.filter { it.catalogId == key.catalogId }
            .map { Offer(it.offerId, ID, it.label, it.attribution) }
        return if (offers.isEmpty()) ProviderAvailability.Unavailable else ProviderAvailability.Available(offers)
    }

    override suspend fun resolve(offerId: String): PlaybackResult =
        media.firstOrNull { it.offerId == offerId }?.let { PlaybackResult.Native(it.uri, it.mime) }
            ?: PlaybackResult.Unavailable("Oferta desconhecida.")

    companion object {
        const val ID = "demo"
        const val BIG_BUCK_BUNNY_ID = "demo-bbb"
        const val SINTEL_ID = "demo-sintel"
        private const val BBB_CREDIT = "Big Buck Bunny © 2008 Blender Foundation | www.bigbuckbunny.org — CC BY 3.0"
        private const val SINTEL_CREDIT = "Sintel © Blender Foundation | durian.blender.org — CC BY 3.0"

        /** Hosts que a PlaybackPolicy deve aprovar para este provedor. */
        val APPROVED_HOSTS: Set<String> = setOf("download.blender.org", "test-streams.mux.dev", "test-videos.co.uk")
        val ALL_OFFER_IDS: List<String> = listOf("demo:bbb:mp4", "demo:bbb:hls", "demo:sintel:trailer")
    }
}
