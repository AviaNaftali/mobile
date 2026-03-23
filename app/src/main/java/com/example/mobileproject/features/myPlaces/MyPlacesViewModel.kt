package com.example.mobileproject.features.myPlaces

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.mobileproject.base.Completion
import com.example.mobileproject.model.Place
import com.example.mobileproject.repository.places.PlaceRepository
import com.example.mobileproject.repository.users.UserRepository

class MyPlacesViewModel(application: Application) : AndroidViewModel(application) {
    private val placeRepository = PlaceRepository(application)
    private val userRepository = UserRepository(application)
    val myPlaces = MutableLiveData<List<Place>>()

    fun fetchMyPlaces() {
        val currentUserId = userRepository.getCurrentUserId()
        if (currentUserId != null) {
            placeRepository.getPlacesByAuthor(currentUserId) { list ->
                myPlaces.postValue(list)
            }
        }
    }

    fun deletePlace(placeId: String, completion: Completion<Boolean>) {
        placeRepository.getPlace(placeId) { place ->
            if (place != null) {
                placeRepository.deletePlace(place) { success ->
                    if (success) {
                        fetchMyPlaces()
                    }
                    completion(success)
                }
            } else {
                completion(false)
            }
        }
    }
}
