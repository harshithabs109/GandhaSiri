package com.example.gandha_siri.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TreeDao {

    @Insert
    fun insert(tree: Tree)

    @Query("SELECT * FROM Tree ORDER BY createdAtMillis DESC")
    fun getAllTrees(): List<Tree>

    @Query("SELECT * FROM Tree WHERE id = :id LIMIT 1")
    fun getTreeById(id: Int): Tree?

    @Query("SELECT COUNT(*) FROM Tree")
    fun getTreeCount(): Int

    @Update
    fun update(tree: Tree)

    @Delete
    fun delete(tree: Tree)
}
