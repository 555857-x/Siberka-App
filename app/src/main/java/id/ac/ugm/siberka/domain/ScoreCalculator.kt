package id.ac.ugm.siberka.domain

/**
 * Skor Ketangguhan (FR-10, FR-11).
 *
 * Nilai awal tiap kategori diambil dari jawaban profil, lalu disesuaikan dengan
 * hasil simulasi terakhir di skenario terkait:
 * - Kata Sandi & OTP  : pertanyaan 4 + Skenario A (Bank)
 * - APK Berbahaya     : nilai dasar 50 + Skenario C (APK)
 * - Tautan Berbahaya  : pertanyaan 2 + Skenario D (COD, kewaspadaan pesanan palsu)
 * - Telepon Penipu    : pertanyaan 3 + Skenario B (Suara AI)
 * Skor total = rata-rata empat kategori.
 */
object ScoreCalculator {
    data class Breakdown(val otp: Int, val apk: Int, val link: Int, val phone: Int) {
        val total: Int get() = (otp + apk + link + phone + 2) / 4
    }

    private const val DEFAULT = 50
    private val linkBase = intArrayOf(70, 80, 40, 20)
    private val phoneBase = intArrayOf(80, 70, 40, 20)
    private val otpBase = intArrayOf(80, 60, 30, 20)

    private fun base(table: IntArray, answer: Set<Int>?): Int =
        answer?.minOrNull()?.let { table.getOrNull(it) } ?: DEFAULT

    /** Hasil terbaru per skenario dari daftar riwayat. */
    fun latest(records: List<SimRecord>): Map<Scenario, Outcome> =
        records.sortedBy { it.timestamp }.associate { it.scenario to it.outcome }

    fun compute(profile: Profile, records: List<SimRecord>): Breakdown {
        val last = latest(records)
        fun adj(s: Scenario, delta: Int) = when (last[s]) {
            Outcome.BERHASIL -> delta
            Outcome.GAGAL -> -delta
            null -> 0
        }
        val a = profile.answers
        return Breakdown(
            otp = (base(otpBase, a.getOrNull(3)) + adj(Scenario.BANK, 20)).coerceIn(0, 100),
            apk = (DEFAULT + adj(Scenario.APK, 30)).coerceIn(0, 100),
            link = (base(linkBase, a.getOrNull(1)) + adj(Scenario.COD, 20)).coerceIn(0, 100),
            phone = (base(phoneBase, a.getOrNull(2)) + adj(Scenario.AI, 20)).coerceIn(0, 100),
        )
    }

    /** Jumlah hari berturut-turut (sampai hari ini atau kemarin) yang ada aktivitasnya. */
    fun streak(activeDays: Set<Long>, today: Long): Int {
        var day = if (today in activeDays) today else today - 1
        var n = 0
        while (day in activeDays) { n++; day-- }
        return n
    }
}
