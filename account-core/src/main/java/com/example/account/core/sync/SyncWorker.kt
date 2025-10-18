package com.example.account.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.account.core.repo.CoreRepository

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        // TODO: For demo, choose an account if exists and sync
        val repo = CoreRepository.get(applicationContext)
        // This is a stub; in a real implementation we'd iterate accounts
        return Result.success()
    }
}
