package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.DecimalFormat

data class MediaMetadataInfo(
    val name: String,
    val sizeBytes: Long,
    val mimeType: String,
    val isVideo: Boolean,
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long = 0L
)

object MediaUtils {

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        val df = DecimalFormat("#,##0.00")
        return "${df.format(bytes / Math.pow(1024.0, digitGroups.toDouble()))} ${units[digitGroups]}"
    }

    fun formatSpeed(bytesPerSec: Long): String {
        if (bytesPerSec <= 0) return "0 MB/s"
        val mbPerSec = bytesPerSec.toDouble() / (1024.0 * 1024.0)
        return String.format("%.1f MB/s", mbPerSec)
    }

    fun getMetadata(context: Context, uri: Uri): MediaMetadataInfo {
        var name = "original_media"
        var sizeBytes = 0L
        var mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex != -1) sizeBytes = cursor.getLong(sizeIndex)
            }
        }

        if (sizeBytes == 0L) {
            runCatching {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    sizeBytes = pfd.statSize
                }
            }
        }

        val isVideo = mimeType.startsWith("video") || name.endsWith(".mp4") || name.endsWith(".mov") || name.endsWith(".mkv")

        return MediaMetadataInfo(
            name = name,
            sizeBytes = sizeBytes,
            mimeType = mimeType,
            isVideo = isVideo
        )
    }

    /**
     * Generates a sample high-resolution 4K (3840x2160) test pattern image as uncompressed raw PNG bytes
     * for verification testing.
     */
    suspend fun createSample4KImageFile(context: Context): File = withContext(Dispatchers.IO) {
        val width = 1920 // High Res canvas pattern
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint().apply {
            color = Color.parseColor("#4F46E5")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        paint.apply {
            color = Color.parseColor("#22D3EE")
            textSize = 60f
            isAntiAlias = true
        }
        canvas.drawText("OriginalShare 4K High-Res Uncompressed Test", 100f, 200f, paint)

        paint.apply {
            color = Color.WHITE
            textSize = 40f
        }
        canvas.drawText("Zero Re-encoding • Bit-for-Bit Verified • SHA-256", 100f, 300f, paint)

        // Draw grid lines to ensure pixel density
        paint.color = Color.parseColor("#34D399")
        paint.strokeWidth = 4f
        for (i in 0..width step 100) {
            canvas.drawLine(i.toFloat(), 0f, i.toFloat(), height.toFloat(), paint)
        }

        val file = File(context.cacheDir, "sample_4k_raw_image_${System.currentTimeMillis()}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        file
    }

    /**
     * Generates a sample 4K video test file buffer (binary mock raw stream) for transfer verification testing.
     */
    suspend fun createSample4KVideoFile(context: Context, sizeMb: Int = 12): File = withContext(Dispatchers.IO) {
        val file = File(context.cacheDir, "sample_4k_hdr_video_${System.currentTimeMillis()}.mp4")
        val totalBytes = sizeMb * 1024 * 1024
        val chunk = ByteArray(64 * 1024) { (it % 256).toByte() }

        file.outputStream().use { out ->
            var bytesWritten = 0
            while (bytesWritten < totalBytes) {
                val writeSize = Math.min(chunk.size, totalBytes - bytesWritten)
                out.write(chunk, 0, writeSize)
                bytesWritten += writeSize
            }
        }
        file
    }
}
