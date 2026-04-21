package com.example.smarthouse.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ImageUtils {

    fun saveImageToCache(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val cacheFile = File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
            FileOutputStream(cacheFile).use { output ->
                inputStream.copyTo(output)
            }
            cacheFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun getAvatarPath(context: Context, userId: String): String {
        return File(context.filesDir, "avatars/$userId.jpg").absolutePath
    }
}