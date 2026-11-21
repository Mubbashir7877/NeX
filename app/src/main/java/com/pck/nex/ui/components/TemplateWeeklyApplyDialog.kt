package com.pck.nex.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun TemplateWeeklyApplyDialog(
    onDismiss: () -> Unit,
    onApply: (LocalDate, Int?) -> Unit
) {
    val today = LocalDate.now()
    var weekday by rememberSaveable { mutableStateOf(today.dayOfWeek) }
    var showWeekdays by remember { mutableStateOf(false) }
    var indefinitely by rememberSaveable { mutableStateOf(false) }
    var weekInput by rememberSaveable { mutableStateOf("4") }
    val weeks = weekInput.toIntOrNull()?.takeIf { it > 0 }
    val firstDate = today.with(TemporalAdjusters.nextOrSame(weekday))
    val locale = Locale.getDefault()
    val dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repeat weekly") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text("Day of the week")
                    OutlinedButton(onClick = { showWeekdays = true }) {
                        Text(weekday.getDisplayName(TextStyle.FULL, locale))
                    }
                    DropdownMenu(expanded = showWeekdays, onDismissRequest = { showWeekdays = false }) {
                        for (day in DayOfWeek.values()) {
                            DropdownMenuItem(
                                text = { Text(day.getDisplayName(TextStyle.FULL, locale)) },
                                onClick = {
                                    weekday = day
                                    showWeekdays = false
                                }
                            )
                        }
                    }
                }
                Text("First occurrence: ${firstDate.format(dateFormat)}")
                Row(
                    modifier = Modifier.fillMaxWidth().toggleable(
                        value = indefinitely,
                        role = Role.Switch,
                        onValueChange = { indefinitely = it }
                    ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Repeat indefinitely")
                    Switch(checked = indefinitely, onCheckedChange = null)
                }
                if (!indefinitely) {
                    OutlinedTextField(
                        value = weekInput,
                        onValueChange = { weekInput = it },
                        label = { Text("Number of weeks") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = weekInput.isNotEmpty() && weeks == null,
                        supportingText = {
                            if (weekInput.isNotEmpty() && weeks == null) {
                                Text("Enter a positive whole number.")
                            } else {
                                Text("Includes the first occurrence.")
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = indefinitely || weeks != null,
                onClick = { onApply(firstDate, if (indefinitely) null else weeks) }
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
