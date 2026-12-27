package com.arabicvideostudio.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

/** 5.8: pure decision logic for export-cache cleanup. */
class ExportStorageLogicTest {

    private val cache = File("/data/user/0/app/cache")

    private fun inCache(name: String) = File(cache, name).absolutePath

    @Test
    fun superseded_deletesOldOwnRenderNotReferenced() {
        val old = inCache("arabic_video_100.mp4")
        val result = supersededExportFile(old, inCache("arabic_video_200.mp4"),
            cache, emptyList())
        assertEquals(File(old), result)
    }

    @Test
    fun superseded_keepsWhenNoPreviousPath() {
        assertNull(supersededExportFile(null, inCache("arabic_video_2.mp4"),
            cache, emptyList()))
        assertNull(supersededExportFile("", inCache("arabic_video_2.mp4"),
            cache, emptyList()))
    }

    @Test
    fun superseded_keepsSameFile() {
        val same = inCache("arabic_video_5.mp4")
        assertNull(supersededExportFile(same, same, cache, emptyList()))
    }

    @Test
    fun superseded_keepsFileReferencedByHistory() {
        val old = inCache("arabic_video_100.mp4")
        assertNull(supersededExportFile(old, inCache("arabic_video_200.mp4"),
            cache, listOf(old)))
    }

    @Test
    fun superseded_neverDeletesForeignFiles() {
        val userFile = File("/sdcard/Movies/keep.mp4").absolutePath
        assertNull(supersededExportFile(userFile,
            inCache("arabic_video_2.mp4"), cache, emptyList()))
        // Right folder but not our naming pattern.
        assertNull(supersededExportFile(inCache("photo.mp4"),
            inCache("arabic_video_2.mp4"), cache, emptyList()))
        // Our naming but in a subfolder of cache.
        assertNull(supersededExportFile(
            File(cache, "sub/arabic_video_1.mp4").absolutePath,
            inCache("arabic_video_2.mp4"), cache, emptyList()))
    }
}
