package com.example.habitflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainVm(app: Application) : AndroidViewModel(app) {
    private val dao = AppDb.get(app).dao()
    private val prefs = Prefs(app)

    val habits: StateFlow<List<Habit>> =
        dao.habits().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val checks: StateFlow<List<CheckIn>> =
        dao.checkIns().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val dark = MutableStateFlow(prefs.dark)
    val reminders = MutableStateFlow(prefs.reminders)
    val loggedIn = MutableStateFlow(prefs.loggedIn)
    val name = MutableStateFlow(prefs.name)
    val email = MutableStateFlow(prefs.email)

    val onboarded: Boolean get() = prefs.onboarded
    fun finishOnboarding() { prefs.onboarded = true }

    // ---------- аккаунт ----------
    fun register(n: String, e: String, p: String) {
        prefs.name = n; prefs.email = e; prefs.password = p; prefs.loggedIn = true
        name.value = n; email.value = e; loggedIn.value = true
    }

    /** Возвращает текст ошибки или null при успехе. */
    fun login(e: String, p: String): String? {
        if (prefs.email.isEmpty()) return "Аккаунт не найден. Сначала зарегистрируйтесь"
        if (!prefs.email.equals(e, ignoreCase = true) || prefs.password != p) return "Неверный email или пароль"
        prefs.loggedIn = true; loggedIn.value = true
        return null
    }

    fun logout() { prefs.loggedIn = false; loggedIn.value = false }

    // ---------- настройки ----------
    fun setDark(v: Boolean) { prefs.dark = v; dark.value = v }
    fun setReminders(v: Boolean) { prefs.reminders = v; reminders.value = v }

    // ---------- привычки ----------
    fun save(h: Habit) { viewModelScope.launch { dao.upsert(h) } }

    fun delete(h: Habit) {
        viewModelScope.launch { dao.clearChecks(h.id); dao.delete(h) }
    }

    fun toggle(habitId: Long, day: Long, done: Boolean) {
        viewModelScope.launch {
            if (done) dao.removeCheck(habitId, day) else dao.addCheck(CheckIn(habitId, day))
        }
    }

    fun seed() {
        viewModelScope.launch {
            dao.upsert(Habit(title = "Пить воду", description = "8 стаканов в день", emoji = emojis[0], colorIdx = 4))
            dao.upsert(Habit(title = "Читать 20 минут", description = "Любая книга", emoji = emojis[1], colorIdx = 0))
            dao.upsert(Habit(title = "Утренняя зарядка", description = "10 минут после подъёма", emoji = emojis[2], colorIdx = 1))
        }
    }

    fun clearAll() {
        viewModelScope.launch { dao.clearAllChecks(); dao.clearAllHabits() }
    }
}
