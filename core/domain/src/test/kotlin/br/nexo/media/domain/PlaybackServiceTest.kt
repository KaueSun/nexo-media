package br.nexo.media.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PlaybackServiceTest {
    private val policy = PlaybackPolicy(approvedHttpsHosts = setOf("media.example.org"))

    private fun service(result: PlaybackResult, enabled: Boolean = true): PlaybackService {
        val registry = ProviderRegistry()
        registry.register(FakeProvider("p", onResolve = { result }), enabled)
        return PlaybackService(registry, policy)
    }

    @Test fun `stream permitido vira Ready`() = runSuspend {
        val d = service(PlaybackResult.Native("https://media.example.org/a.mp4", "video/mp4")).prepare("p", "o")
        assertEquals(PlaybackDecision.Ready("https://media.example.org/a.mp4", "video/mp4"), d)
    }

    @Test fun `T04 host nao aprovado e bloqueado antes do playback`() = runSuspend {
        assertIs<PlaybackDecision.Blocked>(service(PlaybackResult.Native("https://evil.example.com/a.mp4", null)).prepare("p", "o"))
    }

    @Test fun `provedor indisponivel ou desabilitado vira Unavailable`() = runSuspend {
        assertIs<PlaybackDecision.Unavailable>(service(PlaybackResult.Unavailable("x")).prepare("p", "o"))
        assertIs<PlaybackDecision.Unavailable>(service(PlaybackResult.Native("https://media.example.org/a.mp4", null), enabled = false).prepare("p", "o"))
    }

    @Test fun `app oficial permitido vira OpenApp`() = runSuspend {
        val p = PlaybackPolicy(approvedHttpsHosts = emptySet(), approvedAppHosts = setOf("loja.example.org"))
        val registry = ProviderRegistry()
        registry.register(FakeProvider("p", onResolve = { PlaybackResult.OfficialApp("https://loja.example.org/x") }))
        assertEquals(PlaybackDecision.OpenApp("https://loja.example.org/x"), PlaybackService(registry, p).prepare("p", "o"))
    }
}
