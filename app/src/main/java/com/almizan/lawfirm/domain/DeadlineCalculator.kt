package com.almizan.lawfirm.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class DeadlineResult(
    val judgmentDate: LocalDate,
    val deadlineDate: LocalDate,
    val reminderDate: LocalDate,
    val daysRemaining: Long,
    val statusLabel: String
)

object DeadlineCalculator {
    fun calculate(
        judgmentDate: LocalDate,
        procedureDays: Long,
        reminderBeforeDays: Long,
        today: LocalDate = LocalDate.now()
    ): DeadlineResult {
        val deadline = judgmentDate.plusDays(procedureDays)
        val reminder = deadline.minusDays(reminderBeforeDays)
        val remaining = ChronoUnit.DAYS.between(today, deadline)
        val status = when {
            remaining < 0 -> "منتهية"
            remaining <= reminderBeforeDays -> "قاربت على الانتهاء"
            else -> "سارية"
        }
        return DeadlineResult(judgmentDate, deadline, reminder, remaining, status)
    }
}
