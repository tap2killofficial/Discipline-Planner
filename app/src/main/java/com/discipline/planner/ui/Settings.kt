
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

private val settingsPurple = Color(0xFFB69CFF)
private val settingsCard = Color(0xFF202438)

@Composable
fun Settings() {
    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences("planner_data", Context.MODE_PRIVATE)
    }

    var wakeTime by remember {
        mutableStateOf(prefs.getString("wake_time", "06:00 AM") ?: "06:00 AM")
    }

    var dinnerTime by remember {
        mutableStateOf(prefs.getString("dinner_time", "09:30 PM") ?: "09:30 PM")
    }

    var notifications by remember {
        mutableStateOf(prefs.getBoolean("notifications", true))
    }

    var showResetDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 10.dp)
    ) {
        Text(
            "Settings",
            color = Color.White,
            fontSize = 28.sp
        )

        Text(
            "Personalise your planner",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(22.dp))

        Text("DAILY ROUTINE", color = settingsPurple, fontSize = 13.sp)

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = settingsCard)
        ) {
            Column(Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = wakeTime,
                    onValueChange = { wakeTime = it },
                    label = { Text("Wake-up Time") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = dinnerTime,
                    onValueChange = { dinnerTime = it },
                    label = { Text("Dinner Time") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        prefs.edit()
                            .putString("wake_time", wakeTime)
                            .putString("dinner_time", dinnerTime)
                            .apply()
                        message = "Routine settings saved!"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = settingsPurple,
                        contentColor = Color(0xFF171421)
                    )
                ) {
                    Text("Save Routine")
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text("PREFERENCES", color = settingsPurple, fontSize = 13.sp)

        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = settingsCard)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Notifications", color = Color.White, fontSize = 16.sp)
                    Text(
                        "Notification preference",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }

                Switch(
                    checked = notifications,
                    onCheckedChange = {
                        notifications = it
                        prefs.edit().putBoolean("notifications", it).apply()
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text("ABOUT APP", color = settingsPurple, fontSize = 13.sp)

        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = settingsCard)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Discipline Planner", color = Color.White, fontSize = 18.sp)
                Spacer(Modifier.height(5.dp))
                Text("Version 2.0", color = Color.LightGray)
                Text(
                    "Plan your day. Build discipline. Achieve more.",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = { showResetDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFFF7777)
            )
        ) {
            Text("Reset All App Data")
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(message, color = settingsPurple, fontSize = 13.sp)
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = settingsCard,
            title = {
                Text("Reset App Data?", color = Color.White)
            },
            text = {
                Text(
                    "This will permanently delete your saved tasks, timetable and study session count.",
                    color = Color.LightGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        prefs.edit().clear().apply()
                        wakeTime = "06:00 AM"
                        dinnerTime = "09:30 PM"
                        notifications = true
                        message = "App data reset."
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = Color(0xFFFF7777))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}
