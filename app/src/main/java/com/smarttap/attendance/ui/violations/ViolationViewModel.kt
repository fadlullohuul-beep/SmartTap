package com.smarttap.attendance.ui.violations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarttap.attendance.data.repository.StudentRepository
import com.smarttap.attendance.data.repository.ViolationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ViolationViewModel @Inject constructor(
    private val studentRepository: StudentRepository,
    private val violationRepository: ViolationRepository
) : ViewModel() {

    private val selectedStudentId = MutableStateFlow<Long?>(null)
    private val messageFlow = MutableStateFlow<String?>(null)
    private val savingFlow = MutableStateFlow(false)

    private val studentOptionsFlow = studentRepository.observeActiveStudents()
        .map { students ->
            students.sortedBy { it.name.lowercase() }
                .map { student ->
                    ViolationStudentOption(
                        id = student.id,
                        name = student.name,
                        className = student.className
                    )
                }
        }

    private val recordItemsFlow = selectedStudentId.flatMapLatest { studentId ->
        if (studentId == null) {
            flowOf(emptyList())
        } else {
            violationRepository.observeStudentViolations(studentId).map { records ->
                records.map {
                    ViolationRecordItem(
                        id = it.id,
                        name = it.violationName,
                        points = it.points,
                        createdAt = it.createdAt
                    )
                }
            }
        }
    }

    val uiState: StateFlow<ViolationUiState> = combine(
        studentOptionsFlow,
        selectedStudentId,
        recordItemsFlow,
        savingFlow,
        messageFlow
    ) { students, selectedId, records, isSaving, message ->
        ViolationUiState(
            students = students,
            selectedStudentId = selectedId,
            records = records,
            isSaving = isSaving,
            message = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ViolationUiState()
    )

    fun selectStudent(studentId: Long) {
        selectedStudentId.value = studentId
        messageFlow.value = null
    }

    fun clearMessage() {
        messageFlow.value = null
    }

    fun addViolation(name: String, points: Int) {
        val studentId = selectedStudentId.value ?: return
        viewModelScope.launch {
            savingFlow.value = true
            violationRepository.addViolation(studentId, null, name, points)
            messageFlow.value = "Pelanggaran ditambahkan (${points} poin)"
            savingFlow.value = false
        }
    }
}


