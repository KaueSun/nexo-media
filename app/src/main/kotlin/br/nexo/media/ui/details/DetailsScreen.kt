package br.nexo.media.ui.details

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import br.nexo.media.domain.DetailsContent
import br.nexo.media.domain.MediaType
import br.nexo.media.ui.Texts
import br.nexo.media.ui.common.ErrorView
import br.nexo.media.ui.common.LoadingView
import br.nexo.media.ui.common.PosterBox
import br.nexo.media.ui.theme.NexoColors

@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
    onPlay: (providerId: String, offerId: String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        DetailsUiState.Loading -> LoadingView()
        is DetailsUiState.Error -> ErrorView(s.message, onRetry = viewModel::load, onBack = onBack)
        is DetailsUiState.Content -> DetailsContentView(s.content, onPlay, onBack, onRetry = viewModel::load)
    }
}

@Composable
private fun DetailsContentView(
    content: DetailsContent,
    onPlay: (String, String) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    val item = content.item
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(content) { runCatching { firstFocus.requestFocus() } }
    val offers = content.offers

    Row(Modifier.fillMaxSize().padding(48.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        PosterBox(item, 240.dp, 360.dp)
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(item.title, style = MaterialTheme.typography.headlineLarge)
            val kind = if (item.type == MediaType.MOVIE) "Filme" else "Série"
            Text(listOfNotNull(kind, item.year?.toString()).joinToString(" • "), color = NexoColors.TextSecondary)
            Text(item.synopsis, maxLines = 6, overflow = TextOverflow.Ellipsis)

            Text(Texts.WhereToWatch, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            if (offers.isEmpty()) Text(Texts.NoSources, color = NexoColors.TextSecondary)
            offers.forEachIndexed { index, offer ->
                Column {
                    Button(
                        onClick = { onPlay(offer.providerId, offer.offerId) },
                        modifier = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier,
                    ) { Text("▶  Assistir — ${offer.label}") }
                    offer.attribution?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = NexoColors.TextSecondary) }
                }
            }
            content.subscriptionProviders.forEach { Text("Requer assinatura em: $it", color = NexoColors.TextSecondary) }
            if (content.anyProviderFailed) {
                Text(Texts.SomeSourcesFailed, color = NexoColors.Danger)
                Button(onClick = onRetry) { Text(Texts.Retry) }
            }
            Button(onClick = onBack, modifier = if (offers.isEmpty()) Modifier.focusRequester(firstFocus) else Modifier) { Text(Texts.Back) }
        }
    }
}
