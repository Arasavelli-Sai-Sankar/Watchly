package com.watchly.tv.presentation.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.model.Content
import com.watchly.tv.data.sample.SampleRepository as Repo
import com.watchly.tv.presentation.components.*
import com.watchly.tv.presentation.navigation.*
import com.watchly.tv.ui.theme.TextGrey

@Composable
private fun ContentGrid(items: List<Content>, footer: @Composable (Content) -> Unit = {}, onOpen: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(horizontal = 48.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(items, key = { it.id }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PosterCard(it, Modifier.rememberedFocus("grid:${it.id}")) { onOpen(it.id) }
                footer(it)
            }
        }
    }
}

@Composable
fun SearchScreen(initial: String, state: AppState, vm: AppViewModel) {
    var query by rememberSaveable { mutableStateOf(initial) }
    val results = if (query.isBlank()) emptyList() else Repo.all.filter { item ->
        item.title.contains(query.trim(), true) ||
            item.originalTitle.contains(query.trim(), true) ||
            item.originalLanguage.contains(query.trim(), true) ||
            item.productionCountry.contains(query.trim(), true) ||
            item.genres.any { it.contains(query.trim(), true) }
    }
    Column(Modifier.fillMaxSize()) {
        TVNavigationBar(Screen.Search(), state.selected?.name ?: "Profile", vm::openTab)
        SearchBar(query) { query = it }
        when {
            query.isBlank() -> EmptyState("Search Watchly", "Type a title or genre.")
            results.isEmpty() -> EmptyState("No results", "Nothing matches “$query”.")
            else -> ContentGrid(results) { vm.open(Screen.Details(it)) }
        }
    }
}

@Composable
fun MyListScreen(state: AppState, vm: AppViewModel) {
    val saved = state.myList.map(Repo::byId)
    val tabFocus = remember { FocusRequester() }
    Column(Modifier.fillMaxSize()) {
        TVNavigationBar(Screen.MyList, state.selected?.name ?: "Profile", vm::openTab, tabFocus, focusCurrent = true)
        SectionTitle("My List")
        if (saved.isEmpty()) EmptyState("Your list is empty", "Add movies and shows from their details page.")
        else ContentGrid(saved, footer = { item ->
            // Move focus to the tab first so it is not lost with the removed card.
            FocusableTVButton("Remove", { tabFocus.requestFocus(); vm.toggleList(item.id) })
        }) { vm.open(Screen.Details(it)) }
    }
}

@Composable
fun ContinueScreen(state: AppState, vm: AppViewModel) {
    Column(Modifier.fillMaxSize()) {
        TVNavigationBar(Screen.Continue, state.selected?.name ?: "Profile", vm::openTab, focusCurrent = true)
        SectionTitle("Continue Watching")
        if (state.progress.isEmpty()) EmptyState("All caught up", "Items you start playing appear here.")
        LazyColumn(contentPadding = PaddingValues(horizontal = 48.dp, vertical = 16.dp)) {
            items(state.progress.entries.toList(), key = { it.key }) { (id, progress) ->
                val content = Repo.byId(id)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Artwork(content, Modifier.size(160.dp, 90.dp), backdrop = true)
                    Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                        Text(content.title, color = Color.White, fontSize = 20.sp)
                        if (progress.episode.isNotEmpty()) Text(progress.episode, color = TextGrey)
                        LinearProgressIndicator(progress = { progress.fraction }, Modifier.fillMaxWidth().padding(vertical = 8.dp))
                        Text("${(progress.fraction * 100).toInt()}% watched", color = TextGrey, fontSize = 12.sp)
                    }
                    FocusableTVButton("▶ Resume", { vm.open(Screen.Player(id, progress.episode)) }, Modifier.rememberedFocus("resume:$id"))
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(state: AppState, vm: AppViewModel) {
    Column(Modifier.fillMaxSize().padding(48.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Settings", color = Color.White, fontSize = 32.sp)
        Text("Current profile: ${state.selected?.name ?: "None"}", color = Color.White, fontSize = 18.sp)
        FocusableTVButton("Switch or Manage Profiles", vm::switchProfile, Modifier.rememberedFocus("profiles", true))
        Text("Watchly 1.0 · com.watchly.tv", color = TextGrey)
        Text("Theme: Dark with violet accent", color = TextGrey)
        Text("Content shown is sample data.", color = TextGrey)
        Text("This product uses the TMDB API but is not endorsed or certified by TMDB.", color = TextGrey)
        FocusableTVButton("Back", vm::back)
    }
}
