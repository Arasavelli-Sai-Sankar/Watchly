package com.watchly.tv.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.watchly.tv.presentation.navigation.Screen

@Composable
fun TVNavigationBar(
    current: Screen,
    profileName: String,
    onOpen: (Screen) -> Unit,
    currentFocus: FocusRequester? = null,
    focusCurrent: Boolean = false
) {
    val tabs = listOf(
        "Home" to Screen.Home, "Movies" to Screen.Movies, "TV Shows" to Screen.Shows,
        "Search" to Screen.Search(), "My List" to Screen.MyList, "Continue" to Screen.Continue,
        "👤 $profileName" to Screen.Settings
    )
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WatchlyLogo(18)
        Spacer(Modifier.weight(1f))
        tabs.forEach { (label, screen) ->
            val selected = screen::class == current::class
            var modifier = Modifier.rememberedFocus("nav:$label", selected && focusCurrent)
            if (selected && currentFocus != null) modifier = modifier.focusRequester(currentFocus)
            FocusableTVButton(if (selected) "• $label" else label, { if (!selected) onOpen(screen) }, modifier)
        }
    }
}
