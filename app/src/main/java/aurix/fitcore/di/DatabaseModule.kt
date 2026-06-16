package com.aurix.fitcore.di

import android.content.Context
import androidx.room.Room
import com.aurix.fitcore.data.local.*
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
    fun provideDatabase(@ApplicationContext context: Context): FitCoreDatabase {
        // NOTE: DB name intentionally kept as "fitcore_database". Renaming it would make
        // Room open a fresh empty DB and wipe existing user data on update.
        return Room.databaseBuilder(
            context,
            FitCoreDatabase::class.java,
            "fitcore_database"
        )
            .addMigrations()
            .build()
    }

    @Provides
    @Singleton
    fun provideUserProfileDao(database: FitCoreDatabase): UserProfileDao {
        return database.userProfileDao()
    }

    @Provides
    @Singleton
    fun provideDailyLogDao(database: FitCoreDatabase): DailyLogDao {
        return database.dailyLogDao()
    }

    @Provides
    @Singleton
    fun provideHealthSnapshotDao(database: FitCoreDatabase): HealthSnapshotDao {
        return database.healthSnapshotDao()
    }
}
