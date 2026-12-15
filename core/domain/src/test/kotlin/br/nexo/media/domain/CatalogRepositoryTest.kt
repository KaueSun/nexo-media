package br.nexo.media.domain

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException

class CatalogRepositoryTest {
    @Test fun `sucesso remoto e guardado em cache`() = runSuspend {
        val cache = InMemoryCatalogCache()
        val repo = CatalogRepository(FakeCatalogRemote(onTrending = { listOf(item("a")) }), cache)
        val r = assertIs<CatalogResult.Success<List<CatalogItem>>>(repo.trending())
        assertEquals(false, r.fromCache)
        assertEquals(listOf("a"), cache.get("trending")!!.items.map { it.catalogId })
    }

    @Test fun `T06 API offline usa cache`() = runSuspend {
        var online = true
        val repo = CatalogRepository(FakeCatalogRemote(onTrending = { if (online) listOf(item("a")) else throw IOException("offline") }), InMemoryCatalogCache())
        repo.trending()
        online = false
        val r = assertIs<CatalogResult.Success<List<CatalogItem>>>(repo.trending())
        assertTrue(r.fromCache)
        assertEquals("a", r.value.single().catalogId)
    }

    @Test fun `T06 API offline sem cache devolve erro amigavel`() = runSuspend {
        val repo = CatalogRepository(FakeCatalogRemote(onTrending = { throw IOException("connect failed 10.0.0.5:443 Bearer abc") }), InMemoryCatalogCache())
        val r = assertIs<CatalogResult.Failure>(repo.trending())
        assertTrue(!r.message.contains("10.0.0.5") && !r.message.contains("Bearer"))
    }

    @Test fun `T06 JSON invalido e tratado como falha`() = runSuspend {
        val repo = CatalogRepository(FakeCatalogRemote(onSearch = { throw IllegalStateException("Unexpected JSON token") }), InMemoryCatalogCache())
        assertIs<CatalogResult.Failure>(repo.search("x"))
    }

    @Test fun `cancelamento nao vira falha`() = runSuspend {
        val repo = CatalogRepository(FakeCatalogRemote(onTrending = { throw CancellationException("cancelado") }), InMemoryCatalogCache())
        assertFailsWith<CancellationException> { repo.trending() }
    }

    @Test fun `busca normaliza a consulta para a chave de cache`() = runSuspend {
        val remote = FakeCatalogRemote(onSearch = { listOf(item("a")) })
        val repo = CatalogRepository(remote, InMemoryCatalogCache())
        repo.search("  Matrix ")
        repo.search("matrix") // continua indo ao remoto (cache e so fallback)
        assertEquals(2, remote.calls.get())
    }

    @Test fun `detalhes inexistentes viram falha`() = runSuspend {
        assertIs<CatalogResult.Failure>(CatalogRepository(FakeCatalogRemote(), InMemoryCatalogCache()).details("nada"))
    }

    @Test fun `T16 cache respeita o limite e descarta o menos usado`() {
        val cache = InMemoryCatalogCache(maxEntries = 3)
        cache.put("k1", listOf(item("1"))); cache.put("k2", listOf(item("2"))); cache.put("k3", listOf(item("3")))
        cache.get("k1") // k1 passa a ser o mais recente
        cache.put("k4", listOf(item("4"))); cache.put("k5", listOf(item("5")))
        assertEquals(3, cache.size())
        assertNull(cache.get("k2")); assertNull(cache.get("k3"))
        assertTrue(cache.get("k1") != null)
    }
}
