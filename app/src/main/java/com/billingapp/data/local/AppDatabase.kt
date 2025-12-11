package com.billingapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.billingapp.data.local.converter.MapConverter
import com.billingapp.data.local.converter.StringListConverter
import com.billingapp.data.local.dao.GameProfileDao
import com.billingapp.data.local.dao.TelemetryEventDao
import com.billingapp.data.local.entity.GameProfileEntity
import com.billingapp.data.local.entity.TelemetryEventEntity

@Database(
    entities = [
        GameProfileEntity::class,
        TelemetryEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class, MapConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameProfileDao(): GameProfileDao
    abstract fun telemetryEventDao(): TelemetryEventDao
}
