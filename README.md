# Dungeon Online

Game TTRPG berbasis teks untuk Android (Jetpack Compose & Material 3) dengan arsitektur **offline-first**, **budget $0**, dan **zero-secret**.

## Fitur Utama
- **Aturan Asli Tiga Pilar:** Atribut `Fisik`, `Akal`, dan `Karisma` (`-1..5`, alokasi standar `+2/+1/0`), perhitungan **Tenaga** (`10 + Fisik * 2`), dan **Kondisi** (`Lelah`, `Bingung`, `Terpojok`, `Tumbang`).
- **Dadu Teraudit (`d4`–`d100`):** Mendukung mode `NORMAL`, `ADVANTAGE`, dan `DISADVANTAGE`, evaluasi *Difficulty Class*, serta aturan *Natural 20 / Natural 1*.
- **Arena Taktis, Pahlawan & Papan Kampanye:** 4 skenario petualangan luring, progresi Level/XP/Emas, Tas Perlengkapan (`Senjata`, `Zirah`, `Konsumsi`), dan simpan/muat sesi lokal (`SharedPreferences`).
- **DM Hybrid & Pengaman Kuota ($0):** DM lokal otomatis sebagai *fallback* utama; mendukung kunci API Gemini gratis milik pengguna sendiri (*BYOK*, tersimpan lokal di perangkat) dengan pembatas kuota harian (`40/hari`, `5/menit`).
