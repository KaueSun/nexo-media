package br.nexo.media.providers.demo

import br.nexo.media.domain.MediaKey
import br.nexo.media.domain.MockCatalogRemote
import br.nexo.media.domain.PlaybackDecision
import br.nexo.media.domain.PlaybackPolicy
import br.nexo.media.domain.PlaybackResult
import br.nexo.media.domain.PlaybackService
import br.nexo.media.domain.ProviderAvailability
import br.nexo.media.domain.ProviderRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class DemoProviderTest {
    private val provider = DemoProvider()

    @Test fun `titulo de demonstracao tem ofertas MP4 e HLS com atribuicao`() = runBlocking<Unit> {
        val a = assertIs<ProviderAvailability.Available>(provider.availability(MediaKey(DemoProvider.BIG_BUCK_BUNNY_ID)))
        assertEquals(2, a.offers.size)
        assertTrue(a.offers.all { it.providerId == "demo" && !it.attribution.isNullOrBlank() })
    }

    @Test fun `titulo desconhecido ou episodio fica indisponivel`() = runBlocking<Unit> {
        assertEquals(ProviderAvailability.Unavailable, provider.availability(MediaKey("tmdb:movie:1")))
        assertEquals(ProviderAvailability.Unavailable, provider.availability(MediaKey(DemoProvider.BIG_BUCK_BUNNY_ID, season = 1, episode = 1)))
    }

    @Test fun `oferta desconhecida nao resolve`() = runBlocking<Unit> {
        assertIs<PlaybackResult.Unavailable>(provider.resolve("demo:inexistente"))
    }

    @Test fun `todas as URIs de demonstracao passam na politica com os hosts aprovados`() = runBlocking<Unit> {
        val policy = PlaybackPolicy(approvedHttpsHosts = DemoProvider.APPROVED_HOSTS)
        DemoProvider.ALL_OFFER_IDS.forEach { id ->
            val r = assertIs<PlaybackResult.Native>(provider.resolve(id))
            assertEquals(PlaybackPolicy.Decision.Allowed, policy.check(r), id)
        }
    }

    @Test fun `ponta a ponta mock + registry + politica chega em Ready`() = runBlocking<Unit> {
        val registry = ProviderRegistry().apply { register(provider) }
        val service = PlaybackService(registry, PlaybackPolicy(approvedHttpsHosts = DemoProvider.APPROVED_HOSTS))
        val id = MockCatalogRemote().trending().first { it.catalogId == DemoProvider.BIG_BUCK_BUNNY_ID }.catalogId
        val offers = (registry.availability(MediaKey(id)).single().availability as ProviderAvailability.Available).offers
        offers.forEach { assertIs<PlaybackDecision.Ready>(service.prepare("demo", it.offerId)) }
    }
}
