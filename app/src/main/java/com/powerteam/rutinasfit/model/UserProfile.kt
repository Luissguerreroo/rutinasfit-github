package com.powerteam.rutinasfit.model

data class UserProfile(
    val displayName: String = "",
    val weight: Int,
    val height: Int,
    val age: Int,
    val sex: String,
    val activityLevel: String,
    val mainGoal: String,
    val healthGoal: String,
    val method: String,
    val targetWeight: Int,
    val injuries: String?,
    val createdAt: Long
)

enum class ActivityLevel(val displayName: String, val description: String) {
    PRINCIPIANTE("Principiante", "Poco o nada de ejercicio"),
    INTERMEDIO("Intermedio", "3–5 días por semana"),
    AVANZADO("Avanzado", "6–7 días por semana")
}

enum class HealthGoal(val displayName: String) {
    LOSE_FAT("Perder grasa"),
    MAINTAIN_WEIGHT("Mantener peso"),
    GAIN_MUSCLE("Ganar masa muscular")
}

enum class MainGoal(val displayName: String) {
    LOSE_WEIGHT("Perder peso"),
    MAINTAIN_WEIGHT("Mantener peso"),
    GAIN_WEIGHT("Ganar masa muscular")
}

enum class Method(val displayName: String, val description: String) {
    NUTRITION_PLAN("Necesito un plan nutricional", "Enfocado en alimentación saludable"),
    CALORIE_COUNTING("Necesito contar mis calorías", "Seguimiento preciso de ingesta calórica"),
    MONITORING("Sé qué comer y solo quiero monitorear", "Herramientas de seguimiento sin planes estrictos"),
    COMPLETE_PLAN("Necesito un plan completo (nutrición + ejercicios)", "Enfoque integral de salud y fitness")
}