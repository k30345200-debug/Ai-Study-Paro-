package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_vault_items")
data class UserVaultItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "text" (for snippets), "image" (for capturing / picking photos), "file" (for general uploads)
    val textContent: String? = null,
    val fileBase64: String? = null,
    val fileName: String? = null,
    val mimeType: String? = null,
    val fileSize: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
