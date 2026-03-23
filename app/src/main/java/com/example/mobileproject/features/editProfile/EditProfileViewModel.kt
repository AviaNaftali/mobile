package com.example.mobileproject.features.editProfile

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.mobileproject.base.Completion
import com.example.mobileproject.model.User
import com.example.mobileproject.repository.users.UserRepository
import com.google.firebase.auth.FirebaseAuth

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {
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

    fun updateProfile(name: String, bitmap: Bitmap?, completion: Completion<Boolean>) {
        val currentUserId = userRepository.getCurrentUserId() ?: return completion(false)
        
        if (bitmap != null) {
            userRepository.uploadUserImage(bitmap, currentUserId) { url ->
                val updatedUser = User(id = currentUserId, name = name, profileImageUrl = url ?: userData.value?.profileImageUrl ?: "")
                userRepository.addUser(updatedUser, completion)
            }
        } else {
            val updatedUser = User(id = currentUserId, name = name, profileImageUrl = userData.value?.profileImageUrl ?: "")
            userRepository.addUser(updatedUser, completion)
        }
    }
}
