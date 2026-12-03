package com.almizan.lawfirm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.dao.SessionWithCase
import com.almizan.lawfirm.data.local.entity.LegalCaseEntity
import com.almizan.lawfirm.data.local.entity.PaymentEntity

@Composable
fun DashboardScreen(
    cases: List<LegalCaseEntity>,
    sessions: List<SessionWithCase>,
    payments: List<PaymentEntity>,
    onOpenCase: (Long) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenInheritance: () -> Unit
) {
    val totalAgreed = cases.sumOf { it.agreedFee }
    val totalPaid = payments.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("لوحة التحكم القضائية", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("القضايا النشطة", "${cases.size}", Modifier.weight(1f))
                StatCard("الجلسات المجدولة", "${sessions.size}", Modifier.weight(1f))
                StatCard("المحصّل المالي", "${totalPaid.toInt()} / ${totalAgreed.toInt()}", Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = onOpenCalendar, modifier = Modifier.weight(1f)) { Text("التقويم اليومي") }
                FilledTonalButton(onClick = onOpenInheritance, modifier = Modifier.weight(1f)) { Text("حاسبة المواريث") }
            }
        }
        item {
            Text("أقرب الجلسات القادمة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(sessions.take(5)) { item ->
            Card(onClick = { onOpenCase(item.session.caseId) }, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("${item.clientName} — ${item.caseNumber}", fontWeight = FontWeight.Bold)
                    Text("${item.court} | ${item.session.sessionDateIso} (${item.session.sessionTime})")
                    Text("المطلوب: ${item.session.requiredNext}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
