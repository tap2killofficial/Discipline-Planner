package com.discipline.planner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.AlarmManager
import android.app.PendingIntent
import org.json.JSONArray
import java.util.Calendar

class ProgressNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val prefs = context.getSharedPreferences(
            "planner_data",
            Context.MODE_PRIVATE
        )

        val saved = prefs.getString("tasks", "[]") ?: "[]"
        val tasks = JSONArray(saved)

        var completed = 0
        var pending = 0

        for (i in 0 until tasks.length()) {
            if (tasks.getJSONObject(i).optBoolean("completed")) {
                completed++
            } else {
                pending++
            }
        }

        Reminder.show(
            context,
            "Daily Progress Report",
            "$completed tasks completed • $pending tasks pending"
        )

        val hour = intent.getIntExtra("hour", 13)
        ProgressNotificationScheduler.scheduleNext(context, hour)
    }
}

object ProgressNotificationScheduler {

    fun scheduleBoth(context: Context) {
        scheduleNext(context, 13)
        scheduleNext(context, 21)
    }

    fun scheduleNext(context: Context, hour: Int) {

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(
            context,
            ProgressNotificationReceiver::class.java
        ).apply {
            putExtra("hour", hour)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            hour,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}
