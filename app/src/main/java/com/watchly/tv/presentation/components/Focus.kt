package com.watchly.tv.presentation.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

val LocalFocusMemory = compositionLocalOf<MutableState<String?>> { mutableStateOf(null) }

/** Gives a screen its initial focus, and returns to the same item after Back. */
@Composable
fun Modifier.rememberedFocus(key: String, default: Boolean = false): Modifier {
    val memory = LocalFocusMemory.current
    val requester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (memory.value == key || (memory.value == null && default)) runCatching { requester.requestFocus() }
    }
    return focusRequester(requester).onFocusChanged { if (it.isFocused) memory.value = key }
}
