package com.example.data.repository

import com.example.data.local.CalcDao
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.RecentConversionEntity
import kotlinx.coroutines.flow.Flow

class CalcRepository(private val calcDao: CalcDao) {

    fun getAllHistory(): Flow<List<CalculationHistoryEntity>> = calcDao.getAllHistory()

    fun searchHistory(query: String): Flow<List<CalculationHistoryEntity>> = calcDao.searchHistory(query)

    suspend fun recordCalculation(expression: String, result: String, mode: String) {
        calcDao.insertHistory(
            CalculationHistoryEntity(
                expression = expression,
                result = result,
                mode = mode
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) {
        calcDao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        calcDao.clearHistory()
    }

    fun getRecentConversions(): Flow<List<RecentConversionEntity>> = calcDao.getRecentConversions()

    suspend fun recordConversion(
        category: String,
        fromUnitId: String,
        toUnitId: String,
        inputValue: String,
        outputValue: String
    ) {
        calcDao.deleteMatchingConversion(category, fromUnitId, toUnitId)
        calcDao.insertConversion(
            RecentConversionEntity(
                category = category,
                fromUnitId = fromUnitId,
                toUnitId = toUnitId,
                inputValue = inputValue,
                outputValue = outputValue
            )
        )
    }
}
