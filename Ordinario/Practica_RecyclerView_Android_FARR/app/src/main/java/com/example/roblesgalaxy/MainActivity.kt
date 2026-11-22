package com.example.roblesgalaxy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val planetas = listOf(
            Planeta("Mercurio", "☿", "El planeta más cercano al Sol.", "MISIÓN DISPONIBLE"),
            Planeta("Venus", "🟡", "Un mundo con temperaturas extremas.", "MISIÓN DISPONIBLE"),
            Planeta("Tierra", "🌎", "Nuestro hogar en el universo.", "BASE PRINCIPAL"),
            Planeta("Marte", "🔴", "El planeta rojo y destino de exploración.", "EN EXPLORACIÓN"),
            Planeta("Júpiter", "🟠", "El planeta más grande del sistema solar.", "MISIÓN DISPONIBLE"),
            Planeta("Saturno", "🪐", "Famoso por sus enormes anillos.", "MISIÓN DISPONIBLE"),
            Planeta("Urano", "🔵", "Un gigante helado que gira inclinado.", "MISIÓN DISPONIBLE"),
            Planeta("Neptuno", "🌐", "Un planeta lejano con vientos intensos.", "MISIÓN DISPONIBLE")
        )

        val lista = findViewById<RecyclerView>(R.id.listaPlanetas)
        // LayoutManager: muestra las tarjetas una debajo de otra.
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = PlanetaAdapter(planetas) { planeta ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra("nombre", planeta.nombre)
            intent.putExtra("icono", planeta.icono)
            intent.putExtra("descripcion", planeta.descripcion)
            intent.putExtra("estado", planeta.estado)
            startActivity(intent)
        }
    }
}
