package com.watchly.tv.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.model.Content
import com.watchly.tv.ui.theme.DeepBlack
import com.watchly.tv.ui.theme.TextGrey

@Composable
fun SectionTitle(text: String) {
    Text(text, Modifier.padding(start = 48.dp, top = 12.dp), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun PosterCard(content: Content, modifier: Modifier = Modifier, progress: Float? = null, onClick: () -> Unit) {
    FocusableTVCard(onClick, modifier.width(140.dp)) {
        Column(Modifier.padding(8.dp)) {
            Artwork(content, Modifier.fillMaxWidth().height(186.dp).clip(RoundedCornerShape(12.dp)))
            if (progress != null) LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().padding(top = 6.dp))
            Text(content.title, Modifier.padding(top = 6.dp), color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(content.meta, color = TextGrey, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
fun ContentRow(title: String, items: List<Content>, progress: Map<Int, Float> = emptyMap(), onOpen: (Int) -> Unit) {
    if (items.isEmpty()) return
    SectionTitle(title)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 48.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(items, key = { it.id }) {
            PosterCard(it, Modifier.rememberedFocus("$title:${it.id}"), progress[it.id]) { onOpen(it.id) }
        }
    }
}

@Composable
fun ChipRow(key: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 48.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(options) {
            FocusableTVButton(if (it == selected) "✓ $it" else it, { onSelect(it) }, Modifier.rememberedFocus("$key:$it"))
        }
    }
}

@Composable
fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(message, color = TextGrey, fontSize = 16.sp)
    }
}
