
package com.discipline.planner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PlannerTask(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)

@Composable
fun Tasks() {
    var taskName by remember { mutableStateOf("") }
    var nextId by remember { mutableIntStateOf(1) }

    var tasks by remember {
        mutableStateOf(
            listOf(
                PlannerTask(1, "Study Mathematics"),
                PlannerTask(2, "Study Physics"),
                PlannerTask(3, "Study Chemistry")
            )
        )
    }

    Column(Modifier.fillMaxSize()) {
        Text("My Tasks", color = Color.White, fontSize = 26.sp)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = taskName,
            onValueChange = { taskName = it },
            label = { Text("Enter new task") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (taskName.isNotBlank()) {
                    tasks = tasks + PlannerTask(nextId, taskName.trim())
                    nextId++
                    taskName = ""
                }
            },
            modifier = Modifier.padding(top = 10.dp)
        ) {
            Text("Add Task +")
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "Completed: ${tasks.count { it.completed }} / ${tasks.size}",
            color = Color(0xFFB69CFF)
        )

        LazyColumn {
            items(tasks, key = { it.id }) { task ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(Modifier.weight(1f)) {
                        Checkbox(
                            checked = task.completed,
                            onCheckedChange = { checked ->
                                tasks = tasks.map {
                                    if (it.id == task.id)
                                        it.copy(completed = checked)
                                    else it
                                }
                            }
                        )

                        Text(
                            task.title,
                            color = Color.White,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                    }

                    TextButton(
                        onClick = {
                            tasks = tasks.filterNot { it.id == task.id }
                        }
                    ) {
                        Text("Delete", color = Color.Red)
                    }
                }
            }
        }
    }
}
