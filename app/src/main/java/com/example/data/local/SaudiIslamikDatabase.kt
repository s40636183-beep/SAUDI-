package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PrayerLogEntity::class,
        QuranBookmarkEntity::class,
        CachedSurahEntity::class,
        TasbihItemEntity::class,
        FavoriteReciterEntity::class,
        FavoriteAzkarEntity::class,
        FavoriteHadithEntity::class,
        DownloadedAudioEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaudiIslamikDatabase : RoomDatabase() {
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun quranDao(): QuranDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun downloadDao(): DownloadDao

    companion object {
        @Volatile
        private var INSTANCE: SaudiIslamikDatabase? = null

        fun getInstance(context: Context): SaudiIslamikDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaudiIslamikDatabase::class.java,
                    "saudi_islamik_db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
