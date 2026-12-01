package id.ac.ugm.siberka

import id.ac.ugm.siberka.domain.ScoreCalculator
import id.ac.ugm.siberka.domain.ScreenVisit
import id.ac.ugm.siberka.domain.UtAnalyticsCalculator
import id.ac.ugm.siberka.domain.UtCatalog
import id.ac.ugm.siberka.domain.UtMissionRecord
import id.ac.ugm.siberka.domain.UtMissionStatus
import id.ac.ugm.siberka.domain.UtSessionRecord
import id.ac.ugm.siberka.domain.UtSessionStatus
import id.ac.ugm.siberka.domain.UtSimDecision
import id.ac.ugm.siberka.domain.UtTestConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UtAnalyticsCalculatorTest {

    @Test
    fun susFormulaBrooke1996ExactBoundsAndMixed() {
        // Semua positif=5, negatif=1 -> 100.0
        assertEquals(100f, UtAnalyticsCalculator.computeSus(listOf(5, 1, 5, 1, 5, 1, 5, 1, 5, 1))!!, 0.01f)
        // Semua positif=1, negatif=5 -> 0.0
        assertEquals(0f, UtAnalyticsCalculator.computeSus(listOf(1, 5, 1, 5, 1, 5, 1, 5, 1, 5))!!, 0.01f)
        // Semua netral=3 -> (2 * 10) * 2.5 = 50.0
        assertEquals(50f, UtAnalyticsCalculator.computeSus(List(10) { 3 })!!, 0.01f)
        // Positif=4, negatif=2 -> (3 * 10) * 2.5 = 75.0 (Good)
        val good = UtAnalyticsCalculator.computeSus(listOf(4, 2, 4, 2, 4, 2, 4, 2, 4, 2))!!
        assertEquals(75f, good, 0.01f)
        assertTrue(UtAnalyticsCalculator.susGrade(good).contains("Good"))
        // Tidak lengkap -> null
        assertNull(UtAnalyticsCalculator.computeSus(listOf(4, 2, 4)))
    }

    @Test
    fun missionClassificationDirectIndirectGiveUp() {
        assertEquals(
            UtMissionStatus.DIRECT_SUCCESS,
            UtAnalyticsCalculator.classifyMission(
                goalReached = true, skippedOrAborted = false,
                wrongNavCount = 0, backtrackCount = 0,
                simDecision = UtSimDecision.SAFE, retryCount = 0,
            ),
        )
        assertEquals(
            UtMissionStatus.INDIRECT_SUCCESS,
            UtAnalyticsCalculator.classifyMission(
                goalReached = true, skippedOrAborted = false,
                wrongNavCount = 1, backtrackCount = 0,
                simDecision = UtSimDecision.NONE, retryCount = 0,
            ),
        )
        assertEquals(
            UtMissionStatus.INDIRECT_SUCCESS,
            UtAnalyticsCalculator.classifyMission(
                goalReached = true, skippedOrAborted = false,
                wrongNavCount = 0, backtrackCount = 0,
                simDecision = UtSimDecision.RISKY, retryCount = 0,
            ),
        )
        assertEquals(
            UtMissionStatus.GIVE_UP,
            UtAnalyticsCalculator.classifyMission(
                goalReached = false, skippedOrAborted = true,
                wrongNavCount = 0, backtrackCount = 0,
                simDecision = UtSimDecision.NONE, retryCount = 0,
            ),
        )
    }

    @Test
    fun m4DynamicLowestCategoryHandlesTies() {
        val unique = ScoreCalculator.Breakdown(otp = 80, apk = 80, link = 70, phone = 50)
        assertTrue(UtAnalyticsCalculator.isM4ComprehensionCorrect(unique, "Telepon Penipu"))
        assertFalse(UtAnalyticsCalculator.isM4ComprehensionCorrect(unique, "APK Berbahaya"))

        val tied = ScoreCalculator.Breakdown(otp = 80, apk = 50, link = 70, phone = 50)
        assertTrue(UtAnalyticsCalculator.isM4ComprehensionCorrect(tied, "APK Berbahaya"))
        assertTrue(UtAnalyticsCalculator.isM4ComprehensionCorrect(tied, "Telepon Penipu"))
        assertFalse(UtAnalyticsCalculator.isM4ComprehensionCorrect(tied, "Kata Sandi & OTP"))
    }

    @Test
    fun npsAndIterationComparisonDeltas() {
        // 2 promoter (9,10), 1 passive (8), 1 detractor (5) -> (2-1)/4 * 100 = +25
        assertEquals(25f, UtAnalyticsCalculator.computeNps(listOf(9, 10, 8, 5))!!, 0.01f)

        val s1 = fakeSession("s1", "R1", "Iterasi 1", sus = 65f)
        val s2 = fakeSession("s2", "R2", "Iterasi 2", sus = 82.5f)
        val m1 = fakeMission("s1", "M2", UtMissionStatus.INDIRECT_SUCCESS, UtSimDecision.RISKY, taps = 10, dead = 4, timeMs = 20_000)
        val m2 = fakeMission("s2", "M2", UtMissionStatus.DIRECT_SUCCESS, UtSimDecision.SAFE, taps = 10, dead = 1, timeMs = 12_000)

        val comp = UtAnalyticsCalculator.compareIterations("Iterasi 1", "Iterasi 2", listOf(s1, s2), listOf(m1, m2))
        assertEquals(17.5f, comp.susDelta!!, 0.01f)
        assertEquals(-30f, comp.misclickDelta, 0.01f)
        assertEquals(100f, comp.safeDecisionDelta!!, 0.01f)
        assertEquals(-8f, comp.avgTimeDeltaSec, 0.01f)
    }

    @Test
    fun pathAndConfigRoundTrip() {
        val visits = listOf(ScreenVisit("siaga", 1000L, 2500L), ScreenVisit("kawal/sos", 3500L, 4200L))
        assertEquals(visits, UtAnalyticsCalculator.decodePath(UtAnalyticsCalculator.encodePath(visits)))

        val cfg = UtTestConfig(
            includeWelcome = false,
            includeScreener = true,
            enabledMissionIds = setOf("M2", "M7"),
            includeSeqAndFollowUp = true,
            includeSus = true,
            includeScales = false,
            includeOpenQuestion = false,
            includeThankYou = true,
        )
        assertEquals(cfg, UtTestConfig.decode(cfg.encode()))
    }

    @Test
    fun offPathDetectionFlagsWrongTabOnM7() {
        val m7 = UtCatalog.MISSION_BY_ID["M7"]!!
        assertFalse(UtAnalyticsCalculator.isOffPath(m7, "siaga"))
        assertFalse(UtAnalyticsCalculator.isOffPath(m7, "kawal"))
        assertFalse(UtAnalyticsCalculator.isOffPath(m7, "kawal/sos"))
        assertTrue(UtAnalyticsCalculator.isOffPath(m7, "berdaya:skor"))
        assertTrue(UtAnalyticsCalculator.isOffPath(m7, "sim/bank:incoming"))
    }

    private fun fakeSession(id: String, resp: String, tag: String, sus: Float) = UtSessionRecord(
        id = id, respondentId = resp, iterationTag = tag, notes = "",
        startedAt = 1000L, endedAt = 60_000L, status = UtSessionStatus.COMPLETED,
        enabledBlocksRaw = "", ageGroup = "60–69 tahun (Lansia)",
        personaKey = "BU_SRI", personaLabel = "Bu Sri", scamExperience = "Pernah",
        susAnswers = emptyList(), susScore = sus,
        scaleEase = 8, scaleReadability = 8, scaleHelpfulness = 9, scaleTrust = 8, npsScore = 9,
        openFeedback = "Bagus",
    )

    private fun fakeMission(
        sid: String,
        mid: String,
        status: UtMissionStatus,
        decision: UtSimDecision,
        taps: Int,
        dead: Int,
        timeMs: Long,
    ) = UtMissionRecord(
        id = 1, sessionId = sid, missionId = mid, orderIndex = 1,
        status = status, simDecision = decision, retryCount = 0,
        startedAt = 1000L, firstInteractionAt = 2500L, goalReachedAt = 1000L + timeMs, completedAt = 1000L + timeMs,
        totalTaps = taps, deadClickCount = dead, wrongNavCount = 0, rageClickCount = 0,
        scrollCount = 1, totalScrollDp = 120f, scrollReversalCount = 0, maxScrollDepthPct = 50f,
        backtrackCount = 0, screenPath = emptyList(), seqScore = 6,
        followUpQuestion = "", followUpAnswer = "", followUpAnswer2 = "",
        comprehensionCorrect = null, sosChoice = "", metaDetail = "",
    )
}
