package com.realsa.dungeononline.domain.session

import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.PillarAttribute

enum class PlayMode(val label: String) {
    SINGLE_PLAYER("Single Player"),
    MULTIPLAYER_ROOM("Multiplayer Mabar")
}

enum class HeroRole(
    val title: String,
    val summary: String,
    val baseAttributes: CharacterAttributes
) {
    KSATRIA(
        title = "Ksatria",
        summary = "Garda depan tangguh pemecah rintangan fisik.",
        baseAttributes = CharacterAttributes(fisik = 2, akal = 0, karisma = 1)
    ),
    PENGINTAI(
        title = "Pengintai",
        summary = "Ahli jejak, jebakan, dan pengamatan taktis.",
        baseAttributes = CharacterAttributes(fisik = 1, akal = 2, karisma = 0)
    ),
    UTUSAN(
        title = "Utusan",
        summary = "Diplomat ulung pengendali negosiasi dan intrik.",
        baseAttributes = CharacterAttributes(fisik = 0, akal = 1, karisma = 2)
    ),
    CENDEKIAWAN(
        title = "Cendekiawan",
        summary = "Peneliti naskah kuno dan peracik ramuan.",
        baseAttributes = CharacterAttributes(fisik = 0, akal = 2, karisma = 1)
    );

    fun maxStamina(): Int = 10 + (baseAttributes.fisik.coerceIn(-1, 5) * 2)

    fun starterGear(): List<GearItem> = when (this) {
        KSATRIA -> listOf(
            GearItem("g-ks-1", "Pedang Panjang Besi", ItemSlot.SENJATA, "+1 Fisik untuk benturan jarak dekat", PillarAttribute.FISIK, 1, 0, true),
            GearItem("g-ks-2", "Perisai Kayu Berlapis", ItemSlot.ZIRAH, "+1 Fisik untuk pertahanan", PillarAttribute.FISIK, 1, 0, false),
            GearItem("g-ks-3", "Ramuan Pemulih", ItemSlot.KONSUMSI, "Memulihkan +4 Tenaga", null, 0, 4, false)
        )
        PENGINTAI -> listOf(
            GearItem("g-pg-1", "Busur Pendek Ringan", ItemSlot.SENJATA, "+1 Fisik untuk serangan cepat", PillarAttribute.FISIK, 1, 0, false),
            GearItem("g-pg-2", "Jubah Pengintai", ItemSlot.ZIRAH, "+1 Akal untuk pengamatan taktis", PillarAttribute.AKAL, 1, 0, true),
            GearItem("g-pg-3", "Ramuan Herbal", ItemSlot.KONSUMSI, "Memulihkan +4 Tenaga", null, 0, 4, false)
        )
        UTUSAN -> listOf(
            GearItem("g-ut-1", "Belati Perak", ItemSlot.SENJATA, "+1 Karisma saat bernegosiasi", PillarAttribute.KARISMA, 1, 0, true),
            GearItem("g-ut-2", "Jubah Bangsawan", ItemSlot.ZIRAH, "+1 Karisma untuk wibawa", PillarAttribute.KARISMA, 1, 0, false),
            GearItem("g-ut-3", "Tonik Penyegar", ItemSlot.KONSUMSI, "Memulihkan +4 Tenaga", null, 0, 4, false)
        )
        CENDEKIAWAN -> listOf(
            GearItem("g-cd-1", "Tongkat Penunjuk", ItemSlot.SENJATA, "+1 Akal untuk analisis simbol", PillarAttribute.AKAL, 1, 0, true),
            GearItem("g-cd-2", "Mantel Arsiparis", ItemSlot.ZIRAH, "+1 Akal untuk ketelitian", PillarAttribute.AKAL, 1, 0, false),
            GearItem("g-cd-3", "Ramuan Alkimia", ItemSlot.KONSUMSI, "Memulihkan +5 Tenaga", null, 0, 5, false)
        )
    }
}
