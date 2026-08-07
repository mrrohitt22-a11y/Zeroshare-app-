package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransferDirection {
    SENT,
    RECEIVED
}

enum class TransferStatus {
    PENDING,
    UPLOADING,
    UPLOADED,
    DOWNLOADING,
    COMPLETED,
    EXPIRED,
    FAILED
}

@Entity(tableName = "transfers")
data class TransferEntity(
    @PrimaryKey val id: String,
    val senderId: String,
    val senderName: String,
    val senderPhone: String,
    val recipientId: String,
    val recipientName: String,
    val recipientPhone: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val localUri: String? = null,
    val remoteUrl: String = "",
    val sha256Checksum: String,
    val downloadedSha256Checksum: String? = null,
    val status: TransferStatus = TransferStatus.PENDING,
    val progress: Float = 0f,
    val bytesTransferred: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val direction: TransferDirection,
    val timestamp: Long = System.currentTimeMillis(),
    val expiryTimestamp: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L), // 7 days default
    val isVerifiedMatch: Boolean = false,
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long = 0L
)
