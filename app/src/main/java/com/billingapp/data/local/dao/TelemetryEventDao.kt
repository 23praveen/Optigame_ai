package com.billingapp.data.local.dao

import androidx.room.*
import com.billingapp.data.local.entity.TelemetryEventEntity

@Dao
interface TelemetryEventDao {
    
    @Query("SELECT * FROM telemetry_events WHERE isUploaded = 0 ORDER BY timestamp ASC LIMIT :limit")
    suspend fun getPendingEvents(limit: Int = 100): List<TelemetryEventEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: TelemetryEventEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<TelemetryEventEntity>)
    
    @Query("UPDATE telemetry_events SET isUploaded = 1, uploadedAt = :uploadTime WHERE id IN (:eventIds)")
    suspend fun markAsUploaded(eventIds: List<Long>, uploadTime: Long)
    
    @Query("DELETE FROM telemetry_events WHERE isUploaded = 1 AND uploadedAt < :beforeTime")
    suspend fun deleteOldUploadedEvents(beforeTime: Long)
    
    @Query("SELECT COUNT(*) FROM telemetry_events WHERE isUploaded = 0")
    suspend fun getPendingEventCount(): Int
}
