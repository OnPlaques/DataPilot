package com.datapilot.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.datapilot.database.entities.NotificationEntity

@Dao
interface NotificationDao {
    @Insert
    suspend fun insert(notification: NotificationEntity)

    @Query("SELECT * FROM notifications WHERE isSynced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedNotifications(): List<NotificationEntity>

    @Update
    suspend fun update(notification: NotificationEntity)
    
    @Query("UPDATE notifications SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)
    
    @Query("DELETE FROM notifications WHERE timestamp < :olderThan")
    suspend fun deleteOldNotifications(olderThan: Long)
}
