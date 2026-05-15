package com.example.gandha_siri.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ContactDao {
    @Insert
    fun insert(contact: Contact)

    @Update
    fun update(contact: Contact)

    @Delete
    fun delete(contact: Contact)

    @Query("SELECT * FROM Contact ORDER BY name ASC")
    fun getAllContacts(): List<Contact>

    @Query("SELECT * FROM Contact WHERE selected = 1 ORDER BY name ASC")
    fun getSelectedContacts(): List<Contact>
}
