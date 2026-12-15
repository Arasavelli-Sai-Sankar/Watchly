package com.watchly.tv.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.sample.SampleRepository as Repo
import com.watchly.tv.presentation.components.*
import com.watchly.tv.presentation.navigation.*
import com.watchly.tv.ui.theme.DeepBlack
import com.watchly.tv.ui.theme.TextGrey

@Composable
fun DetailsScreen(id: Int, state: AppState, vm: AppViewModel) {
    val content = Repo.byId(id)
    var season by rememberSaveable { mutableStateOf(1) }
    val similar = Repo.all.filter { it.id != id && it.isShow == content.isShow && it.genres.any(content.genres::contains) }
    val recommended = Repo.all.filter { it.id != id && it.isShow == content.isShow && !it.upcoming && it !in similar }
    val open: (Int) -> Unit = { vm.open(Screen.Details(it)) }

    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Box(Modifier.fillMaxWidth()) {
            Artwork(content, Modifier.matchParentSize(), backdrop = true)
            // Scrim keeps text readable over any image.
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(DeepBlack.copy(alpha = 0.6f), DeepBlack))))
            Row(
                Modifier.fillMaxWidth().padding(48.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                Artwork(content, Modifier.size(170.dp, 250.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(content.title, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    val facts = when {
                        content.upcoming -> "First airs ${content.year}"
                        content.isShow -> if (content.rating > 0.0) "First aired ${content.year} · ★ ${content.rating}" else "First aired ${content.year}"
                        content.rating > 0.0 -> "${content.year} · ★ ${content.rating} · ${content.minutes} min"
                        else -> "${content.year} · Rating unavailable · ${content.minutes} min"
                    }
                    Text("$facts · ${content.genres.joinToString()}", color = Color.White, fontSize = 14.sp)
                    if (content.originalLanguage.isNotBlank()) {
                        Text("Original language: ${content.originalLanguage} · ${content.productionCountry}", color = TextGrey, fontSize = 13.sp)
                    }
                    Text(content.overview, color = TextGrey, fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (!content.upcoming) FocusableTVButton("▶ Play", {
                            val resume = state.progress[id]?.episode.orEmpty()
                            val episode = if (content.isShow) resume.ifEmpty { Repo.episodes(season).first().label } else ""
                            vm.open(Screen.Player(id, episode))
                        }, Modifier.rememberedFocus("play", true))
                        FocusableTVButton(
                            if (id in state.myList) "✓ Remove from My List" else "+ Add to My List",
                            { vm.toggleList(id) }, Modifier.rememberedFocus("list", content.upcoming)
                        )
                        FocusableTVButton("Back", vm::back, Modifier.rememberedFocus("back"))
                    }
                }
            }
            }
        }
        if (content.isShow && !content.upcoming) {
            item {
                SectionTitle("Seasons & Episodes")
                ChipRow("season", Repo.seasons.map { "Season $it" }, "Season $season") {
                    season = it.substringAfter(" ").toInt()
                }
            }
            items(Repo.episodes(season)) { episode ->
                val watched = "$id:${episode.label}" in state.watched
                FocusableTVCard(
                    { vm.open(Screen.Player(id, episode.label)) },
                    Modifier.fillMaxWidth().padding(horizontal = 80.dp, vertical = 8.dp).rememberedFocus(episode.label)
                ) {
                    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(content, Modifier.size(120.dp, 68.dp), backdrop = true)
                        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                            Text(episode.label, color = Color.White, fontSize = 16.sp)
                            Text(episode.description, color = TextGrey, fontSize = 12.sp)
                            Text("${episode.minutes} min", color = TextGrey, fontSize = 12.sp)
                        }
                        Text(if (watched) "✓ Watched" else "○ Unwatched", color = TextGrey, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            SectionTitle("Cast")
            CastSection(cast = Repo.cast(id))
        }
        item { ContentRow(if (content.isShow) "Similar Shows" else "Similar Movies", similar, onOpen = open) }
        item { ContentRow("Recommended", recommended, onOpen = open) }
    }
}
