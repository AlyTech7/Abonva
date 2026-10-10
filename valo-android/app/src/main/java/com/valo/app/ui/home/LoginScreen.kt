package com.valo.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.valo.app.data.LoginRequest
import com.valo.app.data.NetworkModule
import com.valo.app.ui.theme.ValoBgDeep
import com.valo.app.ui.theme.ValoDanger
import com.valo.app.ui.theme.ValoSignal
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoggedIn: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val nightText = Color(0xFFEEF2F7)
    val nightDim = Color(0xFF8B9CB3)

    Column(
        Modifier
            .fillMaxSize()
            .background(ValoBgDeep)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, androidx.compose.ui.Alignment.CenterVertically),
    ) {
        Text("VALO", style = MaterialTheme.typography.displayMedium, color = ValoSignal)
        Text("Ve el gasto antes de que cobren.", style = MaterialTheme.typography.bodyLarge, color = nightText)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = nightFieldColors(nightText, nightDim),
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = nightFieldColors(nightText, nightDim),
        )
        if (error != null) Text(error!!, color = ValoDanger, style = MaterialTheme.typography.bodyMedium)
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
            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = ValoSignal, contentColor = ValoBgDeep),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (loading) "Conectando…" else "Entrar al radar")
        }
    }
}

@Composable
private fun nightFieldColors(text: Color, dim: Color) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = text,
    unfocusedTextColor = text,
    focusedContainerColor = Color(0xFF121A28),
    unfocusedContainerColor = Color(0xFF121A28),
    focusedBorderColor = ValoSignal,
    unfocusedBorderColor = dim,
    focusedLabelColor = dim,
    unfocusedLabelColor = dim,
    cursorColor = ValoSignal,
)
