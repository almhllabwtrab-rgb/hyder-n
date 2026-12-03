package com.almizan.lawfirm.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.almizan.lawfirm.R
import com.almizan.lawfirm.data.local.LawFirmDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SessionAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val sessions = LawFirmDatabase.getInstance(context).dao().getAllAlarmEnabledSessions()
                sessions.forEach { item ->
                    SessionAlarmScheduler.scheduleDayBeforeAlarm(
                        context = context,
                        sessionId = item.session.id,
                        sessionDateIso = item.session.sessionDateIso,
                        alarmTime = item.session.alarmTime,
                        clientName = item.clientName,
                        court = item.court,
                        requiredNext = item.session.requiredNext
                    )
                }
            }
            return
        }

        val sessionId = intent.getLongExtra("SESSION_ID", 0L)
        val clientName = intent.getStringExtra("CLIENT_NAME") ?: "موكل"
        val court = intent.getStringExtra("COURT_NAME") ?: "المحكمة"
        val requiredNext = intent.getStringExtra("REQUIRED_NEXT") ?: "مراجعة ملف القضية"
        val sessionDate = intent.getStringExtra("SESSION_DATE") ?: ""

        val alarmActivityIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("CLIENT_NAME", clientName)
            putExtra("COURT_NAME", court)
            putExtra("REQUIRED_NEXT", requiredNext)
            putExtra("SESSION_DATE", sessionDate)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            sessionId.toInt(),
            alarmActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "almizan_session_alarm"
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

        val channel = NotificationChannel(
            channelId,
            context.getString(R.string.alarm_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.alarm_channel_desc)
            setSound(
                alarmSound,
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
            )
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("تنبيه جلسة غداً — $clientName")
            .setContentText("$court | المطلوب: $requiredNext")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .build()

        nm.notify(sessionId.toInt(), notification)
        context.startActivity(alarmActivityIntent)
    }
}
