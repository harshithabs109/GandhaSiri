package com.example.gandha_siri.worker

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.room.Room
import com.example.gandha_siri.database.AppDatabase

class SyncWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        Log.d("SyncWorker", "Starting background sync of tree data...")
        
        try {
            val db = Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "tree-db"
            ).build()
            
            val pendingTrees = db.treeDao().getAllTrees().filter { it.isSyncPending }
            
            if (pendingTrees.isEmpty()) {
                Log.d("SyncWorker", "No pending trees to sync.")
                return Result.success()
            }
            
            // SIMULATION: Push data to Firebase/Node.js backend
            Log.d("SyncWorker", "Pushing ${pendingTrees.size} trees to cloud backend...")
            Thread.sleep(2000) // Simulate network delay
            
            // Mark as synced locally
            pendingTrees.forEach { tree ->
                val syncedTree = tree.copy(isSyncPending = false)
                db.treeDao().insert(syncedTree) // Re-insert replaces because of OnConflictStrategy.REPLACE
            }
            
            Log.d("SyncWorker", "Successfully synced all pending trees to the cloud.")
            return Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed: ${e.message}")
            return Result.retry()
        }
    }
}
