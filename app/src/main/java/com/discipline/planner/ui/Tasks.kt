
package com.discipline.planner.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

data class PlannerTask(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)

@Composable
fun Tasks() {

    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    }

    var taskName by remember { mutableStateOf("") }

    var tasks by remember {
        mutableStateOf(loadTasks(prefs))
    }

    val nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1

    fun save() {
        val array = JSONArray()

        tasks.forEach { task ->
            val obj = JSONObject()
            obj.put("id", task.id)
            obj.put("title", task.title)
            obj.put("completed", task.completed)
            array.put(obj)
        }

        prefs.edit()
            .putString("tasks", array.toString())
            .apply()
    }

    Column(Modifier.fillMaxSize()) {

        Text("My Tasks", color = Color.White, fontSize = 26.sp)

        Spacer(Modifier.height(15.dp))

        OutlinedTextField(
            value = taskName,
            onValueChange = { taskName = it },
            label = { Text("Enter new task") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (taskName.isNotBlank()) {
                    tasks = tasks + PlannerTask(
                        nextId,
                        taskName.trim()
                    )
                    taskName = ""
                    save()
                }
            }
        ) {
            Text("Add Task +")
        }

        Spacer(Modifier.height(12.dp))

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
                                save()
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
                            tasks = tasks.filterNot {
                                it.id == task.id
                            }
                            save()
                        }
                    ) {
                        Text("Delete", color = Color.Red)
                    }
                }
            }
        }
    }
}

fun loadTasks(
    prefs: android.content.SharedPreferences
): List<PlannerTask> {

    val saved = prefs.getString("tasks", null)
        ?: return listOf(
            PlannerTask(1, "Study Mathematics"),
            PlannerTask(2, "Study Physics"),
            PlannerTask(3, "Study Chemistry")
        )

    return try {
        val array = JSONArray(saved)

        List(array.length()) { index ->
            val obj = array.getJSONObject(index)

            PlannerTask(
                id = obj.getInt("id"),
                title = obj.getString("title"),
                completed = obj.getBoolean("completed")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}
