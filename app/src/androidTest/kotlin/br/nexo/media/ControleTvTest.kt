package br.nexo.media

import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.media3.ui.PlayerView
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** O teste envia teclas reais à janela. Nenhum clique por coordenadas ou toque sintético. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class ControleTvTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun key(code: Int) {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(code)
        compose.waitForIdle()
    }

    private fun aguardar(texto: String, foco: Boolean = false) {
        val text = hasText(texto, substring = true)
        val matcher = if (foco) text and isFocused() else text
        compose.waitUntil(10_000) {
            compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun t08NavegaRestauraFocoETrataTituloSemFonte() {
        aguardar("Big Buck Bunny", true)
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        aguardar("Sintel", true)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        aguardar("Trailer", true)
        key(KeyEvent.KEYCODE_BACK)
        aguardar("Sintel", true)
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        aguardar("Maré Vermelha", true)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        aguardar("Nenhuma fonte autorizada")
        aguardar("Voltar", true)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        aguardar("Maré Vermelha", true)
    }

    @Test fun t08AbreBuscaPeloControle() {
        aguardar("Big Buck Bunny", true)
        key(KeyEvent.KEYCODE_DPAD_UP)
        aguardar("Buscar", true)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        aguardar("Digite o nome")
    }

    private fun View.findVideo(): PlayerView? {
        if (this is PlayerView) return this
        if (this is ViewGroup) for (i in 0 until childCount) {
            getChildAt(i).findVideo()?.let { return it }
        }
        return null
    }

    private fun reproduzir(hls: Boolean) {
        // Só roda com consentimento explícito para acesso à rede na suíte de integração.
        assumeTrue(InstrumentationRegistry.getArguments().getString("testarMidia") == "true")
        aguardar("Big Buck Bunny", true)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        aguardar("MP4", true)
        if (hls) {
            key(KeyEvent.KEYCODE_DPAD_DOWN)
            aguardar("HLS", true)
        }
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        val root = compose.runOnUiThread { compose.activity.window.decorView }
        compose.waitUntil(45_000) {
            compose.runOnUiThread {
                val player = root.findVideo()?.player
                player != null && player.isPlaying && player.currentPosition > 500 && player.videoSize.width > 0
            }
        }
        val player = compose.runOnUiThread { checkNotNull(root.findVideo()?.player) }
        key(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        compose.waitUntil(5_000) { compose.runOnUiThread { !player.playWhenReady } }
        key(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        compose.waitUntil(5_000) { compose.runOnUiThread { player.isPlaying } }
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.runOnUiThread { assertFalse(player.playWhenReady) }
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        key(KeyEvent.KEYCODE_BACK)
        aguardar("Onde assistir")
    }

    @Test fun t09t17Mp4() = reproduzir(hls = false)
    @Test fun t09t17Hls() = reproduzir(hls = true)
}
