package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.PreferencesManager
import com.example.data.model.PrayerKey
import com.example.data.prayer.PrayerTimesCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar

object PrayerNotificationScheduler {
    const val CHANNEL_PRAYER = "saudi_islamik_prayer"
    const val CHANNEL_AZKAR = "saudi_islamik_azkar"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java)
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                context.getString(R.string.notification_channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_prayer_desc)
                enableVibration(true)
            }
            val azkarChannel = NotificationChannel(
                CHANNEL_AZKAR,
                context.getString(R.string.notification_channel_azkar_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_azkar_desc)
            }
            nm.createNotificationChannel(prayerChannel)
            nm.createNotificationChannel(azkarChannel)
        }
    }

    fun scheduleNextPrayerAlarms(context: Context) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val settings = runBlocking { PreferencesManager(context).settingsFlow.first() }
        if (!settings.adhanNotificationsEnabled) return

        val now = System.currentTimeMillis()
        val times = PrayerTimesCalculator.calculateDailyPrayerTimes(
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = settings.calculationMethod,
            hanafiAsr = settings.hanafiAsr,
            manualOffsets = settings.manualOffsets
        )

        times.filter { it.key.isTrackable }.forEachIndexed { idx, entry ->
            val enabled = settings.prayerNotificationMap[entry.key] ?: true
            if (!enabled) return@forEachIndexed

            val triggerTime = if (entry.epochMillis > now) entry.epochMillis else entry.epochMillis + 86_400_000L
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra("prayer_id", entry.key.id)
                putExtra("is_reminder", false)
                putExtra("is_arabic", settings.isArabic)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                1000 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pi)
            } catch (_: SecurityException) {
            }

            if (settings.prePrayerReminderMinutes > 0) {
                val reminderTime = triggerTime - settings.prePrayerReminderMinutes * 60_000L
                if (reminderTime > now) {
                    val rIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        putExtra("prayer_id", entry.key.id)
                        putExtra("is_reminder", true)
                        putExtra("minutes_before", settings.prePrayerReminderMinutes)
                        putExtra("is_arabic", settings.isArabic)
                    }
                    val rPi = PendingIntent.getBroadcast(
                        context,
                        2000 + idx,
                        rIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    try {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTime, rPi)
                    } catch (_: SecurityException) {
                    }
                }
            }
        }
    }

    fun sendTestNotification(context: Context, isArabic: Boolean, muezzinName: String) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java)
        val openIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context,
            9001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (isArabic) "سعودي إسلامك • اختبار تنبيه الأذان" else "Saudi Islamik • Adhan Alert Test"
        val body = if (isArabic) "حان الآن موعد الصلاة — بصوت $muezzinName" else "It is time for prayer — $muezzinName"
        val notification = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            nm.notify(9001, notification)
        } catch (_: SecurityException) {
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerNotificationScheduler.ensureChannels(context)
        val prayerId = intent.getStringExtra("prayer_id") ?: PrayerKey.FAJR.id
        val prayer = PrayerKey.fromId(prayerId)
        val isReminder = intent.getBooleanExtra("is_reminder", false)
        val minutesBefore = intent.getIntExtra("minutes_before", 10)
        val isArabic = intent.getBooleanExtra("is_arabic", true)

        val title = if (isReminder) {
            if (isArabic) "تذكير بقرب صلاة ${prayer.nameAr}" else "Upcoming ${prayer.nameEn} Prayer"
        } else {
            if (isArabic) "حان الآن موعد صلاة ${prayer.nameAr}" else "Time for ${prayer.nameEn} Prayer"
        }
        val body = if (isReminder) {
            if (isArabic) "تبقى $minutesBefore دقائق على أذان ${prayer.nameAr}" else "$minutesBefore minutes remaining until ${prayer.nameEn}"
        } else {
            if (isArabic) "حيّ على الصلاة، حيّ على الفلاح • سعودي إسلامك" else "Come to prayer, come to success • Saudi Islamik"
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context,
            prayer.ordinal,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PrayerNotificationScheduler.CHANNEL_PRAYER)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java)
        try {
            nm.notify(if (isReminder) 300 + prayer.ordinal else 100 + prayer.ordinal, notification)
        } catch (_: SecurityException) {
        }

        // Reschedule next cycle
        PrayerNotificationScheduler.scheduleNextPrayerAlarms(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val cal = Calendar.getInstance()
            if (cal.timeInMillis > 0L) {
                PrayerNotificationScheduler.scheduleNextPrayerAlarms(context)
            }
        }
    }
}
