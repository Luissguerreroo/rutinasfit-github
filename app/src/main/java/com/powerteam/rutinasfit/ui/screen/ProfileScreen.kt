package com.powerteam.rutinasfit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.powerteam.rutinasfit.viewmodel.AuthViewModel
import com.powerteam.rutinasfit.component.ProfilePhoto

/* ─── Paleta ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val AccentTeal = Color(0xFF2DD4BF)
private val AccentOrange = Color(0xFFF97316)
private val AccentYellow = Color(0xFFFBBF24)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)

@Composable
fun ProfileScreen(onLogout: () -> Unit = {}, onEditProfile: () -> Unit = {}, authViewModel: AuthViewModel = viewModel()) {
    val scroll = rememberScrollState()
    var selectedTab by remember { mutableStateOf(2) } // 0=Progreso, 1=Recompensas, 2=Beneficios
    val context = LocalContext.current
    var showPasswordDialog by remember { mutableStateOf(false) }
    val userName by authViewModel.currentUserName.collectAsState()
    val photoUrl by authViewModel.profilePhotoUrl.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom)))
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        /* ══════════════ HEADER CON AVATAR ══════════════ */
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Accent, Color(0xFF4ADE80))))
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ProfilePhoto(
                            photoUrl = photoUrl,
                            modifier = Modifier.size(64.dp),
                            iconTint = Color.White,
                            iconSize = 36.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(userName.ifEmpty { "Usuario" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Miembro activo", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ MIS MÉTRICAS ══════════════ */
        Text("Mis Métricas", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Peso", "75 kg", Accent, Modifier.weight(1f))
            MetricCard("Estatura", "175 cm", AccentTeal, Modifier.weight(1f))
            MetricCard("Edad", "25", AccentOrange, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Objetivo", "Ganar masa", Accent, Modifier.weight(1f))
            MetricCard("Actividad", "Moderada", AccentTeal, Modifier.weight(1f))
            MetricCard("IMC", "24.5", AccentOrange, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ══════════════ TABS: PROGRESO / RECOMPENSAS / BENEFICIOS ══════════════ */
        val tabs = listOf("📈 Progreso", "🏅 Recompensas", "🤝 Beneficios")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedTab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = index },
                    label = {
                        Text(
                            tab,
                            color = if (isSelected) Color.White else TextPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Accent,
                        containerColor = CardBg
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ── Contenido según tab seleccionado ── */
        when (selectedTab) {
            0 -> ProgresoSection()
            1 -> RecompensasSection()
            2 -> BeneficiosSection()
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ══════════════ CONFIGURACIÓN ══════════════ */
        Text("Configuración", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(10.dp))

        ProfileOption(Icons.Default.Person, "Editar Perfil", "Actualiza tus datos personales", onClick = onEditProfile)
        Spacer(modifier = Modifier.height(8.dp))

        // Solo mostrar "Cambiar Contraseña" para usuarios de email/contraseña
        if (authViewModel.isEmailPasswordUser()) {
            ProfileOption(
                icon = Icons.Default.Lock,
                title = "Cambiar Contraseña",
                subtitle = "Te enviaremos un enlace a tu correo",
                onClick = { showPasswordDialog = true }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        ProfileOption(Icons.Default.Settings, "Ajustes", "Notificaciones, tema y más")
        Spacer(modifier = Modifier.height(8.dp))
        ProfileOption(Icons.Default.Info, "Soporte", "¿Necesitas ayuda?")

        Spacer(modifier = Modifier.height(20.dp))

        /* ══════════════ CERRAR SESIÓN ══════════════ */
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC2626),
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesión", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Diálogo de confirmación para enviar correo de cambio de contraseña
    if (showPasswordDialog) {
        val userEmail = authViewModel.getCurrentUserEmail() ?: ""
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Cambiar Contraseña") },
            text = {
                Text("Se enviará un enlace para restablecer tu contraseña a:\n\n$userEmail")
            },
            confirmButton = {
                TextButton(onClick = {
                    showPasswordDialog = false
                    authViewModel.resetPassword(userEmail) { success, msg ->
                        val toast = if (success) "Correo enviado. Revisa tu bandeja de entrada."
                                    else msg ?: "Error al enviar el correo"
                        android.widget.Toast.makeText(context, toast, android.widget.Toast.LENGTH_LONG).show()
                    }
                }) {
                    Text("Enviar", color = Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════════════  SECCIONES DE TABS  ════════════════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun ProgresoSection() {
    /* ── Anillo circular de progreso ── */
    val progress = 0.7f
    val caloriesBurned = 764
    val caloriesGoal = 1500
    val dayCount = 12

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Día $dayCount", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // Anillo circular
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                // Canvas para el ring
                val ringGreen = Color(0xFF4ADE80)
                val ringYellow = Color(0xFFFBBF24)
                val ringMagenta = Color(0xFFE879F9)
                val trackColor = Color(0xFF333333)

                androidx.compose.foundation.Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val strokeWidth = 16.dp.toPx()
                    val radius = (size.minDimension - strokeWidth) / 2
                    val center = Offset(size.width / 2, size.height / 2)
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(radius * 2, radius * 2)

                    // Track background
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Green arc (main progress)
                    drawArc(
                        color = ringGreen,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Inner ring (yellow - exercise)
                    val innerRadius = radius - strokeWidth - 6.dp.toPx()
                    val innerTopLeft = Offset(center.x - innerRadius, center.y - innerRadius)
                    val innerSize = Size(innerRadius * 2, innerRadius * 2)

                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = Stroke(width = strokeWidth * 0.7f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringYellow,
                        startAngle = -90f,
                        sweepAngle = 360f * 0.55f,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = Stroke(width = strokeWidth * 0.7f, cap = StrokeCap.Round)
                    )

                    // Innermost ring (magenta - steps)
                    val innerRadius2 = innerRadius - strokeWidth * 0.7f - 6.dp.toPx()
                    val innerTopLeft2 = Offset(center.x - innerRadius2, center.y - innerRadius2)
                    val innerSize2 = Size(innerRadius2 * 2, innerRadius2 * 2)

                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = innerTopLeft2,
                        size = innerSize2,
                        style = Stroke(width = strokeWidth * 0.5f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringMagenta,
                        startAngle = -90f,
                        sweepAngle = 360f * 0.35f,
                        useCenter = false,
                        topLeft = innerTopLeft2,
                        size = innerSize2,
                        style = Stroke(width = strokeWidth * 0.5f, cap = StrokeCap.Round)
                    )
                }

                // Center text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🍎", fontSize = 20.sp)
                    Text(
                        "$caloriesBurned",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp
                    )
                    Text(
                        "$caloriesGoal Kcal",
                        color = AccentTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Leyenda
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendDot(Color(0xFF4ADE80), "Calorías")
                LegendDot(Color(0xFFFBBF24), "Ejercicio")
                LegendDot(Color(0xFFE879F9), "Pasos")
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Estadísticas rápidas
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Entrenamientos completados", color = TextSecondary, fontSize = 13.sp)
                Text("28", color = Accent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = 0.7f,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = Accent,
                trackColor = Color(0xFFD6EFE2)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("70% del objetivo mensual (40 entrenamientos)", color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun RecompensasSection() {
    val badges = listOf(
        Triple("🔥", "Racha 7 días", true),
        Triple("💪", "10 Entrenos", true),
        Triple("🏃", "50 km", true),
        Triple("⭐", "Primer Mes", false),
        Triple("🏆", "100 Entrenos", false),
        Triple("🎯", "Meta Peso", false)
    )

    Text("Tus Logros", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    Spacer(modifier = Modifier.height(12.dp))

    // Grid 3x2
    for (row in badges.chunked(3)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            row.forEach { (emoji, label, unlocked) ->
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) CardBg else Color(0xFFF0F0F0)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            emoji,
                            fontSize = 28.sp,
                            modifier = if (!unlocked) Modifier else Modifier
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            label,
                            color = if (unlocked) TextPrimary else TextSecondary.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                        if (unlocked) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("✅", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    Spacer(modifier = Modifier.height(20.dp))

    /* ══════ COMIDAS SALUDABLES CON DESCUENTO ══════ */
    Text("🥗 Comidas Saludables", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    Spacer(modifier = Modifier.height(4.dp))
    Text("Descuentos exclusivos para miembros", color = TextSecondary, fontSize = 13.sp)
    Spacer(modifier = Modifier.height(14.dp))

    MealDealCard(
        emoji = "🥗",
        name = "Bowl de Pollo & Quinoa",
        description = "Pollo a la plancha, quinoa, aguacate, tomate y aderezo de limón",
        originalPrice = "$12.99",
        discountPrice = "$8.49",
        discount = "-35%",
        calories = "520 kcal",
        protein = "38g proteína",
        accentColor = Color(0xFF4ADE80)
    )
    Spacer(modifier = Modifier.height(12.dp))

    MealDealCard(
        emoji = "🥑",
        name = "Tostada de Aguacate & Huevo",
        description = "Pan integral, aguacate fresco, huevo pochado y semillas de chía",
        originalPrice = "$9.99",
        discountPrice = "$6.49",
        discount = "-35%",
        calories = "380 kcal",
        protein = "22g proteína",
        accentColor = AccentTeal
    )
    Spacer(modifier = Modifier.height(12.dp))

    MealDealCard(
        emoji = "🍣",
        name = "Salmón con Verduras al Vapor",
        description = "Salmón a la plancha con brócoli, zanahoria y arroz integral",
        originalPrice = "$15.99",
        discountPrice = "$10.99",
        discount = "-30%",
        calories = "480 kcal",
        protein = "42g proteína",
        accentColor = Accent
    )
    Spacer(modifier = Modifier.height(12.dp))

    MealDealCard(
        emoji = "🥤",
        name = "Smoothie Proteico Verde",
        description = "Espinaca, plátano, proteína whey, leche de almendras y miel",
        originalPrice = "$7.99",
        discountPrice = "$4.99",
        discount = "-38%",
        calories = "280 kcal",
        protein = "30g proteína",
        accentColor = Color(0xFF4ADE80)
    )
    Spacer(modifier = Modifier.height(12.dp))

    MealDealCard(
        emoji = "🍲",
        name = "Sopa de Lentejas con Pollo",
        description = "Lentejas, pollo desmenuzado, espinaca, zanahoria y especias",
        originalPrice = "$10.99",
        discountPrice = "$7.49",
        discount = "-32%",
        calories = "350 kcal",
        protein = "28g proteína",
        accentColor = AccentOrange
    )
}

@Composable
private fun BeneficiosSection() {
    Text(
        "Motívate y aprende\ncon grupos afines a ti",
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        textAlign = TextAlign.Center,
        lineHeight = 24.sp,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text("Club Fitness", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp,
        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)

    Spacer(modifier = Modifier.height(14.dp))

    // Club Card 1
    ClubCard(
        name = "Running y café",
        days = "28 días",
        startDay = "Empieza el lunes",
        tags = listOf("🔥 Perder grasa", "🏃 Running", "☕ Café"),
        membersCount = 28,
        maxMembers = 30,
        avatarEmojis = listOf("👩", "👨", "👧", "👦", "🧑")
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Club Card 2
    ClubCard(
        name = "Puro gym 🏋️",
        days = "65 días",
        startDay = "Empieza el miércoles",
        tags = listOf("🔥 Ganar masa", "💪 Mantenerse", "🏃 Cardio"),
        membersCount = 25,
        maxMembers = 30,
        avatarEmojis = listOf("🧔", "👩", "👨", "👧", "🧑")
    )
}

/* ══════════════════════════════════════════════════════ */
/* ═══════════════ COMPONENTES INTERNOS ═══════════════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun ClubCard(
    name: String,
    days: String,
    startDay: String,
    tags: List<String>,
    membersCount: Int,
    maxMembers: Int,
    avatarEmojis: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("•••", color = TextSecondary, fontSize = 18.sp)
            }
            Text("$days - $startDay", color = TextSecondary, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(10.dp))

            // Avatares
            Row(verticalAlignment = Alignment.CenterVertically) {
                avatarEmojis.forEachIndexed { index, emoji ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .offset(x = (-(index * 8)).dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8E8E8))
                            .border(2.dp, CardBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AccentYellow.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+${membersCount - avatarEmojis.size}", color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tags
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF5F5F5),
                        modifier = Modifier.border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            tag,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón unirse
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentYellow,
                    contentColor = TextPrimary
                )
            ) {
                Text(
                    "Unirte ($membersCount/$maxMembers)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

@Composable
private fun MetricCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ProfileOption(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable{ onClick() } else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Accent.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MealDealCard(
    emoji: String,
    name: String,
    description: String,
    originalPrice: String,
    discountPrice: String,
    discount: String,
    calories: String,
    protein: String,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji de comida
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        name,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDC2626).copy(alpha = 0.12f)
                    ) {
                        Text(
                            discount,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    description,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Info nutricional
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            "🔥 $calories",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Accent.copy(alpha = 0.1f)
                    ) {
                        Text(
                            "💪 $protein",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            color = Accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // Precios
                    Text(
                        originalPrice,
                        color = TextSecondary.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Text(
                        discountPrice,
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
