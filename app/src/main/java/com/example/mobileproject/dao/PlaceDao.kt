package com.example.mobileproject.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mobileproject.model.Place

@Dao
interface PlaceDao {
    @Query("SELECT * FROM Place ORDER BY createdAt DESC")
    fun getAll(): List<Place>

    @Query("SELECT * FROM Place WHERE authorId = :authorId ORDER BY createdAt DESC")
    fun getByAuthor(authorId: String): List<Place>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(vararg places: Place)

    @Delete
    fun delete(place: Place)

    @Query("DELETE FROM Place WHERE id = :id")
    fun deleteById(id: String)
}
