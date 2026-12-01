package id.ac.ugm.siberka.domain

/**
 * Mesin kalkulasi analitik Usability Testing murni (diuji unit test tanpa ketergantungan Android).
 */
enum class UtSessionStatus { IN_PROGRESS, COMPLETED, ABORTED }

enum class UtMissionStatus { IN_PROGRESS, DIRECT_SUCCESS, INDIRECT_SUCCESS, GIVE_UP, SKIPPED }

enum class UtSimDecision { NONE, SAFE, RISKY }

enum class UtEventType { TAP, SCROLL, SCREEN_VIEW, ACTION, BACK }

data class ScreenVisit(
    val screenKey: String,
    val enterMs: Long,
    val dwellMs: Long,
)

data class UtSessionRecord(
    val id: String,
    val respondentId: String,
    val iterationTag: String,
    val notes: String,
    val startedAt: Long,
    val endedAt: Long?,
    val status: UtSessionStatus,
    val enabledBlocksRaw: String,
    val ageGroup: String,
    val personaKey: String,
    val personaLabel: String,
    val scamExperience: String,
    val susAnswers: List<Int>,
    val susScore: Float?,
    val scaleEase: Int?,
    val scaleReadability: Int?,
    val scaleHelpfulness: Int?,
    val scaleTrust: Int?,
    val npsScore: Int?,
    val openFeedback: String,
)

data class UtMissionRecord(
    val id: Long,
    val sessionId: String,
    val missionId: String,
    val orderIndex: Int,
    val status: UtMissionStatus,
    val simDecision: UtSimDecision,
    val retryCount: Int,
    val startedAt: Long,
    val firstInteractionAt: Long?,
    val goalReachedAt: Long?,
    val completedAt: Long?,
    val totalTaps: Int,
    val deadClickCount: Int,
    val wrongNavCount: Int,
    val rageClickCount: Int,
    val scrollCount: Int,
    val totalScrollDp: Float,
    val scrollReversalCount: Int,
    val maxScrollDepthPct: Float,
    val backtrackCount: Int,
    val screenPath: List<ScreenVisit>,
    val seqScore: Int?,
    val followUpQuestion: String,
    val followUpAnswer: String,
    val followUpAnswer2: String,
    val comprehensionCorrect: Boolean?,
    val sosChoice: String,
    val metaDetail: String,
) {
    val timeToGoalMs: Long?
        get() = (goalReachedAt ?: completedAt)?.let { (it - startedAt).coerceAtLeast(0L) }

    val totalDurationMs: Long?
        get() = completedAt?.let { (it - startedAt).coerceAtLeast(0L) }

    val hesitationMs: Long?
        get() = firstInteractionAt?.let { (it - startedAt).coerceAtLeast(0L) }

    val totalMisclicks: Int get() = deadClickCount + wrongNavCount

    val misclickRatePct: Float
        get() = if (totalTaps <= 0) 0f else (deadClickCount.toFloat() / totalTaps * 100f).coerceIn(0f, 100f)

    val isCompleted: Boolean
        get() = status == UtMissionStatus.DIRECT_SUCCESS || status == UtMissionStatus.INDIRECT_SUCCESS
}

data class UtEventRecord(
    val id: Long,
    val sessionId: String,
    val missionId: String?,
    val timestamp: Long,
    val screenKey: String,
    val eventType: UtEventType,
    val xNorm: Float,
    val yNorm: Float,
    val scrollDeltaY: Float,
    val scrollDepthPct: Float,
    val isMisclick: Boolean,
    val isRageClick: Boolean,
    val targetTag: String?,
    val detail: String?,
)

data class MissionAggregate(
    val missionId: String,
    val title: String,
    val attempts: Int,
    val directCount: Int,
    val indirectCount: Int,
    val giveUpCount: Int,
    val tcrPct: Float,
    val avgTimeSec: Float,
    val avgHesitationSec: Float,
    val avgMisclickPct: Float,
    val totalRageClicks: Int,
    val avgScrollDepthPct: Float,
    val safeCount: Int,
    val riskyCount: Int,
    val avgSeq: Float?,
    val comprehensionAccPct: Float?,
)

data class AggregateSummary(
    val sessionCount: Int,
    val completedSessionCount: Int,
    val totalMissionRuns: Int,
    val directCount: Int,
    val indirectCount: Int,
    val giveUpCount: Int,
    val tcrPct: Float,
    val directRatePct: Float,
    val indirectRatePct: Float,
    val giveUpRatePct: Float,
    val meanSus: Float?,
    val meanSeq: Float?,
    val meanMisclickRatePct: Float,
    val totalTaps: Int,
    val totalDeadClicks: Int,
    val totalWrongNavs: Int,
    val totalRageClicks: Int,
    val avgTimeOnTaskSec: Float,
    val avgHesitationSec: Float,
    val safeDecisionCount: Int,
    val riskyDecisionCount: Int,
    val safeDecisionRatePct: Float?,
    val npsNetScore: Float?,
    val avgScaleEase: Float?,
    val avgScaleReadability: Float?,
    val avgScaleHelpfulness: Float?,
    val avgScaleTrust: Float?,
    val byMission: List<MissionAggregate>,
)

data class IterationComparison(
    val baseTag: String,
    val nextTag: String,
    val base: AggregateSummary,
    val next: AggregateSummary,
    val tcrDelta: Float,
    val susDelta: Float?,
    val misclickDelta: Float,
    val safeDecisionDelta: Float?,
    val avgTimeDeltaSec: Float,
)

object UtAnalyticsCalculator {

    /** Rumus SUS standar Brooke (1996): ganjil (1,3,5,7,9) = x-1; genap (2,4,6,8,10) = 5-x; total * 2.5. */
    fun computeSus(answers: List<Int>): Float? {
        if (answers.size != 10 || answers.any { it !in 1..5 }) return null
        val raw = answers.mapIndexed { idx, v ->
            if (idx % 2 == 0) (v - 1) else (5 - v)
        }.sum()
        return raw * 2.5f
    }

    fun susGrade(score: Float): String = when {
        score >= 80.3f -> "Excellent"
        score >= 70.0f -> "Good (Target Tercapai)"
        score >= 50.0f -> "Marginal (Perlu Perbaikan)"
        else -> "Poor (Kritis)"
    }

    /** Klasifikasi Direct vs Indirect vs Give-Up per misi. */
    fun classifyMission(
        goalReached: Boolean,
        skippedOrAborted: Boolean,
        wrongNavCount: Int,
        backtrackCount: Int,
        simDecision: UtSimDecision,
        retryCount: Int,
    ): UtMissionStatus {
        if (skippedOrAborted || !goalReached) return UtMissionStatus.GIVE_UP
        val hadDetour = wrongNavCount > 0 || backtrackCount > 0 || retryCount > 0 || simDecision == UtSimDecision.RISKY
        return if (hadDetour) UtMissionStatus.INDIRECT_SUCCESS else UtMissionStatus.DIRECT_SUCCESS
    }

    /** Grading dinamis M4 terhadap nilai terendah aktual pada layar Berdaya (aman jika seri). */
    fun lowestCategories(breakdown: ScoreCalculator.Breakdown): List<String> {
        val pairs = listOf(
            "Kata Sandi & OTP" to breakdown.otp,
            "APK Berbahaya" to breakdown.apk,
            "Tautan Berbahaya" to breakdown.link,
            "Telepon Penipu" to breakdown.phone,
        )
        val minVal = pairs.minOf { it.second }
        return pairs.filter { it.second == minVal }.map { it.first }
    }

    fun isM4ComprehensionCorrect(breakdown: ScoreCalculator.Breakdown, selectedAnswer: String): Boolean =
        selectedAnswer in lowestCategories(breakdown)

    /** Net Promoter Score (-100 .. +100) dari skala 1..10 (Promoter 9-10, Detractor 1-6). */
    fun computeNps(scores: List<Int>): Float? {
        val valid = scores.filter { it in 1..10 }
        if (valid.isEmpty()) return null
        val promoters = valid.count { it >= 9 }
        val detractors = valid.count { it <= 6 }
        return ((promoters - detractors).toFloat() / valid.size) * 100f
    }

    /** Memeriksa apakah screenKey termasuk detour di luar jalur yang diharapkan misi. */
    fun isOffPath(mission: UtMissionSpec, screenKey: String): Boolean {
        if (screenKey in mission.expectedScreens || screenKey in mission.goalScreens) return false
        // Untuk simulasi, langkah gagal/dialog dalam skenario yang sama dicatat sbg jalur berisiko bukan salah menu
        val simPrefix = when (mission.simulation) {
            Scenario.BANK -> "sim/bank:"
            Scenario.AI -> "sim/ai:"
            Scenario.APK -> "sim/apk:"
            Scenario.COD -> "sim/cod:"
            null -> null
        }
        if (simPrefix != null && screenKey.startsWith(simPrefix)) return false
        if (mission.id == "M1" && (screenKey.startsWith("pertanyaan:") || screenKey == "profil-siap")) return false
        return true
    }

    fun summarize(sessions: List<UtSessionRecord>, missions: List<UtMissionRecord>): AggregateSummary {
        val sessionIds = sessions.map { it.id }.toSet()
        val scopedMissions = missions.filter { it.sessionId in sessionIds && it.status != UtMissionStatus.SKIPPED && it.status != UtMissionStatus.IN_PROGRESS }

        val direct = scopedMissions.count { it.status == UtMissionStatus.DIRECT_SUCCESS }
        val indirect = scopedMissions.count { it.status == UtMissionStatus.INDIRECT_SUCCESS }
        val giveUp = scopedMissions.count { it.status == UtMissionStatus.GIVE_UP }
        val total = scopedMissions.size

        val tcr = if (total == 0) 0f else ((direct + indirect).toFloat() / total) * 100f
        val directPct = if (total == 0) 0f else (direct.toFloat() / total) * 100f
        val indirectPct = if (total == 0) 0f else (indirect.toFloat() / total) * 100f
        val giveUpPct = if (total == 0) 0f else (giveUp.toFloat() / total) * 100f

        val susScores = sessions.mapNotNull { it.susScore ?: computeSus(it.susAnswers) }
        val seqScores = scopedMissions.mapNotNull { it.seqScore }
        val totalTaps = scopedMissions.sumOf { it.totalTaps }
        val totalDead = scopedMissions.sumOf { it.deadClickCount }
        val totalWrongNav = scopedMissions.sumOf { it.wrongNavCount }
        val totalRage = scopedMissions.sumOf { it.rageClickCount }
        val misclickRate = if (totalTaps == 0) 0f else (totalDead.toFloat() / totalTaps) * 100f

        val durations = scopedMissions.mapNotNull { it.timeToGoalMs }
        val hesitations = scopedMissions.mapNotNull { it.hesitationMs }

        val safeCount = scopedMissions.count { it.simDecision == UtSimDecision.SAFE }
        val riskyCount = scopedMissions.count { it.simDecision == UtSimDecision.RISKY }
        val simTotal = safeCount + riskyCount

        fun List<Int?>.avgOrNull(): Float? = filterNotNull().takeIf { it.isNotEmpty() }?.average()?.toFloat()

        val byMission = UtCatalog.MISSIONS.mapNotNull { spec ->
            val runs = scopedMissions.filter { it.missionId == spec.id }
            if (runs.isEmpty()) return@mapNotNull null
            val mDirect = runs.count { it.status == UtMissionStatus.DIRECT_SUCCESS }
            val mIndirect = runs.count { it.status == UtMissionStatus.INDIRECT_SUCCESS }
            val mGiveUp = runs.count { it.status == UtMissionStatus.GIVE_UP }
            val mTaps = runs.sumOf { it.totalTaps }
            val mDead = runs.sumOf { it.deadClickCount }
            val mTimes = runs.mapNotNull { it.timeToGoalMs }
            val mHes = runs.mapNotNull { it.hesitationMs }
            val mComp = runs.mapNotNull { it.comprehensionCorrect }
            MissionAggregate(
                missionId = spec.id,
                title = spec.shortTitle,
                attempts = runs.size,
                directCount = mDirect,
                indirectCount = mIndirect,
                giveUpCount = mGiveUp,
                tcrPct = ((mDirect + mIndirect).toFloat() / runs.size) * 100f,
                avgTimeSec = if (mTimes.isEmpty()) 0f else (mTimes.average() / 1000.0).toFloat(),
                avgHesitationSec = if (mHes.isEmpty()) 0f else (mHes.average() / 1000.0).toFloat(),
                avgMisclickPct = if (mTaps == 0) 0f else (mDead.toFloat() / mTaps) * 100f,
                totalRageClicks = runs.sumOf { it.rageClickCount },
                avgScrollDepthPct = runs.map { it.maxScrollDepthPct }.average().toFloat(),
                safeCount = runs.count { it.simDecision == UtSimDecision.SAFE },
                riskyCount = runs.count { it.simDecision == UtSimDecision.RISKY },
                avgSeq = runs.mapNotNull { it.seqScore }.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                comprehensionAccPct = mComp.takeIf { it.isNotEmpty() }?.let { list -> (list.count { it }.toFloat() / list.size) * 100f },
            )
        }

        return AggregateSummary(
            sessionCount = sessions.size,
            completedSessionCount = sessions.count { it.status == UtSessionStatus.COMPLETED },
            totalMissionRuns = total,
            directCount = direct,
            indirectCount = indirect,
            giveUpCount = giveUp,
            tcrPct = tcr,
            directRatePct = directPct,
            indirectRatePct = indirectPct,
            giveUpRatePct = giveUpPct,
            meanSus = susScores.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
            meanSeq = seqScores.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
            meanMisclickRatePct = misclickRate,
            totalTaps = totalTaps,
            totalDeadClicks = totalDead,
            totalWrongNavs = totalWrongNav,
            totalRageClicks = totalRage,
            avgTimeOnTaskSec = if (durations.isEmpty()) 0f else (durations.average() / 1000.0).toFloat(),
            avgHesitationSec = if (hesitations.isEmpty()) 0f else (hesitations.average() / 1000.0).toFloat(),
            safeDecisionCount = safeCount,
            riskyDecisionCount = riskyCount,
            safeDecisionRatePct = if (simTotal == 0) null else (safeCount.toFloat() / simTotal) * 100f,
            npsNetScore = computeNps(sessions.mapNotNull { it.npsScore }),
            avgScaleEase = sessions.map { it.scaleEase }.avgOrNull(),
            avgScaleReadability = sessions.map { it.scaleReadability }.avgOrNull(),
            avgScaleHelpfulness = sessions.map { it.scaleHelpfulness }.avgOrNull(),
            avgScaleTrust = sessions.map { it.scaleTrust }.avgOrNull(),
            byMission = byMission,
        )
    }

    fun compareIterations(
        baseTag: String,
        nextTag: String,
        allSessions: List<UtSessionRecord>,
        allMissions: List<UtMissionRecord>,
    ): IterationComparison {
        val baseSessions = allSessions.filter { it.iterationTag == baseTag }
        val nextSessions = allSessions.filter { it.iterationTag == nextTag }
        val base = summarize(baseSessions, allMissions)
        val next = summarize(nextSessions, allMissions)
        return IterationComparison(
            baseTag = baseTag,
            nextTag = nextTag,
            base = base,
            next = next,
            tcrDelta = next.tcrPct - base.tcrPct,
            susDelta = if (base.meanSus != null && next.meanSus != null) next.meanSus - base.meanSus else null,
            misclickDelta = next.meanMisclickRatePct - base.meanMisclickRatePct,
            safeDecisionDelta = if (base.safeDecisionRatePct != null && next.safeDecisionRatePct != null)
                next.safeDecisionRatePct - base.safeDecisionRatePct else null,
            avgTimeDeltaSec = next.avgTimeOnTaskSec - base.avgTimeOnTaskSec,
        )
    }

    /** Encode/decode daftar ScreenVisit ke format string kompak yang aman di Room & JVM test. */
    fun encodePath(visits: List<ScreenVisit>): String =
        visits.joinToString("|") { "${it.screenKey.replace("|", "_").replace(",", "_")},${it.enterMs},${it.dwellMs}" }

    fun decodePath(raw: String?): List<ScreenVisit> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").mapNotNull { entry ->
            val p = entry.split(",")
            if (p.size < 3) null
            else ScreenVisit(p[0], p[1].toLongOrNull() ?: 0L, p[2].toLongOrNull() ?: 0L)
        }
    }
}
