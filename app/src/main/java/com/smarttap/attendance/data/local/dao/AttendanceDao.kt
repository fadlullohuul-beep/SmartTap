package com.smarttap.attendance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smarttap.attendance.data.local.entity.AttendanceRecordEntity
import com.smarttap.attendance.data.local.entity.AttendanceStatus
import com.smarttap.attendance.data.local.model.MonthlyAttendanceAggregate
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface AttendanceDao {

    @Query(
        """
        SELECT * FROM attendance_records
        WHERE attendanceDate = :date
        ORDER BY checkInTime ASC
        """
    )
    fun observeByDate(date: LocalDate): Flow<List<AttendanceRecordEntity>>

    @Query(
        """
        SELECT * FROM attendance_records
        WHERE attendanceDate = :date AND studentId = :studentId
        LIMIT 1
        """
    )
    suspend fun getRecordForStudent(date: LocalDate, studentId: Long): AttendanceRecordEntity?

    @Query("SELECT * FROM attendance_records WHERE id = :recordId LIMIT 1")
    suspend fun getRecordById(recordId: Long): AttendanceRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: AttendanceRecordEntity): Long

    @Update
    suspend fun update(record: AttendanceRecordEntity)

    @Query(
        """
        UPDATE attendance_records
        SET status = :status,
            remarks = :remarks
        WHERE id = :recordId
        """
    )
    suspend fun updateStatus(recordId: Long, status: AttendanceStatus, remarks: String?)

    @Query(
        """
        UPDATE attendance_records
        SET violationPoints = violationPoints + :points
        WHERE id = :recordId
        """
    )
    suspend fun addViolationPoints(recordId: Long, points: Int)

    @Query(
        """
        SELECT s.id as studentId,
               s.name as studentName,
               s.className as className,
               SUM(CASE WHEN a.status = 'PRESENT' THEN 1 ELSE 0 END) as presentCount,
               SUM(CASE WHEN a.status = 'LATE' THEN 1 ELSE 0 END) as lateCount,
               SUM(CASE WHEN a.status = 'ALPHA' THEN 1 ELSE 0 END) as alphaCount,
               SUM(CASE WHEN a.status = 'PERMIT' THEN 1 ELSE 0 END) as permitCount,
               SUM(CASE WHEN a.status = 'SICK' THEN 1 ELSE 0 END) as sickCount
        FROM students s
        LEFT JOIN attendance_records a
            ON a.studentId = s.id
            AND substr(a.attendanceDate, 1, 7) = :monthKey
        GROUP BY s.id, s.name, s.className
        ORDER BY s.name COLLATE NOCASE
        """
    )
    fun observeMonthlyAggregate(monthKey: String): Flow<List<MonthlyAttendanceAggregate>>
}


