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
    fun processFreeformAction(
        state: CampaignSessionState,
        rawPlayerInput: String
    ): DmTurnResult {
        val now = clock()
        val trimmed = rawPlayerInput.trim()

        if (trimmed.isBlank()) {
            val q = "Tindakan apa yang ingin kamu lakukan sekarang?"
            val entry = SessionLogEntry(
                id = UUID.randomUUID().toString(),
                type = LogEntryType.CLARIFICATION,
                sender = "DM (Lokal)",
                message = q,
                createdAtEpochMs = now
            )
            return DmTurnResult(
                updatedState = state.copy(logs = state.logs + entry),
                needsClarification = true,
                clarificationQuestion = q
            )
        }

        val actionEntry = SessionLogEntry(
            id = UUID.randomUUID().toString(),
            type = LogEntryType.PLAYER_ACTION,
            sender = state.character.name,
            message = trimmed,
            createdAtEpochMs = now
        )

        val lower = trimmed.lowercase()
        val isTooShortOrAmbiguous = lower.length <= 4 ||
            lower in setOf("cek", "lihat", "jalan", "maju", "mundur", "buka", "serang", "bicara")

        if (isTooShortOrAmbiguous) {
            val q = "Maksudmu '$trimmed' bagaimana? Sebutkan target atau cara melakukannya (misalnya: memeriksa pintu, mendobrak, atau membujuk penjaga)."
            val clarEntry = SessionLogEntry(
                id = UUID.randomUUID().toString(),
                type = LogEntryType.CLARIFICATION,
                sender = "DM (Lokal)",
                message = q,
                createdAtEpochMs = now
            )
            return DmTurnResult(
                updatedState = state.copy(logs = state.logs + actionEntry + clarEntry),
                needsClarification = true,
                clarificationQuestion = q
            )
        }

        val attribute = when {
            listOf("bujuk", "rayu", "negosiasi", "ancam", "bicara", "tawar", "yakinkan").any { it in lower } ->
                PillarAttribute.KARISMA
            listOf("periksa", "amati", "selidiki", "baca", "analisis", "pikir", "waspada", "cari").any { it in lower } ->
                PillarAttribute.AKAL
            else -> PillarAttribute.FISIK
        }

        val difficulty = when {
            listOf("sulit", "berat", "terkunci", "rahasia", "tegang").any { it in lower } ->
                DifficultyClass.SULIT
            else -> DifficultyClass.STANDAR
        }

        val check = rulesEngine.resolveAbilityCheck(
            sessionId = state.sessionId,
            userId = state.character.id,
            attributes = state.character.attributes,
            targetAttribute = attribute,
            difficulty = difficulty,
            conditions = state.character.conditions,
            purpose = trimmed
        )

        val auditEntry = SessionLogEntry(
            id = UUID.randomUUID().toString(),
            type = LogEntryType.DICE_AUDIT,
            sender = "Sistem Aturan",
            message = "[${check.rollEvent.expression}] Dadunya: ${check.rollEvent.individualResults}, " +
                "Dipilih: ${check.rollEvent.selectedResults}, Mod Efektif: ${check.effectiveModifier}, " +
                "Total: ${check.rollEvent.total} vs ${difficulty.label} -> ${check.outcome.label}",
            createdAtEpochMs = now
        )

        val narrationText = when (check.outcome.name) {
            "CRITICAL_SUCCESS" -> "Hasil luar biasa untuk '${trimmed}'! Kamu memperoleh keuntungan jelas di ${state.sceneLocation}."
            "SUCCESS" -> "Usaha '${trimmed}' berhasil sesuai rencana di ${state.sceneLocation}."
            "CRITICAL_FAILURE" -> "Kesalahan fatal saat '${trimmed}' memicu komplikasi tak terduga di ${state.sceneLocation}."
            else -> "Upaya '${trimmed}' belum cukup menembus tantangan saat ini di ${state.sceneLocation}."
        }

        val dmEntry = SessionLogEntry(
            id = UUID.randomUUID().toString(),
            type = LogEntryType.NARRATION,
            sender = "DM (Lokal)",
            message = narrationText,
            createdAtEpochMs = now
        )

        return DmTurnResult(
            updatedState = state.copy(
                logs = state.logs + actionEntry + auditEntry + dmEntry
            ),
            needsClarification = false,
            checkEvaluation = check
        )
    }
}
