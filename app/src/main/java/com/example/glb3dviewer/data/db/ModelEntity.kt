package com.example.glb3dviewer.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "models")
data class ModelEntity(
    @PrimaryKey val id: String,           // UUID
    val name: String,
    val fileName: String,                  // stored in internal storage
    val createdAtEpochMs: Long
)