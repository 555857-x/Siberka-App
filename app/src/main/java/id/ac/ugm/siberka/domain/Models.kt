package id.ac.ugm.siberka.domain

/** Empat skenario simulasi di menu Siaga. */
enum class Scenario(val key: String) {
    BANK("bank"), AI("ai"), APK("apk"), COD("cod");

    companion object {
        fun fromKey(key: String): Scenario? = entries.firstOrNull { it.key == key }
    }
}

enum class Outcome { BERHASIL, GAGAL }

/** Satu hasil simulasi. [timestamp] dalam milidetik epoch. */
data class SimRecord(val scenario: Scenario, val outcome: Outcome, val timestamp: Long)

/** Jawaban 4 pertanyaan profil (indeks opsi yang dipilih per pertanyaan). */
data class Profile(val onboarded: Boolean, val answers: List<Set<Int>>) {
    companion object {
        val EMPTY = Profile(false, List(4) { emptySet() })
    }
}
