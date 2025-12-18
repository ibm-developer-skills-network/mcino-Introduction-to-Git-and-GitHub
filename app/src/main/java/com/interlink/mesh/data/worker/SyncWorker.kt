package com.interlink.mesh.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.interlink.mesh.data.local.AppDatabase
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.util.AndroidConnectivityManager

/**
 * A background worker that wakes up periodically to flush the message queue.
 * This runs even if the app is closed.
 */
class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "Background sync started...")

        return try {
            // 1. Manually rebuild the dependencies (Hackathon Safe Mode)
            // Since the Worker runs independently, we get fresh instances here.
            val database = AppDatabase.getDatabase(applicationContext)
            val connectivityManager = AndroidConnectivityManager(applicationContext)
            val firebaseService = FirebaseService()
            val messageDao = database.messageDao()

            val relayManager = RelayManager(
                messageDao = messageDao,
                firebaseService = firebaseService,
                connectivityManager = connectivityManager
            )

            // 2. Perform the Relay logic
            // This checks connectivity, finds queued messages, and uploads them.
            relayManager.attemptRelay()

            Log.d("SyncWorker", "Background sync finished successfully.")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Background sync failed", e)
            Result.retry() // Tell Android to try again later if it failed
        }
    }
}