
package com.discipline.planner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Settings() {

    var wakeTime by remember { mutableStateOf("06:00 AM") }
    var dinnerTime by remember { mutableStateOf("09:30 PM") }
    var notifications by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {

        Text(
            "Settings",
            color = Color.White,
            fontSize = 28.sp
        )

        Spacer(Modifier.height(25.dp))

        Text("Daily Routine", color = Color(0xFFB69CFF))

        Spacer(Modifier.height(15.dp))

        OutlinedTextField(
            value = wakeTime,
            onValueChange = { wakeTime = it },
            label = { Text("Wake-up Time") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = dinnerTime,
            onValueChange = { dinnerTime = it },
            label = { Text("Dinner Time") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Notifications", color = Color.White)

            Switch(
                checked = notifications,
                onCheckedChange = { notifications = it }
            )
        }

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF25283A)
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Discipline Planner", color = Color.White)
                Text("Version 2.0", color = Color.LightGray)
            }
        }
    }
}
