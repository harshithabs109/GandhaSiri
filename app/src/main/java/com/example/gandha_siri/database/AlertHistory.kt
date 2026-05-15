package com.example.gandha_siri.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AlertHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val message: String,
    val latitude: Double,
    val longitude: Double,
    val contactCount: Int,
    val sentAtMillis: Long
)
