package com.example.frontendaxxionsystem.login.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.*
import com.example.frontendaxxionsystem.R
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import androidx.core.graphics.toColorInt


@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(),
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Crossfade(
        targetState = uiState,
        animationSpec = tween(
            durationMillis = 1500,
            easing = FastOutSlowInEasing
        ),
        label = "Transición Login"
    ) { estadoActual ->

        when (estadoActual) {

            is LoginUiState.Splash -> {
                SplashScreen()
            }

            is LoginUiState.IngresandoCredenciales, is LoginUiState.Error, is LoginUiState.Cargando -> {
                IngresoCredencialesScreen(
                    viewModel = viewModel,
                    estadoActual = estadoActual
                )
            }

            is LoginUiState.SolicitandoBiometria -> {
                BiometriaScreen(
                    onAceptar = { viewModel.finalizarFlujoLogin() },
                    onOmitir = { viewModel.finalizarFlujoLogin() }
                )
            }

            is LoginUiState.Exito -> {
                ExitoScreen(onAnimacionTerminada = onLoginSuccess)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngresoCredencialesScreen(
    viewModel: LoginViewModel,
    estadoActual: LoginUiState
) {
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val isPasswordVisible by viewModel.isPasswordVisible.collectAsState()
    val passwordStrength by viewModel.passwordStrength.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(text = "Bienvenido de nuevo", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { viewModel.onEmailChanged(it) },
            label = { Text("Correo Electrónico") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { viewModel.onPasswordChanged(it) },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { viewModel.togglePasswordVisibility() }) {
                    Icon(imageVector = image, contentDescription = "Mostrar contraseña")
                }
            }
        )

        if (password.isNotEmpty()) {
            LinearProgressIndicator(
                progress = passwordStrength,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = when {
                    passwordStrength < 0.4f -> MaterialTheme.colorScheme.error
                    passwordStrength < 0.8f -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.primary
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (estadoActual is LoginUiState.Error) {
            Text(
                text = estadoActual.mensaje,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Button(
                onClick = { viewModel.realizarLogin() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = estadoActual !is LoginUiState.Cargando && email.isNotBlank() && password.isNotBlank()
            ) {
                if (estadoActual !is LoginUiState.Cargando) {
                    Text("Iniciar Sesión")
                }
            }

            if (estadoActual is LoginUiState.Cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
fun SplashScreen() {

    val infiniteTransition = rememberInfiniteTransition(label = "rotacion")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
        ),
        label = "angulo_gradiente"
    )

    val radianes = Math.toRadians(angle.toDouble())
    val brush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF000000),
            Color(0xFF003322),
            Color(0xFF00A86B)
        ),
        start = Offset(0f, 0f),
        end = Offset(
            (cos(radianes) * 1000).toFloat(),
            (sin(radianes) * 1000).toFloat()
        )
    )

    val textoCompleto = "Bienvenido\nAxxion System..."
    var textoMostrado by remember { mutableStateOf("") }

    LaunchedEffect(key1 = textoCompleto) {
        for (i in textoCompleto.indices) {
            textoMostrado = textoCompleto.substring(0, i + 1)
            delay(60)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.3f), shape = MaterialTheme.shapes.large)
                .padding(32.dp)
        ) {
            Text(
                text = "$textoMostrado█",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun BiometriaScreen(
    onAceptar: () -> Unit,
    onOmitir: () -> Unit
) {
    val colorNegro = Color(0xFF121212)
    val colorVerdeJade = Color(0xFF00A86B)
    val colorVerdeClaro = Color(0xFF40E0D0)

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.biometria_anim))

    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations  = LottieConstants.IterateForever,
        speed = 1.2f
    )

    val dynamicProperties = rememberLottieDynamicProperties(
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = "#00A86B".toColorInt(),
            keyPath = arrayOf("**")
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorNegro)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Seguridad Biometrica",
                color = colorVerdeJade,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Habilita Face ID o Huella Dactilar para acceso instantaneo",
                color = Color.LightGray,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .background(
                        color = colorVerdeJade.copy(alpha = 0.15f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )

            LottieAnimation(
                composition = composition,
                progress = { progress },
                dynamicProperties = dynamicProperties,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onAceptar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorVerdeJade,
                    contentColor = colorNegro
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Activar Sensor", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOmitir,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colorVerdeJade
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, colorVerdeJade),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Omitir por ahora")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ExitoScreen(onAnimacionTerminada: () -> Unit) {
    val colorNegro = Color(0xFF121212)
    val colorVerdeJade = Color(0xFF00A86B)
    val colorGrisOscuro = Color(0xFF1E1E1E)

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.exito_anim))

    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        speed = 1.5f
    )



    var mostrarTarjetas by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = Unit) {
        delay(500)
        mostrarTarjetas = true

        delay(2000)

        onAnimacionTerminada()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorNegro)
            .clickable { onAnimacionTerminada() }
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(150.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Acceso Autorizado",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedVisibility(
            visible = mostrarTarjetas,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 600)
            ) + fadeIn(animationSpec = tween(600))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colorGrisOscuro),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colorVerdeJade)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Sesión Segura Iniciada", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Token JWT encriptado", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colorGrisOscuro),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = colorVerdeJade)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Túnel Encriptado", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Conexión activa", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
