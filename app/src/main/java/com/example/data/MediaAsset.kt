package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_assets")
data class MediaAsset(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Intro Clip", "Brand Asset", "Creative Asset"
    val fileType: String, // e.g. "MP4", "PNG", "SVG", "WAV"
    val fileSize: String, // e.g. "4.2 MB", "250 KB"
    val notes: String = "",
    val duration: String = "", // e.g. "0:03" (for clips, empty for static items)
    val mockUri: String = "", // Reference to preset assets or custom loaded items
    val folder: String = "Intros", // "Intros", "Outros", "Watermarks", "Logos"
    val createdAt: Long = System.currentTimeMillis()
)
