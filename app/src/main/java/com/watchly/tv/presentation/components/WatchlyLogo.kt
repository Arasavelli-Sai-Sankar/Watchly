package com.watchly.tv.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.ui.theme.Violet

@Composable
fun WatchlyLogo(size: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size((size * 1.4f).dp).background(
                Brush.linearGradient(listOf(Violet, Color(0xFF4C1D95))),
                RoundedCornerShape((size / 3).dp)
            ),
            contentAlignment = Alignment.Center
        ) { Text("▶", color = Color.White, fontSize = (size * 0.7f).sp) }
        Spacer(Modifier.width((size / 3).dp))
        Text("Watchly", color = Color.White, fontSize = size.sp, fontWeight = FontWeight.ExtraBold)
    }
}
