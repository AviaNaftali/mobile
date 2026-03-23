package com.example.mobileproject.features.addPost

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import com.example.mobileproject.base.Completion
import com.example.mobileproject.model.Place
import com.example.mobileproject.repository.places.PlaceRepository
import com.example.mobileproject.repository.users.UserRepository
import java.util.UUID

class AddPostViewModel(application: Application) : AndroidViewModel(application) {
    private val placeRepository = PlaceRepository(application)
    private val userRepository = UserRepository(application)

    fun addPlace(title: String, description: String, category: String, bitmap: Bitmap?, completion: Completion<Boolean>) {
        val authorId = userRepository.getCurrentUserId() ?: return completion(false)
        val placeId = UUID.randomUUID().toString()

        if (bitmap != null) {
            placeRepository.uploadPlaceImage(bitmap, placeId) { url ->
                val place = Place(
                    id = placeId,
                    title = title,
                    description = description,
                    category = category,
                    imageUrl = url ?: "",
                    authorId = authorId
                )
                placeRepository.addPlace(place, completion)
            }
        } else {
            val place = Place(
                id = placeId,
                title = title,
                description = description,
                category = category,
                imageUrl = "",
                authorId = authorId
            )
            placeRepository.addPlace(place, completion)
        }
    }
}
