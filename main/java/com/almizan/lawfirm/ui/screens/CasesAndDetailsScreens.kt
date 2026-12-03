package com.almizan.lawfirm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.dao.SessionWithCase
import com.almizan.lawfirm.data.local.entity.*
import com.almizan.lawfirm.domain.InheritanceCalculator
import com.almizan.lawfirm.domain.InheritanceRequest
import com.almizan.lawfirm.util.PdfReportGenerator

@Composable
fun CasesListScreen(
    cases: List<LegalCaseEntity>,
    onSelectCase: (Long) -> Unit,
    onCreateCase: (LegalCaseEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("سجل القضايا", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = { showAdd = true }) { Text("إضافة قضية") }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("بحث برقم القضية أو اسم الموكل") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        val filtered = cases.filter { it.caseNumber.contains(query) || it.clientName.contains(query) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { item ->
                Card(onClick = { onSelectCase(item.id) }, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${item.caseNumber} — ${item.category}", fontWeight = FontWeight.Bold)
                        Text("${item.title}")
                        Text("الموكل (${item.clientRole}): ${item.clientName} | المحكمة: ${item.court}")
                    }
                }
            }
        }
    }

    if (showAdd) {
        var number by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var client by remember { mutableStateOf("") }
        var opponent by remember { mutableStateOf("") }
        var court by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("فتح ملف قضية جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(number, { number = it }, label = { Text("رقم القضية") })
                    OutlinedTextField(title, { title = it }, label = { Text("موضوع الدعوى") })
                    OutlinedTextField(client, { client = it }, label = { Text("اسم الموكل") })
                    OutlinedTextField(opponent, { opponent = it }, label = { Text("اسم الخصم") })
                    OutlinedTextField(court, { court = it }, label = { Text("المحكمة") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (number.isNotBlank() && client.isNotBlank()) {
                        onCreateCase(
                            LegalCaseEntity(
                                caseNumber = number, title = title, category = "مدني",
                                court = court, circuit = "الأولى", clientName = client,
                                clientPhone = "", opponentName = opponent, clientRole = "مدعي",
                                status = "متداولة", agreedFee = 10000.0
                            )
                        )
                        showAdd = false
                    }
                }) { Text("حفظ") }
            }
        )
    }
}

@Composable
fun CaseDetailsScreen(
    legalCase: LegalCaseEntity,
    sessions: List<SessionEntity>,
    payments: List<PaymentEntity>,
    onAddSession: (SessionEntity) -> Unit,
    onAddPayment: (PaymentEntity) -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("${legalCase.caseNumber}: ${legalCase.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("${legalCase.court} — ${legalCase.circuit}")
        Spacer(Modifier.height(8.dp))
        Button(onClick = { PdfReportGenerator.generateAndShareCasePdf(context, legalCase, sessions, payments) }) {
            Text("تصدير تقرير القضية PDF")
        }
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("سجل الجلسات") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("الأتعاب والمالية") })
        }
        when (tab) {
            0 -> SessionLogScreen(legalCase.id, sessions, onAddSession)
            1 -> FinancialLedgerScreen(legalCase, payments, onAddPayment)
        }
    }
}

@Composable
fun SessionLogScreen(caseId: Long, sessions: List<SessionEntity>, onAddSession: (SessionEntity) -> Unit) {
    var date by remember { mutableStateOf("2026-12-15") }
    var happened by remember { mutableStateOf("") }
    var required by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            OutlinedTextField(date, { date = it }, label = { Text("تاريخ الجلسة (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(happened, { happened = it }, label = { Text("ما تم في الجلسة") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(required, { required = it }, label = { Text("المطلوب للجلسة القادمة") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Button(onClick = {
                if (happened.isNotBlank()) {
                    onAddSession(SessionEntity(caseId = caseId, sessionDateIso = date, sessionTime = "09:30", whatHappened = happened, requiredNext = required))
                    happened = ""; required = ""
                }
            }) { Text("تسجيل الجلسة وجدولة المنبه") }
        }
        items(sessions) { s ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${s.sessionDateIso} | تنبيه قبلها بيوم: ${s.alarmTime}", fontWeight = FontWeight.Bold)
                    Text("ما تم: ${s.whatHappened}")
                    Text("المطلوب: ${s.requiredNext}")
                }
            }
        }
    }
}

@Composable
fun FinancialLedgerScreen(legalCase: LegalCaseEntity, payments: List<PaymentEntity>, onAddPayment: (PaymentEntity) -> Unit) {
    val paid = payments.sumOf { it.amount }
    val remaining = (legalCase.agreedFee - paid).coerceAtLeast(0.0)
    var amountText by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("المتفق عليه: ${legalCase.agreedFee} | المدفوع: $paid | المتبقي: $remaining", fontWeight = FontWeight.Bold)
            OutlinedTextField(amountText, { amountText = it }, label = { Text("مبلغ الدفعة الجديدة") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (amt > 0) {
                    onAddPayment(PaymentEntity(caseId = legalCase.id, amount = amt, paymentDateIso = "2026-12-03", method = "تحويل بنكي"))
                    amountText = ""
                }
            }) { Text("تسجيل دفعة مالية") }
        }
        items(payments) { p ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${p.amount} — ${p.method} (${p.paymentDateIso})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DailyCalendarScreen(sessions: List<SessionWithCase>) {
    var selectedDate by remember { mutableStateOf("2026-12-04") }
    val daySessions = sessions.filter { it.session.sessionDateIso == selectedDate }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("التقويم اليومي للجلسات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(selectedDate, { selectedDate = it }, label = { Text("تاريخ اليوم (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(daySessions) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${item.session.sessionTime} — ${item.clientName}", fontWeight = FontWeight.Bold)
                        Text("${item.court} | المطلوب: ${item.session.requiredNext}")
                    }
                }
            }
        }
    }
}

@Composable
fun InheritanceScreen() {
    var estate by remember { mutableStateOf("240000") }
    var sons by remember { mutableStateOf("1") }
    var daughters by remember { mutableStateOf("1") }
    var hasWife by remember { mutableStateOf(true) }
    var hasMother by remember { mutableStateOf(true) }

    val results = InheritanceCalculator.calculate(
        InheritanceRequest(
            netEstate = estate.toDoubleOrNull() ?: 0.0,
            deceasedIsMale = true,
            wives = if (hasWife) 1 else 0,
            hasMother = hasMother,
            sons = sons.toIntOrNull() ?: 0,
            daughters = daughters.toIntOrNull() ?: 0
        )
    )

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("حاسبة المواريث الشرعية", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { OutlinedTextField(estate, { estate = it }, label = { Text("صافي التركة") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(sons, { sons = it }, label = { Text("الأبناء") }, modifier = Modifier.weight(1f))
                OutlinedTextField(daughters, { daughters = it }, label = { Text("البنات") }, modifier = Modifier.weight(1f))
            }
        }
        items(results) { h ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${h.name} (${h.count}) — ${h.shareDescription}", fontWeight = FontWeight.Bold)
                    Text("النصيب المالي: ${"%.2f".format(h.totalAmount)}")
                }
            }
        }
    }
}
