package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SaudiIslamikApp
import com.example.audio.AudioPlaybackState
import com.example.data.calendar.HijriCalendarHelper
import com.example.data.calendar.HijriDateInfo
import com.example.data.content.QuranCatalog
import com.example.data.content.RecitersCatalog
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.TasbihItemEntity
import com.example.data.local.UserSettings
import com.example.data.model.AyahItem
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.MuezzinVoice
import com.example.data.model.PrayerKey
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahMeta
import com.example.data.prayer.PrayerTimesCalculator
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.theme.RoyalThemeVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class QuranReaderUiState(
    val surahNumber: Int = 1,
    val isLoading: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val ayahs: List<AyahItem> = emptyList(),
    val errorMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SaudiIslamikApp
    val repository = app.repository
    val audioManager = app.audioManager

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedSurahNumbers: StateFlow<List<Int>> = repository.cachedSurahsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihItems: StateFlow<List<TasbihItemEntity>> = repository.tasbihItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteReciters: StateFlow<List<String>> = repository.favoriteRecitersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteAzkar: StateFlow<List<String>> = repository.favoriteAzkarFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteHadith: StateFlow<List<String>> = repository.favoriteHadithFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadedAudioEntity>> = repository.downloadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state
    val downloadProgress: StateFlow<Map<String, Float>> = audioManager.downloadProgress
    val downloadError: StateFlow<String?> = audioManager.downloadError

    private val _todayKey = MutableStateFlow(PrayerTimesCalculator.todayDateKey())
    val todayKey: StateFlow<String> = _todayKey.asStateFlow()

    val todayPrayerLogs: StateFlow<List<PrayerLogEntity>> = repository
        .observePrayerLogsForDate(_todayKey.value)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val thirtyDaysAgoKey: String = PrayerTimesCalculator.todayDateKey(
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -29) }
    )
    val recentPrayerLogs: StateFlow<List<PrayerLogEntity>> = repository
        .observePrayerLogsInRange(thirtyDaysAgoKey, _todayKey.value)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _hijriToday = MutableStateFlow(HijriCalendarHelper.toHijri())
    val hijriToday: StateFlow<HijriDateInfo> = _hijriToday.asStateFlow()

    private val _quranReaderState = MutableStateFlow(QuranReaderUiState())
    val quranReaderState: StateFlow<QuranReaderUiState> = _quranReaderState.asStateFlow()

    private val _backupMessage = MutableStateFlow<String?>(null)
    val backupMessage: StateFlow<String?> = _backupMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultTasbihSeeded()
        }
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                val currentKey = PrayerTimesCalculator.todayDateKey()
                if (currentKey != _todayKey.value) {
                    _todayKey.value = currentKey
                    _hijriToday.value = HijriCalendarHelper.toHijri()
                }
                delay(1000L)
            }
        }
        audioManager.setOnCompletedNext {
            val state = audioManager.state.value
            val currentSurah = state.surahNumber ?: return@setOnCompletedNext
            val reciterId = state.reciterId ?: return@setOnCompletedNext
            if (currentSurah < 114) {
                val reciter = RecitersCatalog.byId(reciterId)
                val nextSurah = QuranCatalog.byNumber(currentSurah + 1)
                audioManager.playSurah(reciter, nextSurah, state.isMujawwad)
            }
        }
    }

    fun calculatePrayerTimes(s: UserSettings = settings.value): List<PrayerTimeEntry> {
        return PrayerTimesCalculator.calculateDailyPrayerTimes(
            latitude = s.latitude,
            longitude = s.longitude,
            method = s.calculationMethod,
            hanafiAsr = s.hanafiAsr,
            manualOffsets = s.manualOffsets
        )
    }

    fun loadSurah(surahNumber: Int, forceNetwork: Boolean = false) {
        viewModelScope.launch {
            _quranReaderState.update {
                it.copy(surahNumber = surahNumber, isLoading = true, errorMessage = null)
            }
            val result = repository.loadSurahAyahs(surahNumber, forceNetwork)
            result.fold(
                onSuccess = { (ayahs, fromOffline) ->
                    _quranReaderState.value = QuranReaderUiState(
                        surahNumber = surahNumber,
                        isLoading = false,
                        isOfflineFallback = fromOffline,
                        ayahs = ayahs
                    )
                    repository.prefs.updateLastRead(surahNumber, 1)
                },
                onFailure = {
                    _quranReaderState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (settings.value.isArabic) {
                                "تعذر تحميل السورة. يرجى الاتصال بالإنترنت لتحميلها وحفظها للقراءة دون إنترنت."
                            } else {
                                "Unable to load surah. Connect to the internet once to cache it for offline reading."
                            }
                        )
                    }
                }
            )
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { repository.prefs.updateLastRead(surahNumber, ayahNumber) }
    }

    fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { repository.toggleBookmark(surahNumber, ayahNumber) }
    }

    fun deleteBookmark(bookmark: QuranBookmarkEntity) {
        viewModelScope.launch { repository.deleteBookmark(bookmark) }
    }

    fun playSurah(reciter: ReciterInfo, surah: SurahMeta, useMujawwad: Boolean = false) {
        audioManager.playSurah(reciter, surah, useMujawwad, settings.value.adhanVolume.coerceAtLeast(0.5f))
    }

    fun downloadSurah(reciter: ReciterInfo, surah: SurahMeta, useMujawwad: Boolean = false) {
        audioManager.downloadSurah(reciter, surah, useMujawwad)
    }

    fun deleteDownload(entity: DownloadedAudioEntity) {
        audioManager.deleteDownload(entity)
    }

    fun togglePrayer(dateKey: String, prayer: PrayerKey, completed: Boolean) {
        viewModelScope.launch { repository.togglePrayerCompleted(dateKey, prayer, completed) }
    }

    fun incrementTasbih(item: TasbihItemEntity) {
        viewModelScope.launch {
            repository.updateTasbihItem(
                item.copy(currentCount = item.currentCount + 1, totalCount = item.totalCount + 1)
            )
        }
    }

    fun resetTasbihCurrent(item: TasbihItemEntity) {
        viewModelScope.launch { repository.updateTasbihItem(item.copy(currentCount = 0)) }
    }

    fun updateTasbihGoal(item: TasbihItemEntity, newGoal: Int) {
        viewModelScope.launch { repository.updateTasbihItem(item.copy(dailyGoal = newGoal.coerceIn(1, 10000))) }
    }

    fun addCustomTasbih(label: String, goal: Int) {
        if (label.isBlank()) return
        viewModelScope.launch { repository.addCustomTasbih(label.trim(), goal) }
    }

    fun deleteTasbih(id: String) {
        viewModelScope.launch { repository.deleteTasbih(id) }
    }

    fun toggleFavoriteReciter(id: String) {
        val isFav = favoriteReciters.value.contains(id)
        viewModelScope.launch { repository.toggleFavoriteReciter(id, isFav) }
    }

    fun toggleFavoriteAzkar(id: String) {
        val isFav = favoriteAzkar.value.contains(id)
        viewModelScope.launch { repository.toggleFavoriteAzkar(id, isFav) }
    }

    fun toggleFavoriteHadith(id: String) {
        val isFav = favoriteHadith.value.contains(id)
        viewModelScope.launch { repository.toggleFavoriteHadith(id, isFav) }
    }

    fun selectCity(city: CityPreset) {
        viewModelScope.launch {
            repository.prefs.updateLocation(city.nameAr, city.nameEn, city.latitude, city.longitude)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun updateGpsLocation(nameAr: String, nameEn: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            repository.prefs.updateLocation(nameAr, nameEn, lat, lon)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setLanguage(isArabic: Boolean) {
        viewModelScope.launch { repository.prefs.updateLanguage(isArabic) }
    }

    fun setTheme(variant: RoyalThemeVariant) {
        viewModelScope.launch { repository.prefs.updateTheme(variant) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { repository.prefs.updateFontScale(scale) }
    }

    fun setQuranFontSize(sp: Float) {
        viewModelScope.launch { repository.prefs.updateQuranFontSize(sp) }
    }

    fun setQuranBrightness(value: Float) {
        viewModelScope.launch { repository.prefs.updateQuranBrightness(value) }
    }

    fun setAnimatedBackground(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.updateAnimatedBackground(enabled) }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            repository.prefs.updateCalculationMethod(method)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setHanafiAsr(hanafi: Boolean) {
        viewModelScope.launch {
            repository.prefs.updateHanafiAsr(hanafi)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setPrayerOffset(prayer: PrayerKey, minutes: Int) {
        viewModelScope.launch {
            repository.prefs.updatePrayerOffset(prayer, minutes)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setMuezzin(voice: MuezzinVoice) {
        viewModelScope.launch { repository.prefs.updateMuezzin(voice) }
    }

    fun setAdhanNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.updateAdhanNotifications(enabled)
            if (enabled) PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setPrayerNotification(prayer: PrayerKey, enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.updatePrayerNotification(prayer, enabled)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setPrePrayerReminder(minutes: Int) {
        viewModelScope.launch {
            repository.prefs.updatePrePrayerReminder(minutes)
            PrayerNotificationScheduler.scheduleNextPrayerAlarms(app)
        }
    }

    fun setAdhanVolume(vol: Float) {
        viewModelScope.launch { repository.prefs.updateAdhanVolume(vol) }
    }

    fun setTasbihVibration(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.updateTasbihVibration(enabled) }
    }

    fun setAzkarReminder(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.updateAzkarReminder(enabled) }
    }

    fun setDefaultReciter(id: String) {
        viewModelScope.launch { repository.prefs.updateDefaultReciter(id) }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            _backupMessage.value = if (res.isSuccess) {
                if (settings.value.isArabic) "تمت استعادة النسخة الاحتياطية بنجاح" else "Backup restored successfully"
            } else {
                if (settings.value.isArabic) "ملف النسخة الاحتياطية غير صالح" else "Invalid backup file"
            }
        }
    }

    fun notifyBackupSaved() {
        _backupMessage.value = if (settings.value.isArabic) "تم حفظ النسخة الاحتياطية بنجاح" else "Backup saved successfully"
    }

    fun clearBackupMessage() {
        _backupMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
