package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMs: Long = System.currentTimeMillis(),
    val dateString: String = "",
    val mood: String = "😊 আনন্দিত",
    val optionalNote: String = "",
    val linkedStoryId: Long? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)
