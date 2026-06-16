package com.aurix.fitcore.data.local

import androidx.room.*
import com.aurix.fitcore.data.model.HealthSnapshot
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: HealthSnapshot)

    @Query("SELECT * FROM health_snapshot ORDER BY date DESC")
    fun getAllOrderedByDate(): Flow<List<HealthSnapshot>>

    @Query("SELECT * FROM health_snapshot ORDER BY date DESC LIMIT 1")
    fun getLatest(): Flow<HealthSnapshot?>
}
