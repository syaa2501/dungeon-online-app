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
        CampaignScenario(
            id = "sc-reruntuhan",
            title = "Gerbang Reruntuhan",
            subtitle = "Menembus benteng batu kuno yang dijaga mekanisme tua.",
            focusTag = "Fisik & Akal",
            initialSceneTitle = "Gerbang Reruntuhan",
            initialSceneLocation = "Pelataran Utara",
            initialFact = "Gerbang batu tertutup rapat dengan tuas berkarat.",
            openingNarration = "Kamu berdiri di depan gerbang reruntuhan kuno. Pilih aksi Tiga Pilar atau tulis tindakanmu."
        ),
        CampaignScenario(
            id = "sc-pelabuhan",
            title = "Kabut Pelabuhan Tua",
            subtitle = "Menyelidiki hilangnya kargo kapal dagang di dermaga malam.",
            focusTag = "Akal & Karisma",
            initialSceneTitle = "Dermaga Berkabut",
            initialSceneLocation = "Gudang Timur",
            initialFact = "Jejak peti basah mengarah ke gudang terkunci.",
            openingNarration = "Kabut tebal menyelimuti dermaga tua. Seorang penjaga dermaga tampak gelisah di dekat gudang."
        ),
        CampaignScenario(
            id = "sc-arsip",
            title = "Menara Arsip Terkunci",
            subtitle = "Memecahkan sandi ruang naskah sebelum fajar tiba.",
            focusTag = "Akal",
            initialSceneTitle = "Aula Naskah",
            initialSceneLocation = "Lantai Dua Menara",
            initialFact = "Tiga prasasti simbol mengelilingi meja pusat.",
            openingNarration = "Rak buku menjulang hingga langit-langit menara. Sebuah segel cahaya menutup peti utama."
        ),
        CampaignScenario(
            id = "sc-dewan",
            title = "Perjamuan Dewan Bayangan",
            subtitle = "Merundingkan gencatan senjata di tengah intrik para utusan.",
            focusTag = "Karisma",
            initialSceneTitle = "Balai Perjamuan",
            initialSceneLocation = "Sayap Selatan",
            initialFact = "Dua utusan utama saling mencurigai satu sama lain.",
            openingNarration = "Suasana balai terasa tegang. Setiap kata yang kamu ucapkan akan menentukan arah kesepakatan."
        )
    )

    fun startScenario(
        scenario: CampaignScenario,
        character: SessionCharacter,
        nowEpochMs: Long = System.currentTimeMillis()
    ): CampaignSessionState {
        val refreshedChar = character.copy(
            currentStamina = character.maxStamina,
            conditions = emptySet()
        )
        return CampaignSessionState(
            sessionId = "sess-${scenario.id}-$nowEpochMs",
            campaignTitle = scenario.title,
            sceneTitle = scenario.initialSceneTitle,
            sceneLocation = scenario.initialSceneLocation,
            character = refreshedChar,
            confirmedFacts = listOf(scenario.initialFact),
            logs = listOf(
                SessionLogEntry(
                    id = UUID.randomUUID().toString(),
                    type = LogEntryType.NARRATION,
                    sender = "DM (Lokal)",
                    message = scenario.openingNarration,
                    createdAtEpochMs = nowEpochMs
                )
            )
        )
    }
}
