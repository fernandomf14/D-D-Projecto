package com.example.dicerollerdd
import android.view.LayoutInflater
import android.view.ViewGroup
import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.TextView
import android.widget.Toast
import androidx.camera.camera2.pipe.core.Log
import androidx.fragment.app.Fragment
import com.example.dicerollerdd.databinding.FragmentTirarBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TirarFragment : Fragment() {

    private var _binding: FragmentTirarBinding? = null
    private val binding get() = _binding!!
    private val historial = mutableListOf<Tirada>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = FragmentTirarBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("ajustes", Context.MODE_PRIVATE)

        // ====== Chips ======
        val chips = listOf(binding.chipD4, binding.chipD6, binding.chipD8, binding.chipD20)
        for (chip in chips) {

            // Estado inicial
            chip.isChecked = false
            chip.setChipBackgroundColorResource(R.color.background)

            // Elegir el color de texto/icono según modo oscuro o claro
            val colorTextRes = if (resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
            ) R.color.chip_icon_text_night else R.color.caja_1

            chip.setTextColor(resources.getColor(colorTextRes, null))
            chip.setChipIconTintResource(colorTextRes)

            // Listener
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    chip.setChipBackgroundColorResource(R.color.naranja)
                    chip.setTextColor(resources.getColor(R.color.textoBlanco, null))
                    chip.setChipIconTintResource(R.color.textoBlanco)
                } else {
                    chip.setChipBackgroundColorResource(R.color.background)
                    chip.setTextColor(resources.getColor(colorTextRes, null))
                    chip.setChipIconTintResource(colorTextRes)
                }
            }
        }

        // ====== Switches ======
        val estados = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )

        // Thumb (círculo)
        val thumbColors = intArrayOf(
            resources.getColor(R.color.switch_thumb_on, null),
            resources.getColor(R.color.switch_thumb_off, null)
        )

        val trackColors = intArrayOf(
            resources.getColor(R.color.switch_track_on, null),
            resources.getColor(R.color.switch_track_off, null)
        )

        listOf(binding.switchMin, binding.switchMax).forEach { sw ->
            sw.thumbTintList = ColorStateList(estados, thumbColors)
            sw.trackTintList = ColorStateList(estados, trackColors)
            sw.setTextColor(resources.getColor(R.color.textoBlanco, null))
        }

        // ====== Botón Lanzar ======
        binding.btnLanzar.setOnClickListener {

            val vibracionActiva = prefs.getBoolean("vibracion_activa", true)
            val duracion = prefs.getInt("vibracion_duracion", 200)

            if (vibracionActiva) {
                val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duracion.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duracion.toLong())
                }
            }

            val dadosSeleccionados = mutableListOf<Dado>()
            if (binding.chipD4.isChecked) dadosSeleccionados.add(Dado("d4",4))
            if (binding.chipD6.isChecked) dadosSeleccionados.add(Dado("d6",6))
            if (binding.chipD8.isChecked) dadosSeleccionados.add(Dado("d8",8))
            if (binding.chipD20.isChecked) dadosSeleccionados.add(Dado("d20",20))

            val aplicarMinimo = binding.switchMin.isChecked
            val aplicarMaximo = binding.switchMax.isChecked

            if (dadosSeleccionados.isEmpty()) {
                Toast.makeText(context, "No has seleccionado ningún dado, inténtalo de nuevo.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.resultadosContainer.removeAllViews()
            var sumaTotal = 0

            for (dado in dadosSeleccionados) {
                var resultado = (1..dado.caras).random()
                if (aplicarMinimo) resultado = 1
                if (aplicarMaximo) resultado = dado.caras
                dado.resultado = resultado
                sumaTotal += resultado

                val tv = TextView(requireContext()).apply {
                    text = "${dado.nombre}: $resultado"
                    textSize = 18f
                    setTextColor(resources.getColor(R.color.textoBlanco))
                }
                binding.resultadosContainer.addView(tv)
            }

            binding.txtResultado.text = sumaTotal.toString()
            binding.txtResultado.setTextColor(resources.getColor(R.color.textoBlanco))

            val nuevaTirada = Tirada(dadosSeleccionados.toList(), sumaTotal)
            historial.add(nuevaTirada)
            guardarHistorial(nuevaTirada)

            // Reset
            chips.forEach { it.isChecked = false }
            binding.switchMin.isChecked = false
            binding.switchMax.isChecked = false
        }
    }

    private fun guardarHistorial(nuevaTirada: Tirada) {
        val prefs = requireContext().getSharedPreferences("tiradas", Context.MODE_PRIVATE)
        val gson = Gson()
        val historialActual = cargarHistorial().toMutableList()
        historialActual.add(nuevaTirada)
        prefs.edit().putString("historial", gson.toJson(historialActual)).apply()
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
