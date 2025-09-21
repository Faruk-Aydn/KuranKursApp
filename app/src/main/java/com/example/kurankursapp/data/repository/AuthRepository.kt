package com.example.kurankursapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val isLoggedInFlow: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser != null)
        }
        auth.addAuthStateListener(listener)
        // İlk değer
        trySend(auth.currentUser != null)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun login(email: String, password: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { if (cont.isActive) cont.resume(Result.success(Unit)) }
                .addOnFailureListener { e -> if (cont.isActive) cont.resume(Result.failure(e)) }
        }

    suspend fun register(email: String, password: String, firstName: String, lastName: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val user = result.user
                    val uid = user?.uid
                    val displayName = listOf(firstName.trim(), lastName.trim()).filter { it.isNotEmpty() }.joinToString(" ")

                    fun completeSuccess() {
                        // İstenilen davranış: kullanıcı kayıt olduktan sonra manuel giriş yapmalı.
                        auth.signOut()
                        if (cont.isActive) cont.resume(Result.success(Unit))
                    }

                    if (uid == null) {
                        completeSuccess()
                        return@addOnSuccessListener
                    }

                    // 1) Profil displayName güncelle
                    val profileUpdate = UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName.ifBlank { null })
                        .build()
                    user.updateProfile(profileUpdate)
                        .addOnCompleteListener {
                            // 2) Firestore 'users' koleksiyonuna yaz
                            val data = mapOf(
                                "uid" to uid,
                                "email" to email.trim(),
                                "firstName" to firstName.trim(),
                                "lastName" to lastName.trim(),
                                "displayName" to displayName,
                                "createdAt" to com.google.firebase.Timestamp.now()
                            )
                            db.collection("users").document(uid).set(data)
                                .addOnSuccessListener { completeSuccess() }
                                .addOnFailureListener { e -> if (cont.isActive) cont.resume(Result.failure(e)) }
                        }
                        .addOnFailureListener { e -> if (cont.isActive) cont.resume(Result.failure(e)) }
                }
                .addOnFailureListener { e -> if (cont.isActive) cont.resume(Result.failure(e)) }
        }

    fun logout() {
        auth.signOut()
    }
}
