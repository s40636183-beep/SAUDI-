package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_logs", primaryKeys = ["dateKey", "prayerId"])
data class PrayerLogEntity(
    val dateKey: String, // yyyy-MM-dd
    val prayerId: String,
    val completed: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val ayahsJson: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_items")
data class TasbihItemEntity(
    @PrimaryKey val id: String,
    val labelAr: String,
    val labelEn: String,
    val currentCount: Int = 0,
    val totalCount: Int = 0,
    val dailyGoal: Int = 33,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "favorite_reciters")
data class FavoriteReciterEntity(
    @PrimaryKey val reciterId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_azkar")
data class FavoriteAzkarEntity(
    @PrimaryKey val azkarId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_hadith")
data class FavoriteHadithEntity(
    @PrimaryKey val hadithId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val downloadKey: String, // "${reciterId}_${surahNumber}_${style}"
    val reciterId: String,
    val reciterNameAr: String,
    val reciterNameEn: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val isMujawwad: Boolean,
    val filePath: String,
    val fileSizeBytes: Long,
    val downloadedAt: Long = System.currentTimeMillis()
)
