package com.smarttap.attendance.data.local.model

data class MonthlyAttendanceAggregate(
    val studentId: Long,
    val studentName: String,
    val className: String,
    val presentCount: Int,
    val lateCount: Int,
    val alphaCount: Int,
    val permitCount: Int,
    val sickCount: Int
)





