package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creator_profile")
data class CreatorProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: String = "",
    val country: String = "",
    val languages: String = "",
    val personality: String = "",
    val vibeTone: String = "Serious", // Serious, Funny, Dry, Informative, Energetic
    val pacing: String = "Calm", // Fast, Calm, Balanced
    val socialType: String = "Introvert", // Introvert, Extrovert
    
    // Platform info
    val platforms: String = "", // comma-separated, e.g. "YouTube, TikTok"
    val handle: String = "",
    val uploadFrequency: String = "",
    
    // Niche info
    val niche: String = "", // Gaming, Tech, Education, Vlogs, Cars, Music, Programming
    val subNiche: String = "",
    val audienceAge: String = "", // Kids, Teenagers, Adults, Businesses
    val audiencePainPoints: String = "",
    
    // Style & Editing
    val competitorStyle: String = "", // MrBeast, CaseOh, Kai Cenat, Markiplier, PewDiePie
    val editingStyle: String = "", // Fast, Cinematic, Minimal, Funny, Memes, Professional
    val thumbnailStyle: String = "",
    val thumbnailColors: String = "",
    
    // Brand Kit
    val brandColors: String = "#00FF66,#8B5CF6", // primary,secondary hexes
    val brandFonts: String = "Inter",
    val logoDescription: String = "",
    val commonWords: String = "",
    
    // Goals & AI Memory
    val goals: String = "", // Grow subscribers, Make money, Get sponsorships, Teach, Famous
    val customAIPersonaGuidelines: String = "",
    val audienceAttentionSpanDetails: String = "",
    
    // Onboarding status
    val isCompleted: Boolean = false,
    
    // Extra custom answers stored as comma-separated or custom encoded
    val extraAnswersJson: String = "{}"
)
