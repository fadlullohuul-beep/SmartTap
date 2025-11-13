package com.smarttap.attendance.data.repository

import com.smarttap.attendance.data.local.dao.StudentDao
import com.smarttap.attendance.data.local.entity.StudentEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudentRepository @Inject constructor(
    private val studentDao: StudentDao
) {

    fun observeStudents(): Flow<List<StudentEntity>> = studentDao.observeStudents()

    fun observeActiveStudents(): Flow<List<StudentEntity>> = studentDao.observeActiveStudents()

    suspend fun getByCardUid(cardUid: String): StudentEntity? = studentDao.getByCardUid(cardUid)

    suspend fun getById(id: Long): StudentEntity? = studentDao.getById(id)

    suspend fun addStudent(name: String, className: String, cardUid: String): Long =
        studentDao.insert(
            StudentEntity(
                name = name,
                className = className,
                cardUid = cardUid
            )
        )

    suspend fun updateStudent(entity: StudentEntity) {
        studentDao.update(entity)
    }

    suspend fun removeStudent(id: Long) {
        studentDao.deleteById(id)
    }
}





