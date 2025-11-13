package com.smarttap.attendance.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarttap.attendance.data.local.entity.AppSettingsEntity
import com.smarttap.attendance.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val currentSettingsFlow: StateFlow<AppSettingsEntity> =
        settingsRepository.observeSettings()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = AppSettingsEntity()
            )

    private val draftFlow = MutableStateFlow<AppSettingsEntity?>(null)
    private val messageFlow = MutableStateFlow<String?>(null)
    private val savingFlow = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        currentSettingsFlow,
        draftFlow,
        messageFlow,
        savingFlow
    ) { current, draft, message, isSaving ->
        val display = draft ?: current
        SettingsUiState(
            isLoading = false,
            checkInStart = display.checkInStart,
            checkInLateAfter = display.checkInLateAfter,
            prayerBreakStart = display.prayerBreakStart,
            prayerBreakEnd = display.prayerBreakEnd,
            checkOutStart = display.checkOutStart,
            checkOutEnd = display.checkOutEnd,
            termMonth = display.termMonth,
            termYear = display.termYear,
            hasChanges = draft != null && draft != current,
            isSaving = isSaving,
            message = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun updateCheckInStart(time: LocalTime) = mutateDraft { copy(checkInStart = time) }
    fun updateCheckInLateAfter(time: LocalTime) = mutateDraft { copy(checkInLateAfter = time) }
    fun updatePrayerBreakStart(time: LocalTime) = mutateDraft { copy(prayerBreakStart = time) }
    fun updatePrayerBreakEnd(time: LocalTime) = mutateDraft { copy(prayerBreakEnd = time) }
    fun updateCheckOutStart(time: LocalTime) = mutateDraft { copy(checkOutStart = time) }
    fun updateCheckOutEnd(time: LocalTime) = mutateDraft { copy(checkOutEnd = time) }

    fun updateTerm(month: Int, year: Int) = mutateDraft {
        copy(
            termMonth = month.coerceIn(1, 12),
            termYear = year
        )
    }

    fun saveChanges() {
        val draft = draftFlow.value ?: return
        viewModelScope.launch {
            savingFlow.value = true
            settingsRepository.updateSettings(draft)
            messageFlow.value = "Pengaturan tersimpan"
            draftFlow.value = null
            savingFlow.value = false
        }
    }

    fun discardChanges() {
        draftFlow.value = null
        messageFlow.value = null
    }

    fun clearMessage() {
        messageFlow.value = null
    }

    private fun mutateDraft(block: AppSettingsEntity.() -> AppSettingsEntity) {
        val currentDraft = draftFlow.value ?: currentSettingsFlow.value
        draftFlow.value = block(currentDraft)
    }
}





