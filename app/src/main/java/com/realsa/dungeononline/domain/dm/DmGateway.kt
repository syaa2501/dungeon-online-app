package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.domain.session.CampaignSessionState

enum class DmProviderMode {
    LOCAL_OFFLINE,
    GEMINI_FREE_BYOK
}

data class QuotaPolicy(
    val maxRequestsPerMinute: Int = 5,
    val maxRequestsPerDay: Int = 40
)

interface DmAdapter {
    fun advanceScene(state: CampaignSessionState): CampaignSessionState
    fun processFreeformAction(state: CampaignSessionState, rawPlayerInput: String): DmTurnResult
}
