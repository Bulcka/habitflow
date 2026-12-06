package com.example.habitflow.ui

import androidx.compose.ui.graphics.Color
import com.example.habitflow.data.CheckIn

val habitColors = listOf(0xFF6C5CE7, 0xFF00B894, 0xFFFF7675, 0xFFFDCB6E, 0xFF0984E3, 0xFFE17055).map { Color(it) }
val emojis = listOf("💧", "📚", "🏃", "🧘", "💤", "🥗", "✍️", "🎸")

fun daysOf(checks: List<CheckIn>, habitId: Long): Set<Long> =
    checks.filter { it.habitId == habitId }.map { it.day }.toSet()

/** Текущая серия подряд идущих дней (если сегодня ещё не отмечено — считаем с вчера). */
fun streak(days: Set<Long>, today: Long): Int {
    var d = if (today in days) today else today - 1
    var n = 0
    while (d in days) { n++; d-- }
    return n
}

fun bestStreak(days: Set<Long>): Int {
    var best = 0
    var cur = 0
    var prev = Long.MIN_VALUE
    for (d in days.sorted()) {
        cur = if (d == prev + 1) cur + 1 else 1
        if (cur > best) best = cur
        prev = d
    }
    return best
}
