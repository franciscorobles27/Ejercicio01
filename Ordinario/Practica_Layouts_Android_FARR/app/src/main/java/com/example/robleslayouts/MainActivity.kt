package com.example.robleslayouts

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<Button>(R.id.btnLinear).setOnClickListener { startActivity(Intent(this, LinearExampleActivity::class.java)) }
        findViewById<Button>(R.id.btnRelative).setOnClickListener { startActivity(Intent(this, RelativeExampleActivity::class.java)) }
        findViewById<Button>(R.id.btnFrame).setOnClickListener { startActivity(Intent(this, FrameExampleActivity::class.java)) }
        findViewById<Button>(R.id.btnTable).setOnClickListener { startActivity(Intent(this, TableExampleActivity::class.java)) }
    }
}
