package com.example.gramasuvidha

import android.app.Application
import androidx.work.*
import com.example.gramasuvidha.data.local.AppDatabase
import com.example.gramasuvidha.data.remote.AssetProjectDataSource
import com.example.gramasuvidha.data.repository.AuthRepository
import com.example.gramasuvidha.data.repository.ProjectRepository
import com.example.gramasuvidha.data.sync.SyncWorker
import java.util.concurrent.TimeUnit

class GramaSuvidhaApplication : Application() {
    val repository: ProjectRepository by lazy {
        val database = AppDatabase.getInstance(this)
        ProjectRepository(
            projectDao = database.projectDao(),
            feedbackDao = database.feedbackDao(),
            assetProjectDataSource = AssetProjectDataSource(this),
            authRepository = AuthRepository()
        )
    }

    override fun onCreate() {
        super.onCreate()
        setupSync()
    }

    private fun setupSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "DataSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}
