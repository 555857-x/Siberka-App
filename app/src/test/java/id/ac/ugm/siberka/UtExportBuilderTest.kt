package id.ac.ugm.siberka

import id.ac.ugm.siberka.domain.ScreenVisit
import id.ac.ugm.siberka.domain.UtEventRecord
import id.ac.ugm.siberka.domain.UtEventType
import id.ac.ugm.siberka.domain.UtExportBuilder
import id.ac.ugm.siberka.domain.UtMissionRecord
import id.ac.ugm.siberka.domain.UtMissionStatus
import id.ac.ugm.siberka.domain.UtSessionRecord
import id.ac.ugm.siberka.domain.UtSessionStatus
import id.ac.ugm.siberka.domain.UtSimDecision
import org.junit.Assert.assertTrue
import org.junit.Test

class UtExportBuilderTest {

    @Test
    fun jsonAndCsvContainEscapedFieldsAndMetrics() {
        val s = UtSessionRecord(
            id = "sess-1", respondentId = "R1", iterationTag = "Iterasi 1", notes = "Pakai \"kacamata\", jelas",
            startedAt = 1000L, endedAt = 31_000L, status = UtSessionStatus.COMPLETED,
            enabledBlocksRaw = "1,1,1,1,1,1,1|M7", ageGroup = "60–69 tahun (Lansia)",
            personaKey = "PAK_BUDI", personaLabel = "Pak Budi", scamExperience = "Pernah, beberapa kali",
            susAnswers = listOf(4, 2, 4, 2, 4, 2, 4, 2, 4, 2), susScore = 75f,
            scaleEase = 8, scaleReadability = 9, scaleHelpfulness = 9, scaleTrust = 8, npsScore = 9,
            openFeedback = "Tombol jelas,\nwarna bagus",
        )
        val m = UtMissionRecord(
            id = 1L, sessionId = "sess-1", missionId = "M7", orderIndex = 1,
            status = UtMissionStatus.DIRECT_SUCCESS, simDecision = UtSimDecision.NONE, retryCount = 0,
            startedAt = 2000L, firstInteractionAt = 3500L, goalReachedAt = 10_000L, completedAt = 12_000L,
            totalTaps = 4, deadClickCount = 1, wrongNavCount = 0, rageClickCount = 0,
            scrollCount = 2, totalScrollDp = 180f, scrollReversalCount = 1, maxScrollDepthPct = 65f,
            backtrackCount = 0,
            screenPath = listOf(ScreenVisit("siaga", 2000L, 3000L), ScreenVisit("kawal/sos", 5000L, 5000L)),
            seqScore = 6, followUpQuestion = "Tombol mana?", followUpAnswer = "Hubungi Polisi (110)",
            followUpAnswer2 = "", comprehensionCorrect = null, sosChoice = "POLISI_110", metaDetail = "",
        )
        val ev = UtEventRecord(
            id = 1L, sessionId = "sess-1", missionId = "M7", timestamp = 3500L,
            screenKey = "siaga", eventType = UtEventType.TAP, xNorm = 0.16f, yNorm = 0.94f,
            scrollDeltaY = 0f, scrollDepthPct = 0f, isMisclick = false, isRageClick = false,
            targetTag = "nav_kawal", detail = null,
        )

        val json = UtExportBuilder.buildJson(50_000L, listOf(s), listOf(m), listOf(ev))
        assertTrue(json.contains("\"respondentId\": \"R1\""))
        assertTrue(json.contains("\"susScore\": 75.00"))
        assertTrue(json.contains("\\\"kacamata\\\""))
        assertTrue(json.contains("\"target\": \"nav_kawal\""))
        assertTrue(json.contains("\"sosChoice\": \"POLISI_110\""))

        val csv = UtExportBuilder.buildCsv(listOf(s), listOf(m))
        val lines = csv.trim().lines()
        assertTrue(lines.size >= 2)
        assertTrue(lines[0].startsWith("respondent_id,iteration_tag,session_status"))
        assertTrue(csv.contains("\"Pakai \"\"kacamata\"\", jelas\""))
        assertTrue(csv.contains("POLISI_110"))
    }
}
