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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.QuranCatalog
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.UserSettings
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalGoldIconFrame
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
fun QuranScreen(
    settings: UserSettings,
    bookmarks: List<QuranBookmarkEntity>,
    cachedSurahNumbers: List<Int>,
    onOpenSurah: (Int) -> Unit,
    onDeleteBookmark: (QuranBookmarkEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = settings.isArabic
    var query by remember { mutableStateOf("") }
    var filterIndex by remember { mutableIntStateOf(0) } // 0=All, 1=Makki, 2=Madani, 3=Offline, 4=Bookmarks

    val cachedSet = remember(cachedSurahNumbers) {
        (cachedSurahNumbers + QuranCatalog.bundledSurahs.keys).toSet()
    }
    val lastSurah = remember(settings.lastSurahNumber) { QuranCatalog.byNumber(settings.lastSurahNumber) }

    val filteredSurahs = remember(query, filterIndex, cachedSet) {
        val q = query.trim().lowercase()
        QuranCatalog.allSurahs.filter { s ->
            val matchesFilter = when (filterIndex) {
                1 -> s.isMakki
                2 -> !s.isMakki
                3 -> cachedSet.contains(s.number)
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                s.nameAr.contains(q) ||
                s.nameEn.lowercase().contains(q) ||
                s.englishTranslation.lowercase().contains(q) ||
                s.number.toString() == q
            matchesFilter && matchesQuery
        }
    }

    val filters = if (isArabic) {
        listOf("الكل (114)", "مكية", "مدنية", "متاحة دون إنترنت", "العلامات المرجعية")
    } else {
        listOf("All (114)", "Makki", "Madani", "Offline Ready", "Bookmarks")
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_quran_banner) else null

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("القرآن الكريم", "The Holy Quran"),
            subtitle = bTxt("المصحف الشريف كاملاً • الرسم العثماني والتفسير", "114 Surahs • Uthmani Script & Tafsir")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Luxury Quran Banner
            item {
                val shape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(shape)
                        .border(1.dp, goldBorderBrush(0.75f), shape)
                        .clickable { onOpenSurah(lastSurah.number) }
                ) {
                    AsyncImage(
                        model = R.drawable.img_quran_banner,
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
                                Brush.horizontalGradient(
                                    listOf(ObsidianBlack.copy(alpha = 0.88f), ObsidianBlack.copy(alpha = 0.35f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bTxt("آخر موضع قراءة", "Last Read Position"),
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGold
                            )
                            Text(
                                text = if (isArabic) "سورة ${lastSurah.nameAr}" else "Surah ${lastSurah.nameEn}",
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                            Text(
                                text = if (isArabic) "الآية ${settings.lastAyahNumber} • اضغط للاستئناف" else "Ayah ${settings.lastAyahNumber} • Tap to continue",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                        RoyalGoldIconFrame(
                            icon = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            filled = true,
                            size = 48.dp
                        )
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            bTxt("ابحث باسم السورة أو رقمها...", "Search surah name or number..."),
                            color = WarmSandText.copy(alpha = 0.65f)
                        )
                    },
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
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        focusedTextColor = ChampagneGold,
                        unfocusedTextColor = ChampagneGold
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("quran_search_input")
                )
            }

            // Filter Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters.size) { index ->
                        val selected = filterIndex == index
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) goldLinearBrush()
                                    else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack))
                                )
                                .border(1.dp, goldBorderBrush(if (selected) 1f else 0.45f), RoundedCornerShape(14.dp))
                                .clickable { filterIndex = index }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filters[index],
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) ObsidianBlack else ChampagneGold
                            )
                        }
                    }
                }
            }

            if (filterIndex == 4) {
                if (bookmarks.isEmpty()) {
                    item {
                        RoyalGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = bTxt("لا توجد علامات مرجعية محفوظة بعد", "No saved bookmarks yet"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = bTxt("اضغط على أي آية أثناء القراءة لحفظها هنا", "Tap any verse while reading to bookmark it"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSandText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(bookmarks, key = { it.id }) { bm ->
                        RoyalGoldCard(
                            onClick = { onOpenSurah(bm.surahNumber) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoyalGoldIconFrame(icon = Icons.Rounded.Bookmark, contentDescription = null, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "سورة ${bm.surahNameAr}" else "Surah ${bm.surahNameEn}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = if (isArabic) "الآية رقم ${bm.ayahNumber}" else "Ayah #${bm.ayahNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmSandText
                                    )
                                }
                                IconButton(onClick = { onDeleteBookmark(bm) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = bTxt("حذف العلامة", "Delete bookmark"),
                                        tint = Color(0xFFD05252)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isCached = cachedSet.contains(surah.number)
                    RoyalGoldCard(
                        onClick = { onOpenSurah(surah.number) },
                        modifier = Modifier.fillMaxWidth().testTag("surah_card_${surah.number}"),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Ornamental Surah Number Diamond
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RoyalGold.copy(alpha = 0.14f))
                                    .border(1.dp, goldBorderBrush(0.75f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${surah.number}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "سورة ${surah.nameAr}" else surah.nameEn,
                                    fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                    fontSize = if (isArabic) 21.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = if (isArabic) {
                                        "${if (surah.isMakki) "مكية" else "مدنية"} • ${surah.ayahCount} آية • الجزء ${surah.juzStart}"
                                    } else {
                                        "${surah.englishTranslation} • ${surah.ayahCount} Ayahs • Juz ${surah.juzStart}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSandText
                                )
                            }
                            if (isCached) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = bTxt("متاحة دون إنترنت", "Available offline"),
                                    tint = SacredEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            if (!isArabic) {
                                Text(
                                    text = surah.nameAr,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    color = RoyalGold
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}
