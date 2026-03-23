package com.example.mobileproject.repository.users

import android.content.Context
import android.graphics.Bitmap
import com.example.mobileproject.base.Completion
import com.example.mobileproject.dao.AppLocalDb
import com.example.mobileproject.model.FirebaseAuthModel
import com.example.mobileproject.model.FirebaseModel
import com.example.mobileproject.model.FirebaseStorageModel
import com.example.mobileproject.model.User
import java.util.concurrent.Executors

class UserRepository(context: Context) {
    private val firebaseAuthModel = FirebaseAuthModel()
    private val firebaseModel = FirebaseModel()
    private val firebaseStorageModel = FirebaseStorageModel()
    private val localDb = AppLocalDb.getDatabase(context)
    private val executor = Executors.newSingleThreadExecutor()

    fun signup(email: String, password: String, completion: (String?, String?) -> Unit) {
        firebaseAuthModel.signup(email, password, completion)
    }

    fun login(email: String, password: String, completion: (String?, String?) -> Unit) {
        firebaseAuthModel.login(email, password, completion)
    }

    fun logout() {
        firebaseAuthModel.logout()
    }

    fun isUserLoggedIn(): Boolean {
        return firebaseAuthModel.isUserLoggedIn()
    }

    fun getCurrentUserId(): String? {
        return firebaseAuthModel.getCurrentUserId()
    }

    fun getUser(id: String, completion: Completion<User?>) {
        // 1. Try to get from local DB
        executor.execute {
            val localUser = localDb.userDao().getUserById(id)
            if (localUser != null) {
                completion(localUser)
            }
            
            // 2. Fetch from Firebase to update/get if not in local
            firebaseModel.getUser(id) { firebaseUser ->
                if (firebaseUser != null) {
                    executor.execute {
                        localDb.userDao().insert(firebaseUser)
                        completion(firebaseUser)
                    }
                } else if (localUser == null) {
                    completion(null)
                }
            }
        }
    }

    fun addUser(user: User, completion: Completion<Boolean>) {
        firebaseModel.addUser(user) { success ->
            if (success) {
                executor.execute {
                    localDb.userDao().insert(user)
                }
            }
            completion(success)
        }
    }

    fun uploadUserImage(image: Bitmap, userId: String, completion: Completion<String?>) {
        firebaseStorageModel.uploadUserImage(image, userId, completion)
    }
}
