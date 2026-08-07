package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.TransferDirection
import com.example.data.db.TransferEntity
import com.example.data.db.TransferStatus
import com.example.ui.theme.BoldOnPrimaryContainer
import com.example.ui.theme.BoldOnSecondaryContainer
import com.example.ui.theme.BoldOnSurfaceVariant
import com.example.ui.theme.BoldPrimary
import com.example.ui.theme.BoldPrimaryContainer
import com.example.ui.theme.BoldSecondaryContainer
import com.example.ui.theme.BoldSurfaceContainer
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenContainer
import com.example.util.MediaUtils

@Composable
fun TransferItemCard(
    transfer: TransferEntity,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = BoldSurfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Type Icon, File Name, Direction Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Media Type Avatar Box
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BoldPrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (transfer.mimeType.startsWith("video")) Icons.Default.Movie else Icons.Default.Image,
                        contentDescription = null,
                        tint = BoldOnPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transfer.fileName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (transfer.direction == TransferDirection.SENT) "To ${transfer.recipientName}" else "From ${transfer.senderName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BoldOnSurfaceVariant
                    )
                }

                // Direction / Status Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when (transfer.status) {
                        TransferStatus.COMPLETED -> VerifiedGreenContainer
                        TransferStatus.UPLOADING, TransferStatus.DOWNLOADING -> BoldPrimaryContainer
                        else -> BoldSecondaryContainer
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (transfer.direction == TransferDirection.SENT) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (transfer.status == TransferStatus.COMPLETED) VerifiedGreen else BoldPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (transfer.status) {
                                TransferStatus.COMPLETED -> "Verified Saved"
                                TransferStatus.UPLOADING -> "Uploading..."
                                TransferStatus.DOWNLOADING -> "Downloading..."
                                TransferStatus.PENDING -> "Ready"
                                TransferStatus.EXPIRED -> "Expired"
                                TransferStatus.FAILED -> "Failed"
                                TransferStatus.UPLOADED -> "Uploaded"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (transfer.status == TransferStatus.COMPLETED) VerifiedGreen else BoldPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // File Specs & SHA-256 Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BoldSecondaryContainer
                    ) {
                        Text(
                            text = "ORIGINAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = BoldOnSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = MediaUtils.formatFileSize(transfer.fileSize),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = BoldOnSurfaceVariant
                    )
                }
                ChecksumBadge(
                    sha256Hash = transfer.sha256Checksum,
                    isVerified = transfer.isVerifiedMatch || transfer.status == TransferStatus.COMPLETED || transfer.status == TransferStatus.UPLOADED
                )
            }

            // Progress Bar if Uploading or Downloading
            if (transfer.status == TransferStatus.UPLOADING || transfer.status == TransferStatus.DOWNLOADING) {
                Spacer(modifier = Modifier.height(12.dp))
                ProgressBarWithSpeed(
                    progress = transfer.progress,
                    bytesTransferred = transfer.bytesTransferred,
                    totalSizeBytes = transfer.fileSize,
                    speedBytesPerSec = transfer.speedBytesPerSec
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Direct cloud stream • 7d auto-expiry",
                    style = MaterialTheme.typography.labelSmall,
                    color = BoldOnSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }

                    if (transfer.direction == TransferDirection.RECEIVED && transfer.status != TransferStatus.COMPLETED) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(
                            onClick = onDownload,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BoldPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download Original", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

