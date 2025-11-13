package com.smarttap.attendance.data.repository

import com.smarttap.attendance.data.local.dao.ViolationDao
import com.smarttap.attendance.data.local.entity.ViolationRecordEntity
import com.smarttap.attendance.data.local.model.StudentPointsAggregate
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ViolationRepository @Inject constructor(
    private val violationDao: ViolationDao
) {

    fun observeStudentViolations(studentId: Long): Flow<List<ViolationRecordEntity>> =
        violationDao.observeByStudent(studentId)

    fun observeStudentPoints(): Flow<List<StudentPointsAggregate>> =
        violationDao.observeStudentPoints()

    suspend fun addViolation(
        studentId: Long,
        attendanceId: Long?,
        violationName: String,
        points: Int
    ): Long = violationDao.insert(
        ViolationRecordEntity(
            studentId = studentId,
            attendanceId = attendanceId,
            violationName = violationName,
            points = points,
            createdAt = LocalDateTime.now()
        )
    )
}





