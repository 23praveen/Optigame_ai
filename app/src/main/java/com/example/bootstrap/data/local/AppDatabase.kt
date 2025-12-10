package com.example.bootstrap.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.bootstrap.data.local.dao.SampleDao
import com.example.bootstrap.data.local.entity.SampleEntity

@Database(
    entities = [SampleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sampleDao(): SampleDao

    companion object {
        const val NAME = "bootstrap-db"
    }
}
