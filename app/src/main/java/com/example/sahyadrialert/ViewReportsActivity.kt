package com.example.sahyadrialert

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.io.File

class ViewReportsActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var db: AppDatabase
    private lateinit var alerts: List<Alert>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        listView = ListView(this)
        setContentView(listView)

        db = AppDatabase.getDatabase(this)

        loadReports()
    }

    private fun loadReports() {

        lifecycleScope.launch {

            alerts = db.alertDao().getAllAlerts()

            val displayList = alerts.map {
                "🚨 ${it.type}\n" +
                        "📍 ${it.latitude}, ${it.longitude}\n" +
                        "📡 Status: ${it.status}\n"
            }

            listView.adapter = ArrayAdapter(
                this@ViewReportsActivity,
                android.R.layout.simple_list_item_1,
                displayList
            )

            listView.setOnItemClickListener { _, _, position, _ ->
                showOptions(alerts[position])
            }
        }
    }

    private fun showOptions(alert: Alert) {

        val options = arrayOf(
            "View Image",
            "Mark Verified",
            "Mark Team Dispatched",

        )

        AlertDialog.Builder(this)
            .setTitle("Choose Action")
            .setItems(options) { _, which ->

                when (which) {

                    0 -> showImage(alert)

                    1 -> updateStatus(alert, "Verified")

                    2 -> updateStatus(alert, "Team Dispatched")


                }
            }
            .show()
    }

    private fun updateStatus(alert: Alert, status: String) {

        lifecycleScope.launch {

            // Update Room Database
            db.alertDao().updateStatus(alert.id, status)

            try {

                // Update Firebase Firestore
                val firestore = FirebaseFirestore.getInstance()

                firestore.collection("alerts")
                    .whereEqualTo("timestamp", alert.timestamp)
                    .get()
                    .addOnSuccessListener { result ->

                        for (document in result) {

                            firestore.collection("alerts")
                                .document(document.id)
                                .update("status", status)
                        }
                    }

            } catch (e: Exception) {
                e.printStackTrace()
            }

            Toast.makeText(
                this@ViewReportsActivity,
                "Status Updated ✅",
                Toast.LENGTH_SHORT
            ).show()

            loadReports()
        }
    }

    private fun syncAlert(alert: Alert) {

        lifecycleScope.launch {

            try {

                val firestore = FirebaseFirestore.getInstance()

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

                db.alertDao().updateSyncStatus(alert.id, true)

                Toast.makeText(
                    this@ViewReportsActivity,
                    "Synced Successfully ☁",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    this@ViewReportsActivity,
                    "Sync Failed",
                    Toast.LENGTH_SHORT
                ).show()

                e.printStackTrace()
            }

            loadReports()
        }
    }

    private fun showImage(alert: Alert) {

        val imageView = ImageView(this)

        imageView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        imageView.adjustViewBounds = true
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER

        val file = File(alert.imagePath)

        if (!file.exists() || file.length() == 0L) {

            Toast.makeText(
                this,
                "Image file missing",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            val bitmap: Bitmap? =
                BitmapFactory.decodeFile(file.absolutePath)

            if (bitmap != null) {

                imageView.setImageBitmap(bitmap)

            } else {

                Toast.makeText(
                    this,
                    "Failed to decode image",
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Error loading image",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        AlertDialog.Builder(this)
            .setTitle("Report Image")
            .setView(imageView)
            .setPositiveButton("Close", null)
            .show()
    }
}