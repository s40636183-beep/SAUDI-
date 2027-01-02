package com.example

import android.app.Application
import com.example.audio.QuranAudioManager
import com.example.data.SaudiIslamikRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.SaudiIslamikDatabase
import com.example.data.remote.QuranApiService
import com.example.notifications.PrayerNotificationScheduler

class SaudiIslamikApp : Application() {
    lateinit var repository: SaudiIslamikRepository
        private set
    lateinit var audioManager: QuranAudioManager
        private set

    override fun onCreate() {
        super.onCreate()
        val db = SaudiIslamikDatabase.getInstance(this)
        val prefs = PreferencesManager(this)
        val api = QuranApiService.create()
        repository = SaudiIslamikRepository(
            prayerLogDao = db.prayerLogDao(),
            quranDao = db.quranDao(),
            tasbihDao = db.tasbihDao(),
            favoritesDao = db.favoritesDao(),
            downloadDao = db.downloadDao(),
            prefs = prefs,
            quranApi = api
        )
        audioManager = QuranAudioManager(this, db.downloadDao())
        PrayerNotificationScheduler.ensureChannels(this)
    }
}
