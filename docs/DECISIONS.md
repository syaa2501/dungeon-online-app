# Catatan Keputusan Teknis (ADR)

1. **Aturan Asli Deterministik di Atas AI:** AI hanya memperkaya narasi DM; seluruh lemparan dadu, modifier atribut, XP, dan Tenaga dihitung oleh `RulesEngine` agar bebas halusinasi mekanik.
2. **Budget $0 & Zero-Secret:** Tidak ada server berbayar maupun *API key* di dalam kode sumber. Koneksi AI bersifat opsional menggunakan kunci milik pengguna (*BYOK*) yang disimpan lokal di perangkat.
3. **Zero-Dependency HTTP & JSON Domain:** Menggunakan `HttpURLConnection` bawaan Android dan parser JSON murni Kotlin untuk menjaga ukuran APK kecil dan kompatibilitas penuh dengan unit test JVM.
