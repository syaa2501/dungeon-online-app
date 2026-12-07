package com.realsa.dungeononline.domain.session

import java.util.UUID

data class CampaignScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val focusTag: String,
    val initialSceneTitle: String,
    val initialSceneLocation: String,
    val initialFact: String,
    val openingNarration: String
)

object CampaignCatalog {
    val allScenarios: List<CampaignScenario> = listOf(
        CampaignScenario("sc-reruntuhan", "Gerbang Reruntuhan", "Menembus benteng batu kuno dan mengungkap segel kristal.", "Fisik & Akal", "Gerbang Reruntuhan", "Pelataran Utara", "Gerbang batu tertutup rapat dengan tuas berkarat.", StoryArcEngine.chapterAt("Gerbang Reruntuhan", 0).narration),
        CampaignScenario("sc-pelabuhan", "Kabut Pelabuhan Tua", "Menyelidiki hilangnya kargo kapal dagang di dermaga malam.", "Akal & Karisma", "Dermaga Berkabut", "Gudang Timur", "Jejak peti basah mengarah ke gudang terkunci.", StoryArcEngine.chapterAt("Kabut Pelabuhan Tua", 0).narration),
        CampaignScenario("sc-arsip", "Menara Arsip Terkunci", "Memecahkan sandi ruang naskah sebelum fajar tiba.", "Akal", "Aula Naskah", "Lantai Dua Menara", "Tiga prasasti simbol mengelilingi meja pusat.", StoryArcEngine.chapterAt("Menara Arsip Terkunci", 0).narration),
        CampaignScenario("sc-dewan", "Perjamuan Dewan Bayangan", "Merundingkan gencatan senjata di tengah intrik para utusan.", "Karisma", "Balai Perjamuan", "Sayap Selatan", "Dua utusan utama saling mencurigai satu sama lain.", StoryArcEngine.chapterAt("Perjamuan Dewan Bayangan", 0).narration)
    )

    fun startScenario(
        scenario: CampaignScenario,
        character: SessionCharacter,
        nowEpochMs: Long = System.currentTimeMillis()
    ): CampaignSessionState {
        val ch0 = StoryArcEngine.chapterAt(scenario.title, 0)
        val refreshedChar = character.copy(currentStamina = character.maxStamina, conditions = emptySet())
        return CampaignSessionState(
            sessionId = "sess-${scenario.id}-$nowEpochMs",
            campaignTitle = scenario.title,
            sceneTitle = ch0.title,
            sceneLocation = ch0.location,
            character = refreshedChar,
            confirmedFacts = listOf(scenario.initialFact),
            logs = listOf(SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Lokal)", ch0.narration, nowEpochMs)),
            chapterIndex = 0,
            backdropTheme = ch0.backdropTheme
        )
    }
}
