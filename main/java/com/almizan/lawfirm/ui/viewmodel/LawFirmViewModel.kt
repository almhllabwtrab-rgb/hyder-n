package com.almizan.lawfirm.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.almizan.lawfirm.data.local.entity.*
import com.almizan.lawfirm.data.repository.LawFirmRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LawFirmViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = LawFirmRepository(application)

    val cases = repo.allCases.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sessions = repo.allSessionsWithCase.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val payments = repo.allPayments.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeCase(id: Long) = repo.observeCase(id)
    fun observeSessions(caseId: Long) = repo.observeCaseSessions(caseId)
    fun observePayments(caseId: Long) = repo.observeCasePayments(caseId)
    fun observeDocuments(caseId: Long) = repo.observeCaseDocuments(caseId)

    fun saveCase(legalCase: LegalCaseEntity) = viewModelScope.launch { repo.addCase(legalCase) }

    fun saveSession(session: SessionEntity, clientName: String, court: String) = viewModelScope.launch {
        repo.addSessionWithAlarm(session, clientName, court)
    }

    fun savePayment(payment: PaymentEntity) = viewModelScope.launch { repo.addPayment(payment) }
    fun saveDocument(doc: DocumentEntity) = viewModelScope.launch { repo.addDocument(doc) }
}
