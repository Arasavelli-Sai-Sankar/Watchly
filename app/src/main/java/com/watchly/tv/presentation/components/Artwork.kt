package com.watchly.tv.presentation.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.watchly.tv.data.model.Content
import com.watchly.tv.ui.theme.DeepBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cache = object : LruCache<String, ImageBitmap>(32 * 1024) {
    // Sizes are in KB.
    override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4 / 1024
}

/** Decodes a drawable close to the size needed. Returns null if it is missing or broken. */
private fun load(context: Context, name: String, targetWidth: Int): ImageBitmap? = runCatching {
    val res = context.resources
    val id = res.getIdentifier(name, "drawable", context.packageName)
    if (id == 0) return@runCatching null
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(res, id, options)
    var sample = 1
    while (options.outWidth / (sample * 2) >= targetWidth) sample *= 2
    options.inJustDecodeBounds = false
    options.inSampleSize = sample
    options.inScaled = false
    BitmapFactory.decodeResource(res, id, options)?.asImageBitmap()
}.getOrNull()

/** Shows poster_<id> or backdrop_<id> from res/drawable-nodpi, with a loader and a fallback. */
@Composable
fun Artwork(content: Content, modifier: Modifier, backdrop: Boolean = false) {
    val context = LocalContext.current.applicationContext
    val name = (if (backdrop) "backdrop_" else "poster_") + content.id
    var image by remember(name) { mutableStateOf(cache.get(name)) }
    var loading by remember(name) { mutableStateOf(image == null) }
    LaunchedEffect(name) {
        if (image == null) {
            image = withContext(Dispatchers.IO) { load(context, name, if (backdrop) 960 else 320) }
                ?.also { cache.put(name, it) }
            loading = false
        }
    }
    Box(
        modifier.background(Brush.linearGradient(listOf(Color(content.color), DeepBlack))),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = image
        when {
            bitmap != null -> Image(bitmap, content.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            loading -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            else -> Text(
                content.title, Modifier.padding(8.dp), color = Color.White,
                fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
        }
    }
}
