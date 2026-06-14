package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- 1. Entities & Room Annotations ---

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val text: String,
    val analyzedEmotion: String = "Reflecting",
    val academicStress: Int = 50,
    val motivation: Int = 50,
    val confidence: Int = 50,
    val focus: Int = 50,
    val sleepHealth: Int = 50,
    val burnoutRisk: Int = 50,
    val stressors: String = "",
    val companionFeedback: String = ""
)

@Entity(tableName = "wellness_profiles")
data class WellnessProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis(),
    val academicStress: Int = 50,
    val motivation: Int = 50,
    val confidence: Int = 50,
    val focus: Int = 50,
    val sleepHealth: Int = 50,
    val burnoutRisk: Int = 50,
    val recommendationSummary: String = "",
    val stressTrend: String = "Stable profile",
    val motivationTrend: String = "Sufficient motivation",
    val burnoutTrend: String = "Low burnout risk",
    val topStressDrivers: String = "None identified",
    val personalizedRecommendation: String = "Log another reflection in 'Journal Log' to generate personalized advice.",
    val circleRecommendations: String = "AI & Technology, Career Growth",
    val reasoningContext: String = ""
)

@Entity(tableName = "coach_messages")
data class CoachMessage(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val circle: String, // "AI & Technology", "Career Growth", "Fitness", "Music"
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isModerated: Boolean = false,
    val rewrittenAlternative: String = "",
    val likesCount: Int = 0
)

@Entity(tableName = "community_comments")
data class CommunityComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- 2. DAO Interfaces ---

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllJournalsFlow(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries ORDER BY date DESC LIMIT 5")
    suspend fun getRecentJournals(): List<JournalEntry>

    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    suspend fun getAllJournals(): List<JournalEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(entry: JournalEntry)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalById(id: Int)

    @Query("DELETE FROM journal_entries")
    suspend fun clearAllJournals()
}

@Dao
interface WellnessProfileDao {
    @Query("SELECT * FROM wellness_profiles ORDER BY lastUpdated DESC")
    fun getAllProfilesFlow(): Flow<List<WellnessProfile>>

    @Query("SELECT * FROM wellness_profiles ORDER BY lastUpdated DESC LIMIT 1")
    fun getLatestProfileFlow(): Flow<WellnessProfile?>

    @Query("SELECT * FROM wellness_profiles ORDER BY lastUpdated DESC")
    suspend fun getAllProfiles(): List<WellnessProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: WellnessProfile)

    @Query("DELETE FROM wellness_profiles")
    suspend fun clearProfiles()
}

@Dao
interface CoachMessageDao {
    @Query("SELECT * FROM coach_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<CoachMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: CoachMessage)

    @Query("DELETE FROM coach_messages")
    suspend fun clearAllMessages()
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getAllPostsFlow(): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE circle = :circle ORDER BY timestamp DESC")
    fun getPostsByCircleFlow(circle: String): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    suspend fun getAllPosts(): List<CommunityPost>

    @Query("SELECT * FROM community_comments ORDER BY timestamp DESC")
    suspend fun getAllComments(): List<CommunityComment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPost)

    @Query("UPDATE community_posts SET likesCount = likesCount + 1 WHERE id = :id")
    suspend fun incrementLikes(id: Int)

    @Query("DELETE FROM community_posts WHERE id = :id")
    suspend fun deletePostById(id: Int)

    // Comments
    @Query("SELECT * FROM community_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPostFlow(postId: Int): Flow<List<CommunityComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommunityComment)
}

// --- 3. AppDatabase Class ---

@Database(
    entities = [
        JournalEntry::class,
        WellnessProfile::class,
        CoachMessage::class,
        CommunityPost::class,
        CommunityComment::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun wellnessProfileDao(): WellnessProfileDao
    abstract fun coachMessageDao(): CoachMessageDao
    abstract fun communityDao(): CommunityDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mentracare_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- 4. Repository Pattern ---

class MentraRepository(private val db: AppDatabase) {
    val journalDao = db.journalDao()
    val wellnessProfileDao = db.wellnessProfileDao()
    val coachMessageDao = db.coachMessageDao()
    val communityDao = db.communityDao()

    // Journal Flow
    val allJournals: Flow<List<JournalEntry>> = journalDao.getAllJournalsFlow()

    suspend fun getRecentJournals(): List<JournalEntry> = journalDao.getRecentJournals()

    suspend fun getAllJournals(): List<JournalEntry> = journalDao.getAllJournals()

    suspend fun insertJournal(entry: JournalEntry) {
        journalDao.insertJournal(entry)
    }

    suspend fun deleteJournalById(id: Int) {
        journalDao.deleteJournalById(id)
    }

    suspend fun clearJournals() {
        journalDao.clearAllJournals()
    }

    // Wellness Profile Flow
    val latestProfile: Flow<WellnessProfile?> = wellnessProfileDao.getLatestProfileFlow()
    val allProfiles: Flow<List<WellnessProfile>> = wellnessProfileDao.getAllProfilesFlow()

    suspend fun getAllProfiles(): List<WellnessProfile> = wellnessProfileDao.getAllProfiles()

    suspend fun insertProfile(profile: WellnessProfile) {
        wellnessProfileDao.insertProfile(profile)
    }

    suspend fun clearProfiles() {
        wellnessProfileDao.clearProfiles()
    }

    // Coach Message Flow
    val allMessages: Flow<List<CoachMessage>> = coachMessageDao.getAllMessagesFlow()

    suspend fun insertMessage(message: CoachMessage) {
        coachMessageDao.insertMessage(message)
    }

    suspend fun clearAllMessages() {
        coachMessageDao.clearAllMessages()
    }

    // Community Flow
    val allPosts: Flow<List<CommunityPost>> = communityDao.getAllPostsFlow()

    fun getPostsByCircle(circle: String): Flow<List<CommunityPost>> =
        communityDao.getPostsByCircleFlow(circle)

    suspend fun getAllPosts(): List<CommunityPost> = communityDao.getAllPosts()

    suspend fun getAllComments(): List<CommunityComment> = communityDao.getAllComments()

    suspend fun insertPost(post: CommunityPost) {
        communityDao.insertPost(post)
    }

    suspend fun incrementLikes(postId: Int) {
        communityDao.incrementLikes(postId)
    }

    suspend fun deletePostById(postId: Int) {
        communityDao.deletePostById(postId)
    }

    fun getCommentsForPost(postId: Int): Flow<List<CommunityComment>> =
        communityDao.getCommentsForPostFlow(postId)

    suspend fun insertComment(comment: CommunityComment) {
        communityDao.insertComment(comment)
    }
}
