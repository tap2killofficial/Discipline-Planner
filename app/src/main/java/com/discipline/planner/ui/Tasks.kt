
package com.discipline.planner.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import com.discipline.planner.TaskReminderScheduler
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PlannerTask(
    val id: Int,
    val title: String,
    val completed: Boolean = false,
    val priority: String = "Medium",
    val deadline: String = "",
    val reminderAt: Long = 0L
)

private val taskPurple = Color(0xFFB69CFF)
private val taskCard = Color(0xFF202438)

private fun formatReminder(time: Long): String {
    return SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        Locale.getDefault()
    ).format(time)
}

@Composable
fun Tasks() {
    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    }

    var tasks by remember { mutableStateOf(loadTasks(prefs)) }
    var taskName by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var deadline by remember { mutableStateOf("") }
    var reminderAt by remember { mutableStateOf(0L) }
    var editing by remember { mutableStateOf<PlannerTask?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }

    fun save(updated: List<PlannerTask>) {

    // Cancel old or changed reminders
    tasks.forEach { oldTask ->
        val newTask = updated.find { it.id == oldTask.id }

        if (
            newTask == null ||
            newTask.completed ||
            newTask.reminderAt != oldTask.reminderAt
        ) {
            TaskReminderScheduler.cancel(context, oldTask.id)
        }
    }

    // Schedule pending task reminders
    updated.forEach { task ->
        if (
            !task.completed &&
            task.reminderAt > System.currentTimeMillis()
        ) {
            TaskReminderScheduler.schedule(
                context,
                task.id,
                task.title,
                task.reminderAt
            )
        }
    }

    tasks = updated

    val array = JSONArray()

    updated.forEach { task ->
        val obj = JSONObject()
        obj.put("id", task.id)
        obj.put("title", task.title)
        obj.put("completed", task.completed)
        obj.put("priority", task.priority)
        obj.put("deadline", task.deadline)
        obj.put("reminderAt", task.reminderAt)
        array.put(obj)
    }

    prefs.edit().putString("tasks", array.toString()).apply()
}

    val completed = tasks.count { it.completed }
    val percentage = if (tasks.isEmpty()) 0
    else completed * 100 / tasks.size

    Column(Modifier.fillMaxSize()) {
        Text("My Tasks", color = Color.White, fontSize = 27.sp)
        Text("Organise your day and stay focused", color = Color.LightGray)

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = taskCard)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Your Progress", color = taskPurple, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text("$completed / ${tasks.size} completed • $percentage%",
                    color = Color.White)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { percentage / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = taskPurple,
                    trackColor = Color(0xFF393D50)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                editing = null
                taskName = ""
                priority = "Medium"
                deadline = ""
                reminderAt = 0L
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = taskPurple)
        ) {
            Text("+ Add New Task", color = Color(0xFF171421))
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("All", "Pending", "Completed").forEach {
                FilterChip(
                    selected = filter == it,
                    onClick = { filter = it },
                    label = { Text(it) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        val visibleTasks = tasks.filter {
            when (filter) {
                "Pending" -> !it.completed
                "Completed" -> it.completed
                else -> true
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleTasks, key = { it.id }) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = taskCard)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = { checked ->
                                    save(tasks.map {
                                        if (it.id == task.id)
                                            it.copy(completed = checked)
                                        else it
                                    })
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = taskPurple
                                )
                            )

                            Column(Modifier.padding(top = 10.dp)) {
                                Text(
                                    task.title,
                                    color = if (task.completed)
                                        Color.LightGray else Color.White,
                                    fontSize = 16.sp
                                )

                                Text(
                                    "Priority: ${task.priority}",
                                    color = taskPurple,
                                    fontSize = 12.sp
                                )

                                if (task.deadline.isNotBlank()) {
                                    Text(
                                        "Deadline: ${task.deadline}",
                                        color = Color.LightGray,
                                        fontSize = 12.sp
                                    )
                                }

                                if (task.reminderAt > 0) {
                                    Text(
                                        "🔔 ${formatReminder(task.reminderAt)}",
                                        color = taskPurple,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Row {
                            TextButton(onClick = {
                                editing = task
                                taskName = task.title
                                priority = task.priority
                                deadline = task.deadline
                                reminderAt = task.reminderAt
                                showDialog = true
                            }) {
                                Text("Edit", color = taskPurple)
                            }

                            TextButton(onClick = {
                                save(tasks.filterNot { it.id == task.id })
                            }) {
                                Text("Delete", color = Color(0xFFFF7777))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = taskCard,
            title = {
                Text(
                    if (editing == null) "New Task" else "Edit Task",
                    color = Color.White
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = taskName,
                        onValueChange = { taskName = it },
                        label = { Text("Task name") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))
                    Text("Priority", color = Color.White)

                    Row {
                        listOf("Low", "Medium", "High").forEach { option ->
                            Row(Modifier.weight(1f)) {
                                RadioButton(
                                    selected = priority == option,
                                    onClick = { priority = option }
                                )
                                Text(
                                    option,
                                    color = Color.White,
                                    modifier = Modifier.padding(top = 13.dp),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text("Deadline (optional)") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(12.dp))

                    Text("Task Reminder", color = taskPurple)

                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()

                            if (reminderAt > 0) {
                                cal.timeInMillis = reminderAt
                            }

                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    cal.set(Calendar.YEAR, year)
                                    cal.set(Calendar.MONTH, month)
                                    cal.set(Calendar.DAY_OF_MONTH, day)

                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            cal.set(Calendar.HOUR_OF_DAY, hour)
                                            cal.set(Calendar.MINUTE, minute)
                                            cal.set(Calendar.SECOND, 0)
                                            cal.set(Calendar.MILLISECOND, 0)

                                            reminderAt = cal.timeInMillis
                                        },
                                        cal.get(Calendar.HOUR_OF_DAY),
                                        cal.get(Calendar.MINUTE),
                                        false
                                    ).show()
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (reminderAt > 0)
                                formatReminder(reminderAt)
                            else "Choose Date & Time"
                        )
                    }

                    if (reminderAt > 0) {
                        TextButton(onClick = {
                            reminderAt = 0L
                        }) {
                            Text("Remove Reminder", color = Color(0xFFFF7777))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (taskName.isNotBlank()) {
                        val updated = if (editing == null) {
                            tasks + PlannerTask(
                                id = (tasks.maxOfOrNull { it.id } ?: 0) + 1,
                                title = taskName.trim(),
                                priority = priority,
                                deadline = deadline.trim(),
                                reminderAt = reminderAt
                            )
                        } else {
                            tasks.map {
                                if (it.id == editing?.id) {
                                    it.copy(
                                        title = taskName.trim(),
                                        priority = priority,
                                        deadline = deadline.trim(),
                                        reminderAt = reminderAt
                                    )
                                } else it
                            }
                        }

                        save(updated)
                        showDialog = false
                    }
                }) {
                    Text("Save", color = taskPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = Color.LightGray)
                }
            }
        )
    }
}

fun loadTasks(prefs: android.content.SharedPreferences): List<PlannerTask> {
    val saved = prefs.getString("tasks", null)
        ?: return listOf(
            PlannerTask(1, "Study Mathematics", priority = "High"),
            PlannerTask(2, "Study Physics", priority = "Medium"),
            PlannerTask(3, "Study Chemistry", priority = "Medium")
        )

    return try {
        val array = JSONArray(saved)

        List(array.length()) { index ->
            val obj = array.getJSONObject(index)

            PlannerTask(
                id = obj.getInt("id"),
                title = obj.getString("title"),
                completed = obj.optBoolean("completed"),
                priority = obj.optString("priority", "Medium"),
                deadline = obj.optString("deadline", ""),
                reminderAt = obj.optLong("reminderAt", 0L)
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}
