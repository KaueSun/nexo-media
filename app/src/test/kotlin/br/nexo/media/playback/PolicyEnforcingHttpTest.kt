package br.nexo.media.playback

import br.nexo.media.domain.PlaybackPolicy
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

class PolicyEnforcingHttpTest {
    @Test fun `T04 host nao aprovado e bloqueado`() {
        MockWebServer().use { server ->
            server.start()
            val client = PolicyEnforcingHttp.mediaClient(PlaybackPolicy(approvedHttpsHosts = setOf("so-este.example.org")))
            assertFailsWith<IOException> { client.newCall(Request.Builder().url(server.url("/v.mp4")).build()).execute() }
            assertEquals(0, server.requestCount)
        }
    }

    @Test fun `T05 redirecionamento para host nao autorizado e bloqueado`() {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", "http://evil.invalid/x.mp4"))
            val policy = PlaybackPolicy(approvedHttpsHosts = emptySet(), approvedCleartextHosts = setOf(server.hostName))
            val client = PolicyEnforcingHttp.mediaClient(policy)
            assertFailsWith<IOException> { client.newCall(Request.Builder().url(server.url("/v.mp4")).build()).execute() }
        }
    }

    @Test fun `host de rede local cadastrado e permitido`() {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setBody("ok"))
            val client = PolicyEnforcingHttp.mediaClient(PlaybackPolicy(approvedHttpsHosts = emptySet(), approvedCleartextHosts = setOf(server.hostName)))
            client.newCall(Request.Builder().url(server.url("/v.mp4")).build()).execute().use { assertEquals(200, it.code) }
        }
    }
}
