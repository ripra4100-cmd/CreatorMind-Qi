package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ideas")
data class Idea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val platform: String,
    val niche: String,
    val concept: String,
    
    // Generator outputs
    val hooksJson: String = "[]", // Serialized list of hooks
    val scriptText: String = "",
    val scriptScore: Int = 0,
    val scriptAnalysis: String = "",
    
    // Thumbnail generator
    val thumbnailComposition: String = "",
    val thumbnailScore: Int = 0,
    val thumbnailFeedback: String = "",
    
    // Viral Score & Title/Description
    val viralScore: Int = 0,
    val viralAnalysis: String = "",
    val titlesListJson: String = "[]", // Alternate catchy titles
    val descriptionText: String = "",
    val hashtags: String = "",
    val bestUploadTime: String = "",
    
    // App status indicators
    val isFavorite: Boolean = false,
    val isDraft: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
