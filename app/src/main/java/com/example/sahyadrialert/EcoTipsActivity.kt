package com.example.sahyadrialert

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class EcoTipsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this)

        val textView = TextView(this)

        textView.text = """
🌿 ECO TIPS

🔥 Forest Fire Prevention
• Avoid open fires
• Report smoke quickly

🌧 Landslide Safety
• Stay away from weak slopes
• Be careful during heavy rain

🌳 Forest Protection
• Never cut trees illegally
• Avoid plastic waste

🐾 Wildlife Safety
• Do not disturb animals
• Avoid loud noises

💧 Water Protection
• Keep rivers clean
• Prevent pollution
        """.trimIndent()

        textView.textSize = 18f
        textView.setPadding(40, 40, 40, 40)

        scrollView.addView(textView)

        setContentView(scrollView)
    }
}