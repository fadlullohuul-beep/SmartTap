package com.smarttap.attendance.ui.settings

import java.time.LocalTime

data class SettingsUiState(
    val isLoading: Boolean = true,
    val checkInStart: LocalTime = LocalTime.of(6, 0),
    val checkInLateAfter: LocalTime = LocalTime.of(7, 0),
    val prayerBreakStart: LocalTime = LocalTime.of(12, 0),
    val prayerBreakEnd: LocalTime = LocalTime.of(13, 0),
    val checkOutStart: LocalTime = LocalTime.of(15, 0),
    val checkOutEnd: LocalTime = LocalTime.of(17, 0),
    val termMonth: Int = 1,
    val termYear: Int = 2024,
    val hasChanges: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null
)





