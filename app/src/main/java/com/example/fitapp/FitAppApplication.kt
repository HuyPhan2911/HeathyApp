package com.example.fitapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Constraints
import com.example.fitapp.worker.WorkoutReminderWorker
import com.example.fitapp.worker.SyncWorker
import com.google.firebase.database.FirebaseDatabase
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class FitAppApplication : Application(), Configuration.Provider {
    
    @Inject lateinit var workerFactory: HiltWorkerFactory
    
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
            
    override fun onCreate() {
        super.onCreate()
        runCatching {
            FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DATABASE_URL).setPersistenceEnabled(true)
        }
        scheduleWorkoutReminder()
        scheduleRealtimeSync()
    }

    private fun scheduleWorkoutReminder() {
        val delayMs = calculateInitialDelay()
        val workRequest = PeriodicWorkRequestBuilder<WorkoutReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
            
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "workout_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun calculateInitialDelay(): Long {
        val currentDate = java.util.Calendar.getInstance()
        val targetDate = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 18)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
        }
        
        if (targetDate.before(currentDate)) {
            targetDate.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        return targetDate.timeInMillis - currentDate.timeInMillis
    }

    private fun scheduleRealtimeSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "ironfit_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
