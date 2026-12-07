
package com.watchly.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Background = Color(0xFF080B16)
private val Purple = Color(0xFF8B5CF6)
private val Accent = Color(0xFF06B6D4)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Purple,
                    secondary = Accent,
                    background = Background,
                    surface = Color(0xFF151A2B)
                )
            ) {
                VyboraApp()
            }
        }
    }
}

@Composable
fun VyboraApp() {

    var showSplash by remember {
        mutableStateOf(true)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        if (showSplash) {
            SplashScreen {
                showSplash = false
            }
        } else {
            ProfileScreen()
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    val transition = rememberInfiniteTransition(
        label = "logo_animation"
    )

    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    LaunchedEffect(Unit) {
        delay(2500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF080B16),
                        Color(0xFF17102F),
                        Color(0xFF080B16)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(105.dp)
                    .scale(scale)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Purple, Accent)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "▶",
                    color = Color.White,
                    fontSize = 46.sp
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Watchly",
                color = Color.White,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "YOUR WORLD OF ENTERTAINMENT",
                color = Color(0xFFB7B9D0),
                fontSize = 13.sp,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(35.dp))

            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(25.dp),
                color = Accent,
                strokeWidth = 2.dp
            )
        }
    }
}

@Composable
fun ProfileScreen() {

    val profiles = remember {
        mutableStateListOf("Main Profile")
    }

    var selectedProfile by remember {
        mutableStateOf("")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(40.dp)
    ) {

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Watchly",
                color = Purple,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Who's watching?",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(35.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                profiles.forEach { profile ->

                    Button(
                        onClick = {
                            selectedProfile = profile
                        },
                        modifier = Modifier
                            .padding(12.dp)
                            .width(190.dp)
                            .height(140.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (
                                selectedProfile == profile
                            ) Purple else Color(0xFF20263A)
                        )
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {

                            Text(
                                text = "●",
                                color = Accent,
                                fontSize = 35.sp
                            )

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = profile,
                                color = Color.White,
                                fontSize = 17.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        profiles.add(
                            "Profile ${profiles.size + 1}"
                        )
                    },
                    modifier = Modifier
                        .padding(12.dp)
                        .width(190.dp)
                        .height(140.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF20263A)
                    )
                ) {

                    Text(
                        text = "+ Add Profile",
                        color = Color.White,
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            if (selectedProfile.isNotEmpty()) {

                Text(
                    text = "Selected: $selectedProfile",
                    color = Accent,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
