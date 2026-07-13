package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val creatorDao = db.creatorDao()
    private val ideaDao = db.ideaDao()
    private val mediaAssetDao = db.mediaAssetDao()
    private val geminiRepo = GeminiRepository()

    // UI States
    val creatorProfile: StateFlow<CreatorProfile?> = creatorDao.getProfileFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allIdeas: StateFlow<List<Idea>> = ideaDao.getAllIdeasFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMediaAssets: StateFlow<List<MediaAsset>> = mediaAssetDao.getAllMediaAssetsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live generated ideas
    private val _generatedIdeas = MutableStateFlow<List<GeneratedIdeaModel>>(emptyList())
    val generatedIdeas: StateFlow<List<GeneratedIdeaModel>> = _generatedIdeas.asStateFlow()

    // Selected Idea for Workspace Detail
    private val _selectedIdea = MutableStateFlow<Idea?>(null)
    val selectedIdea: StateFlow<Idea?> = _selectedIdea.asStateFlow()

    // Loading & Operation States
    private val _isGeneratingIdeas = MutableStateFlow(false)
    val isGeneratingIdeas: StateFlow<Boolean> = _isGeneratingIdeas.asStateFlow()

    private val _isGeneratingWorkspace = MutableStateFlow(false)
    val isGeneratingWorkspace: StateFlow<Boolean> = _isGeneratingWorkspace.asStateFlow()

    private val _coachInsights = MutableStateFlow<String>("")
    val coachInsights: StateFlow<String> = _coachInsights.asStateFlow()

    private val _isGeneratingCoach = MutableStateFlow(false)
    val isGeneratingCoach: StateFlow<Boolean> = _isGeneratingCoach.asStateFlow()

    // Sandbox Inputs
    private val _trendAnalysisResult = MutableStateFlow<String>("")
    val trendAnalysisResult: StateFlow<String> = _trendAnalysisResult.asStateFlow()

    private val _isAnalyzingTrends = MutableStateFlow(false)
    val isAnalyzingTrends: StateFlow<Boolean> = _isAnalyzingTrends.asStateFlow()

    init {
        // Initialize profile row if empty
        viewModelScope.launch {
            val current = creatorDao.getProfile()
            if (current == null) {
                creatorDao.saveProfile(CreatorProfile(id = 1))
            }
        }
        // Seed default high-quality creative assets in Media Vault if empty
        viewModelScope.launch {
            mediaAssetDao.getAllMediaAssetsFlow().first().let { currentList ->
                if (currentList.isEmpty()) {
                    mediaAssetDao.insertMediaAsset(
                        MediaAsset(
                            title = "Cinematic Quantum Intro (3s)",
                            category = "Intro Clip",
                            fileType = "MP4",
                            fileSize = "4.5 MB",
                            notes = "High energy opening bumper with dynamic particles & deep bass drop.",
                            duration = "0:03",
                            mockUri = "preset_quantum_intro",
                            folder = "Intros"
                        )
                    )
                    mediaAssetDao.insertMediaAsset(
                        MediaAsset(
                            title = "Cyberpunk Glow Logo Watermark",
                            category = "Brand Asset",
                            fileType = "PNG",
                            fileSize = "420 KB",
                            notes = "Neon glow overlay brand watermark with alpha channel transparency.",
                            duration = "",
                            mockUri = "preset_neon_watermark",
                            folder = "Watermarks"
                        )
                    )
                    mediaAssetDao.insertMediaAsset(
                        MediaAsset(
                            title = "Outro End Screen Social Banner",
                            category = "Brand Asset",
                            fileType = "PNG",
                            fileSize = "1.8 MB",
                            notes = "1080p end screen card with call to action links & video placeholders.",
                            duration = "",
                            mockUri = "preset_outro_banner",
                            folder = "Outros"
                        )
                    )
                    mediaAssetDao.insertMediaAsset(
                        MediaAsset(
                            title = "Studio Transparent Square Icon",
                            category = "Brand Asset",
                            fileType = "PNG",
                            fileSize = "150 KB",
                            notes = "Primary brand logo vector badge with premium transparent back.",
                            duration = "",
                            mockUri = "preset_studio_logo",
                            folder = "Logos"
                        )
                    )
                    mediaAssetDao.insertMediaAsset(
                        MediaAsset(
                            title = "Acoustic Transition Whoosh",
                            category = "Creative Asset",
                            fileType = "WAV",
                            fileSize = "1.2 MB",
                            notes = "Cyber whoosh sound effect for fast card switches and cinematic wipes.",
                            duration = "0:02",
                            mockUri = "preset_acoustic_sweep",
                            folder = "Intros"
                        )
                    )
                }
            }
        }
    }

    // Save Creator Profile Answers
    fun saveProfile(profile: CreatorProfile) {
        viewModelScope.launch {
            creatorDao.saveProfile(profile)
        }
    }

    // Media Vault operations
    fun addMediaAsset(
        title: String,
        category: String,
        fileType: String,
        fileSize: String,
        notes: String = "",
        duration: String = "",
        mockUri: String = "",
        folder: String = "Intros"
    ) {
        viewModelScope.launch {
            mediaAssetDao.insertMediaAsset(
                MediaAsset(
                    title = title,
                    category = category,
                    fileType = fileType,
                    fileSize = fileSize,
                    notes = notes,
                    duration = duration,
                    mockUri = mockUri,
                    folder = folder
                )
            )
        }
    }

    fun moveMediaAssetToFolder(assetId: Int, newFolder: String) {
        viewModelScope.launch {
            mediaAssetDao.getMediaAssetById(assetId)?.let { asset ->
                mediaAssetDao.insertMediaAsset(asset.copy(folder = newFolder))
            }
        }
    }

    fun deleteMediaAsset(assetId: Int) {
        viewModelScope.launch {
            mediaAssetDao.deleteMediaAssetById(assetId)
        }
    }

    // Set Active selected idea for detail Workspace
    fun selectIdea(idea: Idea?) {
        _selectedIdea.value = idea
    }

    // Toggle Favorite / Archive / Draft status of an Idea
    fun toggleFavorite(idea: Idea) {
        viewModelScope.launch {
            ideaDao.updateIdea(idea.copy(isFavorite = !idea.isFavorite))
            // Update selected if active
            if (_selectedIdea.value?.id == idea.id) {
                _selectedIdea.value = _selectedIdea.value?.copy(isFavorite = !idea.isFavorite)
            }
        }
    }

    fun toggleArchive(idea: Idea) {
        viewModelScope.launch {
            ideaDao.updateIdea(idea.copy(isArchived = !idea.isArchived))
            if (_selectedIdea.value?.id == idea.id) {
                _selectedIdea.value = _selectedIdea.value?.copy(isArchived = !idea.isArchived)
            }
        }
    }

    fun deleteIdea(idea: Idea) {
        viewModelScope.launch {
            ideaDao.deleteIdea(idea)
            if (_selectedIdea.value?.id == idea.id) {
                _selectedIdea.value = null
            }
        }
    }

    // 1. Generate customized Video Ideas
    fun generateNewVideoIdeas(customTopic: String = "") {
        val currentProfile = creatorProfile.value ?: return
        viewModelScope.launch {
            _isGeneratingIdeas.value = true
            try {
                val ideas = geminiRepo.generateVideoIdeas(currentProfile, customTopic)
                _generatedIdeas.value = ideas
            } catch (e: Exception) {
                Log.e("MainViewModel", "Failed to generate video ideas", e)
            } finally {
                _isGeneratingIdeas.value = false
            }
        }
    }

    // Save one of the generated ideas into the local Database Vault
    fun importGeneratedIdea(generated: GeneratedIdeaModel) {
        viewModelScope.launch {
            val newIdea = Idea(
                title = generated.title,
                platform = generated.platform,
                niche = generated.concept, // Map concept or niche
                concept = generated.concept,
                viralScore = generated.viralScore,
                viralAnalysis = generated.viralAnalysis,
                isDraft = true
            )
            val id = ideaDao.insertIdea(newIdea)
            // Automatically select for detail Workspace view
            val inserted = ideaDao.getIdeaById(id.toInt())
            _selectedIdea.value = inserted
        }
    }

    // Quick add custom idea manually
    fun addCustomIdea(
        title: String,
        platform: String,
        concept: String,
        niche: String = "Custom",
        hooks: List<String> = emptyList(),
        script: String = ""
    ) {
        viewModelScope.launch {
            val newIdea = Idea(
                title = title,
                platform = platform,
                concept = concept,
                niche = niche,
                hooksJson = if (hooks.isNotEmpty()) serializeList(hooks) else "[]",
                scriptText = script,
                viralScore = 80,
                viralAnalysis = if (script.isNotEmpty() || hooks.isNotEmpty()) "Uploaded custom assets. Ready for tracking." else "Manually created idea. Ready for AI enrichment.",
                isDraft = script.isEmpty() && hooks.isEmpty()
            )
            val id = ideaDao.insertIdea(newIdea)
            val inserted = ideaDao.getIdeaById(id.toInt())
            _selectedIdea.value = inserted
        }
    }

    // Custom hook management
    fun addCustomHook(hookText: String) {
        val currentIdea = _selectedIdea.value ?: return
        viewModelScope.launch {
            val currentHooks = deserializeList(currentIdea.hooksJson).toMutableList()
            currentHooks.add(hookText)
            val updatedIdea = currentIdea.copy(hooksJson = serializeList(currentHooks))
            ideaDao.updateIdea(updatedIdea)
            _selectedIdea.value = updatedIdea
        }
    }

    fun deleteCustomHook(index: Int) {
        val currentIdea = _selectedIdea.value ?: return
        viewModelScope.launch {
            val currentHooks = deserializeList(currentIdea.hooksJson).toMutableList()
            if (index in currentHooks.indices) {
                currentHooks.removeAt(index)
                val updatedIdea = currentIdea.copy(hooksJson = serializeList(currentHooks))
                ideaDao.updateIdea(updatedIdea)
                _selectedIdea.value = updatedIdea
            }
        }
    }

    // Custom title option management
    fun addCustomAlternateTitle(titleText: String) {
        val currentIdea = _selectedIdea.value ?: return
        viewModelScope.launch {
            val currentTitles = deserializeList(currentIdea.titlesListJson).toMutableList()
            currentTitles.add(titleText)
            val updatedIdea = currentIdea.copy(titlesListJson = serializeList(currentTitles))
            ideaDao.updateIdea(updatedIdea)
            _selectedIdea.value = updatedIdea
        }
    }

    fun deleteCustomAlternateTitle(index: Int) {
        val currentIdea = _selectedIdea.value ?: return
        viewModelScope.launch {
            val currentTitles = deserializeList(currentIdea.titlesListJson).toMutableList()
            if (index in currentTitles.indices) {
                currentTitles.removeAt(index)
                val updatedIdea = currentIdea.copy(titlesListJson = serializeList(currentTitles))
                ideaDao.updateIdea(updatedIdea)
                _selectedIdea.value = updatedIdea
            }
        }
    }

    // 2. Enrich Idea workspace details (Hooks, Script, Thumbnail layouts) using Gemini
    fun enrichIdeaWorkspace() {
        val currentIdea = _selectedIdea.value ?: return
        val currentProfile = creatorProfile.value ?: return

        viewModelScope.launch {
            _isGeneratingWorkspace.value = true
            try {
                // Perform parallel calls to gather hooks, scripts, and thumbnails
                val hooksResult = geminiRepo.generateHooksAndTitles(currentProfile, currentIdea)
                val scriptResult = geminiRepo.generateAndCheckScript(currentProfile, currentIdea)
                val thumbResult = geminiRepo.generateThumbnailLayout(currentProfile, currentIdea)

                // Save enriched elements into Room database
                val updatedIdea = currentIdea.copy(
                    hooksJson = serializeList(hooksResult.hooks),
                    titlesListJson = serializeList(hooksResult.titles),
                    descriptionText = hooksResult.description,
                    hashtags = hooksResult.hashtags,
                    bestUploadTime = hooksResult.bestUploadTime,
                    scriptText = scriptResult.scriptText,
                    scriptScore = scriptResult.scriptScore,
                    scriptAnalysis = scriptResult.scriptAnalysis,
                    thumbnailComposition = thumbResult.composition,
                    thumbnailScore = thumbResult.score,
                    thumbnailFeedback = thumbResult.feedback,
                    isDraft = false // Marked fully enriched
                )

                ideaDao.updateIdea(updatedIdea)
                _selectedIdea.value = updatedIdea
            } catch (e: Exception) {
                Log.e("MainViewModel", "Enrichment failed", e)
            } finally {
                _isGeneratingWorkspace.value = false
            }
        }
    }

    // Edit active script text manually and rerun script safety check
    fun updateAndCheckScript(newScriptText: String) {
        val currentIdea = _selectedIdea.value ?: return
        val currentProfile = creatorProfile.value ?: return

        viewModelScope.launch {
            _isGeneratingWorkspace.value = true
            try {
                // Update text first
                var updatedIdea = currentIdea.copy(scriptText = newScriptText)
                
                // Call Gemini to rate/critique this manual script
                val system = "You are CreatorMind AI's Script Checker. Collaborate based on the creator's profile."
                val prompt = """
                The creator has manually updated their video script for:
                Title: ${currentIdea.title}
                Script: $newScriptText
                
                Review this script for pacing (aligned to ${currentProfile.pacing}), humor, and audience attention.
                Output a score (0 to 100) and detailed critique feedback suggestion.
                Format output STRICTLY as a JSON:
                {
                  "score": 90,
                  "critique": "Your pacing feels..."
                }
                """.trimIndent()

                val rawResponse = geminiRepo.callGemini(system, prompt)
                val cleanJson = rawResponse.substringAfter("{").substringBeforeLast("}")
                val scoreStr = cleanJson.substringAfter("\"score\":").substringBefore(",").trim()
                val score = scoreStr.toIntOrNull() ?: 85
                val critique = cleanJson.substringAfter("\"critique\":").substringBefore("}").replace("\"", "").trim()

                updatedIdea = updatedIdea.copy(
                    scriptText = newScriptText,
                    scriptScore = score,
                    scriptAnalysis = critique
                )
                
                ideaDao.updateIdea(updatedIdea)
                _selectedIdea.value = updatedIdea
            } catch (e: Exception) {
                Log.e("MainViewModel", "Script check failed", e)
            } finally {
                _isGeneratingWorkspace.value = false
            }
        }
    }

    // 3. Generate Community Post or Caption matching creator personality
    fun generateCaptionOrCommunityPost(type: String, onResult: (String) -> Unit) {
        val currentIdea = _selectedIdea.value ?: return
        val currentProfile = creatorProfile.value ?: return

        viewModelScope.launch {
            _isGeneratingWorkspace.value = true
            try {
                val system = "You are CreatorMind AI's Caption & Community Post generator."
                val prompt = """
                Create a high-engagement, extremely natural $type matching the creator profile DNA.
                It should be based on this video project:
                Title: ${currentIdea.title}
                Concept: ${currentIdea.concept}
                
                Make it sound 100% exactly like them, incorporating their personality (${currentProfile.personality}), pacing, and custom words/phrases: '${currentProfile.commonWords}'.
                Include relevant calls to action, emojis if they match their style, and high-CTR layout spacings. Keep it concise but magnetic.
                """.trimIndent()

                val response = geminiRepo.callGemini(system, prompt)
                onResult(response)
            } catch (e: Exception) {
                onResult("Failed to generate caption: ${e.message}")
            } finally {
                _isGeneratingWorkspace.value = false
            }
        }
    }

    // 4. Ask Creator Coach for Growth Analytics and suggestions
    fun consultCreatorCoach(metricsQuery: String = "Normal") {
        val currentProfile = creatorProfile.value ?: return
        viewModelScope.launch {
            _isGeneratingCoach.value = true
            try {
                val mockMetrics = when (metricsQuery) {
                    "Normal" -> """
                        - Total Subscribers: 12,450 (+8% this month)
                        - Average Viewer Retention: 34% (Industry average: 40%)
                        - Average Click-Through Rate (CTR): 5.2% (Good: 6%+)
                        - Audience drop-off: 40% leave in the first 20 seconds.
                        - Upload schedule: ${currentProfile.uploadFrequency}
                    """.trimIndent()
                    else -> metricsQuery
                }
                val insights = geminiRepo.getAICoachInsights(currentProfile, mockMetrics)
                _coachInsights.value = insights
            } catch (e: Exception) {
                Log.e("MainViewModel", "Coach query failed", e)
                _coachInsights.value = "Failed to load coach. Check network or setup."
            } finally {
                _isGeneratingCoach.value = false
            }
        }
    }

    // 5. Trend Analysis & Competitor Channel Explorer
    fun exploreTrendsOrCompetitor(input: String, isCompetitor: Boolean) {
        val currentProfile = creatorProfile.value ?: return
        viewModelScope.launch {
            _isAnalyzingTrends.value = true
            try {
                val system = "You are CreatorMind AI's Trend Explorer and Competitor Analysis Agent."
                val prompt = if (isCompetitor) {
                    """
                    Analyze this competitor channel or creator style: '$input'.
                    Explain:
                    1. Why they grow and retain audiences (editing pace, style, thumbnail strategy).
                    2. Contrast their style with the user's profile: '${currentProfile.competitorStyle}' or '${currentProfile.editingStyle}'.
                    3. Exactly 3 viral content ideas the user can ethically adapt to their own niche ('${currentProfile.niche}') and personality.
                    """.trimIndent()
                } else {
                    """
                    The user searched for trend keywords: '$input' in their niche of '${currentProfile.niche}'.
                    Explain:
                    1. Current viral sentiment and why this keyword is gaining volume.
                    2. How to hack this trend matching their specific profile vibe: '${currentProfile.vibeTone}'.
                    3. Exactly 3 tailored, high-viral-score video ideas utilizing this trend.
                    """.trimIndent()
                }

                val result = geminiRepo.callGemini(system, prompt)
                _trendAnalysisResult.value = result
            } catch (e: Exception) {
                Log.e("MainViewModel", "Trend check failed", e)
                _trendAnalysisResult.value = "Could not analyze. Please verify your connection."
            } finally {
                _isAnalyzingTrends.value = false
            }
        }
    }

    // JSON encoding/decoding helper
    private fun serializeList(list: List<String>): String {
        return JSONArray(list).toString()
    }

    fun deserializeList(serialized: String): List<String> {
        if (serialized.isEmpty() || serialized == "[]") return emptyList()
        return try {
            val arr = JSONArray(serialized)
            List(arr.length()) { arr.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
