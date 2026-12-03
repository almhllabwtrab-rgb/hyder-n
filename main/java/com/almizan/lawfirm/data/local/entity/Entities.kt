package com.almizan.lawfirm.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class LegalCaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseNumber: String,
    val title: String,
    val category: String, // مدني، جنائي، تجاري، أحوال شخصية...
    val court: String,
    val circuit: String,
    val clientName: String,
    val clientPhone: String,
    val opponentName: String,
    val clientRole: String, // مدعي / مدعى عليه
    val status: String,
    val agreedFee: Double,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = LegalCaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val sessionDateIso: String, // YYYY-MM-DD
    val sessionTime: String,    // HH:mm
    val whatHappened: String,   // ما تم في الجلسة
    val requiredNext: String,   // المطلوب للجلسة القادمة
    val nextSessionDateIso: String? = null,
    val alarmEnabled: Boolean = true,
    val alarmTime: String = "20:00" // 8:00 PM day before
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = LegalCaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val amount: Double,
    val paymentDateIso: String,
    val method: String,
    val notes: String = ""
)

@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = LegalCaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val title: String,
    val kind: String,
    val fileUri: String,
    val mimeType: String,
    val addedAtIso: String
)
