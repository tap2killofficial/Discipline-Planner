
package com.discipline.planner.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

private val progressPurple = Color(0xFFB69CFF)
private val progressCard = Color(0xFF202438)

@Composable
fun Progress() {
    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    }

    var refresh by remember { mutableIntStateOf(0) }

    val tasks = remember(refresh) {
        try {
            val saved = prefs.getString("tasks", null)
            if (saved == null) emptyList<Boolean>()
            else {
                val array = JSONArray(saved)
                List(array.length()) {
                    array.getJSONObject(it).optBoolean("completed")
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    val total = tasks.size
    val completed = tasks.count { it }
    val pending = total - completed
    val percentage = if (total > 0) completed.toFloat() / total else 0f

    val sessions = prefs.getInt("completed_sessions", 0)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            "My Progress",
            color = Color.White,
            fontSize = 28.sp
        )

        Text(
            "Your productivity overview",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = progressCard
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Overall Completion",
                    color = progressPurple,
                    fontSize = 19.sp
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier.size(155.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { percentage },
                        modifier = Modifier.fillMaxSize(),
                        color = progressPurple,
                        trackColor = Color(0xFF393D50),
                        strokeWidth = 12.dp
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${(percentage * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 34.sp
                        )
                        Text(
                            "Completed",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    if (total == 0) "Add tasks to start tracking!"
                    else if (percentage == 1f) "Amazing! All tasks completed!"
                    else "Keep going. You're making progress!",
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProgressStatCard(
                "Total Tasks",
                total.toString(),
                Modifier.weight(1f)
            )

            ProgressStatCard(
                "Completed",
                completed.toString(),
                Modifier.weight(1f)
            )

            ProgressStatCard(
                "Pending",
                pending.toString(),
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = progressCard
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "Focus Sessions",
                    color = progressPurple,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "$sessions",
                    color = Color.White,
                    fontSize = 32.sp
                )

                Text(
                    "Completed study sessions",
                    color = Color.LightGray
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { refresh++ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = progressPurple,
                contentColor = Color(0xFF171421)
            )
        ) {
            Text("Refresh Progress")
        }
    }
}

@Composable
fun ProgressStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = progressCard
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                title,
                color = Color.LightGray,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                value,
                color = Color.White,
                fontSize = 25.sp
            )
        }
    }
}
