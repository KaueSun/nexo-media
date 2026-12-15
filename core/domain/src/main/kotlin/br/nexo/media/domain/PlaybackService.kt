package br.nexo.media.domain

/** Resultado já validado e seguro para entregar ao player ou ao launcher. */
sealed interface PlaybackDecision {
    data class Ready(val uri: String, val mimeType: String?) : PlaybackDecision
    data class OpenApp(val uri: String) : PlaybackDecision
    data class Unavailable(val message: String) : PlaybackDecision
    data class Blocked(val message: String) : PlaybackDecision
}

/** Provedor resolve a oferta -> política valida -> só então o player recebe o descritor. */
class PlaybackService(
    private val registry: ProviderRegistry,
    private val policy: PlaybackPolicy,
) {
    suspend fun prepare(providerId: String, offerId: String): PlaybackDecision =
        when (val result = registry.resolve(providerId, offerId)) {
            is PlaybackResult.Unavailable -> PlaybackDecision.Unavailable(result.reason)
            is PlaybackResult.Native -> when (policy.check(result)) {
                PlaybackPolicy.Decision.Allowed -> PlaybackDecision.Ready(result.uri, result.mimeType)
                is PlaybackPolicy.Decision.Rejected -> PlaybackDecision.Blocked(BLOCKED_MESSAGE)
            }
            is PlaybackResult.OfficialApp -> when (policy.check(result)) {
                PlaybackPolicy.Decision.Allowed -> PlaybackDecision.OpenApp(result.approvedUri)
                is PlaybackPolicy.Decision.Rejected -> PlaybackDecision.Blocked(BLOCKED_MESSAGE)
            }
        }

    private companion object {
        const val BLOCKED_MESSAGE = "Esta fonte não passou na verificação de segurança e não será reproduzida."
    }
}
