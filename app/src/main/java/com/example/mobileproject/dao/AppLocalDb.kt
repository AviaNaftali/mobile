package com.example.mobileproject.dao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.mobileproject.model.Place
import com.example.mobileproject.model.User

@Database(entities = [User::class, Place::class], version = 1)
abstract class AppLocalDbRepository : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun placeDao(): PlaceDao
}

object AppLocalDb {
    private var db: AppLocalDbRepository? = null

    fun getDatabase(context: Context): AppLocalDbRepository {
        return db ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppLocalDbRepository::class.java,
                "spotly_db"
            ).fallbackToDestructiveMigration().build()
            db = instance
            instance
        }
    }
}
