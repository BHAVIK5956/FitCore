package com.aurix.fitcore.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.aurix.fitcore.data.model.*

@Database(
    entities = [UserProfile::class, DailyLog::class, HealthSnapshot::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FitCoreDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun healthSnapshotDao(): HealthSnapshotDao
}
