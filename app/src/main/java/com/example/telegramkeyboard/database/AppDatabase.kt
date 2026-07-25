package com.example.telegramkeyboard.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserSessionEntity::class,
        QuickItemEntity::class,
        LanguagePackEntity::class,
        ChatCacheEntity::class,
        KeyboardSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun quickItemDao(): QuickItemDao
    abstract fun languagePackDao(): LanguagePackDao
    abstract fun chatCacheDao(): ChatCacheDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "telegram_ai_keyboard.db"
                )
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val appDb = getInstance(context)
                    // Seed initial settings
                    appDb.settingsDao().insertOrUpdate(KeyboardSettingsEntity())
                    
                    // Seed initial language packs (Persian, English, Arabic, Turkish, Russian, German, French, Spanish)
                    val defaultLanguages = listOf(
                        LanguagePackEntity("en", "English", "English", isPrimary = true, isActive = true, isRtl = false),
                        LanguagePackEntity("fa", "Persian", "فارسی", isPrimary = false, isActive = true, isRtl = true),
                        LanguagePackEntity("ar", "Arabic", "العربية", isPrimary = false, isActive = true, isRtl = true),
                        LanguagePackEntity("tr", "Turkish", "Türkçe", isPrimary = false, isActive = false, isRtl = false),
                        LanguagePackEntity("ru", "Russian", "Русский", isPrimary = false, isActive = false, isRtl = false),
                        LanguagePackEntity("de", "German", "Deutsch", isPrimary = false, isActive = false, isRtl = false),
                        LanguagePackEntity("fr", "French", "Français", isPrimary = false, isActive = false, isRtl = false),
                        LanguagePackEntity("es", "Spanish", "Español", isPrimary = false, isActive = false, isRtl = false)
                    )
                    appDb.languagePackDao().insertAll(defaultLanguages)

                    // Seed sample quick panel items
                    val defaultQuickItems = listOf(
                        QuickItemEntity("e1", QuickItemType.EMOJI, "👍", "", "Thumbs Up", isFavorite = true),
                        QuickItemEntity("e2", QuickItemType.EMOJI, "🔥", "", "Fire", isFavorite = true),
                        QuickItemEntity("e3", QuickItemType.EMOJI, "❤️", "", "Red Heart", isFavorite = true),
                        QuickItemEntity("e4", QuickItemType.EMOJI, "🚀", "", "Rocket", isFavorite = true),
                        QuickItemEntity("e5", QuickItemType.EMOJI, "😂", "", "Laughing", isFavorite = true),
                        QuickItemEntity("e6", QuickItemType.EMOJI, "🤖", "", "Robot", isFavorite = true),
                        QuickItemEntity("s1", QuickItemType.STICKER, "https://telegram.org/file/464001150/1/sticker.webp", "https://telegram.org/file/464001150/1/sticker.webp", "Duck Sticker", isFavorite = true),
                        QuickItemEntity("g1", QuickItemType.GIF, "https://media.giphy.com/media/l0HlHFRbmaZtBRhXG/giphy.gif", "https://media.giphy.com/media/l0HlHFRbmaZtBRhXG/giphy.gif", "Cat Coding GIF", isFavorite = true)
                    )
                    appDb.quickItemDao().insertAll(defaultQuickItems)
                }
            }
        }
    }
}
