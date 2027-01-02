package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.ProphetsCatalog
import com.example.data.model.ProphetStory
import com.example.ui.components.GoldOrnamentDivider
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

@Composable
fun ProphetsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppLanguageIsArabic.current
    var selectedProphet by remember { mutableStateOf<ProphetStory?>(null) }

    if (selectedProphet != null) {
        BackHandler { selectedProphet = null }
        val p = selectedProphet!!
        Column(modifier = modifier.fillMaxSize()) {
            RoyalScreenHeader(
                title = if (isArabic) p.nameAr else p.nameEn,
                subtitle = if (isArabic) p.titleAr else p.titleEn,
                onBack = { selectedProphet = null }
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RoyalGoldCard(elevated = true) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = bTxt("المرجع القرآني: ${p.quranRef}", "Quranic Ref: ${p.quranRef}"),
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalGold
                            )
                        }
                        GoldOrnamentDivider()
                        Text(
                            text = if (isArabic) p.fullStoryAr else p.fullStoryEn,
                            fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                            fontSize = if (isArabic) 21.sp else 16.sp,
                            lineHeight = if (isArabic) 36.sp else 26.sp,
                            color = ChampagneGold
                        )
                    }
                }

                RoyalGoldCard(borderAlpha = 0.85f) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SacredEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = bTxt("العبرة والدرس المستفاد", "Key Spiritual Lesson"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SacredEmerald
                            )
                        }
                        Text(
                            text = if (isArabic) p.lessonAr else p.lessonEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSandText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
        return
    }

    BackHandler(onBack = onBack)
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_prophets_banner) else null

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("قصص الأنبياء", "Stories of the Prophets"),
            subtitle = bTxt("25 نبياً ورسولاً بالترتيب الزمني", "25 Prophets in Chronological Order"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                val shape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(shape)
                        .border(1.dp, goldBorderBrush(0.75f), shape)
                ) {
                    AsyncImage(
                        model = R.drawable.img_prophets_banner,
                        contentDescription = null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(ObsidianBlack.copy(alpha = 0.25f), ObsidianBlack.copy(alpha = 0.85f))))
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    ) {
                        Text(
                            text = bTxt("نَحْنُ نَقُصُّ عَلَيْكَ أَحْسَنَ الْقَصَصِ", "We relate to you the best of stories"),
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                        Text(
                            text = bTxt("من آدم عليه السلام إلى خاتم الأنبياء محمد ﷺ", "From Prophet Adam (AS) to Prophet Muhammad ﷺ"),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandText
                        )
                    }
                }
            }

            items(ProphetsCatalog.allProphets, key = { it.id }) { prophet ->
                RoyalGoldCard(
                    onClick = { selectedProphet = prophet },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RoyalGold.copy(alpha = 0.16f))
                                .border(1.dp, goldBorderBrush(0.7f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${prophet.orderNumber}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) prophet.nameAr else prophet.nameEn,
                                fontFamily = if (isArabic) AmiriFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                fontSize = if (isArabic) 21.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                            Text(
                                text = if (isArabic) prophet.summaryAr else prophet.summaryEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandText,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
