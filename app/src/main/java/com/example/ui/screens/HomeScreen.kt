package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.calendar.HijriCalendarHelper
import com.example.data.calendar.HijriDateInfo
import com.example.data.content.HadithCatalog
import com.example.data.content.QuranCatalog
import com.example.data.local.PrayerLogEntity
import com.example.data.local.UserSettings
import com.example.data.model.PrayerKey
import com.example.data.model.PrayerTimeEntry
import com.example.data.prayer.PrayerTimesCalculator
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalGoldIconFrame
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.components.SaudiIslamikEmblem
import com.example.ui.components.bTxt
import com.example.ui.components.formatCountdownArabicOrEn
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush
import java.util.Calendar

data class HomeQuickTile(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    settings: UserSettings,
    hijri: HijriDateInfo,
    prayerTimes: List<PrayerTimeEntry>,
    nowMillis: Long,
    todayLogs: List<PrayerLogEntity>,
    onOpenQuran: (Int?) -> Unit,
    onOpenReciters: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenPrayerTracker: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenHadith: () -> Unit,
    onOpenProphets: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onTogglePrayerLog: (PrayerKey, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = settings.isArabic
    val (nextPrayer, remainingSec) = remember(prayerTimes, nowMillis) {
        PrayerTimesCalculator.getNextPrayer(prayerTimes, nowMillis)
    }
    val completedSet = remember(todayLogs) {
        todayLogs.filter { it.completed }.map { it.prayerId }.toSet()
    }
    val lastSurah = remember(settings.lastSurahNumber) { QuranCatalog.byNumber(settings.lastSurahNumber) }
    val gregorianText = remember(isArabic) { HijriCalendarHelper.formatGregorian(Calendar.getInstance(), isArabic) }
    val dailyHadith = remember(hijri.day) {
        HadithCatalog.allHadiths[hijri.day % HadithCatalog.allHadiths.size]
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_home_hero_makkah) else null

    val quickTiles = remember(isArabic) {
        listOf(
            HomeQuickTile("quran", "القرآن الكريم", "Holy Quran", "114 سورة وتفسير", "114 Surahs & Tafsir", Icons.Rounded.MenuBook) { onOpenQuran(null) },
            HomeQuickTile("reciters", "المكتبة الصوتية", "Audio Reciters", "15 قارئاً عالمياً", "15 World Reciters", Icons.Rounded.Headphones, onOpenReciters),
            HomeQuickTile("azkar", "الأذكار والأدعية", "Azkar & Duas", "الصباح والمساء", "Morning & Evening", Icons.Rounded.VolunteerActivism, onOpenAzkar),
            HomeQuickTile("tasbih", "السبحة الإلكترونية", "Tasbih", "عداد تسبيح ذكي", "Smart Dhikr Counter", Icons.Rounded.RadioButtonChecked, onOpenTasbih),
            HomeQuickTile("qibla", "اتجاه القبلة", "Qibla Compass", "بوصلة الكعبة", "Live Kaaba Bearing", Icons.Rounded.Explore, onOpenQibla),
            HomeQuickTile("tracker", "متتبع الصلاة", "Prayer Tracker", "إحصائيات الالتزام", "Daily & Monthly Log", Icons.Rounded.CheckCircle, onOpenPrayerTracker),
            HomeQuickTile("hadith", "الحديث الشريف", "Hadith Library", "البخاري ومسلم", "Bukhari & Muslim", Icons.Rounded.FormatQuote, onOpenHadith),
            HomeQuickTile("prophets", "قصص الأنبياء", "Prophets Stories", "25 نبياً ورسولاً", "25 Ordered Stories", Icons.Rounded.HistoryEdu, onOpenProphets)
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header + Hijri Date + Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SaudiIslamikEmblem(size = 48.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "سعودي إسلامك" else "SAUDI ISLAMIK",
                        fontFamily = if (isArabic) AmiriFontFamily else PlayfairFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Text(
                        text = hijri.format(isArabic) + " • " + gregorianText,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSandText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onOpenCalendar,
                    modifier = Modifier.testTag("home_calendar_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = bTxt("التقويم الهجري", "Hijri Calendar"),
                        tint = RoyalGold
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .testTag("home_settings_button")
                        .border(1.dp, goldBorderBrush(0.45f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = bTxt("الإعدادات", "Settings"),
                        tint = ChampagneGold
                    )
                }
            }
        }

        // Next Prayer Luxury Hero Card with Makkah Night Panorama
        item {
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(shape)
                    .border(1.2.dp, goldBorderBrush(0.85f), shape)
                    .clickable(onClick = onOpenPrayerTimes)
                    .testTag("home_next_prayer_hero")
            ) {
                AsyncImage(
                    model = R.drawable.img_home_hero_makkah,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    ObsidianBlack.copy(alpha = 0.72f),
                                    ObsidianBlack.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ObsidianBlack.copy(alpha = 0.65f))
                                .border(1.dp, goldBorderBrush(0.55f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = RoyalGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) settings.cityNameAr else settings.cityNameEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(RoyalGold.copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = bTxt("الأذان والمواقيت", "Adhan & Times"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = bTxt("الصلاة القادمة", "Next Prayer"),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSandText
                            )
                            Text(
                                text = if (isArabic) nextPrayer.key.nameAr else nextPrayer.key.nameEn,
                                fontFamily = if (isArabic) AmiriFontFamily else PlayfairFontFamily,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                            Text(
                                text = nextPrayer.formatted(isArabic),
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalGold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = bTxt("الوقت المتبقي", "Time Remaining"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                            Text(
                                text = formatCountdownArabicOrEn(remainingSec),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }
        }

        // 5 Daily Prayer Times Strip with Quick Check-in
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(prayerTimes.filter { it.key.isTrackable }, key = { it.key.id }) { entry ->
                    val isNext = entry.key == nextPrayer.key
                    val isDone = completedSet.contains(entry.key.id)
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .width(86.dp)
                            .clip(shape)
                            .background(
                                if (isNext) goldLinearBrush()
                                else Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                        ObsidianBlack.copy(alpha = 0.96f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = if (isDone) {
                                    Brush.linearGradient(
                                        listOf(
                                            SacredEmerald.copy(alpha = 0.85f),
                                            SacredEmerald.copy(alpha = 0.85f)
                                        )
                                    )
                                } else {
                                    goldBorderBrush(if (isNext) 1f else 0.45f)
                                },
                                shape = shape
                            )
                            .clickable { onTogglePrayerLog(entry.key, !isDone) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isArabic) entry.key.nameAr else entry.key.nameEn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isNext) ObsidianBlack else ChampagneGold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = entry.formatted(isArabic),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNext) ObsidianBlack.copy(alpha = 0.85f) else WarmSandText,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = if (isDone) bTxt("تمت الصلاة", "Completed") else bTxt("غير مسجلة", "Pending"),
                                tint = when {
                                    isDone && isNext -> ObsidianBlack
                                    isDone -> SacredEmerald
                                    isNext -> ObsidianBlack.copy(alpha = 0.3f)
                                    else -> RoyalGold.copy(alpha = 0.25f)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Resume Last Quran Read Card
        item {
            RoyalGoldCard(
                elevated = true,
                onClick = { onOpenQuran(lastSurah.number) },
                modifier = Modifier.fillMaxWidth().testTag("home_continue_quran_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalGoldIconFrame(
                        icon = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        size = 50.dp,
                        iconSize = 24.dp,
                        filled = true
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bTxt("متابعة قراءة القرآن الكريم", "Continue Reading Quran"),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmSandText
                        )
                        Text(
                            text = if (isArabic) {
                                "سورة ${lastSurah.nameAr} • الآية ${settings.lastAyahNumber}"
                            } else {
                                "Surah ${lastSurah.nameEn} • Ayah ${settings.lastAyahNumber}"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ChampagneGold
                        )
                    }
                    Text(
                        text = bTxt("قراءة", "Read"),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalGold
                    )
                }
            }
        }

        // Quick Access Grid
        item {
            RoyalSectionTitle(
                title = bTxt("الأقسام الإسلامية", "Islamic Sections"),
                actionLabel = bTxt("المواقيت", "Times"),
                onAction = onOpenPrayerTimes
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickTiles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { tile ->
                            RoyalGoldCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_${tile.id}"),
                                onClick = tile.onClick,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RoyalGoldIconFrame(
                                        icon = tile.icon,
                                        contentDescription = null,
                                        size = 42.dp,
                                        iconSize = 21.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isArabic) tile.titleAr else tile.titleEn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ChampagneGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isArabic) tile.subtitleAr else tile.subtitleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmSandText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Hadith Highlight
        item {
            RoyalSectionTitle(
                title = bTxt("حديث اليوم", "Hadith of the Day"),
                actionLabel = bTxt("المزيد", "More"),
                onAction = onOpenHadith
            )
            Spacer(modifier = Modifier.height(8.dp))
            RoyalGoldCard(onClick = onOpenHadith, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) dailyHadith.textAr else dailyHadith.textEn,
                        fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                        fontSize = if (isArabic) 19.sp else 15.sp,
                        lineHeight = if (isArabic) 30.sp else 23.sp,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) {
                                "${dailyHadith.collection.titleAr} • ${dailyHadith.numberLabel}"
                            } else {
                                "${dailyHadith.collection.titleEn} • #${dailyHadith.numberLabel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalGold
                        )
                        Text(
                            text = if (isArabic) dailyHadith.gradeAr else dailyHadith.gradeEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = SacredEmerald
                        )
                    }
                }
            }
        }

        // Brand Signature Footer
        item {
            GoldOrnamentDivider()
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SAUDI ISLAMIK • سعودي إسلامك",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                    color = RoyalGold
                )
                Text(
                    text = bTxt("تصميم وتطوير: حامد السعودي – رفيق المسلم في كل يوم", "Designed & Developed by Hamed Al Saudi"),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmSandText.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
