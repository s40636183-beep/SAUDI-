package com.example.data.calendar

import android.os.Build
import com.example.data.model.IslamicEvent
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar
import kotlin.math.floor

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameAr: String,
    val monthNameEn: String
) {
    fun format(isArabic: Boolean): String {
        return if (isArabic) "$day $monthNameAr $year هـ" else "$day $monthNameEn $year AH"
    }
}

object HijriCalendarHelper {

    val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    val gregorianMonthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val islamicEvents: List<IslamicEvent> = listOf(
        IslamicEvent(1, 1, "رأس السنة الهجرية", "Islamic New Year", "بداية عام هجري جديد وتذكار هجرة النبي ﷺ.", "Beginning of the new Hijri year commemorating the Hijrah."),
        IslamicEvent(1, 10, "يوم عاشوراء", "Day of Ashura", "يُستحب صيامه مع يوم قبله أو بعده شكراً لله تعالى.", "Recommended day of fasting in gratitude to Allah."),
        IslamicEvent(3, 12, "ذكرى المولد النبوي", "Mawlid al-Nabi", "ذكرى ولادة سيد المرسلين محمد ﷺ.", "Commemorating the birth of Prophet Muhammad ﷺ."),
        IslamicEvent(7, 27, "الإسراء والمعراج", "Isra and Mi'raj", "ليلة الرحلة المباركة وفرض الصلوات الخمس.", "The miraculous night journey where five daily prayers were gifted."),
        IslamicEvent(8, 15, "النصف من شعبان", "Mid-Sha'ban", "من الأيام الفاضلة للاستعداد لشهر رمضان.", "A blessed day preceding the month of Ramadan."),
        IslamicEvent(9, 1, "بداية شهر رمضان المبارك", "First Day of Ramadan", "شهر القرآن والصيام والقيام والرحمة والمغفرة.", "The blessed month of fasting, Quran, and mercy.", isMajorEid = true),
        IslamicEvent(9, 27, "ليلة القدر المباركة (تُتحرى في العشر الأواخر)", "Laylat al-Qadr (Last 10 Nights)", "ليلة خير من ألف شهر.", "The Night of Decree, better than a thousand months."),
        IslamicEvent(10, 1, "عيد الفطر المبارك", "Eid al-Fitr", "يوم الفرح والشكر بعد إتمام صيام رمضان.", "Festival of breaking the fast after Ramadan.", isMajorEid = true),
        IslamicEvent(12, 8, "يوم التروية", "Day of Tarwiyah", "بداية مناسك الحج المباركة.", "Beginning of the sacred Hajj pilgrimage rites."),
        IslamicEvent(12, 9, "يوم عرفة", "Day of Arafah", "أعظم أيام السنة، يُستحب صيامه لغير الحاج.", "Best day of the year; fasting is highly recommended.", isMajorEid = true),
        IslamicEvent(12, 10, "عيد الأضحى المبارك", "Eid al-Adha", "عيد النحر والتضحية وتوزيع الأضاحي.", "Festival of Sacrifice and gratitude.", isMajorEid = true)
    )

    fun toHijri(cal: Calendar = Calendar.getInstance()): HijriDateInfo {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val hijrah = HijrahDate.from(LocalDate.of(year, month, day))
            val hDay = hijrah.get(ChronoField.DAY_OF_MONTH)
            val hMonth = hijrah.get(ChronoField.MONTH_OF_YEAR)
            val hYear = hijrah.get(ChronoField.YEAR)
            HijriDateInfo(
                day = hDay,
                month = hMonth,
                year = hYear,
                monthNameAr = hijriMonthsAr.getOrElse(hMonth - 1) { "" },
                monthNameEn = hijriMonthsEn.getOrElse(hMonth - 1) { "" }
            )
        } else {
            tabularToHijri(year, month, day)
        }
    }

    fun formatGregorian(cal: Calendar = Calendar.getInstance(), isArabic: Boolean): String {
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = cal.get(Calendar.MONTH)
        val y = cal.get(Calendar.YEAR)
        return if (isArabic) {
            "$d ${gregorianMonthsAr.getOrElse(m) { "" }} $y م"
        } else {
            "$d ${gregorianMonthsEn.getOrElse(m) { "" }} $y"
        }
    }

    fun isSunnahFastingDay(cal: Calendar, hijri: HijriDateInfo): String? {
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return when {
            hijri.month == 12 && hijri.day == 9 -> "عرفة"
            hijri.month == 1 && hijri.day == 10 -> "عاشوراء"
            hijri.day in listOf(13, 14, 15) && hijri.month != 9 -> "الأيام البيض"
            dow == Calendar.MONDAY -> "الاثنين"
            dow == Calendar.THURSDAY -> "الخميس"
            else -> null
        }
    }

    fun isSunnahFastingDayEn(cal: Calendar, hijri: HijriDateInfo): String? {
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return when {
            hijri.month == 12 && hijri.day == 9 -> "Arafah"
            hijri.month == 1 && hijri.day == 10 -> "Ashura"
            hijri.day in listOf(13, 14, 15) && hijri.month != 9 -> "White Days"
            dow == Calendar.MONDAY -> "Monday"
            dow == Calendar.THURSDAY -> "Thursday"
            else -> null
        }
    }

    fun getEventForHijri(month: Int, day: Int): IslamicEvent? =
        islamicEvents.firstOrNull { it.hijriMonth == month && it.hijriDay == day }

    private fun tabularToHijri(y: Int, m: Int, d: Int): HijriDateInfo {
        var year = y
        var month = m
        if (month < 3) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val jd = floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + d + b - 1524
        val l0 = jd - 1948440 + 10632
        val n = floor((l0 - 1) / 10631.0)
        val l1 = l0 - 10631 * n + 354
        val j = (floor((10985 - l1) / 5316.0)) * (floor((50 * l1) / 17719.0)) +
            (floor(l1 / 5670.0)) * (floor((43 * l1) / 15238.0))
        val l2 = l1 - (floor((30 - j) / 15.0)) * (floor((17719 * j) / 50.0)) -
            (floor(j / 16.0)) * (floor((15238 * j) / 43.0)) + 29
        val hMonth = floor((24 * l2) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l2 - floor((709 * hMonth) / 24.0)).toInt().coerceIn(1, 30)
        val hYear = (30 * n + j - 30).toInt()
        return HijriDateInfo(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameAr = hijriMonthsAr.getOrElse(hMonth - 1) { "" },
            monthNameEn = hijriMonthsEn.getOrElse(hMonth - 1) { "" }
        )
    }
}
