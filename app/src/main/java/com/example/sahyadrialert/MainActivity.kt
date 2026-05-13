package com.example.sahyadrialert

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var btnReport: Button
    private lateinit var btnView: Button
    private lateinit var ecoBtn: Button

    // 📸 Store captured image
    private var capturedBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        lifecycleScope.launch {

            SyncManager(this@MainActivity)
                .syncUnsyncedReports()
        }

        // Buttons
        btnReport = findViewById(R.id.btnReport)
        btnView = findViewById(R.id.btnView)
        ecoBtn = findViewById(R.id.ecoBtn)

        // 🚀 Open Report Screen
        btnReport.setOnClickListener {

            startActivity(
                Intent(this, ReportActivity::class.java)
            )
        }

        // 📋 Open View Reports Screen
        btnView.setOnClickListener {

            val intent = Intent(
                this,
                ViewReportsActivity::class.java
            )

            intent.putExtra("photo", capturedBitmap)

            startActivity(intent)
        }

        // 🌿 Open Eco Tips Screen
        ecoBtn.setOnClickListener {

            startActivity(
                Intent(this, EcoTipsActivity::class.java)
            )
        }
    }
}