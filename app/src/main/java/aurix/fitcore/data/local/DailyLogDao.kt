package com.aurix.fitcore.data.local

import androidx.room.*
import com.aurix.fitcore.data.model.DailyLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DailyLog)

    @Update
    suspend fun update(log: DailyLog)

    @Query("SELECT * FROM daily_log WHERE date = :date")
    fun getByDate(date: java.time.LocalDate): Flow<DailyLog?>

    @Query("SELECT * FROM daily_log ORDER BY date DESC")
    fun getAllOrderedByDate(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_log ORDER BY date DESC LIMIT :days")
    fun getRecent(days: Int): Flow<List<DailyLog>>
}
