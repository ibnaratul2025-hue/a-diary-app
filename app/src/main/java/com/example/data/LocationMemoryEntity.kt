package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_memories")
data class LocationMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeName: String,
    val division: String,
    val district: String = "",
    val latitude: Double,
    val longitude: Double,
    val visitDate: String,
    val notes: String = "",
    val linkedStoryId: Long? = null,
    val photoUri: String? = null
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // "YYYY-MM-DD" or "July 26, 2026"
    val title: String,
    val category: String = "MEMORY", // "MEMORY", "MILESTONE", "NOTE"
    val notes: String = ""
)
