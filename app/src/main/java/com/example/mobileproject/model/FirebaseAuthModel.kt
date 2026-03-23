package com.example.mobileproject.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class FirebaseAuthModel {

    private var auth: FirebaseAuth = Firebase.auth

    fun signup(email: String, password: String, completion: (String?, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email.trim(), password.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    completion(auth.currentUser?.uid, null)
                } else {
                    completion(null, task.exception?.localizedMessage)
                }
            }
    }

    fun login(email: String, password: String, completion: (String?, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email.trim(), password.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    completion(auth.currentUser?.uid, null)
                } else {
                    completion(null, task.exception?.localizedMessage)
                }
            }
    }

    fun logout() {
        auth.signOut()
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
}
