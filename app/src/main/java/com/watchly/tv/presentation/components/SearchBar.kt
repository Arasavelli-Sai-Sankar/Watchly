package com.watchly.tv.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun SearchBar(query: String, onChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val field = remember { FocusRequester() }
    Column(Modifier.fillMaxWidth().padding(horizontal = 48.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onChange,
            singleLine = true,
            leadingIcon = { Text("🔍") },
            placeholder = { Text("Search movies and TV shows") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth()
                .rememberedFocus("search", true)
                .focusRequester(field)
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
        if (query.isNotEmpty()) FocusableTVButton("✕ Clear", { field.requestFocus(); onChange("") })
    }
}
