package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ContactEntity
import com.example.ui.components.ChecksumBadge
import com.example.ui.theme.BoldOnPrimaryContainer
import com.example.ui.theme.BoldOnSecondaryContainer
import com.example.ui.theme.BoldOnSurfaceVariant
import com.example.ui.theme.BoldPrimary
import com.example.ui.theme.BoldPrimaryContainer
import com.example.ui.theme.BoldSecondaryContainer
import com.example.ui.theme.BoldSurfaceContainer
import com.example.ui.viewmodel.SelectedMediaItem
import com.example.util.MediaUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMediaScreen(
    selectedMedia: List<SelectedMediaItem>,
    selectedRecipient: ContactEntity?,
    contacts: List<ContactEntity>,
    onAddUris: (List<Uri>) -> Unit,
    onRemoveItem: (SelectedMediaItem) -> Unit,
    onSelectRecipient: (ContactEntity) -> Unit,
    onAddSampleImage: () -> Unit,
    onAddSampleVideo: () -> Unit,
    onSendUpload: () -> Unit
) {
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            onAddUris(uris)
        }
    }

    val totalSizeBytes = selectedMedia.sumOf { it.metadata.sizeBytes }
    val formattedTotalSize = MediaUtils.formatFileSize(totalSizeBytes)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Original Share",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Expressive Section Header
            item {
                Text(
                    text = "SELECTED MEDIA",
                    style = MaterialTheme.typography.labelMedium,
                    color = BoldPrimary
                )
            }

            // Giant Display Metric Header
            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (selectedMedia.isEmpty()) "0" else formattedTotalSize.split(" ").firstOrNull() ?: "0",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (selectedMedia.isEmpty()) "MB" else formattedTotalSize.split(" ").getOrNull(1) ?: "MB",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${selectedMedia.size} file(s) selected • Bit-perfect byte preservation",
                        style = MaterialTheme.typography.bodyLarge,
                        color = BoldOnSurfaceVariant
                    )
                }
            }

            // Media Picker Slot or List
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = BoldSurfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Large Gallery Pick Button with Expressive Styling
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(BoldPrimaryContainer.copy(alpha = 0.5f))
                                .clickable { pickerLauncher.launch("*/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(BoldPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Pick Original Files",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = BoldOnPrimaryContainer
                                    )
                                    Text(
                                        text = "Uncompressed direct storage stream",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BoldOnSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Test Asset Shortcuts
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onAddSampleImage,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+ 4K Image", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = onAddSampleVideo,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+ 4K Video", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Selected Items Cards
            items(selectedMedia, key = { it.uri.toString() }) { mediaItem ->
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = BoldSurfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BoldPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mediaItem.metadata.isVideo) Icons.Default.VideoLibrary else Icons.Default.Image,
                                contentDescription = null,
                                tint = BoldOnPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mediaItem.metadata.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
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
                                    text = MediaUtils.formatFileSize(mediaItem.metadata.sizeBytes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BoldOnSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            ChecksumBadge(
                                sha256Hash = mediaItem.sha256,
                                isVerified = !mediaItem.isCalculatingHash
                            )
                        }
                        IconButton(onClick = { onRemoveItem(mediaItem) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = BoldOnSurfaceVariant)
                        }
                    }
                }
            }

            // Recipient Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SENDING TO",
                    style = MaterialTheme.typography.labelMedium,
                    color = BoldPrimary
                )
            }

            item {
                if (selectedRecipient != null) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = BoldPrimaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(BoldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = selectedRecipient.name.take(1),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sending to",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BoldOnSurfaceVariant
                                )
                                Text(
                                    text = selectedRecipient.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    ),
                                    color = BoldOnPrimaryContainer
                                )
                                Text(
                                    text = selectedRecipient.phoneNumber,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BoldOnPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = BoldPrimary,
                                modifier = Modifier.clickable {
                                    if (contacts.isNotEmpty()) {
                                        val nextIndex = (contacts.indexOf(selectedRecipient) + 1) % contacts.size
                                        onSelectRecipient(contacts[nextIndex])
                                    }
                                }
                            ) {
                                Text(
                                    text = "CHANGE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = BoldSurfaceContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Select App Recipient",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(contacts) { contact ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = BoldSecondaryContainer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onSelectRecipient(contact) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = BoldOnSecondaryContainer
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = contact.name.split(" ").firstOrNull() ?: contact.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = BoldOnSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Zero Compression Direct Upload Pill Action Button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                val isReady = selectedMedia.isNotEmpty() && selectedRecipient != null

                Button(
                    onClick = onSendUpload,
                    enabled = isReady,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BoldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isReady) "Send Original Bytes ↗" else "Select Media & Recipient",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    )
                }
            }
        }
    }
}

