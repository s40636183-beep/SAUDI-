package com.example.data.model

enum class PrayerKey(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val isTrackable: Boolean = true
) {
    FAJR("fajr", "الفجر", "Fajr", true),
    SUNRISE("sunrise", "الشروق", "Sunrise", false),
    DHUHR("dhuhr", "الظهر", "Dhuhr", true),
    ASR("asr", "العصر", "Asr", true),
    MAGHRIB("maghrib", "المغرب", "Maghrib", true),
    ISHA("isha", "العشاء", "Isha", true);

    companion object {
        val obligatory: List<PrayerKey> = entries.filter { it.isTrackable }
        fun fromId(id: String): PrayerKey = entries.find { it.id == id } ?: FAJR
    }
}

enum class CalculationMethod(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutesAfterMaghrib: Int? = null
) {
    UMM_AL_QURA(
        "umm_al_qura",
        "أم القرى (مكة المكرمة)",
        "Umm al-Qura (Makkah)",
        18.5,
        0.0,
        90
    ),
    MWL(
        "mwl",
        "رابطة العالم الإسلامي",
        "Muslim World League",
        18.0,
        17.0
    ),
    EGYPT(
        "egypt",
        "الهيئة المصرية العامة للمساحة",
        "Egyptian General Authority",
        19.5,
        17.5
    ),
    ISNA(
        "isna",
        "الجمعية الإسلامية لأمريكا الشمالية",
        "ISNA (North America)",
        15.0,
        15.0
    ),
    KARACHI(
        "karachi",
        "جامعة العلوم الإسلامية بكراتشي",
        "University of Karachi",
        18.0,
        18.0
    );

    companion object {
        fun fromId(id: String): CalculationMethod =
            entries.find { it.id == id } ?: UMM_AL_QURA
    }
}

data class PrayerTimeEntry(
    val key: PrayerKey,
    val hour: Int,
    val minute: Int,
    val epochMillis: Long
) {
    fun formatted(isArabic: Boolean = false): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val period = if (hour < 12) {
            if (isArabic) "ص" else "AM"
        } else {
            if (isArabic) "م" else "PM"
        }
        return "%d:%02d %s".format(h12, minute, period)
    }
}

data class CityPreset(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

enum class MuezzinVoice(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val originAr: String,
    val originEn: String,
    val audioUrl: String
) {
    MAKKAH(
        "makkah",
        "أذان المسجد الحرام",
        "Masjid al-Haram (Makkah)",
        "مكة المكرمة",
        "Makkah",
        "https://www.islamcan.com/audio/adhan/azan1.mp3"
    ),
    MADINAH(
        "madinah",
        "أذان المسجد النبوي",
        "Masjid an-Nabawi (Madinah)",
        "المدينة المنورة",
        "Madinah",
        "https://www.islamcan.com/audio/adhan/azan2.mp3"
    ),
    AL_AQSA(
        "aqsa",
        "أذان المسجد الأقصى",
        "Al-Aqsa Mosque",
        "القدس الشريف",
        "Jerusalem",
        "https://www.islamcan.com/audio/adhan/azan3.mp3"
    ),
    EGYPT(
        "egypt",
        "أذان عبد الباسط عبد الصمد",
        "Abdul Basit Abdus Samad",
        "مصر",
        "Egypt",
        "https://www.islamcan.com/audio/adhan/azan4.mp3"
    ),
    MISHARY(
        "mishary",
        "أذان مشاري العفاسي",
        "Mishary Rashid Alafasy",
        "الكويت",
        "Kuwait",
        "https://www.islamcan.com/audio/adhan/azan5.mp3"
    );

    companion object {
        fun fromId(id: String): MuezzinVoice = entries.find { it.id == id } ?: MAKKAH
    }
}

data class SurahMeta(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val englishTranslation: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val juzStart: Int
)

data class AyahItem(
    val numberInSurah: Int,
    val textUthmani: String,
    val tafsirAr: String = "",
    val translationEn: String = "",
    val keyWordsNote: String = ""
)

data class ReciterInfo(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val styleAr: String,
    val styleEn: String,
    val hasMujawwad: Boolean = false,
    val mp3QuranBaseUrl: String,
    val mujawwadBaseUrl: String? = null,
    val cdnFallbackEdition: String? = null
) {
    fun buildSurahUrl(surahNumber: Int, useMujawwad: Boolean = false): String {
        val padded = surahNumber.toString().padStart(3, '0')
        val base = if (useMujawwad && mujawwadBaseUrl != null) mujawwadBaseUrl else mp3QuranBaseUrl
        return "$base$padded.mp3"
    }
}

data class AzkarItem(
    val id: String,
    val category: AzkarCategory,
    val titleAr: String,
    val textAr: String,
    val translationEn: String,
    val targetCount: Int,
    val sourceAr: String,
    val sourceEn: String
)

enum class AzkarCategory(val id: String, val titleAr: String, val titleEn: String) {
    MORNING("morning", "أذكار الصباح", "Morning Azkar"),
    EVENING("evening", "أذكار المساء", "Evening Azkar"),
    SLEEP("sleep", "أذكار النوم", "Sleep Azkar"),
    WAKING("waking", "أذكار الاستيقاظ", "Waking Up"),
    AFTER_PRAYER("after_prayer", "أذكار بعد الصلاة", "After Prayer"),
    TRAVEL("travel", "أذكار السفر", "Travel Azkar"),
    DUAS("duas", "أدعية قرآنية ونبوية", "Quranic & Prophetic Duas")
}

data class HadithItem(
    val id: String,
    val collection: HadithCollection,
    val numberLabel: String,
    val textAr: String,
    val textEn: String,
    val narratorAr: String,
    val narratorEn: String,
    val gradeAr: String,
    val gradeEn: String,
    val chapterAr: String,
    val chapterEn: String
)

enum class HadithCollection(val id: String, val titleAr: String, val titleEn: String) {
    BUKHARI("bukhari", "صحيح البخاري", "Sahih al-Bukhari"),
    MUSLIM("muslim", "صحيح مسلم", "Sahih Muslim"),
    NAWAWI("nawawi", "الأربعون النووية", "Al-Nawawi's Forty")
}

data class ProphetStory(
    val id: String,
    val orderNumber: Int,
    val nameAr: String,
    val nameEn: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val fullStoryAr: String,
    val fullStoryEn: String,
    val lessonAr: String,
    val lessonEn: String,
    val quranRef: String
)

data class IslamicEvent(
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val isMajorEid: Boolean = false
)
