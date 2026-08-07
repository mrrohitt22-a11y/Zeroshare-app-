package com.example.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

object ChecksumCalculator {

    suspend fun computeSha256(byteArray: ByteArray): String = withContext(Dispatchers.Default) {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(byteArray)
        hash.joinToString("") { "%02x".format(it) }
    }

    suspend fun computeSha256(inputStream: InputStream): String = withContext(Dispatchers.IO) {
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(64 * 1024) // 64 KB chunk
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } finally {
            inputStream.close()
        }
    }

    suspend fun computeSha256(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open stream for Uri: $uri")
        computeSha256(inputStream)
    }

    suspend fun computeSha256(file: File): String = withContext(Dispatchers.IO) {
        computeSha256(file.inputStream())
    }
}
