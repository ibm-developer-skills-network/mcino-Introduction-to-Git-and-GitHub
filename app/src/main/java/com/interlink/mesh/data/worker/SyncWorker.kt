package com.interlink.mesh.data.worker

import android.content.Context
import android.util.Log // Fixes red Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker.Result // Fixes red Result
import com.interlink.mesh.data.local.AppDatabase
import com.interlink.mesh.data.relay.RelayManager
import com.interlink.mesh.data.remote.FirebaseService
import com.interlink.mesh.data.util.AndroidConnectivityManager

class SyncWorker(
    private val context: Context, // Capture context here
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "Background sync started...")

        return try {
            // 1. Manually rebuild the dependencies
            // We use 'context' (passed in constructor) instead of 'applicationContext' to fix the red error
            val database = AppDatabase.getDatabase(context)
            val connectivityManager = AndroidConnectivityManager(context)
            val firebaseService = FirebaseService()
            val messageDao = database.messageDao()

            val relayManager = RelayManager(
                messageDao = messageDao,
                firebaseService = firebaseService,
                connectivityManager = connectivityManager
            )

            // 2. Perform the Relay logic
            relayManager.attemptRelay()

            Log.d("SyncWorker", "Background sync finished successfully.")
            Result.success() // This will now turn green
        } catch (e: Exception) {
            Log.e("SyncWorker", "Background sync failed", e)
            Result.retry() // This will now turn green
        }
    }
}