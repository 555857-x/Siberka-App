package id.ac.ugm.siberka.domain

/**
 * Asisten AI lokal berbasis kata kunci (FR-14). Tidak memakai internet,
 * sehingga aplikasi tetap jalan offline dan cerita pengguna tidak keluar dari HP.
 */
object AiResponder {
    private val rules: List<Pair<Regex, String>> = listOf(
        Regex("otp|kode") to "Jangan pernah membagikan kode OTP kepada siapa pun, termasuk yang mengaku petugas bank. Jika sudah terlanjur, segera hubungi call center resmi bank dan minta blokir rekening.",
        Regex("apk|undangan|file") to "Jangan buka file .apk dari nomor tidak dikenal. Jika sudah terpasang, matikan data internet, hapus aplikasinya, lalu ganti PIN dan password mobile banking Anda.",
        Regex("transfer|saldo|rekening|atm|uang") to "Segera hubungi bank Anda di nomor resmi yang tertera di kartu ATM untuk memblokir transaksi. Simpan bukti transfer dan laporkan ke patrolisiber.id. Butuh bantuan sukarelawan kami?",
        Regex("telepon|suara|anak|cucu") to "Tutup telepon itu, lalu hubungi kembali keluarga Anda melalui nomor yang sudah Anda simpan. Suara bisa ditiru dengan AI.",
        Regex("""link|tautan|sms|\bwa\b|whatsapp""") to "Jangan klik link yang mencurigakan. Anda bisa memeriksanya di fitur Cek Link Mencurigakan pada menu Kawal.",
        Regex("""\b(ya|iya|butuh|mau|tolong)\b""") to "Baik, saya hubungkan Anda dengan sukarelawan kami. Mohon tunggu sebentar, respons biasanya dalam 5 menit.",
    )

    const val FALLBACK = "Terima kasih sudah cerita. Bisa jelaskan lebih detail apa yang terjadi? Misalnya, apakah ada telepon, pesan, link, atau transfer yang mencurigakan?"

    fun reply(text: String): String {
        val t = text.lowercase()
        return rules.firstOrNull { it.first.containsMatchIn(t) }?.second ?: FALLBACK
    }
}
