
package com.discipline.planner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val aiPurple = Color(0xFFB69CFF)
private val aiCard = Color(0xFF202438)

data class ChatMessage(
    val message: String,
    val isUser: Boolean
)

@Composable
fun AIAssistant() {

    var input by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                "Hello! 👋 I'm your personal assistant. How can I help you?",
                false
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111322))
            .padding(12.dp)
    ) {

        Text(
            "AI Assistant ✨",
            color = Color.White,
            fontSize = 25.sp
        )

        Text(
            "Your personal companion",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(messages) { chat ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        if (chat.isUser)
                            Arrangement.End
                        else
                            Arrangement.Start
                ) {

                    Surface(
                        color = if (chat.isUser)
                            Color(0xFF55447D)
                        else
                            aiCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {

                        Text(
                            text = chat.message,
                            color = Color.White,
                            modifier = Modifier.padding(14.dp),
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Ask something...")
                },
                shape = RoundedCornerShape(18.dp),
                maxLines = 3
            )

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = {
                    val question = input.trim()

                    if (question.isNotEmpty()) {
                        messages.add(
                            ChatMessage(question, true)
                        )

                        messages.add(
                            ChatMessage(
                                "I received your message! AI response feature is coming soon. ✨",
                                false
                            )
                        )

                        input = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = aiPurple
                )
            ) {
                Text("Send", color = Color.Black)
            }
        }
    }
}
