package com.example.mobileproject.model

import android.graphics.Bitmap
import com.example.mobileproject.base.Completion
import com.google.firebase.Firebase
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.storage
import java.io.ByteArrayOutputStream

class FirebaseStorageModel {

    private val storage = Firebase.storage

    fun uploadUserImage(image: Bitmap, userId: String, completion: Completion<String?>) {
        val storageRef = storage.reference
        val imagesUserRef = storageRef.child("images/users/$userId.jpg")
        uploadImage(image, imagesUserRef, completion)
    }

    fun uploadPlaceImage(image: Bitmap, placeId: String, completion: Completion<String?>) {
        val storageRef = storage.reference
        val imagesPlaceRef = storageRef.child("images/places/$placeId.jpg")
        uploadImage(image, imagesPlaceRef, completion)
    }

    private fun uploadImage(image: Bitmap, ref: StorageReference, completion: Completion<String?>) {
        val baos = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        val uploadTask = ref.putBytes(data)
        uploadTask.addOnFailureListener {
            completion(null)
        }.addOnSuccessListener { _ ->
            ref.downloadUrl.addOnSuccessListener { uri ->
                completion(uri.toString())
            }.addOnFailureListener {
                completion(null)
            }
        }
    }
}
