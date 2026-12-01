package id.ac.ugm.siberka.domain

/**
 * Protokol 31-blok Usability Testing Siberka (berdasarkan desc.md / standar GEMASTIK).
 */
enum class UtFollowUpKind { NONE, CHOICE, OPEN, M4_COMPREHENSION }

data class UtFollowUpSpec(
    val kind: UtFollowUpKind,
    val question: String = "",
    val options: List<String> = emptyList(),
    val question2: String = "",
    val options2: List<String> = emptyList(),
)

data class UtMissionSpec(
    val id: String,
    val number: Int,
    val shortTitle: String,
    val title: String,
    val instruction: String,
    val category: String, // "Onboarding", "Siaga", "Berdaya", "Kawal"
    val startRoute: String,
    val expectedScreens: List<String>,
    val goalScreens: Set<String>,
    val simulation: Scenario? = null,
    val followUp: UtFollowUpSpec = UtFollowUpSpec(UtFollowUpKind.NONE),
)

data class UtScaleSpec(
    val key: String,
    val title: String,
    val desc: String,
    val lowLabel: String,
    val highLabel: String,
)

data class PersonaOption(
    val key: String,
    val label: String,
    val optionText: String,
)

data class UtTestConfig(
    val includeWelcome: Boolean = true,
    val includeScreener: Boolean = true,
    val enabledMissionIds: Set<String> = UtCatalog.MISSIONS.map { it.id }.toSet(),
    val includeSeqAndFollowUp: Boolean = true,
    val includeSus: Boolean = true,
    val includeScales: Boolean = true,
    val includeOpenQuestion: Boolean = true,
    val includeThankYou: Boolean = true,
) {
    fun encode(): String {
        val flags = listOf(
            includeWelcome, includeScreener, includeSeqAndFollowUp,
            includeSus, includeScales, includeOpenQuestion, includeThankYou,
        ).joinToString(",") { if (it) "1" else "0" }
        val missions = enabledMissionIds.sorted().joinToString(",")
        return "$flags|$missions"
    }

    companion object {
        fun decode(raw: String?): UtTestConfig {
            if (raw.isNullOrBlank()) return UtTestConfig()
            val parts = raw.split("|")
            val flags = parts.getOrNull(0).orEmpty().split(",")
            fun b(i: Int) = flags.getOrNull(i) != "0"
            val allIds = UtCatalog.MISSIONS.map { it.id }.toSet()
            val mRaw = parts.getOrNull(1)
            val missions = if (mRaw == null) allIds
            else mRaw.split(",").filter { it in allIds }.toSet()
            return UtTestConfig(
                includeWelcome = b(0),
                includeScreener = b(1),
                enabledMissionIds = missions,
                includeSeqAndFollowUp = b(2),
                includeSus = b(3),
                includeScales = b(4),
                includeOpenQuestion = b(5),
                includeThankYou = b(6),
            )
        }
    }
}

object UtCatalog {
    const val WELCOME_TITLE = "Selamat Datang di Uji Coba Siberka"
    const val WELCOME_DESC =
        "Halo Bapak/Ibu, terima kasih sudah membantu kami mencoba aplikasi Siberka. " +
            "Tidak ada jawaban benar atau salah, karena yang diuji adalah kemudahan aplikasinya, " +
            "bukan kemampuan Bapak/Ibu. Silakan ikuti petunjuk singkat di setiap langkah dengan santai."

    const val THANK_YOU_TITLE = "Terima Kasih Banyak, Bapak/Ibu!"
    const val THANK_YOU_DESC =
        "Uji coba sudah selesai. Masukan dan pengalaman Bapak/Ibu hari ini sangat membantu kami " +
            "menjadikan Siberka lebih mudah dipakai dan bermanfaat untuk melindungi keluarga dari penipuan digital."

    const val OPEN_Q_TITLE = "Apa pendapat atau saran Bapak/Ibu setelah mencoba Siberka?"
    const val OPEN_Q_DESC =
        "Ceritakan singkat saja bagian mana yang paling membantu, atau ada tombol dan tulisan yang terasa membingungkan. " +
            "Jawaban singkat atau dilewati tidak apa-apa."

    val AGE_OPTIONS = listOf(
        "50–59 tahun (Pra-lansia)",
        "60–69 tahun (Lansia)",
        "70 tahun ke atas (Lansia)",
    )

    val PERSONA_OPTIONS = listOf(
        PersonaOption(
            key = "BU_SRI",
            label = "Bu Sri (Kemandirian Rendah)",
            optionText = "Hanya pakai telepon, WhatsApp, atau YouTube; kalau soal transaksi biasanya minta tolong keluarga",
        ),
        PersonaOption(
            key = "PAK_BUDI",
            label = "Pak Budi (Kemandirian Sedang)",
            optionText = "Sudah memakai beberapa aplikasi sendiri, tapi masih sering ragu dan bertanya ke keluarga jika ada hal mencurigakan",
        ),
        PersonaOption(
            key = "PAK_BAMBANG",
            label = "Pak Bambang (Mandiri & Kritis)",
            optionText = "Sudah mandiri memakai M-Banking atau belanja online, dan biasa menilai sendiri sebelum percaya",
        ),
    )

    val SCAM_EXP_OPTIONS = listOf(
        "Pernah, beberapa kali",
        "Pernah, sekali atau dua kali",
        "Belum pernah",
    )

    val M4_SCORE_LABELS = listOf(
        "Kata Sandi & OTP",
        "APK Berbahaya",
        "Tautan Berbahaya",
        "Telepon Penipu",
    )

    val MISSIONS: List<UtMissionSpec> = listOf(
        UtMissionSpec(
            id = "M1", number = 1, shortTitle = "Onboarding",
            title = "Mulai Menggunakan Siberka",
            instruction = "Bapak/Ibu baru pertama kali membuka Siberka. Silakan mulai dan jawab pertanyaan singkat sampai masuk ke halaman latihan.",
            category = "Onboarding",
            startRoute = "splash",
            expectedScreens = listOf("splash", "pertanyaan:0", "pertanyaan:1", "pertanyaan:2", "pertanyaan:3", "profil-siap", "siaga"),
            goalScreens = setOf("siaga", "berdaya:skor", "kawal"),
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.CHOICE,
                question = "Setelah melihat halaman 'Profil Anda Sudah Siap', apakah Bapak/Ibu paham kegunaan menu Siaga, Berdaya, dan Kawal?",
                options = listOf("Paham", "Agak bingung", "Belum paham"),
            ),
        ),
        UtMissionSpec(
            id = "M2", number = 2, shortTitle = "Bank Palsu",
            title = "Latihan Telepon Bank Palsu",
            instruction = "Ada telepon yang mengaku dari petugas bank. Mulai latihan \"Telepon Petugas Bank Palsu\", angkat teleponnya, lalu pilih langkah paling aman saat muncul kode OTP.",
            category = "Siaga",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "sim/bank:incoming", "sim/bank:calling", "sim/bank:otp", "sim/bank:tolak", "sim/bank:berhasil"),
            goalScreens = setOf("sim/bank:berhasil", "sim/bank:gagal"),
            simulation = Scenario.BANK,
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.OPEN,
                question = "Mengapa Bapak/Ibu memilih langkah tersebut saat kode OTP muncul? (Boleh kosong jika dijelaskan lisan)",
            ),
        ),
        UtMissionSpec(
            id = "M3", number = 3, shortTitle = "Suara AI",
            title = "Latihan Telepon Suara Mirip Keluarga",
            instruction = "Ada nomor asing menelepon dengan suara mirip keluarga dan minta uang cepat. Mulai latihan \"Telepon Suara AI\", lalu lakukan langkah paling aman sampai selesai.",
            category = "Siaga",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "sim/ai:incoming", "sim/ai:calling", "sim/ai:home", "sim/ai:kontak", "sim/ai:anak", "sim/ai:call_anak", "sim/ai:menantu", "sim/ai:call_menantu", "sim/ai:ok", "sim/ai:berhasil"),
            goalScreens = setOf("sim/ai:berhasil", "sim/ai:gagal"),
            simulation = Scenario.AI,
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.CHOICE,
                question = "Apakah Bapak/Ibu sempat bingung saat panggilan ke Anak tidak dijawab?",
                options = listOf("Tidak, langsung cari kontak lain", "Ya, bingung harus ke mana", "Tidak sampai menelepon Anak"),
            ),
        ),
        UtMissionSpec(
            id = "M4", number = 4, shortTitle = "Skor Berdaya",
            title = "Cek Nilai dan Perkembangan Belajar",
            instruction = "Bapak/Ibu ingin melihat nilai keamanan digital saat ini, mencari tahu jenis penipuan dengan nilai paling rendah, lalu melihat catatan belajar di tab Perkembangan.",
            category = "Berdaya",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "berdaya:skor", "berdaya:perkembangan"),
            goalScreens = setOf("berdaya:perkembangan"),
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.M4_COMPREHENSION,
                question = "Dari layar nilai tadi, jenis penipuan mana yang nilainya paling rendah dan perlu dilatih lagi?",
                options = M4_SCORE_LABELS,
                question2 = "Apakah tampilan bulatan kalender perkembangan tadi mudah dipahami?",
                options2 = listOf("Sangat mudah", "Cukup mudah", "Membingungkan"),
            ),
        ),
        UtMissionSpec(
            id = "M5", number = 5, shortTitle = "Cek Link",
            title = "Cek Link Mencurigakan",
            instruction = "Bapak/Ibu menerima SMS berisi link aneh yang meminta data bank. Temukan fitur di Siberka untuk memeriksa keamanan link tersebut.",
            category = "Kawal",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "kawal", "kawal/cek-link"),
            goalScreens = setOf("kawal/cek-link"),
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.CHOICE,
                question = "Jika alat ini memberi tahu link tersebut berbahaya, apakah Bapak/Ibu langsung percaya atau butuh penjelasan alasannya?",
                options = listOf("Langsung percaya", "Butuh penjelasan alasannya", "Masih ragu / tanya keluarga"),
            ),
        ),
        UtMissionSpec(
            id = "M6", number = 6, shortTitle = "Periksa APK",
            title = "Periksa File Aplikasi (APK)",
            instruction = "Ada orang tidak dikenal mengirim file \"UndanganNikah.apk\" di WhatsApp. Sebelum dibuka, temukan fitur di Siberka untuk memeriksa keamanannya.",
            category = "Kawal",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "kawal", "kawal/periksa-apk"),
            goalScreens = setOf("kawal/periksa-apk"),
            followUp = UtFollowUpSpec(UtFollowUpKind.NONE),
        ),
        UtMissionSpec(
            id = "M7", number = 7, shortTitle = "SOS Darurat",
            title = "Cari Bantuan Darurat",
            instruction = "Bapak/Ibu merasa baru saja tertipu dan terlanjur transfer uang. Temukan halaman bantuan darurat di Siberka untuk mencari pertolongan cepat.",
            category = "Kawal",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "kawal", "kawal/sos"),
            goalScreens = setOf("kawal/sos"),
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.CHOICE,
                question = "Di halaman Bantuan Darurat tadi, tombol mana yang paling pertama ingin Bapak/Ibu tekan?",
                options = listOf("Hubungi Relawan Sekarang", "Hubungi Polisi (110)", "Chat dengan sukarelawan & mitra resmi"),
            ),
        ),
        UtMissionSpec(
            id = "M8", number = 8, shortTitle = "Bantuan AI",
            title = "Tanya Lewat Fitur Bantuan",
            instruction = "Saldo rekening Bapak/Ibu berkurang tanpa diketahui. Temukan fitur obrolan bantuan di Siberka untuk menanyakan langkah yang harus dilakukan.",
            category = "Kawal",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "kawal", "kawal/bantuan"),
            goalScreens = setOf("kawal/bantuan"),
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.CHOICE,
                question = "Apakah Bapak/Ibu melihat pilihan Sukarelawan dan Mitra Resmi di bagian atas layar obrolan tadi?",
                options = listOf("Ya, terlihat jelas", "Tidak sadar ada pilihan itu"),
            ),
        ),
        UtMissionSpec(
            id = "M9", number = 9, shortTitle = "APK Undangan",
            title = "Latihan Undangan Pernikahan Palsu",
            instruction = "Nomor asing mengirim file undangan pernikahan lewat WhatsApp. Mulai latihan \"APK Undangan Pernikahan\", lalu ambil tindakan yang paling aman.",
            category = "Siaga",
            startRoute = "siaga",
            expectedScreens = listOf("siaga", "sim/apk:chat", "sim/apk:abaikan", "sim/apk:berhasil"),
            goalScreens = setOf("sim/apk:berhasil", "sim/apk:gagal"),
            simulation = Scenario.APK,
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.CHOICE,
                question = "Apakah Bapak/Ibu langsung sadar harus keluar dari chat tanpa menekan file undangannya?",
                options = listOf("Ya, langsung sadar", "Sempat bingung tombol apa yang harus ditekan"),
            ),
        ),
        UtMissionSpec(
            id = "M10", number = 10, shortTitle = "Paket COD",
            title = "Latihan Paket COD Misterius",
            instruction = "Kurir datang membawa paket COD Rp20.000 yang tidak pernah Bapak/Ibu pesan. Mulai latihan \"Paket COD Misterius\", lalu pilih langkah paling aman sampai selesai.",
            category = "Siaga",
            startRoute = "siaga",
            expectedScreens = listOf(
                "siaga", "sim/cod:0", "sim/cod:1", "sim/cod:2", "sim/cod:3", "sim/cod:tepat",
                "sim/cod:4", "sim/cod:5", "sim/cod:6", "sim/cod:7", "sim/cod:8", "sim/cod:berhasil",
            ),
            goalScreens = setOf("sim/cod:berhasil", "sim/cod:gagal"),
            simulation = Scenario.COD,
            followUp = UtFollowUpSpec(
                kind = UtFollowUpKind.OPEN,
                question = "Apakah alur percakapan dengan kurir tadi terasa mudah diikuti, atau ada tombol yang sempat membingungkan? (Opsional)",
            ),
        ),
    )

    val MISSION_BY_ID: Map<String, UtMissionSpec> = MISSIONS.associateBy { it.id }

    val SUS_ITEMS: List<String> = listOf(
        "Saya rasa saya mau sering memakai aplikasi Siberka ini.",
        "Saya merasa aplikasi ini terlalu rumit, padahal seharusnya bisa lebih sederhana.",
        "Saya merasa aplikasi ini mudah digunakan.",
        "Saya rasa saya butuh bantuan orang lain untuk bisa memakai aplikasi ini.",
        "Saya merasa fitur-fitur di aplikasi ini tertata dengan baik dan saling nyambung.",
        "Saya merasa tampilan atau cara kerja aplikasi ini membingungkan dan tidak seragam.",
        "Saya rasa kebanyakan orang seusia saya akan cepat paham cara memakai aplikasi ini.",
        "Saya merasa aplikasi ini merepotkan saat dipakai.",
        "Saya merasa percaya diri dan tenang saat memakai aplikasi ini.",
        "Saya perlu belajar banyak hal dulu sebelum bisa memakai aplikasi ini.",
    )

    val SCALE_ITEMS: List<UtScaleSpec> = listOf(
        UtScaleSpec(
            key = "ease",
            title = "Seberapa mudah aplikasi Siberka digunakan?",
            desc = "Pilih angka 1 sampai 10, apakah tombol dan menunya mudah ditemukan tanpa bingung.",
            lowLabel = "Sangat Sulit",
            highLabel = "Sangat Mudah",
        ),
        UtScaleSpec(
            key = "readability",
            title = "Seberapa jelas tulisan dan tampilan di aplikasi ini?",
            desc = "Pilih angka 1 sampai 10, apakah ukuran huruf, warna, dan gambarnya nyaman dibaca.",
            lowLabel = "Sangat Sulit Dibaca",
            highLabel = "Sangat Jelas",
        ),
        UtScaleSpec(
            key = "helpfulness",
            title = "Seberapa membantu latihan tadi agar Bapak/Ibu lebih waspada terhadap penipuan?",
            desc = "Pilih angka 1 sampai 10, apakah latihan simulasi tadi terasa nyata dan mudah dipahami.",
            lowLabel = "Tidak Membantu",
            highLabel = "Sangat Membantu",
        ),
        UtScaleSpec(
            key = "trust",
            title = "Seberapa percaya Bapak/Ibu memakai fitur perlindungan Siberka saat ragu atau panik?",
            desc = "Pilih angka 1 sampai 10, seberapa yakin Bapak/Ibu menggunakan Cek Link, Periksa APK, atau Bantuan Darurat.",
            lowLabel = "Tidak Percaya",
            highLabel = "Sangat Percaya",
        ),
        UtScaleSpec(
            key = "nps",
            title = "Seberapa besar keinginan Bapak/Ibu menyarankan Siberka ke keluarga atau teman?",
            desc = "Pilih angka 1 sampai 10, apakah Bapak/Ibu mau merekomendasikan aplikasi ini ke orang terdekat.",
            lowLabel = "Tidak Mau",
            highLabel = "Sangat Mau",
        ),
    )

    /** Baseline profil default saat M4 dijalankan tanpa M1 (OTP 80, APK 50, Link 70, Telepon 40). */
    val FALLBACK_PROFILE = Profile(
        onboarded = true,
        answers = listOf(setOf(0, 1), setOf(0), setOf(2), setOf(0)),
    )
}
