package com.arabicvideostudio.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure-logic tests for the project recovery resolver (5.7). No Context needed:
 * recoverProjects() operates on raw candidate JSON strings only.
 */
class ProjectStoreLogicTest {

    private fun sampleProject() = VideoProject(
        id = "p1", title = "عينة", style = "سينمائي",
        scenes = listOf(Scene(id = "s1", title = "مشهد", duration = 8))
    )

    @Test
    fun recover_okFromMain() {
        val json = serializeProjects(listOf(sampleProject()))
        val r = recoverProjects(listOf(json, null, null, null))
        assertEquals(ProjectLoadStatus.OK, r.status)
        assertEquals(1, r.projects.size)
        assertEquals("p1", r.projects.first().id)
    }

    @Test
    fun recover_restoredFromBackupWhenMainMissing() {
        val json = serializeProjects(listOf(sampleProject()))
        val r = recoverProjects(listOf(null, json, null, null))
        assertEquals(ProjectLoadStatus.RESTORED_FROM_BACKUP, r.status)
        assertEquals(1, r.projects.size)
    }

    @Test
    fun recover_dataLostWhenAllCorrupt() {
        val r = recoverProjects(listOf("not json", "[bad", "{}", null))
        assertEquals(ProjectLoadStatus.DATA_LOST, r.status)
        assertTrue(r.projects.isEmpty())
    }

    @Test
    fun recover_emptyWhenNothingExisted() {
        val r = recoverProjects(listOf(null, null, null, null))
        assertEquals(ProjectLoadStatus.EMPTY, r.status)
        assertTrue(r.projects.isEmpty())
    }

    @Test
    fun recover_skipsOversizedCandidateAndUsesNext() {
        val oversized = "x".repeat(33_554_433)
        val valid = serializeProjects(listOf(sampleProject()))
        val r = recoverProjects(listOf(oversized, valid, null, null))
        assertEquals(ProjectLoadStatus.RESTORED_FROM_BACKUP, r.status)
        assertEquals(1, r.projects.size)
    }

    @Test
    fun recover_rejectsDuplicateSceneIds() {
        val dup = VideoProject(
            id = "p1", title = "ت",
            scenes = listOf(
                Scene(id = "s1", title = "أ", duration = 5),
                Scene(id = "s1", title = "ب", duration = 5)))
        val json = serializeProjects(listOf(dup))
        val r = recoverProjects(listOf(json, null, null, null))
        assertEquals(ProjectLoadStatus.DATA_LOST, r.status)
        assertTrue(r.projects.isEmpty())
    }

    @Test
    fun recover_rejectsOutOfRangeDuration() {
        val bad = VideoProject(
            id = "p1", title = "ت",
            scenes = listOf(Scene(id = "s1", title = "أ", duration = 99999)))
        val json = serializeProjects(listOf(bad))
        val r = recoverProjects(listOf(json, null, null, null))
        assertEquals(ProjectLoadStatus.DATA_LOST, r.status)
        assertTrue(r.projects.isEmpty())
    }

    @Test
    fun recover_roundTripPreservesFields() {
        val original = sampleProject().copy(
            narration = "نص التعليق", resolution = "1080",
            scenes = listOf(Scene(id = "s1", title = "أ", duration = 10,
                brightness = 0.5f, motionIntensity = 1.4f)))
        val json = serializeProjects(listOf(original))
        val r = recoverProjects(listOf(json, null, null, null))
        assertEquals(ProjectLoadStatus.OK, r.status)
        val back = r.projects.first()
        assertEquals("نص التعليق", back.narration)
        assertEquals("1080", back.resolution)
        assertEquals(10, back.scenes.first().duration)
        assertEquals(0.5f, back.scenes.first().brightness)
        assertEquals(1.4f, back.scenes.first().motionIntensity)
    }
}
