package com.example.robleslayouts

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FrameExampleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_frame)
        findViewById<TextView>(R.id.backFrame).setOnClickListener { finish() }
        val overlay = findViewById<TextView>(R.id.frameOverlay)
        findViewById<Button>(R.id.frameToggle).setOnClickListener {
            overlay.visibility = if (overlay.visibility == android.view.View.VISIBLE) android.view.View.GONE else android.view.View.VISIBLE
        }
    }
}
