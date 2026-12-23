
package com.discipline.planner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ScheduleItem(
    val time: String,
    val subject: String
)

@Composable
fun Timetable() {
    var selectedDay by remember { mutableStateOf("Monday") }

    val days = listOf(
        "Monday", "Tuesday", "Wednesday",
        "Thursday", "Friday", "Saturday", "Sunday"
    )

    val schedule = mapOf(
        "Monday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("7:00 AM", "Mathematics"),
            ScheduleItem("10:00 AM", "Physics"),
            ScheduleItem("4:00 PM - 7:00 PM", "Computer Class"),
            ScheduleItem("9:30 PM", "Dinner")
        ),
        "Tuesday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("7:00 AM", "Chemistry"),
            ScheduleItem("10:00 AM", "Mathematics"),
            ScheduleItem("5:00 PM", "Coding Practice"),
            ScheduleItem("9:30 PM", "Dinner")
        ),
        "Wednesday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("7:00 AM", "Physics"),
            ScheduleItem("10:00 AM", "Chemistry"),
            ScheduleItem("4:00 PM - 7:00 PM", "Computer Class"),
            ScheduleItem("9:30 PM", "Dinner")
        ),
        "Thursday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("7:00 AM", "Mathematics"),
            ScheduleItem("10:00 AM", "Physics"),
            ScheduleItem("5:00 PM", "Skill Development"),
            ScheduleItem("9:30 PM", "Dinner")
        ),
        "Friday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("7:00 AM", "Chemistry"),
            ScheduleItem("10:00 AM", "Mathematics"),
            ScheduleItem("4:00 PM - 7:00 PM", "Computer Class"),
            ScheduleItem("9:30 PM", "Dinner")
        ),
        "Saturday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("8:00 AM", "Weekly Revision"),
            ScheduleItem("11:00 AM", "Physics Practice"),
            ScheduleItem("5:00 PM", "Coding"),
            ScheduleItem("9:30 PM", "Dinner")
        ),
        "Sunday" to listOf(
            ScheduleItem("6:00 AM", "Wake up"),
            ScheduleItem("8:00 AM", "Weekly Review"),
            ScheduleItem("11:00 AM", "Free Time"),
            ScheduleItem("5:00 PM", "Plan Next Week"),
            ScheduleItem("9:30 PM", "Dinner")
        )
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            "My Timetable",
            color = Color.White,
            fontSize = 26.sp
        )

        Spacer(Modifier.height(15.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            days.forEach { day ->
                FilterChip(
                    selected = selectedDay == day,
                    onClick = { selectedDay = day },
                    label = { Text(day.take(3)) }
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(schedule[selectedDay] ?: emptyList()) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF25283A)
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(item.time, color = Color(0xFFB69CFF))
                        Spacer(Modifier.height(5.dp))
                        Text(item.subject, color = Color.White)
                    }
                }
            }
        }
    }
}
