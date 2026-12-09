@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.workoutlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.workoutlog.data.Exercise
import com.example.workoutlog.domain.Metric
import com.example.workoutlog.domain.Point
import com.example.workoutlog.domain.estimateOneRm
import com.example.workoutlog.domain.formatKg
import com.example.workoutlog.domain.maxWeight
import com.example.workoutlog.domain.parseReps
import com.example.workoutlog.domain.parseWeight
import com.example.workoutlog.domain.plural
import com.example.workoutlog.domain.progress
import com.example.workoutlog.domain.volume
import com.example.workoutlog.domain.workoutsInLastDays
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.m3.style.m3ChartStyle
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.core.axis.AxisItemPlacer
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ---------------------------------------------------------------------------
// Общие элементы
// ---------------------------------------------------------------------------

private val ruLocale: Locale = Locale.forLanguageTag("ru")
private val fullDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)
private val shortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM", ruLocale)

fun formatDay(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(fullDateFormat)

private fun formatShortDay(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(shortDateFormat)

@Composable
fun ScreenScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomInset: Boolean = false,
    fab: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = fab,
        contentWindowInsets = if (bottomInset) WindowInsets.navigationBars else WindowInsets(0, 0, 0, 0),
        content = content
    )
}

@Composable
fun EmptyState(
    modifier: Modifier,
    title: String,
    text: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun StatBlock(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryCard(content: @Composable RowScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

// ---------------------------------------------------------------------------
// 1. Дневник
// ---------------------------------------------------------------------------

@Composable
fun JournalScreen(data: DataState, onNew: () -> Unit, onOpen: (Long) -> Unit) {
    val setsByWorkout = remember(data.sets) { data.sets.groupBy { it.workoutId } }
    ScreenScaffold(
        title = "Дневник",
        fab = {
            if (data.workouts.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onNew,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Тренировка") }
                )
            }
        }
    ) { pad ->
        if (data.workouts.isEmpty()) {
            EmptyState(
                modifier = Modifier.padding(pad),
                title = "Пока нет тренировок",
                text = "Запишите первую тренировку, и она появится здесь.",
                actionLabel = "Тренировка",
                onAction = onNew
            )
        } else {
            val last7 = workoutsInLastDays(data.workouts, LocalDate.now())
            LazyColumn(
                modifier = Modifier
                    .padding(pad)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SummaryCard {
                        StatBlock("$last7", "за 7 дней", Modifier.weight(1f))
                        StatBlock("${data.workouts.size}", "всего тренировок", Modifier.weight(1f))
                        StatBlock("${data.sets.size}", "всего подходов", Modifier.weight(1f))
                    }
                }
                items(data.workouts, key = { it.id }) { workout ->
                    val ws = setsByWorkout[workout.id].orEmpty()
                    val exerciseCount = ws.map { it.exerciseId }.distinct().size
                    Card(onClick = { onOpen(workout.id) }, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    formatDay(workout.date),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    plural(exerciseCount, "упражнение", "упражнения", "упражнений") +
                                        " · " + plural(ws.size, "подход", "подхода", "подходов"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (workout.note.isNotBlank()) {
                                    Text(
                                        workout.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    formatKg(volume(ws)),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "объём",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Новая тренировка
// ---------------------------------------------------------------------------

@Composable
fun NewWorkoutScreen(vm: WorkoutVm, data: DataState, onBack: () -> Unit) {
    val form by vm.form.collectAsState()
    val exercises = data.exercises
    val byId = remember(exercises) { exercises.associateBy { it.id } }
    val selectedId = exercises.firstOrNull { it.id == form.exerciseId }?.id
        ?: exercises.firstOrNull()?.id

    val weightError = if ((form.weight.isNotEmpty() || form.attempted) && parseWeight(form.weight) == null) {
        "Вес от 0 до 1000 кг"
    } else null
    val repsError = if ((form.reps.isNotEmpty() || form.attempted) && parseReps(form.reps) == null) {
        "Целое число от 1 до 100"
    } else null

    ScreenScaffold(title = "Новая тренировка", onBack = onBack, bottomInset = true) { pad ->
        LazyColumn(
            modifier = Modifier
                .padding(pad)
                .consumeWindowInsets(pad)
                .imePadding()
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Упражнение", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                if (exercises.isEmpty()) {
                    Text(
                        "Список упражнений пуст. Сначала добавьте упражнение на вкладке «Упражнения».",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exercises.forEach { ex ->
                            FilterChip(
                                selected = ex.id == selectedId,
                                onClick = { vm.selectExercise(ex.id) },
                                label = { Text(ex.name) }
                            )
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    OutlinedTextField(
                        value = form.weight,
                        onValueChange = vm::onWeightChange,
                        label = { Text("Вес, кг") },
                        singleLine = true,
                        isError = weightError != null,
                        supportingText = { if (weightError != null) Text(weightError) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = form.reps,
                        onValueChange = vm::onRepsChange,
                        label = { Text("Повторения") },
                        singleLine = true,
                        isError = repsError != null,
                        supportingText = { if (repsError != null) Text(repsError) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Button(
                    onClick = vm::addSet,
                    enabled = exercises.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Добавить подход")
                }
            }
            item {
                Text(
                    if (form.drafts.isEmpty()) "Подходы пока не добавлены"
                    else "Добавлено: " + plural(form.drafts.size, "подход", "подхода", "подходов"),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            itemsIndexed(form.drafts) { index, draft ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                byId[draft.exerciseId]?.name ?: "Упражнение",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "${formatKg(draft.weight)} × ${draft.reps}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { vm.removeDraft(index) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить подход")
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = form.note,
                    onValueChange = vm::onNoteChange,
                    label = { Text("Заметка") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                val error = form.saveError
                if (error != null) {
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = { vm.save(onBack) },
                    enabled = !form.saving,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Сохранить тренировку") }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Детали тренировки
// ---------------------------------------------------------------------------

@Composable
fun DetailScreen(data: DataState, workoutId: Long, onBack: () -> Unit, onDelete: () -> Unit) {
    val workout = data.workouts.firstOrNull { it.id == workoutId }
    val sets = remember(data.sets, workoutId) { data.sets.filter { it.workoutId == workoutId } }
    val byId = remember(data.exercises) { data.exercises.associateBy { it.id } }
    var confirm by rememberSaveable { mutableStateOf(false) }

    ScreenScaffold(
        title = "Тренировка",
        onBack = onBack,
        bottomInset = true,
        actions = {
            if (workout != null) {
                IconButton(onClick = { confirm = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить тренировку")
                }
            }
        }
    ) { pad ->
        if (workout == null) {
            Box(
                Modifier
                    .padding(pad)
                    .fillMaxSize()
            )
        } else {
            val grouped = remember(sets) { sets.groupBy { it.exerciseId }.entries.toList() }
            LazyColumn(
                modifier = Modifier
                    .padding(pad)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        formatDay(workout.date),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (workout.note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            workout.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    SummaryCard {
                        StatBlock("${grouped.size}", "упражнений", Modifier.weight(1f))
                        StatBlock("${sets.size}", "подходов", Modifier.weight(1f))
                        StatBlock(formatKg(volume(sets)), "объём", Modifier.weight(1f))
                    }
                }
                items(grouped, key = { it.key }) { entry ->
                    val exercise = byId[entry.key]
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                exercise?.name ?: "Упражнение",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (exercise != null) {
                                Text(
                                    exercise.muscleGroup,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            entry.value.forEachIndexed { i, s ->
                                Text(
                                    "${i + 1}. ${formatKg(s.weight)} × ${s.reps}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Объём: ${formatKg(volume(entry.value))}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirm) {
        ConfirmDialog(
            title = "Удалить тренировку?",
            text = "Тренировка и все её подходы будут удалены без возможности восстановления.",
            confirmLabel = "Удалить",
            onConfirm = {
                confirm = false
                onDelete()
            },
            onDismiss = { confirm = false }
        )
    }
}

// ---------------------------------------------------------------------------
// 4. Прогресс
// ---------------------------------------------------------------------------

private fun Metric.label(): String = when (this) {
    Metric.MAX_WEIGHT -> "Максимальный вес"
    Metric.VOLUME -> "Объём"
}

@Composable
private fun InfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ProgressScreen(data: DataState) {
    var exerciseId by rememberSaveable { mutableStateOf<Long?>(null) }
    var metricIndex by rememberSaveable { mutableIntStateOf(0) }

    ScreenScaffold(title = "Прогресс") { pad ->
        val selected = data.exercises.firstOrNull { it.id == exerciseId } ?: data.exercises.firstOrNull()
        if (selected == null || data.sets.isEmpty()) {
            EmptyState(
                modifier = Modifier.padding(pad),
                title = "Пока нет данных",
                text = "Запишите первую тренировку, и здесь появится график вашего прогресса."
            )
        } else {
            val metric = Metric.values()[metricIndex.coerceIn(0, Metric.values().size - 1)]
            val exerciseSets = remember(data.sets, selected.id) {
                data.sets.filter { it.exerciseId == selected.id }
            }
            val points = remember(data.workouts, data.sets, selected.id, metric) {
                progress(data.workouts, data.sets, selected.id, metric)
            }
            val workoutCount = exerciseSets.map { it.workoutId }.distinct().size
            val oneRm = exerciseSets.maxOfOrNull { estimateOneRm(it.weight, it.reps) } ?: 0.0

            Column(
                modifier = Modifier
                    .padding(pad)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Упражнение", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    data.exercises.forEach { ex ->
                        FilterChip(
                            selected = ex.id == selected.id,
                            onClick = { exerciseId = ex.id },
                            label = { Text(ex.name) }
                        )
                    }
                }
                Text("Показатель", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Metric.values().forEach { m ->
                        FilterChip(
                            selected = m == metric,
                            onClick = { metricIndex = m.ordinal },
                            label = { Text(m.label()) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoCard("Рекорд", formatKg(maxWeight(exerciseSets)), Modifier.weight(1f))
                    InfoCard("Тренировок", "$workoutCount", Modifier.weight(1f))
                    InfoCard("Общий объём", formatKg(volume(exerciseSets)), Modifier.weight(1f))
                }
                if (oneRm > 0.0) {
                    Text(
                        "Расчётный 1ПМ (формула Эпли): ${formatKg(oneRm)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "${selected.name}: ${metric.label().lowercase()}, кг",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(12.dp))
                        if (points.size < 2) {
                            Text(
                                "Для построения графика нужно минимум две тренировки с этим упражнением. " +
                                    "Сейчас записано: $workoutCount.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            ProgressChart(
                                points = points,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressChart(points: List<Point>, modifier: Modifier = Modifier) {
    val producer = remember(points) {
        ChartEntryModelProducer(
            points.mapIndexed { index, p -> entryOf(index.toFloat(), p.value.toFloat()) }
        )
    }
    val dateFormatter = remember(points) {
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            points.getOrNull(value.toInt())?.let { formatShortDay(it.day) } ?: ""
        }
    }
    val step = maxOf(1, points.size / 5)
    ProvideChartStyle(m3ChartStyle()) {
        Chart(
            chart = lineChart(),
            chartModelProducer = producer,
            startAxis = rememberStartAxis(),
            bottomAxis = rememberBottomAxis(
                valueFormatter = dateFormatter,
                itemPlacer = remember(step) { AxisItemPlacer.Horizontal.default(spacing = step) }
            ),
            modifier = modifier
        )
    }
}

// ---------------------------------------------------------------------------
// 5. Упражнения
// ---------------------------------------------------------------------------

@Composable
fun ExercisesScreen(data: DataState, vm: WorkoutVm) {
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Exercise?>(null) }
    var deleting by remember { mutableStateOf<Exercise?>(null) }

    ScreenScaffold(
        title = "Упражнения",
        fab = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Упражнение") }
            )
        }
    ) { pad ->
        if (data.exercises.isEmpty()) {
            EmptyState(
                modifier = Modifier.padding(pad),
                title = "Список пуст",
                text = "Добавьте упражнения, которые вы выполняете.",
                actionLabel = "Добавить упражнение",
                onAction = { adding = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(pad)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(data.exercises, key = { it.id }) { ex ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ex.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    ex.muscleGroup,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { editing = ex }) {
                                Icon(Icons.Default.Edit, contentDescription = "Изменить")
                            }
                            IconButton(onClick = { deleting = ex }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                    }
                }
            }
        }
    }

    if (adding) {
        ExerciseDialog(
            initial = null,
            onDismiss = { adding = false },
            onSave = { name, group ->
                vm.saveExercise(null, name, group)
                adding = false
            }
        )
    }
    editing?.let { ex ->
        ExerciseDialog(
            initial = ex,
            onDismiss = { editing = null },
            onSave = { name, group ->
                vm.saveExercise(ex.id, name, group)
                editing = null
            }
        )
    }
    deleting?.let { ex ->
        val setCount = data.sets.count { it.exerciseId == ex.id }
        ConfirmDialog(
            title = "Удалить «${ex.name}»?",
            text = if (setCount > 0) {
                "Вместе с упражнением будут удалены все его подходы (" + setCount +
                    "). Тренировки, в которых не останется подходов, тоже будут удалены."
            } else {
                "Упражнение будет удалено из списка."
            },
            confirmLabel = "Удалить",
            onConfirm = {
                vm.deleteExercise(ex.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun ExerciseDialog(
    initial: Exercise?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var group by remember(initial) { mutableStateOf(initial?.muscleGroup ?: "") }
    var attempted by remember(initial) { mutableStateOf(false) }
    val nameError = attempted && name.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новое упражнение" else "Изменить упражнение") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Название") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = { if (nameError) Text("Введите название") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = group,
                    onValueChange = { group = it.take(30) },
                    label = { Text("Группа мышц") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) attempted = true else onSave(name, group)
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

// ---------------------------------------------------------------------------
// 6. Настройки
// ---------------------------------------------------------------------------

@Composable
fun SettingsScreen(
    theme: Int,
    workoutsCount: Int,
    onTheme: (Int) -> Unit,
    onDeleteAll: () -> Unit
) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    val options = listOf(0 to "Системная", 1 to "Светлая", 2 to "Тёмная")

    ScreenScaffold(title = "Настройки") { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Тема оформления", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column {
                    options.forEach { (mode, label) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = theme == mode,
                                    onClick = { onTheme(mode) },
                                    role = Role.RadioButton
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = theme == mode, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            Text("Данные", style = MaterialTheme.typography.titleMedium)
            Text(
                "Тренировок в дневнике: $workoutsCount",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { confirm = true },
                enabled = workoutsCount > 0,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Удалить все тренировки") }

            Text(
                "Дневник тренировок · версия 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (confirm) {
        ConfirmDialog(
            title = "Удалить все тренировки?",
            text = "Все тренировки и подходы будут удалены без возможности восстановления. " +
                "Список упражнений сохранится.",
            confirmLabel = "Удалить всё",
            onConfirm = {
                confirm = false
                onDeleteAll()
            },
            onDismiss = { confirm = false }
        )
    }
}
