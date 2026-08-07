package com.example.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream

object GallerySaver {

    suspend fun saveToDevice(
        context: Context,
        inputStream: InputStream,
        fileName: String,
        mimeType: String
    ): Uri? = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    if (mimeType.startsWith("video")) Environment.DIRECTORY_MOVIES + "/OriginalShare"
                    else Environment.DIRECTORY_PICTURES + "/OriginalShare"
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val collection = if (mimeType.startsWith("video")) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

            val uri = context.contentResolver.insert(collection, contentValues)
                ?: return@withContext null

            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    inputStream.copyTo(out)
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(uri, contentValues, null, null)
                uri
            } catch (e: Exception) {
                e.printStackTrace()
                context.contentResolver.delete(uri, null, null)
                null
            }
        } else {
            val targetDir = File(
                Environment.getExternalStoragePublicDirectory(
                    if (mimeType.startsWith("video")) Environment.DIRECTORY_MOVIES
                    else Environment.DIRECTORY_PICTURES
                ),
                "OriginalShare"
            )
            if (!targetDir.exists()) targetDir.mkdirs()

            val targetFile = File(targetDir, fileName)
            try {
                targetFile.outputStream().use { out ->
                    inputStream.copyTo(out)
                }
                Uri.fromFile(targetFile)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}
