package br.nexo.media.ui.search

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import br.nexo.media.domain.SearchState
import br.nexo.media.ui.Texts
import br.nexo.media.ui.common.ErrorView
import br.nexo.media.ui.common.LoadingView
import br.nexo.media.ui.common.PosterCard
import br.nexo.media.ui.theme.NexoColors

@Composable
fun SearchScreen(viewModel: SearchViewModel, onOpenDetails: (String) -> Unit) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val fieldFocus = remember { FocusRequester() }
    var fieldFocused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { runCatching { fieldFocus.requestFocus() } }

    Column(Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(Texts.Search, style = MaterialTheme.typography.headlineMedium, color = NexoColors.Accent)
        // Campo de texto: D-pad central abre o teclado na tela; foco visível por borda.
        Box(
            Modifier.fillMaxWidth()
                .border(if (fieldFocused) 3.dp else 1.dp, if (fieldFocused) NexoColors.Focus else NexoColors.TextSecondary, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            BasicTextField(
                value = query,
                onValueChange = { viewModel.query.value = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = MaterialTheme.typography.titleLarge.fontSize),
                cursorBrush = SolidColor(Color.White),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {}),
                modifier = Modifier.fillMaxWidth().focusRequester(fieldFocus).onFocusChanged { fieldFocused = it.isFocused },
            )
            if (query.isEmpty()) Text(Texts.SearchHint, color = NexoColors.TextSecondary)
        }
        when (val s = state) {
            SearchState.Idle -> Unit
            SearchState.Loading -> LoadingView()
            is SearchState.Empty -> Text("${Texts.SearchEmpty} “${s.query}”.", color = NexoColors.TextSecondary)
            is SearchState.Error -> ErrorView(s.message)
            is SearchState.Results -> LazyVerticalGrid(
                columns = GridCells.Adaptive(176.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(s.items, key = { it.catalogId }) { item -> PosterCard(item, onClick = { onOpenDetails(item.catalogId) }) }
            }
        }
    }
}
