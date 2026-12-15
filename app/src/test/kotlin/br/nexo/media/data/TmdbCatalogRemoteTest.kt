package br.nexo.media.data

import br.nexo.media.domain.MediaType
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

class TmdbCatalogRemoteTest {
    private fun withServer(block: suspend (MockWebServer, TmdbCatalogRemote) -> Unit) = runBlocking {
        MockWebServer().use { server ->
            server.start()
            block(server, TmdbCatalogRemote("token-de-teste", OkHttpClient(), baseUrl = server.url("/3").toString().trimEnd('/')))
        }
    }

    @Test fun `trending converte filmes e series e ignora pessoas`() = withServer { server, remote ->
        server.enqueue(MockResponse().setBody("""{"results":[
            {"id":1,"media_type":"movie","title":"Filme A","release_date":"2020-05-01","poster_path":"/a.jpg","overview":"x"},
            {"id":2,"media_type":"tv","name":"Série B","first_air_date":"2019-01-01"},
            {"id":3,"media_type":"person","name":"Fulano"}]}"""))
        val items = remote.trending()
        assertEquals(listOf("tmdb:movie:1", "tmdb:tv:2"), items.map { it.catalogId })
        assertEquals(MediaType.SERIES, items[1].type)
        assertEquals(2020, items[0].year)
        assertEquals("https://image.tmdb.org/t/p/w342/a.jpg", items[0].posterUrl)
        val req = server.takeRequest()
        assertEquals("Bearer token-de-teste", req.getHeader("Authorization"))
        assertEquals(false, req.path!!.contains("token-de-teste"))
    }

    @Test fun `T06 JSON invalido lanca SerializationException`() {
        assertFailsWith<SerializationException> {
            withServer { server, remote -> server.enqueue(MockResponse().setBody("{nao e json")); remote.trending() }
        }
    }

    @Test fun `T06 HTTP 401 lanca IOException`() {
        assertFailsWith<IOException> {
            withServer { server, remote -> server.enqueue(MockResponse().setResponseCode(401)); remote.search("x") }
        }
    }

    @Test fun `details rejeita ids fora do formato tmdb`() = withServer { _, remote ->
        assertNull(remote.details("demo-bbb"))
        assertNull(remote.details("tmdb:person:1"))
        assertNull(remote.details("tmdb:movie:abc"))
    }

    @Test fun `T06 corpo maior que 2 MiB e rejeitado antes do parsing`() {
        assertFailsWith<IOException> {
            withServer { server, remote ->
                server.enqueue(MockResponse().setBody(" ".repeat(2 * 1024 * 1024 + 1)))
                remote.trending()
            }
        }
    }
}
