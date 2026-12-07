package com.realsa.dungeononline.domain.rules

import java.util.UUID
import kotlin.random.Random

enum class DieType(val sides: Int, val label: String) {
    D4(4, "d4"),
    D6(6, "d6"),
    D8(8, "d8"),
    D10(10, "d10"),
    D12(12, "d12"),
    D20(20, "d20"),
    D100(100, "d100")
}

enum class RollMode {
    NORMAL,
    ADVANTAGE,
    DISADVANTAGE
}

enum class RollVisibility {
    PUBLIC,
    HOST_ONLY
}

data class DiceRollRequest(
    val sessionId: String,
    val userId: String,
    val dieType: DieType,
    val count: Int = 1,
    val modifier: Int = 0,
    val mode: RollMode = RollMode.NORMAL,
    val purpose: String,
    val visibility: RollVisibility = RollVisibility.PUBLIC
)

data class DiceRollEvent(
    val eventId: String,
    val sessionId: String,
    val userId: String,
    val expression: String,
    val individualResults: List<Int>,
    val selectedResults: List<Int>,
    val modifier: Int,
    val total: Int,
    val mode: RollMode,
    val purpose: String,
    val visibility: RollVisibility,
    val createdAtEpochMs: Long
)

class DiceRoller(
    private val random: Random = Random.Default,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    fun roll(request: DiceRollRequest): DiceRollEvent {
        require(request.count in 1..20) { "Jumlah dadu harus antara 1 sampai 20." }
        require(request.purpose.isNotBlank()) { "Tujuan lemparan dadu wajib diisi." }

        val rawRolls: List<Int>
        val keptRolls: List<Int>
        val exprPrefix: String

        if (request.dieType == DieType.D20 && request.mode != RollMode.NORMAL) {
            rawRolls = List(2) { random.nextInt(1, 21) }
            val chosen = if (request.mode == RollMode.ADVANTAGE) rawRolls.max() else rawRolls.min()
            keptRolls = listOf(chosen)
            exprPrefix = if (request.mode == RollMode.ADVANTAGE) "2d20kh1" else "2d20kl1"
        } else {
            rawRolls = List(request.count) { random.nextInt(1, request.dieType.sides + 1) }
            keptRolls = rawRolls
            exprPrefix = "${request.count}${request.dieType.label}"
        }

        val modText = when {
            request.modifier > 0 -> "+${request.modifier}"
            request.modifier < 0 -> "${request.modifier}"
            else -> ""
        }
        val total = keptRolls.sum() + request.modifier

        return DiceRollEvent(
            eventId = UUID.randomUUID().toString(),
            sessionId = request.sessionId,
            userId = request.userId,
            expression = "$exprPrefix$modText",
            individualResults = rawRolls,
            selectedResults = keptRolls,
            modifier = request.modifier,
            total = total,
            mode = request.mode,
            purpose = request.purpose.trim(),
            visibility = request.visibility,
            createdAtEpochMs = clock()
        )
    }
}
