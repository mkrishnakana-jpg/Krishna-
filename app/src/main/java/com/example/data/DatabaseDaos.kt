package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id")
    fun getUserProfileFlow(id: Int = 1): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    suspend fun getUserProfile(id: Int = 1): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)
}

@Dao
interface ReelDao {
    @Query("SELECT * FROM reels ORDER BY id DESC")
    fun getReelsFlow(): Flow<List<Reel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: Reel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReels(reels: List<Reel>)

    @Update
    suspend fun updateReel(reel: Reel)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getMessagesFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllMessages()
}

@Dao
interface CommunityClubDao {
    @Query("SELECT * FROM community_clubs ORDER BY membersCount DESC")
    fun getClubsFlow(): Flow<List<CommunityClub>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClub(club: CommunityClub)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllClubs(clubs: List<CommunityClub>)

    @Update
    suspend fun updateClub(club: CommunityClub)
}

@Dao
interface AnonymousQuestionDao {
    @Query("SELECT * FROM anonymous_questions ORDER BY timestamp DESC")
    fun getQuestionsFlow(): Flow<List<AnonymousQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: AnonymousQuestion)

    @Update
    suspend fun updateQuestion(question: AnonymousQuestion)
}

@Dao
interface GrowthJournalDao {
    @Query("SELECT * FROM growth_journal_entries ORDER BY timestamp DESC")
    fun getJournalEntriesFlow(): Flow<List<GrowthJournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: GrowthJournalEntry)

    @Update
    suspend fun updateJournalEntry(entry: GrowthJournalEntry)

    @Delete
    suspend fun deleteJournalEntry(entry: GrowthJournalEntry)
}

@Dao
interface SkillSwapDao {
    @Query("SELECT * FROM skill_swap_offers ORDER BY id DESC")
    fun getSkillOffersFlow(): Flow<List<SkillSwapOffer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: SkillSwapOffer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOffers(offers: List<SkillSwapOffer>)

    @Delete
    suspend fun deleteOffer(offer: SkillSwapOffer)
}
