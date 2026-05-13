package com.example.sahyadrialert

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AlertDao {

    // ➕ Insert new alert
    @Insert
    suspend fun insert(alert: Alert)

    // 📋 Fetch all alerts (latest first)
    @Query("SELECT * FROM Alert ORDER BY timestamp DESC")
    suspend fun getAllAlerts(): List<Alert>

    // 🔄 Update alert status
    @Query("UPDATE Alert SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)

    // 📡 Update sync status
    @Query("UPDATE Alert SET isSynced = :sync WHERE id = :id")
    suspend fun updateSyncStatus(id: Int, sync: Boolean)

    // ☁ Get unsynced alerts
    @Query("SELECT * FROM Alert WHERE isSynced = 0")
    suspend fun getUnsyncedAlerts(): List<Alert>
}