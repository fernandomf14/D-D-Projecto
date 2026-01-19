package com.example.dicerollerdd

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistorialAdapter(
    private var lista: List<Tirada>
) : RecyclerView.Adapter<HistorialAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val fecha: TextView = view.findViewById(R.id.txtFecha)
        val detalle: TextView = view.findViewById(R.id.txtDetalle)
        val total: TextView = view.findViewById(R.id.txtTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tirada, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tirada = lista[position]
        holder.total.text = tirada.total.toString()
        holder.detalle.text = tirada.dados.joinToString(" + ") { it.nombre }
        holder.fecha.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            .format(Date(tirada.fecha))
    }

    override fun getItemCount() = lista.size

    fun actualizar(nuevaLista: List<Tirada>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}