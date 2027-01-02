package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CalculationMethod
import com.example.data.model.MuezzinVoice
import com.example.data.model.PrayerKey
import com.example.ui.theme.RoyalThemeVariant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saudi_islamik_prefs")

data class UserSettings(
    val isArabic: Boolean = true,
    val themeVariant: RoyalThemeVariant = RoyalThemeVariant.ROYAL_BLACK_GOLD,
    val fontScale: Float = 1.0f,
    val quranFontSizeSp: Float = 26f,
    val quranBrightness: Float = 0.85f,
    val animatedBackground: Boolean = true,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val cityNameAr: String = "مكة المكرمة",
    val cityNameEn: String = "Makkah",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val hanafiAsr: Boolean = false,
    val manualOffsets: Map<PrayerKey, Int> = emptyMap(),
    val muezzinVoice: MuezzinVoice = MuezzinVoice.MAKKAH,
    val adhanNotificationsEnabled: Boolean = true,
    val prePrayerReminderMinutes: Int = 10,
    val adhanVolume: Float = 0.85f,
    val prayerNotificationMap: Map<PrayerKey, Boolean> = PrayerKey.obligatory.associateWith { true },
    val tasbihVibrationEnabled: Boolean = true,
    val azkarDailyReminderEnabled: Boolean = true,
    val defaultReciterId: String = "sudais"
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val IS_ARABIC = booleanPreferencesKey("is_arabic")
        val THEME_VARIANT = stringPreferencesKey("theme_variant")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val QURAN_BRIGHTNESS = floatPreferencesKey("quran_brightness")
        val ANIMATED_BG = booleanPreferencesKey("animated_bg")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val CITY_AR = stringPreferencesKey("city_ar")
        val CITY_EN = stringPreferencesKey("city_en")
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val HANAFI_ASR = booleanPreferencesKey("hanafi_asr")
        val MUEZZIN = stringPreferencesKey("muezzin")
        val ADHAN_NOTIF = booleanPreferencesKey("adhan_notif")
        val PRE_PRAYER_MIN = intPreferencesKey("pre_prayer_min")
        val ADHAN_VOLUME = floatPreferencesKey("adhan_volume")
        val TASBIH_VIBRATE = booleanPreferencesKey("tasbih_vibrate")
        val AZKAR_REMINDER = booleanPreferencesKey("azkar_reminder")
        val DEFAULT_RECITER = stringPreferencesKey("default_reciter")
        fun offsetKey(p: PrayerKey) = intPreferencesKey("offset_${p.id}")
        fun notifKey(p: PrayerKey) = booleanPreferencesKey("notif_${p.id}")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val offsets = PrayerKey.entries.associateWith { p -> prefs[Keys.offsetKey(p)] ?: 0 }
        val notifMap = PrayerKey.obligatory.associateWith { p -> prefs[Keys.notifKey(p)] ?: true }
        UserSettings(
            isArabic = prefs[Keys.IS_ARABIC] ?: true,
            themeVariant = RoyalThemeVariant.fromId(prefs[Keys.THEME_VARIANT] ?: RoyalThemeVariant.ROYAL_BLACK_GOLD.id),
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 26f,
            quranBrightness = prefs[Keys.QURAN_BRIGHTNESS] ?: 0.85f,
            animatedBackground = prefs[Keys.ANIMATED_BG] ?: true,
            lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            lastAyahNumber = prefs[Keys.LAST_AYAH] ?: 1,
            cityNameAr = prefs[Keys.CITY_AR] ?: "مكة المكرمة",
            cityNameEn = prefs[Keys.CITY_EN] ?: "Makkah",
            latitude = prefs[Keys.LAT] ?: 21.4225,
            longitude = prefs[Keys.LON] ?: 39.8262,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: CalculationMethod.UMM_AL_QURA.id),
            hanafiAsr = prefs[Keys.HANAFI_ASR] ?: false,
            manualOffsets = offsets,
            muezzinVoice = MuezzinVoice.fromId(prefs[Keys.MUEZZIN] ?: MuezzinVoice.MAKKAH.id),
            adhanNotificationsEnabled = prefs[Keys.ADHAN_NOTIF] ?: true,
            prePrayerReminderMinutes = prefs[Keys.PRE_PRAYER_MIN] ?: 10,
            adhanVolume = prefs[Keys.ADHAN_VOLUME] ?: 0.85f,
            prayerNotificationMap = notifMap,
            tasbihVibrationEnabled = prefs[Keys.TASBIH_VIBRATE] ?: true,
            azkarDailyReminderEnabled = prefs[Keys.AZKAR_REMINDER] ?: true,
            defaultReciterId = prefs[Keys.DEFAULT_RECITER] ?: "sudais"
        )
    }

    suspend fun updateLanguage(isArabic: Boolean) = context.dataStore.edit { it[Keys.IS_ARABIC] = isArabic }
    suspend fun updateTheme(variant: RoyalThemeVariant) = context.dataStore.edit { it[Keys.THEME_VARIANT] = variant.id }
    suspend fun updateFontScale(scale: Float) = context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    suspend fun updateQuranFontSize(sp: Float) = context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sp.coerceIn(18f, 40f) }
    suspend fun updateQuranBrightness(b: Float) = context.dataStore.edit { it[Keys.QURAN_BRIGHTNESS] = b.coerceIn(0.3f, 1.0f) }
    suspend fun updateAnimatedBackground(enabled: Boolean) = context.dataStore.edit { it[Keys.ANIMATED_BG] = enabled }

    suspend fun updateLastRead(surahNumber: Int, ayahNumber: Int) = context.dataStore.edit {
        it[Keys.LAST_SURAH] = surahNumber
        it[Keys.LAST_AYAH] = ayahNumber
    }

    suspend fun updateLocation(nameAr: String, nameEn: String, lat: Double, lon: Double) = context.dataStore.edit {
        it[Keys.CITY_AR] = nameAr
        it[Keys.CITY_EN] = nameEn
        it[Keys.LAT] = lat
        it[Keys.LON] = lon
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) = context.dataStore.edit { it[Keys.CALC_METHOD] = method.id }
    suspend fun updateHanafiAsr(hanafi: Boolean) = context.dataStore.edit { it[Keys.HANAFI_ASR] = hanafi }
    suspend fun updatePrayerOffset(prayer: PrayerKey, minutes: Int) = context.dataStore.edit {
        it[Keys.offsetKey(prayer)] = minutes.coerceIn(-30, 30)
    }
    suspend fun updateMuezzin(voice: MuezzinVoice) = context.dataStore.edit { it[Keys.MUEZZIN] = voice.id }
    suspend fun updateAdhanNotifications(enabled: Boolean) = context.dataStore.edit { it[Keys.ADHAN_NOTIF] = enabled }
    suspend fun updatePrePrayerReminder(minutes: Int) = context.dataStore.edit { it[Keys.PRE_PRAYER_MIN] = minutes.coerceIn(0, 60) }
    suspend fun updateAdhanVolume(volume: Float) = context.dataStore.edit { it[Keys.ADHAN_VOLUME] = volume.coerceIn(0f, 1f) }
    suspend fun updatePrayerNotification(prayer: PrayerKey, enabled: Boolean) = context.dataStore.edit {
        it[Keys.notifKey(prayer)] = enabled
    }
    suspend fun updateTasbihVibration(enabled: Boolean) = context.dataStore.edit { it[Keys.TASBIH_VIBRATE] = enabled }
    suspend fun updateAzkarReminder(enabled: Boolean) = context.dataStore.edit { it[Keys.AZKAR_REMINDER] = enabled }
    suspend fun updateDefaultReciter(id: String) = context.dataStore.edit { it[Keys.DEFAULT_RECITER] = id }
}
