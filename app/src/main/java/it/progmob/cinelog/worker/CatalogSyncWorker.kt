package it.progmob.cinelog.worker

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

class CatalogSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = FirebaseFirestore.getInstance()
            val snapshot = Tasks.await(
                db.collection("contents")
                    .whereEqualTo("status", "approved")
                    .get()
            )

            val approvedCount = snapshot.size()
            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putInt(KEY_APPROVED_COUNT, approvedCount)
                .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
                .apply()

            Log.d(TAG, "Sincronizzazione catalogo completata: $approvedCount titoli approvati")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Errore durante la sincronizzazione in background", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "CatalogSyncWorker"
        private const val UNIQUE_PERIODIC_WORK = "cinelog_periodic_catalog_sync"
        private const val UNIQUE_ONETIME_WORK = "cinelog_initial_catalog_sync"
        private const val PREFS_NAME = "cinelog_sync_prefs"
        private const val KEY_APPROVED_COUNT = "approved_count"
        private const val KEY_LAST_SYNC_MS = "last_sync_ms"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val oneTimeRequest = OneTimeWorkRequestBuilder<CatalogSyncWorker>()
                .setConstraints(constraints)
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<CatalogSyncWorker>(
                6, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            val workManager = WorkManager.getInstance(context.applicationContext)
            workManager.enqueueUniqueWork(
                UNIQUE_ONETIME_WORK,
                ExistingWorkPolicy.KEEP,
                oneTimeRequest
            )
            workManager.enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }
    }
}