package com.example.workoutlog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.workoutlog.data.AppDb
import com.example.workoutlog.data.Exercise
import com.example.workoutlog.data.Prefs
import com.example.workoutlog.data.Workout
import com.example.workoutlog.data.WorkoutSet
import com.example.workoutlog.domain.Draft
import com.example.workoutlog.domain.parseReps
import com.example.workoutlog.domain.parseWeight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Все данные из БД одним объектом. */
data class DataState(
    val exercises: List<Exercise> = emptyList(),
    val workouts: List<Workout> = emptyList(),
    val sets: List<WorkoutSet> = emptyList()
)

/** Состояние формы «Новая тренировка». */
data class FormState(
    val exerciseId: Long? = null,
    val weight: String = "",
    val reps: String = "",
    val attempted: Boolean = false,
    val drafts: List<Draft> = emptyList(),
    val note: String = "",
    val saveError: String? = null,
    val saving: Boolean = false
)

class WorkoutVm(app: Application) : AndroidViewModel(app) {
    private val db = AppDb.get(app)
    private val dao = db.dao()
    private val prefs = Prefs(app)

    private val _messages = Channel<String>(Channel.BUFFERED)

    /** Сообщения об ошибках для Snackbar. */
    val messages: Flow<String> = _messages.receiveAsFlow()

    val data: StateFlow<DataState> = combine(
        dao.observeExercises(),
        dao.observeWorkouts(),
        dao.observeSets()
    ) { exercises, workouts, sets -> DataState(exercises, workouts, sets) }
        .catch { e -> reportError("Не удалось прочитать данные", e) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, DataState())

    private val _theme = MutableStateFlow(prefs.themeMode)
    val theme: StateFlow<Int> = _theme.asStateFlow()

    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form.asStateFlow()

    // ---------- Настройки ----------

    fun setTheme(mode: Int) {
        prefs.themeMode = mode
        _theme.value = prefs.themeMode
    }

    // ---------- Форма новой тренировки ----------

    fun resetForm() {
        _form.value = FormState()
    }

    fun selectExercise(id: Long) = _form.update { it.copy(exerciseId = id) }

    fun onWeightChange(text: String) = _form.update { it.copy(weight = text) }

    fun onRepsChange(text: String) = _form.update { it.copy(reps = text) }

    fun onNoteChange(text: String) = _form.update { it.copy(note = text) }

    fun addSet() {
        val form = _form.value
        val exercises = data.value.exercises
        val exerciseId = exercises.firstOrNull { it.id == form.exerciseId }?.id
            ?: exercises.firstOrNull()?.id
        val weight = parseWeight(form.weight)
        val reps = parseReps(form.reps)
        if (exerciseId == null || weight == null || reps == null) {
            _form.update { it.copy(attempted = true) }
            return
        }
        _form.update {
            it.copy(
                drafts = it.drafts + Draft(exerciseId, weight, reps),
                attempted = false,
                saveError = null
            )
        }
    }

    fun removeDraft(index: Int) = _form.update {
        if (index in it.drafts.indices) {
            it.copy(drafts = it.drafts.filterIndexed { i, _ -> i != index })
        } else it
    }

    fun save(onSaved: () -> Unit) {
        val form = _form.value
        if (form.saving) return
        if (form.drafts.isEmpty()) {
            _form.update { it.copy(saveError = "Добавьте хотя бы один подход") }
            return
        }
        _form.update { it.copy(saving = true, saveError = null) }
        viewModelScope.launch {
            val ok = safe("Не удалось сохранить тренировку") {
                db.withTransaction {
                    val workoutId = dao.insertWorkout(
                        Workout(date = LocalDate.now().toEpochDay(), note = form.note.trim())
                    )
                    dao.insertSets(
                        form.drafts.map {
                            WorkoutSet(
                                workoutId = workoutId,
                                exerciseId = it.exerciseId,
                                weight = it.weight,
                                reps = it.reps
                            )
                        }
                    )
                }
            }
            _form.update { it.copy(saving = false) }
            if (ok) {
                _form.value = FormState()
                onSaved()
            }
        }
    }

    // ---------- Тренировки ----------

    fun deleteWorkout(id: Long) {
        viewModelScope.launch {
            safe("Не удалось удалить тренировку") {
                db.withTransaction {
                    dao.deleteSetsOfWorkout(id)
                    dao.deleteWorkout(id)
                }
            }
        }
    }

    fun deleteAllWorkouts() {
        viewModelScope.launch {
            safe("Не удалось удалить тренировки") {
                db.withTransaction {
                    dao.deleteAllSets()
                    dao.deleteAllWorkouts()
                }
            }
        }
    }

    // ---------- Упражнения ----------

    fun saveExercise(id: Long?, name: String, group: String) {
        val cleanName = name.trim()
        val cleanGroup = group.trim().ifEmpty { "Другое" }
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            safe("Не удалось сохранить упражнение") {
                if (id == null) {
                    dao.insertExercise(Exercise(name = cleanName, muscleGroup = cleanGroup))
                } else {
                    dao.updateExercise(Exercise(id = id, name = cleanName, muscleGroup = cleanGroup))
                }
            }
        }
    }

    fun deleteExercise(id: Long) {
        viewModelScope.launch {
            safe("Не удалось удалить упражнение") {
                db.withTransaction {
                    dao.deleteSetsOfExercise(id)
                    dao.deleteExercise(id)
                    dao.deleteEmptyWorkouts()
                }
            }
        }
    }

    // ---------- Ошибки ----------

    private fun reportError(prefix: String, e: Throwable) {
        val reason = e.localizedMessage ?: e.javaClass.simpleName
        _messages.trySend("$prefix: $reason")
    }

    private suspend fun safe(errorText: String, block: suspend () -> Unit): Boolean =
        try {
            block()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(errorText, e)
            false
        }
}
