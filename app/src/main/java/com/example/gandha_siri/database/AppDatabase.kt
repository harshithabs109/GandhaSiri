package com.example.gandha_siri.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Tree::class, Contact::class, AlertHistory::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun treeDao(): TreeDao
    abstract fun contactDao(): ContactDao
    abstract fun alertHistoryDao(): AlertHistoryDao
}
