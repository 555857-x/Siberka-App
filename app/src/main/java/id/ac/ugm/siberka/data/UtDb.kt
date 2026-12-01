package id.ac.ugm.siberka.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "ut_session")
data class UtSessionEntity(
    @PrimaryKey val id: String,
    val respondentId: String,
    val iterationTag: String,
    val notes: String,
    val startedAt: Long,
    val endedAt: Long?,
    val status: String,
    val enabledBlocksRaw: String,
    val ageGroup: String,
    val personaKey: String,
    val personaLabel: String,
    val scamExperience: String,
    val susAnswersRaw: String,
    val susScore: Float?,
    val scaleEase: Int?,
    val scaleReadability: Int?,
    val scaleHelpfulness: Int?,
    val scaleTrust: Int?,
    val npsScore: Int?,
    val openFeedback: String,
)

@Entity(
    tableName = "ut_mission_run",
    indices = [Index("sessionId"), Index("missionId")],
)
data class UtMissionRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val missionId: String,
    val orderIndex: Int,
    val status: String,
    val simDecision: String,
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
    val screenPathRaw: String,
    val seqScore: Int?,
    val followUpQuestion: String,
    val followUpAnswer: String,
    val followUpAnswer2: String,
    val comprehensionCorrect: Boolean?,
    val sosChoice: String,
    val metaDetail: String,
)

@Entity(
    tableName = "ut_interaction_event",
    indices = [Index("sessionId"), Index("screenKey"), Index("missionId")],
)
data class UtInteractionEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val missionId: String?,
    val timestamp: Long,
    val screenKey: String,
    val eventType: String,
    val xNorm: Float,
    val yNorm: Float,
    val scrollDeltaY: Float,
    val scrollDepthPct: Float,
    val isMisclick: Boolean,
    val isRageClick: Boolean,
    val targetTag: String?,
    val detail: String?,
)

@Dao
interface UtDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: UtSessionEntity)

    @Query("SELECT * FROM ut_session ORDER BY startedAt DESC")
    fun observeSessions(): Flow<List<UtSessionEntity>>

    @Query("SELECT * FROM ut_session ORDER BY startedAt DESC")
    suspend fun getAllSessions(): List<UtSessionEntity>

    @Query("SELECT COUNT(*) FROM ut_session")
    suspend fun countSessions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMission(mission: UtMissionRunEntity): Long

    @Update
    suspend fun updateMission(mission: UtMissionRunEntity)

    @Query("SELECT * FROM ut_mission_run ORDER BY id ASC")
    fun observeAllMissions(): Flow<List<UtMissionRunEntity>>

    @Query("SELECT * FROM ut_mission_run ORDER BY id ASC")
    suspend fun getAllMissions(): List<UtMissionRunEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<UtInteractionEventEntity>)

    @Query("SELECT * FROM ut_interaction_event ORDER BY timestamp ASC")
    fun observeAllEvents(): Flow<List<UtInteractionEventEntity>>

    @Query("SELECT * FROM ut_interaction_event ORDER BY timestamp ASC")
    suspend fun getAllEvents(): List<UtInteractionEventEntity>
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ut_session` (
                `id` TEXT NOT NULL,
                `respondentId` TEXT NOT NULL,
                `iterationTag` TEXT NOT NULL,
                `notes` TEXT NOT NULL,
                `startedAt` INTEGER NOT NULL,
                `endedAt` INTEGER,
                `status` TEXT NOT NULL,
                `enabledBlocksRaw` TEXT NOT NULL,
                `ageGroup` TEXT NOT NULL,
                `personaKey` TEXT NOT NULL,
                `personaLabel` TEXT NOT NULL,
                `scamExperience` TEXT NOT NULL,
                `susAnswersRaw` TEXT NOT NULL,
                `susScore` REAL,
                `scaleEase` INTEGER,
                `scaleReadability` INTEGER,
                `scaleHelpfulness` INTEGER,
                `scaleTrust` INTEGER,
                `npsScore` INTEGER,
                `openFeedback` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ut_mission_run` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `sessionId` TEXT NOT NULL,
                `missionId` TEXT NOT NULL,
                `orderIndex` INTEGER NOT NULL,
                `status` TEXT NOT NULL,
                `simDecision` TEXT NOT NULL,
                `retryCount` INTEGER NOT NULL,
                `startedAt` INTEGER NOT NULL,
                `firstInteractionAt` INTEGER,
                `goalReachedAt` INTEGER,
                `completedAt` INTEGER,
                `totalTaps` INTEGER NOT NULL,
                `deadClickCount` INTEGER NOT NULL,
                `wrongNavCount` INTEGER NOT NULL,
                `rageClickCount` INTEGER NOT NULL,
                `scrollCount` INTEGER NOT NULL,
                `totalScrollDp` REAL NOT NULL,
                `scrollReversalCount` INTEGER NOT NULL,
                `maxScrollDepthPct` REAL NOT NULL,
                `backtrackCount` INTEGER NOT NULL,
                `screenPathRaw` TEXT NOT NULL,
                `seqScore` INTEGER,
                `followUpQuestion` TEXT NOT NULL,
                `followUpAnswer` TEXT NOT NULL,
                `followUpAnswer2` TEXT NOT NULL,
                `comprehensionCorrect` INTEGER,
                `sosChoice` TEXT NOT NULL,
                `metaDetail` TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ut_mission_run_sessionId` ON `ut_mission_run` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ut_mission_run_missionId` ON `ut_mission_run` (`missionId`)")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ut_interaction_event` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `sessionId` TEXT NOT NULL,
                `missionId` TEXT,
                `timestamp` INTEGER NOT NULL,
                `screenKey` TEXT NOT NULL,
                `eventType` TEXT NOT NULL,
                `xNorm` REAL NOT NULL,
                `yNorm` REAL NOT NULL,
                `scrollDeltaY` REAL NOT NULL,
                `scrollDepthPct` REAL NOT NULL,
                `isMisclick` INTEGER NOT NULL,
                `isRageClick` INTEGER NOT NULL,
                `targetTag` TEXT,
                `detail` TEXT
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ut_interaction_event_sessionId` ON `ut_interaction_event` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ut_interaction_event_screenKey` ON `ut_interaction_event` (`screenKey`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ut_interaction_event_missionId` ON `ut_interaction_event` (`missionId`)")
    }
}
