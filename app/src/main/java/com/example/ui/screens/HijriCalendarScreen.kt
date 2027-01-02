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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.HijriCalendarHelper
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.components.bTxt
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import java.util.Calendar

@Composable
fun HijriCalendarScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isArabic = LocalAppLanguageIsArabic.current
    var monthOffset by remember { mutableIntStateOf(0) }

    val baseCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val todayCal = remember { Calendar.getInstance() }
    val hijriHeader = remember(baseCal) { HijriCalendarHelper.toHijri(baseCal) }
    val gregHeader = remember(baseCal, isArabic) {
        val m = baseCal.get(Calendar.MONTH)
        val y = baseCal.get(Calendar.YEAR)
        if (isArabic) "${HijriCalendarHelper.gregorianMonthsAr[m]} $y م" else "${HijriCalendarHelper.gregorianMonthsEn[m]} $y"
    }

    val daysInMonth = baseCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = baseCal.get(Calendar.DAY_OF_WEEK) - 1 // Sun = 0

    val weekdays = if (isArabic) {
        listOf("أح", "إث", "ثل", "أر", "خم", "جم", "سب")
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("التقويم الهجري", "Hijri Calendar"),
            subtitle = bTxt("التاريخ الهجري والميلادي والمناسبات الإسلامية", "Dual Hijri-Gregorian & Islamic Events"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Month Switcher Header
            item {
                RoyalGoldCard(elevated = true) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { monthOffset -= 1 }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = bTxt("الشهر السابق", "Previous"), tint = ChampagneGold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${if (isArabic) hijriHeader.monthNameAr else hijriHeader.monthNameEn} ${hijriHeader.year} ${if (isArabic) "هـ" else "AH"}",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold
                                )
                                Text(gregHeader, style = MaterialTheme.typography.labelMedium, color = WarmSandText)
                            }
                            IconButton(onClick = { monthOffset += 1 }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = bTxt("الشهر التالي", "Next"), tint = ChampagneGold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Weekday labels
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEach { d ->
                                Text(
                                    text = d,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalGold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Calendar Grid
                        val totalCells = firstDayOfWeek + daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val cellIndex = r * 7 + c
                                    val dayNum = cellIndex - firstDayOfWeek + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val cellCal = (baseCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                                        val cellHijri = HijriCalendarHelper.toHijri(cellCal)
                                        val isToday = cellCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                                            cellCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
                                        val isFasting = HijriCalendarHelper.isSunnahFastingDay(cellCal, cellHijri) != null
                                        val event = HijriCalendarHelper.getEventForHijri(cellHijri.month, cellHijri.day)

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isToday -> RoyalGold
                                                        event != null -> RoyalGold.copy(alpha = 0.24f)
                                                        else -> ObsidianBlack.copy(alpha = 0.55f)
                                                    }
                                                )
                                                .border(
                                                    width = if (isToday) 1.5.dp else 0.5.dp,
                                                    color = if (event != null) ChampagneGold else RoyalGold.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "${cellHijri.day}",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isToday) ObsidianBlack else ChampagneGold
                                                )
                                                Text(
                                                    text = "$dayNum",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    color = if (isToday) ObsidianBlack.copy(alpha = 0.75f) else WarmSandText.copy(alpha = 0.75f)
                                                )
                                                if (isFasting && !isToday) {
                                                    Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(SacredEmerald))
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(0.95f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SacredEmerald))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = bTxt("أيام مستحبة للصيام (الاثنين والخميس والأيام البيض)", "Sunnah fasting days (Mon/Thu & White Days)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                    }
                }
            }

            item { RoyalSectionTitle(bTxt("المناسبات الإسلامية", "Islamic Occasions")) }
            items(HijriCalendarHelper.islamicEvents, key = { "${it.hijriMonth}_${it.hijriDay}" }) { ev ->
                val mName = if (isArabic) {
                    HijriCalendarHelper.hijriMonthsAr.getOrElse(ev.hijriMonth - 1) { "" }
                } else {
                    HijriCalendarHelper.hijriMonthsEn.getOrElse(ev.hijriMonth - 1) { "" }
                }
                RoyalGoldCard(
                    elevated = ev.isMajorEid,
                    borderAlpha = if (ev.isMajorEid) 0.9f else 0.45f,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (ev.isMajorEid) RoyalGold else RoyalGold.copy(alpha = 0.14f))
                                .border(1.dp, goldBorderBrush(0.6f), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${ev.hijriDay}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (ev.isMajorEid) ObsidianBlack else ChampagneGold
                                )
                                Text(
                                    text = mName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (ev.isMajorEid) ObsidianBlack else WarmSandText,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ev.isMajorEid) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = if (isArabic) ev.titleAr else ev.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                            }
                            Text(
                                text = if (isArabic) ev.descriptionAr else ev.descriptionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandText
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
