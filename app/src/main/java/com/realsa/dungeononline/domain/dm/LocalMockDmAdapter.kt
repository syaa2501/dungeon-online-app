package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.domain.rules.CheckEvaluation
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.PillarAttribute
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionLogEntry
import java.util.UUID

data class DmTurnResult(
    val updatedState: CampaignSessionState,
    val needsClarification: Boolean = false,
    val clarificationQuestion: String? = null,
    val checkEvaluation: CheckEvaluation? = null
)

class LocalMockDmAdapter(
    private val rulesEngine: RulesEngine,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    fun processFreeformAction(state: CampaignSessionState, rawPlayerInput: String): DmTurnResult {
        val now = clock()
        val trimmed = rawPlayerInput.trim()
        if (trimmed.isBlank()) {
            val q = "Tindakan apa yang ingin kamu lakukan sekarang?"
            val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.CLARIFICATION, "DM (Lokal)", q, now)
            return DmTurnResult(state.copy(logs = state.logs + entry), true, q)
        }
        val actionEntry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.PLAYER_ACTION, state.character.name, trimmed, now)
        val lower = trimmed.lowercase()
        val ambiguous = lower.length <= 4 || lower in setOf("cek", "lihat", "jalan", "maju", "mundur", "buka", "serang", "bicara")
        if (ambiguous) {
            val q = "Maksudmu '$trimmed' bagaimana? Sebutkan target atau caranya (misalnya: memeriksa pintu atau membujuk penjaga)."
            val clar = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.CLARIFICATION, "DM (Lokal)", q, now)
            return DmTurnResult(state.copy(logs = state.logs + actionEntry + clar), true, q)
        }
        val attr = when {
            listOf("bujuk", "rayu", "negosiasi", "ancam", "bicara", "tawar", "yakinkan").any { it in lower } -> PillarAttribute.KARISMA
            listOf("periksa", "amati", "selidiki", "baca", "analisis", "pikir", "waspada", "cari").any { it in lower } -> PillarAttribute.AKAL
            else -> PillarAttribute.FISIK
        }
        val dc = if (listOf("sulit", "berat", "terkunci", "rahasia", "tegang").any { it in lower }) DifficultyClass.SULIT else DifficultyClass.STANDAR
        val check = rulesEngine.resolveAbilityCheck(
            sessionId = state.sessionId,
            userId = state.character.id,
            attributes = state.character.attributes,
            targetAttribute = attr,
            difficulty = dc,
            conditions = state.character.conditions,
            purpose = trimmed
        )
        val audit = SessionLogEntry(
            UUID.randomUUID().toString(), LogEntryType.DICE_AUDIT, "Sistem Aturan",
            "[${check.rollEvent.expression}] Dadunya: ${check.rollEvent.individualResults}, Dipilih: ${check.rollEvent.selectedResults}, Mod: ${check.effectiveModifier}, Total: ${check.rollEvent.total} vs ${dc.label} -> ${check.outcome.label}", now
        )
        val nar = when (check.outcome.name) {
            "CRITICAL_SUCCESS" -> "Hasil luar biasa untuk '$trimmed'! Kamu mendapat keuntungan jelas di ${state.sceneLocation}."
            "SUCCESS" -> "Usaha '$trimmed' berhasil sesuai rencana di ${state.sceneLocation}."
            "CRITICAL_FAILURE" -> "Kesalahan fatal saat '$trimmed' memicu komplikasi di ${state.sceneLocation}."
            else -> "Upaya '$trimmed' belum cukup menembus tantangan di ${state.sceneLocation}."
        }
        val dm = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Lokal)", nar, now)
        return DmTurnResult(state.copy(logs = state.logs + actionEntry + audit + dm), false, checkEvaluation = check)
    }
}
