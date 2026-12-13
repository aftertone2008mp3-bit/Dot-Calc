package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_conversions")
data class RecentConversionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val fromUnitId: String,
    val toUnitId: String,
    val inputValue: String,
    val outputValue: String,
    val timestamp: Long = System.currentTimeMillis()
)
