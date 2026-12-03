package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudyPlanEntity::class,
        DailyTaskEntity::class,
        ActivityLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class RahnegarDatabase : RoomDatabase() {
    abstract fun planDao(): PlanDao
    abstract fun dailyTaskDao(): DailyTaskDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        @Volatile
        private var INSTANCE: RahnegarDatabase? = null

        fun getInstance(context: Context): RahnegarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RahnegarDatabase::class.java,
                    "rahnegar_planner.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
