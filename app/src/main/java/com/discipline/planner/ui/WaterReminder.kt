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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val waterPurple = Color(0xFFB69CFF)
private val waterCard = Color(0xFF202438)

@Composable
fun WaterReminder() {

    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            "planner_data",
            Context.MODE_PRIVATE
        )
    }

    val today = SimpleDateFormat(
        "yyyyMMdd",
        Locale.getDefault()
    ).format(Date())

    var glasses by remember {
        mutableIntStateOf(
            if (prefs.getString("water_date", "") == today)
                prefs.getInt("water_glasses", 0)
            else 0
        )
    }

    var goal by remember {
        mutableIntStateOf(prefs.getInt("water_goal", 8))
    }

    val progress = (glasses.toFloat() / goal).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            "Water Reminder 💧",
            color = Color.White,
            fontSize = 27.sp
        )

        Text(
            "Stay hydrated and take care of yourself",
            color = Color.LightGray
        )

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = waterCard
            )
        ) {
            Column(Modifier.padding(20.dp)) {

                Text(
                    "Today's Water Intake",
                    color = waterPurple,
                    fontSize = 19.sp
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "💧 $glasses / $goal glasses",
                    color = Color.White,
                    fontSize = 25.sp
                )

                Spacer(Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = waterPurple,
                    trackColor = Color(0xFF393D50)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "${(progress * 100).toInt()}% completed",
                    color = Color.LightGray
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                glasses++
                prefs.edit()
                    .putString("water_date", today)
                    .putInt("water_glasses", glasses)
                    .apply()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = waterPurple
            )
        ) {
            Text("+ Add 1 Glass", color = Color.Black)
        }

        OutlinedButton(
            onClick = {
                if (glasses > 0) {
                    glasses--
                    prefs.edit()
                        .putInt("water_glasses", glasses)
                        .apply()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Undo Last Glass", color = Color.White)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Daily Water Goal",
            color = Color.White,
            fontSize = 18.sp
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(6, 8, 10, 12).forEach { value ->

                FilterChip(
                    selected = goal == value,
                    onClick = {
                        goal = value
                        prefs.edit()
                            .putInt("water_goal", value)
                            .apply()
                    },
                    label = { Text("$value glasses") }
                )
            }
        }
    }
}
