package com.pck.nex.ui.screen.library

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pck.nex.NeXApp
import com.pck.nex.data.db.DayDao
import com.pck.nex.data.prefs.PrefsDataStore
import com.pck.nex.data.repo.DayRepository
import com.pck.nex.graphics.NexBackgroundCanvas
import com.pck.nex.graphics.PatternType
import com.pck.nex.graphics.buildBackground
import com.pck.nex.ui.UiColors
import com.pck.nex.ui.components.BottomDockBar
import com.pck.nex.ui.components.DockTab
import com.pck.nex.ui.components.LibrarySettingsOverlay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onOpenDay: (String) -> Unit,
    onArchive: () -> Unit = {},
    onTemplate: () -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as NeXApp
    var currentTab by remember { mutableStateOf(DockTab.LIBRARY) }
    val dayRepo = app.dayRepo
    val focusManager = LocalFocusManager.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchFlow = remember(searchQuery) { dayRepo.searchTasks(searchQuery) }
    val searchResults by searchFlow.collectAsState(initial = emptyList())
    var restoreSearchResult by remember { mutableStateOf<DayDao.TaskSearchRow?>(null) }
    var restoring by remember { mutableStateOf(false) }


    val scope = rememberCoroutineScope()
    val prefs = remember { PrefsDataStore(context) }

    val matteGray = Color(0xFFE6E6E6)
    val ui = UiColors(
        text = Color(0xFF121212),
        outline = Color(0xFF1A1A1A).copy(alpha = 0.35f),
        panelFill = Color.White.copy(alpha = 0.70f),
        fieldFill = Color.White.copy(alpha = 0.85f),
        buttonFill = Color.White.copy(alpha = 0.90f),
        buttonText = Color(0xFF121212)
    )

    var sort by remember { mutableStateOf(DayRepository.LibrarySort.NEWEST_TO_OLDEST) }
    val days by dayRepo.libraryDays(sort).collectAsState(initial = emptyList())
    val libraryBackgroundUri by prefs.libraryBackgroundUri.collectAsState(initial = null)

    val today = LocalDate.now()
    var todayLibraryDay by remember { mutableStateOf<DayRepository.LibraryDay?>(null) }

    LaunchedEffect(days) {
        val hasToday = days.any { it.date == today }
        todayLibraryDay = if (hasToday) {
            null
        } else {
            val todayDay = dayRepo.getOrCreate(today)
            DayRepository.LibraryDay(
                date = today,
                backgroundSeed = todayDay.backgroundSeed,
                backgroundType = todayDay.backgroundType,
                taskCount = 0
            )
        }
    }

    val displayDays = remember(days, todayLibraryDay, sort) {
        val merged = buildList {
            addAll(days)
            todayLibraryDay?.let { add(it) }
        }
        val deduped = merged.groupBy { it.date }.map { it.value.first() }
        when (sort) {
            DayRepository.LibrarySort.NEWEST_TO_OLDEST -> deduped.sortedByDescending { it.date }
            DayRepository.LibrarySort.OLDEST_TO_NEWEST -> deduped.sortedBy { it.date }
            DayRepository.LibrarySort.TASKS_MOST_TO_LEAST ->
                deduped.sortedWith(compareByDescending<DayRepository.LibraryDay> { it.taskCount }.thenByDescending { it.date })
        }
    }

    // Multi-select state
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedDates = remember { mutableStateListOf<LocalDate>() }
    var showArchiveConfirm by remember { mutableStateOf(false) }

    val snack = remember { SnackbarHostState() }
    var expanded by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val sortLabel = when (sort) {
        DayRepository.LibrarySort.NEWEST_TO_OLDEST -> "Newest"
        DayRepository.LibrarySort.OLDEST_TO_NEWEST -> "Oldest"
        DayRepository.LibrarySort.TASKS_MOST_TO_LEAST -> "Tasks"
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {}
            scope.launch {
                prefs.setLibraryBackgroundUri(uri.toString())
                snack.showSnackbar("Library background updated")
            }
        }
        showSettings = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(matteGray)
            .imePadding()
    ) {
        if (!libraryBackgroundUri.isNullOrBlank()) {
            AsyncImage(
                model = libraryBackgroundUri,
                contentDescription = "Library background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.30f)))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Header row — switches between normal and multi-select mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (multiSelectMode) {
                    Text(
                        "${selectedDates.size} selected",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ui.text
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { showArchiveConfirm = true },
                            enabled = selectedDates.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F), contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Archive") }

                        Spacer(Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { multiSelectMode = false; selectedDates.clear() },
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Cancel") }
                    }
                } else {
                    Text(
                        if (currentTab == DockTab.ARCHIVE) "Archive" else "Library",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ui.text
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentTab == DockTab.LIBRARY) {
                            OutlinedButton(
                                onClick = { multiSelectMode = true },
                                shape = RoundedCornerShape(14.dp)
                            ) { Text("Select") }

                            Spacer(Modifier.width(8.dp))

                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = sortLabel,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.menuAnchor().width(130.dp).height(52.dp),
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                        focusedTextColor = ui.text,
                                        unfocusedTextColor = ui.text
                                    ),
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                                )
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    DropdownMenuItem(text = { Text("Newest → Oldest") }, onClick = {
                                        sort = DayRepository.LibrarySort.NEWEST_TO_OLDEST; expanded = false
                                    })
                                    DropdownMenuItem(text = { Text("Oldest → Newest") }, onClick = {
                                        sort = DayRepository.LibrarySort.OLDEST_TO_NEWEST; expanded = false
                                    })
                                    DropdownMenuItem(text = { Text("Tasks (Most → Least)") }, onClick = {
                                        sort = DayRepository.LibrarySort.TASKS_MOST_TO_LEAST; expanded = false
                                    })
                                }
                            }

                            Spacer(Modifier.width(8.dp))
                        }

                        Surface(
                            modifier = Modifier.size(44.dp).clickable { showSettings = !showSettings },
                            shape = RoundedCornerShape(14.dp),
                            color = ui.panelFill
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("≡", color = ui.text, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            when (currentTab) {
                DockTab.LIBRARY -> {
                    if (searchQuery.isNotBlank()) {
                        Column(Modifier.fillMaxWidth().weight(1f)) {
                            Text(
                                "${searchResults.size} matching tasks (including archive)",
                                color = ui.text,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            if (searchResults.isEmpty()) {
                                Text("No matching tasks", color = ui.text, modifier = Modifier.padding(12.dp))
                            }
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 12.dp)
                            ) {
                                items(searchResults, key = { it.id }) { result ->
                                    Surface(
                                        onClick = {
                                            focusManager.clearFocus()
                                            if (result.isArchived) restoreSearchResult = result
                                            else onOpenDay(result.date)
                                        },
                                        color = ui.fieldFill,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                            Text(
                                                LocalDate.parse(result.date).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")) +
                                                    if (result.isArchived) " - Archived" else "",
                                                color = ui.text.copy(alpha = 0.65f),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(result.title, color = ui.text, style = MaterialTheme.typography.bodyLarge)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(displayDays, key = { it.date.toString() }) { d ->
                                val isSelected = selectedDates.contains(d.date)
                                DayTile(
                                    dateIso = d.date.toString(),
                                    seed = d.backgroundSeed,
                                    typeId = d.backgroundType,
                                    taskCount = d.taskCount,
                                    isRestored = d.isRestored,
                                    isSelected = isSelected,
                                    onTap = {
                                        if (multiSelectMode) {
                                            if (isSelected) selectedDates.remove(d.date)
                                            else selectedDates.add(d.date)
                                        } else {
                                            onOpenDay(d.date.toString())
                                        }
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search tasks") },
                        placeholder = { Text("Search library and archive") },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                TextButton(onClick = { searchQuery = "" }) { Text("Clear") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 80.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ui.text,
                            unfocusedTextColor = ui.text,
                            focusedContainerColor = ui.fieldFill,
                            unfocusedContainerColor = ui.fieldFill
                        )
                    )
                }
                DockTab.ARCHIVE -> {
                    ArchiveContent(ui = ui)
                }
                DockTab.TEMPLATE -> {
                    TemplateLibraryScreen()
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            BottomDockBar(
                selected = currentTab,
                ui = ui,
                onLibrary = { currentTab = DockTab.LIBRARY; multiSelectMode = false; selectedDates.clear() },
                onArchive = { currentTab = DockTab.ARCHIVE; multiSelectMode = false; selectedDates.clear() },
                onTemplate = { currentTab = DockTab.TEMPLATE; multiSelectMode = false; selectedDates.clear() }
            )
        }

        SnackbarHost(
            hostState = snack,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
        )

        if (showSettings) {
            LibrarySettingsOverlay(
                ui = ui,
                onPickBackground = { pickImageLauncher.launch(arrayOf("image/*")) },
                onDismiss = { showSettings = false }
            )
        }
    }

    restoreSearchResult?.let { result ->
        AlertDialog(
            onDismissRequest = { if (!restoring) restoreSearchResult = null },
            title = { Text("Restore archived day?") },
            text = {
                Text("${LocalDate.parse(result.date).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))} will return to Library for 24 hours. Restore it and open Day mode?")
            },
            confirmButton = {
                Button(
                    enabled = !restoring,
                    onClick = {
                        restoring = true
                        scope.launch {
                            try {
                                dayRepo.restoreDay(LocalDate.parse(result.date))
                                restoreSearchResult = null
                                onOpenDay(result.date)
                            } catch (error: Exception) {
                                if (error is kotlinx.coroutines.CancellationException) throw error
                                snack.showSnackbar("Could not restore day. Please try again.")
                            } finally {
                                restoring = false
                            }
                        }
                    }
                ) { Text(if (restoring) "Restoring..." else "Restore and open") }
            },
            dismissButton = {
                TextButton(enabled = !restoring, onClick = { restoreSearchResult = null }) { Text("Cancel") }
            }
        )
    }

    // Archive confirmation dialog
    if (showArchiveConfirm) {
        val count = selectedDates.size
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            title = { Text("Archive $count day${if (count != 1) "s" else ""}?") },
            text = { Text("These days will move to Archive and can be restored within 24 hours.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            dayRepo.archiveDays(selectedDates.toList())
                            selectedDates.clear()
                            multiSelectMode = false
                        }
                        showArchiveConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F), contentColor = Color.White)
                ) { Text("Archive") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showArchiveConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DayTile(
    dateIso: String,
    seed: Long,
    typeId: Int,
    taskCount: Int,
    isRestored: Boolean,
    isSelected: Boolean,
    onTap: () -> Unit
) {
    val isFuture = runCatching { LocalDate.parse(dateIso).isAfter(LocalDate.now()) }.getOrDefault(false)

    val bg = if (isFuture) {
        com.pck.nex.graphics.NexBackground(seed = 0L, type = PatternType.DIAG_STRIPES, a = Color.Black, b = Color.Black)
    } else {
        buildBackground(seed = seed, forcedTypeId = typeId)
    }

    val dateLabel = runCatching {
        LocalDate.parse(dateIso).format(DateTimeFormatter.ofPattern("MMM d"))
    }.getOrDefault(dateIso)

    Box(
        modifier = Modifier
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (isSelected) Modifier.border(3.dp, Color(0xFFD32F2F), RoundedCornerShape(14.dp))
                else Modifier
            )
            .clickable { onTap() }
    ) {
        NexBackgroundCanvas(modifier = Modifier.fillMaxSize(), background = bg)

        if (isSelected) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0x44D32F2F)))
        }

        Surface(
            color = Color.Black.copy(alpha = 0.28f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
        ) {
            Text(
                text = dateLabel,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        if (isRestored) {
            Surface(
                color = Color(0xFF1976D2),
                shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp),
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp)
            ) {
                Text(
                    text = "Restored",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        Surface(
            color = Color(0xFFFFA726),
            shape = RoundedCornerShape(topEnd = 14.dp),
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = taskCount.toString(),
                color = Color.Black,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}
