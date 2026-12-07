package com.realsa.dungeononline.domain.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RulesEngineTest {

    @Test
    fun `initial attribute distribution requires permutation of 2, 1, and 0`() {
        val engine = RulesEngine()
        assertTrue(engine.validateInitialAttributes(CharacterAttributes(fisik = 2, akal = 1, karisma = 0)))
        assertTrue(engine.validateInitialAttributes(CharacterAttributes(fisik = 0, akal = 2, karisma = 1)))
        assertFalse(engine.validateInitialAttributes(CharacterAttributes(fisik = 2, akal = 2, karisma = 0)))
        assertFalse(engine.validateInitialAttributes(CharacterAttributes(fisik = 3, akal = 0, karisma = 0)))
    }

    @Test
    fun `stamina and modifier calculation obey ruleset v0_1 caps and conditions`() {
        val engine = RulesEngine()
        assertEquals(14, engine.calculateMaxStamina(fisik = 2))
        assertEquals(8, engine.calculateMaxStamina(fisik = -1))

        val attrs = CharacterAttributes(fisik = 2, akal = 1, karisma = 0)
        // Situational modifier dibatasi maksimal +2 meski input +5
        val cappedMod = engine.calculateEffectiveModifier(
            attributes = attrs,
            targetAttribute = PillarAttribute.FISIK,
            situationalModifier = 5,
            conditions = setOf(ActiveCondition.LELAH)
        )
        // 2 (Fisik) + 2 (cap situasi) - 1 (Lelah) = 3
        assertEquals(3, cappedMod)
    }

    @Test
    fun `outcome classification handles natural 1, natural 20, margin +5, and standard thresholds`() {
        val engine = RulesEngine()
        assertEquals(CheckOutcome.CRITICAL_FAILURE, engine.classifyD20Outcome(naturalRoll = 1, total = 25, dc = 8))
        assertEquals(CheckOutcome.CRITICAL_SUCCESS, engine.classifyD20Outcome(naturalRoll = 20, total = 20, dc = 25))
        assertEquals(CheckOutcome.CRITICAL_SUCCESS, engine.classifyD20Outcome(naturalRoll = 15, total = 17, dc = 12))
        assertEquals(CheckOutcome.SUCCESS, engine.classifyD20Outcome(naturalRoll = 10, total = 12, dc = 12))
        assertEquals(CheckOutcome.FAILURE, engine.classifyD20Outcome(naturalRoll = 9, total = 11, dc = 12))
    }

    @Test
    fun `ability check records auditable roll event and applies terpojok disadvantage`() {
        val engine = RulesEngine(DiceRoller(random = Random(99), clock = { 5000L }))
        val evaluation = engine.resolveAbilityCheck(
            sessionId = "session-alpha",
            userId = "player-1",
            attributes = CharacterAttributes(fisik = 2, akal = 1, karisma = 0),
            targetAttribute = PillarAttribute.FISIK,
            difficulty = DifficultyClass.STANDAR,
            conditions = setOf(ActiveCondition.TERPOJOK),
            purpose = "Menahan pintu gerbang batu"
        )
        assertEquals(RollMode.DISADVANTAGE, evaluation.rollEvent.mode)
        assertEquals("session-alpha", evaluation.rollEvent.sessionId)
        assertEquals("Menahan pintu gerbang batu", evaluation.rollEvent.purpose)
    }
}
