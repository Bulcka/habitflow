package com.example.workoutlog.data

import android.content.Context

/** Хранилище настроек. Тема: 0 — системная, 1 — светлая, 2 — тёмная. */
class Prefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("workoutlog_prefs", Context.MODE_PRIVATE)

    var themeMode: Int
        get() = sp.getInt(KEY_THEME, 0).coerceIn(0, 2)
        set(value) {
            sp.edit().putInt(KEY_THEME, value.coerceIn(0, 2)).apply()
        }

    private companion object {
        const val KEY_THEME = "theme_mode"
    }
}
