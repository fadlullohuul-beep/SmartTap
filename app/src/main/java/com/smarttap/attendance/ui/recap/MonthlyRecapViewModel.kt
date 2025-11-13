package com.smarttap.attendance.ui.recap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarttap.attendance.data.repository.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class MonthlyRecapViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())

    private val monthlyDataFlow = _selectedMonth.flatMapLatest { month ->
        val key = "%04d-%02d".format(month.year, month.monthValue)
        attendanceRepository.observeMonthlyAggregates(key)
    }

    val uiState: StateFlow<MonthlyRecapUiState> = combine(
        _selectedMonth,
        monthlyDataFlow
    ) { month, aggregates ->
        val items = aggregates.map {
            MonthlyRecapItem(
                studentId = it.studentId,
                name = it.studentName,
                className = it.className,
                presentCount = it.presentCount,
                lateCount = it.lateCount,
                alphaCount = it.alphaCount,
                permitCount = it.permitCount,
                sickCount = it.sickCount
            )
        }
        MonthlyRecapUiState(
            selectedMonth = month,
            items = items,
            totalPresent = items.sumOf { it.presentCount },
            totalLate = items.sumOf { it.lateCount },
            totalAlpha = items.sumOf { it.alphaCount },
            totalPermit = items.sumOf { it.permitCount },
            totalSick = items.sumOf { it.sickCount },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MonthlyRecapUiState()
    )

    fun selectMonth(month: YearMonth) {
        _selectedMonth.value = month
    }
}





