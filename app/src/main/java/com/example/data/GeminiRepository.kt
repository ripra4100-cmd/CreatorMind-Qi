package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    suspend fun callGemini(systemInstruction: String, prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiRepository", "API Key is missing or default placeholder")
            return@withContext "Error: Gemini API Key is not configured. Please add your key in the AI Studio Secrets panel."
        }

        try {
            // Construct request payload using JSONObject
            val contentObj = JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                })
            }

            val requestBodyJson = JSONObject().apply {
                put("contents", JSONArray().apply { put(contentObj) })
                
                // Add system instruction if present
                if (systemInstruction.isNotEmpty()) {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", systemInstruction) })
                        })
                    })
                }
                
                // Optional generation config
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$baseUrl?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e("GeminiRepository", "API Error: ${response.code} - $errBody")
                    return@withContext "Error calling Gemini: ${response.code} ${response.message}\n$errBody"
                }

                val bodyString = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val parts = candidates.getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                    if (parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "No text generated.")
                    }
                }
                "No response from AI."
            }
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Exception calling Gemini API", e)
            "Error: ${e.message}"
        }
    }

    // Helper to build prompt base matching Creator Profile DNA
    private fun buildCreatorDnaPrompt(profile: CreatorProfile): String {
        return """
        Collaborate as CreatorMind AI, an expert content strategist, with the following Creator Profile DNA:
        - Creator Name: ${profile.name} (Age: ${profile.age}, Country: ${profile.country}, Languages: ${profile.languages})
        - Creator Vibe & Tone: ${profile.vibeTone} (${profile.personality})
        - Pacing & Social Style: ${profile.pacing} (${profile.socialType})
        - Platforms Active: ${profile.platforms} (Handle: ${profile.handle}, Frequency: ${profile.uploadFrequency})
        - Niche / Topic: ${profile.niche} (Sub-niche details: ${profile.subNiche})
        - Target Audience: ${profile.audienceAge} (Audience challenges: ${profile.audiencePainPoints}, Span: ${profile.audienceAttentionSpanDetails})
        - References: Styled closely to ${profile.competitorStyle}
        - Editing Style: ${profile.editingStyle} with theme colors: ${profile.brandColors} (${profile.brandFonts} font)
        - Catchphrases / Vocabulary: ${profile.commonWords}
        - Primary Goals: ${profile.goals}
        - Extra instructions: ${profile.customAIPersonaGuidelines}
        
        Remember: Do NOT output generic, sterile AI answers. Keep it highly authentic, customized to this creator's style, niche, and pacing!
        """.trimIndent()
    }

    // 1. Generate Video Ideas
    suspend fun generateVideoIdeas(profile: CreatorProfile, customTopic: String = ""): List<GeneratedIdeaModel> {
        val system = buildCreatorDnaPrompt(profile)
        val prompt = """
        Generate a list of exactly 5 highly customized, specific video/content ideas for this creator.
        ${if (customTopic.isNotEmpty()) "The ideas should focus on the topic/niche: $customTopic" else "Select the best concepts based on their niche, audience preferences, and reference creators."}
        
        For each idea, provide:
        - A catchy title
        - Platform recommendation
        - Brief engaging concept
        - A calculated "Viral Score" (integer between 60 and 100) representing how well it aligns with their style and trends
        - A short "Viral Analysis" explaining why it has high CTR potential and how it utilizes their brand.
        
        Format the response STRICTLY as a valid JSON array of objects. Do not include any extra introductory text, comments or conversational filler.
        Ensure it matches this JSON schema:
        [
          {
            "title": "Title of Idea",
            "platform": "Platform name",
            "concept": "Concept description",
            "viralScore": 85,
            "viralAnalysis": "Analysis explanation..."
          }
        ]
        """.trimIndent()

        val rawResponse = callGemini(system, prompt)
        return try {
            val jsonText = extractJson(rawResponse)
            val jsonArray = JSONArray(jsonText)
            val list = mutableListOf<GeneratedIdeaModel>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    GeneratedIdeaModel(
                        title = obj.getString("title"),
                        platform = obj.getString("platform"),
                        concept = obj.getString("concept"),
                        viralScore = obj.getInt("viralScore"),
                        viralAnalysis = obj.getString("viralAnalysis")
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Error parsing video ideas JSON", e)
            // Fallback mock ideas
            listOf(
                GeneratedIdeaModel(
                    title = "My Secret ${profile.niche} Survival Guide",
                    platform = if (profile.platforms.isNotEmpty()) profile.platforms.split(",").first().trim() else "YouTube",
                    concept = "A deep-dive video using ${profile.editingStyle} editing to explain survival mechanics in ${profile.subNiche}.",
                    viralScore = 88,
                    viralAnalysis = "Perfect fit for ${profile.audienceAge}. Highlights your ${profile.vibeTone} personality with relatable pacing."
                ),
                GeneratedIdeaModel(
                    title = "Testing 5 Impossible ${profile.niche} Myths",
                    platform = if (profile.platforms.isNotEmpty()) profile.platforms.split(",").first().trim() else "YouTube",
                    concept = "Debunking common assumptions in ${profile.niche} using fast pacing, side-by-side proof, and your signature catchphrase '${profile.commonWords}'.",
                    viralScore = 93,
                    viralAnalysis = "Highly clickable title. Leverages the style of ${profile.competitorStyle} to maximize retention."
                )
            )
        }
    }

    // 2. Generate Hook & Title list
    suspend fun generateHooksAndTitles(profile: CreatorProfile, idea: Idea): HookTitleModel {
        val system = buildCreatorDnaPrompt(profile)
        val prompt = """
        Based on the content concept:
        Title: ${idea.title}
        Platform: ${idea.platform}
        Concept: ${idea.concept}
        
        Generate:
        - 5 alternative click-worthy titles optimized for their platform's algorithm.
        - 5 high-retention hooks designed to capture attention in the first 5 seconds.
        - A search-optimized SEO description and platform-specific hashtags.
        - Best estimated upload times for their target audience.
        
        Format the response STRICTLY as a valid JSON object. No markdown except JSON.
        JSON schema:
        {
          "titles": ["Title 1", "Title 2", "Title 3", "Title 4", "Title 5"],
          "hooks": ["Hook 1", "Hook 2", "Hook 3", "Hook 4", "Hook 5"],
          "description": "Optimized description text...",
          "hashtags": "#hashtag1 #hashtag2 #hashtag3",
          "bestUploadTime": "e.g., Wednesdays 5 PM & Saturdays 11 AM EST"
        }
        """.trimIndent()

        val rawResponse = callGemini(system, prompt)
        return try {
            val jsonText = extractJson(rawResponse)
            val obj = JSONObject(jsonText)
            val titlesArr = obj.getJSONArray("titles")
            val hooksArr = obj.getJSONArray("hooks")
            val titles = List(titlesArr.length()) { titlesArr.getString(it) }
            val hooks = List(hooksArr.length()) { hooksArr.getString(it) }
            HookTitleModel(
                titles = titles,
                hooks = hooks,
                description = obj.getString("description"),
                hashtags = obj.getString("hashtags"),
                bestUploadTime = obj.getString("bestUploadTime")
            )
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Error parsing hooks and titles JSON", e)
            HookTitleModel(
                titles = listOf("This changes everything!", "How I did the impossible", "Secrets of ${idea.niche}", "The truth about this", "Don't ignore this..."),
                hooks = listOf("You have exactly 5 seconds to look at this...", "Most creators get this completely wrong...", "I bet you didn't know this secret...", "This single trick will save you hours...", "Let me explain why this is a massive deal..."),
                description = "Discover the ultimate secrets in this fully personalized content piece.",
                hashtags = "#creator #growth #trending #${idea.niche.lowercase()}",
                bestUploadTime = "Weekdays at 4 PM Local Time"
            )
        }
    }

    // 3. Generate Full Script & Run Checker
    suspend fun generateAndCheckScript(profile: CreatorProfile, idea: Idea): ScriptAndScoreModel {
        val system = buildCreatorDnaPrompt(profile)
        val prompt = """
        For the video/content concept:
        Title: ${idea.title}
        Platform: ${idea.platform}
        Concept: ${idea.concept}
        
        Perform two actions:
        1. Write a complete script (300-500 words) strictly custom-tailored to their speaking pacing (${profile.pacing}), humor style, and target audience. Include scene directions [in brackets] matching their editing style (${profile.editingStyle}).
        2. Analyze the generated script for audience retention, pacing, and repeated words, scoring it on a scale of 0-100.
        
        Format the response STRICTLY as a valid JSON object:
        {
          "scriptText": "Complete script with brackets for camera/visual transitions...",
          "scriptScore": 92,
          "scriptAnalysis": "Analysis of pacing, retention potential, and suggestions to avoid boring sections."
        }
        """.trimIndent()

        val rawResponse = callGemini(system, prompt)
        return try {
            val jsonText = extractJson(rawResponse)
            val obj = JSONObject(jsonText)
            ScriptAndScoreModel(
                scriptText = obj.getString("scriptText"),
                scriptScore = obj.getInt("scriptScore"),
                scriptAnalysis = obj.getString("scriptAnalysis")
              )
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Error parsing script JSON", e)
            ScriptAndScoreModel(
                scriptText = "[Scene: Visual opener matching ${profile.editingStyle}]\n\n\"Hey guys, ${profile.name} here! Today we're diving into ${idea.title}. If you're serious about ${idea.niche}, pay close attention because this trick is going to change your entire setup. Let's get right into it!\"",
                scriptScore = 85,
                scriptAnalysis = "Excellent pacing aligned with ${profile.pacing} style. Make sure to cut scenes every 3 seconds to keep viewer attention high."
            )
        }
    }

    // 4. Generate Thumbnail Layout & CTR Score
    suspend fun generateThumbnailLayout(profile: CreatorProfile, idea: Idea): ThumbnailModel {
        val system = buildCreatorDnaPrompt(profile)
        val prompt = """
        For the content idea:
        Title: ${idea.title}
        Platform: ${idea.platform}
        
        Design a killer, high-CTR thumbnail layout. Describe the visual layout in detail.
        Provide:
        - Main background composition and elements
        - Color palette suggestions matching or contrasting their brand colors: ${profile.brandColors}
        - Character expressions/camera angles (e.g., shocked face, zoomed in, high contrast)
        - Text overlay phrasing (short, 3 words max, punchy!)
        - Dynamic framing indicators (arrows, circles, glow spots)
        - CTR Potential Score (integer between 50 and 100)
        - Visual Feedback & critical suggestions
        
        Format the response STRICTLY as a valid JSON object:
        {
          "composition": "Details of the background, center subject, and visual balance.",
          "textOverlay": "PUNCHY TEXT",
          "colorsAndAccents": "Accent details...",
          "score": 89,
          "feedback": "Why this composition will click, and items to make sure aren't covered by timestamp."
        }
        """.trimIndent()

        val rawResponse = callGemini(system, prompt)
        return try {
            val jsonText = extractJson(rawResponse)
            val obj = JSONObject(jsonText)
            ThumbnailModel(
                composition = obj.getString("composition") + "\nText overlay: " + obj.getString("textOverlay") + "\nColors: " + obj.getString("colorsAndAccents"),
                score = obj.getInt("score"),
                feedback = obj.getString("feedback")
            )
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Error parsing thumbnail JSON", e)
            ThumbnailModel(
                composition = "A split screen showing a massive contrast before and after. Big bold 3D text 'IMPOSSIBLE!' centered left in vibrant cyan.",
                score = 80,
                feedback = "Using high contrast elements will attract attention. Avoid overlapping text on the bottom-right corner where the timestamp sits."
            )
        }
    }

    // 5. Get AI Coach Growth Review & Channel Insights
    suspend fun getAICoachInsights(profile: CreatorProfile, mockMetricText: String): String {
        val system = buildCreatorDnaPrompt(profile)
        val prompt = """
        The creator has requested a detailed channel growth review and action plan from their CreatorMind AI Coach.
        Metrics / Recent Stats:
        $mockMetricText
        
        Analyze this like a seasoned content scientist. Highlight major issues (e.g., 'your last 5 videos lose 40% of viewers in the first 20 seconds because of prolonged intros').
        Provide an actionable 3-point checklist to immediately implement in their next production cycle.
        Keep the tone encouraging, objective, precise, and custom to their style.
        """.trimIndent()

        return callGemini(system, prompt)
    }

    // Helper to strip markdown formatting around JSON
    private fun extractJson(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```json")) {
            clean = clean.substringAfter("```json").substringBeforeLast("```")
        } else if (clean.startsWith("```")) {
            clean = clean.substringAfter("```").substringBeforeLast("```")
        }
        return clean.trim()
    }
}

// Data models
data class GeneratedIdeaModel(
    val title: String,
    val platform: String,
    val concept: String,
    val viralScore: Int,
    val viralAnalysis: String
)

data class HookTitleModel(
    val titles: List<String>,
    val hooks: List<String>,
    val description: String,
    val hashtags: String,
    val bestUploadTime: String
)

data class ScriptAndScoreModel(
    val scriptText: String,
    val scriptScore: Int,
    val scriptAnalysis: String
)

data class ThumbnailModel(
    val composition: String,
    val score: Int,
    val feedback: String
)
