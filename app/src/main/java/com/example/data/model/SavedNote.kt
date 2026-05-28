package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_notes")
data class SavedNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: List<String>,
    val summary: String,
    val date: String,
    val lang: String,
    val source: String
)
