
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
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.ai.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.launch

private val aiPurple = Color(0xFFB69CFF)
private val aiCard = Color(0xFF202438)

data class ChatMessage(
    val message: String,
    val isUser: Boolean
)

@Composable
fun AIAssistant() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                "Hello! 👋 আমি তোমার personal AI Assistant. কীভাবে সাহায্য করতে পারি?",
                false
            )
        )
    }

    val chat = remember {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel("gemini-2.5-flash").startChat()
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
            "Powered by Gemini",
            color = aiPurple,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { item ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        if (item.isUser) Arrangement.End
                        else Arrangement.Start
                ) {
                    Surface(
                        color = if (item.isUser)
                            Color(0xFF55447D)
                        else aiCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Text(
                            item.message,
                            color = Color.White,
                            modifier = Modifier.padding(14.dp),
                            fontSize = 15.sp
                        )
                    }
                }
            }

            if (loading) {
                item {
                    Text(
                        "Gemini is thinking...",
                        color = aiPurple
                    )
                }
            }
        }

        if (error.isNotEmpty()) {
            Text(error, color = Color.Red, fontSize = 12.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask anything...") },
                shape = RoundedCornerShape(18.dp),
                maxLines = 3,
                enabled = !loading
            )

            Spacer(Modifier.width(8.dp))

            Button(
                enabled = input.isNotBlank() && !loading,
                onClick = {
                    val question = input.trim()
                    input = ""

                    messages.add(ChatMessage(question, true))
                    loading = true
                    error = ""

                    scope.launch {
                        try {
                            val response = chat.sendMessage(question)
                            messages.add(
                                ChatMessage(
                                    response.text ?: "No response received.",
                                    false
                                )
                            )
                        } catch (e: Exception) {
                            error = "Error: ${e.localizedMessage ?: "Please try again."}"
                        } finally {
                            loading = false
                        }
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
