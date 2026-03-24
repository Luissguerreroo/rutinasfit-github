package com.powerteam.rutinasfit.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MyLocation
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.powerteam.rutinasfit.R
import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.rememberCameraPositionState
import com.powerteam.rutinasfit.viewmodel.NearbyGymsViewModel
import com.powerteam.rutinasfit.viewmodel.NearbyGym
import com.powerteam.rutinasfit.viewmodel.MyRoutinesViewModel
import com.powerteam.rutinasfit.model.RoutineGenerator
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.filled.Close
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.foundation.BorderStroke
import android.os.Build
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.powerteam.rutinasfit.notification.RoutineNotificationHelper
import android.app.TimePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff

/* ─── Paleta ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val AccentGreen = Color(0xFF4ADE80)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val ChipSelected = Color(0xFF0EA5A4)
private val ChipDefault = Color.White
private val StarColor = Color(0xFFFBBF24)
private val HeaderDark = Color(0xFF1B3A2D)
private val HeaderMid = Color(0xFF2D6A4F)

/* ─── Modelo ─── */
private data class Routine(
    val name: String,
    val trainer: String,
    @DrawableRes val imageRes: Int,
    val rating: Float,
    val reviews: String,
    val duration: String,
    val calories: String,
    val difficulty: String,
    val category: String,
    val isFeatured: Boolean = false
)

/* ─── Datos de ejemplo (imágenes locales) ─── */
private val allRoutines = listOf(
    Routine(
        name = "Press de Banca",
        trainer = "Carlos Méndez",
        imageRes = R.drawable.plano_pecho,
        rating = 4.8f, reviews = "250+",
        duration = "45 min", calories = "320 kcal",
        difficulty = "Intermedio", category = "Fuerza", isFeatured = true
    ),
    Routine(
        name = "Sentadillas Power",
        trainer = "Ana Torres",
        imageRes = R.drawable.pancha,
        rating = 4.9f, reviews = "180+",
        duration = "40 min", calories = "400 kcal",
        difficulty = "Avanzado", category = "Fuerza", isFeatured = true
    ),
    Routine(
        name = "HIIT Cardio Blast",
        trainer = "Miguel Sánchez",
        imageRes = R.drawable.fondos,
        rating = 4.7f, reviews = "320+",
        duration = "25 min", calories = "500 kcal",
        difficulty = "Intermedio", category = "Cardio", isFeatured = true
    ),
    Routine(
        name = "Yoga Recuperación",
        trainer = "Laura Paz",
        imageRes = R.drawable.aperturasinclinadasconmancuernas,
        rating = 4.6f, reviews = "150+",
        duration = "30 min", calories = "120 kcal",
        difficulty = "Principiante", category = "Flexibilidad"
    ),
    Routine(
        name = "Dominadas + Remo",
        trainer = "Carlos Méndez",
        imageRes = R.drawable.polea_alta,
        rating = 4.8f, reviews = "200+",
        duration = "50 min", calories = "380 kcal",
        difficulty = "Avanzado", category = "Fuerza"
    ),
    Routine(
        name = "Caminata Rápida",
        trainer = "Sofía López",
        imageRes = R.drawable.extension_conbarra,
        rating = 4.3f, reviews = "90+",
        duration = "35 min", calories = "200 kcal",
        difficulty = "Principiante", category = "Cardio"
    ),
    Routine(
        name = "Estiramientos Dinámicos",
        trainer = "Laura Paz",
        imageRes = R.drawable.apertura_maquina,
        rating = 4.5f, reviews = "110+",
        duration = "20 min", calories = "80 kcal",
        difficulty = "Principiante", category = "Flexibilidad"
    ),
    Routine(
        name = "Hombros y Core",
        trainer = "Miguel Sánchez",
        imageRes = R.drawable.polea_baja_triceps,
        rating = 4.7f, reviews = "170+",
        duration = "40 min", calories = "300 kcal",
        difficulty = "Intermedio", category = "Fuerza"
    ),
    Routine(
        name = "Boxeo Fitness",
        trainer = "Roberto García",
        imageRes = R.drawable.press_banca_conmancuernas,
        rating = 4.9f, reviews = "280+",
        duration = "45 min", calories = "550 kcal",
        difficulty = "Avanzado", category = "Cardio"
    ),
    Routine(
        name = "Peso Muerto",
        trainer = "Carlos Méndez",
        imageRes = R.drawable.fondos,
        rating = 4.8f, reviews = "220+",
        duration = "35 min", calories = "350 kcal",
        difficulty = "Avanzado", category = "Fuerza"
    ),
    Routine(
        name = "Spinning Extremo",
        trainer = "Ana Torres",
        imageRes = R.drawable.pancha,
        rating = 4.6f, reviews = "160+",
        duration = "50 min", calories = "600 kcal",
        difficulty = "Intermedio", category = "Cardio"
    ),
    Routine(
        name = "Pilates Core",
        trainer = "Sofía López",
        imageRes = R.drawable.aperturasinclinadasconmancuernas,
        rating = 4.7f, reviews = "140+",
        duration = "40 min", calories = "180 kcal",
        difficulty = "Principiante", category = "Flexibilidad"
    ),
    Routine(
        name = "Curl de Bíceps",
        trainer = "Roberto García",
        imageRes = R.drawable.polea_alta,
        rating = 4.5f, reviews = "130+",
        duration = "30 min", calories = "220 kcal",
        difficulty = "Intermedio", category = "Fuerza"
    ),
    Routine(
        name = "Saltar la Cuerda",
        trainer = "Miguel Sánchez",
        imageRes = R.drawable.extension_conbarra,
        rating = 4.4f, reviews = "100+",
        duration = "20 min", calories = "300 kcal",
        difficulty = "Principiante", category = "Cardio"
    ),
    Routine(
        name = "Zancadas con Peso",
        trainer = "Ana Torres",
        imageRes = R.drawable.apertura_maquina,
        rating = 4.6f, reviews = "190+",
        duration = "35 min", calories = "280 kcal",
        difficulty = "Intermedio", category = "Fuerza"
    ),
    Routine(
        name = "Movilidad Articular",
        trainer = "Laura Paz",
        imageRes = R.drawable.polea_baja_triceps,
        rating = 4.4f, reviews = "85+",
        duration = "25 min", calories = "60 kcal",
        difficulty = "Principiante", category = "Flexibilidad"
    )
)

/* ─── Modelo de entrenador ─── */
private data class Trainer(
    val name: String,
    val phone: String,
    val experience: String,
    val specialty: String,
    @DrawableRes val imageRes: Int,
    val rating: Float = 4.5f,
    val certifications: List<String> = emptyList()
)

private val allTrainers = listOf(
    Trainer(
        name = "Carlos Mendoza",
        phone = "+51 987 654 321",
        experience = "8 años",
        specialty = "Musculación y Fuerza",
        imageRes = R.drawable.entrenado01,
        rating = 4.9f,
        certifications = listOf("NSCA-CPT", "Nutrición Deportiva")
    ),
    Trainer(
        name = "Diego Ramírez",
        phone = "+51 912 345 678",
        experience = "5 años",
        specialty = "CrossFit y HIIT",
        imageRes = R.drawable.entrenado02,
        rating = 4.7f,
        certifications = listOf("CrossFit L2", "Primeros Auxilios")
    ),
    Trainer(
        name = "Andrés Villarreal",
        phone = "+51 945 678 123",
        experience = "10 años",
        specialty = "Powerlifting y Rehabilitación",
        imageRes = R.drawable.entrenado03,
        rating = 4.8f,
        certifications = listOf("CSCS", "Fisioterapia Deportiva")
    ),
    Trainer(
        name = "Marco Salazar",
        phone = "+51 956 789 234",
        experience = "6 años",
        specialty = "Cardio y Resistencia",
        imageRes = R.drawable.entrenado04,
        rating = 4.6f,
        certifications = listOf("ACE-CPT", "TRX Certified")
    ),
    Trainer(
        name = "Valeria Torres",
        phone = "+51 934 567 890",
        experience = "7 años",
        specialty = "Yoga y Flexibilidad",
        imageRes = R.drawable.entrenado05,
        rating = 4.9f,
        certifications = listOf("RYT-500", "Pilates Mat")
    ),
    Trainer(
        name = "Camila Reyes",
        phone = "+51 978 123 456",
        experience = "4 años",
        specialty = "Funcional y Pérdida de Peso",
        imageRes = R.drawable.entrenado06,
        rating = 4.7f,
        certifications = listOf("NASM-CPT", "Nutrición Fitness")
    )
)

/* ─── Modelo de curso ─── */
private data class Course(
    val title: String,
    val description: String,
    val duration: String,
    val level: String,
    val videoUrl: String,
    @DrawableRes val imageRes: Int,
    val instructor: String,
    val benefits: List<String> = emptyList()
)

private val allCourses = listOf(
    Course(
        title = "Yoga",
        description = "Conecta cuerpo y mente con posturas que mejoran tu flexibilidad, equilibrio y paz interior.",
        duration = "45 min",
        level = "Todos los niveles",
        videoUrl = "https://drive.google.com/file/d/1jyNmGq5YJxi4HkIFR3S-VF53Ys7-W3xK/view?usp=drive_link",
        imageRes = R.drawable.yoga,
        instructor = "Valeria Torres",
        benefits = listOf("Flexibilidad", "Relajación", "Equilibrio")
    ),
    Course(
        title = "Entrenamiento Funcional",
        description = "Ejercicios que simulan movimientos cotidianos para mejorar tu fuerza y coordinación.",
        duration = "35 min",
        level = "Intermedio",
        videoUrl = "https://drive.google.com/file/d/14A3n5D_t552YgEDB1tFAnX4AnLns1fxl/view?usp=drive_link",
        imageRes = R.drawable.funcional,
        instructor = "Carlos Mendoza",
        benefits = listOf("Fuerza", "Coordinación", "Resistencia")
    ),
    Course(
        title = "HIIT",
        description = "Intervalos de alta intensidad que maximizan la quema de grasa en poco tiempo.",
        duration = "25 min",
        level = "Avanzado",
        videoUrl = "https://drive.google.com/file/d/1-LEkh-7_ALZsDcp6Dw0NsiejCxFgOQBe/view?usp=drive_link",
        imageRes = R.drawable.hit,
        instructor = "Diego Ramírez",
        benefits = listOf("Quema grasa", "Cardio", "Velocidad")
    ),
    Course(
        title = "CrossFit",
        description = "Entrenamiento variado de alta intensidad que combina fuerza, gimnasia y cardio.",
        duration = "40 min",
        level = "Avanzado",
        videoUrl = "https://drive.google.com/file/d/1EwQEoz2iN63UFNxswh7jmmNClPoYKuNZ/view?usp=drive_link",
        imageRes = R.drawable.crossfit,
        instructor = "Andrés Villarreal",
        benefits = listOf("Potencia", "Resistencia", "Fuerza")
    ),
    Course(
        title = "Pilates",
        description = "Fortalece tu core y mejora tu postura con ejercicios controlados y precisos.",
        duration = "40 min",
        level = "Principiante",
        videoUrl = "https://drive.google.com/file/d/1L69tqNHRx2lDje6wEzWu6iDXtY5cHmGh/view?usp=drive_link",
        imageRes = R.drawable.pilate,
        instructor = "Camila Reyes",
        benefits = listOf("Core", "Postura", "Tonificación")
    )
)

/* ─── Tabs ─── */
private val tabs = listOf("Mis Rutinas", "Entrenador", "Cursos", "Gimnasios")

@Composable
fun RoutinesScreen(
    navController: androidx.navigation.NavController? = null,
    gymsViewModel: NearbyGymsViewModel = viewModel(),
    myRoutinesViewModel: MyRoutinesViewModel = viewModel(
        viewModelStoreOwner = LocalContext.current as ComponentActivity
    )
) {
    val categories = listOf("Todos", "Fuerza", "Cardio", "Flexibilidad")
    var selectedCat by remember { mutableStateOf("Todos") }
    var selectedTab by remember { mutableIntStateOf(0) } // "Mis Rutinas" por defecto

    val filtered = if (selectedCat == "Todos") allRoutines
    else allRoutines.filter { it.category == selectedCat }

    val featured = filtered.filter { it.isFeatured }
    val regular = filtered.filterNot { it.isFeatured }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom)))
    ) {
        /* ══════════════ HEADER ══════════════ */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(HeaderDark, HeaderMid)),
                    RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(top = 16.dp, bottom = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Rutinas de Entrenamiento",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Encuentra tu entrenamiento ideal",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                /* ── Tabs: Entrenador / Cursos / Gimnasios ── */
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedTab == index
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { selectedTab = index }
                        ) {
                            Text(
                                tab,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(AccentGreen)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(3.dp))
                            }
                        }
                    }
                }
            }
        }

        /* ══════════════ CONTENIDO SEGÚN TAB ══════════════ */
        when (selectedTab) {
            0 -> {
                /* ── TAB MIS RUTINAS (desde Firestore + rutinas locales) ── */
                MyRoutinesContent(myRoutinesViewModel, navController)
            }
            1 -> {
                /* ── TAB ENTRENADORES ── */
                TrainersContent()
            }
            2 -> {
                /* ── TAB CURSOS ── */
                CoursesContent()
            }
            3 -> {
                /* ── TAB GIMNASIOS ── */
                NearbyGymsContent(gymsViewModel)
            }
            else -> {
        /* ══════════════ CHIPS DE FILTRO ══════════════ */
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = cat == selectedCat
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCat = cat },
                    label = {
                        Text(
                            cat,
                            color = if (isSelected) Color.White else TextPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChipSelected,
                        containerColor = ChipDefault
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        /* ══════════════ CONTENIDO ══════════════ */
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            /* ── Sección Recomendadas ── */
            if (featured.isNotEmpty()) {
                item {
                    SectionTitle("\uD83D\uDD25 Recomendadas")
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(featured) { routine ->
                            FeaturedRoutineCard(routine)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            /* ── Sección Popular ── */
            item {
                SectionTitle("\uD83D\uDCAA Populares")
            }
            items(regular.take(6)) { routine ->
                RoutineListCard(routine)
            }

            /* ── Sección Cerca de ti ── */
            if (regular.size > 6) {
                item {
                    SectionTitle("\uD83D\uDCCD Cerca de Ti")
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(regular.drop(6)) { routine ->
                            NearbyRoutineCard(routine)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
            } // end else (tabs 1,2)
        } // end when
    }
}

/* ═══════════════════════════════════════════════
   CONTENIDO TAB CURSOS
   ═══════════════════════════════════════════════ */

@Composable
private fun CoursesContent() {
    var selectedCourse by remember { mutableStateOf<Course?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "🎥 Cursos en Video",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                "Aprende con los mejores entrenadores desde cualquier lugar",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        items(allCourses) { course ->
            CourseCard(course = course) {
                selectedCourse = course
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    /* ── Diálogo reproductor Google Drive ── */
    selectedCourse?.let { course ->
        VideoPlayerDialog(
            course = course,
            onDismiss = { selectedCourse = null }
        )
    }
}

/* ── Extraer file ID de URL de Google Drive ── */
private fun extractDriveFileId(url: String): String? {
    // drive.google.com/file/d/FILE_ID/...
    val regex = Regex("/d/([\\w-]+)")
    return regex.find(url)?.groupValues?.get(1)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun VideoPlayerDialog(course: Course, onDismiss: () -> Unit) {
    val fileId = extractDriveFileId(course.videoUrl) ?: return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                /* ── Barra superior ── */
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1B1B1B))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = course.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White
                        )
                    }
                }

                /* ── WebView carga Google Drive video preview ── */
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.allowContentAccess = true
                            settings.javaScriptCanOpenWindowsAutomatically = true
                            settings.setSupportMultipleWindows(false)

                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: android.webkit.WebResourceRequest?
                                ): Boolean {
                                    // Mantener TODA la navegación dentro del WebView
                                    val url = request?.url?.toString() ?: return false
                                    view?.loadUrl(url)
                                    return true
                                }

                                @Deprecated("Deprecated in API level 24")
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    url: String?
                                ): Boolean {
                                    if (url != null) view?.loadUrl(url)
                                    return true
                                }
                            }

                            loadUrl("https://drive.google.com/file/d/$fileId/preview")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CourseCard(course: Course, onPlay: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            /* ── Imagen del curso con botón play ── */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clickable { onPlay() }
            ) {
                Image(
                    painter = painterResource(id = course.imageRes),
                    contentDescription = course.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                    contentScale = ContentScale.Crop
                )

                /* Overlay oscuro */
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.5f)
                                )
                            )
                        )
                )

                /* Botón Play central */
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Reproducir",
                                tint = Color(0xFFFF0000),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                /* Badge de nivel */
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = when (course.level) {
                        "Avanzado" -> Color(0xFFDC2626).copy(alpha = 0.85f)
                        "Intermedio" -> Color(0xFFF59E0B).copy(alpha = 0.85f)
                        else -> AccentGreen.copy(alpha = 0.85f)
                    }
                ) {
                    Text(
                        course.level,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                /* Duración */
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            course.duration,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            /* ── Info del curso ── */
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    course.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    course.description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                /* Instructor */
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏋️", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Instructor: ",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        course.instructor,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                /* Chips de beneficios */
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    course.benefits.forEach { benefit ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AccentGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                benefit,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                color = AccentGreen,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                /* Botón ver curso */
                Button(
                    onClick = { onPlay() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0000))
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Reproducir Curso",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════
   CONTENIDO TAB ENTRENADORES
   ═══════════════════════════════════════════════ */

@Composable
private fun TrainersContent() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "🏋️ Nuestros Entrenadores",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                "Profesionales certificados para guiarte en tu camino fitness",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(allTrainers) { trainer ->
            TrainerCard(trainer)
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun TrainerCard(trainer: Trainer) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            /* ── Foto del entrenador ── */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = painterResource(id = trainer.imageRes),
                    contentDescription = trainer.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                    contentScale = ContentScale.Crop
                )

                /* Badge de rating */
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            String.format("%.1f", trainer.rating),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            /* ── Info del entrenador ── */
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    trainer.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    trainer.specialty,
                    color = AccentGreen,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                /* Detalles en fila */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    /* Experiencia */
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💪", fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            trainer.experience,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            "Experiencia",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    /* Teléfono */
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📱", fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            trainer.phone.takeLast(9),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            "Teléfono",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    /* Certificaciones */
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎓", fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "${trainer.certifications.size}",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            "Certificados",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                /* Chips de certificaciones */
                if (trainer.certifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        trainer.certifications.forEach { cert ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AccentGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    cert,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = AccentGreen,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                /* Botón contactar */
                Button(
                    onClick = { /* TODO: abrir WhatsApp o llamar */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                ) {
                    Text(
                        "📞 Contactar Entrenador",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════
   COMPONENTES
   ═══════════════════════════════════════════════ */

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        color = TextPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
}

/* ── Card Destacada (horizontal scroll) ── */
@Composable
private fun FeaturedRoutineCard(routine: Routine) {
    var isFav by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .width(260.dp)
            .clickable { },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(150.dp)) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(routine.imageRes)
                        .crossfade(true)
                        .build(),
                    contentDescription = routine.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                )
                // Overlay gradiente
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)),
                                startY = 50f
                            )
                        )
                )
                // Favorito
                IconButton(
                    onClick = { isFav = !isFav },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFav) Color(0xFFEF4444) else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                // Dificultad badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Accent.copy(alpha = 0.9f)
                ) {
                    Text(
                        routine.difficulty,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    routine.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    routine.trainer,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${routine.rating}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("(${routine.reviews})", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Accent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(routine.duration, color = Accent, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                }
            }
        }
    }
}

/* ── Card Lista (vertical, estilo compacto) ── */
@Composable
private fun RoutineListCard(routine: Routine) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clickable { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Imagen lateral
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(routine.imageRes)
                    .crossfade(true)
                    .build(),
                contentDescription = routine.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(100.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp)
            ) {
                Text(
                    routine.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(routine.trainer, color = TextSecondary, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(6.dp))

                /* Rating row */
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${routine.rating}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("(${routine.reviews})", color = TextSecondary, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                /* Info row */
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Accent, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(routine.duration, color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(routine.calories, color = TextSecondary, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (routine.difficulty) {
                        "Avanzado" -> Color(0xFFEF4444).copy(alpha = 0.1f)
                        "Intermedio" -> Color(0xFFF97316).copy(alpha = 0.1f)
                        else -> AccentGreen.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        routine.difficulty,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = when (routine.difficulty) {
                            "Avanzado" -> Color(0xFFEF4444)
                            "Intermedio" -> Color(0xFFF97316)
                            else -> Color(0xFF16A34A)
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/* ── Card Cerca de Ti (horizontal scroll, compacta) ── */
@Composable
private fun NearbyRoutineCard(routine: Routine) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(routine.imageRes)
                    .crossfade(true)
                    .build(),
                contentDescription = routine.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    routine.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarColor, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${routine.rating}", fontWeight = FontWeight.Medium, fontSize = 12.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(routine.duration, color = TextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════
   CONTENIDO TAB MIS RUTINAS (FIRESTORE)
   ═══════════════════════════════════════════════ */

@Composable
private fun MyRoutinesContent(viewModel: MyRoutinesViewModel, navController: androidx.navigation.NavController? = null) {
    val state by viewModel.uiState

    when {
        state.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Accent)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Cargando tu rutina…", color = TextSecondary, fontSize = 14.sp)
                }
            }
        }

        state.errorMessage != null -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = TextSecondary.copy(alpha = 0.4f), modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(state.errorMessage ?: "", color = TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(onClick = { viewModel.loadRoutines() }) {
                        Text("Reintentar")
                    }
                }
            }
        }

        state.weeklyPlan != null -> {
            val plan = state.weeklyPlan!!
            val selectedDay = plan.days.getOrNull(state.selectedDayIndex)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                /* ── Encabezado ── */
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B3A2D)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Tu Rutina Semanal",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Objetivo: ${plan.objetivo.replaceFirstChar { it.uppercase() }}",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "Nivel: ${plan.nivel.replaceFirstChar { it.uppercase() }}",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 12.sp
                                    )
                                }
                                IconButton(onClick = { viewModel.regenerateRoutine() }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Regenerar", tint = Accent, modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                    }
                }

                /* ── Tarjeta de Notificaciones ── */
                item {
                    NotificationToggleCard()
                }

                /* ── Selector de días ── */
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plan.days.forEachIndexed { index, day ->
                            val isSelected = index == state.selectedDayIndex
                            val isRestDay = day.exercises.isEmpty()
                            Surface(
                                modifier = Modifier.clickable { viewModel.selectDay(index) },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSelected -> Accent
                                    isRestDay -> Color(0xFFF5F5F5)
                                    else -> CardBg
                                },
                                shadowElevation = if (isSelected) 4.dp else 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        day.dayName.take(3),
                                        color = if (isSelected) Color.White else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        if (isRestDay) "🛌" else "💪",
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                /* ── Contenido del día seleccionado ── */
                if (selectedDay != null) {
                    /* Info del día */
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Accent.copy(alpha = 0.08f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(selectedDay.focus, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (selectedDay.durationMin > 0) {
                                Surface(shape = RoundedCornerShape(8.dp), color = CardBg) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Accent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${selectedDay.durationMin} min", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            if (selectedDay.caloriesEstimate > 0) {
                                Surface(shape = RoundedCornerShape(8.dp), color = CardBg) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("~${selectedDay.caloriesEstimate} kcal", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = CardBg) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = Accent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${selectedDay.exercises.size} ejerc.", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    if (selectedDay.exercises.isEmpty()) {
                        /* Día de descanso */
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🧘", fontSize = 48.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Día de descanso", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Recupera energías para seguir fuerte", color = TextSecondary, fontSize = 14.sp)
                                }
                            }
                        }
                    } else {
                        /* ── Botón VER EJERCICIOS (navega a pantalla con GIFs) ── */
                        item {
                            val detailRoute = when (selectedDay.dayName.lowercase()) {
                                "lunes" -> "routine_detail"
                                "martes" -> "leg_routine_detail"
                                "miércoles" -> "back_biceps_detail"
                                "jueves" -> "chest_triceps_shoulder_detail"
                                "viernes" -> "friday_leg_routine_detail"
                                "sábado" -> "back_biceps_detail"
                                else -> null
                            }
                            if (detailRoute != null) {
                                Button(
                                    onClick = { navController?.navigate(detailRoute) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                                ) {
                                    Icon(
                                        Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "VER EJERCICIOS",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }

                        /* Lista de ejercicios */
                        items(selectedDay.exercises) { exercise ->
                            ExerciseCard(exercise)
                        }

                        /* ── Tarjeta de Nutrición al final del día ── */
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clickable {
                                        navController?.navigate("comidas") {
                                            launchSingleTop = true
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF1B5E20).copy(alpha = 0.12f)
                                ),
                                border = BorderStroke(1.dp, Color(0xFF4CAF50).copy(alpha = 0.4f))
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
                                            "¡Hora de tu proteína!",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            "Toma tu batido o elige tu comida post-entreno 🍗",
                                            color = TextSecondary,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Ir a comidas",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        /* ── Botón Rutina Completada ── */
                        item {
                            RoutineCompletedButton(dayName = selectedDay.dayName)
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

/* ══════════════════════════════════════════════════════
   ═══════ TARJETA DE NOTIFICACIONES ═══════
   ══════════════════════════════════════════════════════ */

@Composable
private fun NotificationToggleCard() {
    val context = LocalContext.current
    var notificationsOn by remember {
        mutableStateOf(RoutineNotificationHelper.areNotificationsEnabled(context))
    }
    var savedHour by remember { mutableIntStateOf(RoutineNotificationHelper.getSavedHour(context)) }
    var savedMinute by remember { mutableIntStateOf(RoutineNotificationHelper.getSavedMinute(context)) }

    // Launcher para permiso POST_NOTIFICATIONS (Android 13+)
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            RoutineNotificationHelper.scheduleDailyReminder(context, savedHour, savedMinute)
            notificationsOn = true
            Toast.makeText(context, "🔔 Notificaciones activadas a las ${"%02d:%02d".format(savedHour, savedMinute)}", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notificationsOn) Color(0xFF0EA5A4).copy(alpha = 0.10f) else CardBg
        ),
        border = BorderStroke(
            1.dp,
            if (notificationsOn) Color(0xFF0EA5A4).copy(alpha = 0.4f) else Color(0xFFE0E0E0)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (notificationsOn) Icons.Filled.Notifications else Icons.Filled.NotificationsOff,
                contentDescription = null,
                tint = if (notificationsOn) Color(0xFF0EA5A4) else TextSecondary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Recordatorio diario",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    if (notificationsOn) "Activo · ${"%02d:%02d".format(savedHour, savedMinute)} hrs"
                    else "Recibe una notificación para entrenar",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            // Botón para cambiar hora
            if (notificationsOn) {
                TextButton(onClick = {
                    TimePickerDialog(
                        context,
                        { _, h, m ->
                            savedHour = h
                            savedMinute = m
                            RoutineNotificationHelper.scheduleDailyReminder(context, h, m)
                            Toast.makeText(context, "⏰ Hora actualizada: ${"%02d:%02d".format(h, m)}", Toast.LENGTH_SHORT).show()
                        },
                        savedHour,
                        savedMinute,
                        true
                    ).show()
                }) {
                    Text("⏰", fontSize = 18.sp)
                }
            }

            Switch(
                checked = notificationsOn,
                onCheckedChange = { on ->
                    if (on) {
                        // Pedir permiso en Android 13+
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            RoutineNotificationHelper.scheduleDailyReminder(context, savedHour, savedMinute)
                            notificationsOn = true
                            Toast.makeText(context, "🔔 Notificaciones activadas", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        RoutineNotificationHelper.cancelReminder(context)
                        notificationsOn = false
                        Toast.makeText(context, "🔕 Notificaciones desactivadas", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF0EA5A4),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFBDBDBD)
                )
            )
        }
    }
}

/* ══════════════════════════════════════════════════════
   ═══════ BOTÓN RUTINA COMPLETADA ═══════
   ══════════════════════════════════════════════════════ */

@Composable
private fun RoutineCompletedButton(dayName: String) {
    val context = LocalContext.current
    // Llave = día + fecha para que sea por día de la semana actual
    val todayKey = remember {
        val cal = java.util.Calendar.getInstance()
        "${dayName}_${cal.get(java.util.Calendar.YEAR)}_${cal.get(java.util.Calendar.DAY_OF_YEAR)}"
    }
    val prefs = remember { context.getSharedPreferences("rutina_completed", Context.MODE_PRIVATE) }
    var isCompleted by remember { mutableStateOf(prefs.getBoolean(todayKey, false)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) Color(0xFF4CAF50).copy(alpha = 0.12f) else Color(0xFFF97316).copy(alpha = 0.10f)
        ),
        border = BorderStroke(
            1.dp,
            if (isCompleted) Color(0xFF4CAF50).copy(alpha = 0.5f) else Color(0xFFF97316).copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    isCompleted = !isCompleted
                    prefs.edit().putBoolean(todayKey, isCompleted).apply()
                    if (isCompleted) {
                        Toast.makeText(context, "🎉 ¡Rutina de $dayName completada! ¡Excelente trabajo!", Toast.LENGTH_LONG).show()
                    }
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.FitnessCenter,
                contentDescription = null,
                tint = if (isCompleted) Color(0xFF4CAF50) else Color(0xFFF97316),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    if (isCompleted) "✅ ¡Rutina Completada!" else "Marcar como completada",
                    color = if (isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (isCompleted) {
                    Text(
                        "¡Gran trabajo hoy, sigue así! 💪🔥",
                        color = Color(0xFF4CAF50),
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        "Toca aquí cuando termines tu entrenamiento",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/* ── Card de Ejercicio (expandible con GIF) ── */
@Composable
private fun ExerciseCard(exercise: RoutineGenerator.Exercise) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val gifImageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
                else add(GifDecoder.Factory())
            }
            .build()
    }

    // Resolver drawable desde imageKey
    val drawableRes: Int? = remember(exercise.imageKey) {
        if (exercise.imageKey.isNotEmpty()) {
            val resId = context.resources.getIdentifier(exercise.imageKey, "drawable", context.packageName)
            if (resId != 0) resId else null
        } else null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .animateContentSize()
            .clickable { if (drawableRes != null) expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                /* Miniatura o emoji */
                if (drawableRes != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(drawableRes)
                            .crossfade(true)
                            .build(),
                        imageLoader = gifImageLoader,
                        contentDescription = exercise.name,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Accent.copy(alpha = 0.1f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            val emoji = when {
                                "pecho" in exercise.muscleGroup.lowercase() -> "🏋️"
                                "espalda" in exercise.muscleGroup.lowercase() -> "💪"
                                "pierna" in exercise.muscleGroup.lowercase() -> "🦵"
                                "hombro" in exercise.muscleGroup.lowercase() -> "🤸"
                                "bíceps" in exercise.muscleGroup.lowercase() || "biceps" in exercise.muscleGroup.lowercase() -> "💪"
                                "tríceps" in exercise.muscleGroup.lowercase() || "triceps" in exercise.muscleGroup.lowercase() -> "💪"
                                "core" in exercise.muscleGroup.lowercase() -> "🧘"
                                "cardio" in exercise.muscleGroup.lowercase() -> "🏃"
                                "glúteos" in exercise.muscleGroup.lowercase() -> "🍑"
                                "pantorrilla" in exercise.muscleGroup.lowercase() -> "🦵"
                                "flexibilidad" in exercise.muscleGroup.lowercase() -> "🧘"
                                "recuperación" in exercise.muscleGroup.lowercase() -> "🛌"
                                "relajación" in exercise.muscleGroup.lowercase() -> "🧘"
                                else -> "🏋️"
                            }
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        exercise.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        exercise.muscleGroup,
                        color = Accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                /* Sets x Reps */
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Accent.copy(alpha = 0.1f)
                    ) {
                        Text(
                            "${exercise.sets} x ${exercise.reps}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    if (exercise.restSeconds > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "⏱ ${exercise.restSeconds}s",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                /* Flecha expandir */
                if (drawableRes != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Cerrar" else "Ver imagen",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            /* GIF expandido */
            if (expanded && drawableRes != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                        .height(200.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E))
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(drawableRes)
                            .crossfade(true)
                            .build(),
                        imageLoader = gifImageLoader,
                        contentDescription = "Animación de ${exercise.name}",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════
   CONTENIDO TAB GIMNASIOS CERCANOS
   ═══════════════════════════════════════════════ */

@Composable
private fun NearbyGymsContent(viewModel: NearbyGymsViewModel) {
    val state by viewModel.uiState
    var radiusKm by remember { mutableStateOf(state.radiusKm) }

    /* ── Permiso de ubicación ── */
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.loadGyms()
    }

    /* Cargar al entrar */
    LaunchedEffect(Unit) {
        viewModel.loadGyms()
    }

    /* Si necesita permiso, solicitarlo */
    LaunchedEffect(state.permissionNeeded) {
        if (state.permissionNeeded) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        /* ══════════ SLIDER DE RADIO (fijo arriba) ══════════ */
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = Accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Radio de búsqueda",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Accent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            "${radiusKm.toInt()} km",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                Slider(
                    value = radiusKm,
                    onValueChange = { radiusKm = it },
                    onValueChangeFinished = {
                        viewModel.setRadius(radiusKm)
                        viewModel.loadGyms()
                    },
                    valueRange = 1f..20f,
                    steps = 18,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = Accent,
                        activeTrackColor = Accent,
                        inactiveTrackColor = Color(0xFFD0D0D0)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1 km", color = TextSecondary, fontSize = 11.sp)
                    Text("20 km", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Accent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Buscando gimnasios cercanos...",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            state.errorMessage != null && state.gyms.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.FitnessCenter,
                            contentDescription = null,
                            tint = TextSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            state.errorMessage ?: "",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(onClick = { viewModel.loadGyms() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            else -> {
                /* ── Todo en un solo LazyColumn para que scroll suba mapa y slider ── */
                val userLat = state.userLat ?: -6.7714
                val userLng = state.userLng ?: -79.8409
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(LatLng(userLat, userLng), 13f)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    /* ── Mini mapa ── */
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            GoogleMap(
                                modifier = Modifier.fillMaxSize(),
                                cameraPositionState = cameraPositionState
                            ) {
                                Marker(
                                    state = MarkerState(position = LatLng(userLat, userLng)),
                                    title = "Tu ubicación"
                                )
                                Circle(
                                    center = LatLng(userLat, userLng),
                                    radius = state.radiusKm.toDouble() * 1000,
                                    fillColor = Color(0x220EA5A4),
                                    strokeColor = Color(0x550EA5A4),
                                    strokeWidth = 2f
                                )
                                state.gyms.forEach { gym ->
                                    Marker(
                                        state = MarkerState(position = LatLng(gym.lat, gym.lng)),
                                        title = gym.name,
                                        snippet = "${gym.rating} ★ · ${gym.address}"
                                    )
                                }
                            }
                        }
                    }

                    /* ── Header de resultados ── */
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.FitnessCenter,
                                contentDescription = null,
                                tint = Accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "${state.gyms.size} gimnasios cerca de ti",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    /* ── Gym cards ── */
                    items(state.gyms) { gym ->
                        GymCard(gym = gym, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

/* ── Card de Gimnasio ── */
@Composable
private fun GymCard(gym: NearbyGym, viewModel: NearbyGymsViewModel) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable {
                // Abrir Google Maps con la ubicación del gimnasio
                val gmmUri = Uri.parse(
                    "geo:${gym.lat},${gym.lng}?q=${Uri.encode(gym.name)}"
                )
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmUri).apply {
                    setPackage("com.google.android.apps.maps")
                }
                if (mapIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(mapIntent)
                } else {
                    // Si no tiene Google Maps, abrir en navegador
                    val webUri = Uri.parse(
                        "https://www.google.com/maps/search/?api=1&query=${gym.lat},${gym.lng}&query_place_id=${gym.placeId}"
                    )
                    context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                }
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            /* Foto del gym (si hay) */
            if (gym.photoReference != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(viewModel.getPhotoUrl(gym.photoReference))
                        .crossfade(true)
                        .build(),
                    contentDescription = gym.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                )
            } else {
                /* Placeholder sin foto */
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF1B3A2D), Color(0xFF0EA5A4))),
                            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.FitnessCenter,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                /* Nombre */
                Text(
                    gym.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                /* Dirección */
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        gym.address,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                /* Rating + abierto/cerrado */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    /* Estrellas */
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val fullStars = gym.rating.toInt()
                        repeat(fullStars) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = StarColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        repeat(5 - fullStars) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFFE0E0E0),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "${gym.rating}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "(${gym.userRatingsTotal})",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    /* Estado abierto/cerrado */
                    gym.isOpen?.let { open ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (open) Color(0xFF16A34A).copy(alpha = 0.12f)
                            else Color(0xFFEF4444).copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = if (open) "Abierto" else "Cerrado",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = if (open) Color(0xFF16A34A) else Color(0xFFEF4444),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
