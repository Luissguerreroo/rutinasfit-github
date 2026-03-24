package com.powerteam.rutinasfit.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.powerteam.rutinasfit.viewmodel.StepCounterViewModel
import com.powerteam.rutinasfit.repository.ProfileRepository
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/* ─── Paleta ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val AccentGreen = Color(0xFF4ADE80)
private val AccentOrange = Color(0xFFF97316)
private val AccentTeal = Color(0xFF2DD4BF)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)

@Composable
fun HomeScreen(
    navController: NavController? = null,
    userName: String = "",
    photoUrl: String? = null,
    stepCounterViewModel: StepCounterViewModel? = null
) {
    val scroll = rememberScrollState()
    val today = remember { LocalDate.now() }

    // Leer nivel real del usuario desde Firestore
    var userNivel by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val repo = ProfileRepository()
                val result = repo.getLatestRoutine()
                if (result.isSuccess && result.getOrNull() != null) {
                    val nivel = result.getOrNull()!!["nivel"] as? String ?: ""
                    if (nivel.isNotBlank()) {
                        userNivel = nivel.replaceFirstChar { it.uppercase() }
                    }
                }
                if (userNivel == null) {
                    val profileResult = repo.getUserProfile()
                    if (profileResult.isSuccess) {
                        val level = profileResult.getOrNull()?.activityLevel ?: ""
                        userNivel = if (level.isNotBlank()) level.replaceFirstChar { it.uppercase() } else "Avanzado"
                    } else {
                        userNivel = "Avanzado"
                    }
                }
            } catch (_: Exception) {
                userNivel = "Avanzado"
            }
        }
    }

    // Step counter
    val stepState = stepCounterViewModel?.state?.collectAsState()
    var showManualDialog by remember { mutableStateOf(false) }

    // Pedir permiso ACTIVITY_RECOGNITION en Android 10+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) stepCounterViewModel?.startListening()
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }
    // Semana actual (Dom - Sáb)
    val startOfWeek = remember {
        today.minusDays(today.dayOfWeek.value.toLong() % 7)
    }
    val weekDays = remember {
        (0..6).map { startOfWeek.plusDays(it.toLong()) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom)))
            .verticalScroll(scroll)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        /* ══════════════ HEADER ══════════════ */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar placeholder
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    com.powerteam.rutinasfit.component.ProfilePhoto(
                        photoUrl = photoUrl,
                        modifier = Modifier.size(46.dp),
                        iconTint = Accent,
                        iconSize = 24.dp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "¡Hola, ${userName.ifEmpty { "Usuario" }}! 💪",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Prepárate para entrenar", color = TextSecondary, fontSize = 13.sp)
                }
            }
            Row {
                IconButton(onClick = { }) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(24.dp))
                }
                IconButton(onClick = { }) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(24.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        /* ══════════════ RUTINA DEL DÍA ══════════════ */
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Accent, AccentGreen)))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "🏋️ Rutina del Día",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val dayName = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("es"))
                            .replaceFirstChar { it.uppercase() }
                        val monthName = today.month.getDisplayName(TextStyle.FULL, Locale("es"))
                            .replaceFirstChar { it.uppercase() }
                        Text(
                            "$dayName, ${today.dayOfMonth} de $monthName",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                    }
                    // Botón INICIAR solo si no es día de descanso
                    val todaySchedule = getDailyRoutine(today.dayOfWeek, userNivel ?: "")
                    if (todaySchedule.route != null) {
                        Button(
                            onClick = { navController?.navigate(todaySchedule.route) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text("INICIAR", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ CALENDARIO SEMANAL ══════════════ */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val dayAbbr = listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
            weekDays.forEachIndexed { index, date ->
                val isToday = date == today
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (isToday) Modifier.background(Accent) else Modifier
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(
                        dayAbbr[index],
                        color = if (isToday) Color.White else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${date.dayOfMonth}",
                        color = if (isToday) Color.White else TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))



        /* ══════════════ TARJETA RUTINA DEL DÍA (según día de la semana) ══════════════ */
        val dailyRoutine = getDailyRoutine(today.dayOfWeek, userNivel ?: "")

        Text(
            "Rutina del Día",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (dailyRoutine.route != null) {
            // Día de entrenamiento
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable { navController?.navigate(dailyRoutine.route) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    // Header con gradiente
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(
                                Brush.horizontalGradient(dailyRoutine.gradientColors),
                                RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(dailyRoutine.emoji, fontSize = 50.sp)
                        // Solo mostrar badge cuando el nivel ya cargó
                        if (userNivel != null) {
                            Surface(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .align(Alignment.TopEnd),
                                shape = RoundedCornerShape(10.dp),
                                color = dailyRoutine.badgeColor
                            ) {
                                Text(
                                    "  ${dailyRoutine.badge}  ",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Info
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "${dailyRoutine.emoji} ${dailyRoutine.title}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            dailyRoutine.description,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RoutineInfoChip("⏱️", dailyRoutine.duration)
                            RoutineInfoChip("🔥", dailyRoutine.calories)
                            RoutineInfoChip("💪", dailyRoutine.exerciseCount)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { navController?.navigate(dailyRoutine.route) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = dailyRoutine.buttonColor),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Text("VER EJERCICIOS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        } else {
            // Día de descanso
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🧘", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Día de Descanso",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Hoy toca recuperar energías 💤\nDescansa, hidrátate y prepárate para mañana.",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            "💡 Tip: Estira suavemente 10 min para mejorar la recuperación",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            color = Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        /* ── Programa Semanal (mini vista) ── */
        Text(
            "📅 Programa Semanal",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                val weekSchedule = listOf(
                    "Lun" to "🏋️ Pecho & Tríceps",
                    "Mar" to "🦵 Piernas & Femorales",
                    "Mié" to "💪 Espalda & Bíceps",
                    "Jue" to "🏋️ Pecho, Tríceps & Hombros",
                    "Vie" to "🦵 Piernas & Femorales",
                    "Sáb" to "💪 Bíceps, Tríceps & Abdominales",
                    "Dom" to "🧘 Descanso"
                )
                val todayDayIndex = when (today.dayOfWeek) {
                    DayOfWeek.MONDAY -> 0
                    DayOfWeek.TUESDAY -> 1
                    DayOfWeek.WEDNESDAY -> 2
                    DayOfWeek.THURSDAY -> 3
                    DayOfWeek.FRIDAY -> 4
                    DayOfWeek.SATURDAY -> 5
                    DayOfWeek.SUNDAY -> 6
                    else -> -1
                }
                weekSchedule.forEachIndexed { index, (day, routine) ->
                    val isToday = index == todayDayIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isToday) Modifier
                                    .background(
                                        Accent.copy(alpha = 0.08f),
                                        RoundedCornerShape(10.dp)
                                    ) else Modifier
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            day,
                            color = if (isToday) Accent else TextSecondary,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            modifier = Modifier.width(36.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            routine,
                            color = if (isToday) TextPrimary else TextSecondary,
                            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (isToday) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Accent
                            ) {
                                Text(
                                    "HOY",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ══════════════ PODÓMETRO / ACTIVIDAD DIARIA ══════════════ */
        val steps = stepState?.value?.todaySteps ?: 0
        val distKm = stepState?.value?.distanceKm ?: 0f
        val calories = stepState?.value?.caloriesBurned ?: 0
        val goalSteps = stepState?.value?.goalSteps ?: 10_000
        val sensorAvailable = stepState?.value?.isAvailable ?: false
        val progress = if (goalSteps > 0) (steps.toFloat() / goalSteps).coerceIn(0f, 1f) else 0f

        Text(
            "🚶 Actividad del Día",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Tarjeta principal con anillo de progreso
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF374151)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Anillo de progreso con pasos
                Box(
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val animatedProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = tween(durationMillis = 1000),
                        label = "stepProgress"
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        val radius = (size.minDimension - strokeWidth) / 2
                        val topLeft = Offset(
                            (size.width - radius * 2) / 2,
                            (size.height - radius * 2) / 2
                        )
                        // Fondo del anillo
                        drawArc(
                            color = Color.White.copy(alpha = 0.1f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        // Progreso
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF4ADE80),
                                    Color(0xFF0EA5A4),
                                    Color(0xFF4ADE80)
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚶", fontSize = 24.sp)
                        Text(
                            "%,d".format(steps),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp
                        )
                        Text(
                            "/ %,d pasos".format(goalSteps),
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Métricas: Distancia · Calorías · Progreso
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StepMetricItem(
                        icon = "📏",
                        value = "%.2f".format(distKm),
                        label = "km",
                        color = Color(0xFF60A5FA)
                    )
                    StepMetricItem(
                        icon = "🔥",
                        value = "%,d".format(calories),
                        label = "kcal",
                        color = Color(0xFFF97316)
                    )
                    StepMetricItem(
                        icon = "🎯",
                        value = "${(progress * 100).toInt()}%",
                        label = "meta",
                        color = Color(0xFF4ADE80)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Barra de progreso lineal
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Progreso diario",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            color = AccentGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = AccentGreen,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Botón para agregar pasos/km manualmente
                if (!sensorAvailable) {
                    Text(
                        "⚠️ Sensor no disponible — ingresa datos manualmente",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                OutlinedButton(
                    onClick = { showManualDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreen)
                ) {
                    Text("➕ Registrar pasos o km", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        // Diálogo para ingresar pasos/km manualmente
        if (showManualDialog) {
            ManualStepDialog(
                onDismiss = { showManualDialog = false },
                onAddSteps = { stepsToAdd ->
                    stepCounterViewModel?.addManualSteps(stepsToAdd)
                    showManualDialog = false
                },
                onAddKm = { km ->
                    stepCounterViewModel?.addManualKm(km)
                    showManualDialog = false
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ RESUMEN SEMANAL ══════════════ */
        Text(
            "Resumen Semanal",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("Pasos hoy", "%,d".format(steps), "de %,d".format(goalSteps), Accent, Modifier.weight(1f))
            StatCard("Distancia", "%.1f km".format(distKm), "caminados", AccentOrange, Modifier.weight(1f))
            StatCard("Calorías", "%,d".format(calories), "quemadas", AccentTeal, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ══════════════ TIP DEL DÍA ══════════════ */
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("💡 Tip del Día", color = Accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Beber agua antes de cada comida ayuda a controlar el apetito y mejora tu rendimiento.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════════ PROGRAMA SEMANAL DE RUTINAS ═══════════ */
/* ══════════════════════════════════════════════════════ */

private data class DailyRoutineInfo(
    val title: String,
    val emoji: String,
    val description: String,
    val duration: String,
    val calories: String,
    val exerciseCount: String,
    val route: String?,               // null = descanso
    val gradientColors: List<Color>,
    val badgeColor: Color,
    val badge: String,
    val buttonColor: Color
)

/**
 * Programa semanal:
 * Lunes    → Pecho & Tríceps
 * Martes   → Piernas & Femorales
 * Miércoles → Espalda & Bíceps
 * Jueves   → Pecho, Tríceps & Hombros
 * Viernes  → Piernas & Femorales
 * Sábado   → Espalda & Bíceps
 * Domingo  → Descanso
 */
private fun getDailyRoutine(dayOfWeek: DayOfWeek, userNivel: String = ""): DailyRoutineInfo {
    val nivelBadge = if (userNivel.isNotBlank()) userNivel else "Intermedio"
    return when (dayOfWeek) {
        DayOfWeek.MONDAY -> DailyRoutineInfo(
            title = "Pecho & Tríceps",
            emoji = "🏋️",
            description = "7 ejercicios + 20 min cardio",
            duration = "~75 min",
            calories = "550 kcal",
            exerciseCount = "7 ejercicios",
            route = "routine_detail",
            gradientColors = listOf(Color(0xFF0EA5A4), Color(0xFF4ADE80)),
            badgeColor = Color(0xFFF97316),
            badge = nivelBadge,
            buttonColor = Color(0xFF0EA5A4)
        )
        DayOfWeek.TUESDAY -> DailyRoutineInfo(
            title = "Piernas & Femorales",
            emoji = "🦵",
            description = "7 ejercicios + 20 min cardio",
            duration = "50-80 min",
            calories = "380-620 kcal",
            exerciseCount = "3-7 ejercicios",
            route = "leg_routine_detail",
            gradientColors = listOf(Color(0xFFEF4444), Color(0xFF8B5CF6)),
            badgeColor = Color(0xFFF97316),
            badge = nivelBadge,
            buttonColor = Color(0xFFEF4444)
        )
        DayOfWeek.FRIDAY -> DailyRoutineInfo(
            title = "Piernas & Femorales",
            emoji = "🦵",
            description = "9 ejercicios + 20 min cardio",
            duration = "55-95 min",
            calories = "320-620 kcal",
            exerciseCount = "4-9 ejercicios",
            route = "friday_leg_routine_detail",
            gradientColors = listOf(Color(0xFFEF4444), Color(0xFF8B5CF6)),
            badgeColor = Color(0xFFF97316),
            badge = nivelBadge,
            buttonColor = Color(0xFFEF4444)
        )
        DayOfWeek.WEDNESDAY -> DailyRoutineInfo(
            title = "Espalda & Bíceps",
            emoji = "💪",
            description = "7 ejercicios + 20 min cardio",
            duration = "~75 min",
            calories = "500 kcal",
            exerciseCount = "7 ejercicios",
            route = "back_biceps_detail",
            gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6)),
            badgeColor = Color(0xFFF97316),
            badge = nivelBadge,
            buttonColor = Color(0xFF3B82F6)
        )
        DayOfWeek.THURSDAY -> DailyRoutineInfo(
            title = "Pecho, Tríceps & Hombros",
            emoji = "🏋️",
            description = "9 ejercicios + 20 min cardio",
            duration = "45-75 min",
            calories = "380-580 kcal",
            exerciseCount = "6-9 ejercicios",
            route = "chest_triceps_shoulder_detail",
            gradientColors = listOf(Color(0xFFF97316), Color(0xFFEF4444)),
            badgeColor = Color(0xFFF97316),
            badge = nivelBadge,
            buttonColor = Color(0xFFF97316)
        )
        DayOfWeek.SATURDAY -> DailyRoutineInfo(
            title = "Espalda & Bíceps",
            emoji = "💪",
            description = "6-8 ejercicios + 20 min cardio",
            duration = "~80 min",
            calories = "420-700 kcal",
            exerciseCount = "7-9 ejercicios",
            route = "back_biceps_detail",
            gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6)),
            badgeColor = Color(0xFFF97316),
            badge = nivelBadge,
            buttonColor = Color(0xFF3B82F6)
        )
        DayOfWeek.SUNDAY -> DailyRoutineInfo(
            title = "Descanso",
            emoji = "🧘",
            description = "Recupera energías para la próxima semana",
            duration = "-",
            calories = "-",
            exerciseCount = "-",
            route = null,
            gradientColors = listOf(Color(0xFF4ADE80), Color(0xFF2DD4BF)),
            badgeColor = Color(0xFF4ADE80),
            badge = "Descanso",
            buttonColor = Color(0xFF4ADE80)
        )
        else -> getDailyRoutine(DayOfWeek.SUNDAY, userNivel)
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════════════ COMPONENTES INTERNOS ═══════════════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun RoutineInfoChip(icon: String, text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StepMetricItem(icon: String, value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            value,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ManualStepDialog(
    onDismiss: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onAddKm: (Float) -> Unit
) {
    var inputMode by remember { mutableStateOf("pasos") } // "pasos" o "km"
    var textValue by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1A2E),
        title = {
            Text(
                "Registrar Actividad",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                // Selector pasos/km
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("pasos" to "🚶 Pasos", "km" to "📏 Kilómetros").forEach { (mode, label) ->
                        FilterChip(
                            selected = inputMode == mode,
                            onClick = { inputMode = mode; textValue = "" },
                            label = {
                                Text(
                                    label,
                                    color = if (inputMode == mode) Color.White else Color.White.copy(0.7f),
                                    fontSize = 13.sp
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF0EA5A4),
                                containerColor = Color.White.copy(alpha = 0.1f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { textValue = it.filter { c -> c.isDigit() || c == '.' } },
                    label = {
                        Text(
                            if (inputMode == "pasos") "Número de pasos" else "Kilómetros",
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    },
                    placeholder = {
                        Text(
                            if (inputMode == "pasos") "Ej: 2000" else "Ej: 1.5",
                            color = Color.White.copy(alpha = 0.3f)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF0EA5A4),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        cursorColor = Color(0xFF4ADE80)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (inputMode == "km" && textValue.isNotEmpty()) {
                    val km = textValue.toFloatOrNull() ?: 0f
                    val estimatedSteps = ((km * 1000f) / 0.762f).toInt()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "≈ %,d pasos estimados".format(estimatedSteps),
                        color = Color(0xFF4ADE80).copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (inputMode == "pasos") {
                        textValue.toIntOrNull()?.let { onAddSteps(it) }
                    } else {
                        textValue.toFloatOrNull()?.let { onAddKm(it) }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5A4)),
                shape = RoundedCornerShape(10.dp),
                enabled = textValue.isNotBlank()
            ) {
                Text("Agregar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.White.copy(alpha = 0.7f))
            }
        }
    )
}
