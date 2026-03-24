package com.powerteam.rutinasfit.viewmodel

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.powerteam.rutinasfit.repository.ProfileRepository
import com.powerteam.rutinasfit.state.LoginState
import com.powerteam.rutinasfit.state.RegisterState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val TAG = "AuthViewModel"

    private val auth = FirebaseAuth.getInstance()
    private val profileRepository = ProfileRepository()

    // ---------- ESTADO DE LOGIN Y REGISTER ----------
    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState

    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState

    // ---------- NOMBRE DEL USUARIO PARA EL DRAWER ----------
    private val _currentUserName = MutableStateFlow("Usuario")
    val currentUserName: StateFlow<String> = _currentUserName

    // ---------- FOTO DE PERFIL ----------
    private val _profilePhotoUrl = MutableStateFlow<String?>(null)
    val profilePhotoUrl: StateFlow<String?> = _profilePhotoUrl

    init {
        // Si ya hay usuario logueado al iniciar la app
        auth.currentUser?.let { user ->
            _currentUserName.value = friendlyName(user)
            // Intentar cargar displayName y photoUrl de Firestore
            loadDisplayNameFromFirestore()
            loadProfilePhotoUrl()
        }
    }

    private fun friendlyName(user: FirebaseUser): String {
        val display = user.displayName
        if (!display.isNullOrBlank()) return display
        // Extraer parte antes de @ y capitalizar
        val email = user.email ?: return "Usuario"
        return email.substringBefore("@")
            .replaceFirstChar { it.uppercase() }
    }

    private fun loadDisplayNameFromFirestore() {
        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid ?: return@launch
                val doc = FirebaseFirestore.getInstance()
                    .collection("users").document(uid).get().await()
                val fsName = doc.getString("displayName")
                if (!fsName.isNullOrBlank()) {
                    _currentUserName.value = fsName
                }
                val photoUrl = doc.getString("profilePhotoUrl")
                if (!photoUrl.isNullOrBlank()) {
                    _profilePhotoUrl.value = photoUrl
                }
            } catch (_: Exception) { /* mantener nombre actual */ }
        }
    }

    private fun loadProfilePhotoUrl() {
        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid ?: return@launch
                val doc = FirebaseFirestore.getInstance()
                    .collection("users").document(uid).get().await()
                val url = doc.getString("profilePhotoUrl")
                _profilePhotoUrl.value = url
            } catch (_: Exception) { }
        }
    }

    // ---------- SUBIR FOTO DE PERFIL ----------
    fun uploadProfilePhoto(imageUri: Uri, onComplete: (Boolean, String?) -> Unit) {
        val uid = auth.currentUser?.uid ?: run {
            callOnMainSafe("photo-no-auth") { onComplete(false, "Usuario no autenticado") }
            return
        }
        viewModelScope.launch {
            try {
                Log.d(TAG, "uploadProfilePhoto: compressing image for uid=$uid")

                val dataUri = withContext(Dispatchers.IO) {
                    // Leer la imagen, redimensionarla y convertirla a Base64
                    val context = com.google.firebase.FirebaseApp.getInstance().applicationContext
                    val inputStream = context.contentResolver.openInputStream(imageUri)
                        ?: throw Exception("No se pudo leer la imagen")
                    val originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                    inputStream.close()

                    if (originalBitmap == null) {
                        throw Exception("No se pudo decodificar la imagen")
                    }

                    // Redimensionar a máximo 256x256 para que pese poco
                    val maxSize = 256
                    val scale = minOf(maxSize.toFloat() / originalBitmap.width, maxSize.toFloat() / originalBitmap.height, 1f)
                    val width = (originalBitmap.width * scale).toInt()
                    val height = (originalBitmap.height * scale).toInt()
                    val resized = android.graphics.Bitmap.createScaledBitmap(originalBitmap, width, height, true)

                    val baos = java.io.ByteArrayOutputStream()
                    resized.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, baos)
                    val bytes = baos.toByteArray()
                    val base64String = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)

                    // Liberar bitmaps
                    if (resized !== originalBitmap) resized.recycle()
                    originalBitmap.recycle()

                    Log.d(TAG, "uploadProfilePhoto: base64 length=${base64String.length}")
                    "data:image/jpeg;base64,$base64String"
                }

                // Guardar en Firestore (ya en Main)
                FirebaseFirestore.getInstance()
                    .collection("users").document(uid)
                    .set(
                        mapOf("profilePhotoUrl" to dataUri),
                        com.google.firebase.firestore.SetOptions.merge()
                    ).await()
                Log.d(TAG, "uploadProfilePhoto: Firestore updated with base64 photo")

                _profilePhotoUrl.value = dataUri
                callOnMainSafe("photo-success") { onComplete(true, null) }
            } catch (e: Exception) {
                Log.e(TAG, "uploadProfilePhoto failed", e)
                callOnMainSafe("photo-fail") { onComplete(false, e.message ?: "Error al subir la foto") }
            }
        }
    }

    // ---------- ACTUALIZAR NOMBRE ----------
    fun updateDisplayName(newName: String, onComplete: (Boolean, String?) -> Unit) {
        val uid = auth.currentUser?.uid ?: run {
            callOnMainSafe("name-no-auth") { onComplete(false, "Usuario no autenticado") }
            return
        }
        if (newName.isBlank()) {
            callOnMainSafe("name-blank") { onComplete(false, "El nombre no puede estar vacío") }
            return
        }
        viewModelScope.launch {
            try {
                // Firebase Auth
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(newName)
                    .build()
                auth.currentUser?.updateProfile(profileUpdates)?.await()

                // Firestore (merge para que no falle si el doc no existe)
                FirebaseFirestore.getInstance()
                    .collection("users").document(uid)
                    .set(
                        mapOf("displayName" to newName),
                        com.google.firebase.firestore.SetOptions.merge()
                    ).await()

                _currentUserName.value = newName
                callOnMainSafe("name-success") { onComplete(true, null) }
            } catch (e: Exception) {
                Log.e(TAG, "updateDisplayName failed", e)
                callOnMainSafe("name-fail") { onComplete(false, e.message ?: "Error al actualizar el nombre") }
            }
        }
    }

    // ---------- ACTUALIZAR EMAIL / PASSWORD ----------
    fun updateLoginEmail(email: String) {
        _loginState.value = _loginState.value.copy(email = email)
    }

    fun updateLoginPassword(password: String) {
        _loginState.value = _loginState.value.copy(password = password)
    }

    fun updateRegisterEmail(email: String) {
        _registerState.value = _registerState.value.copy(email = email)
    }

    fun updateRegisterPassword(password: String) {
        _registerState.value = _registerState.value.copy(password = password)
    }

    fun updateRegisterConfirmPassword(confirmPassword: String) {
        _registerState.value = _registerState.value.copy(confirmPassword = confirmPassword)
    }

    // ---------- LOGIN EMAIL / PASSWORD ----------
    fun login(onSuccess: () -> Unit) {
        val state = _loginState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _loginState.value = state.copy(errorMessage = "Email y contraseña son requeridos")
            return
        }

        _loginState.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            var attempts = 0
            val maxAttempts = 3
            var lastError: Exception? = null

            while (attempts < maxAttempts) {
                try {
                    auth.signInWithEmailAndPassword(state.email, state.password).await()
                    auth.currentUser?.let { user ->
                        _currentUserName.value = friendlyName(user)
                        loadDisplayNameFromFirestore()
                    }
                    Log.d(TAG, "login success uid=${auth.currentUser?.uid} email=${auth.currentUser?.email}")
                    _loginState.value = state.copy(isLoading = false)
                    callOnMainSafe("onSuccess-login") { onSuccess() }
                    return@launch
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "login attempt ${attempts + 1} failed", e)

                    // Retry only for network issues
                    if (e is com.google.firebase.FirebaseNetworkException && attempts < maxAttempts - 1) {
                        attempts++
                        val backoffMs = (attempts * 1000L)
                        Log.d(TAG, "retrying login in ${backoffMs}ms (attempt=$attempts)")
                        kotlinx.coroutines.delay(backoffMs)
                        continue
                    }

                    // otherwise break and surface error
                    break
                }
            }

            // All retries failed or non-retriable error
            val errorToShow = lastError?.let { mapAuthExceptionToMessage(it) } ?: "Error de autenticación"
            _loginState.value = state.copy(isLoading = false, errorMessage = errorToShow)
        }
    }

    // ---------- REGISTRO ----------
    fun register(onSuccess: () -> Unit) {
        val state = _registerState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _registerState.value = state.copy(errorMessage = "Email y contraseña son requeridos")
            return
        }
        if (state.password != state.confirmPassword) {
            _registerState.value = state.copy(errorMessage = "Las contraseñas no coinciden")
            return
        }
        if (state.password.length < 6) {
            _registerState.value = state.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres")
            return
        }

        _registerState.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(state.email, state.password).await()
                auth.currentUser?.let { user ->
                    _currentUserName.value = friendlyName(user)
                }
                Log.d(TAG, "register success uid=${auth.currentUser?.uid} email=${auth.currentUser?.email}")
                _registerState.value = state.copy(isLoading = false)
                callOnMainSafe("onSuccess-register") { onSuccess() }
            } catch (e: Exception) {
                Log.e(TAG, "register failed", e)
                _registerState.value = state.copy(isLoading = false, errorMessage = mapAuthExceptionToMessage(e))
            }
        }
    }

    // ---------- LOGOUT ----------
    fun logout() {
        auth.signOut()
        _currentUserName.value = "Usuario"
    }

    // ---------- REFRESCAR NOMBRE ----------
    fun refreshUserName() {
        auth.currentUser?.let { user ->
            viewModelScope.launch {
                try {
                    user.reload().await()
                    _currentUserName.value = friendlyName(user)
                    loadDisplayNameFromFirestore()
                } catch (_: Exception) {
                    _currentUserName.value = friendlyName(user)
                }
            }
        }
    }

    // ---------- LOGIN CON GOOGLE ----------
    fun signInWithGoogle(idToken: String, onResult: (Boolean) -> Unit) {
        val state = _loginState.value
        _loginState.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                auth.currentUser?.let { user ->
                    _currentUserName.value = friendlyName(user)
                    loadDisplayNameFromFirestore()
                }
                Log.d(TAG, "google sign-in success uid=${auth.currentUser?.uid} email=${auth.currentUser?.email}")
                _loginState.value = state.copy(isLoading = false)
                callOnMainSafe("onResult-google-success") { onResult(true) }
            } catch (e: Exception) {
                Log.e(TAG, "google sign-in failed", e)
                _loginState.value = state.copy(isLoading = false, errorMessage = mapAuthExceptionToMessage(e))
                callOnMainSafe("onResult-google-fail") { onResult(false) }
            }
        }
    }

    // ---------- MAPEO DE ERRORES DE FIREBASE ----------
    private fun mapAuthExceptionToMessage(e: Exception): String {
        Log.e(TAG, "mapAuthExceptionToMessage", e)
        return when (e) {
            is FirebaseAuthInvalidCredentialsException -> "Usuario o contraseña incorrectos"
            is FirebaseAuthInvalidUserException -> "Usuario no registrado"
            is FirebaseAuthUserCollisionException -> "El correo ya está registrado"
            is FirebaseAuthWeakPasswordException -> "La contraseña es demasiado débil (mínimo 6 caracteres)"
            is com.google.firebase.FirebaseNetworkException -> "Error de red: comprueba tu conexión a Internet"
            is com.google.firebase.FirebaseTooManyRequestsException -> "Demasiados intentos. Intenta de nuevo más tarde"
            else -> e.message ?: "Error de autenticación"
        }
    }

    // ---------- VERIFICAR PERFIL EN FIRESTORE ----------
    fun checkProfileExists(onResult: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false)
            return
        }
        viewModelScope.launch {
            try {
                val exists = profileRepository.hasUserProfile(uid)
                onResult(exists)
            } catch (e: Exception) {
                Log.e(TAG, "checkProfileExists failed", e)
                onResult(false)
            }
        }
    }

    // Ejecuta un callback en el hilo principal protegiendo excepciones para evitar cerrar la app
    private fun callOnMainSafe(tagSuffix: String, block: () -> Unit) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                try {
                    block()
                } catch (e: Exception) {
                    Log.e(TAG, "callback-$tagSuffix threw", e)
                }
            } else {
                Handler(Looper.getMainLooper()).post {
                    try {
                        block()
                    } catch (e: Exception) {
                        Log.e(TAG, "callback-$tagSuffix threw (posted)", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "callOnMainSafe failed", e)
        }
    }

    // ---------- LIMPIAR ERRORES ----------
    fun clearLoginError() {
        _loginState.value = _loginState.value.copy(errorMessage = null)
    }

    fun clearRegisterError() {
        _registerState.value = _registerState.value.copy(errorMessage = null)
    }

    // ---------- UTILIDADES DE PROVEEDOR ----------
    /** true si el usuario inició sesión con email/contraseña (no Google) */
    fun isEmailPasswordUser(): Boolean {
        return auth.currentUser?.providerData?.any { it.providerId == "password" } == true
    }

    fun getCurrentUserEmail(): String? = auth.currentUser?.email

    // ---------- RESTABLECER CONTRASEÑA ----------
    fun resetPassword(email: String, onComplete: (Boolean, String?) -> Unit) {
        if (email.isBlank()) {
            onComplete(false, "El correo no puede estar vacío")
            return
        }

        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email).await()
                onComplete(true, null)
            } catch (e: Exception) {
                android.util.Log.e(TAG, "resetPassword failed", e)
                onComplete(false, mapAuthExceptionToMessage(e))
            }
        }
    }
}
