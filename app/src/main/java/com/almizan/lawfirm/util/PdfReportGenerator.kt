package com.almizan.lawfirm.util

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.almizan.lawfirm.data.local.entity.LegalCaseEntity
import com.almizan.lawfirm.data.local.entity.PaymentEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {
    fun generateAndShareCasePdf(
        context: Context,
        legalCase: LegalCaseEntity,
        sessions: List<SessionEntity>,
        payments: List<PaymentEntity>
    ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true; textAlign = Paint.Align.RIGHT }
        val bodyPaint = Paint().apply { textSize = 12f; textAlign = Paint.Align.RIGHT }

        var y = 60f
        val xRight = 545f

        canvas.drawText("تقرير ملف القضية رقم: ${legalCase.caseNumber}", xRight, y, titlePaint)
        y += 30f
        canvas.drawText("الموضوع: ${legalCase.title}", xRight, y, bodyPaint); y += 22f
        canvas.drawText("الموكل (${legalCase.clientRole}): ${legalCase.clientName}", xRight, y, bodyPaint); y += 22f
        canvas.drawText("الخصم: ${legalCase.opponentName}", xRight, y, bodyPaint); y += 22f
        canvas.drawText("المحكمة / الدائرة: ${legalCase.court} - ${legalCase.circuit}", xRight, y, bodyPaint); y += 32f

        val totalPaid = payments.sumOf { it.amount }
        canvas.drawText("الأتعاب المتفق عليها: ${legalCase.agreedFee} | المدفوع: $totalPaid", xRight, y, titlePaint)
        y += 30f

        canvas.drawText("سجل الجلسات:", xRight, y, titlePaint); y += 24f
        sessions.take(10).forEach { s ->
            canvas.drawText("${s.sessionDateIso}: ${s.whatHappened}", xRight, y, bodyPaint); y += 18f
            canvas.drawText("المطلوب للقادمة: ${s.requiredNext}", xRight, y, bodyPaint); y += 24f
        }

        doc.finishPage(page)

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val pdfFile = File(dir, "case_${legalCase.id}_report.pdf")
        FileOutputStream(pdfFile).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة تقرير القضية PDF"))
    }
}
