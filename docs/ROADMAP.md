# Masterplan Pengembangan Dungeon Online ($0 & Offline-First)

- [x] **Fase 1:** Mesin aturan Tiga Pilar, dadu teraudit (`d4`–`d100`), GitHub Actions CI, dan hook `pre-push` lokal.
- [x] **Fase 2:** Adaptor DM lokal (`LocalMockDmAdapter`), klarifikasi aksi ambigu, progresi babak, dan simpan/muat sesi (`LocalSessionStore`).
- [x] **Fase 2.5:** UI/UX *Dark Fantasy* — Arena & *Overlay* Dadu, Level/XP & Tas Perlengkapan, dan Papan Kampanye.
- [x] **Fase 3:** Integrasi DM *Hybrid* (`FreeTierQuotaGuard`, `LocalAiConfigStore`, `HybridGeminiDmAdapter`) dengan *fallback* luring otomatis.
- [x] **Fase 4:** Audit izin minimal `AndroidManifest.xml` dan dokumentasi teknis lengkap.
- [x] **Fase 5A:** Layar Login akun lokal, pemilihan Role otomatis (`+2/+1/0` & gear awal), dan pilihan mode Single Player / Multiplayer.
- [x] **Fase 5B:** Alur cerita 4 babak per kampanye, pilihan naratif kontekstual, ilustrasi latar adegan dinamis, dan dukungan foto galeri.
- [x] **Fase 5C:** Efek suara game PCM luring (`$0`) dan tombol mute/unmute di bar atas.
- [x] **Fase 5D:** Room untuk mabar multiplayer (`DNG-XXXX`), daftar anggota party, rekan pendamping luring, obrolan tim, dan sinkronisasi Supabase BYOK opsional.
