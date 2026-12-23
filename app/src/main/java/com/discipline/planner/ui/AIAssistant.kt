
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

private val aiBackground = Color(0xFF111322)
private val aiPurple = Color(0xFFB69CFF)
private val aiCard = Color(0xFF202438)

@Composable
fun AIAssistant() {

    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "AI Assistant ✨",
            color = Color.White,
            fontSize = 26.sp
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.size(150.dp),
            shape = RoundedCornerShape(75.dp),
            colors = CardDefaults.cardColors(
                containerColor = aiCard
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("🤖", fontSize = 65.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Hello! How can I help you?",
            color = aiPurple,
            fontSize = 18.sp
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Ask me anything...")
            },
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                message = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Message")
        }
    }
}
