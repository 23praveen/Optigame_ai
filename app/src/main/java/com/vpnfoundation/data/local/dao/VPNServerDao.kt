package com.vpnfoundation.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vpnfoundation.data.model.VPNServer
import kotlinx.coroutines.flow.Flow

@Dao
interface VPNServerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: VPNServer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServers(servers: List<VPNServer>)

    @Update
    suspend fun updateServer(server: VPNServer)

    @Delete
    suspend fun deleteServer(server: VPNServer)

    @Query("SELECT * FROM vpn_servers WHERE id = :id")
    suspend fun getServerById(id: String): VPNServer?

    @Query("SELECT * FROM vpn_servers")
    fun getAllServers(): Flow<List<VPNServer>>

    @Query("SELECT * FROM vpn_servers ORDER BY latency ASC, sortIndex ASC")
    fun getAllServersSortedByLatency(): Flow<List<VPNServer>>

    @Query("SELECT * FROM vpn_servers WHERE country = :country")
    suspend fun getServersByCountry(country: String): List<VPNServer>

    @Query("SELECT * FROM vpn_servers WHERE isOnline = 1")
    fun getOnlineServers(): Flow<List<VPNServer>>

    @Query("UPDATE vpn_servers SET latency = :latency, lastLatencyUpdate = :timestamp WHERE id = :serverId")
    suspend fun updateLatency(serverId: String, latency: Int, timestamp: Long)

    @Query("DELETE FROM vpn_servers")
    suspend fun clearAll()
}
