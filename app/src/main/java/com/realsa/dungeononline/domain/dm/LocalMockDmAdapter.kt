package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CheckEvaluation
import com.realsa.dungeononline.domain.rules.CheckOutcome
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
    private val scenes = listOf(
        "Gerbang Reruntuhan" to "Pelataran Utara",
        "Aula Pilar Tua" to "Sayap Barat",
        "Pos Penjaga Bawah Tanah" to "Koridor Tengah",
        "Ruang Segel Kuno" to "Inti Reruntuhan"
    )

    fun advanceScene(state: CampaignSessionState): CampaignSessionState {
        val now = clock()
        val idx = scenes.indexOfFirst { it.first == state.sceneTitle }
        val next = scenes[(idx + 1) % scenes.size]
        val entry = SessionLogEntry(
            UUID.randomUUID().toString(),
            LogEntryType.NARRATION,
            "DM (Lokal)",
            "Babak berlanjut ke ${next.first} (${next.second}). Situasi baru menanti tindakanmu.",
            now
        )
        return state.copy(
            sceneTitle = next.first,
            sceneLocation = next.second,
            logs = state.logs + entry
        )
    }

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

        if (listOf("istirahat", "pulih", "tidur", "berkemah").any { it in lower }) {
            val healed = (state.character.currentStamina + 3).coerceAtMost(state.character.maxStamina)
            val updatedChar = state.character.copy(
                currentStamina = healed,
                conditions = state.character.conditions - ActiveCondition.LELAH
            )
            val nar = SessionLogEntry(
                UUID.randomUUID().toString(),
                LogEntryType.NARRATION,
                "DM (Lokal)",
                "Kamu mengambil jeda sejenak di ${state.sceneLocation}. Tenaga pulih menjadi $healed/${updatedChar.maxStamina}.",
                now
            )
            return DmTurnResult(state.copy(character = updatedChar, logs = state.logs + actionEntry + nar), false)
        }

        val ambiguous = lower.length <= 4 || lower in setOf("cek", "lihat", "jalan", "maju", "mundur", "buka", "serang", "bicara")
        if (ambiguous) {
            val q = "Maksudmu '$trimmed' bagaimana? Pilih aksi cepat atau sebutkan targetnya."
            val clar = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.CLARIFICATION, "DM (Lokal)", q, now)
            return DmTurnResult(state.copy(logs = state.logs + actionEntry + clar), true, q)
        }

        val attr = when {
            listOf("bujuk", "rayu", "negosiasi", "ancam", "bicara", "tawar", "yakinkan").any { it in lower } -> PillarAttribute.KARISMA
            listOf("periksa", "amati", "selidiki", "baca", "analisis", "pikir", "waspada", "cari").any { it in lower } -> PillarAttribute.AKAL
            else -> PillarAttribute.FISIK
        }
        val dc = if (listOf("sulit", "berat", "terkunci", "rahasia", "tegang", "dobrak").any { it in lower }) DifficultyClass.SULIT else DifficultyClass.STANDAR
        val check = rulesEngine.resolveAbilityCheck(
            sessionId = state.sessionId,
            userId = state.character.id,
            attributes = state.character.attributes,
            targetAttribute = attr,
            difficulty = dc,
            conditions = state.character.conditions,
            purpose = trimmed
        )

        var newStamina = state.character.currentStamina
        var newConditions = state.character.conditions
        var newFacts = state.confirmedFacts

        when (check.outcome) {
            CheckOutcome.CRITICAL_SUCCESS -> {
                newFacts = (newFacts + "Keunggulan di ${state.sceneTitle}: $trimmed").takeLast(5)
            }
            CheckOutcome.SUCCESS -> {
                newFacts = (newFacts + "Berhasil: $trimmed").takeLast(5)
            }
            CheckOutcome.CRITICAL_FAILURE -> {
                newStamina = (newStamina - 2).coerceAtLeast(0)
                newConditions = if (newStamina == 0) newConditions + ActiveCondition.TUMBANG else newConditions + ActiveCondition.TERPOJOK
            }
            CheckOutcome.FAILURE -> {
                if (attr == PillarAttribute.FISIK) {
                    newStamina = (newStamina - 1).coerceAtLeast(0)
                }
            }
        }

        val updatedChar = state.character.copy(currentStamina = newStamina, conditions = newConditions)
        val audit = SessionLogEntry(
            UUID.randomUUID().toString(),
            LogEntryType.DICE_AUDIT,
            "Sistem Aturan",
            "[${check.rollEvent.expression}] Dadunya: ${check.rollEvent.individualResults}, Mod: ${check.effectiveModifier}, Total: ${check.rollEvent.total} vs ${dc.label} -> ${check.outcome.label}",
            now
        )
        val nar = when (check.outcome) {
            CheckOutcome.CRITICAL_SUCCESS -> "Hasil luar biasa untuk '$trimmed'! Jalur berikutnya terbuka di ${state.sceneLocation}."
            CheckOutcome.SUCCESS -> "Usaha '$trimmed' berhasil sesuai rencana di ${state.sceneLocation}."
            CheckOutcome.CRITICAL_FAILURE -> "Kesalahan fatal saat '$trimmed'! Tenaga berkurang menjadi $newStamina/${updatedChar.maxStamina}."
            CheckOutcome.FAILURE -> "Upaya '$trimmed' belum berhasil menembus hambatan di ${state.sceneLocation}."
        }
        val dm = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Lokal)", nar, now)
        return DmTurnResult(
            updatedState = state.copy(
                character = updatedChar,
                confirmedFacts = newFacts,
                logs = state.logs + actionEntry + audit + dm
            ),
            needsClarification = false,
            checkEvaluation = check
        )
    }
}
