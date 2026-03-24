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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.powerteam.rutinasfit.viewmodel.OnboardingViewModel
import com.powerteam.rutinasfit.model.HealthGoal
import com.powerteam.rutinasfit.model.Method

/* ─── Paleta ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val AccentOrange = Color(0xFFF97316)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val SelectedBorder = Color(0xFF0EA5A4)
private val UnselectedBorder = Color(0xFFBBBBBB)

@Composable
fun GoalMethodScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = viewModel()
) {
    val state by viewModel.onboardingState.collectAsState()
    var selectedGoal by remember { mutableStateOf(state.healthGoal) }
    var selectedMethod by remember { mutableStateOf(state.method) }
    val scroll = rememberScrollState()

    val canContinue = selectedGoal.isNotBlank() && selectedMethod.isNotBlank()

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
            // Indicador de paso
            Text("Paso 2 de 3", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ── Icono decorativo ── */
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Accent.copy(alpha = 0.12f))
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Text("🎯", fontSize = 28.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Objetivo de salud",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "¿Qué quieres lograr con tu entrenamiento?",
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        /* ── Opciones de objetivo ── */
        val goalIcons = listOf("🔥", "⚖️", "💪")
        val goalColors = listOf(Color(0xFFEF4444), AccentOrange, Accent)
        HealthGoal.values().forEachIndexed { index, goal ->
            val isSelected = selectedGoal == goal.name
            GoalOptionCard(
                emoji = goalIcons[index],
                title = goal.displayName,
                accentColor = goalColors[index],
                isSelected = isSelected,
                onClick = { selectedGoal = goal.name }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(28.dp))

        /* ── Método ── */
        Text(
            "¿Cómo deseas conseguirlo?",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text("Elige el enfoque que mejor se adapte a ti", color = TextSecondary, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(16.dp))

        Method.values().forEach { method ->
            val isSelected = selectedMethod == method.name
            MethodOptionCard(
                title = method.displayName,
                description = method.description,
                isSelected = isSelected,
                onClick = { selectedMethod = method.name }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "No te preocupes, luego puedes cambiarlo.",
            color = TextSecondary.copy(alpha = 0.7f),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        /* ── Botón Siguiente ── */
        Button(
            onClick = {
                viewModel.updateHealthGoal(selectedGoal)
                viewModel.updateMethod(selectedMethod)
                navController.navigate("target_weight")
            },
            enabled = canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFCCCCCC),
                disabledContentColor = Color(0xFF888888)
            )
        ) {
            Text("Siguiente", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ── Componentes ── */

@Composable
private fun GoalOptionCard(
    emoji: String,
    title: String,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) SelectedBorder else UnselectedBorder
    val bg = if (isSelected) SelectedBorder.copy(alpha = 0.08f) else CardBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                title,
                color = if (isSelected) TextPrimary else TextSecondary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MethodOptionCard(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) SelectedBorder else UnselectedBorder
    val bg = if (isSelected) SelectedBorder.copy(alpha = 0.08f) else CardBg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = if (isSelected) TextPrimary else TextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    description,
                    color = TextSecondary.copy(alpha = 0.75f),
                    fontSize = 12.sp
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
