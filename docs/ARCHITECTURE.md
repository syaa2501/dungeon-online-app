# Arsitektur Sistem Dungeon Online

- `domain/rules/`: `DiceRoller.kt` & `RulesEngine.kt` — mesin dadu teraudit dan aturan Tiga Pilar murni Kotlin (deterministik, dapat diuji JVM).
- `domain/session/`: `SessionModels.kt` & `CampaignCatalog.kt` — state sesi kampanye, inventaris perlengkapan, progresi level, dan katalog skenario.
- `domain/dm/`: `DmGateway.kt`, `FreeTierQuotaGuard.kt`, `LocalMockDmAdapter.kt`, dan `HybridGeminiDmAdapter.kt` — kontrak DM *hybrid* yang mengunci hasil aturan dadu dan otomatis kembali ke DM lokal saat luring atau kuota habis.
- `data/local/`: `LocalSessionStore.kt` & `LocalAiConfigStore.kt` — penyimpanan JSON lokal dan konfigurasi BYOK di perangkat tanpa menyimpan *secret* di repositori.
- `ui/`: `ArenaPlayTab.kt`, `CharacterDiceTab.kt`, `CampaignBoardTab.kt`, `DiceOverlayCard.kt`, dan `AiConfigCard.kt` — antarmuka modular Jetpack Compose.
