package com.pck.nex.ui.screen.day

import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import com.pck.nex.NeXApp
import com.pck.nex.R
import com.pck.nex.domain.model.Day
import com.pck.nex.domain.model.Task
import com.pck.nex.export.DayPdfExporter
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.NexBackgroundCanvas
import com.pck.nex.graphics.PatternType
import com.pck.nex.graphics.buildBackground
import com.pck.nex.notifications.TaskAlarmScheduler
import com.pck.nex.ui.UiColors
import com.pck.nex.ui.uiColorsForBase
import com.pck.nex.widget.WidgetRefresher
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.absoluteValue
import coil.size.Size as CoilSize

@Composable
fun DayScreen(
    initialDateIso: String,
    onOpenLibrary: () -> Unit,
    onOpenDay: (dateIso: String) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NeXApp
    val repo = app.dayRepo
    val scope = rememberCoroutineScope()

    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val snack = remember { SnackbarHostState() }

    var date by remember(initialDateIso) { mutableStateOf(LocalDate.parse(initialDateIso)) }
    var day by remember { mutableStateOf<Day?>(null) }

    val tasks by repo.tasks(date).collectAsState(initial = emptyList())

    // Local mutable list for drag-reorder (synced from DB when not dragging)
    val localTasks = remember { mutableStateListOf<Task>() }
    var isDragging by remember { mutableStateOf(false) }
    var draggingTaskId by remember { mutableStateOf<UUID?>(null) }

    LaunchedEffect(tasks) {
        if (!isDragging) {
            localTasks.clear()
            localTasks.addAll(tasks)
        }
    }

    LaunchedEffect(date) {
        day = repo.getOrCreate(date)
    }

    var today by remember { mutableStateOf(LocalDate.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalDateTime.now()
            val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
            val delayMs = java.time.Duration.between(now, nextMidnight).toMillis()
            delay(delayMs)
            today = LocalDate.now()
            WidgetRefresher.refreshTodayWidget(context)
        }
    }

    val isPast = date.isBefore(today)
    val isToday = date == today
    val isFuture = date.isAfter(today)
    val canMigrate = isPast && tasks.isNotEmpty()

    val dateLabel = date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))

    if (day == null) {
        val placeholder = NexBackground(seed = 0L, type = PatternType.DIAG_STRIPES, a = Color.Black, b = Color.Black)
        Box(Modifier.fillMaxSize()) { NexBackgroundCanvas(Modifier.fillMaxSize(), placeholder) }
        return
    }

    val resolvedDay = day!!

    val bg = if (isFuture) {
        NexBackground(seed = 0L, type = PatternType.DIAG_STRIPES, a = Color.Black, b = Color.Black)
    } else {
        buildBackground(seed = resolvedDay.backgroundSeed, forcedTypeId = resolvedDay.backgroundType)
    }

    val ui = if (isFuture) {
        UiColors(
            text = Color.White,
            outline = Color.White,
            panelFill = Color.White.copy(alpha = 0.14f),
            fieldFill = Color.White.copy(alpha = 0.18f),
            buttonFill = Color.White.copy(alpha = 0.22f),
            buttonText = Color.White
        )
    } else uiColorsForBase(bg.a, bg.b)

    var newTaskTitle by remember { mutableStateOf("") }
    var editingTaskId by remember { mutableStateOf<UUID?>(null) }
    val noRipple = remember { MutableInteractionSource() }

    val swipeThresholdPx = 80f
    var dragAccum by remember { mutableFloatStateOf(0f) }

    // Approximate item height for drag threshold (Surface + Spacer ≈ 82dp)
    val itemHeightPx = 82f * context.resources.displayMetrics.density

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(interactionSource = noRipple, indication = null) {
                focusManager.clearFocus()
                keyboard?.hide()
                editingTaskId = null
            }
    ) {
        NexBackgroundCanvas(modifier = Modifier.fillMaxSize(), background = bg)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .pointerInput(date) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                        onDragEnd = {
                            if (dragAccum > swipeThresholdPx) {
                                focusManager.clearFocus(); keyboard?.hide()
                                onOpenDay(LocalDate.now().toString())
                            } else if (dragAccum < -swipeThresholdPx) {
                                focusManager.clearFocus(); keyboard?.hide()
                                onOpenDay(date.plusDays(1).toString())
                            }
                            dragAccum = 0f
                        }
                    )
                }
        ) {
            // DATE CHIP
            Surface(
                color = ui.panelFill,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = dateLabel, style = MaterialTheme.typography.titleLarge, color = ui.text)

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clickable(enabled = isToday) {
                                val seed = System.currentTimeMillis()
                                val type = (seed % PatternType.entries.size).toInt()
                                scope.launch {
                                    repo.updateBackground(date, seed, type)
                                    day = day!!.copy(backgroundSeed = seed, backgroundType = type)
                                    WidgetRefresher.refreshTodayWidget(context)
                                }
                            }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(R.raw.refresh)
                                .decoderFactory(GifDecoder.Factory())
                                .size(CoilSize.ORIGINAL)
                                .build(),
                            contentDescription = "Refresh background",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val tasksToExport = localTasks.toList()
                        scope.launch {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    DayPdfExporter.export(context, date, tasksToExport)
                                }
                            }.onSuccess { path ->
                                snack.showSnackbar("PDF saved to $path")
                            }.onFailure { error ->
                                snack.showSnackbar(error.message ?: "Could not export PDF")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ui.buttonFill,
                        contentColor = ui.buttonText
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Export PDF")
                }

                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val text = localTasks.joinToString(". ") { it.title.trim().trimEnd('.') }
                        clipboard.setPrimaryClip(ClipData.newPlainText("Tasks", text))
                        scope.launch { snack.showSnackbar("All tasks copied") }
                    },
                    enabled = localTasks.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ui.buttonFill,
                        contentColor = ui.buttonText
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Copy all tasks")
                }
            }

            Spacer(Modifier.height(10.dp))

            // TASK LIST with drag-to-reorder
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items(localTasks, key = { it.id }) { task ->
                    val isDraggingThis = draggingTaskId == task.id
                    val scale by animateFloatAsState(
                        targetValue = if (isDraggingThis) 1.05f else 1.0f,
                        label = "dragScale"
                    )
                    val elevation by animateDpAsState(
                        targetValue = if (isDraggingThis) 14.dp else 0.dp,
                        label = "dragElevation"
                    )

                    Box(
                        modifier = Modifier
                            .zIndex(if (isDraggingThis) 1f else 0f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                shadowElevation = elevation.toPx()
                            }
                            .animateItem()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(task.id, isPast) {
                                    if (isPast) return@pointerInput
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        var longFired = false
                                        val longJob = scope.launch {
                                            delay(2000L)
                                            longFired = true
                                            isDragging = true
                                            draggingTaskId = task.id
                                        }

                                        var dragDeltaY = 0f
                                        var prevY = down.position.y

                                        do {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull() ?: break
                                            if (!change.pressed) break
                                            if (longFired) {
                                                change.consume()
                                                val dy = change.position.y - prevY
                                                prevY = change.position.y
                                                dragDeltaY += dy

                                                val threshold = itemHeightPx * 0.55f
                                                // Use indexOfFirst by ID — never returns -1 for stale references
                                                val currentIdx = localTasks.indexOfFirst { it.id == task.id }
                                                if (currentIdx == -1) break // safety guard

                                                if (dragDeltaY > threshold && currentIdx < localTasks.size - 1) {
                                                    localTasks.swap(currentIdx, currentIdx + 1)
                                                    dragDeltaY -= threshold
                                                } else if (dragDeltaY < -threshold && currentIdx > 0) {
                                                    localTasks.swap(currentIdx, currentIdx - 1)
                                                    dragDeltaY += threshold
                                                }
                                            }
                                        } while (true)

                                        longJob.cancel()
                                        if (longFired) {
                                            isDragging = false
                                            draggingTaskId = null
                                            scope.launch {
                                                localTasks.forEachIndexed { idx, t ->
                                                    repo.upsertTask(date, t, idx)
                                                }
                                                if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                            }
                                        }
                                    }
                                }
                        ) {
                            TaskRow(
                                context = context,
                                dayDate = date,
                                task = task,
                                enabled = !isPast,
                                ui = ui,
                                isEditing = editingTaskId == task.id,
                                onStartEdit = { editingTaskId = task.id },
                                onSaveEdit = { newTitle ->
                                    val idx = localTasks.indexOfFirst { it.id == task.id }
                                    scope.launch {
                                        repo.upsertTask(date, task.copy(title = newTitle), if (idx != -1) idx else 0)
                                        if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                    }
                                    editingTaskId = null
                                },
                                onToggle = { checked ->
                                    val idx = localTasks.indexOfFirst { it.id == task.id }
                                    scope.launch {
                                        repo.upsertTask(date, task.copy(isDone = checked), if (idx != -1) idx else 0)
                                    }
                                    if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                },
                                onSetDueTime = { due ->
                                    val idx = localTasks.indexOfFirst { it.id == task.id }
                                    val updated = task.copy(dueTime = due)
                                    scope.launch {
                                        repo.upsertTask(date, updated, if (idx != -1) idx else 0)
                                    }
                                    if (isToday) {
                                        WidgetRefresher.refreshTodayWidget(context)
                                        val triggerAt = LocalDateTime.of(date, due)
                                        TaskAlarmScheduler.scheduleTaskAlarm(
                                            context, date, updated.title,
                                            stableRequestId(date, updated.id), triggerAt
                                        )
                                    }
                                },
                                onClearDueTime = {
                                    val idx = localTasks.indexOfFirst { it.id == task.id }
                                    scope.launch {
                                        repo.upsertTask(date, task.copy(dueTime = null), if (idx != -1) idx else 0)
                                    }
                                    if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                    TaskAlarmScheduler.cancelTaskAlarm(context, stableRequestId(date, task.id))
                                },
                                onDelete = {
                                    scope.launch { repo.deleteTask(task.id) }
                                    if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                    TaskAlarmScheduler.cancelTaskAlarm(context, stableRequestId(date, task.id))
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // ADD / MIGRATE BAR
            if (canMigrate) {
                Surface(
                    color = ui.fieldFill,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = {
                                val todayDate = LocalDate.now()
                                scope.launch {
                                    repo.getOrCreate(todayDate)
                                    tasks.forEachIndexed { index, t ->
                                        repo.upsertTask(todayDate, Task(title = t.title, isDone = false, dueTime = t.dueTime), index)
                                    }
                                    WidgetRefresher.refreshTodayWidget(context)
                                    snack.showSnackbar("Tasks migrated to today")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ui.buttonFill, contentColor = ui.buttonText),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Migrate tasks to today") }
                    }
                }
            } else {
                Surface(
                    color = ui.fieldFill,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { focusManager.clearFocus(); keyboard?.hide(); onOpenLibrary() },
                            modifier = Modifier
                                .size(44.dp)
                                .background(ui.buttonFill, RoundedCornerShape(14.dp))
                        ) { WindowsTileGlyph(color = ui.buttonText) }

                        Spacer(Modifier.width(10.dp))

                        OutlinedTextField(
                            value = newTaskTitle,
                            onValueChange = { newTaskTitle = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("New task", color = ui.text.copy(alpha = 0.75f)) },
                            enabled = !isPast,
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ui.text,
                                unfocusedTextColor = ui.text,
                                focusedBorderColor = ui.outline,
                                unfocusedBorderColor = ui.outline.copy(alpha = 0.65f),
                                cursorColor = ui.text,
                                focusedLabelColor = ui.text.copy(alpha = 0.75f),
                                unfocusedLabelColor = ui.text.copy(alpha = 0.65f),
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    val title = newTaskTitle.trim()
                                    if (!isPast && title.isNotEmpty()) {
                                        scope.launch {
                                            repo.upsertTask(date, Task(UUID.randomUUID(), title, false, null), tasks.size)
                                            if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                        }
                                        newTaskTitle = ""
                                        focusManager.clearFocus(); keyboard?.hide()
                                    }
                                }
                            )
                        )

                        Spacer(Modifier.width(10.dp))

                        Button(
                            enabled = !isPast && newTaskTitle.isNotBlank(),
                            onClick = {
                                val title = newTaskTitle.trim()
                                if (title.isNotEmpty()) {
                                    scope.launch {
                                        repo.upsertTask(date, Task(UUID.randomUUID(), title, false, null), tasks.size)
                                        if (isToday) WidgetRefresher.refreshTodayWidget(context)
                                    }
                                    newTaskTitle = ""
                                    focusManager.clearFocus(); keyboard?.hide()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ui.buttonFill, contentColor = ui.buttonText),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Add") }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snack,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 88.dp)
        )
    }
}

private fun <T> MutableList<T>.swap(i: Int, j: Int) {
    val tmp = this[i]; this[i] = this[j]; this[j] = tmp
}

@Composable
private fun WindowsTileGlyph(color: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pad = w * 0.18f
        val gap = w * 0.10f
        val cellW = (w - pad * 2f - gap) / 2f
        val cellH = (h - pad * 2f - gap) / 2f
        val r = CornerRadius(cellW * 0.18f, cellW * 0.18f)
        drawRoundRect(color, topLeft = Offset(pad, pad), size = Size(cellW, cellH), cornerRadius = r)
        drawRoundRect(color, topLeft = Offset(pad + cellW + gap, pad), size = Size(cellW, cellH), cornerRadius = r)
        drawRoundRect(color, topLeft = Offset(pad, pad + cellH + gap), size = Size(cellW, cellH), cornerRadius = r)
        drawRoundRect(color, topLeft = Offset(pad + cellW + gap, pad + cellH + gap), size = Size(cellW, cellH), cornerRadius = r)
    }
}

@Composable
private fun TaskRow(
    context: Context,
    dayDate: LocalDate,
    task: Task,
    enabled: Boolean,
    ui: UiColors,
    isEditing: Boolean,
    onStartEdit: () -> Unit,
    onSaveEdit: (String) -> Unit,
    onToggle: (Boolean) -> Unit,
    onSetDueTime: (LocalTime) -> Unit,
    onClearDueTime: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = ui.panelFill,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { if (enabled) onToggle(it) },
                enabled = enabled,
                colors = CheckboxDefaults.colors(
                    checkedColor = ui.text,
                    uncheckedColor = ui.text,
                    checkmarkColor = if (ui.text == Color.White) Color.Black else Color.White
                )
            )

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (isEditing) {
                    val focusRequester = remember { FocusRequester() }
                    var editText by remember(task.title) { mutableStateOf(task.title) }

                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ui.text,
                            unfocusedTextColor = ui.text,
                            focusedBorderColor = ui.outline,
                            unfocusedBorderColor = ui.outline.copy(alpha = 0.65f),
                            cursorColor = ui.text,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val t = editText.trim()
                                if (t.isNotEmpty()) onSaveEdit(t)
                            }
                        )
                    )

                    LaunchedEffect(Unit) { focusRequester.requestFocus() }
                } else {
                    Text(
                        text = task.title,
                        color = ui.text,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = enabled) { onStartEdit() }
                    )

                    val dueLabel = task.dueTime?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: "No due time"
                    Text(dueLabel, color = ui.text.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall)
                }
            }

            if (!isEditing) {
                ActionChip(text = "Time", enabled = enabled, ui = ui) {
                    val now = LocalTime.now()
                    TimePickerDialog(context, { _, h, m -> onSetDueTime(LocalTime.of(h, m)) }, now.hour, now.minute, false).show()
                }

                Spacer(Modifier.width(8.dp))

                if (task.dueTime != null) {
                    ActionChip(text = "Clear", enabled = enabled, ui = ui) { onClearDueTime() }
                    Spacer(Modifier.width(8.dp))
                }

                ActionChip(text = "Del", enabled = enabled, ui = ui) { onDelete() }
            }
        }
    }
}

@Composable
private fun ActionChip(text: String, enabled: Boolean, ui: UiColors, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = ui.buttonFill, contentColor = ui.buttonText),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) { Text(text) }
}

private fun stableRequestId(date: LocalDate, taskId: UUID): Int {
    return (date.toEpochDay().hashCode() xor taskId.hashCode()).absoluteValue
}
