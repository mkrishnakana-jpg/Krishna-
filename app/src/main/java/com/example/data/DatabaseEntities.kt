package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val bio: String,
    val moodStatus: String,
    val favoriteMusic: String,
    val interests: String, // Comma-separated (e.g. "Coding,Gaming,Design")
    val creatorBadge: Boolean,
    val friendshipScore: Int,
    val xp: Int,
    val level: Int,
    val profileTheme: String, // "Cyberpunk", "Ocean", "Sunset", "Forest"
    val instagramId: String? = null
) : Serializable

@Entity(tableName = "reels")
data class Reel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val creatorName: String,
    val creatorAvatar: String,
    val videoTitle: String,
    val videoUrl: String,
    val likesCount: Int,
    val isLiked: Boolean,
    val viewsCount: Int,
    val hasPoll: Boolean,
    val pollQuestion: String,
    val pollOption1: String,
    val pollOption2: String,
    val pollVotes1: Int,
    val pollVotes2: Int,
    val userVotedOption: Int, // 0 = none, 1 = option1, 2 = option2
    val voiceReactionCount: Int,
    val challengeTag: String
) : Serializable

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val isMe: Boolean,
    val text: String,
    val translatedText: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val stickerName: String? = null,
    val isScheduled: Boolean = false,
    val theme: String = "Default"
) : Serializable

@Entity(tableName = "community_clubs")
data class CommunityClub(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Gaming", "Music", "Study", "Sports", "Art"
    val description: String,
    val membersCount: Int,
    val isJoined: Boolean
) : Serializable

@Entity(tableName = "anonymous_questions")
data class AnonymousQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val answer: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "growth_journal_entries")
data class GrowthJournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "Memory", "Goal", "Achievement"
    val content: String,
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "skill_swap_offers")
data class SkillSwapOffer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teacherName: String,
    val skillName: String,
    val category: String, // "Coding", "Design", "Music", "Languages", "Sports"
    val description: String,
    val isMyOffer: Boolean
) : Serializable
