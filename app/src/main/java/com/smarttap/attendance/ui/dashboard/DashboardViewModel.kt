package com.smarttap.attendance.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarttap.attendance.data.repository.StudentRepository
import com.smarttap.attendance.data.repository.ViolationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val studentRepository: StudentRepository,
    private val violationRepository: ViolationRepository
) : ViewModel() {

    private val selectedClassFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        selectedClassFlow,
        studentRepository.observeActiveStudents(),
        violationRepository.observeStudentPoints()
    ) { selectedClass, students, points ->
        val pointMap = points.associateBy { it.studentId }
        val availableClasses = students.map { it.className }.distinct().sorted()
        val filteredStudents = students.filter { student ->
            selectedClass == null || student.className == selectedClass
        }
        val items = filteredStudents.map { student ->
            DashboardStudentItem(
                studentId = student.id,
                name = student.name,
                className = student.className,
                totalPoints = pointMap[student.id]?.totalPoints ?: 0
            )
        }.sortedWith(
            compareByDescending<DashboardStudentItem> { it.totalPoints }
                .thenBy { it.name.lowercase() }
        )
        DashboardUiState(
            students = items,
            selectedClass = selectedClass,
            availableClasses = availableClasses,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun selectClass(className: String?) {
        selectedClassFlow.value = className
    }
}





