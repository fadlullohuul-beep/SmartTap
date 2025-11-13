package com.smarttap.attendance.ui.recap

import java.time.YearMonth

data class MonthlyRecapUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val items: List<MonthlyRecapItem> = emptyList(),
    val totalPresent: Int = 0,
    val totalLate: Int = 0,
    val totalAlpha: Int = 0,
    val totalPermit: Int = 0,
    val totalSick: Int = 0,
    val isLoading: Boolean = true
)

data class MonthlyRecapItem(
    val studentId: Long,
    val name: String,
    val className: String,
    val presentCount: Int,
    val lateCount: Int,
    val alphaCount: Int,
    val permitCount: Int,
    val sickCount: Int
)





