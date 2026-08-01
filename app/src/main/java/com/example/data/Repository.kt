package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class Repository(private val database: AppDatabase) {

    val userProfileFlow: Flow<UserProfile?> = database.userProfileDao().getUserProfileFlow()
    val reelsFlow: Flow<List<Reel>> = database.reelDao().getReelsFlow()
    val messagesFlow: Flow<List<ChatMessage>> = database.chatMessageDao().getMessagesFlow()
    val clubsFlow: Flow<List<CommunityClub>> = database.communityClubDao().getClubsFlow()
    val questionsFlow: Flow<List<AnonymousQuestion>> = database.anonymousQuestionDao().getQuestionsFlow()
    val journalEntriesFlow: Flow<List<GrowthJournalEntry>> = database.growthJournalDao().getJournalEntriesFlow()
    val skillOffersFlow: Flow<List<SkillSwapOffer>> = database.skillSwapDao().getSkillOffersFlow()

    suspend fun getProfileDirect(): UserProfile? = withContext(Dispatchers.IO) {
        database.userProfileDao().getUserProfile()
    }

    suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        database.userProfileDao().insertUserProfile(profile)
    }

    suspend fun insertReel(reel: Reel) = withContext(Dispatchers.IO) {
        database.reelDao().insertReel(reel)
    }

    suspend fun updateReel(reel: Reel) = withContext(Dispatchers.IO) {
        database.reelDao().updateReel(reel)
    }

    suspend fun insertMessage(msg: ChatMessage) = withContext(Dispatchers.IO) {
        database.chatMessageDao().insertMessage(msg)
    }

    suspend fun clearMessages() = withContext(Dispatchers.IO) {
        database.chatMessageDao().clearAllMessages()
    }

    suspend fun insertClub(club: CommunityClub) = withContext(Dispatchers.IO) {
        database.communityClubDao().insertClub(club)
    }

    suspend fun updateClub(club: CommunityClub) = withContext(Dispatchers.IO) {
        database.communityClubDao().updateClub(club)
    }

    suspend fun insertQuestion(question: AnonymousQuestion) = withContext(Dispatchers.IO) {
        database.anonymousQuestionDao().insertQuestion(question)
    }

    suspend fun updateQuestion(question: AnonymousQuestion) = withContext(Dispatchers.IO) {
        database.anonymousQuestionDao().updateQuestion(question)
    }

    suspend fun insertJournalEntry(entry: GrowthJournalEntry) = withContext(Dispatchers.IO) {
        database.growthJournalDao().insertJournalEntry(entry)
    }

    suspend fun updateJournalEntry(entry: GrowthJournalEntry) = withContext(Dispatchers.IO) {
        database.growthJournalDao().updateJournalEntry(entry)
    }

    suspend fun deleteJournalEntry(entry: GrowthJournalEntry) = withContext(Dispatchers.IO) {
        database.growthJournalDao().deleteJournalEntry(entry)
    }

    suspend fun insertOffer(offer: SkillSwapOffer) = withContext(Dispatchers.IO) {
        database.skillSwapDao().insertOffer(offer)
    }

    suspend fun deleteOffer(offer: SkillSwapOffer) = withContext(Dispatchers.IO) {
        database.skillSwapDao().deleteOffer(offer)
    }

    // Prepopulate if DB is empty
    suspend fun prepopulateIfNeeded() = withContext(Dispatchers.IO) {
        val currentProfile = database.userProfileDao().getUserProfile()
        if (currentProfile == null) {
            // 1. Initial User Profile
            database.userProfileDao().insertUserProfile(
                UserProfile(
                    id = 1,
                    username = "@vybe_creator",
                    bio = "Creating futuristic vibes 🌌 | Code, Design & Chill | Be Real. Be Heard. Be You. ✨",
                    moodStatus = "Creative Planet 🎨",
                    favoriteMusic = "Billie Eilish - LUNCH 🎧",
                    interests = "Coding,Gaming,Design,Music,Anime",
                    creatorBadge = true,
                    friendshipScore = 85,
                    xp = 1250,
                    level = 5,
                    profileTheme = "Cyberpunk"
                )
            )

            // 2. Initial Reels
            database.reelDao().insertAllReels(
                listOf(
                    Reel(
                        creatorName = "@cyber_kai",
                        creatorAvatar = "Kai",
                        videoTitle = "Coding a 3D glassmorphic planet UI in under 10 minutes! Who wants the code? 💻🌌 #DevChallenge",
                        videoUrl = "",
                        likesCount = 1240,
                        isLiked = false,
                        viewsCount = 9800,
                        hasPoll = true,
                        pollQuestion = "Will AI replace designers?",
                        pollOption1 = "No way!",
                        pollOption2 = "Maybe soon",
                        pollVotes1 = 345,
                        pollVotes2 = 120,
                        userVotedOption = 0,
                        voiceReactionCount = 48,
                        challengeTag = "DevChallenge"
                    ),
                    Reel(
                        creatorName = "@music_violet",
                        creatorAvatar = "Violet",
                        videoTitle = "Cozy Lofi Bedroom Beat session 🎹💤 Grab a cup of matcha and study with me! #LofiVibes",
                        videoUrl = "",
                        likesCount = 890,
                        isLiked = true,
                        viewsCount = 4500,
                        hasPoll = false,
                        pollQuestion = "",
                        pollOption1 = "",
                        pollOption2 = "",
                        pollVotes1 = 0,
                        pollVotes2 = 0,
                        userVotedOption = 0,
                        voiceReactionCount = 15,
                        challengeTag = "LofiVibes"
                    ),
                    Reel(
                        creatorName = "@gamer_zen",
                        creatorAvatar = "Zen",
                        videoTitle = "Beating the hardest boss in Elden Ring blindfolded! 🎮😱 Subscribe or suffer! #BlindfoldChallenge",
                        videoUrl = "",
                        likesCount = 3400,
                        isLiked = false,
                        viewsCount = 25000,
                        hasPoll = true,
                        pollQuestion = "Have you beaten Elden Ring?",
                        pollOption1 = "Yes, master!",
                        pollOption2 = "Too hard...",
                        pollVotes1 = 890,
                        pollVotes2 = 1120,
                        userVotedOption = 0,
                        voiceReactionCount = 120,
                        challengeTag = "BlindfoldChallenge"
                    )
                )
            )

            // 3. Initial Chat History
            database.chatMessageDao().insertMessage(
                ChatMessage(
                    senderName = "@cyber_kai",
                    isMe = false,
                    text = "Yo! Did you check out the new Study Planet room?",
                    timestamp = System.currentTimeMillis() - 3600000
                )
            )
            database.chatMessageDao().insertMessage(
                ChatMessage(
                    senderName = "Me",
                    isMe = true,
                    text = "Not yet! Is anyone studying coding there?",
                    timestamp = System.currentTimeMillis() - 3000000
                )
            )
            database.chatMessageDao().insertMessage(
                ChatMessage(
                    senderName = "@cyber_kai",
                    isMe = false,
                    text = "Yeah, Kai and Violet are working on a React project. Join us! 🚀",
                    timestamp = System.currentTimeMillis() - 2400000
                )
            )

            // 4. Initial Community Clubs
            database.communityClubDao().insertAllClubs(
                listOf(
                    CommunityClub(
                        name = "Retro Gamers Club",
                        category = "Gaming",
                        description = "Discussing arcade classics, speedruns, and scheduling retro multiplayer parties! 🕹️👾",
                        membersCount = 1540,
                        isJoined = true
                    ),
                    CommunityClub(
                        name = "Matcha Study Lounge",
                        category = "Study",
                        description = "Late night study sessions, homework help, and cozy focus music. 🍵📚✍️",
                        membersCount = 2890,
                        isJoined = false
                    ),
                    CommunityClub(
                        name = "Synthesizer & Beats Club",
                        category = "Music",
                        description = "Sharing self-made beats, synthesizers, lofi tracks, and collaborating on mixes! 🎹🎚️",
                        membersCount = 980,
                        isJoined = true
                    ),
                    CommunityClub(
                        name = "Pixel Art & Design Hub",
                        category = "Art",
                        description = "Daily design challenges, UI/UX roast sessions, and collaborative canvas drawing! 🎨🖌️",
                        membersCount = 1120,
                        isJoined = false
                    )
                )
            )

            // 5. Initial Anonymous Questions
            database.anonymousQuestionDao().insertQuestion(
                AnonymousQuestion(
                    question = "What is the best way to start learning Kotlin for Android development in 2026?",
                    answer = "Jetpack Compose is absolutely the best! Start by building small interactive screens, understand State, and check out official Google Codelabs.",
                    timestamp = System.currentTimeMillis() - 86400000
                )
            )
            database.anonymousQuestionDao().insertQuestion(
                AnonymousQuestion(
                    question = "How do you handle exam stress when you feel like you've forgotten everything?",
                    answer = null,
                    timestamp = System.currentTimeMillis() - 43200000
                )
            )

            // 6. Initial Growth Journal Entries
            database.growthJournalDao().insertJournalEntry(
                GrowthJournalEntry(
                    title = "Complete VYBE App Draft UI",
                    type = "Goal",
                    content = "Build a beautiful glassmorphic home screen and wire up state management.",
                    isCompleted = true,
                    timestamp = System.currentTimeMillis() - 172800000
                )
            )
            database.growthJournalDao().insertJournalEntry(
                GrowthJournalEntry(
                    title = "Beat Kai at Speed Coding Challenge",
                    type = "Achievement",
                    content = "Built a responsive dark mode layout in 5 minutes! Kai was shocked ⚡💻",
                    isCompleted = true,
                    timestamp = System.currentTimeMillis() - 86400000
                )
            )
            database.growthJournalDao().insertJournalEntry(
                GrowthJournalEntry(
                    title = "Learn Jetpack Compose Canvas",
                    type = "Goal",
                    content = "Draw custom curves and dynamic orbital planets for the Mood space.",
                    isCompleted = false,
                    timestamp = System.currentTimeMillis()
                )
            )

            // 7. Initial Skill Swap Offers
            database.skillSwapDao().insertAllOffers(
                listOf(
                    SkillSwapOffer(
                        teacherName = "@cyber_kai",
                        skillName = "Kotlin & Compose UI",
                        category = "Coding",
                        description = "I'll teach you Compose Canvas and animations in exchange for electronic music theory tips! 🚀",
                        isMyOffer = false
                    ),
                    SkillSwapOffer(
                        teacherName = "@music_violet",
                        skillName = "Acoustic Guitar Basics",
                        category = "Music",
                        description = "Can teach simple fingerstyle chords. Looking for someone to help with beginner Japanese! 🎸🇯🇵",
                        isMyOffer = false
                    ),
                    SkillSwapOffer(
                        teacherName = "Me",
                        skillName = "UI/UX Figma Prototyping",
                        category = "Design",
                        description = "Can teach advanced auto-layout and interactive variables. Need help with sports photography! 🎨📸",
                        isMyOffer = true
                    )
                )
            )
        }
    }
}
