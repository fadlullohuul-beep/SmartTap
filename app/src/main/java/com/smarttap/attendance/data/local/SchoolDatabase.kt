package com.smarttap.attendance.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smarttap.attendance.data.local.dao.AttendanceDao
import com.smarttap.attendance.data.local.dao.SettingsDao
import com.smarttap.attendance.data.local.dao.StudentDao
import com.smarttap.attendance.data.local.dao.ViolationDao
import com.smarttap.attendance.data.local.entity.AppSettingsEntity
import com.smarttap.attendance.data.local.entity.AttendanceRecordEntity
import com.smarttap.attendance.data.local.entity.StudentEntity
import com.smarttap.attendance.data.local.entity.ViolationRecordEntity

@Database(
    entities = [
        StudentEntity::class,
        AttendanceRecordEntity::class,
        ViolationRecordEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class SchoolDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun violationDao(): ViolationDao
    abstract fun settingsDao(): SettingsDao
}





