package com.example.data

import com.example.data.content.QuranCatalog
import com.example.data.local.CachedSurahEntity
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.FavoriteAzkarEntity
import com.example.data.local.FavoriteHadithEntity
import com.example.data.local.FavoriteReciterEntity
import com.example.data.local.FavoritesDao
import com.example.data.local.PrayerLogDao
import com.example.data.local.PrayerLogEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.QuranDao
import com.example.data.local.TasbihDao
import com.example.data.local.TasbihItemEntity
import com.example.data.local.UserSettings
import com.example.data.model.AyahItem
import com.example.data.model.CalculationMethod
import com.example.data.model.MuezzinVoice
import com.example.data.model.PrayerKey
import com.example.data.remote.QuranApiService
import com.example.ui.theme.RoyalThemeVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class SaudiIslamikRepository(
    private val prayerLogDao: PrayerLogDao,
    private val quranDao: QuranDao,
    private val tasbihDao: TasbihDao,
    private val favoritesDao: FavoritesDao,
    private val downloadDao: DownloadDao,
    val prefs: PreferencesManager,
    private val quranApi: QuranApiService
) {
    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
    val bookmarksFlow: Flow<List<QuranBookmarkEntity>> = quranDao.observeBookmarks()
    val cachedSurahsFlow: Flow<List<Int>> = quranDao.observeCachedSurahNumbers()
    val tasbihItemsFlow: Flow<List<TasbihItemEntity>> = tasbihDao.observeAll()
    val favoriteRecitersFlow: Flow<List<String>> = favoritesDao.observeFavoriteReciters()
    val favoriteAzkarFlow: Flow<List<String>> = favoritesDao.observeFavoriteAzkar()
    val favoriteHadithFlow: Flow<List<String>> = favoritesDao.observeFavoriteHadith()
    val downloadsFlow: Flow<List<DownloadedAudioEntity>> = downloadDao.observeDownloads()

    fun observePrayerLogsForDate(dateKey: String): Flow<List<PrayerLogEntity>> =
        prayerLogDao.observeLogsForDate(dateKey)

    fun observePrayerLogsInRange(startDate: String, endDate: String): Flow<List<PrayerLogEntity>> =
        prayerLogDao.observeLogsInRange(startDate, endDate)

    suspend fun togglePrayerCompleted(dateKey: String, prayer: PrayerKey, completed: Boolean) {
        prayerLogDao.upsertLog(PrayerLogEntity(dateKey, prayer.id, completed))
    }

    suspend fun ensureDefaultTasbihSeeded() {
        val existing = tasbihDao.getAll()
        if (existing.isEmpty()) {
            tasbihDao.upsertAll(
                listOf(
                    TasbihItemEntity("subhanallah", "سبحان الله", "SubhanAllah", 0, 0, 33, false, 0),
                    TasbihItemEntity("alhamdulillah", "الحمد لله", "Alhamdulillah", 0, 0, 33, false, 1),
                    TasbihItemEntity("allahuakbar", "الله أكبر", "Allahu Akbar", 0, 0, 34, false, 2),
                    TasbihItemEntity("lailahaillallah", "لا إله إلا الله", "La ilaha illallah", 0, 0, 100, false, 3),
                    TasbihItemEntity("astaghfirullah", "أستغفر الله", "Astaghfirullah", 0, 0, 100, false, 4),
                    TasbihItemEntity("salawat", "اللهم صلِّ على محمد ﷺ", "Salawat upon the Prophet ﷺ", 0, 0, 100, false, 5)
                )
            )
        }
    }

    suspend fun updateTasbihItem(item: TasbihItemEntity) = tasbihDao.upsert(item)

    suspend fun addCustomTasbih(label: String, goal: Int) {
        val id = "custom_${System.currentTimeMillis()}"
        tasbihDao.upsert(
            TasbihItemEntity(
                id = id,
                labelAr = label,
                labelEn = label,
                currentCount = 0,
                totalCount = 0,
                dailyGoal = goal.coerceIn(1, 10000),
                isCustom = true,
                sortOrder = 50
            )
        )
    }

    suspend fun deleteTasbih(id: String) = tasbihDao.deleteById(id)

    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int, note: String = "") {
        val meta = QuranCatalog.byNumber(surahNumber)
        quranDao.insertBookmark(
            QuranBookmarkEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahNameAr = meta.nameAr,
                surahNameEn = meta.nameEn,
                note = note
            )
        )
    }

    suspend fun deleteBookmark(bookmark: QuranBookmarkEntity) = quranDao.deleteBookmark(bookmark)

    suspend fun toggleFavoriteReciter(id: String, isCurrentlyFav: Boolean) {
        if (isCurrentlyFav) favoritesDao.removeFavoriteReciter(id)
        else favoritesDao.addFavoriteReciter(FavoriteReciterEntity(id))
    }

    suspend fun toggleFavoriteAzkar(id: String, isCurrentlyFav: Boolean) {
        if (isCurrentlyFav) favoritesDao.removeFavoriteAzkar(id)
        else favoritesDao.addFavoriteAzkar(FavoriteAzkarEntity(id))
    }

    suspend fun toggleFavoriteHadith(id: String, isCurrentlyFav: Boolean) {
        if (isCurrentlyFav) favoritesDao.removeFavoriteHadith(id)
        else favoritesDao.addFavoriteHadith(FavoriteHadithEntity(id))
    }

    suspend fun loadSurahAyahs(surahNumber: Int, forceNetwork: Boolean = false): Result<Pair<List<AyahItem>, Boolean>> =
        withContext(Dispatchers.IO) {
            if (!forceNetwork) {
                val cached = quranDao.getCachedSurah(surahNumber)
                if (cached != null) {
                    val parsed = parseAyahsJson(cached.ayahsJson)
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(parsed to true)
                    }
                }
            }
            try {
                val uthmani = quranApi.getSurahUthmani(surahNumber).data?.ayahs.orEmpty()
                val tafsir = runCatching { quranApi.getSurahTafsir(surahNumber).data?.ayahs.orEmpty() }.getOrDefault(emptyList())
                val english = runCatching { quranApi.getSurahEnglish(surahNumber).data?.ayahs.orEmpty() }.getOrDefault(emptyList())

                if (uthmani.isEmpty()) throw IllegalStateException("Empty surah response")

                val tafsirMap = tafsir.associateBy { it.numberInSurah }
                val engMap = english.associateBy { it.numberInSurah }
                val items = uthmani.map { dto ->
                    AyahItem(
                        numberInSurah = dto.numberInSurah,
                        textUthmani = dto.text,
                        tafsirAr = tafsirMap[dto.numberInSurah]?.text.orEmpty(),
                        translationEn = engMap[dto.numberInSurah]?.text.orEmpty()
                    )
                }
                quranDao.cacheSurah(CachedSurahEntity(surahNumber, encodeAyahsJson(items)))
                Result.success(items to false)
            } catch (e: Exception) {
                val cached = quranDao.getCachedSurah(surahNumber)
                if (cached != null) {
                    val parsed = parseAyahsJson(cached.ayahsJson)
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(parsed to true)
                    }
                }
                val bundled = QuranCatalog.bundledSurahs[surahNumber]
                if (!bundled.isNullOrEmpty()) {
                    Result.success(bundled to true)
                } else {
                    Result.failure(e)
                }
            }
        }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        val logs = prayerLogDao.getAllLogs()
        val bookmarks = quranDao.getAllBookmarks()
        val tasbihs = tasbihDao.getAll()

        val root = JSONObject()
        root.put("app", "SAUDI ISLAMIK")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val settingsObj = JSONObject().apply {
            put("isArabic", settings.isArabic)
            put("themeVariant", settings.themeVariant.id)
            put("fontScale", settings.fontScale.toDouble())
            put("quranFontSizeSp", settings.quranFontSizeSp.toDouble())
            put("animatedBackground", settings.animatedBackground)
            put("lastSurahNumber", settings.lastSurahNumber)
            put("lastAyahNumber", settings.lastAyahNumber)
            put("cityNameAr", settings.cityNameAr)
            put("cityNameEn", settings.cityNameEn)
            put("latitude", settings.latitude)
            put("longitude", settings.longitude)
            put("calculationMethod", settings.calculationMethod.id)
            put("muezzinVoice", settings.muezzinVoice.id)
        }
        root.put("settings", settingsObj)

        val logsArr = JSONArray()
        logs.forEach { l ->
            logsArr.put(JSONObject().apply {
                put("dateKey", l.dateKey)
                put("prayerId", l.prayerId)
                put("completed", l.completed)
            })
        }
        root.put("prayerLogs", logsArr)

        val bmArr = JSONArray()
        bookmarks.forEach { b ->
            bmArr.put(JSONObject().apply {
                put("surahNumber", b.surahNumber)
                put("ayahNumber", b.ayahNumber)
                put("surahNameAr", b.surahNameAr)
                put("surahNameEn", b.surahNameEn)
                put("note", b.note)
            })
        }
        root.put("bookmarks", bmArr)

        val tsArr = JSONArray()
        tasbihs.forEach { t ->
            tsArr.put(JSONObject().apply {
                put("id", t.id)
                put("labelAr", t.labelAr)
                put("labelEn", t.labelEn)
                put("currentCount", t.currentCount)
                put("totalCount", t.totalCount)
                put("dailyGoal", t.dailyGoal)
                put("isCustom", t.isCustom)
                put("sortOrder", t.sortOrder)
            })
        }
        root.put("tasbih", tsArr)

        root.toString(2)
    }

    suspend fun importBackupJson(json: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(json)
            root.optJSONObject("settings")?.let { s ->
                if (s.has("isArabic")) prefs.updateLanguage(s.getBoolean("isArabic"))
                if (s.has("themeVariant")) prefs.updateTheme(RoyalThemeVariant.fromId(s.getString("themeVariant")))
                if (s.has("fontScale")) prefs.updateFontScale(s.getDouble("fontScale").toFloat())
                if (s.has("quranFontSizeSp")) prefs.updateQuranFontSize(s.getDouble("quranFontSizeSp").toFloat())
                if (s.has("animatedBackground")) prefs.updateAnimatedBackground(s.getBoolean("animatedBackground"))
                if (s.has("lastSurahNumber") && s.has("lastAyahNumber")) {
                    prefs.updateLastRead(s.getInt("lastSurahNumber"), s.getInt("lastAyahNumber"))
                }
                if (s.has("cityNameAr") && s.has("latitude") && s.has("longitude")) {
                    prefs.updateLocation(
                        s.getString("cityNameAr"),
                        s.optString("cityNameEn", s.getString("cityNameAr")),
                        s.getDouble("latitude"),
                        s.getDouble("longitude")
                    )
                }
                if (s.has("calculationMethod")) {
                    prefs.updateCalculationMethod(CalculationMethod.fromId(s.getString("calculationMethod")))
                }
                if (s.has("muezzinVoice")) {
                    prefs.updateMuezzin(MuezzinVoice.fromId(s.getString("muezzinVoice")))
                }
            }
            root.optJSONArray("prayerLogs")?.let { arr ->
                val list = mutableListOf<PrayerLogEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(PrayerLogEntity(o.getString("dateKey"), o.getString("prayerId"), o.getBoolean("completed")))
                }
                prayerLogDao.upsertAll(list)
            }
            root.optJSONArray("bookmarks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    quranDao.insertBookmark(
                        QuranBookmarkEntity(
                            surahNumber = o.getInt("surahNumber"),
                            ayahNumber = o.getInt("ayahNumber"),
                            surahNameAr = o.getString("surahNameAr"),
                            surahNameEn = o.optString("surahNameEn", ""),
                            note = o.optString("note", "")
                        )
                    )
                }
            }
            root.optJSONArray("tasbih")?.let { arr ->
                val list = mutableListOf<TasbihItemEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        TasbihItemEntity(
                            id = o.getString("id"),
                            labelAr = o.getString("labelAr"),
                            labelEn = o.optString("labelEn", o.getString("labelAr")),
                            currentCount = o.optInt("currentCount", 0),
                            totalCount = o.optInt("totalCount", 0),
                            dailyGoal = o.optInt("dailyGoal", 33),
                            isCustom = o.optBoolean("isCustom", false),
                            sortOrder = o.optInt("sortOrder", i)
                        )
                    )
                }
                if (list.isNotEmpty()) tasbihDao.upsertAll(list)
            }
            Unit
        }
    }

    private fun encodeAyahsJson(ayahs: List<AyahItem>): String {
        val arr = JSONArray()
        ayahs.forEach { a ->
            arr.put(JSONObject().apply {
                put("n", a.numberInSurah)
                put("u", a.textUthmani)
                put("t", a.tafsirAr)
                put("e", a.translationEn)
                put("k", a.keyWordsNote)
            })
        }
        return arr.toString()
    }

    private fun parseAyahsJson(json: String): List<AyahItem> {
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<AyahItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    AyahItem(
                        numberInSurah = o.getInt("n"),
                        textUthmani = o.getString("u"),
                        tafsirAr = o.optString("t", ""),
                        translationEn = o.optString("e", ""),
                        keyWordsNote = o.optString("k", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }
}
