package com.realsa.dungeononline.domain.session

import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.PillarAttribute

enum class LogEntryType { NARRATION, PLAYER_ACTION, DICE_AUDIT, CLARIFICATION, SYSTEM }

enum class ItemSlot(val label: String) {
    SENJATA("Senjata"),
    ZIRAH("Zirah"),
    KONSUMSI("Konsumsi")
}

data class GearItem(
    val id: String,
    val name: String,
    val slot: ItemSlot,
    val description: String,
    val bonusAttribute: PillarAttribute? = null,
    val bonusValue: Int = 0,
    val staminaRestore: Int = 0,
    val equipped: Boolean = false
)

fun defaultStarterGear(): List<GearItem> = listOf(
    GearItem("g-1", "Belati Besi Tua", ItemSlot.SENJATA, "+1 Fisik saat aksi jarak dekat", PillarAttribute.FISIK, 1, 0, true),
    GearItem("g-2", "Jubah Pengelana", ItemSlot.ZIRAH, "+1 Akal untuk pengamatan taktis", PillarAttribute.AKAL, 1, 0, false),
    GearItem("g-3", "Ramuan Herbal", ItemSlot.KONSUMSI, "Memulihkan +4 Tenaga seketika", null, 0, 4, false)
)

data class SessionCharacter(
    val id: String,
    val name: String,
    val attributes: CharacterAttributes,
    val maxStamina: Int,
    val currentStamina: Int,
    val conditions: Set<ActiveCondition> = emptySet(),
    val level: Int = 1,
    val xp: Int = 0,
    val gold: Int = 25,
    val inventory: List<GearItem> = defaultStarterGear()
) {
    fun effectiveAttributes(): CharacterAttributes {
        val equipped = inventory.filter { it.equipped }
        val f = (attributes.fisik + equipped.filter { it.bonusAttribute == PillarAttribute.FISIK }.sumOf { it.bonusValue }).coerceIn(-1, 5)
        val a = (attributes.akal + equipped.filter { it.bonusAttribute == PillarAttribute.AKAL }.sumOf { it.bonusValue }).coerceIn(-1, 5)
        val k = (attributes.karisma + equipped.filter { it.bonusAttribute == PillarAttribute.KARISMA }.sumOf { it.bonusValue }).coerceIn(-1, 5)
        return CharacterAttributes(f, a, k)
    }

    fun xpToNextLevel(): Int = level * 100
}

data class SessionLogEntry(
    val id: String,
    val type: LogEntryType,
    val sender: String,
    val message: String,
    val createdAtEpochMs: Long
)

data class CampaignSessionState(
    val sessionId: String,
    val campaignTitle: String,
    val sceneTitle: String,
    val sceneLocation: String,
    val character: SessionCharacter,
    val confirmedFacts: List<String> = emptyList(),
    val logs: List<SessionLogEntry> = emptyList(),
    val isPaused: Boolean = false,
    val lastSavedAtEpochMs: Long? = null,
    val chapterIndex: Int = 0,
    val backdropTheme: String = "RUINS"
)
