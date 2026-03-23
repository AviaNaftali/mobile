package com.example.mobileproject.features.editPost

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.mobileproject.base.Completion
import com.example.mobileproject.model.Place
import com.example.mobileproject.repository.places.PlaceRepository
import com.example.mobileproject.repository.users.UserRepository

class EditPostViewModel(application: Application) : AndroidViewModel(application) {
    private val placeRepository = PlaceRepository(application)
    private val userRepository = UserRepository(application)
    val placeData = MutableLiveData<Place?>()

    fun fetchPlaceData(placeId: String) {
        placeRepository.getPlace(placeId) { place ->
            placeData.postValue(place)
        }
    }

    fun updatePlace(placeId: String, title: String, description: String, category: String, bitmap: Bitmap?, completion: Completion<Boolean>) {
        val authorId = userRepository.getCurrentUserId() ?: return completion(false)
        
        if (bitmap != null) {
            placeRepository.uploadPlaceImage(bitmap, placeId) { url ->
                val updatedPlace = Place(
                    id = placeId,
                    title = title,
                    description = description,
                    category = category,
                    imageUrl = url ?: placeData.value?.imageUrl ?: "",
                    authorId = authorId,
                    createdAt = placeData.value?.createdAt ?: System.currentTimeMillis()
                )
                placeRepository.addPlace(updatedPlace, completion)
            }
        } else {
            val updatedPlace = Place(
                id = placeId,
                title = title,
                description = description,
                category = category,
                imageUrl = placeData.value?.imageUrl ?: "",
                authorId = authorId,
                createdAt = placeData.value?.createdAt ?: System.currentTimeMillis()
            )
            placeRepository.addPlace(updatedPlace, completion)
        }
    }
}
