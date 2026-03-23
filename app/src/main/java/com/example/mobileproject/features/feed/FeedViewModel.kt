package com.example.mobileproject.features.feed

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.mobileproject.model.Place
import com.example.mobileproject.repository.places.PlaceRepository

class FeedViewModel(application: Application) : AndroidViewModel(application) {
    private val placeRepository = PlaceRepository(application)
    val places = MutableLiveData<List<Place>>()

    fun fetchAllPlaces() {
        placeRepository.getAllPlaces { list ->
            places.postValue(list)
        }
    }
}
