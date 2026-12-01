package id.ac.ugm.siberka.domain

/**
 * Pemeriksa link sederhana berbasis aturan (FR-12). Berjalan sepenuhnya di
 * perangkat, tidak mengirim link ke server mana pun.
 */
object LinkAnalyzer {
    private val oddTld = Regex("""\.(xyz|tk|ml|ga|cf|gq|top|click|icu)(/|$|\?|:)""")
    private val bait = Regex("login|verify|verifikasi|update|konfirmasi|hadiah|undian|klaim")
    private val shortener = Regex("""bit\.ly|tinyurl|s\.id|cutt\.ly|shorturl|t\.ly|rb\.gy""")
    private val bankName = Regex("""(bank|bca|bni|bri|mandiri|bsi)[-.]""")
    private val officialBank = Regex("""bca\.co\.id|bni\.co\.id|bri\.co\.id|bankmandiri\.co\.id|bankbsi\.co\.id""")
    private val ipAddress = Regex("""\d{1,3}(\.\d{1,3}){3}""")

    fun analyze(raw: String): Verdict {
        val url = raw.trim().lowercase()
        val reasons = buildList {
            if (oddTld.containsMatchIn(url)) add("Nama domain aneh (.xyz, .tk, .ml, dll)")
            if (bait.containsMatchIn(url)) add("Mengandung kata pancingan seperti \"login\", \"verify\", atau \"update\"")
            if (shortener.containsMatchIn(url)) add("Link diperpendek, tujuan aslinya tersembunyi")
            if (url.startsWith("http://")) add("Tidak memakai HTTPS (koneksi tidak terenkripsi)")
            if (bankName.containsMatchIn(url) && !officialBank.containsMatchIn(url)) add("Meniru nama bank, tapi bukan domain resmi bank")
            if (ipAddress.containsMatchIn(url)) add("Memakai alamat IP, bukan nama domain")
            if (url.contains("./") || url.contains("..")) add("Format alamat tidak wajar")
        }
        return Verdict.of(reasons)
    }
}
