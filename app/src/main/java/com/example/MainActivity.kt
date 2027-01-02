package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.content.QuranCatalog
import com.example.data.content.RecitersCatalog
import com.example.ui.MainViewModel
import com.example.ui.components.FullAudioPlayerSheet
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HijriCalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.PrayerTrackerScreen
import com.example.ui.screens.ProphetsScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SaudiIslamikTheme
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmSandText

sealed interface AppDestination {
    data object Home : AppDestination
    data object Quran : AppDestination
    data class QuranReader(val surahNumber: Int) : AppDestination
    data object Reciters : AppDestination
    data object Azkar : AppDestination
    data object More : AppDestination
    data object PrayerTimes : AppDestination
    data object PrayerTracker : AppDestination
    data object Qibla : AppDestination
    data object Tasbih : AppDestination
    data object Hadith : AppDestination
    data object Prophets : AppDestination
    data object Calendar : AppDestination
    data object Settings : AppDestination
}

private data class BottomNavTab(
    val destination: AppDestination,
    val labelAr: String,
    val labelEn: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()

            SaudiIslamikTheme(
                variant = settings.themeVariant,
                isArabic = settings.isArabic,
                fontScale = settings.fontScale
            ) {
                var showSplash by remember { mutableStateOf(true) }
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(600),
                    label = "splash_crossfade"
                ) { splash ->
                    if (splash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        SaudiIslamikRoot(vm = vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun SaudiIslamikRoot(vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val cachedSurahs by vm.cachedSurahNumbers.collectAsStateWithLifecycle()
    val tasbihItems by vm.tasbihItems.collectAsStateWithLifecycle()
    val favoriteReciters by vm.favoriteReciters.collectAsStateWithLifecycle()
    val favoriteAzkar by vm.favoriteAzkar.collectAsStateWithLifecycle()
    val favoriteHadith by vm.favoriteHadith.collectAsStateWithLifecycle()
    val downloads by vm.downloads.collectAsStateWithLifecycle()
    val downloadProgress by vm.downloadProgress.collectAsStateWithLifecycle()
    val downloadError by vm.downloadError.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val todayKey by vm.todayKey.collectAsStateWithLifecycle()
    val todayLogs by vm.todayPrayerLogs.collectAsStateWithLifecycle()
    val recentLogs by vm.recentPrayerLogs.collectAsStateWithLifecycle()
    val nowMillis by vm.nowMillis.collectAsStateWithLifecycle()
    val hijriToday by vm.hijriToday.collectAsStateWithLifecycle()
    val quranReaderState by vm.quranReaderState.collectAsStateWithLifecycle()
    val backupMessage by vm.backupMessage.collectAsStateWithLifecycle()

    val prayerTimes = remember(
        settings.latitude,
        settings.longitude,
        settings.calculationMethod,
        settings.hanafiAsr,
        settings.manualOffsets
    ) { vm.calculatePrayerTimes(settings) }

    val backStack = remember { mutableStateListOf<AppDestination>(AppDestination.Home) }
    val current = backStack.last()
    var showFullPlayer by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(downloadError) {
        if (downloadError != null) {
            snackbarHostState.showSnackbar(downloadError!!)
            vm.audioManager.clearDownloadError()
        }
    }

    val navigateTo: (AppDestination) -> Unit = { dest ->
        if (dest != current) {
            backStack.add(dest)
        }
    }
    val switchTab: (AppDestination) -> Unit = { dest ->
        backStack.clear()
        backStack.add(dest)
    }
    val goBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            backStack[0] = AppDestination.Home
        }
    }

    val isArabic = settings.isArabic
    val tabs = remember {
        listOf(
            BottomNavTab(AppDestination.Home, "الرئيسية", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
            BottomNavTab(AppDestination.Quran, "القرآن", "Quran", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
            BottomNavTab(AppDestination.Reciters, "القراء", "Reciters", Icons.Rounded.Headphones, Icons.Outlined.Headphones),
            BottomNavTab(AppDestination.Azkar, "الأذكار", "Azkar", Icons.Rounded.VolunteerActivism, Icons.Outlined.VolunteerActivism),
            BottomNavTab(AppDestination.More, "المزيد", "More", Icons.Rounded.GridView, Icons.Outlined.GridView)
        )
    }

    val showChrome = current in listOf(
        AppDestination.Home,
        AppDestination.Quran,
        AppDestination.Reciters,
        AppDestination.Azkar,
        AppDestination.More
    )

    RoyalAnimatedBackground(animated = settings.animatedBackground) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWide && showChrome) {
                    NavigationRail(
                        containerColor = VelvetCharcoal.copy(alpha = 0.96f),
                        contentColor = ChampagneGold,
                        modifier = Modifier.fillMaxHeight().border(0.5.dp, RoyalGold.copy(alpha = 0.25f))
                    ) {
                        tabs.forEach { tab ->
                            val selected = current == tab.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { switchTab(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                        contentDescription = if (isArabic) tab.labelAr else tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isArabic) tab.labelAr else tab.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = RoyalGold,
                                    unselectedIconColor = WarmSandText,
                                    unselectedTextColor = WarmSandText
                                )
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (!isWide && showChrome) {
                                        Modifier.background(VelvetCharcoal.copy(alpha = 0.96f))
                                    } else {
                                        Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                    }
                                )
                        ) {
                            MiniAudioPlayerBar(
                                state = audioState,
                                onTogglePlay = { vm.audioManager.togglePlayPause() },
                                onExpand = { showFullPlayer = true },
                                onDismiss = { vm.audioManager.stopAndDismiss() }
                            )
                            if (!isWide && showChrome) {
                                HorizontalDivider(thickness = 0.6.dp, color = RoyalGold.copy(alpha = 0.35f))
                                NavigationBar(
                                    containerColor = VelvetCharcoal.copy(alpha = 0.96f),
                                    contentColor = ChampagneGold,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    tabs.forEach { tab ->
                                        val selected = current == tab.destination
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { switchTab(tab.destination) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                                    contentDescription = if (isArabic) tab.labelAr else tab.labelEn
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = if (isArabic) tab.labelAr else tab.labelEn,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = ObsidianBlack,
                                                selectedTextColor = ChampagneGold,
                                                indicatorColor = RoyalGold,
                                                unselectedIconColor = WarmSandText,
                                                unselectedTextColor = WarmSandText
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)

                        when (current) {
                            AppDestination.Home -> HomeScreen(
                                settings = settings,
                                hijri = hijriToday,
                                prayerTimes = prayerTimes,
                                nowMillis = nowMillis,
                                todayLogs = todayLogs,
                                onOpenQuran = { surahNum ->
                                    if (surahNum != null) navigateTo(AppDestination.QuranReader(surahNum))
                                    else switchTab(AppDestination.Quran)
                                },
                                onOpenReciters = { switchTab(AppDestination.Reciters) },
                                onOpenAzkar = { switchTab(AppDestination.Azkar) },
                                onOpenTasbih = { navigateTo(AppDestination.Tasbih) },
                                onOpenQibla = { navigateTo(AppDestination.Qibla) },
                                onOpenPrayerTracker = { navigateTo(AppDestination.PrayerTracker) },
                                onOpenPrayerTimes = { navigateTo(AppDestination.PrayerTimes) },
                                onOpenHadith = { navigateTo(AppDestination.Hadith) },
                                onOpenProphets = { navigateTo(AppDestination.Prophets) },
                                onOpenCalendar = { navigateTo(AppDestination.Calendar) },
                                onOpenSettings = { navigateTo(AppDestination.Settings) },
                                onTogglePrayerLog = { key, done -> vm.togglePrayer(todayKey, key, done) },
                                modifier = contentModifier
                            )

                            AppDestination.Quran -> QuranScreen(
                                settings = settings,
                                bookmarks = bookmarks,
                                cachedSurahNumbers = cachedSurahs,
                                onOpenSurah = { navigateTo(AppDestination.QuranReader(it)) },
                                onDeleteBookmark = { vm.deleteBookmark(it) },
                                modifier = contentModifier
                            )

                            is AppDestination.QuranReader -> QuranReaderScreen(
                                surahNumber = current.surahNumber,
                                readerState = quranReaderState,
                                settings = settings,
                                audioState = audioState,
                                onBack = goBack,
                                onLoadSurah = { num, force -> vm.loadSurah(num, force) },
                                onBookmarkAyah = { s, a -> vm.toggleBookmark(s, a) },
                                onSaveLastRead = { s, a -> vm.saveLastRead(s, a) },
                                onFontSizeChange = { vm.setQuranFontSize(it) },
                                onBrightnessChange = { vm.setQuranBrightness(it) },
                                onPlaySurah = { rec, sur -> vm.playSurah(rec, sur, false) },
                                onTogglePlay = { vm.audioManager.togglePlayPause() },
                                onDownloadSurah = { rec, sur -> vm.downloadSurah(rec, sur, false) },
                                modifier = contentModifier
                            )

                            AppDestination.Reciters -> RecitersScreen(
                                favoriteIds = favoriteReciters,
                                downloads = downloads,
                                downloadProgress = downloadProgress,
                                defaultReciterId = settings.defaultReciterId,
                                onToggleFavorite = { vm.toggleFavoriteReciter(it) },
                                onSetDefaultReciter = { vm.setDefaultReciter(it) },
                                onPlaySurah = { rec, sur, mj -> vm.playSurah(rec, sur, mj) },
                                onDownloadSurah = { rec, sur, mj -> vm.downloadSurah(rec, sur, mj) },
                                onDeleteDownload = { vm.deleteDownload(it) },
                                modifier = contentModifier
                            )

                            AppDestination.Azkar -> AzkarScreen(
                                favoriteIds = favoriteAzkar,
                                vibrationEnabled = settings.tasbihVibrationEnabled,
                                onToggleFavorite = { vm.toggleFavoriteAzkar(it) },
                                onOpenTasbih = { navigateTo(AppDestination.Tasbih) },
                                modifier = contentModifier
                            )

                            AppDestination.More -> MoreScreen(
                                onOpenPrayerTimes = { navigateTo(AppDestination.PrayerTimes) },
                                onOpenPrayerTracker = { navigateTo(AppDestination.PrayerTracker) },
                                onOpenQibla = { navigateTo(AppDestination.Qibla) },
                                onOpenTasbih = { navigateTo(AppDestination.Tasbih) },
                                onOpenHadith = { navigateTo(AppDestination.Hadith) },
                                onOpenProphets = { navigateTo(AppDestination.Prophets) },
                                onOpenCalendar = { navigateTo(AppDestination.Calendar) },
                                onOpenSettings = { navigateTo(AppDestination.Settings) },
                                modifier = contentModifier
                            )

                            AppDestination.PrayerTimes -> PrayerTimesScreen(
                                settings = settings,
                                prayerTimes = prayerTimes,
                                nowMillis = nowMillis,
                                onBack = goBack,
                                onSelectCity = { vm.selectCity(it) },
                                onGpsLocation = { ar, en, lat, lon -> vm.updateGpsLocation(ar, en, lat, lon) },
                                onMethodChange = { vm.setCalculationMethod(it) },
                                onHanafiToggle = { vm.setHanafiAsr(it) },
                                onOffsetChange = { p, m -> vm.setPrayerOffset(p, m) },
                                onMuezzinChange = { vm.setMuezzin(it) },
                                onPreviewMuezzin = { vm.audioManager.playMuezzinPreview(it, settings.adhanVolume) },
                                onAdhanNotifToggle = { vm.setAdhanNotifications(it) },
                                onPrayerNotifToggle = { p, on -> vm.setPrayerNotification(p, on) },
                                onPreReminderChange = { vm.setPrePrayerReminder(it) },
                                onAdhanVolumeChange = { vm.setAdhanVolume(it) },
                                modifier = contentModifier
                            )

                            AppDestination.PrayerTracker -> PrayerTrackerScreen(
                                todayKey = todayKey,
                                recentLogs = recentLogs,
                                onBack = goBack,
                                onTogglePrayer = { d, p, done -> vm.togglePrayer(d, p, done) },
                                modifier = contentModifier
                            )

                            AppDestination.Qibla -> QiblaScreen(
                                settings = settings,
                                onBack = goBack,
                                modifier = contentModifier
                            )

                            AppDestination.Tasbih -> TasbihScreen(
                                items = tasbihItems,
                                vibrationEnabled = settings.tasbihVibrationEnabled,
                                onBack = goBack,
                                onIncrement = { vm.incrementTasbih(it) },
                                onResetCurrent = { vm.resetTasbihCurrent(it) },
                                onUpdateGoal = { item, g -> vm.updateTasbihGoal(item, g) },
                                onAddCustom = { label, g -> vm.addCustomTasbih(label, g) },
                                onDeleteCustom = { vm.deleteTasbih(it) },
                                onToggleVibration = { vm.setTasbihVibration(it) },
                                modifier = contentModifier
                            )

                            AppDestination.Hadith -> HadithScreen(
                                favoriteIds = favoriteHadith,
                                onBack = goBack,
                                onToggleFavorite = { vm.toggleFavoriteHadith(it) },
                                modifier = contentModifier
                            )

                            AppDestination.Prophets -> ProphetsScreen(
                                onBack = goBack,
                                modifier = contentModifier
                            )

                            AppDestination.Calendar -> HijriCalendarScreen(
                                onBack = goBack,
                                modifier = contentModifier
                            )

                            AppDestination.Settings -> SettingsScreen(
                                settings = settings,
                                downloads = downloads,
                                backupMessage = backupMessage,
                                onBack = goBack,
                                onLanguageChange = { vm.setLanguage(it) },
                                onThemeChange = { vm.setTheme(it) },
                                onFontScaleChange = { vm.setFontScale(it) },
                                onAnimatedBgChange = { vm.setAnimatedBackground(it) },
                                onTasbihVibrationChange = { vm.setTasbihVibration(it) },
                                onAzkarReminderChange = { vm.setAzkarReminder(it) },
                                onOpenPrayerTimes = { navigateTo(AppDestination.PrayerTimes) },
                                onOpenReciters = { switchTab(AppDestination.Reciters) },
                                onExportBackup = { vm.exportBackupJson() },
                                onImportBackup = { vm.importBackupJson(it) },
                                onBackupSaved = { vm.notifyBackupSaved() },
                                onClearBackupMessage = { vm.clearBackupMessage() },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullPlayer && audioState.isActive) {
        FullAudioPlayerSheet(
            state = audioState,
            onDismiss = { showFullPlayer = false },
            onTogglePlay = { vm.audioManager.togglePlayPause() },
            onSeek = { vm.audioManager.seekTo(it) },
            onCycleSpeed = { vm.audioManager.cycleSpeed() },
            onToggleRepeat = { vm.audioManager.toggleRepeat() },
            onPrevious = {
                val surahNum = audioState.surahNumber ?: return@FullAudioPlayerSheet
                val recId = audioState.reciterId ?: return@FullAudioPlayerSheet
                if (surahNum > 1) {
                    vm.playSurah(RecitersCatalog.byId(recId), QuranCatalog.byNumber(surahNum - 1), audioState.isMujawwad)
                }
            },
            onNext = {
                val surahNum = audioState.surahNumber ?: return@FullAudioPlayerSheet
                val recId = audioState.reciterId ?: return@FullAudioPlayerSheet
                if (surahNum < 114) {
                    vm.playSurah(RecitersCatalog.byId(recId), QuranCatalog.byNumber(surahNum + 1), audioState.isMujawwad)
                }
            }
        )
    }
}
