package com.pck.nex.widget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pck.nex.NeXApp
import com.pck.nex.domain.model.Task
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class AddTaskActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = applicationContext as NeXApp
        val repo = app.dayRepo

        setContent {
            var text by remember { mutableStateOf("") }
            val scope = rememberCoroutineScope()

            Surface(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("New task") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val title = text.trim()
                            if (title.isNotEmpty()) {
                                scope.launch {
                                    val today = LocalDate.now()

                                    repo.upsertTask(
                                        today,
                                        Task(
                                            id = UUID.randomUUID(),
                                            title = title,
                                            isDone = false,
                                            dueTime = null
                                        ),
                                        order = Int.MAX_VALUE
                                    )

                                    WidgetRefresher.refreshTodayWidget(this@AddTaskActivity)

                                    finish()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Task")
                    }
                }
            }
        }
    }
}