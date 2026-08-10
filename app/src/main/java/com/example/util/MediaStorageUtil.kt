package com.example.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageUtil {

    /**
     * Copies selected photo from content URI to app internal storage directory (files/diary_photos)
     * Returns the absolute path of the saved file or original URI if copy fails.
     */
    fun savePhotoToLocalAppStorage(context: Context, uri: Uri): String {
        return try {
            val photosDir = File(context.filesDir, "diary_photos").apply {
                if (!exists()) mkdirs()
            }
            val fileName = "photo_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
            val destFile = File(photosDir, fileName)
            
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0) {
                destFile.absolutePath
            } else {
                uri.toString()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            uri.toString()
        }
    }

    /**
     * Splits comma-separated photo URIs or file paths into a clean List<String>.
     */
    fun splitPhotoUris(photoUrisStr: String): List<String> {
        if (photoUrisStr.isBlank()) return emptyList()
        return photoUrisStr.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    /**
     * Joins list of photo URIs/paths into a single comma-separated string for Room persistence.
     */
    fun joinPhotoUris(uris: List<String>): String {
        return uris.filter { it.isNotBlank() }.joinToString(",")
    }
}
