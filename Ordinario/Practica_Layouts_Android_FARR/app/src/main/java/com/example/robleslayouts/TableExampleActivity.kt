package com.example.robleslayouts

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TableExampleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_table)
        findViewById<TextView>(R.id.backTable).setOnClickListener { finish() }
        val nombre = findViewById<EditText>(R.id.tableName)
        val planeta = findViewById<EditText>(R.id.tablePlanet)
        val nivel = findViewById<EditText>(R.id.tableLevel)
        val resultado = findViewById<TextView>(R.id.tableResult)
        findViewById<Button>(R.id.tableSave).setOnClickListener {
            val n = nombre.text.toString().trim()
            val p = planeta.text.toString().trim()
            val l = nivel.text.toString().trim()
            resultado.text = if (n.isEmpty() || p.isEmpty() || l.isEmpty())
                "Completa los tres campos para registrar la misión."
            else "✓ Registro listo: $n · $p · nivel $l"
        }
    }
}
