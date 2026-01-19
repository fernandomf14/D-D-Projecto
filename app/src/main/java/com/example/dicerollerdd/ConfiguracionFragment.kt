package com.example.dicerollerdd

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatDelegate
import com.example.dicerollerdd.databinding.FragmentConfiguracionBinding

class ConfiguracionFragment : Fragment() {
    private var _binding: FragmentConfiguracionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentConfiguracionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("ajustes", Context.MODE_PRIVATE)

        // ====== Sonido ======
        binding.switchSonido.isChecked = prefs.getBoolean("sonido", true)
        binding.switchSonido.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("sonido", isChecked).apply()
        }

        // ====== Vibración ======
        binding.switchVibracion.isChecked = prefs.getBoolean("vibracion_activa", true)
        binding.seekVibracion.progress = prefs.getInt("vibracion_duracion", 50)

        binding.switchVibracion.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("vibracion_activa", isChecked).apply()
        }

        binding.seekVibracion.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                prefs.edit().putInt("vibracion_duracion", progress).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // SeekBar
        binding.seekVibracion.progressTintList = ColorStateList.valueOf(resources.getColor(R.color.naranja))
        binding.seekVibracion.thumbTintList = ColorStateList.valueOf(resources.getColor(R.color.naranja))
        binding.seekVibracion.progressBackgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.gris_claro))

        // Switches
        val estados = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        binding.switchTemaOscuro.thumbTintList = ColorStateList(estados, intArrayOf(resources.getColor(R.color.naranja), resources.getColor(R.color.gris_claro)))
        binding.switchSonido.thumbTintList = ColorStateList(estados, intArrayOf(resources.getColor(R.color.naranja), resources.getColor(R.color.gris_claro)))
        binding.switchVibracion.thumbTintList = ColorStateList(estados, intArrayOf(resources.getColor(R.color.naranja), resources.getColor(R.color.gris_claro)))

        val temaOscuroActivado = prefs.getBoolean("tema_oscuro", false)
        binding.switchTemaOscuro.isChecked = temaOscuroActivado


        if (temaOscuroActivado) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Listener del switch para cambiar tema
        binding.switchTemaOscuro.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            // Guardar preferencia
            prefs.edit().putBoolean("tema_oscuro", isChecked).apply()
        }

        // Text color para switches
        binding.switchTemaOscuro.setTextColor(resources.getColor(R.color.textoBlanco))
        binding.switchSonido.setTextColor(resources.getColor(R.color.textoBlanco))
        binding.switchVibracion.setTextColor(resources.getColor(R.color.textoBlanco))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
