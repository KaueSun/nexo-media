package br.nexo.media

import android.app.Application
import br.nexo.media.di.AppContainer
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache

class NexoMediaApp : Application(), ImageLoaderFactory {
    val container: AppContainer by lazy { AppContainer() }

    /** Cache de imagens limitado a 100 MB (RNF09). */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("images"))
                    .maxSizeBytes(100L * 1024 * 1024)
                    .build()
            }
            .build()
}
