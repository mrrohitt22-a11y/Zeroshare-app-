package com.example.data.repository

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.db.ContactEntity
import com.example.data.db.TransferDirection
import com.example.data.db.TransferEntity
import com.example.data.db.TransferStatus
import com.example.data.db.UserEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AppRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val userDao = db.userDao()
    private val contactDao = db.contactDao()
    private val transferDao = db.transferDao()

    val currentUser: Flow<UserEntity?> = userDao.getCurrentUser()
    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()
    val allTransfers: Flow<List<TransferEntity>> = transferDao.getAllTransfers()
    val sentTransfers: Flow<List<TransferEntity>> = transferDao.getTransfersByDirection(TransferDirection.SENT)
    val receivedTransfers: Flow<List<TransferEntity>> = transferDao.getTransfersByDirection(TransferDirection.RECEIVED)

    suspend fun seedDefaultsIfNeeded() {
        if (userDao.getCurrentUserSync() == null) {
            val defaultUser = UserEntity(
                id = "usr_self_001",
                phoneNumber = "+1 (555) 019-2834",
                name = "Me (OriginalShare User)",
                avatarUrl = null,
                storageQuotaBytes = 25_000_000_000L, // 25 GB
                storageUsedBytes = 2_420_000_000L
            )
            userDao.insertOrUpdate(defaultUser)
        }

        val initialContacts = listOf(
            ContactEntity(
                id = "c_001",
                name = "Alex Rivera (Videographer)",
                phoneNumber = "+1 (555) 234-5678",
                isAppUser = true,
                lastActiveText = "Active 2m ago"
            ),
            ContactEntity(
                id = "c_002",
                name = "Sarah Chen (RAW Photo Studio)",
                phoneNumber = "+1 (555) 876-5432",
                isAppUser = true,
                lastActiveText = "Online"
            ),
            ContactEntity(
                id = "c_003",
                name = "Marcus Vance (Event Director)",
                phoneNumber = "+1 (555) 345-6789",
                isAppUser = true,
                lastActiveText = "Active 1h ago"
            ),
            ContactEntity(
                id = "c_004",
                name = "Elena Rostova (Cinema Colorist)",
                phoneNumber = "+1 (555) 987-6543",
                isAppUser = true,
                lastActiveText = "Online"
            ),
            ContactEntity(
                id = "c_005",
                name = "David Kim (Content Creator)",
                phoneNumber = "+1 (555) 456-7890",
                isAppUser = false,
                lastActiveText = "Invite Needed"
            )
        )
        contactDao.insertAll(initialContacts)

        // Seed initial transfer history if empty
        val existingTransfers = transferDao.getTransferById("sample_tx_1")
        if (existingTransfers == null) {
            val sampleSent = TransferEntity(
                id = "sample_tx_1",
                senderId = "usr_self_001",
                senderName = "Me",
                senderPhone = "+1 (555) 019-2834",
                recipientId = "c_002",
                recipientName = "Sarah Chen (RAW Photo Studio)",
                recipientPhone = "+1 (555) 876-5432",
                fileName = "Studio_RAW_Portrait_4K_120fps.cr3",
                fileSize = 142_800_000L, // 142.8 MB
                mimeType = "image/x-canon-cr3",
                localUri = null,
                remoteUrl = "https://r2.originalshare.io/raw-media/sample_tx_1/Studio_RAW_Portrait_4K_120fps.cr3",
                sha256Checksum = "8f14e45fceea167a5a36dedd4bea254308a0d0a3d2427b68ca9f33b5c3ea2d3f",
                downloadedSha256Checksum = "8f14e45fceea167a5a36dedd4bea254308a0d0a3d2427b68ca9f33b5c3ea2d3f",
                status = TransferStatus.COMPLETED,
                progress = 1.0f,
                direction = TransferDirection.SENT,
                timestamp = System.currentTimeMillis() - 3600000L * 2,
                isVerifiedMatch = true
            )

            val sampleReceived = TransferEntity(
                id = "sample_tx_2",
                senderId = "c_001",
                senderName = "Alex Rivera (Videographer)",
                senderPhone = "+1 (555) 234-5678",
                recipientId = "usr_self_001",
                recipientName = "Me",
                recipientPhone = "+1 (555) 019-2834",
                fileName = "Concert_ProRes_422HQ_4K_Master.mov",
                fileSize = 1_820_000_000L, // 1.82 GB
                mimeType = "video/quicktime",
                localUri = null,
                remoteUrl = "https://r2.originalshare.io/raw-media/sample_tx_2/Concert_ProRes_422HQ_4K_Master.mov",
                sha256Checksum = "a72d3f0981e4b8543f019b842ca019d45e1284a1e9411293b1a8291f09c8115d",
                downloadedSha256Checksum = null,
                status = TransferStatus.PENDING,
                progress = 0f,
                direction = TransferDirection.RECEIVED,
                timestamp = System.currentTimeMillis() - 1800000L,
                isVerifiedMatch = false
            )

            transferDao.insert(sampleSent)
            transferDao.insert(sampleReceived)
        }
    }

    suspend fun saveUser(user: UserEntity) = userDao.insertOrUpdate(user)
    suspend fun insertContact(contact: ContactEntity) = contactDao.insert(contact)
    suspend fun insertTransfer(transfer: TransferEntity) = transferDao.insert(transfer)
    suspend fun updateTransfer(transfer: TransferEntity) = transferDao.update(transfer)
    suspend fun deleteTransfer(id: String) = transferDao.deleteById(id)
    suspend fun getTransferDao() = transferDao
}
