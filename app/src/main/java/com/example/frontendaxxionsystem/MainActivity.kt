package com.example.frontendaxxionsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.frontendaxxionsystem.data.local.SessionManager
import com.example.frontendaxxionsystem.login.ui.login.LoginScreen
import com.example.frontendaxxionsystem.ui.dashboard.DashboardScreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(this)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navControllerMaestro = rememberNavController()
                    NavHost(
                        navController = navControllerMaestro,
                        startDestination = "login"
                    ){
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navControllerMaestro.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("dashboard") {
                            DashboardScreen(navControllerMaestro)
                        }
                    }
                }
            }
        }
    }
}

