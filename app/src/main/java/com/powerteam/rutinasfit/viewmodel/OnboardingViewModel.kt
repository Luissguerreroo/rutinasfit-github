package com.powerteam.rutinasfit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerteam.rutinasfit.model.UserProfile
import com.powerteam.rutinasfit.repository.ProfileRepository
import com.powerteam.rutinasfit.state.OnboardingState
import com.powerteam.rutinasfit.state.UserInfoState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(private val profileRepository: ProfileRepository = ProfileRepository()) : ViewModel() {
    private val _userInfoState = MutableStateFlow(UserInfoState())
    val userInfoState: StateFlow<UserInfoState> = _userInfoState

    private val _onboardingState = MutableStateFlow(OnboardingState())
    val onboardingState: StateFlow<OnboardingState> = _onboardingState

    fun updateUserInfoDisplayName(displayName: String) {
        _userInfoState.value = _userInfoState.value.copy(displayName = displayName)
    }

    fun updateUserInfoWeight(weight: String) {
        _userInfoState.value = _userInfoState.value.copy(weight = weight)
    }

    fun updateUserInfoHeight(height: String) {
        _userInfoState.value = _userInfoState.value.copy(height = height)
    }

    fun updateUserInfoAge(age: String) {
        _userInfoState.value = _userInfoState.value.copy(age = age)
    }

    fun updateUserInfoActivityLevel(activityLevel: String) {
        _userInfoState.value = _userInfoState.value.copy(activityLevel = activityLevel)
    }

    fun updateUserInfoMainGoal(mainGoal: String) {
        _userInfoState.value = _userInfoState.value.copy(mainGoal = mainGoal)
    }

    fun updateUserInfoInjuries(injuries: String) {
        _userInfoState.value = _userInfoState.value.copy(injuries = injuries)
    }

    fun updateUserInfoSex(sex: String) {
        _userInfoState.value = _userInfoState.value.copy(sex = sex)
    }

    fun updateHealthGoal(healthGoal: String) {
        _onboardingState.value = _onboardingState.value.copy(healthGoal = healthGoal)
    }

    fun updateMethod(method: String) {
        _onboardingState.value = _onboardingState.value.copy(method = method)
    }

    fun updateTargetWeight(targetWeight: String) {
        _onboardingState.value = _onboardingState.value.copy(targetWeight = targetWeight)
    }

    fun updateActivityLevel(activityLevel: String) {
        _onboardingState.value = _onboardingState.value.copy(activityLevel = activityLevel)
    }

    fun saveProfile(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val userInfo = _userInfoState.value
        val onboarding = _onboardingState.value

        val weight = userInfo.weight.toIntOrNull()
        val height = userInfo.height.toIntOrNull()
        val age = userInfo.age.toIntOrNull()
        val targetWeight = onboarding.targetWeight.toIntOrNull()

        if (weight == null || height == null || age == null || targetWeight == null) {
            onError("Datos inválidos")
            return
        }

        val profile = UserProfile(
            displayName = userInfo.displayName,
            weight = weight,
            height = height,
            age = age,
            sex = userInfo.sex,
            activityLevel = userInfo.activityLevel,
            mainGoal = userInfo.mainGoal,
            healthGoal = onboarding.healthGoal,
            method = onboarding.method,
            targetWeight = targetWeight,
            injuries = userInfo.injuries.ifBlank { null },
            createdAt = System.currentTimeMillis()
        )

        _onboardingState.value = onboarding.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val result = profileRepository.saveUserProfile(profile)
            if (result.isSuccess) {
                _onboardingState.value = onboarding.copy(isLoading = false)
                onSuccess()
            } else {
                _onboardingState.value = onboarding.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message)
                onError(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }

    fun clearError() {
        _onboardingState.value = _onboardingState.value.copy(errorMessage = null)
    }
}