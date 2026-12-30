package com.example.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Copies a zero-permission Android Photo Picker URI into app-internal storage
 * so the image remains readable across app restarts without broad storage permissions.
 */
object LocalImageHelper {
    suspend fun copyPickedImageToInternal(
        context: Context,
        sourceUri: Uri,
        fileNamePrefix: String,
    ): String? = withContext(Dispatchers.IO) {
        try {
            val safePrefix = fileNamePrefix.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(40)
            val dir = File(context.filesDir, "user_media").apply { mkdirs() }
            val destFile = File(dir, "${safePrefix}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(destFile).toString()
        } catch (_: Exception) {
            null
        }
    }
}
