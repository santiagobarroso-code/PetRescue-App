package com.petrescue.app.ui.auth

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.petrescue.app.R
import com.petrescue.app.ui.dashboard.MainActivity
import com.petrescue.app.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        lifecycleScope.launch {
            delay(1500)
            val user = FirebaseAuth.getInstance().currentUser
            val prefs = getSharedPreferences("petrescue_prefs", MODE_PRIVATE)
            val onboardingDone = prefs.getBoolean("onboarding_done", false)

            val intent = when {
                user != null       -> Intent(this@SplashActivity, MainActivity::class.java)
                onboardingDone     -> Intent(this@SplashActivity, AuthActivity::class.java)
                else               -> Intent(this@SplashActivity, OnboardingActivity::class.java)
            }
            startActivity(intent)
            finish()
        }
    }
}
