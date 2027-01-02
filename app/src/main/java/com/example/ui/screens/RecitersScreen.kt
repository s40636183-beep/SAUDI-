package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.QuranCatalog
import com.example.data.content.RecitersCatalog
import com.example.data.local.DownloadedAudioEntity
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahMeta
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalGoldIconFrame
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.bTxt
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush

@Composable
fun RecitersScreen(
    favoriteIds: List<String>,
    downloads: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Float>,
    defaultReciterId: String,
    onToggleFavorite: (String) -> Unit,
    onSetDefaultReciter: (String) -> Unit,
    onPlaySurah: (ReciterInfo, SurahMeta, Boolean) -> Unit,
    onDownloadSurah: (ReciterInfo, SurahMeta, Boolean) -> Unit,
    onDeleteDownload: (DownloadedAudioEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppLanguageIsArabic.current
    var selectedReciter by remember { mutableStateOf<ReciterInfo?>(null) }
    var useMujawwad by remember { mutableStateOf(false) }
    var tabIndex by remember { mutableIntStateOf(0) } // 0=All, 1=Favorites, 2=Mujawwad, 3=Downloads
    var query by remember { mutableStateOf("") }

    if (selectedReciter != null) {
        BackHandler { selectedReciter = null }
        val reciter = selectedReciter!!
        val filteredSurahs = remember(query) {
            val q = query.trim().lowercase()
            QuranCatalog.allSurahs.filter {
                q.isEmpty() || it.nameAr.contains(q) || it.nameEn.lowercase().contains(q) || it.number.toString() == q
            }
        }
        val downloadedKeys = remember(downloads) { downloads.map { it.downloadKey }.toSet() }

        Column(modifier = modifier.fillMaxSize()) {
            RoyalScreenHeader(
                title = if (isArabic) reciter.nameAr else reciter.nameEn,
                subtitle = if (isArabic) "${reciter.countryAr} • ${reciter.styleAr}" else "${reciter.countryEn} • ${reciter.styleEn}",
                onBack = { selectedReciter = null },
                actions = {
                    val isFav = favoriteIds.contains(reciter.id)
                    IconButton(onClick = { onToggleFavorite(reciter.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = bTxt("مفضلة القراء", "Favorite reciter"),
                            tint = if (isFav) RoyalGold else WarmSandText
                        )
                    }
                }
            )

            if (reciter.hasMujawwad) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(false to bTxt("مرتل", "Murattal"), true to bTxt("مجود", "Mujawwad")).forEach { (mj, label) ->
                        val active = useMujawwad == mj
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                                .border(1.dp, goldBorderBrush(if (active) 1f else 0.45f), RoundedCornerShape(14.dp))
                                .clickable { useMujawwad = mj },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) ObsidianBlack else ChampagneGold
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(bTxt("ابحث عن سورة للاستماع...", "Search surah to play..."), color = WarmSandText.copy(alpha = 0.65f)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = RoyalGold) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = bTxt("مسح", "Clear"), tint = WarmSandText)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = RoyalGold.copy(alpha = 0.35f),
                    focusedTextColor = ChampagneGold,
                    unfocusedTextColor = ChampagneGold
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val styleFlag = if (useMujawwad && reciter.hasMujawwad) "mj" else "mr"
                    val key = "${reciter.id}_${surah.number}_$styleFlag"
                    val isDownloaded = downloadedKeys.contains(key)
                    val progress = downloadProgress[key]

                    RoyalGoldCard(
                        onClick = {
                            onSetDefaultReciter(reciter.id)
                            onPlaySurah(reciter, surah, useMujawwad && reciter.hasMujawwad)
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RoyalGold.copy(alpha = 0.14f))
                                    .border(1.dp, goldBorderBrush(0.6f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${surah.number}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "سورة ${surah.nameAr}" else "Surah ${surah.nameEn}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                                Text(
                                    text = if (isDownloaded) bTxt("تم التحميل دون إنترنت", "Downloaded offline")
                                    else "${surah.ayahCount} ${bTxt("آية", "Ayahs")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDownloaded) SacredEmerald else WarmSandText
                                )
                            }
                            when {
                                progress != null -> {
                                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.size(26.dp),
                                            color = RoyalGold,
                                            strokeWidth = 2.5.dp
                                        )
                                    }
                                }
                                isDownloaded -> {
                                    Icon(
                                        imageVector = Icons.Rounded.OfflinePin,
                                        contentDescription = bTxt("متاحة دون إنترنت", "Offline"),
                                        tint = SacredEmerald,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                else -> {
                                    IconButton(onClick = { onDownloadSurah(reciter, surah, useMujawwad && reciter.hasMujawwad) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = bTxt("تحميل", "Download"),
                                            tint = RoyalGold
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = {
                                onSetDefaultReciter(reciter.id)
                                onPlaySurah(reciter, surah, useMujawwad && reciter.hasMujawwad)
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = bTxt("تشغيل", "Play"),
                                    tint = ChampagneGold
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
        return
    }

    val tabs = if (isArabic) {
        listOf("جميع القراء (15)", "المفضلة", "المجود", "التنزيلات (${downloads.size})")
    } else {
        listOf("All Reciters (15)", "Favorites", "Mujawwad", "Downloads (${downloads.size})")
    }

    val recitersList = remember(tabIndex, favoriteIds, query) {
        val q = query.trim().lowercase()
        RecitersCatalog.allReciters.filter { r ->
            val matchTab = when (tabIndex) {
                1 -> favoriteIds.contains(r.id)
                2 -> r.hasMujawwad
                else -> true
            }
            val matchQ = q.isEmpty() || r.nameAr.contains(q) || r.nameEn.lowercase().contains(q)
            matchTab && matchQ
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("مكتبة القراء", "Audio Reciters"),
            subtitle = bTxt("15 قارئاً من كبار قراء العالم الإسلامي", "15 Renowned Reciters • Murattal & Mujawwad")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.size) { index ->
                        val active = tabIndex == index
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                                .border(1.dp, goldBorderBrush(if (active) 1f else 0.45f), RoundedCornerShape(14.dp))
                                .clickable { tabIndex = index }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabs[index],
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) ObsidianBlack else ChampagneGold
                            )
                        }
                    }
                }
            }

            if (tabIndex == 3) {
                if (downloads.isEmpty()) {
                    item {
                        RoyalGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = bTxt("لا توجد تلاوات محمّلة بعد", "No downloaded recitations yet"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = bTxt("اختر قارئاً واضغط أيقونة التحميل للاستماع دون إنترنت", "Select a reciter and tap download for offline listening"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSandText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(downloads, key = { it.downloadKey }) { dl ->
                        val sizeMb = "%.1f MB".format(dl.fileSizeBytes / 1_048_576.0)
                        RoyalGoldCard(
                            onClick = {
                                onPlaySurah(
                                    RecitersCatalog.byId(dl.reciterId),
                                    QuranCatalog.byNumber(dl.surahNumber),
                                    dl.isMujawwad
                                )
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoyalGoldIconFrame(icon = Icons.Rounded.GraphicEq, contentDescription = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "سورة ${dl.surahNameAr}" else "Surah ${dl.surahNameEn}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = (if (isArabic) dl.reciterNameAr else dl.reciterNameEn) + " • $sizeMb",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmSandText
                                    )
                                }
                                IconButton(onClick = { onDeleteDownload(dl) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = bTxt("حذف", "Delete"), tint = Color(0xFFD05252))
                                }
                            }
                        }
                    }
                }
            } else {
                items(recitersList, key = { it.id }) { reciter ->
                    val isFav = favoriteIds.contains(reciter.id)
                    val isDefault = defaultReciterId == reciter.id
                    RoyalGoldCard(
                        onClick = {
                            useMujawwad = false
                            selectedReciter = reciter
                        },
                        elevated = isDefault,
                        modifier = Modifier.fillMaxWidth().testTag("reciter_card_${reciter.id}"),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalGoldIconFrame(
                                icon = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                filled = isDefault,
                                size = 48.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) reciter.nameAr else reciter.nameEn,
                                    fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                    fontSize = if (isArabic) 20.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = if (isArabic) "${reciter.countryAr} • ${reciter.styleAr}" else "${reciter.countryEn} • ${reciter.styleEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSandText
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(reciter.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = bTxt("إضافة للمفضلة", "Toggle Favorite"),
                                    tint = if (isFav) RoyalGold else WarmSandText
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
