package com.powerteam.rutinasfit.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.powerteam.rutinasfit.model.RoutineGenerator
import com.powerteam.rutinasfit.repository.ProfileRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class MyRoutinesState(
    val isLoading: Boolean = true,
    val weeklyPlan: RoutineGenerator.WeeklyPlan? = null,
    val selectedDayIndex: Int = 0,
    val errorMessage: String? = null,
    val objetivo: String = "",
    val nivel: String = ""
)

class MyRoutinesViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    val uiState = mutableStateOf(MyRoutinesState())

    init {
        loadRoutines()
    }

    fun loadRoutines(forceReload: Boolean = false) {
        // Si ya tenemos datos cargados y no es recarga forzada, no volver a mostrar loading
        if (!forceReload && uiState.value.weeklyPlan != null && !uiState.value.isLoading) return
        uiState.value = uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                // Verificar autenticación
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser == null) {
                    Log.e("MyRoutinesVM", "No authenticated user")
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Inicia sesión para ver tus rutinas."
                    )
                    return@launch
                }
                Log.d("MyRoutinesVM", "User authenticated: ${currentUser.uid}")

                // Intentar cargar desde Firestore con timeout de 10s
                val routineResult = withTimeoutOrNull(10_000L) {
                    profileRepository.getLatestRoutine()
                }
                Log.d("MyRoutinesVM", "Routine result: ${routineResult?.isSuccess}, data keys=${routineResult?.getOrNull()?.keys}")

                if (routineResult != null && routineResult.isSuccess && routineResult.getOrNull() != null) {
                    val data = routineResult.getOrNull()!!
                    Log.d("MyRoutinesVM", "Raw data keys: ${data.keys}, days type: ${data["days"]?.javaClass?.name}")
                    val plan = parseWeeklyPlanFromFirestore(data)

                    // Verificar que la rutina no esté desactualizada (martes sin ejercicios = vieja)
                    val isOutdated = plan != null && plan.days.any { day ->
                        day.dayName == "Martes" && day.exercises.isEmpty() && day.focus.isNotBlank() && day.focus != "Descanso" && day.focus != "Descanso activo"
                    }

                    if (plan != null && plan.days.isNotEmpty() && !isOutdated) {
                        Log.d("MyRoutinesVM", "Plan parsed: ${plan.days.size} days, obj=${plan.objetivo}, niv=${plan.nivel}")
                        uiState.value = uiState.value.copy(
                            isLoading = false,
                            weeklyPlan = plan,
                            objetivo = plan.objetivo,
                            nivel = plan.nivel
                        )
                        return@launch
                    } else {
                        Log.w("MyRoutinesVM", "Plan parse returned null, empty days, or outdated (isOutdated=$isOutdated), falling through to generation")
                    }
                } else {
                    Log.w("MyRoutinesVM", "Routine load failed or timed out: ${routineResult?.exceptionOrNull()?.message ?: "timeout"}")
                }

                // Si no hay rutina guardada, generar desde perfil del usuario
                Log.d("MyRoutinesVM", "Generating from profile...")
                val profileResult = withTimeoutOrNull(10_000L) {
                    profileRepository.getUserProfile()
                }

                if (profileResult != null && profileResult.isSuccess) {
                    val profile = profileResult.getOrNull()!!
                    Log.d("MyRoutinesVM", "Profile: goal=${profile.healthGoal}, mainGoal=${profile.mainGoal}, level=${profile.activityLevel}")
                    val plan = RoutineGenerator.generate(
                        objetivo = profile.healthGoal.ifBlank { profile.mainGoal },
                        nivel = profile.activityLevel
                    )
                    Log.d("MyRoutinesVM", "Generated plan: ${plan.days.size} days")

                    // Guardar en Firestore (fire-and-forget, no bloquear UI)
                    try {
                        val planMap = RoutineGenerator.weeklyPlanToMap(plan)
                        profileRepository.saveWeeklyRoutine(planMap)
                    } catch (e: Exception) {
                        Log.w("MyRoutinesVM", "Failed to save generated routine: ${e.message}")
                    }

                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        weeklyPlan = plan,
                        objetivo = plan.objetivo,
                        nivel = plan.nivel
                    )
                } else {
                    Log.e("MyRoutinesVM", "Profile load failed or timed out: ${profileResult?.exceptionOrNull()?.message ?: "timeout"}")
                    // Último recurso: generar rutina con valores por defecto
                    Log.d("MyRoutinesVM", "Last resort: generating default routine")
                    val defaultPlan = RoutineGenerator.generate(objetivo = "ganar músculo", nivel = "intermedio")
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        weeklyPlan = defaultPlan,
                        objetivo = defaultPlan.objetivo,
                        nivel = defaultPlan.nivel
                    )
                }
            } catch (e: Exception) {
                Log.e("MyRoutinesVM", "Unexpected error in loadRoutines", e)
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error inesperado: ${e.message}"
                )
            }
        }
    }

    fun selectDay(index: Int) {
        uiState.value = uiState.value.copy(selectedDayIndex = index)
    }

    fun regenerateRoutine() {
        uiState.value = uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                // Intentar obtener perfil del usuario
                val profileResult = withTimeoutOrNull(10_000L) {
                    profileRepository.getUserProfile()
                }

                // Determinar objetivo y nivel (desde perfil o del plan actual)
                val objetivo: String
                val nivel: String
                if (profileResult != null && profileResult.isSuccess) {
                    val profile = profileResult.getOrNull()!!
                    objetivo = profile.healthGoal.ifBlank { profile.mainGoal }
                    nivel = profile.activityLevel
                } else {
                    // Fallback: usar valores del plan actual
                    objetivo = uiState.value.objetivo.ifBlank { "ganar músculo" }
                    nivel = uiState.value.nivel.ifBlank { "intermedio" }
                    Log.w("MyRoutinesVM", "Profile load failed, using current values: obj=$objetivo, niv=$nivel")
                }

                val plan = RoutineGenerator.generate(
                    objetivo = objetivo,
                    nivel = nivel
                )

                // Guardar en Firestore (sobrescribe el documento 'current')
                try {
                    val planMap = RoutineGenerator.weeklyPlanToMap(plan)
                    profileRepository.saveWeeklyRoutine(planMap)
                } catch (e: Exception) {
                    Log.w("MyRoutinesVM", "Failed to save regenerated routine: ${e.message}")
                }

                uiState.value = uiState.value.copy(
                    isLoading = false,
                    weeklyPlan = plan,
                    selectedDayIndex = 0,
                    objetivo = plan.objetivo,
                    nivel = plan.nivel
                )
            } catch (e: Exception) {
                Log.e("MyRoutinesVM", "Error regenerating", e)
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error al regenerar rutina: ${e.message}"
                )
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseWeeklyPlanFromFirestore(data: Map<String, Any>): RoutineGenerator.WeeklyPlan? {
        return try {
            val objetivo = data["objetivo"] as? String ?: ""
            val nivel = data["nivel"] as? String ?: ""
            
            // Firestore devuelve ArrayList<HashMap>, manejar ambos tipos
            val rawDays = data["days"] ?: return null
            val daysData: List<Map<String, Any>> = when (rawDays) {
                is List<*> -> rawDays.filterIsInstance<Map<String, Any>>().ifEmpty {
                    // Intentar cast desde HashMap
                    (rawDays as? List<*>)?.mapNotNull { it as? Map<String, Any> } ?: return null
                }
                else -> return null
            }
            Log.d("MyRoutinesVM", "Parsing ${daysData.size} days from Firestore")

            val days = daysData.map { dayMap ->
                val rawExercises = dayMap["exercises"]
                val exercises = when (rawExercises) {
                    is List<*> -> rawExercises.mapNotNull { raw ->
                        val exMap = raw as? Map<String, Any> ?: return@mapNotNull null
                        RoutineGenerator.Exercise(
                            name = exMap["name"] as? String ?: "",
                            sets = (exMap["sets"] as? Number)?.toInt() ?: 0,
                            reps = exMap["reps"] as? String ?: "",
                            restSeconds = (exMap["restSeconds"] as? Number)?.toInt() ?: 0,
                            muscleGroup = exMap["muscleGroup"] as? String ?: "",
                            imageKey = exMap["imageKey"] as? String ?: ""
                        )
                    }
                    else -> emptyList()
                }

                RoutineGenerator.DayRoutine(
                    dayName = dayMap["dayName"] as? String ?: "",
                    focus = dayMap["focus"] as? String ?: "",
                    exercises = exercises,
                    durationMin = (dayMap["durationMin"] as? Number)?.toInt() ?: 0,
                    caloriesEstimate = (dayMap["caloriesEstimate"] as? Number)?.toInt() ?: 0
                )
            }

            Log.d("MyRoutinesVM", "Parsed plan: ${days.size} days, first day exercises: ${days.firstOrNull()?.exercises?.size}")
            RoutineGenerator.WeeklyPlan(objetivo = objetivo, nivel = nivel, days = days)
        } catch (e: Exception) {
            Log.e("MyRoutinesVM", "Parse error", e)
            null
        }
    }
}
