package com.digitaltrade.timecraft.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "",
    val email: String = "",
    val age: Int? = null,
    val gender: String = "",
    val heightCm: Float? = null,
    val weightKg: Float? = null,
    val photoUri: String? = null,
    val stepGoal: Int = 8000,
    val activeMinutesGoal: Int = 30,
    val weightUnit: String = "kg",
    val distanceUnit: String = "km",
    val remindersEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_sessions", indices = [Index("startedAt")])
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val activityType: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val durationSeconds: Long = 0,
    val caloriesKcal: Double? = null,
    val steps: Long? = null,
    val distanceMeters: Double? = null,
    val averageHeartRate: Double? = null,
    val source: String = "manual"
)

@Entity(tableName = "exercise_sets", indices = [Index("sessionId")])
data class ExerciseSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int = 0
)

@Entity(tableName = "calendar_items", indices = [Index("scheduledAt")])
data class CalendarItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val detail: String = "",
    val scheduledAt: Long,
    val kind: String = "task",
    val completed: Boolean = false,
    val linkedWorkoutType: String? = null,
    val linkedPlaylistId: String? = null
)

@Entity(tableName = "music_playlists")
data class MusicPlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val source: String = "local",
    val remoteUri: String? = null,
    val linkedExerciseType: String? = null
)

@Entity(tableName = "watch_face_preferences")
data class WatchFacePreferenceEntity(
    @PrimaryKey val id: Int = 1,
    val faceId: String = "retro-pixel",
    val accentHex: String = "#D9F45A",
    val dataWidgets: String = "time,date,steps,heart,battery",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface TimeCraftDao {
    @Query("SELECT * FROM profiles WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    fun observeWorkouts(): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWorkout(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveExerciseSets(sets: List<ExerciseSetEntity>)

    @Query("SELECT * FROM exercise_sets WHERE sessionId = :sessionId ORDER BY setNumber")
    fun observeSets(sessionId: String): Flow<List<ExerciseSetEntity>>

    @Query("SELECT * FROM calendar_items ORDER BY scheduledAt")
    fun observeCalendar(): Flow<List<CalendarItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCalendarItem(item: CalendarItemEntity)

    @Query("DELETE FROM calendar_items WHERE id = :id")
    suspend fun deleteCalendarItem(id: String)

    @Query("SELECT * FROM music_playlists ORDER BY name")
    fun observePlaylists(): Flow<List<MusicPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlaylist(playlist: MusicPlaylistEntity)

    @Query("SELECT * FROM watch_face_preferences WHERE id = 1 LIMIT 1")
    fun observeFacePreferences(): Flow<WatchFacePreferenceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFacePreferences(preferences: WatchFacePreferenceEntity)

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAllWorkouts()

    @Query("DELETE FROM exercise_sets")
    suspend fun deleteAllExerciseSets()

    @Query("DELETE FROM calendar_items")
    suspend fun deleteAllCalendarItems()

    @Query("DELETE FROM music_playlists")
    suspend fun deleteAllPlaylists()

    @Query("DELETE FROM profiles")
    suspend fun deleteAllProfiles()
}

@Database(
    entities = [
        ProfileEntity::class,
        WorkoutSessionEntity::class,
        ExerciseSetEntity::class,
        CalendarItemEntity::class,
        MusicPlaylistEntity::class,
        WatchFacePreferenceEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class TimeCraftDatabase : RoomDatabase() {
    abstract fun dao(): TimeCraftDao

    companion object {
        @Volatile private var INSTANCE: TimeCraftDatabase? = null

        fun get(context: android.content.Context): TimeCraftDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    TimeCraftDatabase::class.java,
                    "timecraft.db"
                ).build().also { INSTANCE = it }
            }
    }
}
