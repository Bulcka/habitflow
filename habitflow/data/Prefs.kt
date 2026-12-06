package com.example.habitflow.data

import android.content.Context

/** Настройки и локальный аккаунт пользователя (SharedPreferences). */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("habitflow", Context.MODE_PRIVATE)

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()
    var loggedIn: Boolean
        get() = sp.getBoolean("loggedIn", false)
        set(v) = sp.edit().putBoolean("loggedIn", v).apply()
    var dark: Boolean
        get() = sp.getBoolean("dark", false)
        set(v) = sp.edit().putBoolean("dark", v).apply()
    var reminders: Boolean
        get() = sp.getBoolean("reminders", true)
        set(v) = sp.edit().putBoolean("reminders", v).apply()
    var name: String
        get() = sp.getString("name", "") ?: ""
        set(v) = sp.edit().putString("name", v).apply()
    var email: String
        get() = sp.getString("email", "") ?: ""
        set(v) = sp.edit().putString("email", v).apply()
    var password: String
        get() = sp.getString("password", "") ?: ""
        set(v) = sp.edit().putString("password", v).apply()
}
