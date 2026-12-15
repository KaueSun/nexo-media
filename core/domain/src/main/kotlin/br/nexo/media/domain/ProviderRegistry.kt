package br.nexo.media.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeout

class DuplicateProviderException(id: String) : IllegalArgumentException("Provedor já registrado: $id")

data class ProviderOutcome(val providerId: String, val availability: ProviderAvailability)

/**
 * Lista explícita de adaptadores. Consultas em paralelo com concorrência limitada, timeout por
 * provedor e falhas isoladas: nenhum provedor consegue derrubar os demais nem o catálogo.
 * Mensagens de falha são genéricas de propósito (nada de detalhes/tokens vindos do adaptador).
 */
class ProviderRegistry(
    private val timeoutMs: Long = 5_000,
    maxConcurrency: Int = 4,
) {
    private class Entry(val provider: ContentProvider, @Volatile var enabled: Boolean)

    private val entries = LinkedHashMap<String, Entry>()
    private val gate = Semaphore(maxConcurrency)

    fun register(provider: ContentProvider, enabled: Boolean = true) {
        require(provider.id.isNotBlank()) { "id de provedor vazio" }
        synchronized(entries) {
            if (entries.containsKey(provider.id)) throw DuplicateProviderException(provider.id)
            entries[provider.id] = Entry(provider, enabled)
        }
    }

    fun setEnabled(id: String, enabled: Boolean): Boolean = synchronized(entries) {
        entries[id]?.let { it.enabled = enabled; true } ?: false
    }

    fun isEnabled(id: String): Boolean = synchronized(entries) { entries[id]?.enabled == true }

    fun providerIds(): List<String> = synchronized(entries) { entries.keys.toList() }

    private fun enabledProviders(): List<ContentProvider> =
        synchronized(entries) { entries.values.filter { it.enabled }.map { it.provider } }

    /** Consulta somente provedores habilitados; a ordem do resultado segue a ordem de registro. */
    suspend fun availability(key: MediaKey): List<ProviderOutcome> = supervisorScope {
        enabledProviders()
            .map { p -> async { gate.withPermit { ProviderOutcome(p.id, safeAvailability(p, key)) } } }
            .awaitAll()
    }

    suspend fun resolve(providerId: String, offerId: String): PlaybackResult {
        val provider = synchronized(entries) { entries[providerId]?.takeIf { it.enabled }?.provider }
            ?: return PlaybackResult.Unavailable("Fonte desativada ou inexistente.")
        return try {
            withTimeout(timeoutMs) { provider.resolve(offerId) }
        } catch (e: TimeoutCancellationException) {
            PlaybackResult.Unavailable("A fonte demorou demais para responder.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            PlaybackResult.Unavailable("A fonte falhou ao preparar a reprodução.")
        }
    }

    private suspend fun safeAvailability(p: ContentProvider, key: MediaKey): ProviderAvailability = try {
        withTimeout(timeoutMs) { p.availability(key) }
    } catch (e: TimeoutCancellationException) {
        ProviderAvailability.TemporaryError("Tempo esgotado.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ProviderAvailability.TemporaryError("Falha temporária na fonte.")
    }
}
