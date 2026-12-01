package id.ac.ugm.siberka.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sim_result")
data class SimResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scenario: String,
    val outcome: String,
    val timestamp: Long,
)

@Dao
interface SimResultDao {
    @Insert
    suspend fun insert(entity: SimResultEntity)

    @Query("SELECT * FROM sim_result ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<SimResultEntity>>
}

@Database(
    entities = [
        SimResultEntity::class,
        UtSessionEntity::class,
        UtMissionRunEntity::class,
        UtInteractionEventEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class SiberkaDatabase : RoomDatabase() {
    abstract fun simResultDao(): SimResultDao
    abstract fun utDao(): UtDao

    companion object {
        fun create(context: Context): SiberkaDatabase =
            Room.databaseBuilder(context, SiberkaDatabase::class.java, "siberka.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
