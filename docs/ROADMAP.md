# Masterplan Pengembangan Dungeon Online ($0 & Offline-First)

## Prinsip Inti
- **Aturan Asli 100%:** Tiga Pilar (Fisik, Akal, Karisma), Tenaga (`10 + Fisik * 2`), Kondisi (`Lelah`, `Bingung`, `Terpojok`, `Tumbang`), dan Dadu Teraudit (`d4`–`d100`).
- **Budget $0 & Zero-Secret:** Berjalan luring penuh tanpa server berbayar dan tanpa menyimpan kunci rahasia di kode sumber.

## Status Fase
- [x] **Fase 1:** Mesin aturan Tiga Pilar, dadu teraudit (`d4`–`d100`), GitHub Actions CI, dan hook `pre-push` lokal.
- [x] **Fase 2:** Adaptor DM lokal (`LocalMockDmAdapter`), klarifikasi aksi ambigu, progresi babak, dan simpan/muat sesi (`LocalSessionStore`).
- [ ] **Fase 2.5 — UI/UX Dark Fantasy (Aturan Asli):**
  - [x] **Tahap A:** Arena bermain taktis, dok karakter, aksi cepat Tiga Pilar, dan kartu *overlay* dadu teraudit.
  - [ ] **Tahap B:** Lembar Pahlawan (Level/XP) dan Tas Perlengkapan luring.
  - [ ] **Tahap C:** Papan Kampanye (pilih skenario petualangan).
- [ ] **Fase 3 — Integrasi AI & Cloud Gratis ($0):**
  - [x] **Langkah 1:** Kontrak `DmAdapter` dan pengaman kuota `FreeTierQuotaGuard`.
  - [ ] **Langkah 2:** Pengaturan BYOK lokal (`LocalAiConfigStore`) + klien HTTP ringan dengan *fallback* otomatis ke DM lokal.
  - [ ] **Langkah 3:** Sinkronisasi sesi/ruang ringan Supabase Free Tier (opsional).
- [ ] **Fase 4:** Audit keamanan, dokumentasi lengkap (`ARCHITECTURE.md`, `DECISIONS.md`), dan rilis final.
