package com.example.workoutlog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String
)

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** LocalDate.toEpochDay() */
    val date: Long,
    val note: String = ""
)

@Entity(
    tableName = "sets",
    foreignKeys = [
        ForeignKey(
            entity = Workout::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workoutId"), Index("exerciseId")]
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val weight: Double,
    val reps: Int
)

@androidx.room.Dao
interface WorkoutDao {
    @Query("SELECT * FROM exercises ORDER BY id")
    fun observeExercises(): Flow<List<Exercise>>

    @Query("SELECT * FROM workouts ORDER BY date DESC, id DESC")
    fun observeWorkouts(): Flow<List<Workout>>

    @Query("SELECT * FROM sets ORDER BY id")
    fun observeSets(): Flow<List<WorkoutSet>>

    @Insert
    suspend fun insertExercise(exercise: Exercise): Long

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Insert
    suspend fun insertWorkout(workout: Workout): Long

    @Insert
    suspend fun insertSets(items: List<WorkoutSet>)

    @Query("DELETE FROM sets WHERE workoutId = :workoutId")
    suspend fun deleteSetsOfWorkout(workoutId: Long)

    @Query("DELETE FROM workouts WHERE id = :workoutId")
    suspend fun deleteWorkout(workoutId: Long)

    @Query("DELETE FROM sets WHERE exerciseId = :exerciseId")
    suspend fun deleteSetsOfExercise(exerciseId: Long)

    @Query("DELETE FROM exercises WHERE id = :exerciseId")
    suspend fun deleteExercise(exerciseId: Long)

    @Query("DELETE FROM workouts WHERE id NOT IN (SELECT DISTINCT workoutId FROM sets)")
    suspend fun deleteEmptyWorkouts()

    @Query("DELETE FROM sets")
    suspend fun deleteAllSets()

    @Query("DELETE FROM workouts")
    suspend fun deleteAllWorkouts()
}

@Database(
    entities = [Exercise::class, Workout::class, WorkoutSet::class],
    version = 1,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): WorkoutDao

    companion object {
        @Volatile
        private var instance: AppDb? = null

        private val seed = listOf(
            "Жим лёжа" to "Грудь",
            "Приседания" to "Ноги",
            "Становая тяга" to "Спина",
            "Подтягивания" to "Спина",
            "Жим стоя" to "Плечи",
            "Сгибание на бицепс" to "Руки"
        )

        fun get(context: Context): AppDb =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private fun build(context: Context): AppDb =
            Room.databaseBuilder(context, AppDb::class.java, "workoutlog.db")
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        seed.forEach { (name, group) ->
                            db.execSQL(
                                "INSERT INTO exercises (name, muscleGroup) VALUES (?, ?)",
                                arrayOf<Any>(name, group)
                            )
                        }
                    }
                })
                .build()
    }
}
