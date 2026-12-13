package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CalculationHistoryEntity::class, RecentConversionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CalcDatabase : RoomDatabase() {
    abstract fun calcDao(): CalcDao

    companion object {
        @Volatile
        private var INSTANCE: CalcDatabase? = null

        fun getInstance(context: Context): CalcDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CalcDatabase::class.java,
                    "dot_calc_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
