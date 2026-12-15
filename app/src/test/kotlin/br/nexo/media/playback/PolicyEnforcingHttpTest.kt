package br.nexo.media.playback

import br.nexo.media.domain.PlaybackPolicy
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.atomic.AtomicInteger
import okhttp3.Call
import okhttp3.EventListener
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

    @Test fun `T04 e T05 bloqueiam IP literal antes de conectar inclusive no redirecionamento`() {
        MockWebServer().use { server ->
            server.start()
            MockWebServer().use { other ->
                other.start()
                other.enqueue(MockResponse().setResponseCode(403))
                val forbiddenConnections = AtomicInteger()
                val policy = PlaybackPolicy(emptySet(), approvedCleartextHosts = setOf("localhost"))
                val client = PolicyEnforcingHttp.mediaClient(policy).newBuilder()
                    .eventListener(object : EventListener() {
                        override fun connectStart(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy) {
                            if (inetSocketAddress.port != server.port) forbiddenConnections.incrementAndGet()
                        }
                    })
                    .build()
                val forbidden = server.url("/destino").newBuilder().host("127.0.0.1").port(other.port).build()
                val direct = Request.Builder().url(forbidden).build()
                assertFailsWith<IOException> { client.newCall(direct).execute().close() }
                assertEquals(0, forbiddenConnections.get())
                server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", forbidden))
                val initial = server.url("/inicio").newBuilder().host("localhost").build()
                assertFailsWith<IOException> {
                    client.newCall(Request.Builder().url(initial).build()).execute().close()
                }
                assertEquals(0, forbiddenConnections.get())
                assertEquals(1, server.requestCount)
                assertEquals(0, other.requestCount)
            }
        }
    }

    @Test fun `T05 destino relativo valido preserva a reproducao`() {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", "../video.mp4"))
            server.enqueue(MockResponse().setBody("ok"))
            val policy = PlaybackPolicy(emptySet(), approvedCleartextHosts = setOf(server.hostName))
            val request = Request.Builder().url(server.url("/lista/entrada")).build()
            PolicyEnforcingHttp.mediaClient(policy).newCall(request).execute().use {
                assertEquals(200, it.code)
                assertEquals("/video.mp4", it.request.url.encodedPath)
            }
            assertEquals(2, server.requestCount)
        }
    }
}
