package com.example.sahyadrialert

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Alert(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val type: String,
    val description: String,
    val imagePath: String,
    val latitude: Double,
    val longitude: Double,

    // 🌿 Alert status flow: Reported → Verified → Dispatched
    val status: String = "Reported",

    // 📡 Offline sync tracking (Firebase / server later)
    val isSynced: Boolean = false,

    // ⏰ Timestamp for sorting alerts (newest first)
    val timestamp: Long = System.currentTimeMillis()
)