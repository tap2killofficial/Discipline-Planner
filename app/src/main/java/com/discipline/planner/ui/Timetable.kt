
package com.discipline.planner.ui

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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

data class ScheduleItem(
    val id: Int,
    val time: String,
    val subject: String
)

private val plannerPurple = Color(0xFFB69CFF)
private val plannerCard = Color(0xFF202438)

private val defaultSchedule = mapOf(
    "Monday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "7:00 AM", "Mathematics"),
        ScheduleItem(3, "10:00 AM", "Physics"),
        ScheduleItem(4, "4:00 PM - 7:00 PM", "Computer Class"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    ),
    "Tuesday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "7:00 AM", "Chemistry"),
        ScheduleItem(3, "10:00 AM", "Mathematics"),
        ScheduleItem(4, "5:00 PM", "Coding Practice"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    ),
    "Wednesday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "7:00 AM", "Physics"),
        ScheduleItem(3, "10:00 AM", "Chemistry"),
        ScheduleItem(4, "4:00 PM - 7:00 PM", "Computer Class"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    ),
    "Thursday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "7:00 AM", "Mathematics"),
        ScheduleItem(3, "10:00 AM", "Physics"),
        ScheduleItem(4, "5:00 PM", "Skill Development"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    ),
    "Friday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "7:00 AM", "Chemistry"),
        ScheduleItem(3, "10:00 AM", "Mathematics"),
        ScheduleItem(4, "4:00 PM - 7:00 PM", "Computer Class"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    ),
    "Saturday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "8:00 AM", "Weekly Revision"),
        ScheduleItem(3, "11:00 AM", "Physics Practice"),
        ScheduleItem(4, "5:00 PM", "Coding"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    ),
    "Sunday" to listOf(
        ScheduleItem(1, "6:00 AM", "Wake up"),
        ScheduleItem(2, "8:00 AM", "Weekly Review"),
        ScheduleItem(3, "11:00 AM", "Free Time"),
        ScheduleItem(4, "5:00 PM", "Plan Next Week"),
        ScheduleItem(5, "9:30 PM", "Dinner")
    )
)

private fun loadSchedule(context: Context): Map<String, List<ScheduleItem>> {
    val prefs = context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    val saved = prefs.getString("custom_timetable", null)
        ?: return defaultSchedule

    return try {
        val root = JSONObject(saved)
        defaultSchedule.keys.associateWith { day ->
            val array = root.optJSONArray(day) ?: JSONArray()
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                ScheduleItem(
                    item.getInt("id"),
                    item.getString("time"),
                    item.getString("subject")
                )
            }
        }
    } catch (e: Exception) {
        defaultSchedule
    }
}

private fun saveSchedule(
    context: Context,
    schedule: Map<String, List<ScheduleItem>>
) {
    val root = JSONObject()

    schedule.forEach { (day, items) ->
        val array = JSONArray()

        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("time", item.time)
            obj.put("subject", item.subject)
            array.put(obj)
        }

        root.put(day, array)
    }

    context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
        .edit()
        .putString("custom_timetable", root.toString())
        .apply()
}

@Composable
fun Timetable() {
    val context = LocalContext.current
    val days = listOf(
        "Monday", "Tuesday", "Wednesday",
        "Thursday", "Friday", "Saturday", "Sunday"
    )

    var selectedDay by remember { mutableStateOf("Monday") }
    var schedule by remember {
        mutableStateOf(loadSchedule(context))
    }

    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ScheduleItem?>(null) }
    var time by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf("") }

    fun updateSchedule(newSchedule: Map<String, List<ScheduleItem>>) {
        schedule = newSchedule
        saveSchedule(context, newSchedule)
    }

    fun openAddDialog() {
        editingItem = null
        time = ""
        activity = ""
        showDialog = true
    }

    fun openEditDialog(item: ScheduleItem) {
        editingItem = item
        time = item.time
        activity = item.subject
        showDialog = true
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "My Timetable",
            color = Color.White,
            fontSize = 27.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Create your own daily routine",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEach { day ->
                FilterChip(
                    selected = selectedDay == day,
                    onClick = { selectedDay = day },
                    label = { Text(day.take(3)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF38304F),
                        selectedLabelColor = plannerPurple
                    )
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                selectedDay,
                color = plannerPurple,
                fontSize = 20.sp
            )

            Text(
                "${schedule[selectedDay]?.size ?: 0} activities",
                color = Color.LightGray
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { openAddDialog() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = plannerPurple,
                contentColor = Color(0xFF171421)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("+ Add Activity")
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(
                schedule[selectedDay] ?: emptyList(),
                key = { it.id }
            ) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = plannerCard
                    )
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Text(
                            item.time,
                            color = plannerPurple,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            item.subject,
                            color = Color.White,
                            fontSize = 17.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Row {
                            TextButton(
                                onClick = { openEditDialog(item) }
                            ) {
                                Text("Edit", color = plannerPurple)
                            }

                            TextButton(
                                onClick = {
                                    val updated = schedule.toMutableMap()
                                    updated[selectedDay] =
                                        (schedule[selectedDay] ?: emptyList())
                                            .filterNot { it.id == item.id }
                                    updateSchedule(updated)
                                }
                            ) {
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
            containerColor = plannerCard,
            title = {
                Text(
                    if (editingItem == null) "Add Activity" else "Edit Activity",
                    color = Color.White
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time (e.g. 7:00 AM)") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = activity,
                        onValueChange = { activity = it },
                        label = { Text("Activity name") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (time.isNotBlank() && activity.isNotBlank()) {
                            val updated = schedule.toMutableMap()
                            val current = schedule[selectedDay] ?: emptyList()

                            val newItem = ScheduleItem(
                                id = editingItem?.id
                                    ?: ((current.maxOfOrNull { it.id } ?: 0) + 1),
                                time = time.trim(),
                                subject = activity.trim()
                            )

                            updated[selectedDay] =
                                if (editingItem == null) {
                                    current + newItem
                                } else {
                                    current.map {
                                        if (it.id == editingItem?.id) newItem else it
                                    }
                                }

                            updateSchedule(updated)
                            showDialog = false
                        }
                    }
                ) {
                    Text("Save", color = plannerPurple)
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
