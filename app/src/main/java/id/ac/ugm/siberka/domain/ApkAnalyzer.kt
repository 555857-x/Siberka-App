package id.ac.ugm.siberka.domain

/** Pemeriksa nama file / aplikasi APK berbasis aturan (FR-13). */
object ApkAnalyzer {
    private val wedding = Regex("undangan|nikah|pernikahan|wedding")
    private val prize = Regex("hadiah|undian|bonus|promo|gratis")
    private val impersonate = Regex("bni|bri|bca|mandiri|bank|kurir|paket|resi|tagihan|pajak")

    fun analyze(raw: String): Verdict {
        val name = raw.trim().lowercase()
        val reasons = buildList {
            if (name.contains("apk")) add("Berupa file .apk yang dipasang di luar Play Store")
            if (wedding.containsMatchIn(name)) add("Undangan asli tidak pernah dikirim dalam bentuk file .apk")
            if (prize.containsMatchIn(name)) add("Menjanjikan hadiah, modus umum penipuan")
            if (impersonate.containsMatchIn(name)) add("Mengatasnamakan bank, kurir, atau instansi")
            if (name == "whatsapp") add("Pastikan WhatsApp hanya dipasang dari Play Store resmi")
        }
        return Verdict.of(reasons)
    }
}
