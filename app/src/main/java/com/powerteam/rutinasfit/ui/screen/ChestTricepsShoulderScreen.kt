package com.powerteam.rutinasfit.ui.screen

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.powerteam.rutinasfit.R

/* ─── Paleta ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val AccentGreen = Color(0xFF4ADE80)
private val AccentOrange = Color(0xFFF97316)
private val AccentTeal = Color(0xFF2DD4BF)
private val AccentRed = Color(0xFFEF4444)
private val AccentPurple = Color(0xFF8B5CF6)
private val AccentBlue = Color(0xFF3B82F6)
private val AccentYellow = Color(0xFFEAB308)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val DarkBg = Color(0xFF1A1A2E)

/* ─── Modelo ─── */
private data class CTSExercise(
    val name: String,
    val muscle: String,
    val muscleGroup: String,      // "Calentamiento", "Pecho", "Tríceps", "Hombros"
    val setsAdvanced: String,
    val setsIntermediate: String,
    val rest: String,
    val description: String,
    @DrawableRes val gifRes: Int,
    val accentColor: Color,
    val level: Int                // 1 = todos, 2 = intermedio+avanzado, 3 = solo avanzado
)

/* ═══════════════════════════════════════════════════════ */
/* ══════════ EJERCICIOS PECHO – TRÍCEPS – HOMBROS ══════ */
/* ═══════════════════════════════════════════════════════ */

private val allCTSExercises = listOf(
    // ────────── PECHO (4 ejercicios) ──────────
    CTSExercise(
        name = "Press Banca Plana",
        muscle = "Pecho medio · Tríceps",
        muscleGroup = "Pecho",
        setsAdvanced = "4 x 10–12",
        setsIntermediate = "4 x 8–10",
        rest = "2–3 min",
        description = "Acuéstate en banco plano, agarra la barra al ancho de los hombros. Baja controladamente hasta el pecho y empuja con fuerza. Aumenta el peso en cada serie.",
        gifRes = R.drawable.pres_banca_plana_pecho,
        accentColor = Accent,
        level = 1
    ),
    CTSExercise(
        name = "Press Banca Inclinado",
        muscle = "Pecho superior · Deltoides anterior",
        muscleGroup = "Pecho",
        setsAdvanced = "5 x 10",
        setsIntermediate = "4 x 8",
        rest = "2–3 min",
        description = "En banco inclinado a 30–45°, agarra la barra con agarre medio. Baja hasta la parte alta del pecho y empuja arriba. Usa peso pesado y aumenta cada serie.",
        gifRes = R.drawable.press_banca_inclinado_pecho,
        accentColor = AccentGreen,
        level = 1
    ),
    CTSExercise(
        name = "Fondos en Máquina (Pecho)",
        muscle = "Pecho inferior · Tríceps",
        muscleGroup = "Pecho",
        setsAdvanced = "4 x 10–12",
        setsIntermediate = "3 x 10",
        rest = "2 min",
        description = "En la máquina de fondos, inclina el torso ligeramente hacia adelante para enfatizar el pecho. Baja hasta que los brazos formen 90° y empuja arriba contrayendo los pectorales.",
        gifRes = R.drawable.fondos_para_triceps,
        accentColor = AccentOrange,
        level = 2
    ),
    CTSExercise(
        name = "Press Arnold",
        muscle = "Pecho · Deltoides anterior",
        muscleGroup = "Pecho",
        setsAdvanced = "4 x 10–12",
        setsIntermediate = "3 x 10",
        rest = "2 min",
        description = "Sentado con mancuernas a la altura de los hombros y palmas hacia ti. Gira las muñecas hacia afuera mientras empujas hacia arriba hasta extender los brazos. Baja invirtiendo el movimiento de forma controlada.",
        gifRes = R.drawable.press_arnol_hombos,
        accentColor = AccentPurple,
        level = 2
    ),

    // ────────── TRÍCEPS (3 ejercicios) ──────────
    CTSExercise(
        name = "Fondos en Máquina (Tríceps)",
        muscle = "Tríceps · Pecho",
        muscleGroup = "Tríceps",
        setsAdvanced = "4 x 10–12",
        setsIntermediate = "3 x 10",
        rest = "2 min",
        description = "En la máquina de fondos, mantén el torso RECTO (vertical) para enfatizar los tríceps. Baja controladamente hasta que los brazos formen 90° y extiende con fuerza.",
        gifRes = R.drawable.fondos_para_triceps,
        accentColor = AccentRed,
        level = 1
    ),
    CTSExercise(
        name = "Press Banca Agarre Cerrado",
        muscle = "Tríceps · Pecho medio",
        muscleGroup = "Tríceps",
        setsAdvanced = "4 x 10",
        setsIntermediate = "3 x 8",
        rest = "2 min",
        description = "Acuéstate en banco plano con la barra, pero usa un agarre más cerrado (manos separadas al ancho de los hombros o menos). Baja la barra hasta el pecho manteniendo los codos pegados al cuerpo y empuja arriba.",
        gifRes = R.drawable.pres_banca_plana_pecho,
        accentColor = AccentBlue,
        level = 1
    ),
    CTSExercise(
        name = "Extensión de Tríceps",
        muscle = "Tríceps (cabeza larga)",
        muscleGroup = "Tríceps",
        setsAdvanced = "4 x 12",
        setsIntermediate = "3 x 10",
        rest = "90 seg",
        description = "Con barra EZ o mancuerna, extiende los brazos por encima de la cabeza. Baja el peso detrás de la cabeza flexionando solo los codos. Extiende de nuevo contrayendo los tríceps al máximo.",
        gifRes = R.drawable.extension_conbarra,
        accentColor = AccentTeal,
        level = 2
    ),

    // ────────── HOMBROS (2 ejercicios) ──────────
    CTSExercise(
        name = "Elevaciones Laterales",
        muscle = "Deltoides medio",
        muscleGroup = "Hombros",
        setsAdvanced = "4 x 12–15",
        setsIntermediate = "3 x 12",
        rest = "60 seg",
        description = "De pie con una mancuerna en cada mano a los lados. Eleva los brazos lateralmente hasta la altura de los hombros con los codos ligeramente flexionados. Baja de forma lenta y controlada.",
        gifRes = R.drawable.elevacions_para_hombos,
        accentColor = AccentYellow,
        level = 1
    ),
    CTSExercise(
        name = "Press Arnold (Final)",
        muscle = "Deltoides anterior · Deltoides medio",
        muscleGroup = "Hombros",
        setsAdvanced = "4 x 10",
        setsIntermediate = "3 x 8",
        rest = "90 seg",
        description = "Sentado con mancuernas frente al pecho y palmas hacia ti. Gira las muñecas mientras empujas hacia arriba hasta extensión completa. Baja invirtiendo el giro. Controla el movimiento para máxima activación del deltoides.",
        gifRes = R.drawable.press_arnol_hombos,
        accentColor = AccentOrange,
        level = 2
    )
)

/* ─── Calentamiento ─── */
private data class CTSWarmup(
    val name: String,
    val sets: String,
    val description: String,
    @DrawableRes val gifRes: Int
)

private val warmupOptions = listOf(
    CTSWarmup("Plancha", "3 x 30–45 seg · Descanso 30–40 s", "Activa core y hombros", R.drawable.pancha),
    CTSWarmup("Fondos (ligeros)", "2 x 12–15 · Peso corporal", "Activa pecho y tríceps", R.drawable.fondos_para_triceps)
)

/* ─── Niveles ─── */
private val levels = listOf("Principiante", "Intermedio", "Avanzado")

/* ═══════════════════════════════════════════════════════ */
/* ══════════════ PANTALLA PRINCIPAL ═════════════════════ */
/* ═══════════════════════════════════════════════════════ */

@Composable
fun ChestTricepsShoulderScreen(navController: NavController) {
    val scroll = rememberScrollState()
    val context = LocalContext.current
    var selectedLevel by remember { mutableIntStateOf(2) } // 0=Prin, 1=Inter, 2=Avanz

    // Filtrar ejercicios según nivel
    // Avanzado: todos (9), Intermedio: mismo pero menos reps, Principiante: quita 1 por grupo
    val exercises = remember(selectedLevel) {
        when (selectedLevel) {
            0 -> allCTSExercises.filter { it.level <= 1 }  // Principiante: 3P + 2T + 1H = 6
            1 -> allCTSExercises.filter { it.level <= 2 }  // Intermedio: todos (9)
            else -> allCTSExercises                          // Avanzado: todos (9)
        }
    }

    val exerciseCount = exercises.size
    val estimatedTime = when (selectedLevel) {
        0 -> "~45 min"
        1 -> "~60 min"
        else -> "~75 min"
    }
    val estimatedCal = when (selectedLevel) {
        0 -> "380 kcal"
        1 -> "480 kcal"
        else -> "580 kcal"
    }

    // ImageLoader con soporte GIF
    val gifImageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom)))
            .verticalScroll(scroll)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        /* ══════════════ HEADER ══════════════ */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardBg)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Pecho – Tríceps – Hombros",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    "$exerciseCount ejercicios · $estimatedTime · ${levels[selectedLevel]}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        /* ══════════════ SELECTOR DE NIVEL ══════════════ */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            levels.forEachIndexed { index, level ->
                val isSelected = index == selectedLevel
                val chipColor = when (index) {
                    0 -> AccentGreen
                    1 -> AccentOrange
                    else -> AccentRed
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedLevel = index },
                    label = {
                        Text(
                            level,
                            color = if (isSelected) Color.White else TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chipColor,
                        containerColor = CardBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ══════════════ BANNER INFO ══════════════ */
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            when (selectedLevel) {
                                0 -> listOf(AccentGreen, AccentTeal)
                                1 -> listOf(AccentOrange, Accent)
                                else -> listOf(AccentRed, AccentPurple)
                            }
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "🏋️ Pecho – Tríceps – Hombros · ${levels[selectedLevel]}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(estimatedTime, color = Color.White.copy(0.8f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$exerciseCount ejercicios · $estimatedCal", color = Color.White.copy(0.8f), fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("⏱️ Descanso: 2–3 min · ➕ Sube peso cada serie", color = Color.White.copy(0.7f), fontSize = 11.sp)
                    }
                    Icon(
                        Icons.Default.PlayCircle,
                        contentDescription = "Iniciar",
                        tint = Color.White,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ CALENTAMIENTO ══════════════ */
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🔥 Calentamiento (elige 1)", color = AccentOrange, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(10.dp))
                warmupOptions.forEachIndexed { i, option ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(option.gifRes).crossfade(true).build(),
                            imageLoader = gifImageLoader,
                            contentDescription = option.name,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Opción ${i + 1}: ${option.name}", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(option.sets, color = TextSecondary, fontSize = 12.sp)
                            Text("👉 ${option.description}", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    if (i < warmupOptions.lastIndex) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("— o —", color = TextSecondary.copy(0.5f), fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ══════════════ SECCIONES POR GRUPO MUSCULAR ══════════════ */
        val groups = listOf(
            "🔥 PECHO" to "Pecho",
            "💪 TRÍCEPS" to "Tríceps",
            "🏹 HOMBROS" to "Hombros"
        )

        groups.forEach { (header, group) ->
            val groupExercises = exercises.filter { it.muscleGroup == group }
            if (groupExercises.isNotEmpty()) {
                // Encabezado de sección
                Text(
                    header,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                groupExercises.forEachIndexed { index, exercise ->
                    // Calcular número global
                    val globalIndex = exercises.indexOf(exercise) + 1
                    CTSExerciseGifCard(
                        index = globalIndex,
                        exercise = exercise,
                        imageLoader = gifImageLoader,
                        selectedLevel = selectedLevel
                    )
                    if (index < groupExercises.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        /* ══════════════ CARDIO FINAL ══════════════ */
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316))))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🏃 Cardio Final", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("20 minutos de trotadora o bicicleta estática", color = Color.White.copy(0.85f), fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(0.2f)) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Trotadora", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(0.2f)) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Bicicleta", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    Text("20\nmin", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 26.sp, textAlign = TextAlign.Center)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ══════════════ NOTA FINAL ══════════════ */
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🧘 Finalización", color = Accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Estiramiento de pecho, tríceps y hombros – 2 minutos. Descanso 2–3 minutos entre series. Mantén la técnica correcta y aumenta peso progresivamente en cada serie.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ══════════════ HORA DE TU PROTEÍNA ══════════════ */
        var proteinTaken by remember { mutableStateOf(false) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { proteinTaken = !proteinTaken },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (proteinTaken) Color(0xFF1B5E20).copy(alpha = 0.15f) else CardBg
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🥤", fontSize = 36.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (proteinTaken) "¡Proteína tomada! ✅" else "¡Hora de tu proteína!",
                        color = if (proteinTaken) AccentGreen else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        if (proteinTaken) "Bien hecho, tu cuerpo te lo agradecerá 💪"
                        else "Toma tu batido de proteína post-entreno dentro de los próximos 30 min 🍗",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = if (proteinTaken) "Completado" else "Marcar completado",
                    tint = if (proteinTaken) AccentGreen else TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════ TARJETA DE EJERCICIO CTS CON GIF ═══════════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun CTSExerciseGifCard(
    index: Int,
    exercise: CTSExercise,
    imageLoader: ImageLoader,
    selectedLevel: Int
) {
    var expanded by remember { mutableStateOf(false) }

    // Mostrar repeticiones según nivel
    val displaySets = when (selectedLevel) {
        2 -> exercise.setsAdvanced        // Avanzado
        else -> exercise.setsIntermediate  // Intermedio y Principiante usan sets intermedias
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            /* ── Cabecera con info ── */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Número del ejercicio
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(exercise.accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$index",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        exercise.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        exercise.muscle,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                // Series badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = exercise.accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        displaySets,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = exercise.accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Expand icon
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            /* ── Contenido expandido: GIF + descripción ── */
            if (expanded) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                ) {
                    // GIF del ejercicio
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkBg)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(exercise.gifRes)
                                    .crossfade(true)
                                    .build(),
                                imageLoader = imageLoader,
                                contentDescription = "Animación de ${exercise.name}",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Info chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CTSInfoChip(
                            icon = "🔄",
                            text = displaySets,
                            bgColor = exercise.accentColor.copy(alpha = 0.1f),
                            textColor = exercise.accentColor
                        )
                        CTSInfoChip(
                            icon = "⏱️",
                            text = "Descanso: ${exercise.rest}",
                            bgColor = AccentOrange.copy(alpha = 0.1f),
                            textColor = AccentOrange
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Descripción
                    Text(
                        "Cómo realizarlo:",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        exercise.description,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CTSInfoChip(
    icon: String,
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text,
                color = textColor,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        }
    }
}
