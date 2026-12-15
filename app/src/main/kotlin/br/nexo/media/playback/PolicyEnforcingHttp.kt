package br.nexo.media.playback

import br.nexo.media.domain.PlaybackPolicy
import java.io.IOException
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.OkHttpClient

object PolicyEnforcingHttp {
    /** Cliente da API de metadados: sem seguir redirecionamentos, timeouts curtos. */
    fun apiClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    /** Valida antes da primeira conexão e antes de o OkHttp seguir qualquer Location. */
    fun mediaClient(policy: PlaybackPolicy): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followSslRedirects(false)
        .addInterceptor { chain ->
            val request = chain.request()
            if (policy.checkMediaUri(request.url.toString()) !is PlaybackPolicy.Decision.Allowed) {
                throw IOException("Destino não permitido para reprodução")
            }
            chain.proceed(request)
        }
        .dns(object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                if (!policy.isHostApproved(hostname)) throw UnknownHostException("Host bloqueado pela política")
                return Dns.SYSTEM.lookup(hostname)
            }
        })
        .addNetworkInterceptor(Interceptor { chain ->
            val request = chain.request()
            if (policy.checkMediaUri(request.url.toString()) !is PlaybackPolicy.Decision.Allowed) {
                throw IOException("Requisição bloqueada pela política de reprodução")
            }
            val response = chain.proceed(request)
            if (response.isRedirect) {
                val location = response.header("Location")
                val next = location?.let { request.url.resolve(it) }
                if (next == null || policy.checkRedirect(request.url.toString(), next.toString()) !is PlaybackPolicy.Decision.Allowed) {
                    response.close()
                    throw IOException("Redirecionamento de reprodução não permitido")
                }
            }
            response
        })
        .build()
}
