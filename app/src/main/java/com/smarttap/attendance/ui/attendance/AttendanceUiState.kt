package com.smarttap.attendance.ui.attendance

import com.smarttap.attendance.data.local.entity.AttendanceRecordEntity
import com.smarttap.attendance.data.local.entity.AttendanceStatus
import com.smarttap.attendance.data.local.entity.StudentEntity
import java.time.LocalDate
import java.time.LocalTime

data class AttendanceUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val rows: List<AttendanceStudentRow> = emptyList(),
    val scanFeedback: ScanFeedback? = null,
    val isProcessing: Boolean = false
)

data class AttendanceStudentRow(
    val student: StudentEntity,
    val record: AttendanceRecordEntity?,
    val status: AttendanceStatus,
    val checkInTime: LocalTime?,
    val checkOutTime: LocalTime?
)

data class ScanFeedback(
    val title: String,
    val message: String,
    val status: AttendanceStatus? = null,
    val isError: Boolean = false,
    val needsRegistration: Boolean = false,
    val cardUid: String? = null
)





