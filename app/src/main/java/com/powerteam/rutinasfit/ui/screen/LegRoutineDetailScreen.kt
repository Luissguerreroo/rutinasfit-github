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
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val DarkBg = Color(0xFF1A1A2E)

/* ─── Modelo de ejercicio de pierna ─── */
private data class LegExercise(
    val name: String,
    val muscle: String,
    val sets: String,
    val rest: String,
    val description: String,
    @DrawableRes val gifRes: Int,
    val accentColor: Color,
    val level: Int // 1 = Principiante, 2 = Intermedio, 3 = Avanzado
)

/* ─── Lista completa de ejercicios de pierna (Martes – 7 ejercicios) ─── */
private val tuesdayLegExercises = listOf(
    LegExercise(
        name = "Sentadilla en Máquina Smith",
        muscle = "Cuádriceps · Glúteos",
        sets = "4 x 12",
        rest = "90 seg",
        description = "Colócate debajo de la barra en la máquina Smith con los pies ligeramente adelantados. Baja controladamente hasta que los muslos queden paralelos al suelo, manteniendo la espalda recta. Empuja con fuerza desde los talones para subir.",
        gifRes = R.drawable.sentadilla_maquina_smith,
        accentColor = Accent,
        level = 2
    ),
    LegExercise(
        name = "Prensa Inclinada",
        muscle = "Cuádriceps · Glúteos · Femorales",
        sets = "4 x 12",
        rest = "90 seg",
        description = "Siéntate en la prensa inclinada con los pies separados al ancho de los hombros. Baja la plataforma flexionando las rodillas hasta un ángulo de 90°, sin que la espalda baja se despegue del respaldo. Empuja de manera explosiva sin bloquear las rodillas arriba.",
        gifRes = R.drawable.prensa_inclinada,
        accentColor = AccentGreen,
        level = 1
    ),
    LegExercise(
        name = "Sentadilla Cerrada Hack",
        muscle = "Cuádriceps · Vasto externo",
        sets = "4 x 10",
        rest = "90 seg",
        description = "Colócate en la máquina Hack con los pies juntos y ligeramente adelantados. Baja controladamente manteniendo las rodillas alineadas con los pies. Empuja con fuerza enfocando la contracción en los cuádriceps.",
        gifRes = R.drawable.sentadilla_cerrada_hack,
        accentColor = AccentRed,
        level = 3
    ),
    LegExercise(
        name = "Desplantes",
        muscle = "Cuádriceps · Glúteos · Estabilizadores",
        sets = "3 x 12 c/pierna",
        rest = "60 seg",
        description = "Da un paso largo hacia adelante y baja la rodilla trasera casi hasta el suelo. La rodilla delantera no debe sobrepasar la punta del pie. Empuja desde el talón delantero para volver a la posición inicial. Alterna piernas.",
        gifRes = R.drawable.desplantes,
        accentColor = AccentOrange,
        level = 1
    ),
    LegExercise(
        name = "Femoral Tumbado",
        muscle = "Isquiotibiales",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Acuéstate boca abajo en la máquina de curl femoral. Ajusta la almohadilla justo por encima de los tobillos. Flexiona las rodillas llevando los talones hacia los glúteos de forma controlada. Baja lentamente resistiendo el peso.",
        gifRes = R.drawable.femoral_tumbadogif,
        accentColor = AccentPurple,
        level = 2
    ),
    LegExercise(
        name = "Curl Femoral Sentado",
        muscle = "Isquiotibiales",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Siéntate en la máquina de femoral sentado con las piernas extendidas sobre la almohadilla. Flexiona las rodillas llevando los talones debajo del asiento. Mantén la contracción un segundo y regresa de forma lenta y controlada.",
        gifRes = R.drawable.femoral_sentado,
        accentColor = AccentBlue,
        level = 3
    ),
    LegExercise(
        name = "Aductores en Máquina",
        muscle = "Aductores · Cara interna del muslo",
        sets = "3 x 15",
        rest = "45 seg",
        description = "Siéntate en la máquina de aductores con la espalda bien apoyada. Junta las piernas de forma controlada apretando la cara interna de los muslos. Mantén la contracción un segundo y abre lentamente las piernas hasta la posición inicial.",
        gifRes = R.drawable.aductores,
        accentColor = AccentTeal,
        level = 1
    )
)

/* ─── Lista completa de ejercicios de pierna (Viernes – 9 ejercicios: 5 piernas + 3 femoral + 1 aductor) ─── */
private val fridayLegExercises = listOf(
    /* ══ PIERNAS / CUÁDRICEPS (5) ══ */
    LegExercise(
        name = "Sentadilla en Máquina Smith",
        muscle = "Cuádriceps · Glúteos",
        sets = "4 x 12",
        rest = "90 seg",
        description = "Colócate debajo de la barra en la máquina Smith con los pies ligeramente adelantados. Baja controladamente hasta que los muslos queden paralelos al suelo, manteniendo la espalda recta. Empuja con fuerza desde los talones para subir.",
        gifRes = R.drawable.sentadilla_maquina_smith,
        accentColor = Accent,
        level = 2
    ),
    LegExercise(
        name = "Prensa Inclinada",
        muscle = "Cuádriceps · Glúteos · Femorales",
        sets = "4 x 12",
        rest = "90 seg",
        description = "Siéntate en la prensa inclinada con los pies separados al ancho de los hombros. Baja la plataforma flexionando las rodillas hasta un ángulo de 90°, sin que la espalda baja se despegue del respaldo. Empuja de manera explosiva sin bloquear las rodillas arriba.",
        gifRes = R.drawable.prensa_inclinada,
        accentColor = AccentGreen,
        level = 1
    ),
    LegExercise(
        name = "Sentadilla Cerrada Hack",
        muscle = "Cuádriceps · Vasto externo",
        sets = "4 x 10",
        rest = "90 seg",
        description = "Colócate en la máquina Hack con los pies juntos y ligeramente adelantados. Baja controladamente manteniendo las rodillas alineadas con los pies. Empuja con fuerza enfocando la contracción en los cuádriceps.",
        gifRes = R.drawable.sentadilla_cerrada_hack,
        accentColor = AccentRed,
        level = 3
    ),
    LegExercise(
        name = "Desplantes",
        muscle = "Cuádriceps · Glúteos · Estabilizadores",
        sets = "3 x 12 c/pierna",
        rest = "60 seg",
        description = "Da un paso largo hacia adelante y baja la rodilla trasera casi hasta el suelo. La rodilla delantera no debe sobrepasar la punta del pie. Empuja desde el talón delantero para volver a la posición inicial. Alterna piernas.",
        gifRes = R.drawable.desplantes,
        accentColor = AccentOrange,
        level = 1
    ),
    LegExercise(
        name = "Extensión de Cuádriceps",
        muscle = "Cuádriceps · Recto femoral",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Siéntate en la máquina de extensión de cuádriceps con los tobillos detrás de la almohadilla. Extiende las piernas completamente contrayendo los cuádriceps en la parte superior. Baja de forma lenta y controlada sin dejar caer el peso.",
        gifRes = R.drawable.extension_cuadriceps,
        accentColor = AccentGreen,
        level = 2
    ),
    /* ══ FEMORAL / ISQUIOTIBIALES (3) ══ */
    LegExercise(
        name = "Femoral Tumbado",
        muscle = "Isquiotibiales",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Acuéstate boca abajo en la máquina de curl femoral. Ajusta la almohadilla justo por encima de los tobillos. Flexiona las rodillas llevando los talones hacia los glúteos de forma controlada. Baja lentamente resistiendo el peso.",
        gifRes = R.drawable.femoral_tumbadogif,
        accentColor = AccentPurple,
        level = 2
    ),
    LegExercise(
        name = "Curl Femoral Sentado",
        muscle = "Isquiotibiales",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Siéntate en la máquina de femoral sentado con las piernas extendidas sobre la almohadilla. Flexiona las rodillas llevando los talones debajo del asiento. Mantén la contracción un segundo y regresa de forma lenta y controlada.",
        gifRes = R.drawable.femoral_sentado,
        accentColor = AccentBlue,
        level = 3
    ),
    LegExercise(
        name = "Sentadilla Libre",
        muscle = "Isquiotibiales · Glúteos · Cuádriceps",
        sets = "4 x 10",
        rest = "90 seg",
        description = "Coloca la barra sobre los trapecios y separa los pies al ancho de los hombros. Baja controladamente empujando las caderas hacia atrás, como si fueras a sentarte, hasta que los muslos queden por debajo del paralelo. Empuja con fuerza desde los talones para subir manteniendo el core activado.",
        gifRes = R.drawable.sentadilla_libre,
        accentColor = AccentRed,
        level = 3
    ),
    /* ══ ADUCTORES (1) ══ */
    LegExercise(
        name = "Aductores en Máquina",
        muscle = "Aductores · Cara interna del muslo",
        sets = "3 x 15",
        rest = "45 seg",
        description = "Siéntate en la máquina de aductores con la espalda bien apoyada. Junta las piernas de forma controlada apretando la cara interna de los muslos. Mantén la contracción un segundo y abre lentamente las piernas hasta la posición inicial.",
        gifRes = R.drawable.aductores,
        accentColor = AccentTeal,
        level = 1
    )
)

/* ─── Niveles disponibles ─── */
private val levels = listOf("Principiante", "Intermedio", "Avanzado")

@Composable
fun LegRoutineDetailScreen(navController: NavController, isFriday: Boolean = false) {
    val scroll = rememberScrollState()
    val context = LocalContext.current
    var selectedLevel by remember { mutableIntStateOf(2) } // 0=Prin, 1=Inter, 2=Avanz

    val baseExercises = if (isFriday) fridayLegExercises else tuesdayLegExercises

    // Filtrar ejercicios según nivel
    val exercises = remember(selectedLevel, isFriday) {
        when (selectedLevel) {
            0 -> baseExercises.filter { it.level <= 1 }
            1 -> baseExercises.filter { it.level <= 2 }
            else -> baseExercises
        }
    }

    val exerciseCount = exercises.size
    val estimatedTime = if (isFriday) {
        when (selectedLevel) {
            0 -> "~35 min"
            1 -> "~55 min"
            else -> "~75 min"
        }
    } else {
        when (selectedLevel) {
            0 -> "~30 min"
            1 -> "~45 min"
            else -> "~60 min"
        }
    }
    val estimatedCal = if (isFriday) {
        when (selectedLevel) {
            0 -> "320 kcal"
            1 -> "480 kcal"
            else -> "620 kcal"
        }
    } else {
        when (selectedLevel) {
            0 -> "280 kcal"
            1 -> "400 kcal"
            else -> "520 kcal"
        }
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
                    "Rutina de Piernas",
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
                            "🦵 Piernas · ${levels[selectedLevel]}",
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
                            Text("$exerciseCount ejercicios", color = Color.White.copy(0.8f), fontSize = 12.sp)
                        }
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

        /* ══════════════ LISTA DE EJERCICIOS ══════════════ */
        exercises.forEachIndexed { index, exercise ->
            LegExerciseGifCard(
                index = index + 1,
                exercise = exercise,
                imageLoader = gifImageLoader
            )
            if (index < exercises.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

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
                    Text("20\nmin", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 26.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
                Text("💡 Consejo", color = Accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Calienta bien antes de entrenar piernas: 5 minutos de bicicleta estática o caminata rápida. Mantén las rodillas alineadas con los pies en cada ejercicio. No sacrifiques la técnica por más peso.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════ TARJETA DE EJERCICIO PIERNA CON GIF ═══════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun LegExerciseGifCard(
    index: Int,
    exercise: LegExercise,
    imageLoader: ImageLoader
) {
    var expanded by remember { mutableStateOf(false) }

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
                        exercise.sets,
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
                    // GIF del ejercicio (local drawable)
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
                        LegInfoChip(
                            icon = "🔄",
                            text = exercise.sets,
                            bgColor = exercise.accentColor.copy(alpha = 0.1f),
                            textColor = exercise.accentColor
                        )
                        LegInfoChip(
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
private fun LegInfoChip(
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
