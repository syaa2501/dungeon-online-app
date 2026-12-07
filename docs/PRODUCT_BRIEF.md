# Product Brief — Dungeon Online

## 1. Ringkasan Produk
**Dungeon Online** adalah aplikasi ruang bermain *tabletop RPG* daring berorientasi layar *portrait* di Android. AI bertindak sebagai Dungeon Master (DM) yang membangun premis cerita, memerankan NPC, menafsirkan tindakan bebas pemain dalam bahasa alami, meminta klarifikasi jika tindakan ambigu, dan membawakan hasil narasi melalui teks serta suara. Pemain tetap memegang kendali penuh atas keputusan karakter mereka.

## 2. Prinsip & Batasan Budget 0
- Tidak ada biaya langganan, metode pembayaran, atau layanan yang otomatis menagih.
- Alur utama dibangun bertahap dari mode lokal/teks (*offline-first*) sebelum menghubungkan layanan daring.
- Apabila kuota gratis layanan daring habis atau tidak tersedia tanpa kartu pembayaran, fitur daring berhenti dengan pesan jelas tanpa menimbulkan biaya.
- Proyek 100% orisinal dan tidak menyalin dunia, cerita, aset, maupun aturan berhak cipta.

## 3. Konfigurasi Pemain & Kampanye
- Mendukung **1 hingga 6 pemain** per kampanye sesuai pengaturan *Host* (1 pemain = mode solo bersama AI DM).
- *Host* mengatur jumlah minimum dan maksimum pemain, opsi apakah *Host* ikut bermain sebagai karakter, gaya narasi, tingkat kesulitan, durasi sesi, dan kebijakan penyimpanan transkrip.
- Batas jumlah peserta divalidasi di UI maupun *backend*; sistem tidak mengklaim semua ukuran kelompok seimbang sebelum diuji secara nyata.

## 4. Batas MVP Bertahap
### Masuk dalam MVP
- Prototipe UI Android *portrait* dan *Ruleset v0.1* orisinal.
- Input tindakan bebas dalam bahasa alami (teks sebagai fondasi wajib; suara STT opsional dengan koreksi transkrip).
- Narasi AI DM berbasis konteks kampanye terstruktur (teks wajib; TTS perangkat opsional dengan tombol *Stop* dan *fallback* teks).
- Lembar karakter dasar, mesin dadu teraudit (`d4`–`d100`), log narasi/tindakan, dan *save/resume* sesi panjang.
- Ruang privat multi-pemain dengan kode undangan, validasi peran *Host/Player*, dan *reconnect* (setelah kuota gratis *backend* diverifikasi).
- *Voice chat* grup berbasis WebRTC P2P sebagai *proof-of-concept* eksperimental tanpa TURN berbayar.
- Peta 2D/grid sederhana opsional (*pan/zoom* sentuh, token karakter/NPC, tanpa *fog-of-war*).

### Dilarang Masuk MVP
- Blockchain, NFT, *marketplace*, pembayaran, atau transaksi uang nyata.
- *Voice chat* publik, *matchmaking* publik, rekaman suara permanen tanpa persetujuan, atau AI yang menyadap obrolan grup.
- Peta 3D, aset/aturan berhak cipta, atau layanan cloud yang mewajibkan billing aktif.
