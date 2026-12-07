package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CheckEvaluation
import com.realsa.dungeononline.domain.rules.CheckOutcome
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.PillarAttribute
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.ItemSlot
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionLogEntry
import com.realsa.dungeononline.domain.session.StoryArcEngine
import java.util.UUID

data class DmTurnResult(
    val updatedState: CampaignSessionState,
    val needsClarification: Boolean = false,
    val clarificationQuestion: String? = null,
    val checkEvaluation: CheckEvaluation? = null,
    val checkedAttribute: PillarAttribute? = null,
    val checkedDifficulty: DifficultyClass? = null
)

class LocalMockDmAdapter(
    private val rulesEngine: RulesEngine,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : DmAdapter {

    override fun advanceScene(state: CampaignSessionState): CampaignSessionState {
        val now = clock()
        val chapters = StoryArcEngine.chaptersFor(state.campaignTitle)
        val currentIdx = chapters.indexOfFirst { it.title == state.sceneTitle }
        val nextIdx = (currentIdx + 1) % chapters.size
        val next = chapters[nextIdx]
        val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Lokal)", next.narration, now)
        return state.copy(
            sceneTitle = next.title,
            sceneLocation = next.location,
            chapterIndex = nextIdx,
            backdropTheme = next.backdropTheme,
            logs = state.logs + entry
        )
    }

    fun useItem(state: CampaignSessionState, itemId: String): CampaignSessionState {
        val item = state.character.inventory.find { it.id == itemId } ?: return state
        val now = clock()
        return if (item.slot == ItemSlot.KONSUMSI) {
            val healed = (state.character.currentStamina + item.staminaRestore).coerceAtMost(state.character.maxStamina)
            val updatedChar = state.character.copy(currentStamina = healed, inventory = state.character.inventory.filterNot { it.id == itemId })
            val log = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.SYSTEM, "Tas", "${item.name} digunakan. Tenaga menjadi $healed/${updatedChar.maxStamina}.", now)
            state.copy(character = updatedChar, logs = state.logs + log)
        } else {
            val nextEquip = !item.equipped
            val updatedInv = state.character.inventory.map {
                when {
                    it.id == itemId -> it.copy(equipped = nextEquip)
                    it.slot == item.slot && nextEquip -> it.copy(equipped = false)
                    else -> it
                }
            }
            val label = if (nextEquip) "dipasang" else "dilepas"
            val log = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.SYSTEM, "Tas", "${item.name} $label.", now)
            state.copy(character = state.character.copy(inventory = updatedInv), logs = state.logs + log)
        }
    }

    override fun processFreeformAction(state: CampaignSessionState, rawPlayerInput: String): DmTurnResult {
        val now = clock()
        val trimmed = rawPlayerInput.trim()
        if (trimmed.isBlank()) {
            val q = "Tindakan apa yang ingin kamu lakukan sekarang?"
            return DmTurnResult(state.copy(logs = state.logs + SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.CLARIFICATION, "DM (Lokal)", q, now)), true, q)
        }
        val actionEntry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.PLAYER_ACTION, state.character.name, trimmed, now)
        val lower = trimmed.lowercase()

        if (listOf("istirahat", "pulih", "tidur", "berkemah").any { it in lower }) {
            val healed = (state.character.currentStamina + 3).coerceAtMost(state.character.maxStamina)
            val updatedChar = state.character.copy(currentStamina = healed, conditions = state.character.conditions - ActiveCondition.LELAH)
            val nar = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Lokal)", "Tenaga pulih menjadi $healed/${updatedChar.maxStamina}.", now)
            return DmTurnResult(state.copy(character = updatedChar, logs = state.logs + actionEntry + nar), false)
        }

        val ambiguous = lower.length <= 4 || lower in setOf("cek", "lihat", "jalan", "maju", "mundur", "buka", "serang", "bicara")
        if (ambiguous) {
            val q = "Maksudmu '$trimmed' bagaimana? Pilih salah satu pilihan cerita atau jelaskan targetnya."
            return DmTurnResult(state.copy(logs = state.logs + actionEntry + SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.CLARIFICATION, "DM (Lokal)", q, now)), true, q)
        }

        val attr = when {
            listOf("bujuk", "rayu", "negosiasi", "ancam", "bicara", "tawar", "yakinkan", "tenangkan", "dialog").any { it in lower } -> PillarAttribute.KARISMA
            listOf("periksa", "amati", "selidiki", "baca", "analisis", "pikir", "waspada", "cari", "susun", "matikan").any { it in lower } -> PillarAttribute.AKAL
            else -> PillarAttribute.FISIK
        }
        val dc = if (listOf("sulit", "berat", "terkunci", "rahasia", "tegang", "dobrak", "patahkan").any { it in lower }) DifficultyClass.SULIT else DifficultyClass.STANDAR
        val check = rulesEngine.resolveAbilityCheck(
            sessionId = state.sessionId,
            userId = state.character.id,
            attributes = state.character.effectiveAttributes(),
            targetAttribute = attr,
            difficulty = dc,
            conditions = state.character.conditions,
            purpose = trimmed
        )

        var newStamina = state.character.currentStamina
        var newConditions = state.character.conditions
        var newFacts = state.confirmedFacts
        var newXp = state.character.xp
        var newLevel = state.character.level
        var newGold = state.character.gold

        when (check.outcome) {
            CheckOutcome.CRITICAL_SUCCESS -> { newXp += 50; newGold += 10; newFacts = (newFacts + "Keunggulan: $trimmed").takeLast(5) }
            CheckOutcome.SUCCESS -> { newXp += 25; newGold += 5; newFacts = (newFacts + "Berhasil: $trimmed").takeLast(5) }
            CheckOutcome.CRITICAL_FAILURE -> {
                newStamina = (newStamina - 2).coerceAtLeast(0)
                newConditions = if (newStamina == 0) newConditions + ActiveCondition.TUMBANG else newConditions + ActiveCondition.TERPOJOK
            }
            CheckOutcome.FAILURE -> if (attr == PillarAttribute.FISIK) newStamina = (newStamina - 1).coerceAtLeast(0)
        }
        while (newXp >= newLevel * 100) {
            newXp -= newLevel * 100
            newLevel++
            newStamina = (newStamina + 2).coerceAtMost(state.character.maxStamina)
        }

        val updatedChar = state.character.copy(currentStamina = newStamina, conditions = newConditions, level = newLevel, xp = newXp, gold = newGold)
        val audit = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.DICE_AUDIT, "Sistem Aturan", "[${check.rollEvent.expression}] Dadu: ${check.rollEvent.individualResults}, Mod: ${check.effectiveModifier}, Total: ${check.rollEvent.total} vs ${dc.label} -> ${check.outcome.label}", now)
        val nar = when (check.outcome) {
            CheckOutcome.CRITICAL_SUCCESS -> "Hasil luar biasa untuk '$trimmed'! (+50 XP, Lv.$newLevel). Jalur babak berikutnya terbuka lebar!"
            CheckOutcome.SUCCESS -> "Usaha '$trimmed' berhasil di ${state.sceneLocation}. (+25 XP). Kamu siap melanjutkan ke babak berikutnya."
            CheckOutcome.CRITICAL_FAILURE -> "Kesalahan fatal saat '$trimmed'! Tenaga tersisa $newStamina/${updatedChar.maxStamina}."
            CheckOutcome.FAILURE -> "Upaya '$trimmed' belum berhasil menembus hambatan di ${state.sceneLocation}."
        }
        val dm = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Lokal)", nar, now)
        return DmTurnResult(state.copy(character = updatedChar, confirmedFacts = newFacts, logs = state.logs + actionEntry + audit + dm), false, checkEvaluation = check, checkedAttribute = attr, checkedDifficulty = dc)
    }
}
