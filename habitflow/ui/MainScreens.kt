package com.example.habitflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.data.Habit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun EmptyState(emoji: String, title: String, text: String, content: @Composable () -> Unit = {}) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun EmojiBadge(emoji: String, color: Color, size: Int = 48) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) { Text(emoji, fontSize = (size / 2).sp) }
}

// ---------- 5. Home ----------
@Composable
fun HomeScreen(vm: MainVm, onOpen: (Long) -> Unit, onAdd: () -> Unit) {
    val habits by vm.habits.collectAsState()
    val checks by vm.checks.collectAsState()
    val name by vm.name.collectAsState()
    val today = LocalDate.now().toEpochDay()
    val doneToday = habits.count { h -> checks.any { it.habitId == h.id && it.day == today } }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("Привет, ${name.ifBlank { "друг" }}!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        if (habits.isEmpty()) {
            EmptyState("🌱", "Пока нет привычек", "Добавьте первую привычку или загрузите примеры") {
                Button(onClick = onAdd) { Text("Добавить привычку") }
                TextButton(onClick = { vm.seed() }) { Text("Добавить примеры") }
            }
        } else {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Сегодня выполнено $doneToday из ${habits.size}", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { doneToday.toFloat() / habits.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 88.dp)) {
                items(habits, key = { it.id }) { h ->
                    val days = daysOf(checks, h.id)
                    val done = today in days
                    val color = habitColors[h.colorIdx.coerceIn(0, habitColors.lastIndex)]
                    Card(Modifier.fillMaxWidth().clickable { onOpen(h.id) }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            EmojiBadge(h.emoji, color)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(h.title, fontWeight = FontWeight.SemiBold)
                                Text("🔥 ${streak(days, today)} дн. подряд", fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilledIconToggleButton(
                                checked = done,
                                onCheckedChange = { vm.toggle(h.id, today, done) }
                            ) { Icon(Icons.Filled.Check, contentDescription = "Отметить") }
                        }
                    }
                }
            }
        }
    }
}

// ---------- 6. Add / Edit ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(vm: MainVm, id: Long, onBack: () -> Unit, onDeleted: () -> Unit) {
    val habits by vm.habits.collectAsState()
    val existing = habits.find { it.id == id }
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var desc by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var emoji by remember(existing?.id) { mutableStateOf(existing?.emoji ?: emojis[0]) }
    var colorIdx by remember(existing?.id) { mutableStateOf(existing?.colorIdx ?: 0) }
    var titleErr by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "Новая привычка" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Field(title, { title = it; titleErr = null }, "Название", titleErr)
            OutlinedTextField(
                value = desc, onValueChange = { desc = it },
                label = { Text("Описание (необязательно)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Text("Значок", fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(emojis) { e ->
                    Box(
                        Modifier.size(52.dp).clip(CircleShape)
                            .background(if (e == emoji) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { emoji = e },
                        contentAlignment = Alignment.Center
                    ) { Text(e, fontSize = 26.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Цвет", fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(habitColors.indices.toList()) { i ->
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(habitColors[i]).clickable { colorIdx = i },
                        contentAlignment = Alignment.Center
                    ) { if (i == colorIdx) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White) }
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (title.isBlank()) titleErr = "Введите название привычки"
                    else {
                        vm.save(Habit(id = existing?.id ?: 0, title = title.trim(), description = desc.trim(),
                            emoji = emoji, colorIdx = colorIdx))
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Сохранить") }
            if (existing != null) {
                OutlinedButton(
                    onClick = { vm.delete(existing); onDeleted() },
                    modifier = Modifier.fillMaxWidth()
                ) { Icon(Icons.Filled.Delete, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Удалить привычку") }
            }
        }
    }
}

// ---------- 7. Detail ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(vm: MainVm, id: Long, onBack: () -> Unit, onEdit: (Long) -> Unit) {
    val habits by vm.habits.collectAsState()
    val checks by vm.checks.collectAsState()
    val habit = habits.find { it.id == id }
    val today = LocalDate.now().toEpochDay()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(habit?.title ?: "Привычка") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад") }
                },
                actions = {
                    if (habit != null) IconButton(onClick = { onEdit(habit.id) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Изменить")
                    }
                }
            )
        }
    ) { pad ->
        if (habit == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) { Text("Привычка не найдена") }
        } else {
            val days = daysOf(checks, habit.id)
            val color = habitColors[habit.colorIdx.coerceIn(0, habitColors.lastIndex)]
            Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                EmojiBadge(habit.emoji, color, 88)
                if (habit.description.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(habit.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("${streak(days, today)}", "текущая серия", Modifier.weight(1f))
                    StatCard("${bestStreak(days)}", "лучшая серия", Modifier.weight(1f))
                    StatCard("${days.size}", "всего дней", Modifier.weight(1f))
                }
                Spacer(Modifier.height(20.dp))
                Text("Последние 14 дней (нажмите, чтобы изменить)", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                (13 downTo 0).map { today - it }.chunked(7).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        row.forEach { d ->
                            val done = d in days
                            Box(
                                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (done) color else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { vm.toggle(habit.id, d, done) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${LocalDate.ofEpochDay(d).dayOfMonth}",
                                    color = if (done) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                val doneToday = today in days
                Button(onClick = { vm.toggle(habit.id, today, doneToday) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (doneToday) "Снять отметку за сегодня" else "Отметить выполненным")
                }
            }
        }
    }
}

// ---------- 8. Stats ----------
@Composable
fun StatsScreen(vm: MainVm) {
    val habits by vm.habits.collectAsState()
    val checks by vm.checks.collectAsState()
    val today = LocalDate.now().toEpochDay()
    val week = (6 downTo 0).map { today - it }
    val counts = week.map { d -> checks.count { it.day == d } }
    val total = counts.sum()
    val percent = if (habits.isEmpty()) 0 else total * 100 / (habits.size * 7)
    val maxBar = maxOf(1, habits.size)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Статистика", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        if (habits.isEmpty()) {
            EmptyState("📊", "Пока нет данных", "Добавьте привычки и отмечайте их, чтобы увидеть статистику")
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("${habits.size}", "привычек", Modifier.weight(1f))
                StatCard("$total", "отметок за неделю", Modifier.weight(1f))
                StatCard("$percent%", "выполнение", Modifier.weight(1f))
            }
            Spacer(Modifier.height(20.dp))
            Text("Последние 7 дней", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().height(180.dp).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    week.forEachIndexed { i, d ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Text("${counts[i]}", fontSize = 12.sp)
                            Box(
                                Modifier.width(24.dp)
                                    .height(maxOf(4f, 100f * counts[i] / maxBar).dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (counts[i] == 0) 0.25f else 1f))
                            )
                            Text(
                                LocalDate.ofEpochDay(d).dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale("ru")),
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Серии по привычкам", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            habits.forEach { h ->
                val days = daysOf(checks, h.id)
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(h.emoji, fontSize = 20.sp)
                    Text(h.title, Modifier.weight(1f).padding(horizontal = 8.dp))
                    Text("🔥 ${streak(days, today)}", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ---------- 9. Awards ----------
private data class Award(val emoji: String, val title: String, val text: String, val unlocked: Boolean)

@Composable
fun AwardsScreen(vm: MainVm) {
    val habits by vm.habits.collectAsState()
    val checks by vm.checks.collectAsState()
    val best = habits.maxOfOrNull { bestStreak(daysOf(checks, it.id)) } ?: 0
    val badges = listOf(
        Award("🌱", "Первый шаг", "Отметьте первую привычку", checks.isNotEmpty()),
        Award("📋", "Целеустремлённый", "Создайте 5 привычек", habits.size >= 5),
        Award("🔥", "Три дня подряд", "Серия 3 дня", best >= 3),
        Award("⚡", "Неделя силы", "Серия 7 дней", best >= 7),
        Award("🏆", "Месяц стойкости", "Серия 30 дней", best >= 30),
        Award("💯", "Полсотни отметок", "Сделайте 50 отметок", checks.size >= 50)
    )
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Награды", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Открыто ${badges.count { it.unlocked }} из ${badges.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(badges) { b ->
                Card(Modifier.fillMaxWidth().alpha(if (b.unlocked) 1f else 0.5f)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (b.unlocked) b.emoji else "🔒", fontSize = 32.sp)
                        Column(Modifier.padding(start = 14.dp)) {
                            Text(b.title, fontWeight = FontWeight.SemiBold)
                            Text(b.text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// ---------- 10. Profile ----------
@Composable
fun ProfileScreen(vm: MainVm, onSettings: () -> Unit, onLogout: () -> Unit) {
    val name by vm.name.collectAsState()
    val email by vm.email.collectAsState()
    val habits by vm.habits.collectAsState()
    val checks by vm.checks.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(name.take(1).uppercase().ifEmpty { "?" }, fontSize = 40.sp, color = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(Modifier.height(12.dp))
        Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(email, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("${habits.size}", "привычек", Modifier.weight(1f))
            StatCard("${checks.size}", "всего отметок", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Settings, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Настройки")
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onLogout, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) { Text("Выйти из аккаунта") }
    }
}

// ---------- 11. Settings ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainVm, onBack: () -> Unit) {
    val dark by vm.dark.collectAsState()
    val reminders by vm.reminders.collectAsState()
    var confirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Тёмная тема", Modifier.weight(1f))
                Switch(checked = dark, onCheckedChange = { vm.setDark(it) })
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Ежедневные напоминания", Modifier.weight(1f))
                Switch(checked = reminders, onCheckedChange = { vm.setReminders(it) })
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Удалить все данные")
            }
            Spacer(Modifier.height(24.dp))
            Text("HabitFlow 1.0", color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Удалить все данные?") },
            text = { Text("Все привычки и отметки будут удалены без возможности восстановления.") },
            confirmButton = { TextButton(onClick = { vm.clearAll(); confirm = false }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Отмена") } }
        )
    }
}
