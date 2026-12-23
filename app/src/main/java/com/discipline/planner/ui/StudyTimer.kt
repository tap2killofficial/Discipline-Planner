
package com.discipline.planner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun StudyTimer() {

    var seconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var studyMode by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }
        if (seconds == 0) running = false
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "FOCUS SESSION",
            color = Color(0xFFB69CFF),
            fontSize = 16.sp
        )

        Spacer(Modifier.height(30.dp))

        Text(
            if (studyMode) "Study Time" else "Break Time",
            color = Color.White,
            fontSize = 25.sp
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "%02d:%02d".format(seconds / 60, seconds % 60),
            color = Color.White,
            fontSize = 60.sp
        )

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = { running = !running },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8E72E8)
            )
        ) {
            Text(if (running) "Pause" else "Start")
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                running = false
                seconds = if (studyMode) 25 * 60 else 5 * 60
            }
        ) {
            Text("Reset")
        }

        Spacer(Modifier.height(15.dp))

        TextButton(
            onClick = {
                running = false
                studyMode = !studyMode
                seconds = if (studyMode) 25 * 60 else 5 * 60
            }
        ) {
            Text("Switch Study / Break")
        }
    }
}
