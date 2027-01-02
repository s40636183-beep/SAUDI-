package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalGoldIconFrame
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.SaudiIslamikEmblem
import com.example.ui.components.bTxt
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WarmSandText

private data class MoreMenuItem(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun MoreScreen(
    onOpenPrayerTimes: () -> Unit,
    onOpenPrayerTracker: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenHadith: () -> Unit,
    onOpenProphets: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppLanguageIsArabic.current
    val items = listOf(
        MoreMenuItem("مواقيت الصلاة والأذان", "Prayer Times & Adhan", "الجدول اليومي، اختيار المؤذن والضبط اليدوي", "Daily schedule, muezzin & adjustments", Icons.Rounded.NotificationsActive, onOpenPrayerTimes),
        MoreMenuItem("متتبع الصلاة", "Prayer Tracker", "إحصائيات يومية وأسبوعية وشهرية", "Daily, weekly & monthly stats", Icons.Rounded.CheckCircle, onOpenPrayerTracker),
        MoreMenuItem("اتجاه القبلة", "Qibla Compass", "بوصلة إسلامية دقيقة باتجاه الكعبة", "Precision live Kaaba compass", Icons.Rounded.Explore, onOpenQibla),
        MoreMenuItem("السبحة الإلكترونية", "Electronic Tasbih", "عداد ذكي مع أهداف يومية وأذكار مخصصة", "Smart dhikr counter & daily goals", Icons.Rounded.RadioButtonChecked, onOpenTasbih),
        MoreMenuItem("الحديث الشريف", "Hadith Library", "صحيح البخاري ومسلم والأربعون النووية", "Bukhari, Muslim & Al-Nawawi", Icons.Rounded.FormatQuote, onOpenHadith),
        MoreMenuItem("قصص الأنبياء", "Stories of the Prophets", "25 نبياً ورسولاً بالترتيب الزمني", "25 chronological prophet stories", Icons.Rounded.HistoryEdu, onOpenProphets),
        MoreMenuItem("التقويم الهجري", "Hijri Calendar", "المناسبات الإسلامية وأيام الصيام المستحبة", "Islamic events & Sunnah fasting days", Icons.Rounded.CalendarMonth, onOpenCalendar),
        MoreMenuItem("مركز الإعدادات", "Settings Center", "اللغة، الثيم، الخطوط، التنزيلات والنسخ الاحتياطي", "Language, themes, downloads & backup", Icons.Rounded.Settings, onOpenSettings)
    )

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("المزيد", "More"),
            subtitle = bTxt("جميع أقسام وأدوات سعودي إسلامك", "All Saudi Islamik Tools & Libraries")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items) { item ->
                RoyalGoldCard(onClick = item.onClick, contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RoyalGoldIconFrame(icon = item.icon, contentDescription = null, size = 46.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) item.titleAr else item.titleEn,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                            Text(
                                text = if (isArabic) item.subtitleAr else item.subtitleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard(elevated = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SaudiIslamikEmblem(size = 64.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("SAUDI ISLAMIK • سعودي إسلامك", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                        GoldOrnamentDivider(modifier = Modifier.fillMaxWidth(0.6f))
                        Text(
                            text = bTxt("تصميم وتطوير: حامد السعودي", "Designed & Developed by Hamed Al Saudi"),
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = bTxt("رفيق المسلم في كل يوم", "A Muslim's Daily Companion"),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}
