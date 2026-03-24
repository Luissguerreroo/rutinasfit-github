package com.powerteam.rutinasfit.ui.screen.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.powerteam.rutinasfit.model.ActivityLevel
import com.powerteam.rutinasfit.viewmodel.OnboardingViewModel
import com.powerteam.rutinasfit.component.OptionCard
import com.powerteam.rutinasfit.component.PrimaryButton
import com.powerteam.rutinasfit.component.SectionCard

@Composable
fun ActivityLevelScreen(navController: NavController, viewModel: OnboardingViewModel = viewModel()) {
    val state by viewModel.onboardingState.collectAsState()
    var selectedLevel by remember { mutableStateOf(state.activityLevel) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionCard {
            Column {
                Text("Nivel de Actividad", style = MaterialTheme.typography.headlineMedium)

                Spacer(modifier = Modifier.height(12.dp))

                ActivityLevel.values().forEach { level ->
                    OptionCard(
                        title = level.displayName,
                        subtitle = level.description,
                        selected = selectedLevel == level.name,
                        onClick = { selectedLevel = level.name }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(text = "Comenzar", onClick = {
                    viewModel.updateActivityLevel(selectedLevel)
                    // Antes de generar la rutina, pedimos al usuario que se registre
                    navController.navigate("register")
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}