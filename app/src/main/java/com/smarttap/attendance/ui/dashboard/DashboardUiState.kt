package com.smarttap.attendance.ui.dashboard

data class DashboardUiState(
    val students: List<DashboardStudentItem> = emptyList(),
    val selectedClass: String? = null,
    val availableClasses: List<String> = emptyList(),
    val isLoading: Boolean = true
)

data class DashboardStudentItem(
    val studentId: Long,
    val name: String,
    val className: String,
    val totalPoints: Int
)





