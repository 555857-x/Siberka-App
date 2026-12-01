package id.ac.ugm.siberka.data

import android.content.Context
import id.ac.ugm.siberka.domain.UtAnalyticsCalculator
import id.ac.ugm.siberka.domain.UtEventRecord
import id.ac.ugm.siberka.domain.UtEventType
import id.ac.ugm.siberka.domain.UtExportBuilder
import id.ac.ugm.siberka.domain.UtMissionRecord
import id.ac.ugm.siberka.domain.UtMissionStatus
import id.ac.ugm.siberka.domain.UtSessionRecord
import id.ac.ugm.siberka.domain.UtSessionStatus
import id.ac.ugm.siberka.domain.UtSimDecision
import id.ac.ugm.siberka.domain.UtTestConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UtRepository(
    private val context: Context,
    private val profileStore: ProfileStore,
    private val dao: UtDao,
) {
    val utConfig: Flow<UtTestConfig> = profileStore.utConfig

    val sessions: Flow<List<UtSessionRecord>> = dao.observeSessions().map { list -> list.map { it.toDomain() } }

    val missions: Flow<List<UtMissionRecord>> = dao.observeAllMissions().map { list -> list.map { it.toDomain() } }

    val events: Flow<List<UtEventRecord>> = dao.observeAllEvents().map { list -> list.map { it.toDomain() } }

    suspend fun saveUtConfig(config: UtTestConfig) = profileStore.saveUtConfig(config)

    suspend fun nextDefaultRespondentId(): String = "R${dao.countSessions() + 1}"

    suspend fun upsertSession(record: UtSessionRecord) = dao.upsertSession(record.toEntity())

    suspend fun insertMission(record: UtMissionRecord): Long = dao.insertMission(record.toEntity())

    suspend fun updateMission(record: UtMissionRecord) = dao.updateMission(record.toEntity())

    suspend fun insertEvents(records: List<UtEventRecord>) {
        if (records.isEmpty()) return
        dao.insertEvents(records.map { it.toEntity() })
    }

    /** Menulis file ekspor JSON lengkap ke direktori private/exports siap dibagikan lewat FileProvider. */
    suspend fun exportJsonFile(): File = withContext(Dispatchers.IO) {
        val sessions = dao.getAllSessions().map { it.toDomain() }
        val missions = dao.getAllMissions().map { it.toDomain() }
        val events = dao.getAllEvents().map { it.toDomain() }
        val now = System.currentTimeMillis()
        val json = UtExportBuilder.buildJson(now, sessions, missions, events)
        writeExportFile("siberka_ut_${timestampTag(now)}.json", json)
    }

    /** Menulis file ekspor CSV (Excel/Sheets) ke direktori private/exports. */
    suspend fun exportCsvFile(): File = withContext(Dispatchers.IO) {
        val sessions = dao.getAllSessions().map { it.toDomain() }
        val missions = dao.getAllMissions().map { it.toDomain() }
        val now = System.currentTimeMillis()
        val csv = UtExportBuilder.buildCsv(sessions, missions)
        writeExportFile("siberka_ut_${timestampTag(now)}.csv", csv)
    }

    private fun writeExportFile(fileName: String, content: String): File {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        // Juga simpan salinan di external app-specific files (Android/data/.../files/exports) agar mudah diambil via USB
        context.getExternalFilesDir("exports")?.let { extDir ->
            runCatching { File(extDir, fileName).writeText(content, Charsets.UTF_8) }
        }
        return file
    }

    private fun timestampTag(ms: Long): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(ms))
}

private fun UtSessionEntity.toDomain() = UtSessionRecord(
    id = id,
    respondentId = respondentId,
    iterationTag = iterationTag,
    notes = notes,
    startedAt = startedAt,
    endedAt = endedAt,
    status = runCatching { UtSessionStatus.valueOf(status) }.getOrDefault(UtSessionStatus.ABORTED),
    enabledBlocksRaw = enabledBlocksRaw,
    ageGroup = ageGroup,
    personaKey = personaKey,
    personaLabel = personaLabel,
    scamExperience = scamExperience,
    susAnswers = susAnswersRaw.split(",").mapNotNull { it.toIntOrNull() },
    susScore = susScore,
    scaleEase = scaleEase,
    scaleReadability = scaleReadability,
    scaleHelpfulness = scaleHelpfulness,
    scaleTrust = scaleTrust,
    npsScore = npsScore,
    openFeedback = openFeedback,
)

private fun UtSessionRecord.toEntity() = UtSessionEntity(
    id = id,
    respondentId = respondentId,
    iterationTag = iterationTag,
    notes = notes,
    startedAt = startedAt,
    endedAt = endedAt,
    status = status.name,
    enabledBlocksRaw = enabledBlocksRaw,
    ageGroup = ageGroup,
    personaKey = personaKey,
    personaLabel = personaLabel,
    scamExperience = scamExperience,
    susAnswersRaw = susAnswers.joinToString(","),
    susScore = susScore,
    scaleEase = scaleEase,
    scaleReadability = scaleReadability,
    scaleHelpfulness = scaleHelpfulness,
    scaleTrust = scaleTrust,
    npsScore = npsScore,
    openFeedback = openFeedback,
)

private fun UtMissionRunEntity.toDomain() = UtMissionRecord(
    id = id,
    sessionId = sessionId,
    missionId = missionId,
    orderIndex = orderIndex,
    status = runCatching { UtMissionStatus.valueOf(status) }.getOrDefault(UtMissionStatus.GIVE_UP),
    simDecision = runCatching { UtSimDecision.valueOf(simDecision) }.getOrDefault(UtSimDecision.NONE),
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
    screenPath = UtAnalyticsCalculator.decodePath(screenPathRaw),
    seqScore = seqScore,
    followUpQuestion = followUpQuestion,
    followUpAnswer = followUpAnswer,
    followUpAnswer2 = followUpAnswer2,
    comprehensionCorrect = comprehensionCorrect,
    sosChoice = sosChoice,
    metaDetail = metaDetail,
)

private fun UtMissionRecord.toEntity() = UtMissionRunEntity(
    id = id,
    sessionId = sessionId,
    missionId = missionId,
    orderIndex = orderIndex,
    status = status.name,
    simDecision = simDecision.name,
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
    screenPathRaw = UtAnalyticsCalculator.encodePath(screenPath),
    seqScore = seqScore,
    followUpQuestion = followUpQuestion,
    followUpAnswer = followUpAnswer,
    followUpAnswer2 = followUpAnswer2,
    comprehensionCorrect = comprehensionCorrect,
    sosChoice = sosChoice,
    metaDetail = metaDetail,
)

private fun UtInteractionEventEntity.toDomain() = UtEventRecord(
    id = id,
    sessionId = sessionId,
    missionId = missionId,
    timestamp = timestamp,
    screenKey = screenKey,
    eventType = runCatching { UtEventType.valueOf(eventType) }.getOrDefault(UtEventType.TAP),
    xNorm = xNorm,
    yNorm = yNorm,
    scrollDeltaY = scrollDeltaY,
    scrollDepthPct = scrollDepthPct,
    isMisclick = isMisclick,
    isRageClick = isRageClick,
    targetTag = targetTag,
    detail = detail,
)

private fun UtEventRecord.toEntity() = UtInteractionEventEntity(
    id = id,
    sessionId = sessionId,
    missionId = missionId,
    timestamp = timestamp,
    screenKey = screenKey,
    eventType = eventType.name,
    xNorm = xNorm,
    yNorm = yNorm,
    scrollDeltaY = scrollDeltaY,
    scrollDepthPct = scrollDepthPct,
    isMisclick = isMisclick,
    isRageClick = isRageClick,
    targetTag = targetTag,
    detail = detail,
)
