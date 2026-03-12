package com.example.frontendaxxionsystem.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.frontendaxxionsystem.login.data.remote.RetrofitClient
import com.example.frontendaxxionsystem.login.data.remote.dto.UserProfileResponse
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(navControllerPadre: NavController) {
    val colorNegro = Color(0xFF121212)
    val navControllerInterno = rememberNavController()

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorNegro)
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navControllerInterno,
                startDestination = "home",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("home") {VistaHome()}
                composable("perfil") {PerfilVista()}
                composable("alquiler") {VistaAlquiler()}
                composable("mantenimiento") {VistaMantenimiento()}
                composable("activos") {VistaActivos()}
            }
            FabOrbitalMenu(
                navController = navControllerInterno
            )
        }
    }
}

@Composable
fun PerfilVista() {
    var perfil by remember { mutableStateOf<UserProfileResponse?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.api.obtenerPerfil()
            if (response.isSuccessful) {
                perfil = response.body()
            } else {
                error = "Error al obtener datos: ${response.code()}"
            }
        } catch (e: Exception) {
            error = "Error de  ${e.message}"
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (cargando) {
            CircularProgressIndicator(color = Color(0xFF00A86B))
        } else if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        } else {
            Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF00A86B), modifier = Modifier.size(100.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Mi Perfil", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(32.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                    Text("Nombre", color = Color.Gray, fontSize = 12.sp)
                    Text(perfil?.nombre ?: "N/A", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Correo Electrónico", color = Color.Gray, fontSize = 12.sp)
                    Text(perfil?.email ?: "N/A", color = Color.White, fontSize = 18.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Rol de Seguridad", color = Color.Gray, fontSize = 12.sp)
                    Text(perfil?.roles?.joinToString() ?: "N/A", color = Color(0xFF00A86B), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun VistaHome() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo Inicio", color = Color.White)
    }
}

@Composable
fun VistaAlquiler() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo Alquileres", color = Color.White)
    }
}

@Composable
fun VistaMantenimiento() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo Mantenimiento", color = Color.White)
    }
}

@Composable
fun VistaActivos() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo Activos Tecnológicos", color = Color.White)
    }
}