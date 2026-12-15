package br.nexo.media.ui.player

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import br.nexo.media.ui.Texts
import br.nexo.media.ui.common.ErrorView
import br.nexo.media.ui.common.LoadingView
import okhttp3.OkHttpClient

@Composable
fun PlayerScreen(viewModel: PlayerViewModel, httpClient: OkHttpClient, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        PlayerUiState.Preparing -> LoadingView(Texts.Preparing)
        is PlayerUiState.Failed -> ErrorView(s.message, onRetry = viewModel::prepare, onBack = onBack)
        is PlayerUiState.OpenApp -> OpenOfficialApp(s.uri, onBack)
        is PlayerUiState.Ready -> NativePlayer(s.uri, s.mimeType, httpClient, onBack)
    }
}

@Composable
private fun OpenOfficialApp(uri: String, onBack: () -> Unit) {
    val context = LocalContext.current
    var notFound by remember { mutableStateOf(false) }
    LaunchedEffect(uri) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            onBack()
        } catch (e: ActivityNotFoundException) {
            notFound = true // RF12/T13: fallback documentado, sem travar
        }
    }
    if (notFound) ErrorView(Texts.AppNotFound, onBack = onBack) else LoadingView(Texts.Preparing)
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun NativePlayer(uri: String, mimeType: String?, httpClient: OkHttpClient, onBack: () -> Unit) {
    val context = LocalContext.current
    var playbackError by remember(uri) { mutableStateOf(false) }

    // O cliente passa pela PlaybackPolicy a cada salto (hosts aprovados, sem downgrade https -> http).
    val player = remember(uri) {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(OkHttpDataSource.Factory(httpClient)))
            .build()
            .apply {
                setMediaItem(MediaItem.Builder().setUri(uri).apply { if (mimeType != null) setMimeType(mimeType) }.build())
            }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) { playbackError = true } // T10
        }
        player.addListener(listener)
        player.playWhenReady = true
        player.prepare()
        onDispose {
            player.removeListener(listener)
            player.release() // T17: libera recursos ao sair
        }
    }

    // T17: pausa ao ir para segundo plano.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) player.pause() }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (playbackError) {
        ErrorView(Texts.PlayerError, onBack = onBack)
    } else {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                    controllerShowTimeoutMs = 4_000
                    keepScreenOn = true
                    isFocusable = true
                    post { if (isAttachedToWindow) requestFocus() }
                }
            },
            update = { it.player = player },
            onReset = null,
            onRelease = { it.player = null },
        )
    }
}
