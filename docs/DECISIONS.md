# Catatan Keputusan Arsitektur (ADR) — Dungeon Online

## ADR-001: Kebijakan Ketat Budget 0 ($0)
- **Keputusan:** Seluruh pengembangan MVP dijalankan tanpa biaya, tanpa kartu pembayaran, dan tanpa *auto-upgrade* layanan cloud.
- **Konsekuensi:** Fitur daring hanya diaktifkan setelah kuota gratis resmi diverifikasi; saat kuota habis, aplikasi berhenti memanggil layanan berbayar dan kembali ke mode lokal/teks.

## ADR-002: Pemisahan Repositori Baru (`syaa2501/dungeon-online-app`)
- **Keputusan:** Membuat repositori baru yang bersih dan terpisah total dari prototipe Godot lama di `~/dnd-online`.
- **Konsekuensi:** Tidak ada file lama yang dihapus, dipindahkan, atau dicampur ke arsitektur aplikasi sosial *tabletop* Android ini.

## ADR-003: Prioritas Luring-Pertama (*Local-First*) Sebelum Cloud
- **Keputusan:** Membangun UI *portrait*, `RulesEngine`, `DiceRoller`, alur aksi teks bebas, dan *save/resume* lokal terlebih dahulu sebelum menghubungkan *backend* daring atau AI eksternal.
- **Konsekuensi:** Aplikasi tetap memiliki nilai guna penuh dan dapat diuji di HP tanpa risiko kuota atau biaya jaringan.

## ADR-004: Pemisahan Mutlak Obrolan Pemain vs Input AI DM
- **Keputusan:** Suara *voice chat* antar-pemain dipisahkan dari jalur STT/AI. AI hanya menerima tindakan yang dikirim secara eksplisit melalui tombol **"Kirim ke DM"** setelah pratinjau/koreksi transkrip.
- **Konsekuensi:** Melindungi privasi percakapan grup, mencegah salah tafsir obrolan kasual sebagai aksi karakter, dan menghemat kuota pemrosesan AI.

## ADR-005: Ruleset Prototype v0.1 Orisinal & Terpisah dari LLM
- **Keputusan:** Menggunakan sistem aturan ringan orisinal (*Tiga Pilar: Fisik, Akal, Karisma + DC + dadu d4–d100*) yang dieksekusi oleh `RulesEngine`, bukan oleh model bahasa.
- **Konsekuensi:** Bebas hak cipta, deterministik, dapat diaudit melalui `DiceEvent`, dan mencegah AI mengarang hasil dadu.

## ADR-006: Larangan Menyimpan Secret di Aplikasi maupun Repositori
- **Keputusan:** API key, token, password, dan *keystore* tidak pernah disimpan di kode aplikasi Android maupun di GitHub.
- **Konsekuensi:** Panggilan AI daring wajib melalui *backend proxy* yang menyimpan *secret* di lingkungan server, atau dinonaktifkan bila *backend* gratis tidak tersedia.
