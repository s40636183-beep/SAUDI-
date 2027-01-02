package com.example.ui.screens

import android.content.Intent
import android.view.HapticFeedbackConstants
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AzkarCatalog
import com.example.data.model.AzkarCategory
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
fun AzkarScreen(
    favoriteIds: List<String>,
    vibrationEnabled: Boolean,
    onToggleFavorite: (String) -> Unit,
    onOpenTasbih: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isArabic = LocalAppLanguageIsArabic.current

    var selectedCategoryIdx by remember { mutableIntStateOf(0) } // 0..6 = AzkarCategory, 7 = Favorites
    val counts = remember { mutableStateMapOf<String, Int>() }

    val categories = AzkarCategory.entries
    val displayedItems = remember(selectedCategoryIdx, favoriteIds) {
        if (selectedCategoryIdx == categories.size) {
            AzkarCatalog.allAzkar.filter { favoriteIds.contains(it.id) }
        } else {
            AzkarCatalog.allAzkar.filter { it.category == categories[selectedCategoryIdx] }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("الأذكار والأدعية", "Azkar & Duas"),
            subtitle = bTxt("حصن المسلم اليومي مع عداد لكل ذكر", "Daily Fortress with Counter"),
            actions = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoyalGold.copy(alpha = 0.16f))
                        .border(1.dp, goldBorderBrush(0.55f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenTasbih)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(bTxt("السبحة", "Tasbih"), style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories.size + 1) { idx ->
                val selected = selectedCategoryIdx == idx
                val label = if (idx < categories.size) {
                    if (isArabic) categories[idx].titleAr else categories[idx].titleEn
                } else {
                    bTxt("المفضلة (${favoriteIds.size})", "Favorites (${favoriteIds.size})")
                }
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                        .border(1.dp, goldBorderBrush(if (selected) 1f else 0.45f), RoundedCornerShape(14.dp))
                        .clickable { selectedCategoryIdx = idx }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = if (selected) ObsidianBlack else ChampagneGold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayedItems.isEmpty()) {
                item {
                    RoyalGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = bTxt("لا توجد أذكار في المفضلة بعد", "No favorite azkar yet"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSandText
                        )
                    }
                }
            } else {
                items(displayedItems, key = { it.id }) { item ->
                    val current = counts[item.id] ?: 0
                    val done = current >= item.targetCount
                    val isFav = favoriteIds.contains(item.id)

                    RoyalGoldCard(
                        onClick = {
                            if (current < item.targetCount) {
                                counts[item.id] = current + 1
                                if (vibrationEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                }
                            }
                        },
                        borderAlpha = if (done) 0.9f else 0.5f,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.titleAr,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalGold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (done) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SacredEmerald, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.textAr,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 36.sp,
                                color = ChampagneGold
                            )
                            if (!isArabic) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.translationEn, style = MaterialTheme.typography.bodySmall, color = WarmSandText)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isArabic) item.sourceAr else item.sourceEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (current.toFloat() / item.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (done) SacredEmerald else RoyalGold,
                                trackColor = RoyalGold.copy(alpha = 0.16f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (done) SacredEmerald.copy(alpha = 0.22f) else RoyalGold.copy(alpha = 0.16f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (done) bTxt("مكتمل ✓ ($current/${item.targetCount})", "Done ✓ ($current/${item.targetCount})")
                                        else "$current / ${item.targetCount}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (done) SacredEmerald else ChampagneGold
                                    )
                                }
                                Row {
                                    IconButton(onClick = { counts[item.id] = 0 }) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = bTxt("إعادة", "Reset"), tint = WarmSandText)
                                    }
                                    IconButton(onClick = { onToggleFavorite(item.id) }) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = bTxt("مفضلة", "Favorite"),
                                            tint = if (isFav) RoyalGold else WarmSandText
                                        )
                                    }
                                    IconButton(onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${item.textAr}\n[${item.sourceAr}]\nSAUDI ISLAMIK")
                                        }
                                        context.startActivity(Intent.createChooser(send, "Share"))
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = bTxt("مشاركة", "Share"), tint = WarmSandText)
                                    }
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
