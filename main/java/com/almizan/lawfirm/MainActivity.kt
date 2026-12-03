package com.almizan.lawfirm

import android.app.Application
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.almizan.lawfirm.alarm.SessionAlarmScheduler
import com.almizan.lawfirm.ui.screens.*
import com.almizan.lawfirm.ui.theme.AlMizanTheme
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel
import com.almizan.lawfirm.util.BiometricHelper

class AlMizanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionAlarmScheduler.scheduleDailyWorkVerifier(this)
    }
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlMizanTheme {
                var unlocked by remember { mutableStateOf(false) }
                if (!unlocked) {
                    SplashScreen(
                        onUnlockRequested = {
                            BiometricHelper.authenticate(
                                activity = this,
                                title = getString(R.string.biometric_title),
                                subtitle = getString(R.string.biometric_subtitle),
                                onSuccess = { unlocked = true },
                                onError = {}
                            )
                        }
                    )
                } else {
                    MainAppShell()
                }
            }
        }
    }
}

@Composable
private fun MainAppShell(vm: LawFirmViewModel = viewModel()) {
    var route by remember { mutableStateOf("dashboard") }
    var selectedCaseId by remember { mutableStateOf<Long?>(null) }

    val cases by vm.cases.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val payments by vm.payments.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = route == "dashboard", onClick = { route = "dashboard" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("الرئيسية") })
                NavigationBarItem(selected = route == "calendar", onClick = { route = "calendar" }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("التقويم") })
                NavigationBarItem(selected = route == "cases", onClick = { route = "cases" }, icon = { Icon(Icons.Default.Folder, null) }, label = { Text("القضايا") })
                NavigationBarItem(selected = route == "inheritance", onClick = { route = "inheritance" }, icon = { Icon(Icons.Default.Calculate, null) }, label = { Text("المواريث") })
            }
        }
    ) { padding ->
        Surface(modifier = Modifier.padding(padding)) {
            when (route) {
                "dashboard" -> DashboardScreen(
                    cases = cases,
                    sessions = sessions,
                    payments = payments,
                    onOpenCase = { id -> selectedCaseId = id; route = "details" },
                    onOpenCalendar = { route = "calendar" },
                    onOpenInheritance = { route = "inheritance" }
                )
                "calendar" -> DailyCalendarScreen(sessions)
                "cases" -> CasesListScreen(
                    cases = cases,
                    onSelectCase = { id -> selectedCaseId = id; route = "details" },
                    onCreateCase = { vm.saveCase(it) }
                )
                "details" -> {
                    val c = cases.find { it.id == selectedCaseId }
                    if (c != null) {
                        val caseSessions by vm.observeSessions(c.id).collectAsState(emptyList())
                        val casePayments by vm.observePayments(c.id).collectAsState(emptyList())
                        CaseDetailsScreen(
                            legalCase = c,
                            sessions = caseSessions,
                            payments = casePayments,
                            onAddSession = { vm.saveSession(it, c.clientName, c.court) },
                            onAddPayment = { vm.savePayment(it) }
                        )
                    }
                }
                "inheritance" -> InheritanceScreen()
            }
        }
    }
}
