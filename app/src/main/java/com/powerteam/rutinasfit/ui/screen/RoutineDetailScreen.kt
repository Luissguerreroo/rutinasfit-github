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
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val DarkBg = Color(0xFF1A1A2E)

/* ─── Modelo de ejercicio ─── */
private data class ChestExercise(
    val name: String,
    val muscle: String,
    val sets: String,
    val rest: String,
    val description: String,
    @DrawableRes val gifRes: Int,
    val accentColor: Color
)

/* ─── Calentamiento (elige 1) ─── */
private data class WarmupOption(
    val name: String,
    val sets: String,
    @DrawableRes val gifRes: Int
)

private val warmupOptions = listOf(
    WarmupOption("Plancha", "1 × 30–40 seg", R.drawable.pancha),
    WarmupOption("Fondos o Planchas", "1 × 12–15 reps", R.drawable.fondos)
)

/* ─── Ejercicios Pecho & Tríceps (versión final) ─── */
private val chestTricepsExercises = listOf(
    ChestExercise(
        name = "Press de Pecho Plano con Mancuernas",
        muscle = "Pecho",
        sets = "4 × 8–12",
        rest = "60–90 seg",
        description = "Acuéstate en banco plano con una mancuerna en cada mano. Baja controladamente abriendo los codos a 45° y empuja hacia arriba con fuerza. Aumenta peso en cada serie.\n\n⚙️ Alternativa: Press de Pecho Plano con Barra – 4 × 8–12 reps, descanso 90 seg.",
        gifRes = R.drawable.press_banca_conmancuernas,
        accentColor = Accent
    ),
    ChestExercise(
        name = "Aperturas Inclinadas con Mancuernas",
        muscle = "Pecho superior",
        sets = "4 × 12–15",
        rest = "60 seg",
        description = "Acuéstate en banco inclinado a 30–45°. Con mancuernas, abre los brazos con los codos ligeramente flexionados hasta sentir el estiramiento en el pecho. Junta las mancuernas arriba contrayendo. Aumenta peso suave por serie.",
        gifRes = R.drawable.aperturasinclinadasconmancuernas,
        accentColor = AccentGreen
    ),
    ChestExercise(
        name = "Apertura en Máquina para Pecho",
        muscle = "Pecho medio",
        sets = "4 × 12–15",
        rest = "60 seg",
        description = "Siéntate en la máquina de aperturas con la espalda bien apoyada. Junta los brazos frente al pecho contrayendo los pectorales al máximo. Regresa lentamente controlando el peso. Aumenta peso suave por serie.",
        gifRes = R.drawable.apertura_maquina,
        accentColor = AccentTeal
    ),
    ChestExercise(
        name = "Polea Alta para Pecho",
        muscle = "Pecho medio/inferior",
        sets = "4 × 12–15",
        rest = "60 seg",
        description = "Con las poleas en posición alta, da un paso al frente. Con los codos ligeramente flexionados, junta las manos frente al pecho con un movimiento de abrazo. Contrae al máximo y regresa controladamente. Progresión moderada de peso.",
        gifRes = R.drawable.polea_alta,
        accentColor = AccentPurple
    ),
    ChestExercise(
        name = "Extensión con Barra Echado",
        muscle = "Pecho · Tríceps",
        sets = "4 × 10–12",
        rest = "60–90 seg",
        description = "Acuéstate en banco plano con barra EZ o recta. Extiende los brazos hacia arriba. Baja la barra controladamente detrás de la cabeza estirando pecho y tríceps. Empuja de vuelta a la posición inicial. Aumenta peso si es posible.",
        gifRes = R.drawable.extension_conbarra,
        accentColor = AccentOrange
    ),
    ChestExercise(
        name = "Polea Alta para Tríceps",
        muscle = "Tríceps",
        sets = "4 × 12–15",
        rest = "60 seg",
        description = "Con la cuerda o barra en la polea alta, mantén los codos pegados al cuerpo. Extiende completamente los brazos hacia abajo. Separa las cuerdas al final del movimiento para mayor contracción. Aumenta peso gradualmente.",
        gifRes = R.drawable.polea_arlta,
        accentColor = AccentRed
    ),
    ChestExercise(
        name = "Polea Baja para Tríceps",
        muscle = "Tríceps",
        sets = "4 × 12–15",
        rest = "60 seg",
        description = "Usa una barra recta o cuerda en la polea baja. Mantén los codos pegados al cuerpo. Extiende los brazos hacia abajo contrayendo los tríceps al máximo y regresa controladamente. Aumenta peso gradualmente.",
        gifRes = R.drawable.polea_baja_triceps,
        accentColor = Accent
    )
)

@Composable
fun RoutineDetailScreen(navController: NavController) {
    val scroll = rememberScrollState()
    val context = LocalContext.current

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
                    "Rutina Pecho & Tríceps",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    "7 ejercicios + cardio · ~75 min",
                    color = TextSecondary,
                    fontSize = 13.sp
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
                    .background(Brush.horizontalGradient(listOf(Accent, AccentGreen)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "🏋️ Pecho & Tríceps",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("~75 min", color = Color.White.copy(0.8f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("7 ejercicios + cardio", color = Color.White.copy(0.8f), fontSize = 12.sp)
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

        /* ════════════ CALENTAMIENTO ════════════ */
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
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        /* ══════════════ LISTA DE EJERCICIOS ══════════════ */
        chestTricepsExercises.forEachIndexed { index, exercise ->
            ExerciseGifCard(
                index = index + 1,
                exercise = exercise,
                imageLoader = gifImageLoader
            )
            if (index < chestTricepsExercises.lastIndex) {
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
                    "Estiramiento de pecho y tríceps – 1–2 minutos. Descansa 60–90 segundos entre series. Mantén la técnica correcta y aumenta peso progresivamente en cada serie.",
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
/* ═══════════ TARJETA DE EJERCICIO CON GIF ═══════════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun ExerciseGifCard(
    index: Int,
    exercise: ChestExercise,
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
            /* ── Cabecera con info y GIF miniatura ── */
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
                    // GIF del ejercicio (drawable local)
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
                        InfoChip(
                            icon = "🔄",
                            text = exercise.sets,
                            bgColor = exercise.accentColor.copy(alpha = 0.1f),
                            textColor = exercise.accentColor
                        )
                        InfoChip(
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
private fun InfoChip(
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
