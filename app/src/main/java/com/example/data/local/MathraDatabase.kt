package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        HolidayEntity::class,
        PersonalEventEntity::class,
        AlarmEntity::class,
        PhotoAssetEntity::class,
        WeatherCacheEntity::class,
        CountdownEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MathraDatabase : RoomDatabase() {
    abstract fun mathraDao(): MathraDao

    companion object {
        @Volatile
        private var INSTANCE: MathraDatabase? = null

        fun getInstance(context: Context): MathraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MathraDatabase::class.java,
                    "mathra_calendar.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
