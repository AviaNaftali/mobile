package com.example.mobileproject.repository.places

import android.content.Context
import android.graphics.Bitmap
import com.example.mobileproject.base.Completion
import com.example.mobileproject.dao.AppLocalDb
import com.example.mobileproject.model.FirebaseModel
import com.example.mobileproject.model.FirebaseStorageModel
import com.example.mobileproject.model.Place
import java.util.concurrent.Executors

class PlaceRepository(context: Context) {
    private val firebaseModel = FirebaseModel()
    private val firebaseStorageModel = FirebaseStorageModel()
    private val localDb = AppLocalDb.getDatabase(context)
    private val executor = Executors.newSingleThreadExecutor()

    fun addPlace(place: Place, completion: Completion<Boolean>) {
        firebaseModel.addPlace(place) { success ->
            if (success) {
                executor.execute {
                    localDb.placeDao().insert(place)
                }
            }
            completion(success)
        }
    }

    fun getPlace(id: String, completion: Completion<Place?>) {
        executor.execute {
            val localPlace = localDb.placeDao().getAll().find { it.id == id }
            if (localPlace != null) {
                completion(localPlace)
            }
            
            firebaseModel.getPlace(id) { firebasePlace ->
                if (firebasePlace != null) {
                    executor.execute {
                        localDb.placeDao().insert(firebasePlace)
                        completion(firebasePlace)
                    }
                } else if (localPlace == null) {
                    completion(null)
                }
            }
        }
    }

    fun getAllPlaces(completion: Completion<List<Place>>) {
        // 1. Get from local
        executor.execute {
            val localPlaces = localDb.placeDao().getAll()
            completion(localPlaces)
            
            // 2. Fetch from Firebase and update local
            firebaseModel.getAllPlaces { firebasePlaces ->
                executor.execute {
                    localDb.placeDao().insert(*firebasePlaces.toTypedArray())
                    completion(firebasePlaces)
                }
            }
        }
    }

    fun getPlacesByAuthor(authorId: String, completion: Completion<List<Place>>) {
        executor.execute {
            val localPlaces = localDb.placeDao().getByAuthor(authorId)
            completion(localPlaces)
            
            firebaseModel.getPlacesByAuthor(authorId) { firebasePlaces ->
                executor.execute {
                    localDb.placeDao().insert(*firebasePlaces.toTypedArray())
                    completion(firebasePlaces)
                }
            }
        }
    }

    fun deletePlace(place: Place, completion: Completion<Boolean>) {
        firebaseModel.deletePlace(place.id) { success ->
            if (success) {
                executor.execute {
                    localDb.placeDao().delete(place)
                }
            }
            completion(success)
        }
    }

    fun uploadPlaceImage(image: Bitmap, placeId: String, completion: Completion<String?>) {
        firebaseStorageModel.uploadPlaceImage(image, placeId, completion)
    }
}
