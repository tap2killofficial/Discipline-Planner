
package com.discipline.planner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Progress() {

    val totalTasks = 10
    val completedTasks = 6
    val pendingTasks = totalTasks - completedTasks

    val percentage = completedTasks.toFloat() / totalTasks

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

                Text(
                    "Daily Completion",
                    color = Color.White,
                    fontSize = 18.sp
                )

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

        ProgressCard("Total Tasks", totalTasks.toString())
        ProgressCard("Completed Tasks", completedTasks.toString())
        ProgressCard("Pending Tasks", pendingTasks.toString())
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
