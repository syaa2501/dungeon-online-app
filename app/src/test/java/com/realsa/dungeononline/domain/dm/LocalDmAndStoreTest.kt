package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LocalDmAndStoreTest {
    private fun sampleState() = CampaignSessionState(
        sessionId = "sess-1",
        campaignTitle = "Ekspedisi Luring",
        sceneTitle = "Gerbang Tua",
        sceneLocation = "Pelataran Batu",
        character = SessionCharacter("c-1", "Rendi", CharacterAttributes(2, 1, 0), 14, 14),
        confirmedFacts = listOf("Gerbang terkunci."),
        logs = listOf(SessionLogEntry("init-1", LogEntryType.NARRATION, "DM", "Angin berembus.", 1000L))
    )

    @Test
    fun ambiguousActionRequestsClarificationWithoutDice() {
        val dm = LocalMockDmAdapter(RulesEngine(DiceRoller(Random(1), { 2000L })), { 2000L })
        val res = dm.processFreeformAction(sampleState(), "cek")
        assertTrue(res.needsClarification)
        assertNotNull(res.clarificationQuestion)
        assertFalse(res.updatedState.logs.any { it.type == LogEntryType.DICE_AUDIT })
    }

    @Test
    fun clearActionRollsDiceAndAddsNarration() {
        val dm = LocalMockDmAdapter(RulesEngine(DiceRoller(Random(5), { 3000L })), { 3000L })
        val res = dm.processFreeformAction(sampleState(), "Aku memeriksa pintu gerbang dengan saksama")
        assertFalse(res.needsClarification)
        assertNotNull(res.checkEvaluation)
        assertTrue(res.updatedState.logs.any { it.type == LogEntryType.DICE_AUDIT })
        assertTrue(res.updatedState.logs.any { it.type == LogEntryType.NARRATION })
    }

    @Test
    fun sessionSnapshotRetainsPauseAndFacts() {
        val paused = sampleState().copy(isPaused = true, lastSavedAtEpochMs = 9999L)
        assertEquals("Ekspedisi Luring", paused.campaignTitle)
        assertTrue(paused.isPaused)
        assertEquals(9999L, paused.lastSavedAtEpochMs)
    }

    @Test
    fun advanceSceneAndRestUpdateGameFlow() {
        val dm = LocalMockDmAdapter(RulesEngine(DiceRoller(Random(2), { 4000L })), { 4000L })
        val firstScene = dm.advanceScene(sampleState())
        assertEquals("Gerbang Reruntuhan", firstScene.sceneTitle)
        val secondScene = dm.advanceScene(firstScene)
        assertEquals("Aula Pilar Tua", secondScene.sceneTitle)
        val tired = secondScene.copy(character = secondScene.character.copy(currentStamina = 8))
        val rested = dm.processFreeformAction(tired, "Aku beristirahat sejenak")
        assertEquals(11, rested.updatedState.character.currentStamina)
    }
}
