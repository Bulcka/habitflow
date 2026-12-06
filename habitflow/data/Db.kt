package com.example.habitflow.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val emoji: String,
    val colorIdx: Int
)

/** Отметка выполнения привычки в конкретный день (day = LocalDate.toEpochDay()). */
@Entity(tableName = "checkins", primaryKeys = ["habitId", "day"])
data class CheckIn(val habitId: Long, val day: Long)

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY id DESC")
    fun habits(): Flow<List<Habit>>

    @Query("SELECT * FROM checkins")
    fun checkIns(): Flow<List<CheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(h: Habit): Long

    @Delete
    suspend fun delete(h: Habit)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addCheck(c: CheckIn)

    @Query("DELETE FROM checkins WHERE habitId = :id AND day = :day")
    suspend fun removeCheck(id: Long, day: Long)

    @Query("DELETE FROM checkins WHERE habitId = :id")
    suspend fun clearChecks(id: Long)

    @Query("DELETE FROM checkins")
    suspend fun clearAllChecks()

    @Query("DELETE FROM habits")
    suspend fun clearAllHabits()
}

@Database(entities = [Habit::class, CheckIn::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): HabitDao

    companion object {
        @Volatile private var instance: AppDb? = null
        fun get(context: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDb::class.java, "habits.db")
                .build().also { instance = it }
        }
    }
}
