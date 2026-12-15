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

    /**
     * Cliente do player. Defesa em duas camadas, a cada salto (inclusive redirecionamentos):
     *  1) Dns: nem resolve/conecta a hosts fora da lista aprovada;
     *  2) interceptor de rede: reconfere esquema+host (cobre IP literal, que não passa pelo Dns).
     * followSslRedirects(false) impede rebaixar https -> http.
     */
    fun mediaClient(policy: PlaybackPolicy): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followSslRedirects(false)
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
            chain.proceed(request)
        })
        .build()
}
