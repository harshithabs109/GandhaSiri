package com.example.gandha_siri.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = [Index(value = ["treeTagId"], unique = true)])
data class Tree(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val treeTagId: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val girthCm: Float,
    val ageYears: Int = 0,
    val photoUri: String,
    val createdAtMillis: Long,
    val legalStatus: String = "Registered",
    val healthStatus: String = "Healthy",
    val hostTree: String = "",
    val lastCareDateMillis: Long = 0L,
    val isSyncPending: Boolean = true
)
