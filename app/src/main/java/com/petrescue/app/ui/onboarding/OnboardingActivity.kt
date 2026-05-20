package com.petrescue.app.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.petrescue.app.databinding.ActivityOnboardingBinding
import com.petrescue.app.ui.auth.AuthActivity

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private var currentStep = 0

    private val steps = listOf(
        Triple("📸", "Registra a tu mascota",
            "Una foto del hocico crea una identidad digital única. Sin collar, sin microchip."),
        Triple("🗺️", "GPS colaborativo",
            "La comunidad de Puebla reporta avistamientos en tiempo real. Cuando tu mascota se pierda, activamos la red completa."),
        Triple("🏠", "Red de refugios",
            "Conectado a todos los refugios y veterinarios de Puebla. Si tu mascota aparece, recibes una notificación al instante.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateStep()

        binding.btnNext.setOnClickListener {
            if (currentStep < steps.size - 1) {
                currentStep++
                updateStep()
            } else {
                finishOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun updateStep() {
        val (emoji, title, desc) = steps[currentStep]
        binding.tvEmoji.text  = emoji
        binding.tvTitle.text  = title
        binding.tvDesc.text   = desc
        binding.tvStep.text   = "${currentStep + 1} / ${steps.size}"
        binding.btnNext.text  = if (currentStep == steps.size - 1) "Crear cuenta gratis →" else "Siguiente →"

        // Dots
        binding.dot1.alpha = if (currentStep == 0) 1f else 0.3f
        binding.dot2.alpha = if (currentStep == 1) 1f else 0.3f
        binding.dot3.alpha = if (currentStep == 2) 1f else 0.3f
    }

    private fun finishOnboarding() {
        getSharedPreferences("petrescue_prefs", MODE_PRIVATE)
            .edit().putBoolean("onboarding_done", true).apply()
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
