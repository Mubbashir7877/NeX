package com.pck.nex.ui.screen.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pck.nex.NeXApp
import com.pck.nex.data.repo.DayRepository
import com.pck.nex.ui.UiColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ArchiveContent(ui: UiColors) {
    val context = LocalContext.current
    val app = context.applicationContext as NeXApp
    val repo = app.dayRepo
    val scope = rememberCoroutineScope()

    val archivedDays by repo.archivedDays().collectAsState(initial = emptyList())

    var restoreCandidate by remember { mutableStateOf<LocalDate?>(null) }

    // Group by year-month
    val grouped = remember(archivedDays) {
        archivedDays.groupBy { "${it.date.year}-${it.date.monthValue.toString().padStart(2, '0')}" }
            .entries.sortedByDescending { it.key }
    }

    if (archivedDays.isEmpty()) {
        Text(
            text = "No archived days.",
            color = ui.text.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 24.dp, start = 8.dp)
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        grouped.forEach { (monthKey, days) ->
            val label = days.first().date.format(DateTimeFormatter.ofPattern("MMMM yyyy"))

            item(key = "header_$monthKey") {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = ui.text.copy(alpha = 0.55f),
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            items(days, key = { it.date.toString() }) { archivedDay ->
                ArchivedDayRow(
                    day = archivedDay,
                    ui = ui,
                    onClick = { restoreCandidate = archivedDay.date }
                )
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    if (restoreCandidate != null) {
        val dateStr = restoreCandidate!!.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
        AlertDialog(
            onDismissRequest = { restoreCandidate = null },
            title = { Text("Restore this day?") },
            text = { Text("$dateStr will reappear in Library for 24 hours.") },
            confirmButton = {
                Button(onClick = {
                    val d = restoreCandidate!!
                    scope.launch { repo.restoreDay(d) }
                    restoreCandidate = null
                }) { Text("Restore") }
            },
            dismissButton = {
                OutlinedButton(onClick = { restoreCandidate = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ArchivedDayRow(
    day: DayRepository.ArchivedDay,
    ui: UiColors,
    onClick: () -> Unit
) {
    val dateLabel = day.date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
    Surface(
        color = ui.panelFill,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(dateLabel, color = ui.text, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${day.taskCount} task${if (day.taskCount != 1) "s" else ""}",
                color = ui.text.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
