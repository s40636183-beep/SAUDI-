package com.example.data.prayer

import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerKey
import com.example.data.model.PrayerTimeEntry
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimesCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    fun calculateDailyPrayerTimes(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        hanafiAsr: Boolean = false,
        manualOffsets: Map<PrayerKey, Int> = emptyMap(),
        date: Calendar = Calendar.getInstance()
    ): List<PrayerTimeEntry> {
        val year = date.get(Calendar.YEAR)
        val month = date.get(Calendar.MONTH) + 1
        val day = date.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = date.timeZone.getOffset(date.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd)

        val dhuhrTime = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)
        val sunriseTime = dhuhrTime - hourAngle(latitude, declination, 0.833) / 15.0
        val sunsetTime = dhuhrTime + hourAngle(latitude, declination, 0.833) / 15.0
        val fajrTime = dhuhrTime - hourAngle(latitude, declination, method.fajrAngle) / 15.0

        val asrShadowFactor = if (hanafiAsr) 2.0 else 1.0
        val asrAngle = -toDeg(atan(1.0 / (asrShadowFactor + tan(toRad(kotlin.math.abs(latitude - declination))))))
        val asrTime = dhuhrTime + hourAngle(latitude, declination, asrAngle) / 15.0

        val maghribTime = sunsetTime
        val ishaTime = if (method.ishaFixedMinutesAfterMaghrib != null) {
            maghribTime + method.ishaFixedMinutesAfterMaghrib / 60.0
        } else {
            dhuhrTime + hourAngle(latitude, declination, method.ishaAngle) / 15.0
        }

        val rawMap = mapOf(
            PrayerKey.FAJR to fajrTime,
            PrayerKey.SUNRISE to sunriseTime,
            PrayerKey.DHUHR to dhuhrTime,
            PrayerKey.ASR to asrTime,
            PrayerKey.MAGHRIB to maghribTime,
            PrayerKey.ISHA to ishaTime
        )

        return PrayerKey.entries.map { key ->
            val hoursFloat = rawMap[key] ?: 12.0
            val totalMinutes = kotlin.math.round(fixHour(hoursFloat) * 60.0).toInt() + (manualOffsets[key] ?: 0)
            val normalizedMinutes = ((totalMinutes % 1440) + 1440) % 1440
            val h = normalizedMinutes / 60
            val m = normalizedMinutes % 60
            val entryCal = (date.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            PrayerTimeEntry(
                key = key,
                hour = h,
                minute = m,
                epochMillis = entryCal.timeInMillis
            )
        }
    }

    fun getNextPrayer(
        times: List<PrayerTimeEntry>,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<PrayerTimeEntry, Long> {
        val obligatory = times.filter { it.key.isTrackable }
        val upcoming = obligatory.firstOrNull { it.epochMillis > nowMillis }
        return if (upcoming != null) {
            upcoming to ((upcoming.epochMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        } else {
            val fajr = obligatory.first()
            val tomorrowFajrMillis = fajr.epochMillis + 86_400_000L
            fajr.copy(epochMillis = tomorrowFajrMillis) to ((tomorrowFajrMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        }
    }

    /**
     * Returns true great-circle bearing in degrees [0, 360) from North toward the Kaaba.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = toRad(latitude)
        val lat2 = toRad(KAABA_LAT)
        val dLon = toRad(KAABA_LON - longitude)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = toDeg(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    /**
     * Returns distance in kilometers to the Kaaba using Haversine formula.
     */
    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val r = 6371.0
        val dLat = toRad(KAABA_LAT - latitude)
        val dLon = toRad(KAABA_LON - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(toRad(latitude)) * cos(toRad(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1 - a).coerceAtLeast(0.0)))
        return r * c
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(toRad(g)) + 0.020 * sin(toRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = toDeg(atan2(cos(toRad(e)) * sin(toRad(l)), cos(toRad(l)))) / 15.0
        val decl = toDeg(asin(sin(toRad(e)) * sin(toRad(l))))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val cosH = (-sin(toRad(angle)) - sin(toRad(lat)) * sin(toRad(decl))) /
            (cos(toRad(lat)) * cos(toRad(decl)))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return toDeg(acos(clamped))
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }

    private fun toRad(deg: Double): Double = deg * PI / 180.0
    private fun toDeg(rad: Double): Double = rad * 180.0 / PI

    fun todayDateKey(cal: Calendar = Calendar.getInstance()): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun formatTzLabel(): String = TimeZone.getDefault().id
}
