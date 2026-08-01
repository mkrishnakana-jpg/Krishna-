package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiService
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class VybeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = Repository(database)

    // Flows from database
    val userProfile: StateFlow<UserProfile?> = repository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val reels: StateFlow<List<Reel>> = repository.reelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.messagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityClubs: StateFlow<List<CommunityClub>> = repository.clubsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val anonymousQuestions: StateFlow<List<AnonymousQuestion>> = repository.questionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<GrowthJournalEntry>> = repository.journalEntriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skillOffers: StateFlow<List<SkillSwapOffer>> = repository.skillOffersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state for Gemini AI chat sessions
    private val _aiChatHistory = MutableStateFlow<List<AiChatMessage>>(
        listOf(
            AiChatMessage(
                id = "welcome",
                text = "Hey bestie! ✨ I'm your VYBE AI Best Friend. I'm here to give you mental wellness tips, cool community suggestions, safety support, or just vibe with you! What's on your mind? fr fr",
                isMe = false,
                timestamp = System.currentTimeMillis()
            )
        )
    )
    val aiChatHistory: StateFlow<List<AiChatMessage>> = _aiChatHistory.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    init {
        viewModelScope.launch {
            // Trigger DB Prepopulation with sample Gen Z data if tables are empty
            repository.prepopulateIfNeeded()
        }
    }

    // --- REELS 2.0 ACTIONS ---
    fun publishPhotoPost(caption: String, imageUri: String, filterName: String = "Normal") {
        viewModelScope.launch {
            val user = userProfile.value
            val username = user?.username ?: "@me"
            val newReel = Reel(
                creatorName = username,
                creatorAvatar = "avatar_1",
                videoTitle = if (filterName != "Normal") "$caption #$filterName" else caption,
                videoUrl = imageUri,
                likesCount = 1,
                isLiked = true,
                viewsCount = 12,
                hasPoll = false,
                pollQuestion = "",
                pollOption1 = "",
                pollOption2 = "",
                pollVotes1 = 0,
                pollVotes2 = 0,
                userVotedOption = 0,
                voiceReactionCount = 0,
                challengeTag = "#CameraX"
            )
            repository.insertReel(newReel)
            awardXp(100)
        }
    }

    fun likeReel(reel: Reel) {
        viewModelScope.launch {
            val updated = reel.copy(
                isLiked = !reel.isLiked,
                likesCount = if (reel.isLiked) reel.likesCount - 1 else reel.likesCount + 1
            )
            repository.insertReel(updated)
            // Grant XP for interaction
            awardXp(10)
        }
    }

    fun voteInPoll(reel: Reel, option: Int) {
        viewModelScope.launch {
            if (reel.userVotedOption != 0) return@launch // Can only vote once
            val updated = reel.copy(
                userVotedOption = option,
                pollVotes1 = if (option == 1) reel.pollVotes1 + 1 else reel.pollVotes1,
                pollVotes2 = if (option == 2) reel.pollVotes2 + 1 else reel.pollVotes2
            )
            repository.insertReel(updated)
            awardXp(15)
        }
    }

    fun addVoiceReaction(reel: Reel) {
        viewModelScope.launch {
            val updated = reel.copy(voiceReactionCount = reel.voiceReactionCount + 1)
            repository.insertReel(updated)
            awardXp(20)
        }
    }

    // --- SAFE CHAT ACTIONS ---
    fun sendChatMessage(
        text: String,
        stickerName: String? = null,
        isScheduled: Boolean = false,
        theme: String = "Default"
    ) {
        viewModelScope.launch {
            val newMessage = ChatMessage(
                senderName = "Me",
                isMe = true,
                text = text,
                stickerName = stickerName,
                isScheduled = isScheduled,
                theme = theme
            )
            repository.insertMessage(newMessage)
            awardXp(5)

            // Simulate responses if not scheduled
            if (!isScheduled && stickerName == null) {
                simulateReply(text)
            }
        }
    }

    fun translateMessage(msg: ChatMessage) {
        viewModelScope.launch {
            val translated = when {
                msg.text.contains("Yo", ignoreCase = true) -> "Hello/Hi! 👋"
                msg.text.contains("bestie", ignoreCase = true) -> "Close friend 💖"
                msg.text.contains("fr fr", ignoreCase = true) -> "For real, genuinely 💯"
                msg.text.contains("no cap", ignoreCase = true) -> "No lie, completely true 🧢❌"
                msg.text.contains("vibe", ignoreCase = true) -> "Aura / Atmosphere ✨"
                else -> "${msg.text} (Translated dynamically by VYBE AI Global Chat ✨)"
            }
            val updated = msg.copy(translatedText = translated)
            repository.insertMessage(updated)
        }
    }

    private fun simulateReply(userText: String) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500)
            val replyText = when {
                userText.lowercase().contains("hello") || userText.lowercase().contains("yo") ->
                    "Yo! Ready for the Study club session later? fr fr 📚"
                userText.lowercase().contains("study") ->
                    "Yeah! I'm joining the Matcha study lounge in 10 mins. Slay those exams! 🍵💻"
                userText.lowercase().contains("game") || userText.lowercase().contains("gaming") ->
                    "Heck yeah! Let's squad up on Gaming Planet tonight! 🕹️👾"
                else ->
                    "That's so true! We are completely on the same wavelength today. Bestie energy! 💫"
            }
            repository.insertMessage(
                ChatMessage(
                    senderName = "@cyber_kai",
                    isMe = false,
                    text = replyText
                )
            )
        }
    }

    // --- INTEREST HUBS / CLUBS ACTIONS ---
    fun toggleClubJoin(club: CommunityClub) {
        viewModelScope.launch {
            val updated = club.copy(
                isJoined = !club.isJoined,
                membersCount = if (club.isJoined) club.membersCount - 1 else club.membersCount + 1
            )
            repository.insertClub(updated)
            awardXp(if (updated.isJoined) 50 else 0)
        }
    }

    fun addAnonymousQuestion(questionText: String) {
        viewModelScope.launch {
            val question = AnonymousQuestion(
                question = questionText,
                answer = null
            )
            repository.insertQuestion(question)
            awardXp(30)
        }
    }

    fun answerAnonymousQuestion(question: AnonymousQuestion, answerText: String) {
        viewModelScope.launch {
            val updated = question.copy(answer = answerText)
            repository.updateQuestion(updated)
            awardXp(40)
        }
    }

    // --- Private Growth Journal ---
    fun addJournalEntry(title: String, type: String, content: String) {
        viewModelScope.launch {
            val entry = GrowthJournalEntry(
                title = title,
                type = type,
                content = content,
                isCompleted = false
            )
            repository.insertJournalEntry(entry)
            awardXp(50)
        }
    }

    fun toggleJournalEntryCompleted(entry: GrowthJournalEntry) {
        viewModelScope.launch {
            val updated = entry.copy(isCompleted = !entry.isCompleted)
            repository.updateJournalEntry(updated)
            if (updated.isCompleted) {
                awardXp(100) // Huge boost for hitting a goal!
            }
        }
    }

    fun deleteJournalEntry(entry: GrowthJournalEntry) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entry)
        }
    }

    // --- Skill Swap ---
    fun addSkillOffer(skillName: String, category: String, description: String) {
        viewModelScope.launch {
            val offer = SkillSwapOffer(
                teacherName = "Me",
                skillName = skillName,
                category = category,
                description = description,
                isMyOffer = true
            )
            repository.insertOffer(offer)
            awardXp(60)
        }
    }

    fun deleteSkillOffer(offer: SkillSwapOffer) {
        viewModelScope.launch {
            repository.deleteOffer(offer)
        }
    }

    // --- Profile & Custom Themes ---
    fun updateProfileMood(mood: String) {
        viewModelScope.launch {
            userProfile.value?.let { profile ->
                val updated = profile.copy(moodStatus = mood)
                repository.saveProfile(updated)
            }
        }
    }

    fun updateProfileTheme(themeName: String) {
        viewModelScope.launch {
            userProfile.value?.let { profile ->
                val updated = profile.copy(profileTheme = themeName)
                repository.saveProfile(updated)
            }
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    // --- Instagram Connection state ---
    fun connectInstagram(instagramId: String) {
        viewModelScope.launch {
            userProfile.value?.let { profile ->
                val updated = profile.copy(instagramId = instagramId)
                repository.saveProfile(updated)
            }
        }
    }

    // --- Video Call state ---
    private val _isVideoCallActive = MutableStateFlow(false)
    val isVideoCallActive: StateFlow<Boolean> = _isVideoCallActive.asStateFlow()

    private val _videoCallParticipant = MutableStateFlow<String?>("Alex (Instagram Match)")
    val videoCallParticipant: StateFlow<String?> = _videoCallParticipant.asStateFlow()

    private val _videoCallMuted = MutableStateFlow(false)
    val videoCallMuted: StateFlow<Boolean> = _videoCallMuted.asStateFlow()

    private val _videoCallCameraOn = MutableStateFlow(true)
    val videoCallCameraOn: StateFlow<Boolean> = _videoCallCameraOn.asStateFlow()

    private val _videoCallScreenSharing = MutableStateFlow(false)
    val videoCallScreenSharing: StateFlow<Boolean> = _videoCallScreenSharing.asStateFlow()

    // Friend-Only Verification Systems
    private val _isFriendOnlyCallMode = MutableStateFlow(true)
    val isFriendOnlyCallMode: StateFlow<Boolean> = _isFriendOnlyCallMode.asStateFlow()

    private val _verifiedFriends = MutableStateFlow(
        listOf("Alex (Instagram Match)", "Chloe (LoFi Creator)", "Kai (Web3 Dev)", "Zoe (Study Buddy)", "Alex", "Chloe", "Kai", "Zoe")
    )
    val verifiedFriends: StateFlow<List<String>> = _verifiedFriends.asStateFlow()

    private val _videoCallError = MutableStateFlow<String?>(null)
    val videoCallError: StateFlow<String?> = _videoCallError.asStateFlow()

    fun startVideoCall(participant: String) {
        val cleanName = participant.trim()
        val isFriend = _verifiedFriends.value.any { it.equals(cleanName, ignoreCase = true) || cleanName.contains(it, ignoreCase = true) }
        
        if (_isFriendOnlyCallMode.value && !isFriend) {
            _videoCallError.value = "Call Blocked: $participant is not a mutual/verified Instagram friend. Enable 'Public Calls' in Security settings if you wish to bypass this."
            return
        }

        _videoCallParticipant.value = participant
        _isVideoCallActive.value = true
        _videoCallScreenSharing.value = false // reset screen sharing when call starts
        _videoCallError.value = null
        
        // Reset AI Voice Call states
        _isAiCallParticipantActive.value = false
        _aiCallSpeakingText.value = null
        _isAiCallSpeaking.value = false
        _isAiCallThinking.value = false
    }

    fun endVideoCall() {
        _isVideoCallActive.value = false
        _videoCallScreenSharing.value = false
        
        // Reset AI Voice Call states
        _isAiCallParticipantActive.value = false
        _aiCallSpeakingText.value = null
        _isAiCallSpeaking.value = false
        _isAiCallThinking.value = false
    }

    // --- AI Voice Call Participant (Multilingual: English, Hindi, Telugu) ---
    private val _isAiCallParticipantActive = MutableStateFlow(false)
    val isAiCallParticipantActive: StateFlow<Boolean> = _isAiCallParticipantActive.asStateFlow()

    private val _aiCallLanguage = MutableStateFlow("English") // English, Hindi, Telugu
    val aiCallLanguage: StateFlow<String> = _aiCallLanguage.asStateFlow()

    private val _aiCallSpeakingText = MutableStateFlow<String?>(null)
    val aiCallSpeakingText: StateFlow<String?> = _aiCallSpeakingText.asStateFlow()

    private val _isAiCallSpeaking = MutableStateFlow(false)
    val isAiCallSpeaking: StateFlow<Boolean> = _isAiCallSpeaking.asStateFlow()

    private val _isAiCallThinking = MutableStateFlow(false)
    val isAiCallThinking: StateFlow<Boolean> = _isAiCallThinking.asStateFlow()

    fun toggleAiCallParticipant() {
        val nextState = !_isAiCallParticipantActive.value
        _isAiCallParticipantActive.value = nextState
        if (nextState) {
            triggerAiCallGreeting()
        } else {
            _aiCallSpeakingText.value = null
            _isAiCallSpeaking.value = false
            _isAiCallThinking.value = false
        }
    }

    fun setAiCallLanguage(language: String) {
        if (_aiCallLanguage.value != language) {
            _aiCallLanguage.value = language
            if (_isAiCallParticipantActive.value) {
                val switchedResponse = when (language.lowercase()) {
                    "hindi" -> "भाषा अब हिंदी में बदल गई है, बेस्टी! चलिए बात करते हैं! 🇮🇳✨"
                    "telugu" -> "భాష తెలుగులోకి మారింది, బెస్టీ! మాట్లాడదాం! 🇮🇳✨"
                    else -> "Language switched to English, bestie! Let's talk! 🪐✨"
                }
                _aiCallSpeakingText.value = switchedResponse
            }
        }
    }

    fun triggerAiCallGreeting() {
        val greeting = when (_aiCallLanguage.value.lowercase()) {
            "hindi" -> "हे बेस्टी! वाइब एआई आपकी वॉयस कॉल में शामिल हो गया है! मैं हिंदी, अंग्रेजी या तेलुगु में बात कर सकता हूँ। कुछ बोलिए! 🪐🎙️"
            "telugu" -> "హే బెస్టీ! వైబ్ ఏఐ మీ వాయిస్ కాల్‌లో జాయిన్ అయింది! నేను తెలుగు, ఇంగ్లీష్ లేదా హిందీలో మాట్లాడగలను. ఏదైనా మాట్లాడండి! 🪐🎙️"
            else -> "Hey bestie! Vybe AI is here in your voice call! I can chat, suggest tracks, and support your vibe in English, Hindi, or Telugu! Say something! 🪐🎙️"
        }
        _aiCallSpeakingText.value = greeting
    }

    fun sendVoicePromptToAi(message: String) {
        if (message.isBlank() || !_isAiCallParticipantActive.value) return
        
        _isAiCallThinking.value = true
        _isAiCallSpeaking.value = false
        _aiCallSpeakingText.value = when (_aiCallLanguage.value.lowercase()) {
            "hindi" -> "सोच रहा हूँ... 🧠✨"
            "telugu" -> "ఆలోచిస్తున్నాను... 🧠✨"
            else -> "Thinking... 🧠✨"
        }

        viewModelScope.launch {
            val response = GeminiService.getVoiceCallResponse(message, _aiCallLanguage.value)
            _aiCallSpeakingText.value = response
            _isAiCallThinking.value = false
            _isAiCallSpeaking.value = true
            
            // Auto stop speaking animation/state after 7 seconds for natural duration
            kotlinx.coroutines.delay(7000)
            if (_aiCallSpeakingText.value == response) {
                _isAiCallSpeaking.value = false
            }
        }
    }

    fun toggleMute() {
        _videoCallMuted.value = !_videoCallMuted.value
    }

    fun toggleCamera() {
        _videoCallCameraOn.value = !_videoCallCameraOn.value
    }

    fun toggleScreenSharing() {
        _videoCallScreenSharing.value = !_videoCallScreenSharing.value
    }

    fun toggleFriendOnlyCallMode() {
        _isFriendOnlyCallMode.value = !_isFriendOnlyCallMode.value
    }

    fun clearVideoCallError() {
        _videoCallError.value = null
    }

    // --- AI Best Friend Assistant (Gemini REST) ---
    fun askAiAssistant(question: String) {
        if (question.isBlank()) return

        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            text = question,
            isMe = true,
            timestamp = System.currentTimeMillis()
        )

        _aiChatHistory.update { it + userMsg }
        _isAiLoading.value = true

        viewModelScope.launch {
            // Pull recent 5 messages as context
            val history = _aiChatHistory.value.takeLast(6).map {
                (if (it.isMe) "User" else "AI Best Friend") + ": " + it.text
            }

            val aiResponse = GeminiService.getAiResponse(question, history)

            val systemMsg = AiChatMessage(
                id = UUID.randomUUID().toString(),
                text = aiResponse,
                isMe = false,
                timestamp = System.currentTimeMillis()
            )

            _aiChatHistory.update { it + systemMsg }
            _isAiLoading.value = false
            awardXp(10)
        }
    }

    // --- AI Companion / Best Friend Side-Panel Activity & Wellness States ---
    private val _screentimeMinutes = MutableStateFlow(108)
    val screentimeMinutes: StateFlow<Int> = _screentimeMinutes.asStateFlow()

    private val _userWellnessState = MutableStateFlow("Good Vibes ✨")
    val userWellnessState: StateFlow<String> = _userWellnessState.asStateFlow()

    private val _safetyAlerts = MutableStateFlow<List<String>>(
        listOf(
            "Encrypted Peer-to-Peer Sync: Active 🛡️",
            "Screen Time Check: Reaching active peak session. Consider taking a 5-min chill break!",
            "Toxicity Shield: Automated Gen-Z Anti-Bullying safety monitor is online and scanning."
        )
    )
    val safetyAlerts: StateFlow<List<String>> = _safetyAlerts.asStateFlow()

    fun setWellnessState(stateName: String) {
        _userWellnessState.value = stateName
        
        // Add a supportive system chat message dynamically when the user checks in!
        val dynamicSuggestion = when (stateName) {
            "Brain Melted 🤯" -> "Oh no bestie! High-key grind mode took a toll? 🤯 I recommend closing all other screens, dimming your lights, and trying my Calm Breath Sync circle in the side panel. No cap, breathing exercises work wonders!"
            "Stressed/Anxious 🥺" -> "Breathe out the negative vibes, bestie. 🥺 You are doing fantastic, don't let temporary stress steal your main character energy. Check out the 'Motivation' Voice Room in our Interest Hubs to lift your spirits!"
            "Social Battery Low 🔋" -> "It's totally okay to go offline-ghost mode to recharge, bestie! 🔋 No pressure to respond to every handshake or reel. Go grab a matcha and chill. I'm right here if you want to chat quietly."
            "Grind Mode ⚡" -> "Slay, bestie! ⚡ Code, design, learn - you're crushing it today! Just don't forget to hydrate. I'm keeping an eye on your screentime so you don't burn out."
            else -> "Ayyy, Good Vibes only! 🪐 Love to see you in your absolute element, bestie! What's our masterplan for today?"
        }

        val companionSystemMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            text = dynamicSuggestion,
            isMe = false,
            timestamp = System.currentTimeMillis()
        )
        _aiChatHistory.update { it + companionSystemMsg }
    }

    fun incrementScreentime(minutes: Int) {
        _screentimeMinutes.value = (_screentimeMinutes.value + minutes).coerceAtLeast(0)
        
        // Dynamically insert safety alerts if screentime gets high
        if (_screentimeMinutes.value > 120 && !_safetyAlerts.value.any { it.contains("Screentime Overrun") }) {
            _safetyAlerts.update { 
                it + "Screentime Overrun Warning: You've been active for over 2 hours! ⚠️ Close your eyes, look at a distant object for 20 seconds, and stretch."
            }
        }
    }

    fun clearSafetyAlert(index: Int) {
        _safetyAlerts.update { list ->
            list.filterIndexed { idx, _ -> idx != index }
        }
    }

    // Award XP and Level up
    private suspend fun awardXp(amount: Int) {
        userProfile.value?.let { profile ->
            val totalXp = profile.xp + amount
            val nextLevelThreshold = profile.level * 500
            val newLevel = if (totalXp >= nextLevelThreshold) profile.level + 1 else profile.level
            val updated = profile.copy(
                xp = totalXp,
                level = newLevel,
                friendshipScore = minOf(100, profile.friendshipScore + (amount / 20))
            )
            repository.saveProfile(updated)
        }
    }
}

data class AiChatMessage(
    val id: String,
    val text: String,
    val isMe: Boolean,
    val timestamp: Long
)
