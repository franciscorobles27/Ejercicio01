package com.example.robleslayouts

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LinearExampleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_linear)
        findViewById<TextView>(R.id.backLinear).setOnClickListener { finish() }
        val status = findViewById<TextView>(R.id.linearStatus)
        findViewById<Button>(R.id.linearStart).setOnClickListener { status.text = "● Misión iniciada. ¡Todo listo!" }
        findViewById<Button>(R.id.linearReset).setOnClickListener { status.text = "● Esperando instrucciones" }
    }
}
