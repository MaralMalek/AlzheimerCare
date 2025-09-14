package com.example.loginapp.database

import com.example.loginapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object UserRepository {

    fun saveUserToFirebase(user: User, onResult: (Boolean, String?) -> Unit) {
        val auth = FirebaseAuth.getInstance()
        val userId = auth.currentUser?.uid

        if (userId != null) {
            val ref = FirebaseDatabase.getInstance().getReference("users").child(userId)
            ref.setValue(user)
                .addOnSuccessListener { onResult(true, null) }
                .addOnFailureListener { onResult(false, it.message) }
        } else {
            onResult(false, "User not authenticated")
        }
    }
}
