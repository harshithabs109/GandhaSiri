package com.example.gandha_siri.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AlertHistoryDao {
    @Insert
    fun insert(alertHistory: AlertHistory)

    @Query("SELECT * FROM AlertHistory ORDER BY sentAtMillis DESC")
    fun getAllAlerts(): List<AlertHistory>

    @Query("SELECT COUNT(*) FROM AlertHistory")
    fun getAlertCount(): Int
}
