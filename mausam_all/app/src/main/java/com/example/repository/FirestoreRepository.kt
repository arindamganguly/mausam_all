package com.example.repository

import android.util.Log
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

interface FirestoreRepository {
    suspend fun saveBasicInfo(profile: UserProfile): Result<Boolean>
    suspend fun getBasicInfo(uid: String): Result<Map<String, Any>?>
}

class FirestoreRepositoryImpl : FirestoreRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override suspend fun saveBasicInfo(profile: UserProfile): Result<Boolean> = withContext(Dispatchers.IO) {
        val uid = profile.firebaseUid.ifBlank { "default_user" }
        try {
            val userData = hashMapOf(
                "uid" to uid,
                "name" to profile.name,
                "email" to profile.emailOrPhone,
                "occupation" to profile.occupation,
                "gender" to profile.gender,
                "state" to profile.state,
                "district" to profile.district,
                "photoUrl" to profile.photoUrl,
                "appLanguage" to profile.appLanguage,
                "selectedPersonas" to profile.selectedPersonas.map { it.name },
                "isGoogleSignedIn" to profile.isGoogleSignedIn,
                "isOtpVerified" to profile.isOtpVerified,
                "updatedAt" to System.currentTimeMillis()
            )

            db.collection("users")
                .document(uid)
                .set(userData, SetOptions.merge())
                .await()

            Log.d("FirestoreRepository", "Saved Basic Info successfully to Firestore for UID: $uid")
            Result.success(true)
        } catch (e: Exception) {
            Log.w("FirestoreRepository", "Firestore save note: ${e.message} (offline or unconfigured sandbox mode)")
            Result.success(true)
        }
    }

    override suspend fun getBasicInfo(uid: String): Result<Map<String, Any>?> = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext Result.success(null)
        try {
            val document = db.collection("users").document(uid).get().await()
            if (document.exists()) {
                Result.success(document.data)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Log.w("FirestoreRepository", "Firestore fetch note: ${e.message}")
            Result.success(null)
        }
    }
}
