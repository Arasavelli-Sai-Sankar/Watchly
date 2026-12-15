@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.watchly.tv.presentation.player

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.watchly.tv.data.local.ProgressStore
import com.watchly.tv.data.sample.Playback
import com.watchly.tv.data.sample.SampleRepository as Repo
import com.watchly.tv.presentation.components.FocusableTVButton
import com.watchly.tv.presentation.navigation.AppState
import com.watchly.tv.presentation.navigation.AppViewModel
import com.watchly.tv.ui.theme.TextGrey
import com.watchly.tv.ui.theme.Violet
import kotlinx.coroutines.delay

private const val SEEK_MS = 10_000L

private fun time(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
}

private fun Context.activity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

private fun errorText(e: PlaybackException) = when (e.errorCode) {
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "Network problem. Check the connection and try again."
    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "This video is not available (the server refused or could not find it)."
    PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED -> "Insecure (http) video links are blocked. Use an https URL."
    PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
    PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
    PlaybackException.ERROR_CODE_DECODING_FAILED -> "This video could not be decoded."
    else -> "Playback failed (${e.errorCodeName})."
}

@Composable
fun PlayerScreen(id: Int, episode: String, state: AppState, vm: AppViewModel) {
    val context = LocalContext.current
    val content = Repo.byId(id)
    val store = remember { ProgressStore(context) }
    val sources = remember { Playback.repository.sources(content, episode) }
    var sourceIndex by rememberSaveable { mutableStateOf(0) }
    val startMs = remember { store.position(id, episode).takeIf { it >= 5_000 } ?: 0L }
    var pendingFraction by remember {
        mutableStateOf(if (startMs == 0L) state.progress[id]?.takeIf { it.episode == episode }?.fraction else null)
    }

    val player = remember {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    var playbackState by remember { mutableStateOf(Player.STATE_IDLE) }
    var playWhenReady by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<PlaybackException?>(null) }
    var textTracks by remember { mutableStateOf(emptyList<Tracks.Group>()) }
    var position by remember { mutableStateOf(0L) }
    var buffered by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var fill by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableStateOf(0) }

    val rootFocus = remember { FocusRequester() }
    val playFocus = remember { FocusRequester() }
    val errorFocus = remember { FocusRequester() }

    // Load (or reload) the current source.
    LaunchedEffect(sourceIndex) {
        val source = sources[sourceIndex]
        val item = MediaItem.Builder()
            .setUri(source.url)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(content.title).build())
            .apply {
                source.subtitleUrl?.let {
                    setSubtitleConfigurations(
                        listOf(
                            MediaItem.SubtitleConfiguration.Builder(Uri.parse(it))
                                .setMimeType(MimeTypes.TEXT_VTT).setLanguage("en")
                                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT).build()
                        )
                    )
                }
            }
            .build()
        error = null
        player.setMediaItem(item, if (sourceIndex == 0) startMs else 0L)
        player.prepare()
        player.playWhenReady = true
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(s: Int) { playbackState = s }
            override fun onPlayWhenReadyChanged(ready: Boolean, reason: Int) { playWhenReady = ready }
            override fun onPlayerError(e: PlaybackException) { error = e }
            override fun onTracksChanged(tracks: Tracks) {
                textTracks = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT && it.isTrackSupported(0) }
            }
        }
        player.addListener(listener)
        val lifecycle = context.activity()?.lifecycle
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) player.pause() }
        lifecycle?.addObserver(observer)
        onDispose {
            lifecycle?.removeObserver(observer)
            player.removeListener(listener)
            // Read the position before releasing, then remember it for resume and Continue Watching.
            val pos = player.currentPosition
            val dur = player.duration
            player.release()
            if (dur > 0 && dur != C.TIME_UNSET) {
                val fraction = pos.toFloat() / dur
                if (fraction >= 0.9f) {
                    store.clear(id)
                    vm.saveProgress(id, episode, 1f)
                } else if (pos >= 5_000) {
                    store.put(id, episode, pos, dur)
                    vm.saveProgress(id, episode, fraction)
                }
            }
        }
    }

    // Poll position for the progress bar and save it regularly in case the app is killed.
    LaunchedEffect(player) {
        var ticks = 0
        while (true) {
            position = player.currentPosition
            buffered = player.bufferedPosition
            duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0L
            pendingFraction?.let { if (duration > 0) { player.seekTo((it * duration).toLong()); pendingFraction = null } }
            delay(500)
            if (player.isPlaying && ++ticks % 10 == 0 && duration > 0) store.put(id, episode, position, duration)
        }
    }

    LaunchedEffect(controlsVisible, interaction, playWhenReady, playbackState) {
        if (controlsVisible && playWhenReady && playbackState == Player.STATE_READY) {
            delay(4_000)
            controlsVisible = false
        }
    }
    LaunchedEffect(controlsVisible, error) {
        // A focus target may not be on screen yet; ignore that and let the next change retry.
        runCatching {
            when {
                error != null -> errorFocus.requestFocus()
                controlsVisible -> playFocus.requestFocus()
                else -> rootFocus.requestFocus()
            }
        }
    }

    fun seekBy(ms: Long) {
        val target = player.currentPosition + ms
        player.seekTo(if (duration > 0) target.coerceIn(0, duration) else target.coerceAtLeast(0))
    }
    fun togglePlay() {
        if (playbackState == Player.STATE_ENDED) player.seekTo(0)
        player.playWhenReady = !(playWhenReady && playbackState != Player.STATE_ENDED)
    }
    fun cycleSubtitles() {
        val current = textTracks.indexOfFirst { it.isSelected }
        val next = if (current + 1 < textTracks.size) current + 1 else -1
        val params = player.trackSelectionParameters.buildUpon()
        if (next == -1) params.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        else params.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .setOverrideForType(TrackSelectionOverride(textTracks[next].mediaTrackGroup, 0))
        player.trackSelectionParameters = params.build()
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .onPreviewKeyEvent { event ->
                if (error != null || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                interaction++
                val wasHidden = !controlsVisible
                controlsVisible = true
                when (event.key) {
                    Key.MediaPlayPause -> togglePlay()
                    Key.MediaPlay -> player.play()
                    Key.MediaPause -> player.pause()
                    Key.MediaRewind -> seekBy(-SEEK_MS)
                    Key.MediaFastForward -> seekBy(SEEK_MS)
                    Key.DirectionCenter, Key.Enter -> if (wasHidden) togglePlay() else return@onPreviewKeyEvent false
                    Key.DirectionLeft -> if (wasHidden) seekBy(-SEEK_MS) else return@onPreviewKeyEvent false
                    Key.DirectionRight -> if (wasHidden) seekBy(SEEK_MS) else return@onPreviewKeyEvent false
                    Key.DirectionUp, Key.DirectionDown -> if (!wasHidden) return@onPreviewKeyEvent false
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
            .focusRequester(rootFocus)
            .focusable()
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    isFocusable = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                }
            },
            update = {
                it.player = player
                it.resizeMode = if (fill) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        )

        if (error == null && (playbackState == Player.STATE_BUFFERING || playbackState == Player.STATE_IDLE)) {
            CircularProgressIndicator(Modifier.align(Alignment.Center).size(48.dp), color = Violet)
        }

        if (controlsVisible && error == null) {
            Column(
                Modifier.align(Alignment.TopStart).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                    .padding(horizontal = 48.dp, vertical = 24.dp)
            ) {
                Text(content.title, color = Color.White, fontSize = 26.sp)
                if (episode.isNotEmpty()) Text(episode, color = TextGrey, fontSize = 14.sp)
                Text(sources[sourceIndex].label, color = TextGrey, fontSize = 12.sp)
            }
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                    .padding(horizontal = 48.dp, vertical = 24.dp)
            ) {
                SeekBar(position, buffered, duration) { seekBy(it) }
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(time(position), color = Color.White, fontSize = 13.sp)
                    Text(time(duration), color = Color.White, fontSize = 13.sp)
                }
                Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    FocusableTVButton("⏪ 10s", { interaction++; seekBy(-SEEK_MS) })
                    FocusableTVButton(
                        if (playWhenReady && playbackState != Player.STATE_ENDED) "❚❚ Pause" else "▶ Play",
                        { interaction++; togglePlay() }, Modifier.focusRequester(playFocus)
                    )
                    FocusableTVButton("10s ⏩", { interaction++; seekBy(SEEK_MS) })
                    if (textTracks.isNotEmpty()) {
                        val selected = textTracks.firstOrNull { it.isSelected }
                        val name = selected?.getTrackFormat(0)?.let { it.label ?: it.language } ?: "Off"
                        FocusableTVButton("CC: $name", { interaction++; cycleSubtitles() })
                    }
                    FocusableTVButton(if (fill) "Fit" else "Fill", { interaction++; fill = !fill })
                    FocusableTVButton("Back", vm::back)
                }
            }
        }

        error?.let { e ->
            Column(
                Modifier.align(Alignment.Center).background(Color(0xE6111529), RoundedCornerShape(20.dp)).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Can’t play this video", color = Color.White, fontSize = 24.sp)
                Text(errorText(e), Modifier.widthIn(max = 420.dp), color = TextGrey, textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    FocusableTVButton("Retry", { error = null; player.prepare(); player.play() }, Modifier.focusRequester(errorFocus))
                    if (sources.size > 1) FocusableTVButton("Try another sample", {
                        pendingFraction = null
                        sourceIndex = (sourceIndex + 1) % sources.size
                    })
                    FocusableTVButton("Back", vm::back)
                }
            }
        }
    }
}

/** Focusable progress bar: Left/Right seek by 10 seconds while it has focus. */
@Composable
private fun SeekBar(position: Long, buffered: Long, duration: Long, onSeekBy: (Long) -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    fun fraction(value: Long) = if (duration > 0) (value.toFloat() / duration).coerceIn(0f, 1f) else 0f
    Box(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).height(if (focused) 10.dp else 6.dp)
            .onPreviewKeyEvent {
                if (it.type == KeyEventType.KeyDown && (it.key == Key.DirectionLeft || it.key == Key.DirectionRight)) {
                    onSeekBy(if (it.key == Key.DirectionLeft) -SEEK_MS else SEEK_MS)
                    true
                } else false
            }
            .focusable(interactionSource = source)
            .clip(RoundedCornerShape(5.dp)).background(Color(0x33FFFFFF))
    ) {
        Box(Modifier.fillMaxWidth(fraction(buffered)).fillMaxHeight().background(Color(0x55FFFFFF)))
        Box(Modifier.fillMaxWidth(fraction(position)).fillMaxHeight().background(Violet))
    }
}
