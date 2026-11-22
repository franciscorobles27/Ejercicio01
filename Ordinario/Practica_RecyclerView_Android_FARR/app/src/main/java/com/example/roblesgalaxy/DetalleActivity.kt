package com.example.roblesgalaxy

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)
        findViewById<TextView>(R.id.volver).setOnClickListener { finish() }
        findViewById<TextView>(R.id.iconoDetalle).text = intent.getStringExtra("icono") ?: "🪐"
        findViewById<TextView>(R.id.nombreDetalle).text = intent.getStringExtra("nombre") ?: "Planeta"
        findViewById<TextView>(R.id.descripcionDetalle).text = intent.getStringExtra("descripcion") ?: ""
        findViewById<TextView>(R.id.estadoDetalle).text = "● " + (intent.getStringExtra("estado") ?: "MISIÓN DISPONIBLE")
    }
}
