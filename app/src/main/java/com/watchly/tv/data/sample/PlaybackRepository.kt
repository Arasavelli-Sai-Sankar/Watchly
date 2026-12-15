package com.watchly.tv.data.sample

import com.watchly.tv.data.model.Content

/** One playable stream. [subtitleUrl] is an optional external WebVTT file. */
data class PlaybackSource(val url: String, val label: String, val subtitleUrl: String? = null)

/** Replace the implementation (see [Playback]) to serve URLs from the backend. */
interface PlaybackRepository {
    /** Main stream first, then fallbacks the player can offer if it fails. */
    fun sources(content: Content, episode: String): List<PlaybackSource>
}

object Playback {
    var repository: PlaybackRepository = SamplePlaybackRepository
}

/** Public test streams (Blender open movies and Apple/Mux demo assets), all HTTPS. */
object SamplePlaybackRepository : PlaybackRepository {
    private val samples = listOf(
        PlaybackSource("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", "Big Buck Bunny (HLS)"),
        PlaybackSource("https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8", "Sintel (HLS, subtitles)"),
        PlaybackSource("https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4", "Big Buck Bunny (MP4)"),
        PlaybackSource(
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_ts/master.m3u8",
            "Apple demo (HLS, subtitles)"
        )
    )

    override fun sources(content: Content, episode: String): List<PlaybackSource> {
        val start = content.id % samples.size
        return samples.drop(start) + samples.take(start)
    }
}
