// repository/UserRepository.kt
package com.materialsouk.meetmyshow.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getUserProfile(
        onSuccess: (Map<String, Any>) -> Unit,
        onError: (String) -> Unit,
        onNotLoggedIn: () -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: run { onNotLoggedIn(); return }
        firestore.collection("Users").document(uid).get()
            .addOnSuccessListener { document ->
                val data = document.data
                if (data != null) onSuccess(data)
                else onError("User data not found")
            }
            .addOnFailureListener { onError(it.localizedMessage ?: "Error") }
    }
}