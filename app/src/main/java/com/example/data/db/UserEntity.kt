package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val phoneNumber: String,
    val name: String,
    val avatarUrl: String? = null,
    val storageQuotaBytes: Long = 15_000_000_000L, // 15 GB
    val storageUsedBytes: Long = 1_840_000_000L,   // 1.84 GB
    val isLoggedIn: Boolean = true
)
