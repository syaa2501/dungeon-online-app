package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.data.local.AiConfigProvider
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class HybridGeminiDmAdapterTest {
    private class FakeConfig(
        var mode: DmProviderMode = DmProviderMode.GEMINI_FREE_BYOK,
        var key: String = "test-user-key"
    ) : AiConfigProvider {
        override fun getProviderMode(): DmProviderMode = mode
        override fun getApiKey(): String = key
        override fun getModelName(): String = "gemini-2.5-flash"
    }

    private fun sampleState() = CampaignSessionState(
        sessionId = "s-1",
        campaignTitle = "Uji Hybrid",
        sceneTitle = "Gerbang Reruntuhan",
        sceneLocation = "Pelataran Utara",
        character = SessionCharacter("c-1", "Rendi", CharacterAttributes(2, 1, 0), 14, 14)
    )

    @Test
    fun usesAiNarrationWhenOnlineAndWithinQuotaWhileKeepingDiceAudit() {
        val local = LocalMockDmAdapter(RulesEngine(DiceRoller(Random(3), { 1000L })), { 1000L })
        val hybrid = HybridGeminiDmAdapter(
            localAdapter = local,
            configProvider = FakeConfig(),
            quotaGuard = FreeTierQuotaGuard(QuotaPolicy(2, 5)) { 1000L },
            isOnlineProvider = { true },
            transport = { _, _, _ -> "Gerbang batu bergetar membuka celah sempit." },
            clock = { 1000L }
        )
        val res = hybrid.processFreeformAction(sampleState(), "Aku memeriksa tuas gerbang dengan teliti")
        val lastNar = res.updatedState.logs.last { it.type == LogEntryType.NARRATION }
        assertEquals("DM (Gemini)", lastNar.sender)
        assertEquals("Gerbang batu bergetar membuka celah sempit.", lastNar.message)
        assertNotNull(res.checkEvaluation)
        assertNull(hybrid.lastFallbackReason)
    }

    @Test
    fun fallsBackToLocalDmWhenTransportFailsOrOffline() {
        val local = LocalMockDmAdapter(RulesEngine(DiceRoller(Random(3), { 1000L })), { 1000L })
        val hybrid = HybridGeminiDmAdapter(
            localAdapter = local,
            configProvider = FakeConfig(),
            quotaGuard = FreeTierQuotaGuard(QuotaPolicy(2, 5)) { 1000L },
            isOnlineProvider = { true },
            transport = { _, _, _ -> null },
            clock = { 1000L }
        )
        val res = hybrid.processFreeformAction(sampleState(), "Aku mendobrak pintu batu dengan paksa")
        val lastNar = res.updatedState.logs.last { it.type == LogEntryType.NARRATION }
        assertEquals("DM (Lokal)", lastNar.sender)
        assertNotNull(hybrid.lastFallbackReason)
    }
}
