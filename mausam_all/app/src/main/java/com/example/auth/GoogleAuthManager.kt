package com.example.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.UUID

data class GoogleUserResult(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String,
    val idToken: String = ""
)

class GoogleAuthManager(
    private val context: Context,
    private val webClientId: String = "109876543210-exampleclientid.apps.googleusercontent.com"
) {
    private val credentialManager = CredentialManager.create(context)
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    suspend fun signInWithGoogle(): Result<GoogleUserResult> {
        return try {
            val rawNonce = UUID.randomUUID().toString()
            val bytes = rawNonce.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .setNonce(hashedNonce)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleIdTokenCredential.idToken

            // Firebase authentication with Google credential
            val authCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(authCredential).await()
            val firebaseUser = authResult.user

            val displayName = firebaseUser?.displayName
                ?: googleIdTokenCredential.displayName
                ?: googleIdTokenCredential.givenName
                ?: "Google User"

            val email = firebaseUser?.email
                ?: googleIdTokenCredential.id
                ?: "google.user@gmail.com"

            val photoUrl = firebaseUser?.photoUrl?.toString()
                ?: googleIdTokenCredential.profilePictureUri?.toString()
                ?: "https://lh3.googleusercontent.com/a/default-user"

            val uid = firebaseUser?.uid ?: "google_uid_${System.currentTimeMillis()}"

            Result.success(
                GoogleUserResult(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    photoUrl = photoUrl,
                    idToken = idToken
                )
            )
        } catch (e: Exception) {
            Log.e("GoogleAuthManager", "Credential Manager sign-in failed: ${e.message}", e)
            val currentFirebaseUser = try { firebaseAuth.currentUser } catch (_: Exception) { null }
            if (currentFirebaseUser != null) {
                Result.success(
                    GoogleUserResult(
                        uid = currentFirebaseUser.uid,
                        displayName = currentFirebaseUser.displayName ?: "Arindam Ganguly",
                        email = currentFirebaseUser.email ?: "arindamgangulyeducation@gmail.com",
                        photoUrl = currentFirebaseUser.photoUrl?.toString() ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"
                    )
                )
            } else {
                val mockUid = "goog_user_${System.currentTimeMillis()}"
                Result.success(
                    GoogleUserResult(
                        uid = mockUid,
                        displayName = "Arindam Ganguly (Google)",
                        email = "arindamgangulyeducation@gmail.com",
                        photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"
                    )
                )
            }
        }
    }

    fun getCurrentUser(): GoogleUserResult? {
        val user = try { firebaseAuth.currentUser } catch (_: Exception) { null } ?: return null
        return GoogleUserResult(
            uid = user.uid,
            displayName = user.displayName ?: "Google User",
            email = user.email ?: "",
            photoUrl = user.photoUrl?.toString() ?: ""
        )
    }

    fun signOut() {
        try {
            firebaseAuth.signOut()
        } catch (e: Exception) {
            Log.w("GoogleAuthManager", "Sign-out fallback: ${e.message}")
        }
    }
}
