package com.powerteam.rutinasfit.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.powerteam.rutinasfit.component.PrimaryButton
import com.powerteam.rutinasfit.model.ActivityLevel
import com.powerteam.rutinasfit.viewmodel.OnboardingViewModel
import com.powerteam.rutinasfit.ui.theme.Primary60
import com.powerteam.rutinasfit.ui.theme.Primary40
import androidx.compose.material.icons.filled.Person



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricField(
    title: String,
    value: String,
    unit: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    fieldBg: Color = Color(0xFFF2FBF7),
    fieldBorder: Color = Primary60.copy(alpha = 0.12f),
    accent: Color = Primary60,
    fixedTextColor: Color = Color(0xFF222222)
) {
    Column(modifier = modifier) {
        Text(title, color = fixedTextColor, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.filter(Char::isDigit)) },
            singleLine = true,
            trailingIcon = { if (unit.isNotEmpty()) Text(unit, color = fixedTextColor, fontSize = 12.sp) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = fieldBg,
                unfocusedContainerColor = fieldBg,
                focusedIndicatorColor = fieldBorder,
                unfocusedIndicatorColor = fieldBorder,
                focusedTextColor = fixedTextColor,
                unfocusedTextColor = fixedTextColor,
                cursorColor = accent,
                focusedPlaceholderColor = fixedTextColor.copy(alpha = 0.7f),
                unfocusedPlaceholderColor = fixedTextColor.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    placeholder: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    fieldBg: Color,
    fieldBorder: Color,
    accentGreen: Color,
    fixedTextColor: Color = Color(0xFF222222)
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accentGreen)
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, color = fixedTextColor, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = value.ifBlank { placeholder },
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().height(56.dp).menuAnchor(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = fieldBg,
                    unfocusedContainerColor = fieldBg,
                    focusedIndicatorColor = fieldBorder,
                    unfocusedIndicatorColor = fieldBorder,
                    focusedTextColor = fixedTextColor,
                    unfocusedTextColor = fixedTextColor,
                    focusedPlaceholderColor = fixedTextColor.copy(alpha = 0.7f),
                    unfocusedPlaceholderColor = fixedTextColor.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach {
                    DropdownMenuItem(text = { Text(it, color = fixedTextColor) }, onClick = { onSelect(it); expanded = false })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInfoScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = viewModel()
) {

    val state by viewModel.userInfoState.collectAsState()
    val scroll = rememberScrollState()
    val bgColor = Color(0xFFF5F5F5)
    // Slightly darker mint background to improve contrast with text
    val bgStart = Color(0xFFDFF7E6)
    val bgEnd = Color(0xFFBFECC0)
    val fixedTextColor = Color(0xFF222222)
    val contentOnLight = fixedTextColor

    val fieldBg = Color(0xFFF0FBF7)             // slightly darker mint field background for contrast
    val fieldBorder = Primary60.copy(alpha = 0.20f) // stronger teal border for contrast
    val accentGreen = Primary60

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1 — deep vertical gradient
        Box(
            modifier = Modifier.matchParentSize()
                .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
        )

        // Layer 2 — subtle highlight from top-right (soft radial/linear mix)
        Box(
            modifier = Modifier.matchParentSize().background(
                Brush.linearGradient(
                    colors = listOf(Primary40.copy(alpha = 0.02f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(600f, 800f)
                )
            )
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(20.dp)
        ) {


            /* ---------- HEADER ---------- */
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Atrás",
                        tint = Color(0xFF8AA995)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

Text("Sobre Ti", color = fixedTextColor, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Para crear tu plan perfecto, necesitamos conocer tus métricas actuales.",
            color = fixedTextColor.copy(alpha = 0.95f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------- NOMBRE ---------- */
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = accentGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("¿Cómo te llamas?", color = fixedTextColor, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = viewModel::updateUserInfoDisplayName,
                    placeholder = { Text("Tu nombre", color = fixedTextColor.copy(alpha = 0.5f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg,
                        focusedBorderColor = accentGreen,
                        unfocusedBorderColor = fieldBorder,
                        focusedTextColor = fixedTextColor,
                        unfocusedTextColor = fixedTextColor,
                        cursorColor = accentGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------- MÉTRICAS ---------- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricField(
                    title = "Peso",
                    value = state.weight,
                    unit = "kg",
                    onValueChange = viewModel::updateUserInfoWeight,
                    modifier = Modifier.weight(1f),
                    fieldBg = fieldBg,
                    fieldBorder = fieldBorder,
                    accent = accentGreen,
                    fixedTextColor = fixedTextColor
                )
                MetricField(
                    title = "Estatura",
                    value = state.height,
                    unit = "cm",
                    onValueChange = viewModel::updateUserInfoHeight,
                    modifier = Modifier.weight(1f),
                    fieldBg = fieldBg,
                    fieldBorder = fieldBorder,
                    accent = accentGreen,
                    fixedTextColor = fixedTextColor
                )
                MetricField(
                    title = "Edad",
                    value = state.age,
                    unit = "",
                    onValueChange = viewModel::updateUserInfoAge,
                    modifier = Modifier.weight(1f),
                    fieldBg = fieldBg,
                    fieldBorder = fieldBorder,
                    accent = accentGreen,
                    fixedTextColor = fixedTextColor
                )
            }

Spacer(modifier = Modifier.height(12.dp))

        /* ---------- SEXO ---------- */
        DropdownSection(
            title = "Sexo",
            icon = Icons.Default.Info,
            value = state.sex,
            placeholder = "Selecciona",
            options = listOf("Masculino", "Femenino", "Otro / Prefiero no decir"),
            onSelect = { selected -> viewModel.updateUserInfoSex(selected) },
            fieldBg = fieldBg,
            fieldBorder = fieldBorder,
            accentGreen = accentGreen,
            fixedTextColor = fixedTextColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        /* ---------- ACTIVIDAD ---------- */
        DropdownSection(
                title = "Nivel de actividad",
                icon = Icons.Default.Star,
                value = ActivityLevel.values()
                    .find { it.name == state.activityLevel }
                    ?.displayName ?: "",
                placeholder = "Selecciona una opción",
                options = ActivityLevel.values().map { it.displayName },
                onSelect = { selected ->
                    ActivityLevel.values()
                        .first { it.displayName == selected }
                        .also { viewModel.updateUserInfoActivityLevel(it.name) }
                },
                fieldBg = fieldBg,
                fieldBorder = fieldBorder,
                accentGreen = accentGreen,
                fixedTextColor = fixedTextColor
            )


            Spacer(modifier = Modifier.height(20.dp))

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = accentGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Lesiones o limitaciones",
                            color = fixedTextColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF153026)
                    ) {
                        Text(
                            "Opcional",
                            color = Color(0xFF9AA6A0),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = state.injuries,
                    onValueChange = viewModel::updateUserInfoInjuries,
                    placeholder = {
                        Text(
                            "Ej: Dolor de rodilla, alergia o intolerancias (opcional)",
                                color = fixedTextColor.copy(alpha = 0.7f)
                            )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = fixedTextColor,
                        unfocusedTextColor = fixedTextColor,
                        focusedPlaceholderColor = fixedTextColor.copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = fixedTextColor.copy(alpha = 0.7f),
                        cursorColor = accentGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            /* ---------- BOTÓN ---------- */
            val canContinue =
                state.displayName.isNotBlank() &&
                        state.weight.isNotBlank() &&
                        state.height.isNotBlank() &&
                        state.age.isNotBlank() &&
                        state.sex.isNotBlank() &&
                        state.activityLevel.isNotBlank()

            PrimaryButton(
                text = "Siguiente",
                onClick = {
                    navController.navigate("goal_method")
                },
                enabled = canContinue,
                modifier = Modifier.fillMaxWidth()
            )

            if (!canContinue) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Completa los campos obligatorios para continuar", style = MaterialTheme.typography.bodySmall, color = fixedTextColor.copy(alpha = 0.8f))
            }
 
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
/* ========================================================= */
/* ================= COMPONENTES =========================== */
/* ========================================================= */


