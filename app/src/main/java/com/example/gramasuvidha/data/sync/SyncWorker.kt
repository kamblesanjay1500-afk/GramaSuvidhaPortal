package com.example.gramasuvidha.data.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.gramasuvidha.data.local.AppDatabase
import kotlinx.coroutines.delay

class SyncWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getInstance(applicationContext)
        val feedbackDao = database.feedbackDao()

        return try {
            // Simulate network sync
            Log.d("SyncWorker", "Syncing feedback to server...")
            delay(2000) 
            
            // In a real app, you'd send feedbackDao.getAllFeedback() to an API
            // and then maybe mark them as synced or delete them if they were local-only
            
            Log.d("SyncWorker", "Sync successful")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed", e)
            Result.retry()
        }
    }
}
