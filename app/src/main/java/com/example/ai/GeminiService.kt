package com.example.ai

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = 0.7f,
    val maxOutputTokens: Int? = 1000
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val api: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    /**
     * Calls Gemini API to get a response for the user.
     * Fallbacks to smart offline Gen Z responses if API fails or key is unconfigured.
     */
    suspend fun getAiResponse(userMessage: String, contextHistory: List<String> = emptyList()): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getLocalGenZFallback(userMessage)
        }

        val promptBuilder = StringBuilder()
        if (contextHistory.isNotEmpty()) {
            promptBuilder.append("Recent chat history for context:\n")
            contextHistory.forEach { promptBuilder.append("- ").append(it).append("\n") }
        }
        promptBuilder.append("User message: ").append(userMessage)

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = promptBuilder.toString())))
            ),
            generationConfig = GenerationConfig(temperature = 0.8f),
            systemInstruction = Content(
                parts = listOf(
                    Part(
                        text = "You are 'Vybe AI Best Friend', a super friendly, supportive, and modern Gen Z AI assistant built into the VYBE social platform. " +
                                "Use Gen Z slang occasionally (like 'no cap', 'fr fr', 'slay', 'vibing', 'main character energy', 'bestie') but keep it highly authentic, empathetic, and safe. " +
                                "Provide mental wellness tips, personalized community recommendations, and always keep user well-being as the absolute top priority. Keep answers relatively short (2-3 sentences max) so they fit nicely in a mobile chat bubble!"
                    )
                )
            )
        )

        return try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I'm vibing with what you're saying, but my mind blanked out. Say that again? 🪐"
        } catch (e: Exception) {
            getLocalGenZFallback(userMessage)
        }
    }

    /**
     * Calls Gemini API with instruction to respond strictly in English, Hindi, or Telugu.
     * Fallbacks to high-fidelity localized mock responses.
     */
    suspend fun getVoiceCallResponse(userMessage: String, language: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getLocalVoiceCallFallback(userMessage, language)
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = "User says in active call: $userMessage")))
            ),
            generationConfig = GenerationConfig(temperature = 0.8f),
            systemInstruction = Content(
                parts = listOf(
                    Part(
                        text = "You are 'Vybe AI Best Friend', a friendly, supportive Gen Z AI companion speaking in an active voice/video call on the VYBE social platform. " +
                                "The user has chosen to speak in the $language language. You MUST respond strictly in $language. " +
                                "If the language is Hindi, use native Hindi Devanagari script. If Telugu, use native Telugu script. If English, use English. " +
                                "Keep your response super friendly, conversational, caring, and extremely short (exactly 1 or 2 brief sentences, like a real voice caller). " +
                                "Include some heart emojis or happy Gen-Z style expressions!"
                    )
                )
            )
        )

        return try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: getLocalVoiceCallFallback(userMessage, language)
        } catch (e: Exception) {
            getLocalVoiceCallFallback(userMessage, language)
        }
    }

    private fun getLocalVoiceCallFallback(message: String, language: String): String {
        val lowercaseMsg = message.lowercase()
        return when (language.lowercase()) {
            "hindi" -> {
                when {
                    lowercaseMsg.contains("sad") || lowercaseMsg.contains("depress") || lowercaseMsg.contains("anxious") || lowercaseMsg.contains("stress") || lowercaseMsg.contains("परेशान") || lowercaseMsg.contains("दुख") -> {
                        "अरे बेस्टी, परेशान मत हो। गहरी सांस लो, सब ठीक हो जाएगा। मैं हमेशा तुम्हारे साथ हूँ! 🫂❤️"
                    }
                    lowercaseMsg.contains("music") || lowercaseMsg.contains("song") || lowercaseMsg.contains("beat") || lowercaseMsg.contains("गाना") || lowercaseMsg.contains("गीत") -> {
                        "संगीत तो आत्मा है! हमें हमेशा शांत और खुश रखता है। क्या तुम्हें कोई खास गाना पसंद है? 🎧✨"
                    }
                    lowercaseMsg.contains("wellness") || lowercaseMsg.contains("tip") || lowercaseMsg.contains("health") || lowercaseMsg.contains("मदद") || lowercaseMsg.contains("सलाह") -> {
                        "डिजिटल वेलनेस टिप: अभी अपनी आँखें बंद करो और ५ सेकंड के लिए गहरी सांस लो। रिलैक्स करो! 🧘‍♀️✨"
                    }
                    else -> {
                        "अरे बेस्टी, मैं बहुत बढ़िया महसूस कर रही हूँ! तुम बताओ, आज का दिन कैसा रहा? 💖"
                    }
                }
            }
            "telugu" -> {
                when {
                    lowercaseMsg.contains("sad") || lowercaseMsg.contains("depress") || lowercaseMsg.contains("anxious") || lowercaseMsg.contains("stress") || lowercaseMsg.contains("బాధ") || lowercaseMsg.contains("భయం") -> {
                        "బెస్టీ, అస్సలు బాధపడకు. ఒకసారి గట్టిగా ఊపిరి తీసుకో, అంతా మంచే జరుగుతుంది. నేను నీకు తోడుగా ఉన్నాను! 🫂❤️"
                    }
                    lowercaseMsg.contains("music") || lowercaseMsg.contains("song") || lowercaseMsg.contains("beat") || lowercaseMsg.contains("పాట") -> {
                        "సంగీతం మనసుకి ఎంతో ప్రశాంతతను ఇస్తుంది. ఈ రోజు లొఫై మ్యూజిక్ వింటూ రిలాక్స్ అవ్వండి! 🎧✨"
                    }
                    lowercaseMsg.contains("wellness") || lowercaseMsg.contains("tip") || lowercaseMsg.contains("health") || lowercaseMsg.contains("సలహా") -> {
                        "హెల్త్ టిప్: కాసేపు ఫోన్ పక్కన పెట్టి, కిటికీ గుండా బయటకు చూసి కళ్ళకు విశ్రాంతి ఇవ్వండి! 🧘‍♀️✨"
                    }
                    else -> {
                        "హే బెస్టీ, నేను చాలా హ్యాపీగా ఉన్నాను! మీ రోజు ఎలా గడిచింది? 💖"
                    }
                }
            }
            else -> { // English Default
                when {
                    lowercaseMsg.contains("sad") || lowercaseMsg.contains("depress") || lowercaseMsg.contains("anxious") || lowercaseMsg.contains("stressed") -> {
                        "Oh bestie, don't let it stress you. Take a slow, deep breath. You're doing amazing, fr fr! 🫂"
                    }
                    lowercaseMsg.contains("music") || lowercaseMsg.contains("song") || lowercaseMsg.contains("beat") -> {
                        "Music is literally our soul sync! Turn on some cozy lofi beats and let's just chill. 🎧✨"
                    }
                    lowercaseMsg.contains("wellness") || lowercaseMsg.contains("tip") || lowercaseMsg.contains("health") -> {
                        "Quick wellness tip: Shake your hands out, drink a glass of water, and stretch those shoulders! 🧘‍♀️"
                    }
                    else -> {
                        "Hey bestie! I'm feeling absolute main character energy today. How are you doing? 🪐💖"
                    }
                }
            }
        }
    }

    private fun getLocalGenZFallback(message: String): String {
        val lowercaseMsg = message.lowercase()
        return when {
            lowercaseMsg.contains("sad") || lowercaseMsg.contains("depress") || lowercaseMsg.contains("anxious") || lowercaseMsg.contains("stressed") -> {
                "Oh bestie, I hear you. Take a deep, slow breath right now. No pressure, you're doing amazing. fr fr. Have you checked out the 'Motivation' voice room in Interest Hubs? Sending you the biggest virtual hug. 🫂💜"
            }
            lowercaseMsg.contains("study") || lowercaseMsg.contains("homework") || lowercaseMsg.contains("exam") || lowercaseMsg.contains("school") -> {
                "Ugh, school grind is real! 📚 I highly recommend joining the 'Study Planet' mood space or 'Matcha Study Lounge' in the hubs. Let's crush this goal. You've got major main character energy today! ✨"
            }
            lowercaseMsg.contains("bored") || lowercaseMsg.contains("game") || lowercaseMsg.contains("gaming") -> {
                "Bored? Never! Let's hop on 'Gaming Planet' 🎮 or start a retro match in 'Retro Gamers Club'. There's a bunch of people looking for a co-op buddy right now! 🕹️"
            }
            lowercaseMsg.contains("music") || lowercaseMsg.contains("song") || lowercaseMsg.contains("beat") -> {
                "Music is literally life! 🎧 Have you heard violet's new beat reel? It's absolute fire. Join 'Music Planet' to jam with others on the same wavelength right now. 🎹✨"
            }
            lowercaseMsg.contains("help") || lowercaseMsg.contains("safety") || lowercaseMsg.contains("report") || lowercaseMsg.contains("bully") -> {
                "Your safety is my top priority, bestie! 🔒 VYBE uses real-time AI moderation, and you can report/block anyone instantly using the top corner buttons. If you ever feel unsafe, please tap the red Shield icon in the corner to trigger emergency tools immediately. You're safe here! ❤️"
            }
            else -> {
                "Vibe check passed! 🚀 I'm so glad we're besties. If you want mental wellness tips, study support, or just some music/gaming clubs suggestions, I got you! What's on your mind? fr fr"
            }
        }
    }
}
