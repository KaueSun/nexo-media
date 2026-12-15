package br.nexo.media.domain

import java.text.Normalizer
import kotlinx.coroutines.delay

/**
 * Catálogo local de demonstração (funciona sem credenciais e sem internet — RF04).
 * Os títulos "mock-*" são FICTÍCIOS e não têm fonte de vídeo. "demo-*" correspondem a filmes
 * abertos (Blender Foundation, CC BY) servidos pelo provedor de demonstração.
 */
class MockCatalogRemote(private val latencyMs: Long = 0) : CatalogRemote {
    private val items: List<CatalogItem> = listOf(
        CatalogItem("demo-bbb", MediaType.MOVIE, "Big Buck Bunny", 2008, "Um coelho gigante e gentil enfrenta três roedores que o provocam. Curta de animação aberto da Blender Foundation (CC BY 3.0)."),
        CatalogItem("demo-sintel", MediaType.MOVIE, "Sintel", 2010, "Uma jovem guerreira parte em busca do dragão que lhe foi arrancado. Animação aberta da Blender Foundation (CC BY 3.0); aqui, apenas o trailer."),
        CatalogItem("mock-mare-vermelha", MediaType.MOVIE, "Maré Vermelha", 2021, "Um farol abandonado esconde o segredo de uma vila de pescadores. (Título fictício de demonstração.)"),
        CatalogItem("mock-cidade-submersa", MediaType.MOVIE, "Cidade Submersa", 2019, "Quando o nível do mar sobe, uma engenheira volta à cidade onde nasceu. (Título fictício.)"),
        CatalogItem("mock-ultimo-trem", MediaType.MOVIE, "O Último Trem para Lume", 2017, "Passageiros improváveis dividem uma viagem noturna que muda o destino de todos. (Título fictício.)"),
        CatalogItem("mock-jardim-estrelas", MediaType.MOVIE, "Jardim das Estrelas", 2023, "Uma menina descobre que as constelações do quintal respondem quando ela canta. (Título fictício.)"),
        CatalogItem("mock-codigo-aurora", MediaType.SERIES, "Código Aurora", 2022, "Uma equipe de pesquisa decifra sinais vindos do polo sul. 3 temporadas fictícias."),
        CatalogItem("mock-casa-do-lago", MediaType.SERIES, "A Casa do Lago", 2020, "Três gerações de uma família disputam o futuro de uma casa de veraneio. (Série fictícia.)"),
        CatalogItem("mock-plantao-noite", MediaType.SERIES, "Plantão da Noite", 2024, "Histórias cruzadas numa rádio comunitária que nunca sai do ar. (Série fictícia.)"),
        CatalogItem("mock-sertao-digital", MediaType.SERIES, "Sertão Digital", 2018, "Uma cooperativa leva internet e invenção a um povoado esquecido. (Série fictícia.)"),
        CatalogItem("mock-ilhas-vento", MediaType.MOVIE, "Ilhas do Vento", 2016, "Um velejador solitário reencontra a irmã num arquipélago remoto. (Título fictício.)"),
        CatalogItem("mock-oficina-sonhos", MediaType.MOVIE, "Oficina de Sonhos", 2015, "Um relojoeiro conserta brinquedos e, sem querer, memórias. (Título fictício.)"),
    )

    override suspend fun trending(): List<CatalogItem> { pause(); return items }

    override suspend fun search(query: String): List<CatalogItem> {
        pause()
        val q = norm(query)
        if (q.isBlank()) return emptyList()
        return items.filter { norm(it.title).contains(q) || norm(it.synopsis).contains(q) }
    }

    override suspend fun details(catalogId: String): CatalogItem? { pause(); return items.firstOrNull { it.catalogId == catalogId } }

    private suspend fun pause() { if (latencyMs > 0) delay(latencyMs) }

    private fun norm(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase().trim()
}
