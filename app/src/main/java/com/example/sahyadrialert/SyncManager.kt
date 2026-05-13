package com.example.sahyadrialert

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SyncManager(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)

    suspend fun syncUnsyncedReports() {

        val firestore = FirebaseFirestore.getInstance()

        val unsyncedReports =
            db.alertDao().getUnsyncedAlerts()

        for (alert in unsyncedReports) {

            try {

                val alertMap = hashMapOf(
                    "type" to alert.type,
                    "description" to alert.description,
                    "latitude" to alert.latitude,
                    "longitude" to alert.longitude,
                    "imagePath" to alert.imagePath,
                    "status" to alert.status,
                    "timestamp" to alert.timestamp
                )

                firestore.collection("alerts")
                    .add(alertMap)
                    .await()

                db.alertDao()
                    .updateSyncStatus(alert.id, true)

            } catch (e: Exception) {

                e.printStackTrace()
            }
        }
    }
}