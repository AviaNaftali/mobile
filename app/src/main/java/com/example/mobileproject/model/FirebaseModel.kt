package com.example.mobileproject.model

import android.graphics.Bitmap
import com.example.mobileproject.base.Completion
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import java.io.ByteArrayOutputStream

class FirebaseModel {

    private val db = Firebase.firestore
    private val storage = Firebase.storage

    fun addUser(user: User, completion: Completion<Boolean>) {
        db.collection(User.COLLECTION)
            .document(user.id)
            .set(user.json)
            .addOnCompleteListener {
                completion(it.isSuccessful)
            }
    }

    fun getUser(id: String, completion: Completion<User?>) {
        db.collection(User.COLLECTION)
            .document(id)
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null && task.result!!.data != null) {
                    completion(User.fromJson(task.result!!.data!!))
                } else {
                    completion(null)
                }
            }
    }

    fun addPlace(place: Place, completion: Completion<Boolean>) {
        db.collection(Place.COLLECTION)
            .document(place.id)
            .set(place.json)
            .addOnCompleteListener {
                completion(it.isSuccessful)
            }
    }

    fun getPlace(id: String, completion: Completion<Place?>) {
        db.collection(Place.COLLECTION)
            .document(id)
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null && task.result!!.data != null) {
                    completion(Place.fromJson(task.result!!.data!!))
                } else {
                    completion(null)
                }
            }
    }

    fun deletePlace(placeId: String, completion: Completion<Boolean>) {
        db.collection(Place.COLLECTION)
            .document(placeId)
            .delete()
            .addOnCompleteListener {
                completion(it.isSuccessful)
            }
    }

    fun uploadImage(folderName: String, name: String, bitmap: Bitmap, completion: Completion<String?>) {
        val storageRef = storage.reference
        val imageRef = storageRef.child("$folderName/$name.jpg")

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        val uploadTask = imageRef.putBytes(data)
        uploadTask.addOnFailureListener {
            completion(null)
        }.addOnSuccessListener { _ ->
            imageRef.downloadUrl.addOnSuccessListener { uri ->
                completion(uri.toString())
            }
        }
    }

    fun getAllPlaces(completion: Completion<List<Place>>) {
        db.collection(Place.COLLECTION)
            .get()
            .addOnCompleteListener { task ->
                val list = mutableListOf<Place>()
                if (task.isSuccessful) {
                    for (json in task.result!!) {
                        val place = Place.fromJson(json.data)
                        list.add(place)
                    }
                }
                completion(list)
            }
    }

    fun getPlacesByAuthor(authorId: String, completion: Completion<List<Place>>) {
        db.collection(Place.COLLECTION)
            .whereEqualTo(Place.AUTHOR_ID, authorId)
            .get()
            .addOnCompleteListener { task ->
                val list = mutableListOf<Place>()
                if (task.isSuccessful) {
                    for (json in task.result!!) {
                        val place = Place.fromJson(json.data)
                        list.add(place)
                    }
                }
                completion(list)
            }
    }
}
