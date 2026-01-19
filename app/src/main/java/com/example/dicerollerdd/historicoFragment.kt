package com.example.dicerollerdd

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dicerollerdd.databinding.ActivityMainBinding
import com.example.dicerollerdd.databinding.FragmentHistoricoBinding
import com.example.dicerollerdd.databinding.FragmentTirarBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class historicoFragment : Fragment() {

    private var _binding: FragmentHistoricoBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: HistorialAdapter
    private var historial: MutableList<Tirada> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHistoricoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        historial = cargarHistorial()

        adapter = HistorialAdapter(historial)

        binding.recyclerHistorial.adapter = adapter
        binding.recyclerHistorial.layoutManager = LinearLayoutManager(requireContext())
        binding.filterGroup.check(R.id.btnDiarias)  // O btnTodas
        binding.filterGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener  // ignorar desmarcado

            val MILIS_DIA = 24L * 60 * 60 * 1000
            val MILIS_SEMANA = 7L * MILIS_DIA
            val MILIS_MES = 30L * MILIS_DIA

            val ahora = System.currentTimeMillis()

            // 1️⃣ Recargamos el historial actualizado
            val historialActualizado = cargarHistorial()

            // 2️⃣ Aplicamos filtro según botón
            val filtradas = when (checkedId) {
                R.id.btnDiarias -> historialActualizado.filter { it.fecha >= ahora - MILIS_DIA }
                R.id.btnSemana -> historialActualizado.filter { it.fecha >= ahora - MILIS_SEMANA }
                R.id.btnMes -> historialActualizado.filter { it.fecha >= ahora - MILIS_MES }
                else -> historialActualizado
            }

            // 3️⃣ Actualizamos el adapter
            adapter.actualizar(filtradas)
        }

        binding.btnBorrarHistorial.setOnClickListener {
            if (historial.isNotEmpty()) {
                historial.clear()
                adapter.actualizar(historial) // Actualiza el RecyclerView

                // Borra también de SharedPreferences
                val prefs = requireContext().getSharedPreferences("tiradas", Context.MODE_PRIVATE)
                prefs.edit().remove("historial").apply()

                Toast.makeText(context, "Historial borrado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarHistorial(): MutableList<Tirada> {
        val prefs = requireContext().getSharedPreferences("tiradas", Context.MODE_PRIVATE)
        val json = prefs.getString("historial", null) ?: return mutableListOf()

        val gson = Gson()
        val type = object : TypeToken<List<Tirada>>() {}.type
        return gson.fromJson<List<Tirada>>(json, type).toMutableList()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

