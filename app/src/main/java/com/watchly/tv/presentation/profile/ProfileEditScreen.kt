package com.watchly.tv.presentation.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.model.Profile
import com.watchly.tv.data.sample.SampleProfiles
import com.watchly.tv.presentation.components.*

@Composable
fun ProfileEditScreen(
    profile: Profile?,
    canDelete: Boolean,
    onSave: (String, Long) -> Boolean,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(profile?.name ?: "") }
    var color by rememberSaveable { mutableStateOf(profile?.avatarColor ?: SampleProfiles.avatarColors[0]) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var validationMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(confirmDelete) { initialFocus.requestFocus() }
    BackHandler(enabled = confirmDelete) { confirmDelete = false }

    Column(
        Modifier.fillMaxSize().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (confirmDelete) {
            Text("Delete “${profile?.name}”?", color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                // Focus starts on the safe choice.
                FocusableTVButton("Keep", { confirmDelete = false }, Modifier.focusRequester(initialFocus))
                FocusableTVButton("Delete", onDelete)
            }
        } else {
            Text(if (profile == null) "Add Profile" else "Edit Profile", color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(14); validationMessage = null },
                label = { Text("Profile name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier
                    .focusRequester(initialFocus)
                    // Stops the D-pad getting stuck inside the text field.
                    .onPreviewKeyEvent {
                        val direction = when (it.key) {
                            Key.DirectionDown -> FocusDirection.Down
                            Key.DirectionUp -> FocusDirection.Up
                            else -> return@onPreviewKeyEvent false
                        }
                        if (it.type == KeyEventType.KeyDown) focusManager.moveFocus(direction)
                        true
                    }
            )
            Spacer(Modifier.height(24.dp))
            validationMessage?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 14.sp) }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SampleProfiles.avatarColors.forEach { option ->
                    FocusableTVCard({ color = option }, Modifier.size(56.dp)) {
                        Box(Modifier.size(36.dp).background(Color(option), CircleShape), Alignment.Center) {
                            if (option == color) Text("✓", color = Color.White)
                        }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                FocusableTVButton("Save", { if (name.isNotBlank()) onSave(name.trim(), color) })
                FocusableTVButton("Cancel", onCancel)
                if (profile != null && canDelete) FocusableTVButton("Delete", { confirmDelete = true })
            }
        }
    }
}
