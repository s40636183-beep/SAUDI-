package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.content.QuranCatalog
import com.example.data.content.RecitersCatalog
import com.example.data.local.UserSettings
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahMeta
import com.example.ui.QuranReaderUiState
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.RoyalGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.bTxt
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush

@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    readerState: QuranReaderUiState,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onLoadSurah: (Int, Boolean) -> Unit,
    onBookmarkAyah: (Int, Int) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onPlaySurah: (ReciterInfo, SurahMeta) -> Unit,
    onTogglePlay: () -> Unit,
    onDownloadSurah: (ReciterInfo, SurahMeta) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isArabic = settings.isArabic
    val surah = remember(surahNumber) { QuranCatalog.byNumber(surahNumber) }
    val reciter = remember(settings.defaultReciterId) { RecitersCatalog.byId(settings.defaultReciterId) }

    var showTafsir by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(!isArabic) }
    var showDisplayPanel by remember { mutableStateOf(false) }

    LaunchedEffect(surahNumber) {
        onLoadSurah(surahNumber, false)
    }

    val isThisSurahPlaying = audioState.isActive && audioState.surahNumber == surahNumber && audioState.isPlaying
    val dimAlpha = (1f - settings.quranBrightness).coerceIn(0f, 0.55f)

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            RoyalScreenHeader(
                title = if (isArabic) "سورة ${surah.nameAr}" else "Surah ${surah.nameEn}",
                subtitle = if (isArabic) {
                    "${if (surah.isMakki) "مكية" else "مدنية"} • ${surah.ayahCount} آية • ${reciter.nameAr}"
                } else {
                    "${surah.englishTranslation} • ${surah.ayahCount} Ayahs"
                },
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showTafsir = !showTafsir }) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = bTxt("إظهار التفسير", "Toggle Tafsir"),
                            tint = if (showTafsir) ChampagneGold else WarmSandText.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(onClick = { showDisplayPanel = !showDisplayPanel }) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = bTxt("حجم الخط والإضاءة", "Font & Brightness"),
                            tint = if (showDisplayPanel) ChampagneGold else WarmSandText
                        )
                    }
                }
            )

            // Quick Play & Download Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalGoldButton(
                    text = if (isThisSurahPlaying) bTxt("إيقاف مؤقت", "Pause") else bTxt("استماع للسورة", "Play Surah"),
                    icon = if (isThisSurahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    onClick = {
                        if (audioState.isActive && audioState.surahNumber == surahNumber) onTogglePlay()
                        else onPlaySurah(reciter, surah)
                    },
                    modifier = Modifier.weight(1f).testTag("reader_play_button")
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoyalGold.copy(alpha = 0.14f))
                        .border(1.dp, goldBorderBrush(0.65f), RoundedCornerShape(14.dp))
                        .clickable { onDownloadSurah(reciter, surah) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = bTxt("تحميل للاستماع دون إنترنت", "Download for offline"),
                        tint = ChampagneGold
                    )
                }
            }

            if (showDisplayPanel) {
                RoyalGoldCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = bTxt("حجم الخط القرآني: ${settings.quranFontSizeSp.toInt()}sp", "Quran Font Size: ${settings.quranFontSizeSp.toInt()}sp"),
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                        Slider(
                            value = settings.quranFontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 20f..38f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = RoyalGold)
                        )
                        Text(
                            text = bTxt("سطوع القراءة: ${(settings.quranBrightness * 100).toInt()}%", "Reading Brightness: ${(settings.quranBrightness * 100).toInt()}%"),
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                        Slider(
                            value = settings.quranBrightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0.45f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = RoyalGold)
                        )
                    }
                }
            }

            when {
                readerState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = RoyalGold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = bTxt("جارٍ تحميل آيات السورة والتفسير...", "Loading surah verses & tafsir..."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSandText
                            )
                        }
                    }
                }
                readerState.errorMessage != null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        RoyalGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = readerState.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                RoyalGoldButton(
                                    text = bTxt("إعادة المحاولة", "Retry"),
                                    icon = Icons.Rounded.Refresh,
                                    onClick = { onLoadSurah(surahNumber, true) }
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (readerState.isOfflineFallback) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SacredEmerald.copy(alpha = 0.16f))
                                        .border(1.dp, SacredEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = SacredEmerald, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = bTxt("تقرأ الآن من النسخة المحفوظة دون إنترنت", "Reading from offline cached copy"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SacredEmerald
                                    )
                                }
                            }
                        }

                        // Basmalah Header (except Surah 9 At-Tawbah and Surah 1 where it's Ayah 1)
                        if (surahNumber != 9 && surahNumber != 1) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = (settings.quranFontSizeSp + 2f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampagneGold,
                                        textAlign = TextAlign.Center
                                    )
                                    GoldOrnamentDivider(modifier = Modifier.fillMaxWidth(0.7f))
                                }
                            }
                        }

                        items(readerState.ayahs, key = { it.numberInSurah }) { ayah ->
                            RoyalGoldCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(16.dp),
                                onClick = { onSaveLastRead(surahNumber, ayah.numberInSurah) }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Uthmani Verse Text
                                    Text(
                                        text = "${ayah.textUthmani} ﴿${ayah.numberInSurah}﴾",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = settings.quranFontSizeSp.sp,
                                        lineHeight = (settings.quranFontSizeSp * 1.85f).sp,
                                        color = ChampagneGold,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (showTafsir && ayah.tafsirAr.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ObsidianBlack.copy(alpha = 0.55f))
                                                .border(0.8.dp, RoyalGold.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = bTxt("التفسير الميسر", "Tafsir Al-Muyassar"),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = RoyalGold
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = ayah.tafsirAr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = WarmSandText
                                                )
                                            }
                                        }
                                    }

                                    if (showEnglish && ayah.translationEn.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = ayah.translationEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmSandText.copy(alpha = 0.9f)
                                        )
                                    }

                                    if (ayah.keyWordsNote.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "معاني الكلمات: ${ayah.keyWordsNote}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SacredEmerald
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(
                                            onClick = {
                                                onBookmarkAyah(surahNumber, ayah.numberInSurah)
                                                onSaveLastRead(surahNumber, ayah.numberInSurah)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BookmarkAdd,
                                                contentDescription = bTxt("إضافة علامة مرجعية", "Bookmark verse"),
                                                tint = RoyalGold
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val send = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(
                                                        Intent.EXTRA_TEXT,
                                                        "${ayah.textUthmani}\n[سورة ${surah.nameAr} - آية ${ayah.numberInSurah}]\nتطبيق SAUDI ISLAMIK"
                                                    )
                                                }
                                                context.startActivity(Intent.createChooser(send, "Share Ayah"))
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = bTxt("مشاركة الآية", "Share verse"),
                                                tint = WarmSandText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Next/Prev Surah Navigation Footer
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (surahNumber > 1) {
                                    RoyalGoldButton(
                                        text = bTxt("السورة السابقة", "Previous"),
                                        onClick = { onLoadSurah(surahNumber - 1, false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (surahNumber < 114) {
                                    RoyalGoldButton(
                                        text = bTxt("السورة التالية", "Next Surah"),
                                        onClick = { onLoadSurah(surahNumber + 1, false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }

        // Software brightness veil for comfortable night reading
        if (dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }
    }
}
