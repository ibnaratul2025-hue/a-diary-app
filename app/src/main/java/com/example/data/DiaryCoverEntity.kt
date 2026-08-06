package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_cover")
data class DiaryCoverEntity(
    @PrimaryKey val id: Int = 1,
    val title: String = "MY DIARY",
    val ownerName: String = "Ismail Ibna Ratul",
    val startDate: String = "Since 2026",
    val quote: String = "This book contains my life.",
    val coverTheme: String = "LEATHER_DARK", // LEATHER_DARK, BURGUNDY, ROYAL_BLUE, FOREST_GREEN
    val customPhotoUri: String? = null
)
