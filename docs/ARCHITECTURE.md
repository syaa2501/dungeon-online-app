# Arsitektur Sistem — Dungeon Online

## 1. Prinsip Desain Utama
1. **Luring-Pertama & Bertahap (*Offline-First*):** Seluruh alur *tabletop* (pembuatan karakter, lembar aksi bebas, lemparan dadu, log cerita, dan *save/resume*) dapat berjalan secara lokal di perangkat tanpa ketergantungan layanan berbayar.
2. **Pemisahan Tegas AI vs Rules Engine:** LLM dilarang menentukan hasil dadu maupun mengubah HP/inventaris secara langsung. Semua perubahan *state* wajib melewati validasi `RulesEngine`.
3. **Isolasi Saluran Suara vs Aksi DM:** Obrolan suara antar-pemain tidak pernah dikirim ke STT maupun model AI. Input hanya dikirim ke AI setelah pemain mengonfirmasi tombol **"Kirim ke DM"**.
4. **Zero Secrets di Aplikasi Android:** Tidak ada API key AI atau kredensial rahasia di dalam APK. Panggilan AI daring hanya diizinkan melalui *backend proxy* yang aman, atau diganti `LocalMockDmAdapter` saat mode luring.

## 2. Lapisan Arsitektur Aplikasi
- **Lapisan Presentasi (`ui/` — Kotlin + Jetpack Compose Portrait):**
  - Layar lobi/kampanye, ruang sesi utama, lembar karakter, panel dadu, kotak aksi bebas + pratinjau koreksi transkrip, bilah kontrol suara, dan kanvas peta 2D opsional.
- **Lapisan Domain (`domain/` — Kotlin Murni, Tanpa Ketergantungan Cloud):**
  - `RulesEngine`: Evaluasi atribut, *modifier*, *DC*, kondisi aktif, dan validasi perubahan *state*.
  - `DiceRoller`: Generator dadu teraudit (`d4`, `d6`, `d8`, `d10`, `d12`, `d20`, `d100`) yang mencatat hasil tiap dadu, *modifier*, total, tujuan, pemain, dan waktu.
  - `AiDmGateway` (Antarmuka):
    - `LocalMockDmAdapter`: Narator deterministik lokal untuk prototipe *budget 0* dan mode *fallback* saat kuota AI habis.
    - `RemoteProxyDmAdapter`: Klien HTTPS menuju *backend proxy* (aktif hanya jika *backend* gratis terverifikasi).
- **Lapisan Data & Perangkat (`data/`):**
  - `LocalCampaignStore` (`Room DB` / `DataStore`): Penyimpanan lokal untuk *save/resume*, *cache* sesi, dan pemulihan saat koneksi terputus.
  - `SpeechToTextController` & `TextToSpeechController`: Pembungkus API bawaan Android dengan indikator status dan *fallback* teks penuh.
  - `ExperimentalVoiceTransport`: Modul *proof-of-concept* WebRTC P2P terisolasi (*mute*, *push-to-talk*, *host mute*) tanpa rekaman server.

## 3. Pemisahan State Kampanye
State tidak disimpan sebagai riwayat obrolan tunggal, melainkan dipisah menjadi entitas terstruktur:
1. `CampaignConfig` (aturan, batas pemain, kebijakan privasi).
2. `CharacterState` (atribut, kemampuan, `Tenaga`, inventaris, kondisi, catatan, riwayat perubahan).
3. `SceneState` (judul adegan, lokasi, fakta terkonfirmasi, posisi token peta opsional).
4. `DiceEvent` (log audit setiap lemparan dadu).
5. `ActionEvent` (transkrip asli, transkrip terkoreksi, interpretasi AI, hasil aturan).
6. `NarrationEvent` & `SessionSummary` (narasi DM, ringkasan terverifikasi, dan `last_saved_at`).
