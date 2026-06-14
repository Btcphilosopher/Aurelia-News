package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- SCHEMA & ENTITIES ---

@Entity(tableName = "news_items")
data class NewsEntity(
    @PrimaryKey val newsId: String,
    val headline: String,
    val body: String,
    val summary: String,
    val category: String,
    val timestamp: Long,
    val publisherId: String,
    val contentHash: String,
    val signature: String,
    val sources: String, // Comma separated list
    val credibilityScore: Double, // 0.0 to 1.0
    val priceModel: String, // "FREE", "PAY_PER_ARTICLE", "PAY_PER_SUMMARY", "TIPS"
    val priceAmount: Double, // Micropayment cost in AURA credits
    val accessPolicy: String, // "FREE", "PAID", "VAULT"
    val versionHistory: String, // Semicolon separated, e.g., "v1: Draft; v2: Added citation;"
    val parentEventId: String? = null, // narrative graph
    val isCorrection: Boolean = false,
    val correctedNewsId: String? = null
)

@Entity(tableName = "user_vaults")
data class VaultEntity(
    @PrimaryKey val newsId: String,
    val isUnlocked: Boolean = false,
    val isSavedPermanently: Boolean = false,
    val offlineCached: Boolean = false,
    val annotations: String? = null, // JSON/String annotations
    val collectionTags: String = "", // Comma-separated tags
    val lastAccessTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "access_logs")
data class AccessLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val newsId: String,
    val action: String, // "UNLOCK", "SAVE", "VIEW", "ANNOTATE", "SYNC"
    val timestamp: Long = System.currentTimeMillis(),
    val details: String = ""
)

@Entity(tableName = "publishers")
data class PublisherEntity(
    @PrimaryKey val publisherId: String,
    val name: String,
    val accuracyRate: Double, // % e.g. 98.4
    val correctionCount: Int,
    val refundRate: Double,
    val verificationKey: String,
    val reputationScore: Double // 0.0 to 5.0
)

@Entity(tableName = "system_settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

// --- CONVERTERS ---
class AureliaConverters {
    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(",")
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String {
        return list?.joinToString(",") ?: ""
    }
}

// --- DATA ACCESS OBJECTS (DAOs) ---

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_items ORDER BY timestamp DESC")
    fun getAllNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM news_items WHERE newsId = :id LIMIT 1")
    suspend fun getNewsById(id: String): NewsEntity?

    @Query("SELECT * FROM news_items WHERE category = :category ORDER BY timestamp DESC")
    fun getNewsByCategory(category: String): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNews(newsList: List<NewsEntity>)

    @Query("DELETE FROM news_items")
    suspend fun clearAllNews()
}

@Dao
interface VaultDao {
    @Query("SELECT * FROM user_vaults")
    fun getAllVaultEntries(): Flow<List<VaultEntity>>

    @Query("SELECT * FROM user_vaults WHERE newsId = :id LIMIT 1")
    suspend fun getVaultEntryById(id: String): VaultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultEntry(entry: VaultEntity)

    @Query("UPDATE user_vaults SET isUnlocked = :unlocked WHERE newsId = :id")
    suspend fun setUnlockedStatus(id: String, unlocked: Boolean)

    @Query("UPDATE user_vaults SET isSavedPermanently = :saved, offlineCached = :offline WHERE newsId = :id")
    suspend fun setSavedStatus(id: String, saved: Boolean, offline: Boolean)

    @Query("UPDATE user_vaults SET annotations = :notes WHERE newsId = :id")
    suspend fun updateAnnotations(id: String, notes: String?)

    @Query("UPDATE user_vaults SET collectionTags = :tags WHERE newsId = :id")
    suspend fun updateCollectionTags(id: String, tags: String)

    @Query("DELETE FROM user_vaults WHERE newsId = :id")
    suspend fun deleteVaultEntry(id: String)
}

@Dao
interface AccessLogDao {
    @Query("SELECT * FROM access_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AccessLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AccessLogEntity)
}

@Dao
interface PublisherDao {
    @Query("SELECT * FROM publishers")
    fun getAllPublishers(): Flow<List<PublisherEntity>>

    @Query("SELECT * FROM publishers WHERE publisherId = :id LIMIT 1")
    suspend fun getPublisherById(id: String): PublisherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPublisher(pub: PublisherEntity)
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM system_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): SettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: SettingEntity)
}

// --- DATABASE SETUP ---

@Database(
    entities = [
        NewsEntity::class,
        VaultEntity::class,
        AccessLogEntity::class,
        PublisherEntity::class,
        SettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(AureliaConverters::class)
abstract class AureliaDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
    abstract fun vaultDao(): VaultDao
    abstract fun logDao(): AccessLogDao
    abstract fun publisherDao(): PublisherDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var INSTANCE: AureliaDatabase? = null

        fun getDatabase(context: android.content.Context): AureliaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AureliaDatabase::class.java,
                    "aurelia_news_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
