package id.ac.ugm.siberka.domain

enum class Level { AMAN, WASPADA, BAHAYA }

data class Verdict(val level: Level, val reasons: List<String>) {
    companion object {
        fun of(reasons: List<String>) = Verdict(
            level = when {
                reasons.size >= 2 -> Level.BAHAYA
                reasons.size == 1 -> Level.WASPADA
                else -> Level.AMAN
            },
            reasons = reasons,
        )
    }
}
