package com.smarttap.attendance.di

import android.content.Context
import androidx.room.Room
import com.smarttap.attendance.data.local.SchoolDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SchoolDatabase = Room.databaseBuilder(
        context,
        SchoolDatabase::class.java,
        "smarttap_attendance.db"
    ).fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideStudentDao(db: SchoolDatabase) = db.studentDao()

    @Provides
    fun provideAttendanceDao(db: SchoolDatabase) = db.attendanceDao()

    @Provides
    fun provideViolationDao(db: SchoolDatabase) = db.violationDao()

    @Provides
    fun provideSettingsDao(db: SchoolDatabase) = db.settingsDao()
}





