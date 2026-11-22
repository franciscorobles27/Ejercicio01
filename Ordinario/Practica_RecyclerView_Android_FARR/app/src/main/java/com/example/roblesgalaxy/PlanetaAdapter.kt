package com.example.roblesgalaxy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlanetaAdapter(
    private val planetas: List<Planeta>,
    private val alSeleccionar: (Planeta) -> Unit
) : RecyclerView.Adapter<PlanetaAdapter.PlanetaHolder>() {

    // Holder: guarda las vistas de cada tarjeta para reutilizarlas.
    class PlanetaHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val icono: TextView = vista.findViewById(R.id.iconoPlaneta)
        val nombre: TextView = vista.findViewById(R.id.nombrePlaneta)
        val descripcion: TextView = vista.findViewById(R.id.descripcionPlaneta)
        val estado: TextView = vista.findViewById(R.id.estadoPlaneta)
    }

    // Adapter: crea las tarjetas cuando hacen falta.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanetaHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_planeta, parent, false)
        return PlanetaHolder(vista)
    }

    // Adapter: coloca los datos del planeta en la tarjeta.
    override fun onBindViewHolder(holder: PlanetaHolder, position: Int) {
        val planeta = planetas[position]
        holder.icono.text = planeta.icono
        holder.nombre.text = planeta.nombre
        holder.descripcion.text = planeta.descripcion
        holder.estado.text = "● ${planeta.estado}"
        holder.itemView.setOnClickListener { alSeleccionar(planeta) }
    }

    override fun getItemCount(): Int = planetas.size
}
