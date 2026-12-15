package com.watchly.tv.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.model.Profile
import com.watchly.tv.presentation.components.*

private const val MAX_PROFILES = 5

@Composable
fun ProfileSelectionScreen(profiles: List<Profile>, onSelect: (Profile) -> Unit, onEdit: (Int?) -> Unit) {
    var managing by rememberSaveable { mutableStateOf(false) }
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(managing, profiles.size) { runCatching { firstFocus.requestFocus() } }

    Box(Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 32.dp)) {
        WatchlyLogo(22)
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (managing) "Manage Profiles" else "Who’s watching?",
                color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(36.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                profiles.forEachIndexed { index, profile ->
                    ProfileCard(
                        name = profile.name,
                        symbol = if (managing) "✎" else profile.name.take(1).uppercase(),
                        color = Color(profile.avatarColor),
                        modifier = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier
                    ) { if (managing) onEdit(profile.id) else onSelect(profile) }
                }
                if (managing && profiles.size < MAX_PROFILES) {
                    ProfileCard("Add User", "+", Color(0xFF3A4060)) { onEdit(null) }
                }
            }
            Spacer(Modifier.height(18.dp))
            if (managing && profiles.size >= MAX_PROFILES) {
                Text("You can add up to 5 profiles.", color = Color.LightGray, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(18.dp))
            FocusableTVButton(if (managing) "Done" else "Manage Profiles", { managing = !managing })
        }
    }
}

@Composable
private fun ProfileCard(
    name: String,
    symbol: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FocusableTVCard(onClick, modifier.size(width = 130.dp, height = 160.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(80.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                Text(symbol, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text(name, color = Color.White, fontSize = 16.sp, maxLines = 1)
        }
    }
}
