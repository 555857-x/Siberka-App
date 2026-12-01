package id.ac.ugm.siberka.ui.sim

/** Teks halaman hasil per skenario (dari Figma). */
object SimTexts {
    private const val OK_TITLE = "Hebat! Anda Berhasil!"
    private const val OK_SUB = "Anda membuat keputusan yang tepat dan melindungi diri dari penipuan"
    private const val FAIL_TITLE = "Jangan Khawatir - Ini Latihan"
    private const val FAIL_LIST = "Yang sebenarnya terjadi:"
    private const val OK_LIST = "Apa yang Anda lakukan dengan benar:"
    private const val HOW = "Cara mengenali penipuan ini:"
    private const val TIPS = "Tips untuk diingat:"

    val BANK_GAGAL = ResultData(
        FAIL_TITLE, "Dalam situasi nyata, memberikan kode OTP bisa membuat rekening Anda dikuras. Mari belajar bersama!",
        FAIL_LIST, listOf("Penelepon berpura-pura menjadi petugas bank", "Kode OTP bank Anda diberikan ke penipu", "Rekening Bank Anda bisa dikuras", "Data pribadi Anda dicuri"),
        HOW, listOf("Bank tidak pernah meminta OTP, PIN, atau password lewat telepon", "Nomor tidak dikenal = waspada tinggi", "Tutup telepon, lalu hubungi nomor resmi di kartu ATM", "Tanya anggota keluarga Anda jika ragu"),
    )
    val BANK_BERHASIL = ResultData(
        OK_TITLE, OK_SUB,
        OK_LIST, listOf("Tidak memberikan kode OTP kepada penelepon", "Mengenali bahwa bank tidak pernah meminta OTP lewat telepon", "Melindungi rekening dari pembobolan"),
        TIPS, listOf("Kode OTP hanya untuk Anda sendiri, jangan dibagikan", "Hubungi bank hanya lewat nomor resmi di kartu ATM", "Tanya anggota keluarga Anda jika ragu"),
    )
    val AI_GAGAL = ResultData(
        FAIL_TITLE, "Dalam situasi nyata, mempercayai suara tanpa memastikan identitas penelepon dapat membuat Anda tertipu.",
        FAIL_LIST, listOf("Suara penelepon ditiru menggunakan AI", "Penipu berpura-pura menjadi keluarga", "Penipu membuat situasi terasa mendesak", "Anda diminta segera mengirim uang"),
        HOW, listOf("Jangan langsung percaya karena suara mirip", "Waspadai permintaan yang mendesak", "Tanyakan hal pribadi yang hanya keluarga Anda ketahui", "Tutup telepon lalu hubungi nomor asli orang tersebut"),
    )
    val AI_BERHASIL = ResultData(
        OK_TITLE, OK_SUB,
        OK_LIST, listOf("Tidak langsung percaya meskipun suaranya terdengar familiar", "Tidak terburu-buru mengikuti permintaan penelepon", "Memilih memastikan identitas penelepon terlebih dahulu"),
        HOW, listOf("Suara orang terdekat bisa ditiru AI", "Waspadai telepon yang mendesak", "Tutup telepon dan hubungi kembali melalui nomor yang Anda kenal", "Gunakan pertanyaan pribadi untuk memastikan identitas"),
    )
    val APK_GAGAL = ResultData(
        FAIL_TITLE, "Dalam situasi nyata, mengunduh file ini bisa berbahaya. Mari belajar bersama!",
        FAIL_LIST, listOf("Aplikasi meminta izin membaca SMS Anda", "Kode OTP bank Anda dikirim ke penipu", "Rekening Bank Anda bisa dikuras", "Data pribadi Anda dicuri"),
        HOW, listOf("Undangan asli tidak pernah berupa file .apk", "Nomor tidak dikenal = waspada tinggi", "Jangan pernah mengunduh file dari orang asing", "Tanya anggota keluarga Anda jika ragu"),
    )
    val APK_BERHASIL = ResultData(
        OK_TITLE, OK_SUB,
        OK_LIST, listOf("Tidak mengunduh file APK dari nomor tidak dikenal", "Mengenali bahwa undangan asli tidak dikirim sebagai file APK", "Melindungi perangkat dari aplikasi berbahaya"),
        TIPS, listOf("Undangan pernikahan asli tidak pernah berupa file .apk", "File APK dari orang asing bisa mencuri data dan uang Anda", "Tanya anggota keluarga Anda jika ragu"),
    )
    val COD_GAGAL = ResultData(
        FAIL_TITLE, "Dalam situasi nyata, membayar paket yang tidak dipesan bisa merugikan Anda. Mari belajar bersama!",
        FAIL_LIST, listOf("Anda membayar barang yang tidak dipesan", "Isi paket bisa tidak sesuai atau tidak bernilai", "Pengirim mungkin sulit dihubungi", "Uang yang dibayarkan sulit dikembalikan"),
        HOW, listOf("Paket tidak tercatat dalam riwayat pesanan", "Nama toko atau pengirim tidak dikenal", "Jenis barang dan harganya tidak jelas", "Anda didesak untuk segera membayar"),
    )
    val COD_BERHASIL = ResultData(
        OK_TITLE, OK_SUB,
        OK_LIST, listOf("Tidak langsung membayar paket yang anda merasa tidak pernah pesan", "Memeriksa riwayat pesanan terlebih dahulu di aplikasi belanja online", "Menolak paket yang tidak pernah dipesan secara online"),
        TIPS, listOf("Tolak paket dengan sopan dan minta dikembalikan kepada pengirim", "Jangan membayar atau membuka paket yang tidak dipesan", "Cocokkan paket dengan riwayat pesanan anda"),
    )
}
