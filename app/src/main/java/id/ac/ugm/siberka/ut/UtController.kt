package id.ac.ugm.siberka.ut

import id.ac.ugm.siberka.data.UtRepository
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Profile
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.domain.ScoreCalculator
import id.ac.ugm.siberka.domain.ScreenVisit
import id.ac.ugm.siberka.domain.SimRecord
import id.ac.ugm.siberka.domain.UtAnalyticsCalculator
import id.ac.ugm.siberka.domain.UtCatalog
import id.ac.ugm.siberka.domain.UtEventRecord
import id.ac.ugm.siberka.domain.UtEventType
import id.ac.ugm.siberka.domain.UtFollowUpKind
import id.ac.ugm.siberka.domain.UtMissionRecord
import id.ac.ugm.siberka.domain.UtMissionSpec
import id.ac.ugm.siberka.domain.UtMissionStatus
import id.ac.ugm.siberka.domain.UtSessionRecord
import id.ac.ugm.siberka.domain.UtSessionStatus
import id.ac.ugm.siberka.domain.UtSimDecision
import id.ac.ugm.siberka.domain.UtTestConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.abs
import kotlin.math.hypot

enum class AppMode { DASHBOARD, UT_ACTIVE, NORMAL_PREVIEW }

sealed interface UtStep {
    data object Welcome : UtStep
    data object Screener : UtStep
    data class MissionIntro(val spec: UtMissionSpec, val missionIndex: Int, val totalMissions: Int) : UtStep
    data class MissionPlay(val spec: UtMissionSpec, val missionIndex: Int, val totalMissions: Int) : UtStep
    data class MissionPost(val spec: UtMissionSpec, val missionIndex: Int, val totalMissions: Int) : UtStep
    data object Sus : UtStep
    data object Scales : UtStep
    data object OpenQuestion : UtStep
    data object ThankYou : UtStep
}

data class UtActiveState(
    val session: UtSessionRecord,
    val config: UtTestConfig,
    val steps: List<UtStep>,
    val stepIndex: Int,
    val missionRunNonce: Int = 0,
    val currentScreenKey: String = "siaga",
    val goalReached: Boolean = false,
    val sandboxProfile: Profile = Profile.EMPTY,
    val sandboxRecords: List<SimRecord> = emptyList(),
    val m4BreakdownSnapshot: ScoreCalculator.Breakdown? = null,
) {
    val currentStep: UtStep? get() = steps.getOrNull(stepIndex)
    val activeMissionSpec: UtMissionSpec? get() = (currentStep as? UtStep.MissionPlay)?.spec
}

data class AppRootState(
    val mode: AppMode = AppMode.DASHBOARD,
    val activeUt: UtActiveState? = null,
)

/** Kontrak hook ringan yang diinjeksikan ke seluruh layar Siberka melalui CompositionLocal. */
interface UtTelemetryHooks {
    val isUtMode: Boolean
    val activeMissionId: String?
    val goalReached: Boolean
    fun onScreenChanged(screenKey: String)
    fun markHit(targetTag: String)
    fun onRawTap(xNorm: Float, yNorm: Float, xDp: Float, yDp: Float)
    fun onScrollGesture(deltaYDp: Float, isReversal: Boolean)
    fun onScrollDepth(depthPct: Float)
    fun onAction(actionTag: String, detail: String? = null)
    fun onSandboxProfileSaved(answers: List<Set<Int>>)
    fun onSimOutcome(scenario: Scenario, outcome: Outcome)
    fun onSimFinished(scenario: Scenario)
    fun onBerdayaVisible(breakdown: ScoreCalculator.Breakdown)
    fun onSosChoice(choice: String)
    fun completeCurrentGoalMission()
}

object NoOpUtHooks : UtTelemetryHooks {
    override val isUtMode = false
    override val activeMissionId: String? = null
    override val goalReached = false
    override fun onScreenChanged(screenKey: String) = Unit
    override fun markHit(targetTag: String) = Unit
    override fun onRawTap(xNorm: Float, yNorm: Float, xDp: Float, yDp: Float) = Unit
    override fun onScrollGesture(deltaYDp: Float, isReversal: Boolean) = Unit
    override fun onScrollDepth(depthPct: Float) = Unit
    override fun onAction(actionTag: String, detail: String?) = Unit
    override fun onSandboxProfileSaved(answers: List<Set<Int>>) = Unit
    override fun onSimOutcome(scenario: Scenario, outcome: Outcome) = Unit
    override fun onSimFinished(scenario: Scenario) = Unit
    override fun onBerdayaVisible(breakdown: ScoreCalculator.Breakdown) = Unit
    override fun onSosChoice(choice: String) = Unit
    override fun completeCurrentGoalMission() = Unit
}

private class ActiveMissionTracker(
    val sessionId: String,
    val spec: UtMissionSpec,
    val orderIndex: Int,
    val startedAt: Long,
    initialScreen: String,
) {
    @Volatile var dbId: Long = 0L
    var currentScreenKey: String = initialScreen
    var screenEnteredAt: Long = startedAt
    var lastScreenChangeAt: Long = startedAt
    var firstInteractionAt: Long? = null
    var goalReachedAt: Long? = null
    var simDecision: UtSimDecision = UtSimDecision.NONE
    var retryCount: Int = 0
    var totalTaps: Int = 0
    var deadClickCount: Int = 0
    var wrongNavCount: Int = 0
    var rageClickCount: Int = 0
    var scrollCount: Int = 0
    var totalScrollDp: Float = 0f
    var scrollReversalCount: Int = 0
    var maxScrollDepthPct: Float = 0f
    var backtrackCount: Int = 0
    var sosChoice: String = ""
    var metaNotes: MutableList<String> = mutableListOf()
    val visitedScreens: MutableSet<String> = mutableSetOf(initialScreen)
    val visits: MutableList<ScreenVisit> = mutableListOf()
    val recentHits = CopyOnWriteArrayList<Pair<Long, String>>()
    val recentTaps = CopyOnWriteArrayList<Triple<Long, Float, Float>>()
    val pendingEvents = CopyOnWriteArrayList<UtEventRecord>()

    fun toRecord(
        status: UtMissionStatus,
        completedAt: Long?,
        seqScore: Int? = null,
        followUpAnswer: String = "",
        followUpAnswer2: String = "",
        comprehensionCorrect: Boolean? = null,
    ): UtMissionRecord = UtMissionRecord(
        id = dbId,
        sessionId = sessionId,
        missionId = spec.id,
        orderIndex = orderIndex,
        status = status,
        simDecision = simDecision,
        retryCount = retryCount,
        startedAt = startedAt,
        firstInteractionAt = firstInteractionAt,
        goalReachedAt = goalReachedAt,
        completedAt = completedAt,
        totalTaps = totalTaps,
        deadClickCount = deadClickCount,
        wrongNavCount = wrongNavCount,
        rageClickCount = rageClickCount,
        scrollCount = scrollCount,
        totalScrollDp = totalScrollDp,
        scrollReversalCount = scrollReversalCount,
        maxScrollDepthPct = maxScrollDepthPct,
        backtrackCount = backtrackCount,
        screenPath = visits.toList(),
        seqScore = seqScore,
        followUpQuestion = spec.followUp.question,
        followUpAnswer = followUpAnswer,
        followUpAnswer2 = followUpAnswer2,
        comprehensionCorrect = comprehensionCorrect,
        sosChoice = sosChoice,
        metaDetail = metaNotes.joinToString("; "),
    )
}

/**
 * Pengendali utama sesi Usability Testing (sandbox, transisi blok, telemetri, notifikasi, penyimpanan Room).
 */
class UtController(
    private val repo: UtRepository,
    private val notif: UtNotificationManager,
) : UtTelemetryHooks {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(AppRootState())
    val state: StateFlow<AppRootState> = _state.asStateFlow()

    private var tracker: ActiveMissionTracker? = null
    private var lastFinishedMission: UtMissionRecord? = null
    private var lastM4Breakdown: ScoreCalculator.Breakdown? = null
    private var missionOrderCounter = 0

    init {
        notif.registerCallbacks(
            onEnd = { abortSessionFromNotification() },
            onSkip = { skipCurrentMissionFromNotification() },
        )
    }

    override val isUtMode: Boolean get() = _state.value.mode == AppMode.UT_ACTIVE
    override val activeMissionId: String? get() = _state.value.activeUt?.activeMissionSpec?.id
    override val goalReached: Boolean get() = _state.value.activeUt?.goalReached == true

    fun openNormalPreview() {
        _state.update { it.copy(mode = AppMode.NORMAL_PREVIEW) }
    }

    fun returnToDashboardFromPreview() {
        _state.update { it.copy(mode = AppMode.DASHBOARD) }
    }

    fun startSession(
        respondentId: String,
        iterationTag: String,
        notes: String,
        config: UtTestConfig,
    ) {
        val now = System.currentTimeMillis()
        val steps = buildSteps(config)
        val session = UtSessionRecord(
            id = UUID.randomUUID().toString(),
            respondentId = respondentId.trim().ifEmpty { "R1" },
            iterationTag = iterationTag.trim().ifEmpty { "Iterasi 1" },
            notes = notes.trim(),
            startedAt = now,
            endedAt = null,
            status = UtSessionStatus.IN_PROGRESS,
            enabledBlocksRaw = config.encode(),
            ageGroup = "",
            personaKey = "",
            personaLabel = "",
            scamExperience = "",
            susAnswers = emptyList(),
            susScore = null,
            scaleEase = null,
            scaleReadability = null,
            scaleHelpfulness = null,
            scaleTrust = null,
            npsScore = null,
            openFeedback = "",
        )
        val initialProfile = if ("M1" in config.enabledMissionIds) Profile.EMPTY else UtCatalog.FALLBACK_PROFILE
        tracker = null
        lastFinishedMission = null
        lastM4Breakdown = null
        missionOrderCounter = 0

        _state.value = AppRootState(
            mode = AppMode.UT_ACTIVE,
            activeUt = UtActiveState(
                session = session,
                config = config,
                steps = steps,
                stepIndex = 0,
                sandboxProfile = initialProfile,
                sandboxRecords = emptyList(),
            ),
        )
        scope.launch(Dispatchers.IO) { repo.upsertSession(session) }
        onEnterCurrentStep()
    }

    fun advanceFromWelcome() = advanceStep()

    fun submitScreener(ageGroup: String, personaKey: String, personaLabel: String, scamExperience: String) {
        updateSession {
            it.copy(
                ageGroup = ageGroup,
                personaKey = personaKey,
                personaLabel = personaLabel,
                scamExperience = scamExperience,
            )
        }
        advanceStep()
    }

    fun startCurrentMission() = advanceStep()

    fun submitMissionPost(seqScore: Int?, followUp1: String, followUp2: String) {
        val prev = lastFinishedMission
        if (prev != null) {
            val spec = UtCatalog.MISSION_BY_ID[prev.missionId]
            val compOk = if (spec?.followUp?.kind == UtFollowUpKind.M4_COMPREHENSION && followUp1.isNotBlank()) {
                val bd = lastM4Breakdown ?: _state.value.activeUt?.let {
                    ScoreCalculator.compute(it.sandboxProfile, it.sandboxRecords)
                }
                bd?.let { UtAnalyticsCalculator.isM4ComprehensionCorrect(it, followUp1) }
            } else null

            val updated = prev.copy(
                seqScore = seqScore,
                followUpAnswer = followUp1.trim(),
                followUpAnswer2 = followUp2.trim(),
                comprehensionCorrect = compOk,
            )
            lastFinishedMission = updated
            if (updated.id > 0L) {
                scope.launch(Dispatchers.IO) { repo.updateMission(updated) }
            }
        }
        advanceStep()
    }

    fun submitSus(answers: List<Int>) {
        val score = UtAnalyticsCalculator.computeSus(answers)
        updateSession { it.copy(susAnswers = answers, susScore = score) }
        advanceStep()
    }

    fun submitScales(ease: Int, readability: Int, helpfulness: Int, trust: Int, nps: Int) {
        updateSession {
            it.copy(
                scaleEase = ease,
                scaleReadability = readability,
                scaleHelpfulness = helpfulness,
                scaleTrust = trust,
                npsScore = nps,
            )
        }
        advanceStep()
    }

    fun submitOpenFeedback(text: String) {
        updateSession { it.copy(openFeedback = text.trim()) }
        advanceStep()
    }

    fun finishThankYou() {
        finalizeSession(UtSessionStatus.COMPLETED)
    }

    fun skipCurrentMissionFromNotification() {
        val active = _state.value.activeUt ?: return
        when (active.currentStep) {
            is UtStep.MissionPlay -> finishCurrentMission(skipped = true)
            is UtStep.MissionIntro -> {
                // Langsung catat SKIPPED dan lompati MissionPlay + MissionPost
                val spec = (active.currentStep as UtStep.MissionIntro).spec
                val now = System.currentTimeMillis()
                val rec = ActiveMissionTracker(active.session.id, spec, ++missionOrderCounter, now, spec.startRoute)
                    .toRecord(UtMissionStatus.GIVE_UP, now)
                scope.launch(Dispatchers.IO) { repo.insertMission(rec) }
                var nextIdx = active.stepIndex + 1
                while (nextIdx < active.steps.size &&
                    ((active.steps[nextIdx] as? UtStep.MissionPlay)?.spec?.id == spec.id ||
                        (active.steps[nextIdx] as? UtStep.MissionPost)?.spec?.id == spec.id)
                ) {
                    nextIdx++
                }
                jumpToStep(nextIdx)
            }
            else -> Unit
        }
    }

    fun abortSessionFromNotification() {
        val active = _state.value.activeUt ?: run {
            notif.cancel()
            _state.update { it.copy(mode = AppMode.DASHBOARD, activeUt = null) }
            return
        }
        if (active.currentStep is UtStep.MissionPlay) {
            closeActiveTracker(skipped = true)
        }
        finalizeSession(UtSessionStatus.ABORTED)
    }

    /* ---------------- Telemetry Hooks ---------------- */

    override fun onScreenChanged(screenKey: String) {
        val t = tracker ?: return
        val now = System.currentTimeMillis()
        if (screenKey != t.currentScreenKey) {
            val dwell = (now - t.screenEnteredAt).coerceAtLeast(0L)
            t.visits.add(ScreenVisit(t.currentScreenKey, t.screenEnteredAt, dwell))
            if (screenKey in t.visitedScreens) {
                t.backtrackCount++
            } else {
                t.visitedScreens.add(screenKey)
            }
            val offPath = UtAnalyticsCalculator.isOffPath(t.spec, screenKey)
            if (offPath) {
                t.wrongNavCount++
            }
            t.currentScreenKey = screenKey
            t.screenEnteredAt = now
            t.lastScreenChangeAt = now
            t.pendingEvents.add(
                UtEventRecord(
                    id = 0, sessionId = t.sessionId, missionId = t.spec.id, timestamp = now,
                    screenKey = screenKey, eventType = UtEventType.SCREEN_VIEW,
                    xNorm = 0f, yNorm = 0f, scrollDeltaY = 0f, scrollDepthPct = t.maxScrollDepthPct,
                    isMisclick = offPath, isRageClick = false,
                    targetTag = null, detail = if (offPath) "off_path" else null,
                )
            )
            flushEventsIfNeeded(t, force = true)
            _state.update { root ->
                root.copy(activeUt = root.activeUt?.copy(currentScreenKey = screenKey))
            }
        }

        // Cek pencapaian goal screen
        if (screenKey in t.spec.goalScreens) {
            val justReached = t.goalReachedAt == null
            if (justReached) {
                t.goalReachedAt = now
                _state.update { root ->
                    root.copy(activeUt = root.activeUt?.copy(goalReached = true))
                }
                // M1 selesai langsung saat tiba di tab utama sesudah profil-siap
                if (t.spec.id == "M1") {
                    finishCurrentMission(skipped = false)
                }
            }
        }
    }

    override fun markHit(targetTag: String) {
        val t = tracker ?: return
        val now = System.currentTimeMillis()
        if (t.firstInteractionAt == null) t.firstInteractionAt = now
        t.recentHits.add(now to targetTag)
        if (t.recentHits.size > 20) {
            t.recentHits.removeAt(0)
        }
    }

    override fun onRawTap(xNorm: Float, yNorm: Float, xDp: Float, yDp: Float) {
        val t = tracker ?: return
        val now = System.currentTimeMillis()
        val screenAtTap = t.currentScreenKey
        if (t.firstInteractionAt == null) t.firstInteractionAt = now
        t.totalTaps++

        // Deteksi Rage Click: >= 3 tap dalam 1500ms di radius 48dp
        t.recentTaps.removeAll { now - it.first > 1500L }
        t.recentTaps.add(Triple(now, xDp, yDp))
        val clusterCount = t.recentTaps.count { hypot(it.second - xDp, it.third - yDp) <= 48f }
        val isRage = clusterCount >= 3
        if (isRage) t.rageClickCount++

        scope.launch {
            delay(140L)
            // Cari hit interaktif atau perubahan layar yang terjadi di sekitar tap
            val matchedHit = t.recentHits.lastOrNull { it.first in (now - 80L)..(now + 150L) }
            val causedNav = t.lastScreenChangeAt in (now - 40L)..(now + 150L)
            val isDeadClick = matchedHit == null && !causedNav
            if (isDeadClick) {
                t.deadClickCount++
            }
            // Cek juga apakah tap mengarah ke tombol tab salah pada M7 (hipotesis ikon sirine Siaga)
            val isWrongTab = t.spec.id == "M7" && matchedHit?.second == "nav_siaga"
            t.pendingEvents.add(
                UtEventRecord(
                    id = 0, sessionId = t.sessionId, missionId = t.spec.id, timestamp = now,
                    screenKey = screenAtTap, eventType = UtEventType.TAP,
                    xNorm = xNorm.coerceIn(0f, 1f), yNorm = yNorm.coerceIn(0f, 1f),
                    scrollDeltaY = 0f, scrollDepthPct = t.maxScrollDepthPct,
                    isMisclick = isDeadClick || isWrongTab,
                    isRageClick = isRage,
                    targetTag = matchedHit?.second,
                    detail = when {
                        isWrongTab -> "wrong_tab_siaga_on_sos_mission"
                        isDeadClick -> "dead_click"
                        else -> null
                    },
                )
            )
            flushEventsIfNeeded(t, force = false)
        }
    }

    override fun onScrollGesture(deltaYDp: Float, isReversal: Boolean) {
        val t = tracker ?: return
        val now = System.currentTimeMillis()
        if (t.firstInteractionAt == null) t.firstInteractionAt = now
        t.scrollCount++
        t.totalScrollDp += abs(deltaYDp)
        if (isReversal) t.scrollReversalCount++
        t.pendingEvents.add(
            UtEventRecord(
                id = 0, sessionId = t.sessionId, missionId = t.spec.id, timestamp = now,
                screenKey = t.currentScreenKey, eventType = UtEventType.SCROLL,
                xNorm = 0.5f, yNorm = 0.5f, scrollDeltaY = deltaYDp, scrollDepthPct = t.maxScrollDepthPct,
                isMisclick = false, isRageClick = false,
                targetTag = null, detail = if (isReversal) "reversal" else null,
            )
        )
        flushEventsIfNeeded(t, force = false)
    }

    override fun onScrollDepth(depthPct: Float) {
        val t = tracker ?: return
        val clamped = depthPct.coerceIn(0f, 100f)
        if (clamped > t.maxScrollDepthPct) {
            t.maxScrollDepthPct = clamped
        }
    }

    override fun onAction(actionTag: String, detail: String?) {
        val t = tracker ?: return
        val now = System.currentTimeMillis()
        if (t.firstInteractionAt == null) t.firstInteractionAt = now
        markHit(actionTag)
        if (detail != null) {
            t.metaNotes.add("$actionTag:$detail")
        }
        t.pendingEvents.add(
            UtEventRecord(
                id = 0, sessionId = t.sessionId, missionId = t.spec.id, timestamp = now,
                screenKey = t.currentScreenKey, eventType = UtEventType.ACTION,
                xNorm = 0f, yNorm = 0f, scrollDeltaY = 0f, scrollDepthPct = t.maxScrollDepthPct,
                isMisclick = false, isRageClick = false,
                targetTag = actionTag, detail = detail,
            )
        )
        flushEventsIfNeeded(t, force = false)
    }

    override fun onSandboxProfileSaved(answers: List<Set<Int>>) {
        _state.update { root ->
            root.copy(
                activeUt = root.activeUt?.copy(
                    sandboxProfile = Profile(onboarded = true, answers = answers),
                )
            )
        }
        onAction("onboarding_saved", answers.joinToString(";"))
    }

    override fun onSimOutcome(scenario: Scenario, outcome: Outcome) {
        val now = System.currentTimeMillis()
        _state.update { root ->
            val ut = root.activeUt ?: return@update root
            root.copy(
                activeUt = ut.copy(
                    sandboxRecords = ut.sandboxRecords + SimRecord(scenario, outcome, now),
                )
            )
        }
        val t = tracker ?: return
        if (t.spec.simulation == scenario) {
            if (t.simDecision != UtSimDecision.NONE) {
                t.retryCount++
            }
            t.simDecision = if (outcome == Outcome.BERHASIL) UtSimDecision.SAFE else UtSimDecision.RISKY
            if (t.goalReachedAt == null) {
                t.goalReachedAt = now
            }
            _state.update { root ->
                root.copy(activeUt = root.activeUt?.copy(goalReached = true))
            }
        }
        onAction("sim_outcome", "${scenario.key}:${outcome.name}")
    }

    override fun onSimFinished(scenario: Scenario) {
        val t = tracker ?: return
        if (t.spec.simulation == scenario && t.simDecision != UtSimDecision.NONE) {
            finishCurrentMission(skipped = false)
        }
    }

    override fun onBerdayaVisible(breakdown: ScoreCalculator.Breakdown) {
        lastM4Breakdown = breakdown
        val t = tracker
        if (t?.spec?.id == "M4") {
            val lowest = UtAnalyticsCalculator.lowestCategories(breakdown).joinToString("/")
            t.metaNotes.removeAll { it.startsWith("m4_scores:") }
            t.metaNotes.add("m4_scores:otp=${breakdown.otp},apk=${breakdown.apk},link=${breakdown.link},phone=${breakdown.phone},lowest=$lowest")
        }
        _state.update { root ->
            root.copy(activeUt = root.activeUt?.copy(m4BreakdownSnapshot = breakdown))
        }
    }

    override fun onSosChoice(choice: String) {
        val t = tracker ?: return
        t.sosChoice = choice
        if (t.goalReachedAt == null) t.goalReachedAt = System.currentTimeMillis()
        onAction("sos_choice", choice)
    }

    override fun completeCurrentGoalMission() {
        val t = tracker ?: return
        if (t.goalReachedAt != null) {
            finishCurrentMission(skipped = false)
        }
    }

    /* ---------------- Internal Flow Helpers ---------------- */

    private fun buildSteps(config: UtTestConfig): List<UtStep> = buildList {
        if (config.includeWelcome) add(UtStep.Welcome)
        if (config.includeScreener) add(UtStep.Screener)
        val enabledMissions = UtCatalog.MISSIONS.filter { it.id in config.enabledMissionIds }
        enabledMissions.forEachIndexed { idx, spec ->
            add(UtStep.MissionIntro(spec, idx + 1, enabledMissions.size))
            add(UtStep.MissionPlay(spec, idx + 1, enabledMissions.size))
            if (config.includeSeqAndFollowUp) {
                add(UtStep.MissionPost(spec, idx + 1, enabledMissions.size))
            }
        }
        if (config.includeSus) add(UtStep.Sus)
        if (config.includeScales) add(UtStep.Scales)
        if (config.includeOpenQuestion) add(UtStep.OpenQuestion)
        if (config.includeThankYou) add(UtStep.ThankYou)
    }.ifEmpty {
        val m1 = UtCatalog.MISSIONS.first()
        listOf(UtStep.MissionIntro(m1, 1, 1), UtStep.MissionPlay(m1, 1, 1), UtStep.ThankYou)
    }

    private fun finishCurrentMission(skipped: Boolean) {
        val active = _state.value.activeUt ?: return
        closeActiveTracker(skipped)
        // Jika di-skip, lewati juga MissionPost untuk misi ini
        val nextIndex = if (skipped && active.steps.getOrNull(active.stepIndex + 1) is UtStep.MissionPost) {
            active.stepIndex + 2
        } else {
            active.stepIndex + 1
        }
        jumpToStep(nextIndex)
    }

    private fun closeActiveTracker(skipped: Boolean) {
        val t = tracker ?: return
        tracker = null
        val now = System.currentTimeMillis()
        val dwell = (now - t.screenEnteredAt).coerceAtLeast(0L)
        t.visits.add(ScreenVisit(t.currentScreenKey, t.screenEnteredAt, dwell))
        flushEventsIfNeeded(t, force = true)

        val status = UtAnalyticsCalculator.classifyMission(
            goalReached = t.goalReachedAt != null,
            skippedOrAborted = skipped,
            wrongNavCount = t.wrongNavCount,
            backtrackCount = t.backtrackCount,
            simDecision = t.simDecision,
            retryCount = t.retryCount,
        )
        val record = t.toRecord(status = status, completedAt = now)
        lastFinishedMission = record
        scope.launch(Dispatchers.IO) {
            if (record.id > 0L) {
                repo.updateMission(record)
            } else {
                val id = repo.insertMission(record)
                lastFinishedMission = record.copy(id = id)
            }
        }
    }

    private fun advanceStep() {
        val active = _state.value.activeUt ?: return
        jumpToStep(active.stepIndex + 1)
    }

    private fun jumpToStep(nextIndex: Int) {
        val active = _state.value.activeUt ?: return
        if (nextIndex >= active.steps.size) {
            finalizeSession(UtSessionStatus.COMPLETED)
            return
        }
        _state.update { root ->
            val ut = root.activeUt ?: return@update root
            root.copy(
                activeUt = ut.copy(
                    stepIndex = nextIndex,
                    missionRunNonce = ut.missionRunNonce + 1,
                    goalReached = false,
                )
            )
        }
        onEnterCurrentStep()
    }

    private fun onEnterCurrentStep() {
        val active = _state.value.activeUt ?: return
        val step = active.currentStep ?: return
        when (step) {
            is UtStep.MissionPlay -> {
                val now = System.currentTimeMillis()
                val initialScreen = step.spec.startRoute
                val t = ActiveMissionTracker(
                    sessionId = active.session.id,
                    spec = step.spec,
                    orderIndex = ++missionOrderCounter,
                    startedAt = now,
                    initialScreen = initialScreen,
                )
                tracker = t
                _state.update { root ->
                    root.copy(activeUt = root.activeUt?.copy(currentScreenKey = initialScreen, goalReached = false))
                }
                scope.launch(Dispatchers.IO) {
                    val insertedId = repo.insertMission(t.toRecord(UtMissionStatus.IN_PROGRESS, null))
                    t.dbId = insertedId
                }
                notif.showOrUpdate(
                    respondentId = active.session.respondentId,
                    iterationTag = active.session.iterationTag,
                    statusLine = "Misi ${step.missionIndex}/${step.totalMissions}: ${step.spec.shortTitle}",
                    canSkipMission = true,
                )
            }
            is UtStep.MissionIntro -> {
                notif.showOrUpdate(
                    respondentId = active.session.respondentId,
                    iterationTag = active.session.iterationTag,
                    statusLine = "Instruksi Misi ${step.missionIndex}/${step.totalMissions}: ${step.spec.shortTitle}",
                    canSkipMission = true,
                )
            }
            is UtStep.MissionPost -> {
                notif.showOrUpdate(
                    respondentId = active.session.respondentId,
                    iterationTag = active.session.iterationTag,
                    statusLine = "Pertanyaan Pasca Misi ${step.missionIndex}/${step.totalMissions}",
                    canSkipMission = false,
                )
            }
            else -> {
                val label = when (step) {
                    UtStep.Welcome -> "Layar Selamat Datang"
                    UtStep.Screener -> "Profil Responden (Screener)"
                    UtStep.Sus -> "Kuesioner SUS (10 Item)"
                    UtStep.Scales -> "Penilaian Skala 1–10 & NPS"
                    UtStep.OpenQuestion -> "Saran & Masukan"
                    UtStep.ThankYou -> "Selesai — Layar Penutup"
                    else -> "Uji Coba Berlangsung"
                }
                notif.showOrUpdate(
                    respondentId = active.session.respondentId,
                    iterationTag = active.session.iterationTag,
                    statusLine = label,
                    canSkipMission = false,
                )
            }
        }
    }

    private fun updateSession(transform: (UtSessionRecord) -> UtSessionRecord) {
        var updated: UtSessionRecord? = null
        _state.update { root ->
            val ut = root.activeUt ?: return@update root
            val next = transform(ut.session)
            updated = next
            root.copy(activeUt = ut.copy(session = next))
        }
        updated?.let { s ->
            scope.launch(Dispatchers.IO) { repo.upsertSession(s) }
        }
    }

    private fun finalizeSession(status: UtSessionStatus) {
        val now = System.currentTimeMillis()
        val session = _state.value.activeUt?.session?.copy(endedAt = now, status = status)
        tracker = null
        notif.cancel()
        _state.value = AppRootState(mode = AppMode.DASHBOARD, activeUt = null)
        if (session != null) {
            scope.launch(Dispatchers.IO) { repo.upsertSession(session) }
        }
    }

    private fun flushEventsIfNeeded(t: ActiveMissionTracker, force: Boolean) {
        if (!force && t.pendingEvents.size < 10) return
        val batch = t.pendingEvents.toList()
        if (batch.isEmpty()) return
        t.pendingEvents.removeAll(batch.toSet())
        scope.launch(Dispatchers.IO) { repo.insertEvents(batch) }
    }
}
