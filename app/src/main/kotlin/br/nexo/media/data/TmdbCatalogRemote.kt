package br.nexo.media.data

import br.nexo.media.domain.CatalogItem
import br.nexo.media.domain.CatalogRemote
import br.nexo.media.domain.MediaType
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

@Serializable
internal data class TmdbPage(val results: List<TmdbDto> = emptyList())

@Serializable
internal data class TmdbDto(
    val id: Long,
    @SerialName("media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
)

/**
 * Catálogo TMDB (somente metadados — NÃO implica vídeo disponível). Autenticação por Bearer (token de leitura v4),
 * nunca na URL, para não vazar em logs. Respostas limitadas a [MAX_BYTES]. Exige atribuição na UI (ver AppContainer).
 */
class TmdbCatalogRemote(
    private val readToken: String,
    private val client: OkHttpClient,
    private val baseUrl: String = "https://api.themoviedb.org/3",
    private val imageBase: String = "https://image.tmdb.org/t/p/w342",
    private val language: String = "pt-BR",
) : CatalogRemote {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun trending(): List<CatalogItem> =
        json.decodeFromString<TmdbPage>(get("/trending/all/week")).results.mapNotNull { it.toItem(null) }

    override suspend fun search(query: String): List<CatalogItem> =
        json.decodeFromString<TmdbPage>(get("/search/multi", "query" to query, "include_adult" to "false"))
            .results.mapNotNull { it.toItem(null) }

    override suspend fun details(catalogId: String): CatalogItem? {
        val parts = catalogId.split(":")
        if (parts.size != 3 || parts[0] != "tmdb" || parts[1] !in setOf("movie", "tv") || parts[2].toLongOrNull() == null) return null
        return json.decodeFromString<TmdbDto>(get("/${parts[1]}/${parts[2]}")).toItem(parts[1])
    }

    private fun TmdbDto.toItem(typeOverride: String?): CatalogItem? {
        val kind = typeOverride ?: mediaType
        val type = when (kind) { "movie" -> MediaType.MOVIE; "tv" -> MediaType.SERIES; else -> return null }
        val label = title ?: name ?: return null
        return CatalogItem(
            catalogId = "tmdb:$kind:$id",
            type = type,
            title = label,
            year = (releaseDate ?: firstAirDate)?.take(4)?.toIntOrNull(),
            synopsis = overview.orEmpty().ifBlank { "Sem sinopse disponível." },
            posterUrl = posterPath?.let { imageBase + it },
        )
    }

    private suspend fun get(path: String, vararg params: Pair<String, String>): String {
        val url = (baseUrl + path).toHttpUrl().newBuilder().apply {
            addQueryParameter("language", language)
            params.forEach { (k, v) -> addQueryParameter(k, v) }
        }.build()
        val request = Request.Builder().url(url)
            .header("Authorization", "Bearer $readToken")
            .header("Accept", "application/json")
            .build()
        return execute(request)
    }

    private suspend fun execute(request: Request): String = suspendCancellableCoroutine { cont ->
        val call = client.newCall(request)
        cont.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isActive) cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { r ->
                    try {
                        if (!r.isSuccessful) throw IOException("HTTP ${r.code}")
                        val source = (r.body ?: throw IOException("Resposta vazia")).source()
                        source.request(MAX_BYTES + 1)
                        if (source.buffer.size > MAX_BYTES) throw IOException("Resposta grande demais")
                        val text = source.buffer.readUtf8()
                        if (cont.isActive) cont.resume(text)
                    } catch (e: Exception) {
                        if (cont.isActive) cont.resumeWithException(e)
                    }
                }
            }
        })
    }

    private companion object { const val MAX_BYTES = 2L * 1024 * 1024 }
}
