package com.realsa.dungeononline.domain.rules

enum class PillarAttribute(val displayName: String) {
    FISIK("Fisik"),
    AKAL("Akal"),
    KARISMA("Karisma")
}

enum class DifficultyClass(val dc: Int, val label: String) {
    MUDAH(8, "Mudah (DC 8)"),
    STANDAR(12, "Standar (DC 12)"),
    SULIT(15, "Sulit (DC 15)"),
    SANGAT_SULIT(18, "Sangat Sulit (DC 18)")
}

enum class ActiveCondition(val label: String) {
    LELAH("Lelah"),
    BINGUNG("Bingung"),
    TERPOJOK("Terpojok"),
    TUMBANG("Tumbang")
}

enum class CheckOutcome(val label: String) {
    CRITICAL_FAILURE("Gagal Kritis"),
    FAILURE("Gagal"),
    SUCCESS("Sukses"),
    CRITICAL_SUCCESS("Sukses Kritis")
}

data class CharacterAttributes(
    val fisik: Int,
    val akal: Int,
    val karisma: Int
) {
    fun valueOf(attribute: PillarAttribute): Int = when (attribute) {
        PillarAttribute.FISIK -> fisik
        PillarAttribute.AKAL -> akal
        PillarAttribute.KARISMA -> karisma
    }
}

data class CheckEvaluation(
    val attribute: PillarAttribute,
    val difficulty: DifficultyClass,
    val effectiveModifier: Int,
    val rollEvent: DiceRollEvent,
    val outcome: CheckOutcome
)

class RulesEngine(
    private val diceRoller: DiceRoller = DiceRoller()
) {
    fun validateInitialAttributes(attributes: CharacterAttributes): Boolean {
        val values = listOf(attributes.fisik, attributes.akal, attributes.karisma)
        return values.sorted() == listOf(0, 1, 2)
    }

    fun calculateMaxStamina(fisik: Int): Int {
        require(fisik in -1..5) { "Nilai atribut Fisik di luar batas (-1..5)." }
        return 10 + (fisik * 2)
    }

    fun calculateEffectiveModifier(
        attributes: CharacterAttributes,
        targetAttribute: PillarAttribute,
        situationalModifier: Int = 0,
        conditions: Set<ActiveCondition> = emptySet()
    ): Int {
        val base = attributes.valueOf(targetAttribute).coerceIn(-1, 5)
        val clampedSituation = situationalModifier.coerceIn(-2, 2)
        val conditionPenalty = when {
            targetAttribute == PillarAttribute.FISIK && ActiveCondition.LELAH in conditions -> -1
            targetAttribute == PillarAttribute.AKAL && ActiveCondition.BINGUNG in conditions -> -1
            else -> 0
        }
        return base + clampedSituation + conditionPenalty
    }

    fun resolveAbilityCheck(
        sessionId: String,
        userId: String,
        attributes: CharacterAttributes,
        targetAttribute: PillarAttribute,
        difficulty: DifficultyClass,
        situationalModifier: Int = 0,
        requestedMode: RollMode = RollMode.NORMAL,
        conditions: Set<ActiveCondition> = emptySet(),
        purpose: String,
        visibility: RollVisibility = RollVisibility.PUBLIC
    ): CheckEvaluation {
        require(ActiveCondition.TUMBANG !in conditions) {
            "Karakter dalam kondisi Tumbang dan tidak dapat melakukan tes kemampuan."
        }

        val effectiveMode = if (
            targetAttribute == PillarAttribute.FISIK &&
            ActiveCondition.TERPOJOK in conditions &&
            requestedMode == RollMode.NORMAL
        ) {
            RollMode.DISADVANTAGE
        } else {
            requestedMode
        }

        val modifier = calculateEffectiveModifier(
            attributes = attributes,
            targetAttribute = targetAttribute,
            situationalModifier = situationalModifier,
            conditions = conditions
        )

        val event = diceRoller.roll(
            DiceRollRequest(
                sessionId = sessionId,
                userId = userId,
                dieType = DieType.D20,
                count = 1,
                modifier = modifier,
                mode = effectiveMode,
                purpose = purpose,
                visibility = visibility
            )
        )

        val naturalD20 = event.selectedResults.first()
        val outcome = classifyD20Outcome(
            naturalRoll = naturalD20,
            total = event.total,
            dc = difficulty.dc
        )

        return CheckEvaluation(
            attribute = targetAttribute,
            difficulty = difficulty,
            effectiveModifier = modifier,
            rollEvent = event,
            outcome = outcome
        )
    }

    fun classifyD20Outcome(naturalRoll: Int, total: Int, dc: Int): CheckOutcome {
        return when {
            naturalRoll == 1 -> CheckOutcome.CRITICAL_FAILURE
            naturalRoll == 20 -> CheckOutcome.CRITICAL_SUCCESS
            total >= dc + 5 -> CheckOutcome.CRITICAL_SUCCESS
            total >= dc -> CheckOutcome.SUCCESS
            else -> CheckOutcome.FAILURE
        }
    }
}
