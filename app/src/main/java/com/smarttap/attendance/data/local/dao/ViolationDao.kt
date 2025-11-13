package com.smarttap.attendance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smarttap.attendance.data.local.entity.ViolationRecordEntity
import com.smarttap.attendance.data.local.model.StudentPointsAggregate
import kotlinx.coroutines.flow.Flow

@Dao
interface ViolationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ViolationRecordEntity): Long

    @Query(
        """
        SELECT * FROM violation_records
        WHERE studentId = :studentId
        ORDER BY createdAt DESC
        """
    )
    fun observeByStudent(studentId: Long): Flow<List<ViolationRecordEntity>>

    @Query(
        """
        SELECT s.id as studentId,
               s.name as name,
               s.className as className,
               COALESCE(SUM(v.points), 0) as totalPoints
        FROM students s
        LEFT JOIN violation_records v
            ON v.studentId = s.id
        GROUP BY s.id, s.name, s.className
        ORDER BY totalPoints DESC, s.name COLLATE NOCASE
        """
    )
    fun observeStudentPoints(): Flow<List<StudentPointsAggregate>>
}





