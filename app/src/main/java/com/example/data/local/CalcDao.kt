package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalcDao {

    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC LIMIT 200")
    fun getAllHistory(): Flow<List<CalculationHistoryEntity>>

    @Query(
        "SELECT * FROM calculation_history " +
            "WHERE expression LIKE '%' || :query || '%' OR result LIKE '%' || :query || '%' " +
            "ORDER BY timestamp DESC LIMIT 200"
    )
    fun searchHistory(query: String): Flow<List<CalculationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: CalculationHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM recent_conversions ORDER BY timestamp DESC LIMIT 10")
    fun getRecentConversions(): Flow<List<RecentConversionEntity>>

    @Query(
        "DELETE FROM recent_conversions " +
            "WHERE category = :category AND fromUnitId = :fromUnitId AND toUnitId = :toUnitId"
    )
    suspend fun deleteMatchingConversion(category: String, fromUnitId: String, toUnitId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversion(entry: RecentConversionEntity)

    @Query("DELETE FROM recent_conversions")
    suspend fun clearRecentConversions()
}
