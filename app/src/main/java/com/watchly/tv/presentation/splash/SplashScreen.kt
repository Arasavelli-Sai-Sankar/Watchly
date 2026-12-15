package com.watchly.tv.presentation.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.watchly.tv.presentation.components.WatchlyLogo
import com.watchly.tv.ui.theme.DeepBlack
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale by rememberInfiniteTransition(label = "logo").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "scale"
    )
    LaunchedEffect(Unit) {
        delay(2500)
        onFinished()
    }
    Box(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(androidx.compose.ui.graphics.Color(0xFF241650), DeepBlack))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            WatchlyLogo(52, Modifier.graphicsLayer { scaleX = scale; scaleY = scale })
            Spacer(Modifier.height(48.dp))
            CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
        }
    }
}
