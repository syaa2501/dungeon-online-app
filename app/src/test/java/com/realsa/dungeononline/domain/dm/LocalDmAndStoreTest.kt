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

    private fun sampleState(): CampaignSessionState {
        val char = SessionCharacter(
            id = "c-1",
            name = "Rendi",
            attributes = CharacterAttributes(fisik = 2, akal = 1, karisma = 0),
            maxStamina = 14,
            currentStamina = 14
        )
        return CampaignSessionState(
            sessionId = "sess-local-1",
            campaignTitle = "Ekspedisi Luring",
            sceneTitle = "Gerbang Tua",
            sceneLocation = "Pelataran Batu",
            character = char,
            confirmedFacts = listOf("Gerbang terkunci dari sisi dalam."),
            logs = listOf(
                SessionLogEntry(
                    id = "init-1",
                    type = LogEntryType.NARRATION,
                    sender = "DM (Lokal)",
                    message = "Angin berembus di pelataran gerbang batu.",
                    createdAtEpochMs = 1000L
                )
            )
        )
    }

    @Test
    fun `ambiguous action triggers clarification without rolling dice`() {
        val dm = LocalMockDmAdapter(
            rulesEngine = RulesEngine(DiceRoller(random = Random(1), clock = { 2000L })),
            clock = { 2000L }
        )
        val res = dm.processFreeformAction(sampleState(), "cek")
        assertTrue(res.needsClarification)
        assertNotNull(res.clarificationQuestion)
        assertFalse(res.updatedState.logs.any { it.type == LogEntryType.DICE_AUDIT })
    }

    @Test
    fun `clear action produces auditable dice roll and updates log`() {
        val dm = LocalMockDmAdapter(
            rulesEngine = RulesEngine(DiceRoller(random = Random(5), clock = { 3000L })),
            clock = { 3000L }
        )
        val res = dm.processFreeformAction(sampleState(), "Aku memeriksa pintu gerbang dengan saksama")
        assertFalse(res.needsClarification)
        assertNotNull(res.checkEvaluation)
        assertTrue(res.updatedState.logs.any { it.type == LogEntryType.DICE_AUDIT })
        assertTrue(res.updatedState.logs.any { it.type == LogEntryType.NARRATION })
    }

    @Test
    fun `pause state and confirmed facts remain intact in session snapshot`() {
        val paused = sampleState().copy(
            isPaused = true,
            lastSavedAtEpochMs = 9999L,
            confirmedFacts = sampleState().confirmedFacts + "Kunci cadangan mungkin berada di pos penjaga."
        )
        assertEquals("Ekspedisi Luring", paused.campaignTitle)
        assertTrue(paused.isPaused)
        assertEquals(9999L, paused.lastSavedAtEpochMs)
        assertEquals(2, paused.confirmedFacts.size)
    }
}
