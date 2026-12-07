package com.realsa.dungeononline.domain.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DiceRollerTest {

    @Test
    fun `all supported dice produce values within valid range`() {
        val roller = DiceRoller(random = Random(42), clock = { 1_700_000_000_000L })
        for (die in DieType.entries) {
            val event = roller.roll(
                DiceRollRequest(
                    sessionId = "sess-1",
                    userId = "user-1",
                    dieType = die,
                    count = 2,
                    modifier = 1,
                    purpose = "Uji rentang ${die.label}"
                )
            )
            assertEquals(2, event.individualResults.size)
            assertTrue(event.individualResults.all { it in 1..die.sides })
            assertEquals(event.selectedResults.sum() + 1, event.total)
            assertEquals("2${die.label}+1", event.expression)
        }
    }

    @Test
    fun `advantage and disadvantage select highest and lowest d20`() {
        val advRoller = DiceRoller(random = Random(7), clock = { 100L })
        val adv = advRoller.roll(
            DiceRollRequest(
                sessionId = "s1",
                userId = "u1",
                dieType = DieType.D20,
                modifier = 2,
                mode = RollMode.ADVANTAGE,
                purpose = "Melompati jurang"
            )
        )
        assertEquals(2, adv.individualResults.size)
        assertEquals(listOf(adv.individualResults.max()), adv.selectedResults)
        assertEquals("2d20kh1+2", adv.expression)

        val disRoller = DiceRoller(random = Random(7), clock = { 100L })
        val dis = disRoller.roll(
            DiceRollRequest(
                sessionId = "s1",
                userId = "u1",
                dieType = DieType.D20,
                modifier = -1,
                mode = RollMode.DISADVANTAGE,
                purpose = "Menghindar saat terpojok"
            )
        )
        assertEquals(listOf(dis.individualResults.min()), dis.selectedResults)
        assertEquals("2d20kl1-1", dis.expression)
    }
}
