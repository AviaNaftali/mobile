package com.example.mobileproject.features.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.mobileproject.model.User
import com.example.mobileproject.repository.users.UserRepository
import com.google.firebase.auth.FirebaseAuth

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)
    val userData = MutableLiveData<User?>()
    val userEmail = MutableLiveData<String?>()

    fun fetchUserData() {
        val currentUserId = userRepository.getCurrentUserId()
        userEmail.value = FirebaseAuth.getInstance().currentUser?.email
        
        if (currentUserId != null) {
            userRepository.getUser(currentUserId) { user ->
                userData.postValue(user)
            }
        }
    }

    fun logout() {
        userRepository.logout()
    }
}
