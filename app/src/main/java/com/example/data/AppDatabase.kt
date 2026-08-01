package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        Reel::class,
        ChatMessage::class,
        CommunityClub::class,
        AnonymousQuestion::class,
        GrowthJournalEntry::class,
        SkillSwapOffer::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun reelDao(): ReelDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun communityClubDao(): CommunityClubDao
    abstract fun anonymousQuestionDao(): AnonymousQuestionDao
    abstract fun growthJournalDao(): GrowthJournalDao
    abstract fun skillSwapDao(): SkillSwapDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vybe_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
