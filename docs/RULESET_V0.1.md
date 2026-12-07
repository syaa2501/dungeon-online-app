# Ruleset Prototype v0.1 — Sistem Tiga Pilar (Orisinal)

> **Status:** Bahan Uji Purwarupa (Draf v0.1) — Bukan aturan final, sepenuhnya orisinal, dan dipisahkan dari UI maupun *prompt* AI.

## 1. Filosofi & Batasan AI
- Sistem ini dibuat khusus untuk **Dungeon Online** dan tidak menyalin aturan, istilah, maupun tabel dari permainan berhak cipta mana pun.
- AI DM bertugas menafsirkan niat tindakan pemain, menentukan apakah tindakan memerlukan tes kemampuan, dan menarasikan konsekuensinya.
- **Larangan Mutlak:** AI DM tidak boleh memilih atau mengarang angka dadu, tidak boleh mengubah hasil lemparan, dan tidak boleh mengubah `Tenaga` (HP) atau inventaris karakter tanpa validasi `RulesEngine`.

## 2. Atribut Karakter & Modifier
Setiap karakter memiliki **3 atribut dasar**:
1. **Fisik:** Tenaga otot, ketahanan tubuh, refleks, dan kelincahan.
2. **Akal:** Pengamatan, pengetahuan, analisis, dan taktik.
3. **Karisma:** Bujukan, negosiasi, gertakan, dan empati.

- **Distribusi Awal:** Saat membuat karakter baru, pemain membagikan nilai **`+2`**, **`+1`**, dan **`0`** ke ketiga atribut tersebut (rentang atribut valid: `-1` hingga `+5`).
- **Perhitungan Modifier:**
  `Modifier Total = Nilai Atribut + Modifier Situasi/Perlengkapan`
  *(Modifier tambahan dari situasi atau perlengkapan dibatasi antara `-2` hingga `+2` oleh `RulesEngine`).*

## 3. Target Kesulitan (DC) & Keunggulan
- `DC 8` — **Mudah:** Tindakan berisiko rendah bagi petualang terlatih.
- `DC 12` — **Standar:** Tantangan umum yang membutuhkan keahlian atau fokus.
- `DC 15` — **Sulit:** Rintangan berbahaya atau perlawanan aktif yang kuat.
- `DC 18` — **Sangat Sulit:** Tindakan ekstrem dengan peluang kecil.
- **Keunggulan (*Advantage*):** Melempar `2d20` dan mengambil nilai tertinggi (diberikan bila persiapan atau kerja sama tim memberi posisi unggul).
- **Kerugian (*Disadvantage*):** Melempar `2d20` dan mengambil nilai terendah (diberikan bila karakter terpojok atau terganggu kondisi negatif).

## 4. Penggunaan Jenis Dadu (`d4` – `d100`)
- **`d20` (Dadu Resolusi Utama):** Digunakan untuk setiap tes kemampuan berisiko (`1d20 + Modifier Total` vs `DC`).
- **`d4` (Skala Ringan):** Gangguan kecil, pemulihan singkat, atau durasi efek minor (`1–4` satuan).
- **`d6` (Skala Standar):** Dampak serangan/rintangan umum, pemulihan istirahat singkat, atau jumlah barang dasar.
- **`d8` (Skala Terlatih):** Dampak keahlian khusus, perlengkapan utama, atau bahaya menengah.
- **`d10` (Skala Berat):** Ancaman berbahaya, perangkap besar, atau ketahanan berat.
- **`d12` (Skala Ekstrem):** Dampak ancaman puncak atau kejadian adegan berskala besar.
- **`d100` (Dadu Peluang `1–100`):** Menentukan kejadian acak dunia atau isi temuan berdasarkan tabel peluang kampanye.

## 5. Penyelesaian Sukses, Gagal, dan Hasil Khusus
1. **Gagal Kritis (`d20 alami = 1`):** Tindakan gagal total dan memicu komplikasi baru pada adegan.
2. **Gagal (`Total < DC`):** Tindakan tidak mencapai tujuan utama, atau menimbulkan konsekuensi/kerugian.
3. **Sukses (`Total >= DC`):** Tindakan berhasil sesuai niat pemain.
4. **Sukses Kritis (`d20 alami = 20` atau `Total >= DC + 5`):** Tindakan berhasil sempurna disertai keuntungan tambahan pada adegan.

## 6. Ketahanan (`Tenaga`) & Kondisi Aktif
- `Tenaga Maksimal = 10 + (Fisik × 2)`.
- **Kondisi Terstruktur:**
  - `Lelah`: `-1` pada tes **Fisik**.
  - `Bingung`: `-1` pada tes **Akal**.
  - `Terpojok`: *Disadvantage* saat menghindar atau bertahan.
  - `Tumbang`: `Tenaga = 0`; karakter tidak dapat melakukan aksi berisiko hingga dibantu sekutu atau adegan berakhir.

## 7. Audit Log Dadu
Setiap lemparan dicatat ke entitas `DiceEvent` berisi `event_id`, `session_id`, `user_id`, `expression` (mis. `1d20+2`), `individual_results`, `modifier`, `total`, `purpose`, `visibility` (`PUBLIC` atau `HOST_ONLY`), dan `created_at` (timestamp).
