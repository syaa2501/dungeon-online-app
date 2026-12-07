package com.realsa.dungeononline.domain.session

import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CharacterAttributes

enum class LogEntryType {
    NARRATION,
    PLAYER_ACTION,
    DICE_AUDIT,
    CLARIFICATION,
    SYSTEM
}

data class SessionCharacter(
    val id: String,
    val name: String,
    val attributes: CharacterAttributes,
    val maxStamina: Int,
    val currentStamina: Int,
    val conditions: Set<ActiveCondition> = emptySet()
)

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
    val lastSavedAtEpochMs: Long? = null
)
