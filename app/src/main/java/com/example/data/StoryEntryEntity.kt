package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "story_entries")
data class StoryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pageNumber: Int = 1,
    val dateMs: Long = System.currentTimeMillis(),
    val createdMs: Long = System.currentTimeMillis(),
    val lastEditedMs: Long = System.currentTimeMillis(),
    val dateString: String = "",
    val dayOfWeek: String = "",
    val timeString: String = "",
    val title: String = "",
    val content: String = "",
    val locationName: String = "Dhaka, Bangladesh",
    val latitude: Double? = 23.8103,
    val longitude: Double? = 90.4125,
    val mood: String = "Peaceful",
    val weather: String = "Sunny",
    val signatureType: String = "TYPED", // "TYPED" or "HANDWRITTEN"
    val signatureText: String = "Ismail",
    val signaturePathData: String = "", // JSON points for touch signature
    val photoUris: String = "",
    val tags: String = "",
    val isBookmarked: Boolean = false,
    val bookmarkColor: String = "RED",
    val inkColor: String = "BLACK",
    val paperTheme: String = "CLASSIC",
    val voiceRecordingUri: String = "",
    val voiceDurationSec: Int = 0,
    val drawingPathData: String = "",
    val highlightsJson: String = "",
    val isDeleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val isPinned: Boolean = false
)
