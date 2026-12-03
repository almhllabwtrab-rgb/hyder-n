package com.almizan.lawfirm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

object SessionAlarmScheduler {

    fun scheduleDayBeforeAlarm(
        context: Context,
        sessionId: Long,
        sessionDateIso: String,
        alarmTime: String,
        clientName: String,
        court: String,
        requiredNext: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val sessionDate = runCatching { LocalDate.parse(sessionDateIso) }.getOrNull() ?: return
        val timeParts = alarmTime.split(":").mapNotNull { it.toIntOrNull() }
        val hour = timeParts.getOrElse(0) { 20 }
        val minute = timeParts.getOrElse(1) { 0 }

        val triggerDateTime = LocalDateTime.of(sessionDate.minusDays(1), LocalTime.of(hour, minute))
        val triggerMillis = triggerDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (triggerMillis <= System.currentTimeMillis()) return

        val intent = Intent(context, SessionAlarmReceiver::class.java).apply {
            putExtra("SESSION_ID", sessionId)
            putExtra("CLIENT_NAME", clientName)
            putExtra("COURT_NAME", court)
            putExtra("REQUIRED_NEXT", requiredNext)
            putExtra("SESSION_DATE", sessionDateIso)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            sessionId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    fun scheduleDailyWorkVerifier(context: Context) {
        val workRequest = PeriodicWorkRequestBuilder<SessionCheckWorker>(12, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(false).build())
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "almizan_session_verifier",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
