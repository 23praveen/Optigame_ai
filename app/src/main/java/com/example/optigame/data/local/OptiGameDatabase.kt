package com.example.optigame.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.optigame.data.model.Game

@Database(
    entities = [Game::class],
    version = 1,
    exportSchema = false
)
abstract class OptiGameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    
    companion object {
        @Volatile
        private var INSTANCE: OptiGameDatabase? = null
        
        fun getDatabase(context: Context): OptiGameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OptiGameDatabase::class.java,
                    "optigame_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}