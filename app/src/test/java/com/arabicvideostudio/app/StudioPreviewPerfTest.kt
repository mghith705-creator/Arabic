package com.arabicvideostudio.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 6.0: pure logic behind the storyboard frame cache and playback clock. */
class StudioPreviewPerfTest {

    @Test
    fun sources_imageFirstByDefault() {
        val s = storyboardFrameSources("img", "vid", "image")
        assertEquals(listOf("image" to "img", "video" to "vid"), s)
    }

    @Test
    fun sources_videoFirstWhenPreferred() {
        val s = storyboardFrameSources("img", "vid", "video")
        assertEquals(listOf("video" to "vid", "image" to "img"), s)
    }

    @Test
    fun sources_skipBlankUris() {
        assertEquals(listOf("video" to "vid"),
            storyboardFrameSources("", "vid", "image"))
        assertTrue(storyboardFrameSources("", "", "video").isEmpty())
    }

    @Test
    fun frameKey_distinguishesKindAndUri() {
        assertTrue(storyboardFrameKey("image", "a") !=
            storyboardFrameKey("video", "a"))
        assertTrue(storyboardFrameKey("image", "a") !=
            storyboardFrameKey("image", "b"))
        assertEquals(storyboardFrameKey("image", "a"),
            storyboardFrameKey("image", "a"))
    }

    @Test
    fun playbackClock_scalesRealElapsedTime() {
        assertEquals(100L, playbackAdvanceMs(100L, 1))
        assertEquals(200L, playbackAdvanceMs(100L, 2))
    }

    @Test
    fun playbackClock_lateTickDoesNotSlowPlayback() {
        // A 350 ms tick must advance 350 ms of media, not a fixed 100 ms.
        assertEquals(350L, playbackAdvanceMs(350L, 1))
        assertEquals(700L, playbackAdvanceMs(350L, 2))
    }

    @Test
    fun playbackClock_guardsNegativeAndBadSpeed() {
        assertEquals(0L, playbackAdvanceMs(-50L, 2))
        assertEquals(100L, playbackAdvanceMs(100L, 0))
        assertEquals(800L, playbackAdvanceMs(100L, 100))
    }
}
