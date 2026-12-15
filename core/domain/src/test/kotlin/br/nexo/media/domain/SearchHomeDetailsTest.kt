package br.nexo.media.domain

import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch

class SearchUseCaseTest {
    @Test fun `T07 resultado antigo nao sobrescreve o atual`() = runSuspend {
        val remote = FakeCatalogRemote(onSearch = { q ->
            if (q == "a") { delay(300); listOf(item("antigo")) } else { delay(20); listOf(item("novo")) }
        })
        val useCase = SearchUseCase(CatalogRepository(remote, InMemoryCatalogCache()), debounceMs = 10)
        val queries = MutableSharedFlow<String>(extraBufferCapacity = 8)
        val states = CopyOnWriteArrayList<SearchState>()
        val job = launch { useCase.observe(queries).collect { states.add(it) } }
        delay(50)
        queries.emit("a")
        delay(60)
        queries.emit("ab")
        delay(600)
        job.cancel()
        val results = states.filterIsInstance<SearchState.Results>()
        assertTrue(results.none { r -> r.items.any { it.catalogId == "antigo" } }, "resultado antigo vazou: $states")
        assertEquals("novo", results.last().items.single().catalogId)
        assertIs<SearchState.Results>(states.last())
    }

    @Test fun `consulta vazia volta ao estado Idle`() = runSuspend {
        val useCase = SearchUseCase(CatalogRepository(FakeCatalogRemote(), InMemoryCatalogCache()), debounceMs = 0)
        assertEquals(listOf<SearchState>(SearchState.Idle), useCase.observe(flowOf("   ")).toList())
    }

    @Test fun `sem resultados vira Empty e falha vira Error`() = runSuspend {
        val empty = SearchUseCase(CatalogRepository(FakeCatalogRemote(), InMemoryCatalogCache()), debounceMs = 0)
        assertIs<SearchState.Empty>(empty.observe(flowOf("zzz")).toList().last())
        val failing = SearchUseCase(CatalogRepository(FakeCatalogRemote(onSearch = { throw IOException() }), InMemoryCatalogCache()), debounceMs = 0)
        assertIs<SearchState.Error>(failing.observe(flowOf("zzz")).toList().last())
    }
}

class HomeUseCaseTest {
    @Test fun `monta trilhos por tipo e descarta trilhos vazios`() = runSuspend {
        val remote = FakeCatalogRemote(onTrending = { listOf(item("f1", type = MediaType.MOVIE), item("s1", type = MediaType.SERIES)) })
        val r = assertIs<CatalogResult.Success<HomeContent>>(HomeUseCase(CatalogRepository(remote, InMemoryCatalogCache())).load())
        assertEquals(listOf("Em alta", "Filmes", "Séries"), r.value.rows.map { it.title })
        val onlyMovies = FakeCatalogRemote(onTrending = { listOf(item("f1")) })
        val r2 = assertIs<CatalogResult.Success<HomeContent>>(HomeUseCase(CatalogRepository(onlyMovies, InMemoryCatalogCache())).load())
        assertEquals(listOf("Em alta", "Filmes"), r2.value.rows.map { it.title })
    }

    @Test fun `falha sem cache vira Failure`() = runSuspend {
        val remote = FakeCatalogRemote(onTrending = { throw IOException() })
        assertIs<CatalogResult.Failure>(HomeUseCase(CatalogRepository(remote, InMemoryCatalogCache())).load())
    }
}

class DetailsUseCaseTest {
    private val offer = Offer("o1", "ok", "Oferta")

    @Test fun `RF03 titulo so de catalogo nao tem ofertas`() = runSuspend {
        val registry = ProviderRegistry().apply { register(FakeProvider("ok")) }
        val repo = CatalogRepository(FakeCatalogRemote(onDetails = { item("c1") }), InMemoryCatalogCache())
        val c = assertIs<DetailsResult.Loaded>(DetailsUseCase(repo, registry).load("c1")).content
        assertTrue(c.offers.isEmpty())
        assertEquals(false, c.anyProviderFailed)
    }

    @Test fun `ofertas aparecem e falha de um provedor nao derruba os detalhes`() = runSuspend {
        val registry = ProviderRegistry().apply {
            register(FakeProvider("ok", onAvailability = { ProviderAvailability.Available(listOf(offer)) }))
            register(FakeProvider("ruim", onAvailability = { error("x") }))
            register(FakeProvider("pago", onAvailability = { ProviderAvailability.SubscriptionRequired }))
        }
        val repo = CatalogRepository(FakeCatalogRemote(onDetails = { item("c1") }), InMemoryCatalogCache())
        val c = assertIs<DetailsResult.Loaded>(DetailsUseCase(repo, registry).load("c1")).content
        assertEquals(listOf(offer), c.offers)
        assertTrue(c.anyProviderFailed)
        assertEquals(listOf("pago"), c.subscriptionProviders)
    }

    @Test fun `titulo inexistente vira Failed`() = runSuspend {
        val repo = CatalogRepository(FakeCatalogRemote(), InMemoryCatalogCache())
        assertIs<DetailsResult.Failed>(DetailsUseCase(repo, ProviderRegistry()).load("nada"))
    }
}

class MockCatalogRemoteTest {
    private val mock = MockCatalogRemote()

    @Test fun `catalogo mock tem ids unicos e itens suficientes`() = runSuspend {
        val all = mock.trending()
        assertTrue(all.size >= 10)
        assertEquals(all.size, all.map { it.catalogId }.toSet().size)
    }

    @Test fun `busca ignora acentos e caixa`() = runSuspend {
        assertTrue(mock.search("MARE").any { it.title.contains("Maré") })
        assertTrue(mock.search("zzzzzz").isEmpty())
    }

    @Test fun `detalhes de id conhecido e desconhecido`() = runSuspend {
        val id = mock.trending().first().catalogId
        assertEquals(id, mock.details(id)?.catalogId)
        assertEquals(null, mock.details("nao-existe"))
    }
}
