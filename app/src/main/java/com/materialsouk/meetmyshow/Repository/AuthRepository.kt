// repository/AuthRepository.kt
package com.materialsouk.meetmyshow.repository

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit
import androidx.fragment.app.FragmentActivity

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // ─── Login ───────────────────────────────────────────────
    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else onResult(false, task.exception?.message ?: "Authentication failed")
            }
    }

    // ─── OTP ─────────────────────────────────────────────────
    fun sendOtp(
        phoneNumber: String,
        activity: FragmentActivity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyOtp(verificationId: String, code: String, onResult: (Boolean, String?) -> Unit) {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInWithCredential(credential, onResult)
    }

    fun signInWithCredential(credential: PhoneAuthCredential, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else onResult(false, task.exception?.message ?: "Authentication failed")
            }
    }

    // ─── Register ─────────────────────────────────────────────
    fun createUserWithEmail(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else onResult(false, task.exception?.message ?: "Registration failed")
            }
    }

    fun saveUserToFirestore(
        userId: String,
        username: String,
        email: String,
        phone: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val userData = hashMapOf<String, Any>(
            "id" to userId,
            "username" to username,
            "email_id" to email,
            "phone_no" to phone
        )
        firestore.collection("Users").document(userId).set(userData)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else {
                    auth.currentUser?.delete() // rollback giống code cũ
                    onResult(false, task.exception?.message ?: "Failed to save user data")
                }
            }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid
}