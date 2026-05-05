package com.example.trashit

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.trashit.ui.theme.TrashItTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        setContent {
            TrashItTheme {

                // ─── НАВИГАЦИОНЕН СТЕК ────────────────────────────────────────
                // Пази история на екраните за да работи бутонът назад правилно
                var screenStack by remember {
                    val currentUser = FirebaseAuth.getInstance().currentUser
                    val startScreen = when {
                        currentUser == null -> "login"
                        currentUser.email == OPERATOR_EMAIL -> "operator"
                        else -> "home"
                    }
                    mutableStateOf(listOf(startScreen))
                }

                val currentScreen = screenStack.last()

                fun navigateTo(screen: String) {
                    screenStack = screenStack + screen
                }

                fun navigateBack() {
                    if (screenStack.size > 1) {
                        screenStack = screenStack.dropLast(1)
                    }
                }

                fun navigateAndClearStack(screen: String) {
                    screenStack = listOf(screen)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {

                        "login" -> LoginScreen(
                            onLoginSuccess = { email ->
                                if (email == OPERATOR_EMAIL) {
                                    navigateAndClearStack("operator")
                                } else {
                                    navigateAndClearStack("home")
                                }
                            },
                            onNavigateToRegister = { navigateTo("register") },
                            onExitApp = { finish() },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "register" -> RegisterScreen(
                            onRegisterSuccess = { navigateAndClearStack("login") },
                            onBack = { navigateBack() },
                            onExitApp = { finish() },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "home" -> HomeScreen(
                            onNavigateToScanner = { navigateTo("scanner") },
                            onNavigateToMyReports = { navigateTo("myreports") },
                            onLogout = { navigateAndClearStack("login") },
                            onExitApp = { finish() },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "scanner" -> QRScannerScreen(
                            onBack = { navigateBack() },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "myreports" -> MyReportsScreen(
                            onBack = { navigateBack() },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "operator" -> OperatorScreen(
                            onLogout = { navigateAndClearStack("login") },
                            onExitApp = { finish() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
