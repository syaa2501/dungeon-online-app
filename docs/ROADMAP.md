# Peta Jalan Pengembangan — Dungeon Online (Prioritas Budget 0)

Setiap fase dikerjakan bertahap, diuji terlebih dahulu, dan tidak boleh melompat ke layanan berbayar tanpa verifikasi kuota gratis serta persetujuan pemilik proyek.

- [x] **Fase 0 — Repositori & Dokumentasi Awal:** Inisialisasi `syaa2501/dungeon-online-app`, `.gitignore`, dan 7 dokumen fondasi (`PRODUCT_BRIEF`, `ARCHITECTURE`, `COSTS_AND_FREE_TIERS`, `RULESET_V0.1`, `VOICE_AND_PRIVACY`, `ROADMAP`, `DECISIONS`).
- [x] **Fase 1 — Prototipe UI Portrait & Rules Engine Luring:**
  - [x] **1A:** Kerangka proyek Gradle Kotlin DSL, `RulesEngine` v0.1, `DiceRoller` teraudit, *unit test* JUnit4, dan CI GitHub Actions.
  - [x] **1B:** UI Android Jetpack Compose *portrait* untuk pembuatan karakter (*Tiga Pilar*) dan meja uji lempar dadu teraudit (`d4`–`d100`).
- [x] **Fase 2 — Alur Tabletop Teks & Save/Resume Lokal:** Input tindakan bebas berbasis teks, `LocalMockDmAdapter` untuk klarifikasi & respons DM terstruktur luring, log narasi/tindakan, serta simpan/muat (*save/resume*) lokal di perangkat.
- [ ] **Fase 3 — Evaluasi Kuota Gratis & Integrasi AI DM Aman:** Verifikasi resmi kuota gratis Google Gemini & Supabase, pembangunan *backend proxy* tanpa API key di APK, pembatas kuota harian, dan *fallback* otomatis saat kuota habis.
- [ ] **Fase 4 — Multiplayer Ruang Privat & Reconnect:** Pembuatan kampanye dengan batas `1–6` pemain *configurable*, kode undangan, validasi peran *Host/Player* di *backend*, sinkronisasi *state*, dan pemulihan koneksi terputus (*reconnect*).
- [ ] **Fase 5 — Suara AI (TTS/STT) & Voice Chat Eksperimental:** Android TTS (*volume, speed, stop, text fallback*), Android STT dengan koreksi transkrip pada tombol **"Kirim ke DM"**, serta *proof-of-concept* WebRTC P2P grup tanpa TURN berbayar.
- [ ] **Fase 6 — Peta 2D Opsional, Pengujian Lintas Perangkat & CI APK:** Kanvas peta 2D/grid sederhana opsional, pengujian seluruh skenario *test plan*, dan kompilasi `app-debug.apk` melalui GitHub Actions.
