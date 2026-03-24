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
import androidx.compose.ui.text.style.TextAlign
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
private val AccentYellow = Color(0xFFEAB308)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val DarkBg = Color(0xFF1A1A2E)

/* ─── Modelo ─── */
private data class ShoulderExercise(
    val name: String,
    val muscle: String,
    val sets: String,
    val rest: String,
    val description: String,
    val gifUrl: String,
    val accentColor: Color
)

/* ─── Ejercicios Hombros, Trapecio & Pantorrillas ─── */
private val shoulderExercises = listOf(
    ShoulderExercise(
        name = "Press Militar con Barra",
        muscle = "Deltoides anterior · Deltoides medio",
        sets = "4 x 10",
        rest = "90 seg",
        description = "De pie o sentado, sujeta la barra a la altura de los hombros con agarre al ancho de los hombros. Empuja la barra hacia arriba extendiendo los brazos por completo. Baja controladamente hasta la barbilla.",
        gifUrl = "",
        accentColor = AccentOrange
    ),
    ShoulderExercise(
        name = "Elevaciones Laterales con Mancuernas",
        muscle = "Deltoides medio",
        sets = "4 x 15",
        rest = "60 seg",
        description = "De pie con una mancuerna en cada mano, brazos a los lados. Eleva los brazos lateralmente hasta la altura de los hombros con los codos ligeramente flexionados. Baja de forma lenta y controlada.",
        gifUrl = "",
        accentColor = Accent
    ),
    ShoulderExercise(
        name = "Elevaciones Frontales Alternas",
        muscle = "Deltoides anterior",
        sets = "3 x 12 c/brazo",
        rest = "60 seg",
        description = "De pie, sujeta una mancuerna en cada mano frente a los muslos. Eleva un brazo al frente hasta la altura de los hombros manteniendo el codo ligeramente flexionado. Baja y alterna con el otro brazo.",
        gifUrl = "",
        accentColor = AccentBlue
    ),
    ShoulderExercise(
        name = "Pájaros (Elevaciones Posteriores)",
        muscle = "Deltoides posterior",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Inclínate hacia adelante con la espalda recta y las mancuernas colgando. Eleva los brazos lateralmente apretando los omóplatos. Mantén los codos ligeramente flexionados y baja controladamente.",
        gifUrl = "",
        accentColor = AccentPurple
    ),
    ShoulderExercise(
        name = "Encogimientos con Barra (Trapecio)",
        muscle = "Trapecio",
        sets = "4 x 15",
        rest = "60 seg",
        description = "De pie, sujeta la barra con agarre al ancho de los hombros, brazos extendidos. Eleva los hombros hacia las orejas contrayendo el trapecio. Mantén la contracción 1-2 segundos y baja lentamente.",
        gifUrl = "",
        accentColor = AccentRed
    ),
    ShoulderExercise(
        name = "Elevación de Pantorrillas de Pie",
        muscle = "Gastrocnemio · Sóleo",
        sets = "4 x 20",
        rest = "45 seg",
        description = "De pie en una máquina de pantorrillas o en un escalón con las puntas de los pies. Eleva los talones lo más alto posible contrayendo las pantorrillas. Baja lentamente estirando al máximo en la posición baja.",
        gifUrl = "",
        accentColor = AccentYellow
    ),
    ShoulderExercise(
        name = "Elevación de Pantorrillas Sentado",
        muscle = "Sóleo",
        sets = "4 x 20",
        rest = "45 seg",
        description = "Siéntate en la máquina de pantorrillas sentado con las rodillas debajo de la almohadilla. Eleva los talones contrayendo las pantorrillas. Mantén la contracción arriba y baja controladamente.",
        gifUrl = "",
        accentColor = AccentTeal
    )
)

@Composable
fun ShouldersDetailScreen(navController: NavController) {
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
                Text("Hombros, Trapecio & Pantorrillas", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
                    .background(Brush.horizontalGradient(listOf(AccentOrange, AccentRed)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🤼 Hombros, Trapecio & Pantorrillas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
        shoulderExercises.forEachIndexed { index, exercise ->
            ShExerciseCard(index + 1, exercise, gifImageLoader)
            if (index < shoulderExercises.lastIndex) Spacer(modifier = Modifier.height(12.dp))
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

        /* ══════════════ CONSEJO ══════════════ */
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("💡 Consejo", color = AccentOrange, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "No uses impulso en las elevaciones laterales, controla el peso. Para pantorrillas, haz el rango completo de movimiento: estira abajo y contrae arriba.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ═══════════ TARJETA DE EJERCICIO ═══════════ */
@Composable
private fun ShExerciseCard(index: Int, exercise: ShoulderExercise, imageLoader: ImageLoader) {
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
                        ShInfoChip("🔄", exercise.sets, exercise.accentColor.copy(0.1f), exercise.accentColor)
                        ShInfoChip("⏱️", "Descanso: ${exercise.rest}", AccentOrange.copy(0.1f), AccentOrange)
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
private fun ShInfoChip(icon: String, text: String, bgColor: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = bgColor) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, color = textColor, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
    }
}
