package br.nexo.media.domain

import kotlinx.coroutines.CancellationException

interface CatalogRemote {
    suspend fun trending(): List<CatalogItem>
    suspend fun search(query: String): List<CatalogItem>
    suspend fun details(catalogId: String): CatalogItem?
}

data class CachedEntry(val items: List<CatalogItem>, val fetchedAtMs: Long)

interface CatalogCache {
    fun get(key: String): CachedEntry?
    fun put(key: String, items: List<CatalogItem>)
}

/** Cache LRU limitado por número de entradas (RNF09). Favoritos/progresso (F4) ficam fora dele. */
class InMemoryCatalogCache(
    private val maxEntries: Int = 64,
    private val clock: () -> Long = System::currentTimeMillis,
) : CatalogCache {
    private val map = object : LinkedHashMap<String, CachedEntry>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedEntry>?): Boolean = size > maxEntries
    }

    init { require(maxEntries > 0) }

    override fun get(key: String): CachedEntry? = synchronized(map) { map[key] }
    override fun put(key: String, items: List<CatalogItem>) { synchronized(map) { map[key] = CachedEntry(items, clock()) } }
    fun size(): Int = synchronized(map) { map.size }
}

sealed interface CatalogResult<out T> {
    data class Success<T>(val value: T, val fromCache: Boolean = false) : CatalogResult<T>
    data class Failure(val message: String) : CatalogResult<Nothing>
}

/** Busca remota; em falha (rede, JSON inválido, etc.) usa o cache; sem cache, erro amigável. */
class CatalogRepository(
    private val remote: CatalogRemote,
    private val cache: CatalogCache,
) {
    suspend fun trending(): CatalogResult<List<CatalogItem>> = load("trending") { remote.trending() }

    suspend fun search(query: String): CatalogResult<List<CatalogItem>> {
        val q = query.trim()
        return load("search:${q.lowercase()}") { remote.search(q) }
    }

    suspend fun details(catalogId: String): CatalogResult<CatalogItem> {
        val r = load("item:$catalogId") { listOfNotNull(remote.details(catalogId)).also { if (it.isEmpty()) throw NoSuchElementException() } }
        return when (r) {
            is CatalogResult.Success -> CatalogResult.Success(r.value.first(), r.fromCache)
            is CatalogResult.Failure -> CatalogResult.Failure(r.message)
        }
    }

    private suspend fun load(key: String, fetch: suspend () -> List<CatalogItem>): CatalogResult<List<CatalogItem>> =
        try {
            val items = fetch()
            cache.put(key, items)
            CatalogResult.Success(items, fromCache = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            cache.get(key)?.let { CatalogResult.Success(it.items, fromCache = true) }
                ?: CatalogResult.Failure(
                    if (e is NoSuchElementException) "Título não encontrado."
                    else "Não foi possível carregar o catálogo agora. Verifique a conexão e tente de novo."
                )
        }
}
