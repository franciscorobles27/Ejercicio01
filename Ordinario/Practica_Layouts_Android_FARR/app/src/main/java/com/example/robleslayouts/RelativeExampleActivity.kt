package com.example.robleslayouts

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RelativeExampleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_relative)
        findViewById<TextView>(R.id.backRelative).setOnClickListener { finish() }
    }
}
