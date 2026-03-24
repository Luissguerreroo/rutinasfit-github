package com.powerteam.rutinasfit.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.util.Log
import com.powerteam.rutinasfit.R

/**
 * BottomBar moderna para RutinasFit.
 * - 4 secciones: Inicio, Rutinas, Comidas, Perfil.
 * - Iconos representativos y colores dinámicos.
 * - `currentRoute` sincroniza el tab seleccionado con la ruta actual.
 * - `onItemSelected` devuelve el índice seleccionado (0..3)
 */
@Composable
fun BottomBar(modifier: Modifier = Modifier, currentRoute: String? = null, onItemSelected: (Int) -> Unit = {}) {
    Log.d("BottomBar", "composing BottomBar, route=$currentRoute")

    val items = listOf(
        "Inicio" to Icons.Filled.Home,
        "Rutinas" to Icons.Filled.Star,
        "Comidas" to Icons.Filled.ShoppingCart,
        "Perfil" to Icons.Filled.Person
    )

    // Mapeo de rutas a índices
    val routeToIndex = mapOf(
        "home" to 0, "safe_home" to 0,
        "rutinas" to 1, "routine_detail" to 1, "leg_routine_detail" to 1, "friday_leg_routine_detail" to 1,
        "back_biceps_detail" to 1, "shoulders_detail" to 1, "arms_abs_detail" to 1,
        "comidas" to 2,
        "perfil" to 3
    )

    val selectedIndex = routeToIndex[currentRoute] ?: 0

    NavigationBar(
        modifier = modifier,
        containerColor = Color.White,
        tonalElevation = 4.dp
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val iconTint by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF0EA5A4) else Color(0xFF9CA3AF)
            )
            val labelColor = if (isSelected) Color(0xFF0EA5A4) else Color(0xFF9CA3AF)

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    onItemSelected(index)
                },
                icon = {
                    Icon(
                        imageVector = item.second,
                        contentDescription = item.first,
                        tint = iconTint
                    )
                },
                label = { Text(item.first, color = labelColor) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF0EA5A4).copy(alpha = 0.12f)
                )
            )
        }
    }
}

