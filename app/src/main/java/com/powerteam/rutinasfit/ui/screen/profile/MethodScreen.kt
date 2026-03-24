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
import com.powerteam.rutinasfit.model.Method
import com.powerteam.rutinasfit.viewmodel.OnboardingViewModel
import com.powerteam.rutinasfit.component.OptionCard
import com.powerteam.rutinasfit.component.PrimaryButton
import com.powerteam.rutinasfit.component.SectionCard

@Composable
fun MethodScreen(navController: NavController, viewModel: OnboardingViewModel = viewModel()) {
    val state by viewModel.onboardingState.collectAsState()
    var selectedMethod by remember { mutableStateOf(state.method) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionCard {
            Column {
                Text("¿Cómo deseas conseguirlo?", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(12.dp))

                Method.values().forEach { method ->
                    OptionCard(
                        title = method.displayName,
                        subtitle = method.description,
                        selected = selectedMethod == method.name,
                        onClick = { selectedMethod = method.name }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(text = "Siguiente", onClick = {
                    viewModel.updateMethod(selectedMethod)
                    navController.navigate("target_weight")
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}