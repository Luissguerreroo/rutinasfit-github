package com.powerteam.rutinasfit.ui.screen

import android.os.Build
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
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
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

/* ─── Modelo ─── */
private data class BackBicepsExercise(
    val name: String,
    val muscle: String,
    val sets: String,
    val rest: String,
    val description: String,
    val gifUrl: String,
    val accentColor: Color
)

/* ─── Ejercicios Espalda & Bíceps ─── */
private val backBicepsExercises = listOf(
    BackBicepsExercise(
        name = "Jalón al Pecho (Polea Alta)",
        muscle = "Dorsal · Espalda alta",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Siéntate en la máquina de polea alta con agarre ancho. Tira la barra hacia el pecho sacando el pecho y apretando los omóplatos. Regresa de forma controlada sin balancear el cuerpo.",
        gifUrl = "",
        accentColor = AccentBlue
    ),
    BackBicepsExercise(
        name = "Remo con Barra",
        muscle = "Dorsal · Romboides · Trapecio",
        sets = "4 x 10",
        rest = "90 seg",
        description = "Inclínate hacia adelante con la espalda recta formando un ángulo de 45°. Sujeta la barra con agarre prono al ancho de hombros. Tira la barra hacia el abdomen bajo apretando los dorsales. Baja controladamente.",
        gifUrl = "",
        accentColor = Accent
    ),
    BackBicepsExercise(
        name = "Remo en Máquina (Agarre Cerrado)",
        muscle = "Dorsal · Romboides",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Siéntate en la máquina de remo con el pecho apoyado en la almohadilla. Tira las manijas hacia tu torso apretando los omóplatos al final del movimiento. Regresa controladamente.",
        gifUrl = "",
        accentColor = AccentTeal
    ),
    BackBicepsExercise(
        name = "Pullover en Polea",
        muscle = "Dorsal · Serrato",
        sets = "3 x 12",
        rest = "60 seg",
        description = "De pie frente a la polea alta, agarra la barra con brazos extendidos. Tira la barra hacia abajo hasta los muslos manteniendo los brazos casi rectos. Contrae los dorsales y regresa lentamente.",
        gifUrl = "",
        accentColor = AccentPurple
    ),
    BackBicepsExercise(
        name = "Curl con Barra",
        muscle = "Bíceps",
        sets = "4 x 10",
        rest = "60 seg",
        description = "De pie con la barra EZ o recta, mantén los codos pegados al cuerpo. Flexiona los brazos subiendo la barra hasta los hombros. Baja lentamente controlando el peso sin balancear el cuerpo.",
        gifUrl = "",
        accentColor = AccentOrange
    ),
    BackBicepsExercise(
        name = "Curl Alterno con Mancuernas",
        muscle = "Bíceps · Braquial",
        sets = "3 x 12 c/brazo",
        rest = "60 seg",
        description = "De pie, sujeta una mancuerna en cada mano con los brazos extendidos. Alterna flexionando un brazo a la vez, girando la muñeca (supinación) al subir. Baja controladamente.",
        gifUrl = "",
        accentColor = AccentRed
    ),
    BackBicepsExercise(
        name = "Curl en Polea Baja",
        muscle = "Bíceps",
        sets = "3 x 12",
        rest = "60 seg",
        description = "Con la barra o cuerda en la polea baja, mantén los codos fijos pegados al cuerpo. Flexiona los brazos contrayendo los bíceps al máximo. Baja lentamente resistiendo el peso.",
        gifUrl = "",
        accentColor = AccentBlue
    )
)

@Composable
fun BackBicepsDetailScreen(navController: NavController) {
    val scroll = rememberScrollState()
    val context = LocalContext.current

    val gifImageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
                else add(GifDecoder.Factory())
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp).clip(CircleShape).background(CardBg)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Rutina Espalda & Bíceps", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("7 ejercicios + cardio · ~75 min · Intermedio", color = TextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ══════════════ BANNER ══════════════ */
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(AccentBlue, AccentPurple)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("💪 Espalda & Bíceps", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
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
                    Icon(Icons.Default.PlayCircle, contentDescription = "Iniciar", tint = Color.White, modifier = Modifier.size(42.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ EJERCICIOS ══════════════ */
        backBicepsExercises.forEachIndexed { index, exercise ->
            BBExerciseCard(index + 1, exercise, gifImageLoader)
            if (index < backBicepsExercises.lastIndex) Spacer(modifier = Modifier.height(12.dp))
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

        /* ══════════════ CONSEJO ══════════════ */
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("💡 Consejo", color = AccentBlue, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Concéntrate en apretar los omóplatos en cada ejercicio de espalda. Para bíceps, evita balancear el cuerpo y mantén los codos fijos.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ═══════════ TARJETA DE EJERCICIO ═══════════ */
@Composable
private fun BBExerciseCard(index: Int, exercise: BackBicepsExercise, imageLoader: ImageLoader) {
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(exercise.accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$index", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(exercise.muscle, color = TextSecondary, fontSize = 12.sp)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = exercise.accentColor.copy(alpha = 0.12f)) {
                    Text(exercise.sets, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = exercise.accentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = TextSecondary, modifier = Modifier.size(22.dp)
                )
            }

            if (expanded) {
                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                    if (exercise.gifUrl.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkBg)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current).data(exercise.gifUrl).crossfade(true).build(),
                                    imageLoader = imageLoader,
                                    contentDescription = "Animación de ${exercise.name}",
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Fit
                                )
                                CircularProgressIndicator(modifier = Modifier.size(30.dp), color = exercise.accentColor.copy(alpha = 0.5f), strokeWidth = 2.dp)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BBInfoChip("🔄", exercise.sets, exercise.accentColor.copy(0.1f), exercise.accentColor)
                        BBInfoChip("⏱️", "Descanso: ${exercise.rest}", AccentOrange.copy(0.1f), AccentOrange)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Cómo realizarlo:", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(exercise.description, color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }
    }
}

@Composable
private fun BBInfoChip(icon: String, text: String, bgColor: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = bgColor) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, color = textColor, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
    }
}
