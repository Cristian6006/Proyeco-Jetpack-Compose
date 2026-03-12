package com.example.frontendaxxionsystem.ui.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FabOrbitalMenu(navController: NavController) {
    val colorJade = Color(0xFF00A86B)
    val colorNegro = Color(0xFF121212)
    val colorGrisOscuro = Color(0xFF1E1E1E)

    var isOpen by remember {mutableStateOf(false)}

    val transition = updateTransition(targetState =isOpen, label = "fab_transition")

    val expansionProgress by transition.animateFloat(
        transitionSpec = {spring(dampingRatio = 0.7f, Spring.StiffnessLow)},
        label = "expansion"
    ) {if (it) 1f else 0f}

    val infiniteTransition = rememberInfiniteTransition("pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isOpen) 1f else 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_anim"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if(expansionProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = (16 * expansionProgress).dp)
                    .background(Color.Black.copy(alpha = 0.7f * expansionProgress))
                    .clickable(
                        interactionSource  = remember {MutableInteractionSource()},
                        indication = null,
                    ) { isOpen = false }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (expansionProgress > 0f) {
                Canvas(modifier = Modifier
                    .size(240.dp)
                    .rotate(rotation)
                    .alpha(expansionProgress)
                ) {
                    drawArc(
                        color = colorJade.copy(alpha = 0.3f),
                        startAngle = 0f, sweepAngle = 100f, useCenter = false,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawArc(
                        color = colorJade.copy(alpha = 0.3f),
                        startAngle = 180f, sweepAngle = 100f, useCenter = false,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = colorJade.copy(alpha = 0.1f),
                        radius = 80.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                    )
                }
            }

            val radiusDp = 120f
            val currentRadius = radiusDp * expansionProgress

            SateliteButton(
                icon = Icons.Filled.Home,
                angleDegrees = 180.0,
                radius = currentRadius,
                alpha = expansionProgress,
                color = colorJade,
                onClick = {
                    isOpen = false
                    navegarLimpiandoHistorial(navController, "home")
                }
            )

            SateliteButton(
                icon = Icons.Filled.ShoppingCart,
                angleDegrees = 135.0,
                radius = currentRadius,
                alpha = expansionProgress,
                color = colorJade,
                onClick = {
                    isOpen = false
                    navegarLimpiandoHistorial(navController, "alquiler")
                }
            )

            SateliteButton(
                icon = Icons.Filled.Build,
                angleDegrees = 90.0,
                radius = currentRadius,
                alpha = expansionProgress,
                color = colorJade,
                onClick = {
                    isOpen = false
                    navegarLimpiandoHistorial(navController, "mantenimiento")
                }
            )

            SateliteButton(
                icon = Icons.Filled.Computer,
                angleDegrees = 45.0,
                radius = currentRadius,
                alpha = expansionProgress,
                color = colorJade,
                onClick = {
                    isOpen = false
                    navegarLimpiandoHistorial(navController, "activos")
                }
            )

            SateliteButton(
                icon = Icons.Filled.Person,
                angleDegrees = 0.0,
                radius = currentRadius,
                alpha = expansionProgress,
                color = colorJade,
                onClick = {
                    isOpen = false
                    navegarLimpiandoHistorial(navController, "perfil")
                }
            )

            FloatingActionButton(
                onClick = {isOpen = !isOpen},
                modifier = Modifier
                    .size(64.dp)
                    .scale(if (!isOpen) pulseScale else 1f)
                    .rotate(if (isOpen) 45f else 0f),
                shape = CircleShape,
                containerColor = colorJade,
                contentColor = colorNegro,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Menú Principal",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun SateliteButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    angleDegrees: Double,
    radius: Float,
    alpha: Float,
    color: Color,
    onClick: () -> Unit
) {
    val angleRadians = angleDegrees * (PI / 180.0)
    val x = radius * cos(angleRadians)
    val y = radius * sin(angleRadians)

    SmallFloatingActionButton(
        onClick = onClick,
        modifier = Modifier
            .offset(x = x.dp, y = (-y).dp)
            .alpha(alpha)
            .scale(alpha),
        shape = CircleShape,
        containerColor = Color(0xFF1E1E1E),
        contentColor = color
    ) {
        Icon(imageVector = icon, contentDescription = null)
    }
}

private fun navegarLimpiandoHistorial(navController: NavController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo("home") {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
