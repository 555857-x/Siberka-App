package id.ac.ugm.siberka

import id.ac.ugm.siberka.data.ProfileStore
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Profile
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.domain.ScoreCalculator
import id.ac.ugm.siberka.domain.SimRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {
    private val careful = Profile(true, listOf(setOf(0, 1), setOf(1), setOf(0), setOf(0)))

    @Test fun baselineFromAnswers() {
        val b = ScoreCalculator.compute(careful, emptyList())
        assertEquals(80, b.otp)
        assertEquals(50, b.apk)
        assertEquals(80, b.link)
        assertEquals(80, b.phone)
        assertEquals(73, b.total)
    }

    @Test fun emptyProfileUsesDefault() {
        assertEquals(50, ScoreCalculator.compute(Profile.EMPTY, emptyList()).total)
    }

    @Test fun simResultsAdjustAndClamp() {
        val r = listOf(
            SimRecord(Scenario.BANK, Outcome.BERHASIL, 1),
            SimRecord(Scenario.APK, Outcome.GAGAL, 2),
            SimRecord(Scenario.AI, Outcome.BERHASIL, 3),
        )
        val b = ScoreCalculator.compute(careful, r)
        assertEquals(100, b.otp)
        assertEquals(20, b.apk)
        assertEquals(100, b.phone)
    }

    @Test fun latestResultWins() {
        val r = listOf(
            SimRecord(Scenario.APK, Outcome.BERHASIL, 5),
            SimRecord(Scenario.APK, Outcome.GAGAL, 1),
        )
        assertEquals(80, ScoreCalculator.compute(careful, r).apk)
    }

    @Test fun streakCountsConsecutiveDays() {
        assertEquals(3, ScoreCalculator.streak(setOf(10, 11, 12), 12))
        assertEquals(2, ScoreCalculator.streak(setOf(10, 11), 12))
        assertEquals(0, ScoreCalculator.streak(setOf(5), 12))
    }

    @Test fun profileEncodingRoundTrip() {
        val a = listOf(setOf(0, 3), setOf(2), emptySet(), setOf(1))
        assertEquals(a, ProfileStore.decode(ProfileStore.encode(a)))
    }
}
