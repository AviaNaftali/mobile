package com.example.mobileproject.features.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.mobileproject.repository.users.UserRepository

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    fun login(email: String, password: String, completion: (String?, String?) -> Unit) {
        userRepository.login(email, password, completion)
    }
}
