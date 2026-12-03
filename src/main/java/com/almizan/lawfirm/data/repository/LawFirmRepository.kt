package com.almizan.lawfirm.data.repository

import android.content.Context
import com.almizan.lawfirm.alarm.SessionAlarmScheduler
import com.almizan.lawfirm.data.local.LawFirmDatabase
import com.almizan.lawfirm.data.local.entity.*

class LawFirmRepository(private val context: Context) {
    private val dao = LawFirmDatabase.getInstance(context).dao()

    val allCases = dao.observeAllCases()
    val allSessionsWithCase = dao.observeAllSessionsWithCase()
    val allPayments = dao.observeAllPayments()

    fun observeCase(caseId: Long) = dao.observeCaseById(caseId)
    fun observeCaseSessions(caseId: Long) = dao.observeSessionsForCase(caseId)
    fun observeCasePayments(caseId: Long) = dao.observePaymentsForCase(caseId)
    fun observeCaseDocuments(caseId: Long) = dao.observeDocumentsForCase(caseId)

    suspend fun addCase(legalCase: LegalCaseEntity): Long = dao.insertCase(legalCase)

    suspend fun addSessionWithAlarm(
        session: SessionEntity,
        clientName: String,
        court: String
    ): Long {
        val id = dao.insertSession(session)
        if (session.alarmEnabled) {
            SessionAlarmScheduler.scheduleDayBeforeAlarm(
                context = context,
                sessionId = id,
                sessionDateIso = session.sessionDateIso,
                alarmTime = session.alarmTime,
                clientName = clientName,
                court = court,
                requiredNext = session.requiredNext
            )
        }
        return id
    }

    suspend fun addPayment(payment: PaymentEntity) = dao.insertPayment(payment)
    suspend fun addDocument(doc: DocumentEntity) = dao.insertDocument(doc)
}
