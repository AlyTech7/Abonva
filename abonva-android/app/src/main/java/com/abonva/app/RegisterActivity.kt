package com.abonva.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.abonva.app.data.GoogleLoginRequest
import com.abonva.app.data.NetworkModule
import com.abonva.app.data.RegisterRequest
import com.abonva.app.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.abonva.app.ui.AbonvaSafeArea.install(this, lightContent = true)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.abonva.app.ui.AbonvaSafeArea.protectAll(
            binding.root,
            top = true,
            bottom = true,
            sides = true,
            extraTopDp = 8f,
            extraBottomDp = 8f,
        )

        com.abonva.app.ui.AbonvaMotion.enter(binding.root)

        binding.registerButton.setOnClickListener {
            com.abonva.app.ui.AbonvaMotion.pulse(binding.registerButton)
            attemptRegister()
        }
        binding.googleRegisterButton.setOnClickListener {
            com.abonva.app.ui.AbonvaMotion.pulse(binding.googleRegisterButton)
            attemptGoogleRegister()
        }
    }

    private fun attemptRegister() {
        val name = binding.nameInput.text?.toString()?.trim().orEmpty()
        val email = binding.registerEmailInput.text?.toString()?.trim().orEmpty()
        val password = binding.registerPasswordInput.text?.toString().orEmpty()
        if (name.length < 2 || email.isBlank() || password.length < 6) {
            Toast.makeText(this, "Nombre, email y contraseña (mín. 6)", Toast.LENGTH_SHORT).show()
            return
        }
        binding.registerButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val res = NetworkModule.api.register(RegisterRequest(email, password, name))
                SessionStore.save(this@RegisterActivity, res.token, res.user.displayName)
                startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, e.message ?: "Error de registro", Toast.LENGTH_SHORT).show()
                binding.registerButton.isEnabled = true
            }
        }
    }

    private fun attemptGoogleRegister() {
        binding.googleRegisterButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val idToken = GoogleSignInHelper.requestIdToken(this@RegisterActivity)
                val res = NetworkModule.api.loginGoogle(GoogleLoginRequest(idToken))
                SessionStore.save(this@RegisterActivity, res.token, res.user.displayName)
                startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, e.message ?: "Error con Google", Toast.LENGTH_SHORT).show()
                binding.googleRegisterButton.isEnabled = true
            }
        }
    }
}
