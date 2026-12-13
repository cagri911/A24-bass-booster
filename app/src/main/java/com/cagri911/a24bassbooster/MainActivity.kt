package com.cagri911.a24bassbooster

import android.media.audiofx.BassBoost
import android.media.audiofx.LoudnessEnhancer
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial

class MainActivity : AppCompatActivity() {

    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var isEnabledEffect = false
    private var currentBassStrength: Short = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val switchEnable = findViewById<SwitchMaterial>(R.id.switchEnable)
        val sliderBass = findViewById<Slider>(R.id.sliderBass)
        val tvBassValue = findViewById<TextView>(R.id.tvBassValue)
        val btnReset = findViewById<Button>(R.id.btnReset)

        initAudioEffects()

        switchEnable.setOnCheckedChangeListener { _, isChecked ->
            isEnabledEffect = isChecked
            applyEffects()
        }

        sliderBass.addOnChangeListener { _, value, _ ->
            currentBassStrength = value.toInt().coerceIn(0, 1000).toShort()
            tvBassValue.text = "Bass Seviyesi: $currentBassStrength / 1000"
            applyEffects()
        }

        btnReset.setOnClickListener {
            currentBassStrength = 0
            sliderBass.value = 0f
            tvBassValue.text = "Bass Seviyesi: 0 / 1000"
            applyEffects()
        }
    }

    private fun initAudioEffects() {
        try {
            bassBoost = BassBoost(0, 0)
        } catch (_: Exception) {
            bassBoost = null
        }

        try {
            loudnessEnhancer = LoudnessEnhancer(0)
        } catch (_: Exception) {
            loudnessEnhancer = null
        }
    }

    private fun applyEffects() {
        try {
            bassBoost?.apply {
                setStrength(currentBassStrength)
                enabled = isEnabledEffect
            }
        } catch (_: Exception) {
        }

        try {
            val gainMb = if (isEnabledEffect) {
                (currentBassStrength * 1.2).toInt().coerceIn(0, 1200)
            } else {
                0
            }
            loudnessEnhancer?.apply {
                setTargetGain(gainMb)
                enabled = isEnabledEffect
            }
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            bassBoost?.release()
            loudnessEnhancer?.release()
        } catch (_: Exception) {
        }
    }
}
