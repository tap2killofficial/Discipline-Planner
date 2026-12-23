
package com.discipline.planner.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val timerPurple = Color(0xFFB69CFF)
private val timerCard = Color(0xFF202438)

@Composable
fun StudyTimer() {

    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    }

    var studyMode by remember { mutableStateOf(true) }
    var seconds by remember { mutableIntStateOf(25 * 60) }
    var totalSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    var completedSessions by remember {
        mutableIntStateOf(prefs.getInt("completed_sessions", 0))
    }

    var showCustomDialog by remember { mutableStateOf(false) }
    var customMinutes by remember { mutableStateOf("30") }

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }

        if (running && seconds == 0) {
            running = false

            if (studyMode) {
                completedSessions++
                prefs.edit()
                    .putInt("completed_sessions", completedSessions)
                    .apply()
            }
        }
    }

    val progress = if (totalSeconds > 0) {
        seconds.toFloat() / totalSeconds
    } else 0f

    fun setTimer(minutes: Int, isStudy: Boolean) {
        running = false
        studyMode = isStudy
        totalSeconds = minutes * 60
        seconds = totalSeconds
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "FOCUS TIMER",
            color = timerPurple,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Stay focused. Achieve more.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = timerCard
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    if (studyMode) "Study Session" else "Break Time",
                    color = Color.White,
                    fontSize = 22.sp
                )

                Spacer(Modifier.height(25.dp))

                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        color = timerPurple,
                        trackColor = Color(0xFF393D50),
                        strokeWidth = 10.dp
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "%02d:%02d".format(
                                seconds / 60,
                                seconds % 60
                            ),
                            color = Color.White,
                            fontSize = 45.sp
                        )

                        Text(
                            if (running) "FOCUSING..." else "READY",
                            color = timerPurple,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(25.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { running = !running },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = timerPurple,
                            contentColor = Color(0xFF171421)
                        )
                    ) {
                        Text(if (running) "Pause" else "Start")
                    }

                    OutlinedButton(
                        onClick = {
                            running = false
                            seconds = totalSeconds
                        }
                    ) {
                        Text("Reset", color = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "Choose Your Session",
            color = Color.White,
            fontSize = 18.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { setTimer(25, true) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF38304F)
                )
            ) {
                Text("25 min", color = timerPurple)
            }

            Button(
                onClick = { setTimer(5, false) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF38304F)
                )
            ) {
                Text("5 min", color = timerPurple)
            }

            Button(
                onClick = { setTimer(15, false) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF38304F)
                )
            ) {
                Text("15 min", color = timerPurple)
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                customMinutes = "30"
                showCustomDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Custom Timer", color = timerPurple)
        }

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = timerCard
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Completed Study Sessions", color = timerPurple)

                Spacer(Modifier.height(6.dp))

                Text(
                    "$completedSessions Sessions",
                    color = Color.White,
                    fontSize = 25.sp
                )
            }
        }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            containerColor = timerCard,
            title = {
                Text("Custom Timer", color = Color.White)
            },
            text = {
                OutlinedTextField(
                    value = customMinutes,
                    onValueChange = { customMinutes = it },
                    label = { Text("Minutes (1-180)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val minutes = customMinutes.toIntOrNull()

                        if (minutes != null && minutes in 1..180) {
                            setTimer(minutes, true)
                            showCustomDialog = false
                        }
                    }
                ) {
                    Text("Set Timer", color = timerPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) {
                    Text("Cancel", color = Color.LightGray)
                }
            }
        )
    }
}
