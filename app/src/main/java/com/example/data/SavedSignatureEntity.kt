package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_signature")
data class SavedSignatureEntity(
    @PrimaryKey val id: Int = 1,
    val typedName: String = "Ismail",
    val signaturePathData: String = "" // JSON list of points/strokes
)
