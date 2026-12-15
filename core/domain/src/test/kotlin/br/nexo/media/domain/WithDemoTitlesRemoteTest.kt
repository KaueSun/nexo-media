package br.nexo.media.domain

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class WithDemoTitlesRemoteTest {
    private val tmdb = FakeCatalogRemote(
        onTrending = { listOf(item("tmdb:movie:1")) },
        onSearch = { listOf(item("tmdb:movie:2")) },
        onDetails = { id -> item(id) },
    )
    private val remote = WithDemoTitlesRemote(tmdb)

    @Test fun `trending traz os titulos demo antes dos remotos`() = runSuspend {
        val ids = remote.trending().map { it.catalogId }
        assertTrue(ids.first().startsWith("demo-"))
        assertEquals("tmdb:movie:1", ids.last())
        assertTrue(ids.none { it.startsWith("mock-") })
    }

    @Test fun `busca mistura demo e remoto`() = runSuspend {
        val ids = remote.search("sintel").map { it.catalogId }
        assertEquals(listOf("demo-sintel", "tmdb:movie:2"), ids)
    }

    @Test fun `detalhes roteiam pelo prefixo`() = runSuspend {
        assertEquals("demo-bbb", remote.details("demo-bbb")?.catalogId)
        assertEquals("tmdb:movie:9", remote.details("tmdb:movie:9")?.catalogId)
        assertEquals(1, tmdb.calls.get())
    }

    @Test fun `falha do remoto se propaga para o repositorio decidir`() = runSuspend {
        val failing = WithDemoTitlesRemote(FakeCatalogRemote(onTrending = { throw IOException() }))
        assertFailsWith<IOException> { failing.trending() }
    }
}
