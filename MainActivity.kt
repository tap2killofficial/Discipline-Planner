
package com.discipline.planner

import com.discipline.planner.ui.Timetable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF10121B)
private val CardColor = Color(0xFF202438)
private val Accent = Color(0xFFB69CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PlannerApp()
            }
        }
    }
}

@Composable
fun PlannerApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf("Home", "Timetable", "Tasks", "Progress")

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = CardColor
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {},
                        label = { Text(title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = Color(0xFF38304F),
                            unselectedTextColor = Color.LightGray
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
                .padding(20.dp)
        ) {
            when (selectedTab) {
                0 -> Dashboard()
                1 -> TimetableScreen()
                2 -> TasksScreen()
                3 -> ProgressScreen()
            }
        }
    }
}

@Composable
fun Dashboard() {
    Text("DISCIPLINE PLANNER", color = Accent)
    Spacer(Modifier.height(20.dp))

    Text(
        "Welcome Back!",
        color = Color.White,
        fontSize = 29.sp
    )

    Text(
        "Make today count.",
        color = Color.LightGray
    )

    Spacer(Modifier.height(25.dp))

    PlannerCard("Today's Progress", "65% Completed")

    Spacer(Modifier.height(15.dp))

    PlannerCard("Today's Goal", "Stay focused and consistent")

    Spacer(Modifier.height(15.dp))

    PlannerCard("Daily Motivation", "Small steps. Big results.")
}

@Composable
fun TimetableScreen() {
    Text("Weekly Timetable", color = Color.White, fontSize = 26.sp)
    Spacer(Modifier.height(20.dp))

    listOf(
        "Monday" to "Math • Physics • Computer Class",
        "Tuesday" to "Chemistry • English • Self Study",
        "Wednesday" to "Math • Computer Class",
        "Thursday" to "Physics • Chemistry",
        "Friday" to "Math • Computer Class",
        "Saturday" to "Revision • Practice",
        "Sunday" to "Weekly Review"
    ).forEach { (day, activity) ->
        PlannerCard(day, activity)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun TasksScreen() {
    Text("My Tasks", color = Color.White, fontSize = 26.sp)
    Spacer(Modifier.height(20.dp))

    listOf(
        "Study Mathematics",
        "Study Physics",
        "Study Chemistry",
        "Practice Coding",
        "Read a Book"
    ).forEach { task ->
        var completed by remember { mutableStateOf(false) }

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(
                checked = completed,
                onCheckedChange = { completed = it }
            )
            Text(
                task,
                color = Color.White
            )
        }
    }
}

@Composable
fun ProgressScreen() {
    Text("My Progress", color = Color.White, fontSize = 26.sp)
    Spacer(Modifier.height(20.dp))
    PlannerCard("Weekly Performance", "Keep improving every day!")
}

@Composable
fun PlannerCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Accent, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = Color.White, fontSize = 14.sp)
        }
    }
}
