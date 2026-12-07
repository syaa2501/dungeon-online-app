package com.realsa.dungeononline.domain.session

data class StoryChapter(
    val title: String,
    val location: String,
    val backdropTheme: String,
    val narration: String,
    val choices: List<String>
)

object StoryArcEngine {
    private val defaultRuinsArc = listOf(
        StoryChapter(
            title = "Gerbang Reruntuhan",
            location = "Pelataran Utara",
            backdropTheme = "RUINS",
            narration = "Babak 1: Gerbang batu raksasa menghalangi jalan masuk ke benteng kuno. Tuas berkarat mencuat di sisi kiri, sementara celah sempit terlihat di balik semak.",
            choices = listOf(
                "Periksa mekanisme tuas berkarat dengan teliti",
                "Dobrak celah gerbang batu dengan paksa",
                "Amati jejak sekitar pelataran untuk mencari jalan memutar"
            )
        ),
        StoryChapter(
            title = "Aula Pilar Tua",
            location = "Sayap Barat",
            backdropTheme = "RUINS",
            narration = "Babak 2: Kamu memasuki aula gelap bertiang tinggi. Obor biru menyala redup dan bayangan penjaga tua bergerak di ujung koridor.",
            choices = listOf(
                "Bujuk bayangan penjaga agar mengizinkanmu lewat",
                "Selidiki ukiran kuno pada pilar tengah",
                "Terobos barikade kayu menuju tangga bawah"
            )
        ),
        StoryChapter(
            title = "Pos Penjaga Bawah Tanah",
            location = "Koridor Tengah",
            backdropTheme = "TOWER",
            narration = "Babak 3: Ruang jaga dipenuhi peti logistik dan peta patroli. Pintu besi di seberang ruangan terkunci oleh rantai tebal.",
            choices = listOf(
                "Analisis peta patroli untuk menemukan kode kunci",
                "Patahkan rantai pintu besi dengan tenaga penuh",
                "Beristirahat sejenak memulihkan tenaga di balik peti"
            )
        ),
        StoryChapter(
            title = "Ruang Segel Kuno",
            location = "Inti Reruntuhan",
            backdropTheme = "COUNCIL",
            narration = "Babak 4 (Puncak): Altar kristal berdenyut di pusat ruangan. Segel utama mulai retak dan menuntut keputusan akhir pahlawan.",
            choices = listOf(
                "Yakinkan roh penjaga altar untuk menutup segel dengan damai",
                "Susun ulang susunan kristal dengan perhitungan cermat",
                "Tahan gelombang energi segel dengan kekuatan fisik"
            )
        )
    )

    private val harborArc = listOf(
        StoryChapter("Dermaga Berkabut", "Gudang Timur", "HARBOR", "Babak 1: Kabut malam menyelimuti kapal dagang yang kosong. Penjaga dermaga tampak gugup di dekat pintu gudang.", listOf("Bujuk penjaga dermaga agar menceritakan muatan kapal", "Periksa jejak peti basah menuju gudang", "Buka paksa gembok pintu samping gudang")),
        StoryChapter("Lorong Bawah Dermaga", "Saluran Air", "HARBOR", "Babak 2: Di bawah papan dermaga, perahu penyelundup tertambat dengan lentera tertutup kain hitam.", listOf("Selidiki dokumen pengiriman di dalam perahu", "Negosiasi dengan juru mudi perahu", "Lompati celah dermaga untuk menyergap")),
        StoryChapter("Gudang Rahasia", "Ruang Sortir", "TOWER", "Babak 3: Tumpukan peti bersegel lambang serikat dagang tersusun rapi di balik dinding palsu.", listOf("Analisis segel palsu pada peti utama", "Angkat dan pindahkan peti berat penghalang", "Yakinkan kepala gudang untuk menyerahkan bukti")),
        StoryChapter("Mercusuar Utara", "Puncak Lentera", "HARBOR", "Babak 4 (Puncak): Sinyal cahaya merah dipancarkan ke laut lepas untuk memanggil armada bayangan.", listOf("Matikan mekanisme lentera mercusuar dengan cepat", "Periksa lensa sinyal untuk membalikkan arah cahaya", "Bujuk komandan mercusuar membatalkan sinyal"))
    )

    private val towerArc = listOf(
        StoryChapter("Aula Naskah", "Lantai Dua Menara", "TOWER", "Babak 1: Ribuan gulungan perkamen mengelilingi meja batu. Tiga simbol cahaya berputar di atas peti arsip.", listOf("Analisis urutan tiga simbol cahaya", "Periksa laci tersembunyi di bawah meja batu", "Geser patung penjaga untuk membuka jalan")),
        StoryChapter("Tangga Spiral", "Menara Tengah", "TOWER", "Babak 2: Anak tangga batu melayang di atas jurang gelap dan hanya muncul saat kata sandi diucapkan.", listOf("Baca prasasti dinding untuk menemukan sandi", "Lompati celah tangga yang terputus", "Tenangkan roh pustakawan yang melintas")),
        StoryChapter("Ruang Astrolab", "Kubah Bintang", "RUINS", "Babak 3: Cincin logam raksasa berputar memantulkan cahaya bulan ke arah pintu besi.", listOf("Selidiki poros astrolab agar selaras dengan pintu", "Putar tuas cincin logam dengan tenaga penuh", "Amati pantulan cahaya pada cermin kubah")),
        StoryChapter("Puncak Arsip", "Ruang Rahasia", "COUNCIL", "Babak 4 (Puncak): Kitab utama terbuka di atas mimbar, memancarkan gelombang ingatan kuno.", listOf("Baca dan kunci kembali segel kitab utama", "Yakinkan penjaga arsip mempercayakan pengetahuan ini", "Tahan tekanan energi kitab hingga stabil"))
    )

    private val councilArc = listOf(
        StoryChapter("Balai Perjamuan", "Sayap Selatan", "COUNCIL", "Babak 1: Dua utusan wilayah saling melempar tatapan tajam di meja perundingan.", listOf("Bujuk kedua utusan untuk memulai dialog tenang", "Amati gerak-gerik pengawal di balik tirai", "Tunjukkan wibawa untuk meredam ketegangan")),
        StoryChapter("Taman Dalam", "Serambi Batu", "COUNCIL", "Babak 2: Seorang kurir rahasia tertangkap membawa surat bersandi di dekat air mancur.", listOf("Periksa isi surat bersandi dengan teliti", "Interogasi kurir dengan pendekatan persuasif", "Kejar kurir yang mencoba melarikan diri")),
        StoryChapter("Ruang Sidang Tertutup", "Aula Utama", "TOWER", "Babak 3: Bukti sabotase diletakkan di tengah meja, memicu perdebatan sengit antar utusan.", listOf("Yakinkan dewan dengan bukti yang telah dikumpulkan", "Analisis celah perjanjian gencatan senjata", "Hentikan kericuhan di pintu ruang sidang")),
        StoryChapter("Deklarasi Fajar", "Balkon Istana", "COUNCIL", "Babak 4 (Puncak): Naskah perdamaian siap ditandatangani di hadapan seluruh perwakilan.", listOf("Bujuk utusan terakhir menandatangani perjanjian", "Periksa kembali setiap butir segel perjanjian", "Berdiri mengawal prosesi hingga selesai"))
    )

    fun chaptersFor(campaignTitle: String): List<StoryChapter> = when (campaignTitle) {
        "Kabut Pelabuhan Tua" -> harborArc
        "Menara Arsip Terkunci" -> towerArc
        "Perjamuan Dewan Bayangan" -> councilArc
        else -> defaultRuinsArc
    }

    fun chapterAt(campaignTitle: String, index: Int): StoryChapter {
        val list = chaptersFor(campaignTitle)
        return list[index.coerceIn(0, list.lastIndex)]
    }
}
