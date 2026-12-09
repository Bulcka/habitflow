package com.example.workoutlog.domain

import com.example.workoutlog.data.Workout
import com.example.workoutlog.data.WorkoutSet
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

enum class Metric { MAX_WEIGHT, VOLUME }

data class Point(val day: Long, val value: Double)

data class Draft(val exerciseId: Long, val weight: Double, val reps: Int)

private val weightRegex = Regex("""(\d+\.?\d*|\.\d+)""")
private val repsRegex = Regex("""\d{1,9}""")

/** Вес в кг: запятая или точка, диапазон (0; 1000]. */
fun parseWeight(text: String): Double? {
    val normalized = text.trim().replace(',', '.')
    if (!weightRegex.matches(normalized)) return null
    val value = normalized.toDoubleOrNull() ?: return null
    return if (value > 0.0 && value <= 1000.0) value else null
}

/** Повторения: целое от 1 до 100. */
fun parseReps(text: String): Int? {
    val normalized = text.trim()
    if (!repsRegex.matches(normalized)) return null
    val value = normalized.toIntOrNull() ?: return null
    return if (value in 1..100) value else null
}

/** Объём = сумма вес × повторения. */
fun volume(sets: List<WorkoutSet>): Double = sets.sumOf { it.weight * it.reps }

fun maxWeight(sets: List<WorkoutSet>): Double = sets.maxOfOrNull { it.weight } ?: 0.0

/** Расчётный одноповторный максимум по формуле Эпли: w × (1 + reps / 30). */
fun estimateOneRm(weight: Double, reps: Int): Double = weight * (1.0 + reps / 30.0)

/** Точки прогресса по упражнению: группировка по дате, сортировка по возрастанию даты. */
fun progress(
    workouts: List<Workout>,
    sets: List<WorkoutSet>,
    exerciseId: Long,
    metric: Metric
): List<Point> {
    val dayByWorkout = workouts.associate { it.id to it.date }
    return sets.asSequence()
        .filter { it.exerciseId == exerciseId }
        .mapNotNull { s -> dayByWorkout[s.workoutId]?.let { day -> day to s } }
        .groupBy({ it.first }, { it.second })
        .map { (day, daySets) ->
            val value = when (metric) {
                Metric.MAX_WEIGHT -> maxWeight(daySets)
                Metric.VOLUME -> volume(daySets)
            }
            Point(day, value)
        }
        .sortedBy { it.day }
}

/** Число тренировок за последние [days] дней, включая сегодняшний. */
fun workoutsInLastDays(workouts: List<Workout>, today: LocalDate, days: Int = 7): Int {
    val to = today.toEpochDay()
    val from = to - (days - 1)
    return workouts.count { it.date in from..to }
}

/** 100.0 → «100 кг», 82.5 → «82,5 кг». */
fun formatKg(value: Double): String {
    val text = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)
        .stripTrailingZeros().toPlainString().replace('.', ',')
    return "$text кг"
}

/** Склонение: plural(5, "подход", "подхода", "подходов") → «5 подходов». */
fun plural(n: Int, one: String, few: String, many: String): String {
    val mod100 = n % 100
    val mod10 = n % 10
    val word = when {
        mod100 in 11..14 -> many
        mod10 == 1 -> one
        mod10 in 2..4 -> few
        else -> many
    }
    return "$n $word"
}
