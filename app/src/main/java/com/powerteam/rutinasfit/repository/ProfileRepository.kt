package com.powerteam.rutinasfit.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.powerteam.rutinasfit.model.UserProfile
import kotlinx.coroutines.tasks.await

class ProfileRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /**
     * Guarda el perfil del usuario directamente en users/{uid}
     * Y también en la subcollección profile/info por compatibilidad
     */
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Usuario no autenticado")
            // Si el usuario escribió un nombre, actualizarlo en Firebase Auth
            val nameToSave = profile.displayName.ifBlank { auth.currentUser?.displayName ?: "" }
            if (nameToSave.isNotBlank()) {
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(nameToSave)
                    .build()
                auth.currentUser?.updateProfile(profileUpdates)?.await()
            }

            val profileData = mapOf(
                "displayName" to nameToSave,
                "weight" to profile.weight,
                "height" to profile.height,
                "age" to profile.age,
                "sex" to profile.sex,
                "activityLevel" to profile.activityLevel,
                "mainGoal" to profile.mainGoal,
                "healthGoal" to profile.healthGoal,
                "method" to profile.method,
                "targetWeight" to profile.targetWeight,
                "injuries" to profile.injuries,
                "createdAt" to profile.createdAt,
                "email" to (auth.currentUser?.email ?: "")
            )
            // Guardar en documento principal: users/{uid}
            db.collection("users").document(userId).set(profileData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lee el perfil del usuario desde users/{uid}
     */
    suspend fun getUserProfile(): Result<UserProfile> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Usuario no autenticado")
            val snap = db.collection("users").document(userId).get().await()
            if (!snap.exists()) throw Exception("Perfil no encontrado")
            val data = snap.data ?: throw Exception("Datos vacíos")
            val profile = UserProfile(
                weight = (data["weight"] as? Number)?.toInt() ?: 0,
                height = (data["height"] as? Number)?.toInt() ?: 0,
                age = (data["age"] as? Number)?.toInt() ?: 0,
                sex = data["sex"] as? String ?: "",
                activityLevel = data["activityLevel"] as? String ?: "",
                mainGoal = data["mainGoal"] as? String ?: "",
                healthGoal = data["healthGoal"] as? String ?: "",
                method = data["method"] as? String ?: "",
                targetWeight = (data["targetWeight"] as? Number)?.toInt() ?: 0,
                injuries = data["injuries"] as? String,
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L
            )
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Guarda una rutina semanal en users/{uid}/rutinas/current
     * Sobrescribe la rutina anterior en lugar de crear documentos nuevos.
     */
    suspend fun saveWeeklyRoutine(routineData: Map<String, Any>): Result<String> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Usuario no autenticado")
            db.collection("users").document(userId)
                .collection("rutinas")
                .document("current")
                .set(routineData)
                .await()
            Result.success("current")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene todas las rutinas semanales del usuario
     */
    suspend fun getWeeklyRoutines(): Result<List<Map<String, Any>>> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Usuario no autenticado")
            val snap = db.collection("users").document(userId)
                .collection("rutinas")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            val routines = snap.documents.mapNotNull { doc ->
                doc.data?.plus("id" to doc.id)
            }
            Result.success(routines)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene la rutina más reciente del usuario.
     * Primero busca el documento fijo "current", si no existe busca el más reciente.
     */
    suspend fun getLatestRoutine(): Result<Map<String, Any>?> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Usuario no autenticado")

            // 1) Intentar leer documento fijo "current"
            val currentDoc = db.collection("users").document(userId)
                .collection("rutinas")
                .document("current")
                .get()
                .await()

            if (currentDoc.exists() && currentDoc.data != null) {
                val routine = currentDoc.data!!.plus("id" to currentDoc.id)
                return Result.success(routine)
            }

            // 2) Fallback: buscar documentos antiguos (por si aún no migró)
            val snap = try {
                db.collection("users").document(userId)
                    .collection("rutinas")
                    .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .await()
            } catch (e: Exception) {
                db.collection("users").document(userId)
                    .collection("rutinas")
                    .get()
                    .await()
            }
            val doc = snap.documents.firstOrNull()
            val routine = doc?.data?.plus("id" to doc.id)
            Result.success(routine)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hasUserProfile(userId: String): Boolean {
        return try {
            val snap = db.collection("users").document(userId).get().await()
            snap.exists()
        } catch (e: Exception) {
            false
        }
    }
}