package com.example.mobileproject.features.signup

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import com.example.mobileproject.base.Completion
import com.example.mobileproject.model.User
import com.example.mobileproject.repository.users.UserRepository

class SignupViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    fun signup(email: String, password: String, completion: (String?, String?) -> Unit) {
        userRepository.signup(email, password, completion)
    }

    fun uploadUserImage(image: Bitmap, userId: String, completion: Completion<String?>) {
        userRepository.uploadUserImage(image, userId, completion)
    }

    fun addUser(user: User, completion: Completion<Boolean>) {
        userRepository.addUser(user, completion)
    }
}
