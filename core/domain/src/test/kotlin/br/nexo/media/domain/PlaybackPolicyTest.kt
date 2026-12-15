package br.nexo.media.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PlaybackPolicyTest {
    private val policy = PlaybackPolicy(
        approvedHttpsHosts = setOf("media.example.org"),
        approvedCleartextHosts = setOf("192.168.0.10"),
        approvedAppHosts = setOf("loja.example.org"),
        allowedAppSchemes = setOf("https"),
    )
    private fun rejected(raw: String) = assertIs<PlaybackPolicy.Decision.Rejected>(policy.checkMediaUri(raw), raw)
    private fun allowed(raw: String) = assertEquals(PlaybackPolicy.Decision.Allowed, policy.checkMediaUri(raw), raw)

    @Test fun `T04 https em host aprovado e permitido`() {
        allowed("https://media.example.org/video.mp4")
        allowed("HTTPS://Media.Example.Org/video.mp4")
    }

    @Test fun `T04 host nao aprovado e rejeitado`() {
        rejected("https://evil.example.com/video.mp4")
        rejected("https://media.example.org.evil.com/video.mp4")
        rejected("https://evil.com/x@media.example.org")
    }

    @Test fun `T04 http so em host de rede local explicitamente cadastrado`() {
        rejected("http://media.example.org/video.mp4")
        allowed("http://192.168.0.10:8096/video.mp4")
        rejected("http://192.168.0.11:8096/video.mp4")
    }

    @Test fun `T04 esquemas perigosos e URIs malformadas sao rejeitados`() {
        listOf(
            "file:///sdcard/x.mp4", "content://media/x", "javascript:alert(1)", "ftp://media.example.org/x",
            "intent://x#Intent;end", "", "   ", "not a uri", "https://", "//media.example.org/x", "/relativo/x.mp4",
        ).forEach(::rejected)
    }

    @Test fun `T04 credenciais embutidas na URI sao rejeitadas`() {
        rejected("https://user:senha@media.example.org/video.mp4")
    }

    @Test fun `T05 redirecionamento para host aprovado e permitido`() {
        assertEquals(
            PlaybackPolicy.Decision.Allowed,
            policy.checkRedirect("https://media.example.org/a", "https://media.example.org/b"),
        )
    }

    @Test fun `T05 redirecionamento para host nao autorizado e bloqueado`() {
        assertIs<PlaybackPolicy.Decision.Rejected>(
            policy.checkRedirect("https://media.example.org/a", "https://evil.example.com/b"),
        )
    }

    @Test fun `T05 downgrade https para http e bloqueado mesmo em host cadastrado`() {
        assertIs<PlaybackPolicy.Decision.Rejected>(
            policy.checkRedirect("https://media.example.org/a", "http://192.168.0.10/b"),
        )
    }

    @Test fun `app oficial exige esquema e host aprovados`() {
        assertEquals(PlaybackPolicy.Decision.Allowed, policy.check(PlaybackResult.OfficialApp("https://loja.example.org/app")))
        assertIs<PlaybackPolicy.Decision.Rejected>(policy.check(PlaybackResult.OfficialApp("https://evil.example.com/app")))
        assertIs<PlaybackPolicy.Decision.Rejected>(policy.check(PlaybackResult.OfficialApp("amzn://apps/android?p=x")))
    }

    @Test fun `check valida o descritor Native`() {
        assertEquals(PlaybackPolicy.Decision.Allowed, policy.check(PlaybackResult.Native("https://media.example.org/a.m3u8", "application/x-mpegURL")))
        assertIs<PlaybackPolicy.Decision.Rejected>(policy.check(PlaybackResult.Native("https://evil.example.com/a.mp4", null)))
    }
}

class PlaybackPolicyHostTest {
    private val policy = PlaybackPolicy(approvedHttpsHosts = setOf("media.example.org"), approvedCleartextHosts = setOf("192.168.0.10"))

    @Test fun `isHostApproved cobre hosts https e de rede local, ignorando caixa`() {
        assertEquals(true, policy.isHostApproved("MEDIA.example.org"))
        assertEquals(true, policy.isHostApproved("192.168.0.10"))
        assertEquals(false, policy.isHostApproved("evil.example.com"))
        assertEquals(false, policy.isHostApproved(""))
    }
}
