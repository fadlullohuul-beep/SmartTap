package com.smarttap.attendance.data.repository

import com.smarttap.attendance.data.local.dao.SettingsDao
import com.smarttap.attendance.data.local.entity.AppSettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDao: SettingsDao
) {

    fun observeSettings(): Flow<AppSettingsEntity> =
        settingsDao.observeSettings().map { it ?: AppSettingsEntity() }

    suspend fun getSettingsOrDefault(): AppSettingsEntity =
        settingsDao.getSettings() ?: AppSettingsEntity().also { settingsDao.upsert(it) }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        settingsDao.upsert(settings.copy(id = AppSettingsEntity().id))
    }
}





