package com.powerteam.rutinasfit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.powerteam.rutinasfit.ui.screen.HomeScreen
import com.powerteam.rutinasfit.ui.screen.RoutineDetailScreen
import com.powerteam.rutinasfit.ui.screen.RoutinesScreen
import com.powerteam.rutinasfit.ui.screen.MealsScreen
import com.powerteam.rutinasfit.ui.screen.ProfileScreen
import com.powerteam.rutinasfit.ui.screen.auth.LoginScreen
import com.powerteam.rutinasfit.ui.screen.auth.RegisterScreen
import com.powerteam.rutinasfit.ui.screen.profile.UserInfoScreen
import com.powerteam.rutinasfit.ui.screen.profile.GoalMethodScreen
import com.powerteam.rutinasfit.ui.screen.profile.TargetWeightScreen
import com.powerteam.rutinasfit.ui.screen.profile.GenerateRoutineScreen
import com.powerteam.rutinasfit.ui.screen.auth.ResetPasswordScreen
import com.powerteam.rutinasfit.ui.screen.LegRoutineDetailScreen
import com.powerteam.rutinasfit.ui.screen.BackBicepsDetailScreen
import com.powerteam.rutinasfit.ui.screen.ShouldersDetailScreen
import com.powerteam.rutinasfit.ui.screen.ArmsAbsDetailScreen
import com.powerteam.rutinasfit.ui.screen.ChestTricepsShoulderScreen
import com.powerteam.rutinasfit.ui.screen.EditProfileScreen
import com.powerteam.rutinasfit.viewmodel.OnboardingViewModel
import com.powerteam.rutinasfit.viewmodel.StepCounterViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NavGraph(navController: NavHostController, userName: String = "", photoUrl: String? = null, onLogout: () -> Unit = {}) {
    // ViewModel compartido para todo el flujo de onboarding
    val onboardingViewModel: OnboardingViewModel = viewModel()
    // ViewModel de podómetro (AndroidViewModel, vive en el scope de la actividad)
    val stepCounterViewModel: StepCounterViewModel = viewModel()

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") {
            com.powerteam.rutinasfit.ui.screen.auth.WelcomeScreen(navController = navController)
        }
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("register") {
            RegisterScreen(navController = navController)
        }
        composable(
            route = "reset_password?email={email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            ResetPasswordScreen(navController = navController, prefilledEmail = email)
        }
        composable("user_info") {
            UserInfoScreen(navController = navController, viewModel = onboardingViewModel)
        }
        composable("goal_method") {
            GoalMethodScreen(navController = navController, viewModel = onboardingViewModel)
        }
        composable("target_weight") {
            TargetWeightScreen(navController = navController, viewModel = onboardingViewModel)
        }
        composable("generate_routine") {
            GenerateRoutineScreen(navController = navController, viewModel = onboardingViewModel)
        }
        /* ── Pantallas principales (BottomBar) ── */
        composable("home") {
            HomeScreen(navController = navController, userName = userName, photoUrl = photoUrl, stepCounterViewModel = stepCounterViewModel)
        }
        composable("safe_home") {
            HomeScreen(navController = navController, userName = userName, photoUrl = photoUrl, stepCounterViewModel = stepCounterViewModel)
        }
        composable("routine_detail") {
            RoutineDetailScreen(navController = navController)
        }
        composable("leg_routine_detail") {
            LegRoutineDetailScreen(navController = navController, isFriday = false)
        }
        composable("friday_leg_routine_detail") {
            LegRoutineDetailScreen(navController = navController, isFriday = true)
        }
        composable("back_biceps_detail") {
            BackBicepsDetailScreen(navController = navController)
        }
        composable("shoulders_detail") {
            ShouldersDetailScreen(navController = navController)
        }
        composable("chest_triceps_shoulder_detail") {
            ChestTricepsShoulderScreen(navController = navController)
        }
        composable("arms_abs_detail") {
            ArmsAbsDetailScreen(navController = navController)
        }
        composable("rutinas") {
            RoutinesScreen(navController = navController)
        }
        composable("comidas") {
            MealsScreen()
        }
        composable("perfil") {
            ProfileScreen(onLogout = onLogout, onEditProfile = {
                navController.navigate("edit_profile")
            })
        }
        composable("edit_profile") {
            EditProfileScreen(navController = navController)
        }
    }
}