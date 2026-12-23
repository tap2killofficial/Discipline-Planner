
package com.discipline.planner

import com.discipline.planner.ui.Settings
import com.google.firebase.FirebaseApp
import android.util.Log
import com.discipline.planner.ui.AIAssistant
import com.discipline.planner.ui.WaterReminder
import com.discipline.planner.ui.MusicPlayer
import com.discipline.planner.ui.StudyTimer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.discipline.planner.ui.Progress
import com.discipline.planner.ui.Tasks
import com.discipline.planner.ProgressNotificationScheduler
import com.discipline.planner.ui.Timetable
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck

private val Background = Color(0xFF10121B)
private val CardColor = Color(0xFF202438)
private val Accent = Color(0xFFB69CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        val firebaseAppCheck = FirebaseAppCheck.getInstance()
firebaseAppCheck.installAppCheckProviderFactory(
    DebugAppCheckProviderFactory.getInstance()
)

    
        ProgressNotificationScheduler.scheduleBoth(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    if (
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        requestPermissions(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            100
        )
    }
}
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

    val tabs = listOf(
    "Home",
    "Timetable",
    "Tasks",
    "Timer",
    "Progress",
    "Settings",
    "Water",
    "Music",
    "AI Assistant"
)
    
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
    1 -> Timetable()
    2 -> Tasks()
    3 -> StudyTimer()
    4 -> Progress()
    5 -> Settings()
    6 -> WaterReminder()
    7 -> MusicPlayer()
    8 -> AIAssistant()
}
        }
    }
}


@Composable
fun Dashboard() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val prefs = remember {
        context.getSharedPreferences("planner_data", android.content.Context.MODE_PRIVATE)
    }

    val savedTasks = prefs.getString("tasks", "[]") ?: "[]"

    val taskData = remember(savedTasks) {
        try {
            val array = org.json.JSONArray(savedTasks)
            val total = array.length()
            var completed = 0

            for (i in 0 until total) {
                if (array.getJSONObject(i).optBoolean("completed")) {
                    completed++
                }
            }

            Pair(completed, total)
        } catch (e: Exception) {
            Pair(0, 0)
        }
    }

    val progress = if (taskData.second > 0) {
        taskData.first.toFloat() / taskData.second
    } else {
        0f
    }

    val hour = java.util.Calendar.getInstance()
        .get(java.util.Calendar.HOUR_OF_DAY)

    val greeting = when {
        hour < 12 -> "Good Morning!"
        hour < 17 -> "Good Afternoon!"
        else -> "Good Evening!"
    }

    val today = java.text.SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        java.util.Locale.getDefault()
    ).format(java.util.Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
    ) {
        Text(
            "DISCIPLINE PLANNER",
            color = Accent,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(today, color = Color.LightGray, fontSize = 13.sp)

        Spacer(Modifier.height(18.dp))

        Text(
            greeting,
            color = Color.White,
            fontSize = 30.sp
        )

        Text(
            "Make today count.",
            color = Color.LightGray,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardColor
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Today's Progress",
                        color = Accent,
                        fontSize = 19.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "${taskData.first} of ${taskData.second} tasks",
                        color = Color.White,
                        fontSize = 16.sp
                    )

                    Text(
                        "Keep going!",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier.size(85.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        color = Accent,
                        trackColor = Color(0xFF393D50),
                        strokeWidth = 8.dp
                    )

                    Text(
                        "${(progress * 100).toInt()}%",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        PlannerCard(
            "Today's Goal",
            "Stay focused and consistent."
        )

        Spacer(Modifier.height(16.dp))

        PlannerCard(
            "Daily Motivation",
            "Small steps. Big results."
        )

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardColor
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "Your Daily Reminder",
                    color = Accent,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Discipline is choosing what you want most over what you want now.",
                    color = Color.White,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun PlannerCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Accent, fontSize = 18.sp)

            Spacer(Modifier.height(8.dp))

            Text(subtitle, color = Color.White, fontSize = 15.sp)
        }
    }
}
