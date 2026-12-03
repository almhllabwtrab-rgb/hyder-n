package com.almizan.lawfirm.alarm

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.almizan.lawfirm.data.local.LawFirmDatabase

class SessionCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val dao = LawFirmDatabase.getInstance(applicationContext).dao()
        val upcoming = dao.getAllAlarmEnabledSessions()
        upcoming.forEach { item ->
            SessionAlarmScheduler.scheduleDayBeforeAlarm(
                context = applicationContext,
                sessionId = item.session.id,
                sessionDateIso = item.session.sessionDateIso,
                alarmTime = item.session.alarmTime,
                clientName = item.clientName,
                court = item.court,
                requiredNext = item.session.requiredNext
            )
        }
        return Result.success()
    }
}
