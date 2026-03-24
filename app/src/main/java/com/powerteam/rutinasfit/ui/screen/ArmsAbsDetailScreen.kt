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
private val AccentPink = Color(0xFFEC4899)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val DarkBg = Color(0xFF1A1A2E)

/* ─── Modelo ─── */
private data class ArmsAbsExercise(
    val name: String,
    val muscle: String,
    val sets: String,
    val rest: String,
    val description: String,
    val gifUrl: String,
    val accentColor: Color
)

/* ─── Ejercicios Bíceps, Tríceps & Abdominales ─── */
private val armsAbsExercises = listOf(
    ArmsAbsExercise(
        name = "Curl con Barra EZ",
        muscle = "Bíceps",
        sets = "4 x 10",
        rest = "60 seg",
        description = "De pie, sujeta la barra EZ con agarre supino. Mantén los codos pegados al cuerpo y flexiona los brazos subiendo la barra hasta los hombros. Baja de forma controlada sin balancear.",
        gifUrl = "",
        accentColor = AccentOrange
    ),
    ArmsAbsExercise(
        name = "Curl Martillo con Mancuernas",
        muscle = "Bíceps · Braquiorradial",
        sets = "3 x 12",
        rest = "60 seg",
        description = "De pie con una mancuerna en cada mano, palmas mirándose entre sí (agarre neutro). Flexiona los brazos alternadamente sin girar las muñecas. Este agarre trabaja el braquiorradial y da grosor al brazo.",
        gifUrl = "",
        accentColor = AccentBlue
    ),
    ArmsAbsExercise(
        name = "Curl Concentrado",
        muscle = "Bíceps (pico)",
        sets = "3 x 10 c/brazo",
        rest = "60 seg",
        description = "Sentado, apoya el codo en la cara interna del muslo. Con una mancuerna, flexiona el brazo contrayendo al máximo el bíceps arriba. Baja lentamente controlando todo el recorrido.",
        gifUrl = "",
        accentColor = AccentPurple
    ),
    ArmsAbsExercise(
        name = "Fondos en Banco (Tríceps)",
        muscle = "Tríceps",
        sets = "3 x 15",
        rest = "60 seg",
        description = "Apoya las manos en un banco detrás de ti con los dedos hacia adelante. Baja el cuerpo flexionando los codos hasta 90° y empuja hacia arriba extendiendo los brazos completamente.",
        gifUrl = "",
        accentColor = AccentRed
    ),
    ArmsAbsExercise(
        name = "Extensión de Tríceps en Polea",
        muscle = "Tríceps",
        sets = "4 x 12",
        rest = "60 seg",
        description = "Con la cuerda o barra en la polea alta, mantén los codos pegados al cuerpo. Extiende completamente los brazos hacia abajo contrayendo los tríceps. Separa las cuerdas al final para mayor contracción.",
        gifUrl = "",
        accentColor = Accent
    ),
    ArmsAbsExercise(
        name = "Crunch en Máquina o Suelo",
        muscle = "Abdominales superiores",
        sets = "4 x 20",
        rest = "45 seg",
        description = "Acuéstate boca arriba con las rodillas flexionadas. Coloca las manos detrás de la cabeza sin tirar del cuello. Eleva los hombros del suelo contrayendo el abdomen. Baja controladamente sin apoyar completamente.",
        gifUrl = "",
        accentColor = AccentPink
    ),
    ArmsAbsExercise(
        name = "Plancha Frontal",
        muscle = "Core · Estabilizadores",
        sets = "3 x 45 seg",
        rest = "30 seg",
        description = "Apóyate sobre los antebrazos y puntas de los pies. Mantén el cuerpo en línea recta desde cabeza hasta talones. Activa el abdomen, aprieta los glúteos y controla la respiración.",
        gifUrl = "",
        accentColor = AccentGreen
    ),
    ArmsAbsExercise(
        name = "Elevación de Piernas Colgado",
        muscle = "Abdominales inferiores",
        sets = "3 x 15",
        rest = "60 seg",
        description = "Cuélgate de una barra con agarre al ancho de los hombros. Eleva las piernas rectas hasta formar un ángulo de 90° con el torso. Si es muy difícil, flexiona las rodillas. Baja controladamente sin balanceo.",
        gifUrl = "",
        accentColor = AccentTeal
    )
)

@Composable
fun ArmsAbsDetailScreen(navController: NavController) {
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
                Text("Bíceps, Tríceps & Abdominales", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("8 ejercicios + cardio · ~75 min · Intermedio", color = TextSecondary, fontSize = 13.sp)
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
                    .background(Brush.horizontalGradient(listOf(AccentPurple, AccentPink)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("💪 Bíceps, Tríceps & Abs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("~75 min", color = Color.White.copy(0.8f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("8 ejercicios + cardio", color = Color.White.copy(0.8f), fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.Default.PlayCircle, contentDescription = "Iniciar", tint = Color.White, modifier = Modifier.size(42.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ EJERCICIOS ══════════════ */
        armsAbsExercises.forEachIndexed { index, exercise ->
            AAExerciseCard(index + 1, exercise, gifImageLoader)
            if (index < armsAbsExercises.lastIndex) Spacer(modifier = Modifier.height(12.dp))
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
                Text("💡 Consejo", color = AccentPurple, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Alterna entre bíceps y tríceps para dar descanso a cada grupo. En abdominales, enfócate en la contracción sin tirar del cuello. Respira de forma controlada.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/* ═══════════ TARJETA DE EJERCICIO ═══════════ */
@Composable
private fun AAExerciseCard(index: Int, exercise: ArmsAbsExercise, imageLoader: ImageLoader) {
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
                        AAInfoChip("🔄", exercise.sets, exercise.accentColor.copy(0.1f), exercise.accentColor)
                        AAInfoChip("⏱️", "Descanso: ${exercise.rest}", AccentOrange.copy(0.1f), AccentOrange)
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
private fun AAInfoChip(icon: String, text: String, bgColor: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = bgColor) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, color = textColor, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
    }
}
