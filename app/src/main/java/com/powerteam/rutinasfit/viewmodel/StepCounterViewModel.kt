package com.powerteam.rutinasfit.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

data class StepCounterState(
    val todaySteps: Int = 0,
    val distanceKm: Float = 0f,
    val caloriesBurned: Int = 0,
    val goalSteps: Int = 10_000,
    val isAvailable: Boolean = false,
    val lastUpdated: String = ""
)

class StepCounterViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    companion object {
        private const val TAG = "StepCounterVM"
        private const val PREFS_NAME = "step_counter_prefs"
        private const val KEY_INITIAL_STEPS = "initial_sensor_steps"
        private const val KEY_SAVED_DATE = "saved_date"
        private const val KEY_MANUAL_STEPS = "manual_steps"
        private const val AVERAGE_STRIDE_M = 0.762f   // ~76 cm stride length
        private const val CALORIES_PER_STEP = 0.04f    // average estimate
    }

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(StepCounterState())
    val state: StateFlow<StepCounterState> = _state

    private var initialSensorSteps: Int = -1
    private var todayDate: String = LocalDate.now().toString()

    init {
        checkAndResetDay()
        if (stepSensor != null) {
            _state.value = _state.value.copy(isAvailable = true)
            startListening()
            Log.d(TAG, "Step counter sensor available")
        } else {
            Log.w(TAG, "Step counter sensor NOT available — using manual mode")
            // Cargar pasos manuales
            val manualSteps = prefs.getInt(KEY_MANUAL_STEPS, 0)
            updateSteps(manualSteps)
        }
    }

    /** Verifica si cambió el día y resetea los contadores */
    private fun checkAndResetDay() {
        val today = LocalDate.now().toString()
        val savedDate = prefs.getString(KEY_SAVED_DATE, "") ?: ""

        if (savedDate != today) {
            // Nuevo día → resetear
            prefs.edit()
                .putString(KEY_SAVED_DATE, today)
                .putInt(KEY_INITIAL_STEPS, -1)
                .putInt(KEY_MANUAL_STEPS, 0)
                .apply()
            initialSensorSteps = -1
            todayDate = today
            updateSteps(0)
            Log.d(TAG, "New day detected, reset steps")
        } else {
            initialSensorSteps = prefs.getInt(KEY_INITIAL_STEPS, -1)
            todayDate = savedDate
        }
    }

    fun startListening() {
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalSensorSteps = event.values[0].toInt()

            // El sensor devuelve pasos acumulados desde el último boot
            if (initialSensorSteps < 0) {
                initialSensorSteps = totalSensorSteps
                prefs.edit().putInt(KEY_INITIAL_STEPS, initialSensorSteps).apply()
            }

            val todaySteps = totalSensorSteps - initialSensorSteps
            updateSteps(todaySteps)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* no-op */ }

    /** Permite al usuario agregar pasos manualmente */
    fun addManualSteps(steps: Int) {
        if (steps <= 0) return
        val currentManual = prefs.getInt(KEY_MANUAL_STEPS, 0)
        val newManual = currentManual + steps
        prefs.edit().putInt(KEY_MANUAL_STEPS, newManual).apply()

        val sensorSteps = if (initialSensorSteps >= 0) {
            // Si tenemos sensor, calculamos los pasos del sensor
            _state.value.todaySteps - currentManual + newManual
        } else {
            newManual
        }
        updateSteps(sensorSteps)
    }

    /** Permite al usuario agregar km manualmente (convierte a pasos) */
    fun addManualKm(km: Float) {
        if (km <= 0f) return
        val stepsFromKm = ((km * 1000f) / AVERAGE_STRIDE_M).toInt()
        addManualSteps(stepsFromKm)
    }

    private fun updateSteps(steps: Int) {
        val safeSteps = steps.coerceAtLeast(0)
        val distanceKm = (safeSteps * AVERAGE_STRIDE_M) / 1000f
        val calories = (safeSteps * CALORIES_PER_STEP).toInt()

        val now = java.time.LocalTime.now()
        val timeStr = String.format("%02d:%02d", now.hour, now.minute)

        _state.value = _state.value.copy(
            todaySteps = safeSteps,
            distanceKm = distanceKm,
            caloriesBurned = calories,
            lastUpdated = timeStr
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }
}
