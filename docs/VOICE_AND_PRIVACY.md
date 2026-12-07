# Kebijakan Privasi Suara, Transkrip, dan Izin Perangkat

## 1. Pemisahan Saluran Suara vs Input AI
- **Obrolan Grup Antar-Pemain:** Berjalan pada saluran terpisah untuk diskusi strategi tim. Audio maupun ucapan dalam obrolan grup **tidak pernah** dikirim ke *Speech-to-Text* (STT) maupun model AI DM.
- **Aksi Eksplisit ke AI DM:** Ucapan pemain hanya diproses menjadi teks ketika pemain secara sadar menekan tombol **"Katakan pada DM"** (*Push-to-Talk* aksi).
- **Koreksi Transkrip Wajib:** Hasil STT ditampilkan di layar pemain terlebih dahulu agar dapat dikoreksi sebelum pemain menekan tombol **"Kirim ke DM"**.

## 2. Transparansi Layanan Pihak Ketiga
- **WebRTC & TURN Relay:** *Voice chat* grup dirancang menggunakan koneksi langsung antar-perangkat (P2P). Jika jaringan seluler memblokir P2P dan memakai server *relay* (TURN), audio diteruskan sementara waktu nyata tanpa disimpan; pengguna diberi tahu bila koneksi memakai *relay*. Pada MVP dengan *budget 0*, server TURN berbayar tidak diaktifkan.
- **Android STT:** Pengenalan suara bawaan perangkat Android dapat memproses potongan audio melalui layanan pengenalan suara penyedia OS. Pemain selalu dapat menonaktifkan mikrofon dan menggunakan **input teks manual** secara penuh.

## 3. Izin Mikrofon & Kontrol Pengguna
- Izin `android.permission.RECORD_AUDIO` hanya diminta saat pengguna mengaktifkan fitur suara, disertai penjelasan yang mudah dipahami.
- Tersedia kontrol **Mute/Unmute**, **Push-to-Talk**, **Host Mute**, indikator visual saat mikrofon aktif, dan penghentian otomatis saat aplikasi masuk latar belakang bila diminta pengaturan.
- Tersedia pengaturan kecepatan, bahasa, volume, dan tombol **Stop** untuk suara narasi AI (TTS).

## 4. Penyimpanan, Retensi, dan Penghapusan Transkrip
- **Audio Voice Chat:** **Tidak disimpan permanen** di server maupun perangkat pada MVP.
- **Pengaturan Default Transkrip:** Transkrip aksi **tidak disimpan permanen secara default**.
- **Persetujuan Saat Penyimpanan Diaktifkan:** Jika *Host* mengaktifkan penyimpanan transkrip dan ringkasan untuk melanjutkan kampanye panjang, seluruh peserta diberi pemberitahuan jelas dan wajib menyetujuinya sebelum bergabung ke sesi.
- **Masa Retensi Otomatis:** Transkrip tersimpan dihapus otomatis paling lama **30 hari** setelah kampanye selesai, dengan opsi bagi *Host* memilih penghapusan segera setelah sesi berakhir atau **7 hari**.
- **Hak Hapus:** *Host* dapat menghapus seluruh transkrip atau menghapus kampanye kapan saja, dan pemain dapat menghapus data karakter serta riwayat aksinya saat keluar dari kampanye.
