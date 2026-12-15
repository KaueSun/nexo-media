package br.nexo.media.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import br.nexo.media.domain.CatalogItem
import coil.compose.AsyncImage
import kotlin.math.abs

/** Capa: imagem remota quando houver; senão gradiente determinístico com o título (mock não usa imagens remotas). */
@Composable
fun PosterBox(item: CatalogItem, width: Dp, height: Dp, modifier: Modifier = Modifier) {
    val hue = (abs(item.catalogId.hashCode()) % 360).toFloat()
    val top = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.50f, 0.55f)))
    val bottom = Color(android.graphics.Color.HSVToColor(floatArrayOf((hue + 40f) % 360f, 0.60f, 0.25f)))
    Box(modifier.size(width, height).background(Brush.verticalGradient(listOf(top, bottom)))) {
        if (item.posterUrl != null) {
            AsyncImage(model = item.posterUrl, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Text(
                item.title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(12.dp),
            )
        }
    }
}

@Composable
fun PosterCard(
    item: CatalogItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onFocused: () -> Unit = {},
) {
    Column(modifier.size(width = 160.dp, height = 290.dp)) {
        FocusableCard(onClick = onClick, focusRequester = focusRequester, onFocused = onFocused) {
            PosterBox(item, 160.dp, 240.dp)
        }
        Text(
            item.title + (item.year?.let { " ($it)" } ?: ""),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
