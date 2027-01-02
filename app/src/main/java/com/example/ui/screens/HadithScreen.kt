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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.HadithCatalog
import com.example.data.model.HadithCollection
import com.example.ui.components.RoyalGoldCard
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
fun HadithScreen(
    favoriteIds: List<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isArabic = LocalAppLanguageIsArabic.current

    var query by remember { mutableStateOf("") }
    var tabIndex by remember { mutableIntStateOf(0) } // 0=All, 1=Bukhari, 2=Muslim, 3=Nawawi, 4=Favorites

    val tabs = if (isArabic) {
        listOf("الكل", "صحيح البخاري", "صحيح مسلم", "الأربعون النووية", "المفضلة")
    } else {
        listOf("All", "Bukhari", "Muslim", "Al-Nawawi", "Favorites")
    }

    val filtered = remember(query, tabIndex, favoriteIds) {
        val q = query.trim().lowercase()
        HadithCatalog.allHadiths.filter { h ->
            val matchTab = when (tabIndex) {
                1 -> h.collection == HadithCollection.BUKHARI
                2 -> h.collection == HadithCollection.MUSLIM
                3 -> h.collection == HadithCollection.NAWAWI
                4 -> favoriteIds.contains(h.id)
                else -> true
            }
            val matchQ = q.isEmpty() ||
                h.textAr.contains(q) ||
                h.textEn.lowercase().contains(q) ||
                h.narratorAr.contains(q) ||
                h.chapterAr.contains(q)
            matchTab && matchQ
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("الحديث الشريف", "Hadith Library"),
            subtitle = bTxt("أحاديث صحيحة من البخاري ومسلم والأربعين النووية", "Authentic Bukhari, Muslim & Nawawi"),
            onBack = onBack
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(bTxt("ابحث في الأحاديث والرواة...", "Search hadiths or narrators..."), color = WarmSandText.copy(alpha = 0.65f)) },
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

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs.size) { idx ->
                val active = tabIndex == idx
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                        .border(1.dp, goldBorderBrush(if (active) 1f else 0.45f), RoundedCornerShape(14.dp))
                        .clickable { tabIndex = idx }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tabs[idx], style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = if (active) ObsidianBlack else ChampagneGold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { h ->
                val isFav = favoriteIds.contains(h.id)
                RoyalGoldCard(contentPadding = PaddingValues(16.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "${h.collection.titleAr} • حديث ${h.numberLabel}" else "${h.collection.titleEn} • #${h.numberLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RoyalGold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SacredEmerald.copy(alpha = 0.18f))
                                    .border(0.8.dp, SacredEmerald.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isArabic) h.gradeAr else h.gradeEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SacredEmerald
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = h.textAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 34.sp,
                            color = ChampagneGold
                        )
                        if (!isArabic) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(h.textEn, style = MaterialTheme.typography.bodySmall, color = WarmSandText)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "الراوي: ${h.narratorAr}" else "Narrator: ${h.narratorEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSandText
                                )
                                Text(
                                    text = if (isArabic) h.chapterAr else h.chapterEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalGold.copy(alpha = 0.8f)
                                )
                            }
                            Row {
                                IconButton(onClick = { onToggleFavorite(h.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = bTxt("مفضلة", "Favorite"),
                                        tint = if (isFav) RoyalGold else WarmSandText
                                    )
                                }
                                IconButton(onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${h.textAr}\n[${h.collection.titleAr} - ${h.numberLabel}] (${h.gradeAr})\nSAUDI ISLAMIK")
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share Hadith"))
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = bTxt("مشاركة", "Share"), tint = WarmSandText)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
