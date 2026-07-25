package com.example.telegramkeyboard.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM user_sessions WHERE id = 1")
    fun getSessionFlow(): Flow<UserSessionEntity?>

    @Query("SELECT * FROM user_sessions WHERE id = 1")
    suspend fun getSessionSync(): UserSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(session: UserSessionEntity)

    @Query("DELETE FROM user_sessions")
    suspend fun clearSession()
}

@Dao
interface QuickItemDao {
    @Query("SELECT * FROM quick_items WHERE type = :type ORDER BY lastUsedTimestamp DESC")
    fun getItemsByType(type: QuickItemType): Flow<List<QuickItemEntity>>

    @Query("SELECT * FROM quick_items WHERE isFavorite = 1 ORDER BY lastUsedTimestamp DESC")
    fun getFavorites(): Flow<List<QuickItemEntity>>

    @Query("SELECT * FROM quick_items ORDER BY lastUsedTimestamp DESC LIMIT 30")
    fun getRecents(): Flow<List<QuickItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<QuickItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: QuickItemEntity)

    @Query("UPDATE quick_items SET isFavorite = :isFav WHERE id = :id")
    suspend fun setFavorite(id: String, isFav: Boolean)

    @Query("UPDATE quick_items SET useCount = useCount + 1, lastUsedTimestamp = :now WHERE id = :id")
    suspend fun markUsed(id: String, now: Long = System.currentTimeMillis())
}

@Dao
interface LanguagePackDao {
    @Query("SELECT * FROM language_packs")
    fun getAllLanguages(): Flow<List<LanguagePackEntity>>

    @Query("SELECT * FROM language_packs WHERE isActive = 1")
    fun getActiveLanguages(): Flow<List<LanguagePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(pack: LanguagePackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(packs: List<LanguagePackEntity>)
}

@Dao
interface ChatCacheDao {
    @Query("SELECT * FROM chat_caches WHERE chatTitle = :title OR headerHash = :hash LIMIT 1")
    suspend fun findMatchingChat(title: String, hash: String): ChatCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatCacheEntity)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM keyboard_settings WHERE id = 1")
    fun getSettingsFlow(): Flow<KeyboardSettingsEntity?>

    @Query("SELECT * FROM keyboard_settings WHERE id = 1")
    suspend fun getSettingsSync(): KeyboardSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: KeyboardSettingsEntity)
}
