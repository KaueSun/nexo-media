package br.nexo.media

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.nexo.media.ui.NexoNavHost
import br.nexo.media.ui.theme.NexoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NexoMediaApp).container
        setContent { NexoTheme { NexoNavHost(container) } }
    }
}
