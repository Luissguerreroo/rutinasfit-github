package com.powerteam.rutinasfit.ui.screen.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.powerteam.rutinasfit.viewmodel.AuthViewModel
import com.powerteam.rutinasfit.component.GoogleButton
import com.powerteam.rutinasfit.component.PrimaryButton
import com.powerteam.rutinasfit.R
import androidx.compose.ui.res.painterResource

// `fixedTextColor` se gestiona dentro de la Composable para respetar el tema (claro/oscuro)

/**
 * Comprueba conectividad de red (Wi‑Fi / celular / ethernet).
 * Devuelve true si hay conectividad disponible.
 */
private fun isNetworkAvailable(context: Context): Boolean {
    try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        val network = cm?.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    } catch (e: Exception) {
        return false
    }
}

@Composable
fun LoginScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    val loginState by authViewModel.loginState.collectAsState()

    // Estado para mostrar/ocultar contraseña
    var passwordVisible by remember { mutableStateOf(false) }

    // Forzar un esquema de colores claro (mantener fondo verdecito como en la pantalla de bienvenida)
    val forcedColors = lightColorScheme()

    MaterialTheme(colorScheme = forcedColors) {
        // Usar color de texto acorde al scheme (oscuro sobre fondo claro)
        val fixedTextColor = MaterialTheme.colorScheme.onBackground

    val context = LocalContext.current
    // estado de conectividad (se puede refrescar con el botón)
    var isOnline by remember { mutableStateOf(isNetworkAvailable(context)) }
    val refreshNetwork = { isOnline = isNetworkAvailable(context) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val account = GoogleSignIn.getSignedInAccountFromIntent(result.data).result
        account?.idToken?.let { token ->
            authViewModel.signInWithGoogle(token) { success ->
                if (success) {
                    // Verificar si el usuario ya tiene perfil en Firestore
                    authViewModel.checkProfileExists { hasProfile ->
                        try {
                            if (hasProfile) {
                                navController.navigate("safe_home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            } else {
                                // Usuario nuevo con Google → llevar a "Sobre Ti"
                                navController.navigate("user_info") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("LoginScreen", "Navigation after Google sign-in failed", e)
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                    // Degradado verdecito similar a la pantalla de bienvenida
                    Brush.verticalGradient(listOf(Color(0xFFDFF7E6), Color(0xFFBFECC0)))
                ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Logo circular
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier.size(120.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text("¡Bienvenido", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = fixedTextColor)
        Text("Accede a tu cuenta para continuar.", style = MaterialTheme.typography.bodyMedium, color = fixedTextColor.copy(alpha = 0.85f))

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = loginState.email,
                    onValueChange = { authViewModel.updateLoginEmail(it) },
                    label = { Text("Correo electrónico", color = Color(0xFF555555)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF222222),
                        unfocusedTextColor = Color(0xFF222222),
                        cursorColor = Color(0xFF0EA5A4),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color(0xFF0EA5A4),
                        unfocusedBorderColor = Color(0xFFBDBDBD)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = loginState.password,
                    onValueChange = { authViewModel.updateLoginPassword(it) },
                    label = { Text("Contraseña", color = Color(0xFF555555)) },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                tint = Color(0xFF0EA5A4)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF222222),
                        unfocusedTextColor = Color(0xFF222222),
                        cursorColor = Color(0xFF0EA5A4),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color(0xFF0EA5A4),
                        unfocusedBorderColor = Color(0xFFBDBDBD)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        val encoded = try { java.net.URLEncoder.encode(loginState.email, "UTF-8") } catch (e: Exception) { "" }
                        val route = if (encoded.isNotBlank()) "reset_password?email=$encoded" else "reset_password"
                        try {
                            navController.navigate(route)
                        } catch (e: Exception) {
                            android.util.Log.e("LoginScreen", "navigate to reset_password failed", e)
                        }
                    }) {
                        Text("Restablecer contraseña", color = Color(0xFF0EA5A4))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (loginState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    PrimaryButton(text = "INICIAR SESIÓN", onClick = {
                        android.util.Log.d("LoginScreen", "login button clicked email=${loginState.email}")
                        if (!isOnline) {
                            // muestra aviso inmediato si no hay conexión
                            android.widget.Toast.makeText(context, "Sin conexión: comprueba tu Internet", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            authViewModel.login {
                                android.util.Log.d("LoginScreen", "login.onSuccess invoked")
                                try {
                                    navController.navigate("safe_home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("LoginScreen", "Navigation to safe_home failed", e)
                                }
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth())
                }

                Spacer(modifier = Modifier.height(12.dp))

                GoogleButton(onClick = {
                    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(context.getString(com.powerteam.rutinasfit.R.string.default_web_client_id))
                        .requestEmail()
                        .build()
                    val googleSignInClient = GoogleSignIn.getClient(context, gso)
                    launcher.launch(googleSignInClient.signInIntent)
                }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("¿No tienes cuenta? ", color = Color(0xFF222222))
                    TextButton(onClick = { navController.navigate("register") }) {
                        Text("Regístrate", color = Color(0xFF0EA5A4))
                    }
                }

                loginState.errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                // Cuando hay error de red, ofrecemos botones para reintentar o verificar conexión
                if (loginState.errorMessage?.contains("Error de red") == true) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        TextButton(onClick = {
                            if (!isOnline) {
                                android.widget.Toast.makeText(context, "Sin conexión: comprueba tu red antes de reintentar", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                authViewModel.login {
                                    try { navController.navigate("safe_home") { popUpTo("login") { inclusive = true } } } catch (_: Exception) {}
                                }
                            }
                        }) { Text("Reintentar") }

                        Spacer(modifier = Modifier.width(12.dp))

                        TextButton(onClick = { refreshNetwork() }) { Text("Comprobar conexión") }
                    }
                }

                // Mostrar estado de conectividad cuando esté desconectado
                if (!isOnline) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Sin conexión — algunas funciones estarán deshabilitadas.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }
        }

        // Debug UI removed — app is stable; kept small spacer for layout spacing
        Spacer(modifier = Modifier.height(12.dp))
    }

    } // cierre MaterialTheme
}