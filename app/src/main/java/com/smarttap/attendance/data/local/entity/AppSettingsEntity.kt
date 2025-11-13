package com.smarttap.attendance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalTime
import java.time.YearMonth

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val checkInStart: LocalTime = LocalTime.of(6, 0),
    val checkInLateAfter: LocalTime = LocalTime.of(7, 0),
    val prayerBreakStart: LocalTime = LocalTime.of(12, 0),
    val prayerBreakEnd: LocalTime = LocalTime.of(13, 0),
    val checkOutStart: LocalTime = LocalTime.of(15, 0),
    val checkOutEnd: LocalTime = LocalTime.of(17, 0),
    val termMonth: Int = YearMonth.now().monthValue,
    val termYear: Int = YearMonth.now().year
)


