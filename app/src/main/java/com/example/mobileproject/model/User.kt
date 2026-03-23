package com.example.mobileproject.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val profileImageUrl: String = ""
) {
    companion object {
        const val COLLECTION = "users"
        const val ID = "id"
        const val NAME = "name"
        const val PROFILE_IMAGE_URL = "profileImageUrl"

        fun fromJson(json: Map<String, Any>): User {
            val id = json[ID] as? String ?: ""
            val name = json[NAME] as? String ?: ""
            val profileImageUrl = json[PROFILE_IMAGE_URL] as? String ?: ""
            return User(id, name, profileImageUrl)
        }
    }

    val json: Map<String, Any>
        get() = hashMapOf(
            ID to id,
            NAME to name,
            PROFILE_IMAGE_URL to profileImageUrl
        )
}
