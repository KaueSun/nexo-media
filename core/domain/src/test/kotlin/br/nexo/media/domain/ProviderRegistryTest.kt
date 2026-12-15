package br.nexo.media.domain

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay

class ProviderRegistryTest {
    private val key = MediaKey("c1")
    private val offer = Offer("o1", "ok", "Oferta")

    @Test
    fun `T01 id duplicado e rejeitado de forma deterministica`() {
        val registry = ProviderRegistry()
        registry.register(FakeProvider("a"))
        val e = assertFailsWith<DuplicateProviderException> { registry.register(FakeProvider("a")) }
        assertTrue(e.message!!.contains("a"))
        assertEquals(listOf("a"), registry.providerIds())
    }

    @Test
    fun `T02 provedor desabilitado nao e consultado`() = runSuspend {
        val off = FakeProvider("off")
        val registry = ProviderRegistry()
        registry.register(off, enabled = false)
        assertTrue(registry.availability(key).isEmpty())
        assertEquals(0, off.availabilityCalls.get())
        registry.setEnabled("off", true)
        assertEquals(1, registry.availability(key).size)
        assertEquals(1, off.availabilityCalls.get())
    }

    @Test
    fun `T03 timeout em um provedor nao afeta os outros`() = runSuspend {
        val slow = FakeProvider("slow", onAvailability = { delay(10_000); ProviderAvailability.Unavailable })
        val good = FakeProvider("good", onAvailability = { ProviderAvailability.Available(listOf(offer)) })
        val registry = ProviderRegistry(timeoutMs = 100)
        registry.register(slow)
        registry.register(good)
        val started = System.nanoTime()
        val outcomes = registry.availability(key)
        val elapsedMs = (System.nanoTime() - started) / 1_000_000
        assertTrue(elapsedMs < 3_000, "demorou $elapsedMs ms")
        assertIs<ProviderAvailability.TemporaryError>(outcomes.first { it.providerId == "slow" }.availability)
        assertIs<ProviderAvailability.Available>(outcomes.first { it.providerId == "good" }.availability)
    }

    @Test
    fun `T03 excecao em um provedor e isolada e nao vaza detalhes`() = runSuspend {
        val bad = FakeProvider("bad", onAvailability = { error("token-secreto-123") })
        val good = FakeProvider("good", onAvailability = { ProviderAvailability.Available(listOf(offer)) })
        val registry = ProviderRegistry()
        registry.register(bad)
        registry.register(good)
        val outcomes = registry.availability(key)
        val badResult = outcomes.first { it.providerId == "bad" }.availability
        assertIs<ProviderAvailability.TemporaryError>(badResult)
        assertTrue(!badResult.reason.contains("token-secreto"))
        assertIs<ProviderAvailability.Available>(outcomes.first { it.providerId == "good" }.availability)
    }

    @Test
    fun `resultados seguem a ordem de registro`() = runSuspend {
        val registry = ProviderRegistry()
        listOf("z", "a", "m").forEach { registry.register(FakeProvider(it)) }
        assertEquals(listOf("z", "a", "m"), registry.availability(key).map { it.providerId })
    }

    @Test
    fun `concorrencia respeita o limite configurado`() = runSuspend {
        val running = AtomicInteger(0)
        val peak = AtomicInteger(0)
        val registry = ProviderRegistry(timeoutMs = 2_000, maxConcurrency = 2)
        repeat(6) { i ->
            registry.register(FakeProvider("p$i", onAvailability = {
                val now = running.incrementAndGet()
                peak.updateAndGet { maxOf(it, now) }
                delay(40)
                running.decrementAndGet()
                ProviderAvailability.Unavailable
            }))
        }
        assertEquals(6, registry.availability(key).size)
        assertTrue(peak.get() <= 2, "pico ${peak.get()}")
    }

    @Test
    fun `cancelamento do chamador cancela os provedores`() = runSuspend {
        val cancelled = AtomicBoolean(false)
        val registry = ProviderRegistry(timeoutMs = 30_000)
        registry.register(FakeProvider("slow", onAvailability = {
            try { delay(30_000); ProviderAvailability.Unavailable } finally { cancelled.set(true) }
        }))
        val job = async { registry.availability(key) }
        delay(50)
        job.cancel()
        assertFailsWith<CancellationException> { job.await() }
        assertTrue(cancelled.get())
    }

    @Test
    fun `resolve de provedor desabilitado, desconhecido ou com falha vira Unavailable`() = runSuspend {
        val registry = ProviderRegistry()
        registry.register(FakeProvider("off", onResolve = { PlaybackResult.Native("https://x/y.mp4", null) }), enabled = false)
        registry.register(FakeProvider("bad", onResolve = { error("boom") }))
        assertIs<PlaybackResult.Unavailable>(registry.resolve("off", "o"))
        assertIs<PlaybackResult.Unavailable>(registry.resolve("naoexiste", "o"))
        assertIs<PlaybackResult.Unavailable>(registry.resolve("bad", "o"))
    }
}
