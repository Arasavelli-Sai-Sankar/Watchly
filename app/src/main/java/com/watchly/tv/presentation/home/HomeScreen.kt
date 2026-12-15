package com.watchly.tv.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.model.Content
import com.watchly.tv.data.sample.SampleRepository as Repo
import com.watchly.tv.presentation.components.*
import com.watchly.tv.presentation.navigation.*
import com.watchly.tv.ui.theme.DeepBlack
import com.watchly.tv.ui.theme.TextGrey
import kotlin.random.Random

/** Home, Movies and TV Shows share this layout. */
@Composable
fun BrowseScreen(screen: Screen, state: AppState, vm: AppViewModel) {
    var genre by rememberSaveable { mutableStateOf("All") }
    var indianCategory by rememberSaveable { mutableStateOf("All") }
    var sort by rememberSaveable { mutableStateOf("Featured") }
    val pool = when (screen) {
        Screen.Movies -> Repo.all.filter { !it.isShow }
        Screen.Shows -> Repo.all.filter { it.isShow }
        else -> Repo.all
    }
    val released = pool.filter { !it.upcoming }
    val movies = released.filter { !it.isShow }
    val shows = released.filter { it.isShow }
    val open: (Int) -> Unit = { vm.open(Screen.Details(it)) }

    Column(Modifier.fillMaxSize()) {
        TVNavigationBar(screen, state.selected?.name ?: "Profile", vm::openTab)
        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            item { FeaturedBanner(released.first(), state, vm) }
            when (screen) {
                Screen.Home -> {
                    item {
                        ContentRow(
                            "Continue Watching", state.progress.keys.map(Repo::byId),
                            state.progress.mapValues { it.value.fraction }, open
                        )
                    }
                    item { ContentRow("Trending Movies", movies.shuffled(Random(1)), onOpen = open) }
                    item { ContentRow("Popular Movies", movies.shuffled(Random(2)), onOpen = open) }
                    item { ContentRow("Latest Movies", movies.sortedByDescending { it.year }, onOpen = open) }
                    item { ContentRow("Top Rated Movies", movies.filter { it.rating > 0.0 }.sortedByDescending { it.rating }, onOpen = open) }
                    item { ContentRow("Indian Movies", movies.filter { it.isIndianMovie }, onOpen = open) }
                    item { ContentRow("Bollywood", movies.filter { it.isIndianMovie && it.originalLanguage == "Hindi" }, onOpen = open) }
                    item { ContentRow("Regional Indian Cinema", movies.filter { it.isIndianMovie && it.originalLanguage != "Hindi" }, onOpen = open) }
                    item { ContentRow("Trending TV Shows", shows.shuffled(Random(3)), onOpen = open) }
                    item { ContentRow("Popular TV Shows", shows.shuffled(Random(4)), onOpen = open) }
                    item { ContentRow("Currently Airing", shows.filter { it.status == "Airing" }, onOpen = open) }
                    item { ContentRow("Upcoming Shows", pool.filter { it.upcoming }, onOpen = open) }
                    item {
                        SectionTitle("Browse by Genre")
                        ChipRow("homeGenre", Repo.genres, "") { vm.open(Screen.Search(it)) }
                    }
                    item { ContentRow("Recommended For You", released.shuffled(Random(5)).take(8), onOpen = open) }
                    item { ContentRow("My List", state.myList.map(Repo::byId), onOpen = open) }
                }
                else -> {
                    item {
                        SectionTitle("Genres")
                        ChipRow("genre", listOf("All") + Repo.genres, genre) { genre = it }
                        ChipRow("sort", listOf("Featured", "Rating", "Newest", "A–Z"), sort) { sort = it }
                    }
                    item {
                        val filtered = released.filter { genre == "All" || genre in it.genres }
                        val sorted = when (sort) {
                            "Rating" -> filtered.sortedByDescending { it.rating }
                            "Newest" -> filtered.sortedByDescending { it.year }
                            "A–Z" -> filtered.sortedBy { it.title }
                            else -> filtered
                        }
                        if (sorted.isEmpty()) EmptyState("Nothing here yet", "Try another genre.")
                        else ContentRow("Browse $genre", sorted, onOpen = open)
                    }
                    item { ContentRow("Trending", released.shuffled(Random(1)), onOpen = open) }
                    item { ContentRow("Popular", released.shuffled(Random(2)), onOpen = open) }
                    if (screen == Screen.Movies) {
                        item {
                            SectionTitle("Indian Cinema")
                            val indianCategories = listOf(
                                "All", "Indian Movies", "Bollywood", "Regional Indian",
                                "Telugu Movies", "Tamil Movies", "Malayalam Movies", "Kannada Movies",
                                "Marathi Movies", "Bengali Movies", "Punjabi Movies", "Other Regional"
                            )
                            ChipRow("indianCategory", indianCategories, indianCategory) { indianCategory = it }
                        }
                        item {
                            val indian = released.filter { content ->
                                when (indianCategory) {
                                    "All" -> true
                                    "Indian Movies" -> content.isIndianMovie
                                    "Bollywood" -> content.isIndianMovie && content.originalLanguage == "Hindi"
                                    "Regional Indian" -> content.isIndianMovie && content.originalLanguage.isNotBlank() && content.originalLanguage != "Hindi"
                                    "Telugu Movies" -> content.isIndianMovie && content.originalLanguage == "Telugu"
                                    "Tamil Movies" -> content.isIndianMovie && content.originalLanguage == "Tamil"
                                    "Malayalam Movies" -> content.isIndianMovie && content.originalLanguage == "Malayalam"
                                    "Kannada Movies" -> content.isIndianMovie && content.originalLanguage == "Kannada"
                                    "Marathi Movies" -> content.isIndianMovie && content.originalLanguage == "Marathi"
                                    "Bengali Movies" -> content.isIndianMovie && content.originalLanguage == "Bengali"
                                    "Punjabi Movies" -> content.isIndianMovie && content.originalLanguage == "Punjabi"
                                    "Other Regional" -> content.isIndianMovie && content.originalLanguage in setOf("Assamese", "Gujarati")
                                    else -> true
                                }
                            }
                            if (indian.isEmpty()) EmptyState("No movies in this category", "Choose another Indian cinema category.")
                            else ContentRow(indianCategory, indian, onOpen = open)
                        }
                        item { ContentRow("Latest Releases", released.sortedByDescending { it.year }, onOpen = open) }
                    } else {
                        item { ContentRow("Currently Airing", released.filter { it.status == "Airing" }, onOpen = open) }
                        item { ContentRow("Upcoming", pool.filter { it.upcoming }, onOpen = open) }
                    }
                    item { ContentRow("Top Rated", released.filter { it.rating > 0.0 }.sortedByDescending { it.rating }, onOpen = open) }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBanner(content: Content, state: AppState, vm: AppViewModel) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 48.dp).height(260.dp).clip(RoundedCornerShape(20.dp))) {
    Artwork(content, Modifier.matchParentSize(), backdrop = true)
    Box(
        Modifier.matchParentSize().background(
            Brush.horizontalGradient(listOf(DeepBlack, DeepBlack.copy(alpha = 0.75f), Color.Transparent))
        )
    )
    Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
        Text(content.title, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
        Text(content.meta, color = Color.White, fontSize = 14.sp)
        Text(content.overview, Modifier.widthIn(max = 480.dp).padding(vertical = 10.dp), color = TextGrey, fontSize = 15.sp, maxLines = 2)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val episode = if (content.isShow) Repo.episodes(1).first().label else ""
            FocusableTVButton("▶ Play", { vm.open(Screen.Player(content.id, episode)) }, Modifier.rememberedFocus("play", true))
            FocusableTVButton("More Details", { vm.open(Screen.Details(content.id)) }, Modifier.rememberedFocus("more"))
            FocusableTVButton(
                if (content.id in state.myList) "✓ In My List" else "+ My List",
                { vm.toggleList(content.id) }, Modifier.rememberedFocus("list")
            )
        }
    }
    }
}
