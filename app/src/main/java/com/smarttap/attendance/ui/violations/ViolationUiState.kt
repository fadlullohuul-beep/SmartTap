package com.smarttap.attendance.ui.violations

import java.time.LocalDateTime

data class ViolationUiState(
    val students: List<ViolationStudentOption> = emptyList(),
    val selectedStudentId: Long? = null,
    val records: List<ViolationRecordItem> = emptyList(),
    val isSaving: Boolean = false,
    val message: String? = null
)

data class ViolationStudentOption(
    val id: Long,
    val name: String,
    val className: String
)

data class ViolationRecordItem(
    val id: Long,
    val name: String,
    val points: Int,
    val createdAt: LocalDateTime
)





