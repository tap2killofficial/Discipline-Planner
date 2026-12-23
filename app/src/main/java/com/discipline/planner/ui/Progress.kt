
package com.discipline.planner.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

@Composable
fun Progress() {

    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    }

    var refresh by remember { mutableIntStateOf(0) }

    val tasks = remember(refresh) {
        val saved = prefs.getString("tasks", null)
        if (saved == null) {
            emptyList<Boolean>()
        } else {
            try {
                val array = JSONArray(saved)
                List(array.length()) {
                    array.getJSONObject(it).getBoolean("completed")
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    val total = tasks.size
    val completed = tasks.count { it }
    val pending = total - completed

    val percentage = if (total > 0) {
        completed.toFloat() / total
    } else 0f

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Text(
            "My Progress",
            color = Color.White,
            fontSize = 28.sp
        )

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF25283A)
            )
        ) {
            Column(Modifier.padding(20.dp)) {

                Text("Task Completion", color = Color.White)

                Spacer(Modifier.height(15.dp))

                LinearProgressIndicator(
                    progress = { percentage },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFB69CFF)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "${(percentage * 100).toInt()}% Completed",
                    color = Color(0xFFB69CFF)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        ProgressCard("Total Tasks", total.toString())
        ProgressCard("Completed Tasks", completed.toString())
        ProgressCard("Pending Tasks", pending.toString())

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = { refresh++ }
        ) {
            Text("Refresh Progress")
        }
    }
}

@Composable
fun ProgressCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF25283A)
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Color.LightGray)
            Spacer(Modifier.height(5.dp))
            Text(
                value,
                color = Color.White,
                fontSize = 24.sp
            )
        }
    }
}
