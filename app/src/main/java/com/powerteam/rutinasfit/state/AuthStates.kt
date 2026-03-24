package com.powerteam.rutinasfit.state

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class RegisterState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class UserInfoState(
    val displayName: String = "",
    val weight: String = "",
    val height: String = "",
    val age: String = "",
    val sex: String = "",
    val activityLevel: String = "",
    val mainGoal: String = "",
    val injuries: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class OnboardingState(
    val healthGoal: String = "",
    val method: String = "",
    val targetWeight: String = "",
    val activityLevel: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)