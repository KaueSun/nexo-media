package br.nexo.media.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import br.nexo.media.ui.NavigationState
import br.nexo.media.ui.Texts
import br.nexo.media.ui.common.ErrorView
import br.nexo.media.ui.common.LoadingView
import br.nexo.media.ui.common.PosterCard
import br.nexo.media.ui.theme.NexoColors

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    nav: NavigationState,
    footer: String,
    onOpenDetails: (String) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 24.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Nexo Media", style = MaterialTheme.typography.headlineLarge, color = NexoColors.Accent)
            Button(onClick = onOpenSearch) { Text(Texts.Search) }
        }
        when (val s = state) {
            HomeUiState.Loading -> LoadingView()
            is HomeUiState.Error -> ErrorView(s.message, onRetry = viewModel::load)
            is HomeUiState.Content -> {
                if (s.fromCache) Text(Texts.OfflineCache, color = NexoColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
                LazyColumn(state = nav.homeColumnState, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(s.rows, key = { _, row -> row.title }) { rowIndex, row ->
                        Column {
                            Text(row.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
                            LazyRow(state = nav.rowState(row.title), horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp)) {
                                itemsIndexed(row.items, key = { _, it -> it.catalogId }) { index, item ->
                                    val key = "${row.title}|${item.catalogId}"
                                    val requester = remember { FocusRequester() }
                                    // Primeira entrada: foca o 1º cartão. Ao voltar de Detalhes: restaura o último focado.
                                    val shouldFocus = nav.lastFocusedKey?.let { it == key } ?: (rowIndex == 0 && index == 0)
                                    LaunchedEffect(shouldFocus) { if (shouldFocus) runCatching { requester.requestFocus() } }
                                    PosterCard(
                                        item = item,
                                        focusRequester = requester,
                                        onFocused = { nav.lastFocusedKey = key },
                                        onClick = { onOpenDetails(item.catalogId) },
                                    )
                                }
                            }
                        }
                    }
                }
                Text(footer, style = MaterialTheme.typography.labelSmall, color = NexoColors.TextSecondary)
            }
        }
    }
}
