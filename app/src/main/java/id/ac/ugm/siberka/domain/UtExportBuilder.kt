package id.ac.ugm.siberka.domain

import java.util.Locale

/**
 * Serializer JSON & CSV murni Kotlin (tanpa org.json agar aman untuk JVM unit test & R8).
 */
object UtExportBuilder {

    fun buildJson(
        exportedAtMs: Long,
        sessions: List<UtSessionRecord>,
        missions: List<UtMissionRecord>,
        events: List<UtEventRecord>,
    ): String {
        val summary = UtAnalyticsCalculator.summarize(sessions, missions)
        val missionsBySession = missions.groupBy { it.sessionId }
        val eventsBySession = events.groupBy { it.sessionId }
        val sb = StringBuilder(4096)
        sb.append("{\n")
        sb.append("  \"schemaVersion\": 1,\n")
        sb.append("  \"app\": \"Siberka UT Analytics\",\n")
        sb.append("  \"exportedAtMs\": ").append(exportedAtMs).append(",\n")
        sb.append("  \"summary\": {\n")
        sb.append("    \"sessionCount\": ").append(summary.sessionCount).append(",\n")
        sb.append("    \"completedSessionCount\": ").append(summary.completedSessionCount).append(",\n")
        sb.append("    \"totalMissionRuns\": ").append(summary.totalMissionRuns).append(",\n")
        sb.append("    \"tcrPct\": ").append(f2(summary.tcrPct)).append(",\n")
        sb.append("    \"directRatePct\": ").append(f2(summary.directRatePct)).append(",\n")
        sb.append("    \"indirectRatePct\": ").append(f2(summary.indirectRatePct)).append(",\n")
        sb.append("    \"giveUpRatePct\": ").append(f2(summary.giveUpRatePct)).append(",\n")
        sb.append("    \"meanSus\": ").append(f2Null(summary.meanSus)).append(",\n")
        sb.append("    \"meanSeq\": ").append(f2Null(summary.meanSeq)).append(",\n")
        sb.append("    \"meanMisclickRatePct\": ").append(f2(summary.meanMisclickRatePct)).append(",\n")
        sb.append("    \"totalTaps\": ").append(summary.totalTaps).append(",\n")
        sb.append("    \"totalDeadClicks\": ").append(summary.totalDeadClicks).append(",\n")
        sb.append("    \"totalWrongNavs\": ").append(summary.totalWrongNavs).append(",\n")
        sb.append("    \"totalRageClicks\": ").append(summary.totalRageClicks).append(",\n")
        sb.append("    \"avgTimeOnTaskSec\": ").append(f2(summary.avgTimeOnTaskSec)).append(",\n")
        sb.append("    \"avgHesitationSec\": ").append(f2(summary.avgHesitationSec)).append(",\n")
        sb.append("    \"safeDecisionRatePct\": ").append(f2Null(summary.safeDecisionRatePct)).append(",\n")
        sb.append("    \"npsNetScore\": ").append(f2Null(summary.npsNetScore)).append("\n")
        sb.append("  },\n")
        sb.append("  \"sessions\": [\n")
        sessions.forEachIndexed { si, s ->
            val sMissions = missionsBySession[s.id].orEmpty().sortedBy { it.orderIndex }
            val sEvents = eventsBySession[s.id].orEmpty().sortedBy { it.timestamp }
            sb.append("    {\n")
            sb.append("      \"id\": ").append(q(s.id)).append(",\n")
            sb.append("      \"respondentId\": ").append(q(s.respondentId)).append(",\n")
            sb.append("      \"iterationTag\": ").append(q(s.iterationTag)).append(",\n")
            sb.append("      \"notes\": ").append(q(s.notes)).append(",\n")
            sb.append("      \"status\": ").append(q(s.status.name)).append(",\n")
            sb.append("      \"startedAt\": ").append(s.startedAt).append(",\n")
            sb.append("      \"endedAt\": ").append(s.endedAt ?: "null").append(",\n")
            sb.append("      \"screener\": {")
                .append("\"ageGroup\": ").append(q(s.ageGroup)).append(", ")
                .append("\"personaKey\": ").append(q(s.personaKey)).append(", ")
                .append("\"personaLabel\": ").append(q(s.personaLabel)).append(", ")
                .append("\"scamExperience\": ").append(q(s.scamExperience))
                .append("},\n")
            sb.append("      \"questionnaires\": {")
                .append("\"susAnswers\": [").append(s.susAnswers.joinToString(",")).append("], ")
                .append("\"susScore\": ").append(f2Null(s.susScore)).append(", ")
                .append("\"scaleEase\": ").append(s.scaleEase ?: "null").append(", ")
                .append("\"scaleReadability\": ").append(s.scaleReadability ?: "null").append(", ")
                .append("\"scaleHelpfulness\": ").append(s.scaleHelpfulness ?: "null").append(", ")
                .append("\"scaleTrust\": ").append(s.scaleTrust ?: "null").append(", ")
                .append("\"npsScore\": ").append(s.npsScore ?: "null").append(", ")
                .append("\"openFeedback\": ").append(q(s.openFeedback))
                .append("},\n")
            sb.append("      \"missions\": [\n")
            sMissions.forEachIndexed { mi, m ->
                sb.append("        {")
                    .append("\"missionId\": ").append(q(m.missionId)).append(", ")
                    .append("\"status\": ").append(q(m.status.name)).append(", ")
                    .append("\"simDecision\": ").append(q(m.simDecision.name)).append(", ")
                    .append("\"startedAt\": ").append(m.startedAt).append(", ")
                    .append("\"firstInteractionAt\": ").append(m.firstInteractionAt ?: "null").append(", ")
                    .append("\"goalReachedAt\": ").append(m.goalReachedAt ?: "null").append(", ")
                    .append("\"completedAt\": ").append(m.completedAt ?: "null").append(", ")
                    .append("\"timeToGoalMs\": ").append(m.timeToGoalMs ?: "null").append(", ")
                    .append("\"hesitationMs\": ").append(m.hesitationMs ?: "null").append(", ")
                    .append("\"totalTaps\": ").append(m.totalTaps).append(", ")
                    .append("\"deadClickCount\": ").append(m.deadClickCount).append(", ")
                    .append("\"wrongNavCount\": ").append(m.wrongNavCount).append(", ")
                    .append("\"rageClickCount\": ").append(m.rageClickCount).append(", ")
                    .append("\"misclickRatePct\": ").append(f2(m.misclickRatePct)).append(", ")
                    .append("\"scrollCount\": ").append(m.scrollCount).append(", ")
                    .append("\"totalScrollDp\": ").append(f2(m.totalScrollDp)).append(", ")
                    .append("\"scrollReversalCount\": ").append(m.scrollReversalCount).append(", ")
                    .append("\"maxScrollDepthPct\": ").append(f2(m.maxScrollDepthPct)).append(", ")
                    .append("\"backtrackCount\": ").append(m.backtrackCount).append(", ")
                    .append("\"seqScore\": ").append(m.seqScore ?: "null").append(", ")
                    .append("\"followUpAnswer\": ").append(q(m.followUpAnswer)).append(", ")
                    .append("\"followUpAnswer2\": ").append(q(m.followUpAnswer2)).append(", ")
                    .append("\"comprehensionCorrect\": ").append(m.comprehensionCorrect ?: "null").append(", ")
                    .append("\"sosChoice\": ").append(q(m.sosChoice)).append(", ")
                    .append("\"metaDetail\": ").append(q(m.metaDetail)).append(", ")
                    .append("\"screenPath\": [")
                m.screenPath.forEachIndexed { pi, v ->
                    sb.append("{\"screen\": ").append(q(v.screenKey))
                        .append(", \"enterMs\": ").append(v.enterMs)
                        .append(", \"dwellMs\": ").append(v.dwellMs).append("}")
                    if (pi < m.screenPath.lastIndex) sb.append(", ")
                }
                sb.append("]}")
                if (mi < sMissions.lastIndex) sb.append(",")
                sb.append("\n")
            }
            sb.append("      ],\n")
            sb.append("      \"events\": [\n")
            sEvents.forEachIndexed { ei, e ->
                sb.append("        {")
                    .append("\"ts\": ").append(e.timestamp).append(", ")
                    .append("\"missionId\": ").append(if (e.missionId == null) "null" else q(e.missionId)).append(", ")
                    .append("\"screen\": ").append(q(e.screenKey)).append(", ")
                    .append("\"type\": ").append(q(e.eventType.name)).append(", ")
                    .append("\"x\": ").append(f4(e.xNorm)).append(", ")
                    .append("\"y\": ").append(f4(e.yNorm)).append(", ")
                    .append("\"dy\": ").append(f2(e.scrollDeltaY)).append(", ")
                    .append("\"scrollDepthPct\": ").append(f2(e.scrollDepthPct)).append(", ")
                    .append("\"misclick\": ").append(e.isMisclick).append(", ")
                    .append("\"rageClick\": ").append(e.isRageClick).append(", ")
                    .append("\"target\": ").append(if (e.targetTag == null) "null" else q(e.targetTag)).append(", ")
                    .append("\"detail\": ").append(if (e.detail == null) "null" else q(e.detail))
                    .append("}")
                if (ei < sEvents.lastIndex) sb.append(",")
                sb.append("\n")
            }
            sb.append("      ]\n")
            sb.append("    }")
            if (si < sessions.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ]\n")
        sb.append("}\n")
        return sb.toString()
    }

    /** CSV siap buka di Excel / Google Sheets (1 baris per sesi × misi, selaras lembar observasi desc.md). */
    fun buildCsv(sessions: List<UtSessionRecord>, missions: List<UtMissionRecord>): String {
        val sb = StringBuilder(2048)
        sb.appendLine(
            listOf(
                "respondent_id", "iteration_tag", "session_status", "age_group", "persona", "scam_exp",
                "sus_score", "scale_ease", "scale_readability", "scale_helpfulness", "scale_trust", "nps",
                "mission_id", "mission_status", "sim_decision", "time_to_goal_sec", "hesitation_sec",
                "total_taps", "dead_clicks", "wrong_navs", "misclick_rate_pct", "rage_clicks",
                "scroll_count", "scroll_reversals", "max_scroll_depth_pct", "backtracks",
                "seq_1_7", "follow_up_1", "follow_up_2", "m4_comprehension_ok", "m7_sos_choice",
                "screen_path", "open_feedback", "notes",
            ).joinToString(",")
        )
        val missionsBySession = missions.groupBy { it.sessionId }
        sessions.forEach { s ->
            val runs = missionsBySession[s.id].orEmpty().sortedBy { it.orderIndex }
            if (runs.isEmpty()) {
                sb.appendLine(csvRow(s, null))
            } else {
                runs.forEach { m -> sb.appendLine(csvRow(s, m)) }
            }
        }
        return sb.toString()
    }

    private fun csvRow(s: UtSessionRecord, m: UtMissionRecord?): String {
        val pathStr = m?.screenPath?.joinToString(" -> ") { "${it.screenKey}(${f1(it.dwellMs / 1000f)}s)" }.orEmpty()
        val cols = listOf(
            s.respondentId, s.iterationTag, s.status.name, s.ageGroup, s.personaLabel, s.scamExperience,
            s.susScore?.let { f2(it) }.orEmpty(),
            s.scaleEase?.toString().orEmpty(),
            s.scaleReadability?.toString().orEmpty(),
            s.scaleHelpfulness?.toString().orEmpty(),
            s.scaleTrust?.toString().orEmpty(),
            s.npsScore?.toString().orEmpty(),
            m?.missionId.orEmpty(),
            m?.status?.name.orEmpty(),
            m?.simDecision?.name.orEmpty(),
            m?.timeToGoalMs?.let { f2(it / 1000f) }.orEmpty(),
            m?.hesitationMs?.let { f2(it / 1000f) }.orEmpty(),
            m?.totalTaps?.toString().orEmpty(),
            m?.deadClickCount?.toString().orEmpty(),
            m?.wrongNavCount?.toString().orEmpty(),
            m?.let { f2(it.misclickRatePct) }.orEmpty(),
            m?.rageClickCount?.toString().orEmpty(),
            m?.scrollCount?.toString().orEmpty(),
            m?.scrollReversalCount?.toString().orEmpty(),
            m?.let { f1(it.maxScrollDepthPct) }.orEmpty(),
            m?.backtrackCount?.toString().orEmpty(),
            m?.seqScore?.toString().orEmpty(),
            m?.followUpAnswer.orEmpty(),
            m?.followUpAnswer2.orEmpty(),
            m?.comprehensionCorrect?.toString().orEmpty(),
            m?.sosChoice.orEmpty(),
            pathStr,
            s.openFeedback,
            s.notes,
        )
        return cols.joinToString(",") { csvEscape(it) }
    }

    private fun csvEscape(raw: String): String {
        val needsQuote = raw.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (!needsQuote) raw else "\"${raw.replace("\"", "\"\"")}\""
    }

    private fun q(s: String): String {
        val sb = StringBuilder(s.length + 2)
        sb.append('"')
        for (ch in s) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch < ' ') sb.append(String.format(Locale.US, "\\u%04x", ch.code)) else sb.append(ch)
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private fun f1(v: Float) = String.format(Locale.US, "%.1f", v)
    private fun f2(v: Float) = String.format(Locale.US, "%.2f", v)
    private fun f4(v: Float) = String.format(Locale.US, "%.4f", v)
    private fun f2Null(v: Float?) = if (v == null) "null" else f2(v)
}
