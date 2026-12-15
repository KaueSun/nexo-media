package br.nexo.media.domain

import java.net.URI
import java.net.URISyntaxException

/**
 * Política de reprodução: valida esquema, host e redirecionamentos ANTES de qualquer playback.
 * - https somente em hosts aprovados (comparação exata, sem curingas);
 * - http somente em hosts de rede local cadastrados explicitamente (nunca cleartext global);
 * - sem credenciais embutidas na URI; redirecionamento nunca rebaixa https -> http.
 */
class PlaybackPolicy(
    approvedHttpsHosts: Set<String>,
    approvedCleartextHosts: Set<String> = emptySet(),
    approvedAppHosts: Set<String> = emptySet(),
    private val allowedAppSchemes: Set<String> = setOf("https"),
) {
    sealed interface Decision {
        data object Allowed : Decision
        data class Rejected(val reason: String) : Decision
    }

    private val httpsHosts = approvedHttpsHosts.mapTo(HashSet()) { it.lowercase() }
    private val cleartextHosts = approvedCleartextHosts.mapTo(HashSet()) { it.lowercase() }
    private val appHosts = approvedAppHosts.mapTo(HashSet()) { it.lowercase() }

    private class Parsed(val scheme: String, val host: String?)

    private fun parse(raw: String): Parsed? {
        if (raw.isBlank()) return null
        val uri = try { URI(raw) } catch (e: URISyntaxException) { return null }
        if (!uri.isAbsolute || uri.userInfo != null) return null
        val scheme = uri.scheme?.lowercase() ?: return null
        return Parsed(scheme, uri.host?.lowercase())
    }

    /** Usado também pela camada de rede (Dns) para nem abrir conexão com hosts desconhecidos. */
    fun isHostApproved(host: String): Boolean = host.lowercase().let { it in httpsHosts || it in cleartextHosts }

    fun checkMediaUri(raw: String): Decision {
        val p = parse(raw) ?: return Decision.Rejected("URI inválida.")
        val host = p.host ?: return Decision.Rejected("URI sem host.")
        return when (p.scheme) {
            "https" ->
                if (host in httpsHosts || host in cleartextHosts) Decision.Allowed
                else Decision.Rejected("Host não aprovado.")
            "http" ->
                if (host in cleartextHosts) Decision.Allowed
                else Decision.Rejected("Conexão sem criptografia não permitida para este host.")
            else -> Decision.Rejected("Esquema não permitido.")
        }
    }

    /** Chamada a cada salto de redirecionamento (o destino já deve estar resolvido/absoluto). */
    fun checkRedirect(from: String, to: String): Decision {
        val f = parse(from)
        val t = parse(to) ?: return Decision.Rejected("Redirecionamento para URI inválida.")
        if (f?.scheme == "https" && t.scheme != "https") return Decision.Rejected("Redirecionamento rebaixa a conexão.")
        return checkMediaUri(to)
    }

    fun checkAppUri(raw: String): Decision {
        val p = parse(raw) ?: return Decision.Rejected("URI inválida.")
        if (p.scheme !in allowedAppSchemes) return Decision.Rejected("Esquema de app não permitido.")
        if (p.scheme == "https" && p.host !in appHosts) return Decision.Rejected("Host de app não aprovado.")
        return Decision.Allowed
    }

    fun check(result: PlaybackResult): Decision = when (result) {
        is PlaybackResult.Native -> checkMediaUri(result.uri)
        is PlaybackResult.OfficialApp -> checkAppUri(result.approvedUri)
        is PlaybackResult.Unavailable -> Decision.Rejected(result.reason)
    }
}
