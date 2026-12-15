package br.nexo.media.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import br.nexo.media.ui.Texts
import br.nexo.media.ui.theme.NexoColors

@Composable
fun LoadingView(message: String = Texts.Loading, modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.titleMedium, color = NexoColors.TextSecondary)
    }
}

/** Erro com ação de repetir e/ou voltar; o primeiro botão já nasce focado (navegação sem mouse). */
@Composable
fun ErrorView(
    message: String,
    modifier: Modifier = Modifier.fillMaxSize(),
    onRetry: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(48.dp)) {
            Text(message, style = MaterialTheme.typography.titleMedium, color = NexoColors.Danger, textAlign = TextAlign.Center)
            var first = true
            if (onRetry != null) {
                Button(onClick = onRetry, modifier = Modifier.focusRequester(focus)) { Text(Texts.Retry) }
                first = false
            }
            if (onBack != null) {
                Button(onClick = onBack, modifier = if (first) Modifier.focusRequester(focus) else Modifier) { Text(Texts.Back) }
            }
        }
    }
}
