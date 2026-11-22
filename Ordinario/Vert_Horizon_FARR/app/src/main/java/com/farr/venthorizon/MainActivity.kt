package com.farr.venthorizon

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var editDato: EditText
    private lateinit var txtResultado: TextView
    private lateinit var txtEventos: TextView
    private val eventos = mutableListOf<String>()

    companion object {
        private const val TAG = "VertHorizonFARR"
        private const val KEY_DATO = "dato"
        private const val KEY_RESULTADO = "resultado"
        private const val KEY_EVENTOS = "eventos"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        editDato = findViewById(R.id.editDato)
        txtResultado = findViewById(R.id.txtResultado)
        txtEventos = findViewById(R.id.txtEventos)

        if (savedInstanceState != null) {
            editDato.setText(savedInstanceState.getString(KEY_DATO, ""))
            txtResultado.text = savedInstanceState.getString(KEY_RESULTADO, "El dato aparecerá aquí")
            eventos.addAll(savedInstanceState.getStringArrayList(KEY_EVENTOS) ?: emptyList())
        }
        findViewById<Button>(R.id.btnMostrar).setOnClickListener {
            val dato = editDato.text.toString()
            txtResultado.text = if (dato.isBlank()) "Primero escribe un dato." else "Dato capturado: $dato"
        }
        registrarEvento("onCreate(): se creó la actividad")
    }

    override fun onStart() { super.onStart(); registrarEvento("onStart(): la actividad es visible") }
    override fun onResume() { super.onResume(); registrarEvento("onResume(): puedes interactuar") }
    override fun onPause() { registrarEvento("onPause(): la actividad pierde el foco"); super.onPause() }
    override fun onStop() { registrarEvento("onStop(): la actividad ya no es visible"); super.onStop() }
    override fun onDestroy() { registrarEvento("onDestroy(): la actividad se destruye"); super.onDestroy() }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_DATO, editDato.text.toString())
        outState.putString(KEY_RESULTADO, txtResultado.text.toString())
        outState.putStringArrayList(KEY_EVENTOS, ArrayList(eventos))
        super.onSaveInstanceState(outState)
    }

    private fun registrarEvento(mensaje: String) {
        Log.d(TAG, mensaje)
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        eventos.add(mensaje)
        if (eventos.size > 12) eventos.removeAt(0)
        if (::txtEventos.isInitialized) txtEventos.text = eventos.asReversed().joinToString("\n")
    }
}
