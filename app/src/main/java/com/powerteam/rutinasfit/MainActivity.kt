package com.powerteam.rutinasfit

import android.os.Bundle
import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.powerteam.rutinasfit.navigation.NavGraph
import com.powerteam.rutinasfit.ui.theme.RutinasFitTheme
import com.powerteam.rutinasfit.viewmodel.AuthViewModel
import com.powerteam.rutinasfit.component.BottomBar
import com.powerteam.rutinasfit.component.SideDrawer
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Instalamos un handler global temporal para capturar excepciones no manejadas
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("UncaughtException", "Unhandled exception on thread ${thread.name}", throwable)
            // Guardar stacktrace en un archivo interno para que el usuario lo pueda recuperar
            try {
                val traceFile = java.io.File(filesDir, "crash.log")
                val sw = java.io.StringWriter()
                val pw = java.io.PrintWriter(sw)
                throwable.printStackTrace(pw)
                val entry = "=== ${java.time.Instant.now()} ===\n${sw}\n"
                traceFile.appendText(entry)
                android.util.Log.d("UncaughtException", "wrote crash log to ${traceFile.absolutePath}")
            } catch (e: Exception) {
                android.util.Log.e("UncaughtException", "failed to write crash file", e)
            }

            // mostramos un toast en el hilo principal para informar al usuario (debug)
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                android.widget.Toast.makeText(this, "Error inesperado — crash.log guardado en archivos de la app", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check with debug provider
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
        // Crear canal de notificaciones
        com.powerteam.rutinasfit.notification.RoutineNotificationHelper.createNotificationChannel(this)
        enableEdgeToEdge()
        setContent {
            RutinasFitTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // Nombre del usuario desde Firebase
                val userName = authViewModel.currentUserName.collectAsState(initial = "Usuario")
                val photoUrl by authViewModel.profilePhotoUrl.collectAsState()

                // Mostrar drawer y bottom bar solo cuando la ruta actual sea `home`
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                // Mostrar elementos de navegación para las pantallas del panel (incluye `safe_home` temporal)
                val panelRoutes = setOf("home", "safe_home", "rutinas", "comidas", "perfil", "edit_profile", "routine_detail", "leg_routine_detail", "friday_leg_routine_detail", "back_biceps_detail", "shoulders_detail", "arms_abs_detail", "chest_triceps_shoulder_detail")
                val showNavElements = currentRoute in panelRoutes

                // Refrescar nombre del usuario al entrar a pantallas del panel
                // (por si acaba de completar el onboarding y guardó su nombre)
                LaunchedEffect(currentRoute) {
                    if (currentRoute in panelRoutes) {
                        authViewModel.refreshUserName()
                    }
                }

                if (showNavElements) {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            SideDrawer(
                                userName = userName.value,
                                userImageRes = R.drawable.ic_profile,
                                photoUrl = photoUrl
                            ) { index ->
                                try {
                                    when (index) {
                                        0 -> navController.navigate("perfil") { launchSingleTop = true }
                                        1 -> navController.navigate("comidas") { launchSingleTop = true }
                                        2 -> navController.navigate("rutinas") { launchSingleTop = true }
                                        3 -> { /* ajustes — pendiente */ }
                                        4 -> { /* soporte — pendiente */ }
                                        5 -> {
                                            authViewModel.logout()
                                            navController.navigate("login") {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "drawer navigation failed for index=$index", e)
                                }
                                scope.launch { drawerState.close() }
                            }
                        }
                    ) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),

                            topBar = {
                                CenterAlignedTopAppBar(
                                    title = { Text("RutinasFit", color = androidx.compose.ui.graphics.Color(0xFF222222)) },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = androidx.compose.ui.graphics.Color.White,
                                        navigationIconContentColor = androidx.compose.ui.graphics.Color(0xFF222222),
                                        actionIconContentColor = androidx.compose.ui.graphics.Color(0xFF222222)
                                    ),
                                    navigationIcon = {
                                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                            Icon(
                                                imageVector = Icons.Filled.Menu,
                                                contentDescription = "Abrir menú"
                                            )
                                        }
                                    }
                                )
                            },

                            bottomBar = {
                                BottomBar(currentRoute = currentRoute) { index ->
                                    try {
                                        when (index) {
                                            0 -> navController.navigate("home") { launchSingleTop = true; popUpTo("home") { inclusive = true } }
                                            1 -> navController.navigate("rutinas") { launchSingleTop = true }
                                            2 -> navController.navigate("comidas") { launchSingleTop = true }
                                            3 -> navController.navigate("perfil") { launchSingleTop = true }
                                        }
                                    } catch (e: Exception) {
                                        Log.e(TAG, "bottom bar navigation failed for index=$index", e)
                                    }
                                }
                            }

                        ) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding)) {
                                NavGraph(navController = navController, userName = userName.value, photoUrl = photoUrl, onLogout = {
                                    authViewModel.logout()
                                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                                })
                            }
                        }
                    }
                } else {
                    // Sin drawer ni bottom bar: pantalla de login/registro/onboarding
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            NavGraph(navController = navController, userName = userName.value, photoUrl = photoUrl, onLogout = {
                                authViewModel.logout()
                                navController.navigate("login") { popUpTo(0) { inclusive = true } }
                            })
                        }
                    }
                }

            }
        }
    }
}


