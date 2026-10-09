package com.valo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.valo.app.ui.home.HomeScreen
import com.valo.app.ui.home.LoginScreen
import com.valo.app.ui.theme.ValoBg
import com.valo.app.ui.theme.ValoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ValoTheme {
                Surface(Modifier.fillMaxSize().background(ValoBg)) {
                    var token by remember { mutableStateOf<String?>(null) }
                    var name by remember { mutableStateOf("VALO") }
                    if (token == null) {
                        LoginScreen(
                            onLoggedIn = { t, display ->
                                token = t
                                name = display
                            },
                        )
                    } else {
                        HomeScreen(token = token!!, displayName = name, onLogout = { token = null })
                    }
                }
            }
        }
    }
}
