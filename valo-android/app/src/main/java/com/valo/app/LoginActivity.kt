package com.valo.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.valo.app.data.LoginRequest
import com.valo.app.data.NetworkModule
import com.valo.app.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (SessionStore.token(this) != null) {
            goMain()
            return
        }
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        com.valo.app.ui.ValoMotion.enter(
            binding.brandBlock,
            binding.loginCard,
            binding.orbitInner,
        )

        // Debug: adb shell am start -n com.valo.app/.LoginActivity --ez demo true
        if (BuildConfig.DEBUG && intent.getBooleanExtra("demo", false)) {
            binding.emailInput.setText("demo@valo.app")
            binding.passwordInput.setText("valo1234")
            attemptLogin()
        }

        binding.loginButton.setOnClickListener {
            com.valo.app.ui.ValoMotion.pulse(binding.loginButton)
            attemptLogin()
        }
        binding.openRegisterButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            overridePendingTransition(
                com.valo.app.R.anim.valo_fade_in,
                com.valo.app.R.anim.valo_fade_out,
            )
        }
        binding.googleLoginButton.setOnClickListener {
            Toast.makeText(this, "Google Sign-In pendiente de configurar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun attemptLogin() {
        val email = binding.emailInput.text?.toString()?.trim().orEmpty()
        val password = binding.passwordInput.text?.toString().orEmpty()
        if (email.isBlank() || password.isBlank()) {
            showError("Introduce email y contraseña")
            return
        }
        binding.loginButton.isEnabled = false
        binding.loginButton.text = "Conectando…"
        binding.textError.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val res = NetworkModule.api.login(LoginRequest(email, password))
                SessionStore.save(this@LoginActivity, res.token, res.user.displayName)
                goMain()
            } catch (e: Exception) {
                showError(e.message ?: "Error de login")
                binding.loginButton.isEnabled = true
                binding.loginButton.text = "Entrar al radar"
            }
        }
    }

    private fun showError(msg: String) {
        binding.textError.text = msg
        binding.textError.visibility = View.VISIBLE
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
