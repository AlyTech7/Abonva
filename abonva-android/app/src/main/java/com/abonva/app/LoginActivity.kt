package com.abonva.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.abonva.app.data.GoogleLoginRequest
import com.abonva.app.data.LoginRequest
import com.abonva.app.data.NetworkModule
import com.abonva.app.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (SessionStore.token(this) != null) {
            goMain()
            return
        }
        com.abonva.app.ui.AbonvaSafeArea.install(this, lightContent = true)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.abonva.app.ui.AbonvaSafeArea.protectAll(
            binding.root,
            top = true,
            bottom = true,
            sides = true,
            extraTopDp = 8f,
            extraBottomDp = 8f,
        )

        com.abonva.app.ui.AbonvaMotion.enter(
            binding.brandBlock,
            binding.loginCard,
            binding.orbitInner,
        )

        if (BuildConfig.DEBUG && intent.getBooleanExtra("demo", false)) {
            binding.emailInput.setText("demo@abonva.app")
            binding.passwordInput.setText("abonva1234")
            attemptLogin()
        }

        binding.loginButton.setOnClickListener {
            com.abonva.app.ui.AbonvaMotion.pulse(binding.loginButton)
            attemptLogin()
        }
        binding.openRegisterButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            overridePendingTransition(
                com.abonva.app.R.anim.abonva_fade_in,
                com.abonva.app.R.anim.abonva_fade_out,
            )
        }
        binding.googleLoginButton.setOnClickListener {
            com.abonva.app.ui.AbonvaMotion.pulse(binding.googleLoginButton)
            attemptGoogleLogin()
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

    private fun attemptGoogleLogin() {
        binding.googleLoginButton.isEnabled = false
        binding.textError.visibility = View.GONE
        lifecycleScope.launch {
            try {
                val idToken = GoogleSignInHelper.requestIdToken(this@LoginActivity)
                val res = NetworkModule.api.loginGoogle(GoogleLoginRequest(idToken))
                SessionStore.save(this@LoginActivity, res.token, res.user.displayName)
                goMain()
            } catch (e: Exception) {
                showError(e.message ?: "Error con Google")
                binding.googleLoginButton.isEnabled = true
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
