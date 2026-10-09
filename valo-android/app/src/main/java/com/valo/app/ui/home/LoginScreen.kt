package com.valo.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.valo.app.data.LoginRequest
import com.valo.app.data.NetworkModule
import com.valo.app.ui.theme.ValoDim
import com.valo.app.ui.theme.ValoSignal
import com.valo.app.ui.theme.ValoText
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoggedIn: (String, String) -> Unit) {
    var email by remember { mutableStateOf("demo@valo.app") }
    var password by remember { mutableStateOf("valo1234") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, androidx.compose.ui.Alignment.CenterVertically),
    ) {
        Text("VALO", color = ValoSignal)
        Text("Ve el gasto antes de que cobren.", color = ValoText)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors(),
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors(),
        )
        if (error != null) Text(error!!, color = androidx.compose.ui.graphics.Color(0xFFFF4D4D))
        Button(
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        val res = NetworkModule.api.login(LoginRequest(email, password))
                        onLoggedIn("Bearer ${res.token}", res.user.displayName)
                    } catch (e: Exception) {
                        error = e.message ?: "Error de login"
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = ValoSignal, contentColor = ValoText),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (loading) "Conectando…" else "Entrar al radar")
        }
        Text("demo@valo.app / valo1234", color = ValoDim)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ValoText,
    unfocusedTextColor = ValoText,
    focusedContainerColor = androidx.compose.ui.graphics.Color(0xFF121820),
    unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFF121820),
    focusedBorderColor = ValoSignal,
    unfocusedBorderColor = ValoDim,
    focusedLabelColor = ValoDim,
    unfocusedLabelColor = ValoDim,
)
