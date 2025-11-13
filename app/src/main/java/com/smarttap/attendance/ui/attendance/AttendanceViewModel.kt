package com.smarttap.attendance.ui.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarttap.attendance.data.local.entity.AttendanceStatus
import com.smarttap.attendance.data.repository.AttendanceRepository
import com.smarttap.attendance.data.repository.SettingsRepository
import com.smarttap.attendance.data.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val studentRepository: StudentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        _scanFeedback.value = ScanFeedback(
            title = "Gagal memproses",
            message = throwable.message.orEmpty(),
            isError = true
        )
        _isProcessing.value = false
    }

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _scanFeedback = MutableStateFlow<ScanFeedback?>(null)
    private val _isProcessing = MutableStateFlow(false)

    private val studentsFlow = studentRepository.observeActiveStudents()
    private val dailyRecordsFlow = _selectedDate.flatMapLatest { date ->
        attendanceRepository.observeDaily(date)
    }

    val uiState: StateFlow<AttendanceUiState> = combine(
        _selectedDate,
        studentsFlow,
        dailyRecordsFlow,
        _scanFeedback,
        _isProcessing
    ) { date, students, records, feedback, isProcessing ->
        val rows = students.map { student ->
            val record = records.firstOrNull { it.studentId == student.id }
            AttendanceStudentRow(
                student = student,
                record = record,
                status = record?.status ?: AttendanceStatus.ALPHA,
                checkInTime = record?.checkInTime,
                checkOutTime = record?.checkOutTime
            )
        }
        AttendanceUiState(
            selectedDate = date,
            rows = rows.sortedBy { it.student.name.lowercase() },
            scanFeedback = feedback,
            isProcessing = isProcessing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AttendanceUiState()
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun clearFeedback() {
        _scanFeedback.value = null
    }

    fun onCardScanned(cardUid: String) {
        viewModelScope.launch(exceptionHandler) {
            _isProcessing.value = true
            val student = studentRepository.getByCardUid(cardUid)
            if (student == null) {
                _scanFeedback.value = ScanFeedback(
                    title = "Kartu belum terdaftar",
                    message = "UID: $cardUid",
                    isError = true,
                    needsRegistration = true,
                    cardUid = cardUid
                )
                _isProcessing.value = false
                return@launch
            }

            val settings = settingsRepository.getSettingsOrDefault()
            val now = LocalTime.now()
            val today = _selectedDate.value
            val record = attendanceRepository.getRecordForStudent(today, student.id)

            if (record != null &&
                record.checkInTime != null &&
                record.checkOutTime == null &&
                now.isAfter(settings.checkOutStart.minusMinutes(1))
            ) {
                attendanceRepository.logCheckOut(record.id, now)
                _scanFeedback.value = ScanFeedback(
                    title = student.name,
                    message = "Pulang dicatat pada ${now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))}",
                    status = record.status,
                    cardUid = cardUid
                )
                _isProcessing.value = false
                return@launch
            }

            val status = determineStatus(now, settings.checkInLateAfter, settings.prayerBreakStart)
            attendanceRepository.logCheckIn(student.id, today, now, status)

            val message = when (status) {
                AttendanceStatus.PRESENT -> "Hadir tepat waktu"
                AttendanceStatus.LATE -> "Terlambat hadir"
                else -> "Status diatur sebagai ${status.name}"
            }

            _scanFeedback.value = ScanFeedback(
                title = student.name,
                message = message,
                status = status,
                cardUid = cardUid
            )
            _isProcessing.value = false
        }
    }

    fun manuallySetStatus(
        studentId: Long,
        status: AttendanceStatus,
        remarks: String? = null
    ) {
        viewModelScope.launch(exceptionHandler) {
            val date = _selectedDate.value
            attendanceRepository.setStatusForStudent(studentId, date, status, remarks)
            _scanFeedback.value = ScanFeedback(
                title = "Status diperbarui",
                message = "Status siswa diperbarui menjadi ${status.displayName()}",
                status = status,
                cardUid = null
            )
        }
    }

    private fun determineStatus(
        now: LocalTime,
        lateThreshold: LocalTime,
        breakStart: LocalTime
    ): AttendanceStatus {
        return when {
            now.isBefore(lateThreshold) || now == lateThreshold -> AttendanceStatus.PRESENT
            now.isBefore(breakStart) -> AttendanceStatus.LATE
            else -> AttendanceStatus.LATE
        }
    }

    private fun AttendanceStatus.displayName(): String = when (this) {
        AttendanceStatus.PRESENT -> "Hadir"
        AttendanceStatus.LATE -> "Terlambat"
        AttendanceStatus.ALPHA -> "Alfa"
        AttendanceStatus.PERMIT -> "Izin"
        AttendanceStatus.SICK -> "Sakit"
    }
}





