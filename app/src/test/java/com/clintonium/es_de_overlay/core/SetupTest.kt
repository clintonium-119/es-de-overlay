package com.clintonium.es_de_overlay.core

import com.clintonium.es_de_overlay.core.SetupStep.CONTROLLER_BUTTON
import com.clintonium.es_de_overlay.core.SetupStep.ESDE_FOLDER
import com.clintonium.es_de_overlay.core.SetupStep.MENU_BUTTON
import com.clintonium.es_de_overlay.core.SetupStep.OVERLAY
import com.clintonium.es_de_overlay.core.SetupStep.ROMS_FOLDER
import com.clintonium.es_de_overlay.core.SetupStep.SHIZUKU
import com.clintonium.es_de_overlay.core.SetupStep.SWITCHER
import com.clintonium.es_de_overlay.core.SetupStep.TRY_IT
import com.clintonium.es_de_overlay.core.SetupStep.USAGE_ACCESS
import com.clintonium.es_de_overlay.core.SetupStep.WELCOME
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SetupTest {
    private val requirements = setOf(ESDE_FOLDER, ROMS_FOLDER, OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON)
    private val optional = setOf(SHIZUKU, SWITCHER)

    @Test
    fun `a first run with nothing ready gives all ten steps in order`() {
        assertEquals(
            listOf(WELCOME, ESDE_FOLDER, ROMS_FOLDER, OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON, MENU_BUTTON, SHIZUKU, SWITCHER, TRY_IT),
            setupSteps(requirements + optional, walked = false),
        )
    }

    @Test
    fun `a first run with Shizuku ready leaves out its step`() {
        assertEquals(
            listOf(WELCOME, ESDE_FOLDER, ROMS_FOLDER, OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON, MENU_BUTTON, SWITCHER, TRY_IT),
            setupSteps(requirements + SWITCHER, walked = false),
        )
    }

    @Test
    fun `only the optional steps not ready and setup never walked through gives no steps`() {
        assertEquals(emptyList<SetupStep>(), setupSteps(optional, walked = false))
    }

    @Test
    fun `setup walked through with the optional steps not ready gives no steps`() {
        assertEquals(emptyList<SetupStep>(), setupSteps(optional, walked = true))
    }

    @Test
    fun `setup walked through, Usage access off and the optional steps not ready gives only the Usage access step`() {
        assertEquals(listOf(USAGE_ACCESS), setupSteps(optional + USAGE_ACCESS, walked = true))
    }

    @Test
    fun `a first run that has met its last requirement keeps the optional steps not ready`() {
        assertEquals(listOf(WELCOME, MENU_BUTTON, SHIZUKU, SWITCHER, TRY_IT), setupSteps(optional, walked = false, started = true))
    }

    @Test
    fun `a first run with the folders already picked skips the two folder steps`() {
        assertEquals(
            listOf(WELCOME, OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON, MENU_BUTTON, TRY_IT),
            setupSteps(setOf(OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON), walked = false),
        )
    }

    @Test
    fun `everything ready and setup never walked through gives no steps`() {
        assertEquals(emptyList<SetupStep>(), setupSteps(emptySet(), walked = false))
    }

    @Test
    fun `a first run keeps its last two steps once its last requirement is met`() {
        assertEquals(listOf(WELCOME, MENU_BUTTON, TRY_IT), setupSteps(emptySet(), walked = false, started = true))
    }

    @Test
    fun `setup walked through and Usage access off gives only the Usage access step`() {
        assertEquals(listOf(USAGE_ACCESS), setupSteps(setOf(USAGE_ACCESS), walked = true))
    }

    @Test
    fun `Run Setup Again with everything ready gives every step, the optional ones too`() {
        assertEquals(
            listOf(WELCOME, ESDE_FOLDER, ROMS_FOLDER, OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON, MENU_BUTTON, SHIZUKU, SWITCHER, TRY_IT),
            setupSteps(emptySet(), walked = true, again = true),
        )
    }

    @Test
    fun `an internal path gives primary and its folder`() {
        assertEquals("primary:ES-DE", storageDocumentId("/storage/emulated/0/ES-DE"))
        assertEquals("primary:", storageDocumentId("/storage/emulated/0/"))
    }

    @Test
    fun `a card path gives the card's id and its folder`() {
        assertEquals("7BEF-E760:ROMs", storageDocumentId("/storage/7BEF-E760/ROMs"))
        assertEquals("7BEF-E760:Games/ROMs", storageDocumentId("/storage/7BEF-E760/Games/ROMs/"))
    }

    @Test
    fun `a path outside shared storage gives null`() {
        assertNull(storageDocumentId("/data/user/0/org.es_de.frontend/files"))
        assertNull(storageDocumentId("/storage/emulated/10/ES-DE"))
        assertNull(storageDocumentId("/storage/self/primary/ES-DE"))
    }

    @Test
    fun `the ES-DE folder holding gamelists is chosen over an empty one on the other storage`() {
        val candidates = mapOf(
            "/storage/emulated/0/ES-DE" to emptyList(),
            "/storage/7BEF-E760/ES-DE" to listOf("collections", "gamelists", "logs", "settings", "themes"),
        )
        assertEquals("/storage/7BEF-E760/ES-DE", likelyFolder(candidates, ESDE_FOLDERS))
    }

    @Test
    fun `the ROMs folder holding ES-DE's systems is chosen over an empty one`() {
        val candidates = mapOf(
            "/storage/emulated/0/ROMs" to emptyList(),
            "/storage/7BEF-E760/ROMs" to listOf("3do", "gbc", "nes", "snes"),
        )
        assertEquals("/storage/7BEF-E760/ROMs", likelyFolder(candidates, setOf("gbc", "snes", "psx")))
    }

    @Test
    fun `no candidate holding any wanted folder gives null`() {
        val candidates = mapOf("/storage/emulated/0/ROMs" to listOf("Music"), "/storage/7BEF-E760/ROMs" to emptyList())
        assertNull(likelyFolder(candidates, setOf("gbc", "snes")))
        assertNull(likelyFolder(emptyMap(), ESDE_FOLDERS))
    }
}
