package com.example.mobileproject.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

@Entity
data class Place(
    @PrimaryKey val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val category: String = "",
    val authorId: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val COLLECTION = "places"
        const val ID = "id"
        const val TITLE = "title"
        const val DESCRIPTION = "description"
        const val IMAGE_URL = "imageUrl"
        const val CATEGORY = "category"
        const val AUTHOR_ID = "authorId"
        const val CREATED_AT = "createdAt"

        fun fromJson(json: Map<String, Any>): Place {
            val id = json[ID] as? String ?: ""
            val title = json[TITLE] as? String ?: ""
            val description = json[DESCRIPTION] as? String ?: ""
            val imageUrl = json[IMAGE_URL] as? String ?: ""
            val category = json[CATEGORY] as? String ?: ""
            val authorId = json[AUTHOR_ID] as? String ?: ""
            
            val timestamp = json[CREATED_AT] as? Timestamp
            val createdAt = timestamp?.toDate()?.time ?: System.currentTimeMillis()
            
            return Place(id, title, description, imageUrl, category, authorId, createdAt)
        }
    }

    val json: Map<String, Any>
        get() = hashMapOf(
            ID to id,
            TITLE to title,
            DESCRIPTION to description,
            IMAGE_URL to imageUrl,
            CATEGORY to category,
            AUTHOR_ID to authorId,
            CREATED_AT to FieldValue.serverTimestamp()
        )
}
