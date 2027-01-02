package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    fun observeLogsForDate(dateKey: String): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey BETWEEN :startDate AND :endDate")
    fun observeLogsInRange(startDate: String, endDate: String): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs")
    suspend fun getAllLogs(): List<PrayerLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: PrayerLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(logs: List<PrayerLogEntity>)
}

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks")
    suspend fun getAllBookmarks(): List<QuranBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: QuranBookmarkEntity)

    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getCachedSurah(surahNumber: Int): CachedSurahEntity?

    @Query("SELECT surahNumber FROM cached_surahs")
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheSurah(entity: CachedSurahEntity)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_items ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<TasbihItemEntity>>

    @Query("SELECT * FROM tasbih_items ORDER BY sortOrder ASC")
    suspend fun getAll(): List<TasbihItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TasbihItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TasbihItemEntity>)

    @Query("DELETE FROM tasbih_items WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface FavoritesDao {
    @Query("SELECT reciterId FROM favorite_reciters")
    fun observeFavoriteReciters(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteReciter(entity: FavoriteReciterEntity)

    @Query("DELETE FROM favorite_reciters WHERE reciterId = :id")
    suspend fun removeFavoriteReciter(id: String)

    @Query("SELECT azkarId FROM favorite_azkar")
    fun observeFavoriteAzkar(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteAzkar(entity: FavoriteAzkarEntity)

    @Query("DELETE FROM favorite_azkar WHERE azkarId = :id")
    suspend fun removeFavoriteAzkar(id: String)

    @Query("SELECT hadithId FROM favorite_hadith")
    fun observeFavoriteHadith(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteHadith(entity: FavoriteHadithEntity)

    @Query("DELETE FROM favorite_hadith WHERE hadithId = :id")
    suspend fun removeFavoriteHadith(id: String)
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloaded_audio ORDER BY downloadedAt DESC")
    fun observeDownloads(): Flow<List<DownloadedAudioEntity>>

    @Query("SELECT * FROM downloaded_audio WHERE downloadKey = :key LIMIT 1")
    suspend fun getByKey(key: String): DownloadedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(entity: DownloadedAudioEntity)

    @Query("DELETE FROM downloaded_audio WHERE downloadKey = :key")
    suspend fun deleteByKey(key: String)
}
