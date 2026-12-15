package br.nexo.media.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

object NexoColors {
    val Background = Color(0xFF0E1621)
    val Surface = Color(0xFF17222F)
    val Accent = Color(0xFF7CC4FF)
    val Focus = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB8C4D2)
    val Danger = Color(0xFFFF8A80)
}

@Composable
fun NexoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NexoColors.Accent,
            background = NexoColors.Background,
            surface = NexoColors.Surface,
        ),
        content = content,
    )
}
