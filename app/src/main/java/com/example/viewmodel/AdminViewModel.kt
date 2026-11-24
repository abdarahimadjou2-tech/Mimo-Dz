package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.model.Report
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: FirestoreRepository
) : ViewModel() {

    val reportsState: StateFlow<UiState<List<Report>>> = repository.observeAllReports()
        .map<List<Report>, UiState<List<Report>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "تعذر تحميل البلاغات"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _adminMessage = MutableStateFlow<String?>(null)
    val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

    fun clearMessage() {
        _adminMessage.value = null
    }

    fun resolveAndDelete(report: Report) {
        viewModelScope.launch {
            val res = repository.resolveReportAndDeleteContent(report)
            _adminMessage.value = if (res.isSuccess) {
                "تم حذف المحتوى وإغلاق البلاغ"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تنفيذ الإجراء"
            }
        }
    }

    fun dismissReport(reportId: String) {
        viewModelScope.launch {
            val res = repository.dismissReport(reportId)
            _adminMessage.value = if (res.isSuccess) {
                "تم تجاهل البلاغ"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تجاهل البلاغ"
            }
        }
    }

    fun suspendUser(targetUid: String) {
        viewModelScope.launch {
            val res = repository.suspendUser(targetUid, true)
            _adminMessage.value = if (res.isSuccess) {
                "تم تعليق حساب المستخدم"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تعليق الحساب"
            }
        }
    }
}
