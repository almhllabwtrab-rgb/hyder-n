package com.almizan.lawfirm.data.local.dao

import androidx.room.*
import com.almizan.lawfirm.data.local.entity.*
import kotlinx.coroutines.flow.Flow

data class SessionWithCase(
    @Embedded val session: SessionEntity,
    val caseNumber: String,
    val clientName: String,
    val court: String,
    val circuit: String
)

@Dao
interface LawFirmDao {
    @Query("SELECT * FROM cases ORDER BY createdAt DESC")
    fun observeAllCases(): Flow<List<LegalCaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    fun observeCaseById(caseId: Long): Flow<LegalCaseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(item: LegalCaseEntity): Long

    @Update
    suspend fun updateCase(item: LegalCaseEntity)

    @Delete
    suspend fun deleteCase(item: LegalCaseEntity)

    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY sessionDateIso DESC")
    fun observeSessionsForCase(caseId: Long): Flow<List<SessionEntity>>

    @Query("""
        SELECT s.*, c.caseNumber, c.clientName, c.court, c.circuit
        FROM sessions s INNER JOIN cases c ON s.caseId = c.id
        ORDER BY s.sessionDateIso ASC
    """)
    fun observeAllSessionsWithCase(): Flow<List<SessionWithCase>>

    @Query("""
        SELECT s.*, c.caseNumber, c.clientName, c.court, c.circuit
        FROM sessions s INNER JOIN cases c ON s.caseId = c.id
        WHERE s.alarmEnabled = 1
    """)
    suspend fun getAllAlarmEnabledSessions(): List<SessionWithCase>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Query("SELECT * FROM payments WHERE caseId = :caseId ORDER BY paymentDateIso DESC")
    fun observePaymentsForCase(caseId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY paymentDateIso DESC")
    fun observeAllPayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY id DESC")
    fun observeDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity): Long

    // Snapshot export helpers for Encrypted Backup
    @Query("SELECT * FROM cases")
    suspend fun getAllCasesSnapshot(): List<LegalCaseEntity>

    @Query("SELECT * FROM sessions")
    suspend fun getAllSessionsSnapshot(): List<SessionEntity>

    @Query("SELECT * FROM payments")
    suspend fun getAllPaymentsSnapshot(): List<PaymentEntity>

    @Query("SELECT * FROM documents")
    suspend fun getAllDocumentsSnapshot(): List<DocumentEntity>
}
