package com.powerteam.rutinasfit.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val DrawerHeaderDark = Color(0xFF1B3A2D)
private val DrawerHeaderMid = Color(0xFF2D6A4F)
private val AccentTeal = Color(0xFF0EA5A4)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF777777)
private val CardBg = Color.White

@Composable
fun SideDrawer(
    userName: String,
    userImageRes: Int = 0,
    photoUrl: String? = null,
    onItemSelected: (Int) -> Unit = {}
) {
    val items: List<Triple<String, ImageVector, String>> = listOf(
        Triple("Perfil", Icons.Filled.Person, "Tu información personal"),
        Triple("Plan de Comidas", Icons.Filled.Restaurant, "Dieta personalizada"),
        Triple("Rutinas", Icons.Filled.FitnessCenter, "Ejercicios y entrenamientos"),
        Triple("Ajustes", Icons.Filled.Settings, "Preferencias de la app"),
        Triple("Soporte", Icons.Filled.Info, "Ayuda y contacto")
    )

    var selectedIndex by remember { mutableIntStateOf(0) }

    ModalDrawerSheet(
        drawerContainerColor = Color(0xFFF8FBF9),
        modifier = Modifier.width(290.dp)
    ) {
        /* ── Header con gradiente ── */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(DrawerHeaderDark, DrawerHeaderMid)),
                    RoundedCornerShape(bottomEnd = 24.dp)
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Avatar
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(60.dp)
                ) {
                    ProfilePhoto(
                        photoUrl = photoUrl,
                        modifier = Modifier.fillMaxSize(),
                        iconTint = Color.White,
                        iconSize = 32.dp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = userName.ifEmpty { "Usuario" },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Miembro activo",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Badge de nivel
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.15f)
                ) {
                    Text(
                        "Pro Fitness",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = Color(0xFF4ADE80),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        /* ── Menú principal ── */
        items.forEachIndexed { index, (label, icon, subtitle) ->
            val isSelected = selectedIndex == index
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 3.dp)
                    .clickable {
                        selectedIndex = index
                        onItemSelected(index)
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) AccentTeal.copy(alpha = 0.1f) else Color.Transparent
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AccentTeal.copy(alpha = 0.15f) else Color(0xFFF0F0F0),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) AccentTeal else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            label,
                            color = if (isSelected) AccentTeal else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Text(
                            subtitle,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        /* ── Cerrar sesión ── */
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = Color(0xFFE0E0E0)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clickable { onItemSelected(items.size) },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F0))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFE0E0),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar Sesión",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    "Cerrar Sesión",
                    color = Color(0xFFDC2626),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Versión
        Text(
            "RutinasFit v1.0",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            color = TextSecondary.copy(alpha = 0.5f),
            fontSize = 10.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}