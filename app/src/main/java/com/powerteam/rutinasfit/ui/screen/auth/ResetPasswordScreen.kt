package com.powerteam.rutinasfit.ui.screen.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.powerteam.rutinasfit.component.PrimaryButton
import com.powerteam.rutinasfit.viewmodel.AuthViewModel

@Composable
fun ResetPasswordScreen(navController: NavController, prefilledEmail: String = "", authViewModel: AuthViewModel = viewModel()) {
    var email by remember { mutableStateOf(prefilledEmail) }
    var isSending by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF6FBFF), Color(0xFFE7F7F9))))
        ) {
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(28.dp))

                // Logo grande
                Box(modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = "https://drive.google.com/uc?export=view&id=1i4_7hLJPgVUtrJoIiN_G0aSeq0Oe8SRT",
                        contentDescription = "Logo",
                        modifier = Modifier.size(100.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Card(modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("¿Olvidaste tu contraseña?", style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Introduce tu correo y te enviaremos un enlace para restablecerla.", color = Color.Gray)

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; errorMsg = null },
                            label = { Text("Correo electrónico") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        errorMsg?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isSending) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            PrimaryButton(text = "Enviar enlace", onClick = {
                                if (email.isBlank()) { errorMsg = "El correo no puede estar vacío"; return@PrimaryButton }
                                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { errorMsg = "Introduce un correo válido"; return@PrimaryButton }

                                isSending = true
                                authViewModel.resetPassword(email) { success, msg ->
                                    isSending = false
                                    if (success) {
                                        showSuccessDialog = true
                                    } else {
                                        errorMsg = msg ?: "Error al enviar el correo"
                                    }
                                }
                            }, modifier = Modifier.fillMaxWidth())
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
                            TextButton(onClick = { email = "" }) { Text("Limpiar") }
                        }
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(onDismissRequest = { showSuccessDialog = false; navController.popBackStack() },
            title = { Text("Correo enviado") },
            text = { Text("Si la cuenta existe, recibirás un correo con instrucciones para restablecer la contraseña. Revisa la carpeta SPAM si no lo ves.") },
            confirmButton = { Button(onClick = { showSuccessDialog = false; navController.popBackStack() }) { Text("Aceptar") } },
            dismissButton = { TextButton(onClick = { showSuccessDialog = false }) { Text("Cerrar") } }
        )
    }
}
