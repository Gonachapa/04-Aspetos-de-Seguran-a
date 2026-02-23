package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : FragmentActivity() {
    private val biometricPromptManager by lazy {
        BiometricPromptManager(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val sharedPreferences = remember {
                    context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
                }
                var username by remember {
                    mutableStateOf(sharedPreferences.getString("username", null))
                }

                if (username == null) {
                    LoginScreen(
                        onLoginSuccess = { loggedInUsername ->
                            sharedPreferences.edit().putString("username", loggedInUsername).apply()
                            username = loggedInUsername
                        },
                        onBiometricLoginClick = {
                            biometricPromptManager.showBiometricPrompt(
                                activity = this,
                                onSuccess = {
                                    // In a real app, you'd look up the user by their ID from secure storage
                                    val savedUsername = sharedPreferences.getString("username", "BiometricUser") ?: "BiometricUser"
                                    sharedPreferences.edit().putString("username", savedUsername).apply()
                                    username = savedUsername
                                    Toast.makeText(context, "Biometric login successful", Toast.LENGTH_SHORT).show()
                                },
                                onError = { errorString ->
                                    Toast.makeText(context, errorString, Toast.LENGTH_SHORT).show()
                                }
                            )
                        },
                        isBiometricAvailable = biometricPromptManager.isBiometricAvailable()
                    )
                } else {
                    WelcomeScreen(username)
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(username: String?) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Welcome, $username!")
    }
}
