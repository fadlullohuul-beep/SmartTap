package com.smarttap.attendance.data.repository

import com.smarttap.attendance.data.local.dao.AttendanceDao
import com.smarttap.attendance.data.local.entity.AttendanceRecordEntity
import com.smarttap.attendance.data.local.entity.AttendanceStatus
import com.smarttap.attendance.data.local.model.MonthlyAttendanceAggregate
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepository @Inject constructor(
    private val attendanceDao: AttendanceDao
) {

    fun observeDaily(date: LocalDate): Flow<List<AttendanceRecordEntity>> =
        attendanceDao.observeByDate(date)

    fun observeMonthlyAggregates(monthKey: String): Flow<List<MonthlyAttendanceAggregate>> =
        attendanceDao.observeMonthlyAggregate(monthKey)

    suspend fun getRecordForStudent(date: LocalDate, studentId: Long): AttendanceRecordEntity? =
        attendanceDao.getRecordForStudent(date, studentId)

    suspend fun logCheckIn(
        studentId: Long,
        date: LocalDate,
        checkInTime: LocalTime,
        status: AttendanceStatus
    ): AttendanceRecordEntity {
        val existing = attendanceDao.getRecordForStudent(date, studentId)
        val baseRecord = AttendanceRecordEntity(
            studentId = studentId,
            attendanceDate = date
        )
        return if (existing != null) {
            val record = existing.copy(
                checkInTime = checkInTime,
                status = status
            )
            attendanceDao.upsert(record)
            record
        } else {
            val record = baseRecord.copy(
                checkInTime = checkInTime,
                status = status
            )
            val newId = attendanceDao.upsert(record)
            record.copy(id = newId)
        }
    }

    suspend fun logCheckOut(
        recordId: Long,
        checkOutTime: LocalTime
    ) {
        val existing = attendanceDao.getRecordById(recordId) ?: return
        attendanceDao.upsert(existing.copy(checkOutTime = checkOutTime))
    }

    suspend fun updateStatus(
        recordId: Long,
        status: AttendanceStatus,
        remarks: String?
    ) = attendanceDao.updateStatus(recordId, status, remarks)

    suspend fun addViolationPoints(recordId: Long, points: Int) =
        attendanceDao.addViolationPoints(recordId, points)

    suspend fun setStatusForStudent(
        studentId: Long,
        date: LocalDate,
        status: AttendanceStatus,
        remarks: String?
    ) {
        val existing = attendanceDao.getRecordForStudent(date, studentId)
        if (existing != null) {
            attendanceDao.updateStatus(existing.id, status, remarks)
        } else {
            attendanceDao.upsert(
                AttendanceRecordEntity(
                    studentId = studentId,
                    attendanceDate = date,
                    status = status,
                    remarks = remarks
                )
            )
        }
    }
}


