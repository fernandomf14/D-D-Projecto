package com.example.dicerollerdd

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import com.example.dicerollerdd.databinding.FragmentEstadisticaBinding
import com.example.dicerollerdd.databinding.FragmentHistoricoBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class EstadisticaFragment : Fragment() {

    private var _binding: FragmentEstadisticaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentEstadisticaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Calcular datos y colocarlos en el gráfico de frecuencia de tiradas
        crearGraficoFrecuencia()

        //Calcular datos y colocarlos en el gráfico de tiradas
        crearGraficoLanzamiento()
    }

    private fun crearGraficoFrecuencia(){
        val historial = cargarHistorial()
        val frecuencias = IntArray(6)

        for (tirada in historial) {
            if (tirada.total in 1..6) {
                frecuencias[tirada.total - 1]++
            }
        }

        val entries = frecuencias.mapIndexed { index, value ->
            BarEntry(index.toFloat(), value.toFloat())
        }

        val colores = listOf(
            resources.getColor(R.color.barra_1, null),
            resources.getColor(R.color.barra_2, null)
        )

        val labels = listOf("1", "2", "3", "4","5","6")

        val xAxis = binding.barChart.xAxis
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.granularity = 1f
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        val dataSet = BarDataSet(entries, "")
        dataSet.colors = colores

        val data = BarData(dataSet)
        data.barWidth = 0.9f // ancho de barra

        //binding.barChart.setExtraOffsets(16f, 16f, 16f, 16f)
        binding.barChart.data = data
        binding.barChart.legend.isEnabled = false
        binding.barChart.description.isEnabled = false
        binding.barChart.setFitBars(true)
        binding.barChart.invalidate()
    }

    private fun crearGraficoLanzamiento() {
        val historial = cargarHistorial()
        val contarDados = mutableMapOf<Int,Int>()

        for (tirada in historial) {
            for (dado in tirada.dados) {
                contarDados[dado.caras] = (contarDados[dado.caras] ?: 0) + 1
            }
        }

        val entries = contarDados.map { (caras, cantidad) ->
            PieEntry(cantidad.toFloat(), "D$caras")
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            ContextCompat.getColor(requireContext(), R.color.barra_3),
            ContextCompat.getColor(requireContext(), R.color.barra_4)
        )
        val data = PieData(dataSet)

        binding.pieChart.data = data
        binding.pieChart.description.isEnabled = false
        binding.pieChart.legend.isEnabled = false
        binding.pieChart.invalidate()
    }

    private fun cargarHistorial(): List<Tirada> {
        val prefs = requireContext().getSharedPreferences("tiradas", Context.MODE_PRIVATE)
        val json = prefs.getString("historial", null) ?: return emptyList()

        val gson = Gson()
        val type = object : TypeToken<List<Tirada>>() {}.type
        return gson.fromJson(json, type)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}