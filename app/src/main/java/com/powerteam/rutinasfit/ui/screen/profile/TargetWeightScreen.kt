package com.powerteam.rutinasfit.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.powerteam.rutinasfit.viewmodel.OnboardingViewModel
import kotlin.math.pow
import kotlin.math.roundToInt

/* ─── Paleta ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val AccentTeal = Color(0xFF2DD4BF)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)

@Composable
fun TargetWeightScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = viewModel()
) {
    val userInfoState by viewModel.userInfoState.collectAsState()
    val onboardingState by viewModel.onboardingState.collectAsState()
    val scroll = rememberScrollState()

    val height = userInfoState.height.toDoubleOrNull() ?: 0.0
    val normalMin = if (height > 0) (18.5 * (height / 100).pow(2)).roundToInt() else 0
    val normalMax = if (height > 0) (24.9 * (height / 100).pow(2)).roundToInt() else 0

    // Peso objetivo: empieza desde el peso que el usuario ingresó en "Sobre Ti"
    val currentWeight = userInfoState.weight.toIntOrNull() ?: 0
    val defaultWeight = if (currentWeight > 0) currentWeight
                        else if (normalMin > 0 && normalMax > 0) ((normalMin + normalMax) / 2)
                        else 70
    var weightValue by remember {
        mutableStateOf(onboardingState.targetWeight.toIntOrNull() ?: defaultWeight)
    }
    var useKg by remember { mutableStateOf(true) }

    val displayWeight = if (useKg) weightValue else (weightValue * 2.205).roundToInt()
    val unit = if (useKg) "kg" else "lbs"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom)))
            .verticalScroll(scroll)
            .padding(20.dp)
    ) {
        /* ── Header ── */
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = TextSecondary)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("Paso 3 de 3", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ── Icono ── */
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AccentTeal.copy(alpha = 0.12f))
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Text("📋", fontSize = 28.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Personaliza tu objetivo",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Necesitamos este dato para mayor eficiencia",
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(30.dp))

        /* ── Toggle kg / lbs ── */
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            UnitToggle("kg", useKg) { useKg = true }
            UnitToggle("lbs", !useKg) { useKg = false }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ── Rango IMC ── */
        if (normalMin > 0 && normalMax > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Según la escala de IMC, tu rango de", color = TextSecondary, fontSize = 13.sp)
                    Text(
                        "peso normal está entre $normalMin–$normalMax kg.",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        /* ── Selector de peso ── */
        Text(
            "¿Cuánto deseas pesar?",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Peso selector con flechas
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Flecha arriba
            IconButton(
                onClick = { weightValue++ },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardBg)
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir", tint = Accent, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Peso actual (grande, destacado)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .background(Accent.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .border(2.dp, Accent, RoundedCornerShape(16.dp))
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "$displayWeight",
                        color = Accent,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        unit,
                        color = Accent.copy(alpha = 0.7f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Flecha abajo
            IconButton(
                onClick = { if (weightValue > 30) weightValue-- },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardBg)
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Bajar", tint = Accent, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Valores contextuales
            Row(
                modifier = Modifier.fillMaxWidth(0.6f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val prev = if (useKg) "${weightValue - 1}" else "${((weightValue - 1) * 2.205).roundToInt()}"
                val next = if (useKg) "${weightValue + 1}" else "${((weightValue + 1) * 2.205).roundToInt()}"
                Text(prev, color = TextSecondary.copy(alpha = 0.5f), fontSize = 16.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.weight(1f))
                Text(next, color = TextSecondary.copy(alpha = 0.5f), fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        /* ── Botón Siguiente ── */
        Button(
            onClick = {
                viewModel.updateTargetWeight(weightValue.toString())
                navController.navigate("register")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = Color.White
            )
        ) {
            Text("Crear cuenta y continuar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun UnitToggle(label: String, isActive: Boolean, onClick: () -> Unit) {
    val bg = if (isActive) Accent else CardBg
    val textColor = if (isActive) Color.White else TextSecondary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = textColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}