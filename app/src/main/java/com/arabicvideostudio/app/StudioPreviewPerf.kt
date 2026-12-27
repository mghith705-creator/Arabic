package com.arabicvideostudio.app

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// ---------------------------------------------------------------------------
// 6.0 display-screen performance: storyboard frame cache, off-composition
// file checks and a real-time playback clock. Pure parts are unit-tested.
// ---------------------------------------------------------------------------

/** Ordered media sources for a storyboard frame, honouring preferredMedia.
 *  Blank URIs are skipped. Pure and unit-tested. */
fun storyboardFrameSources(imageUri: String, videoUri: String,
                           preferred: String): List<Pair<String, String>> {
    val order = if (preferred == "video") listOf("video", "image")
        else listOf("image", "video")
    return order.mapNotNull { kind ->
        val uri = if (kind == "image") imageUri else videoUri
        if (uri.isBlank()) null else kind to uri
    }
}

/** Cache key for one decoded storyboard frame (pure). */
fun storyboardFrameKey(kind: String, uri: String): String =
    "$kind|$uri|720"

/** Playback clock step: real elapsed milliseconds times the review speed.
 *  Keeps playback at true speed even when a tick arrives late (pure). */
fun playbackAdvanceMs(elapsedMs: Long, speed: Int): Long =
    elapsedMs.coerceAtLeast(0L) * speed.coerceIn(1, 8)

/** Decoded storyboard frames (~24 MB of pixels). Scene changes in the
 *  storyboard preview reuse frames instead of decoding again. */
object StoryboardFrameCache {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bitmap: Bitmap) { cache.put(key, bitmap) }
}

/** Cached frame for a scene if one exists, without decoding. Safe on the
 *  main thread (LruCache lookup only). */
fun cachedStoryboardFrame(imageUri: String, videoUri: String,
                          preferred: String): Bitmap? =
    storyboardFrameSources(imageUri, videoUri, preferred)
        .firstNotNullOfOrNull { (kind, uri) ->
            StoryboardFrameCache.get(storyboardFrameKey(kind, uri)) }

/** Loads (cache first, then decode) a storyboard frame. Call off the main
 *  thread when the cache misses. */
fun loadStoryboardFrame(context: Context, imageUri: String, videoUri: String,
                        preferred: String): Bitmap? {
    for ((kind, uri) in storyboardFrameSources(imageUri, videoUri, preferred)) {
        val key = storyboardFrameKey(kind, uri)
        val bmp = StoryboardFrameCache.get(key)
            ?: (if (kind == "image") decodeDownsampled(context, uri, 720)
                else storyboardVideoFrame(context, uri))
                ?.also { StoryboardFrameCache.put(key, it) }
        if (bmp != null) return bmp
    }
    return null
}

/** True when the file exists, checked on a background thread so that
 *  recomposition never performs disk I/O on the main thread. */
@Composable
fun rememberFileExists(path: String?): Boolean {
    val exists by produceState(false, path) {
        value = path != null && withContext(Dispatchers.IO) {
            File(path).exists()
        }
    }
    return exists
}
