package com.petrescue.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.petrescue.app.R
import com.petrescue.app.data.repository.FirebaseRepository
import com.petrescue.app.databinding.ActivityAuthBinding
import com.petrescue.app.ui.dashboard.MainActivity
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val repo = FirebaseRepository()
    private var isLoginTab = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupButtons()
    }

    private fun setupTabs() {
        binding.btnTabLogin.setOnClickListener { switchTab(true) }
        binding.btnTabRegister.setOnClickListener { switchTab(false) }
    }

    private fun switchTab(login: Boolean) {
        isLoginTab = login
        binding.btnTabLogin.isSelected    = login
        binding.btnTabRegister.isSelected = !login
        binding.layoutLogin.visibility    = if (login) View.VISIBLE else View.GONE
        binding.layoutRegister.visibility = if (login) View.GONE else View.VISIBLE
        binding.tvError.visibility        = View.GONE
    }

    private fun setupButtons() {
        binding.btnLogin.setOnClickListener { handleLogin() }
        binding.btnRegister.setOnClickListener { handleRegister() }
    }

    private fun handleLogin() {
        val email = binding.etLoginEmail.text.toString().trim()
        val pass  = binding.etLoginPass.text.toString()
        if (email.isEmpty() || pass.isEmpty()) {
            showError("Por favor llena todos los campos")
            return
        }
        setLoading(true)
        lifecycleScope.launch {
            val result = repo.login(email, pass)
            setLoading(false)
            result.fold(
                onSuccess = { goToDashboard() },
                onFailure = { showError(friendlyError(it.message)) }
            )
        }
    }

    private fun handleRegister() {
        val name  = binding.etRegName.text.toString().trim()
        val email = binding.etRegEmail.text.toString().trim()
        val pass  = binding.etRegPass.text.toString()
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            showError("Por favor llena todos los campos")
            return
        }
        if (pass.length < 6) {
            showError("La contraseña debe tener al menos 6 caracteres")
            return
        }
        setLoading(true)
        lifecycleScope.launch {
            val result = repo.register(name, email, pass)
            setLoading(false)
            result.fold(
                onSuccess = { goToDashboard() },
                onFailure = { showError(friendlyError(it.message)) }
            )
        }
    }

    private fun goToDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun showError(msg: String) {
        binding.tvError.text = msg
        binding.tvError.visibility = View.VISIBLE
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled    = !loading
        binding.btnRegister.isEnabled = !loading
    }

    private fun friendlyError(msg: String?): String = when {
        msg == null                            -> "Error desconocido"
        msg.contains("no user record")        -> "No encontramos esa cuenta"
        msg.contains("password is invalid")   -> "Contraseña incorrecta"
        msg.contains("email address is already") -> "Ese correo ya tiene cuenta"
        msg.contains("badly formatted")       -> "El correo no es válido"
        msg.contains("too-many-requests")     -> "Demasiados intentos. Intenta más tarde"
        else -> "Error: $msg"
    }
}
