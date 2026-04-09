package com.example.fitapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitapp.data.local.dao.*
import com.example.fitapp.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        ExerciseEntity::class,
        BodyMetricsEntity::class,
        WorkoutPlanEntity::class,
        WorkoutSessionEntity::class,
        PersonalRecordEntity::class,
        ChatMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun bodyMetricsDao(): BodyMetricsDao
    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun personalRecordDao(): PersonalRecordDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        const val DATABASE_NAME = "ironfit_db"
    }
}
