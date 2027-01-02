package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PrayerLogEntity
import com.example.data.model.PrayerKey
import com.example.data.prayer.PrayerTimesCalculator
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.components.bTxt
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush
import java.util.Calendar

@Composable
fun PrayerTrackerScreen(
    todayKey: String,
    recentLogs: List<PrayerLogEntity>,
    onBack: () -> Unit,
    onTogglePrayer: (String, PrayerKey, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isArabic = LocalAppLanguageIsArabic.current
    var rangeTab by remember { mutableIntStateOf(0) } // 0=Daily, 1=Weekly, 2=Monthly

    val logsByDate = remember(recentLogs) {
        recentLogs.filter { it.completed }.groupBy { it.dateKey }.mapValues { (_, list) -> list.map { it.prayerId }.toSet() }
    }

    val last7Keys = remember(todayKey) {
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            PrayerTimesCalculator.todayDateKey(cal)
        }
    }
    val last30Keys = remember(todayKey) {
        (29 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            PrayerTimesCalculator.todayDateKey(cal)
        }
    }

    val todayCompleted = logsByDate[todayKey].orEmpty()
    val weekCompleted = last7Keys.sumOf { logsByDate[it]?.size ?: 0 }
    val monthCompleted = last30Keys.sumOf { logsByDate[it]?.size ?: 0 }

    val (ratio, completedNum, totalNum) = when (rangeTab) {
        0 -> Triple(todayCompleted.size / 5f, todayCompleted.size, 5)
        1 -> Triple(weekCompleted / 35f, weekCompleted, 35)
        else -> Triple(monthCompleted / 150f, monthCompleted, 150)
    }

    val animatedSweep by animateFloatAsState(
        targetValue = (ratio * 360f).coerceIn(0f, 360f),
        animationSpec = tween(700),
        label = "tracker_ring"
    )

    val streakDays = remember(logsByDate, last30Keys) {
        var streak = 0
        for (k in last30Keys.reversed()) {
            if ((logsByDate[k]?.size ?: 0) == 5) streak++
            else if (k != todayKey) break
        }
        streak
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("متتبع الصلاة", "Prayer Tracker"),
            subtitle = bTxt("لوحة المتابعة اليومية والأسبوعية والشهرية", "Daily, Weekly & Monthly Adherence"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tabs
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        bTxt("اليوم", "Daily"),
                        bTxt("أسبوعي", "Weekly"),
                        bTxt("شهري", "Monthly")
                    ).forEachIndexed { idx, label ->
                        val active = rangeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                                .border(1.dp, goldBorderBrush(if (active) 1f else 0.45f), RoundedCornerShape(14.dp))
                                .clickable { rangeTab = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) ObsidianBlack else ChampagneGold)
                        }
                    }
                }
            }

            // Golden Progress Ring
            item {
                RoyalGoldCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(modifier = Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                drawArc(
                                    color = RoyalGold.copy(alpha = 0.16f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = goldLinearBrush(),
                                    startAngle = -90f,
                                    sweepAngle = animatedSweep,
                                    useCenter = false,
                                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(ratio * 100).toInt()}%",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                                Text(
                                    text = "$completedNum / $totalNum",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSandText
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(30.dp))
                            Text(
                                text = "$streakDays",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                            Text(
                                text = bTxt("أيام التزام متتالية", "Full-Prayer Streak"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                    }
                }
            }

            // Today's 5 Prayers Checklist
            item { RoyalSectionTitle(bTxt("صلوات اليوم", "Today's Prayers")) }
            items(PrayerKey.obligatory, key = { it.id }) { prayer ->
                val done = todayCompleted.contains(prayer.id)
                RoyalGoldCard(
                    onClick = { onTogglePrayer(todayKey, prayer, !done) },
                    borderAlpha = if (done) 0.9f else 0.45f,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) SacredEmerald else RoyalGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (isArabic) prayer.nameAr else prayer.nameEn,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = if (done) bTxt("تمت الصلاة ✓", "Completed ✓") else bTxt("اضغط للتسجيل", "Tap to log"),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (done) SacredEmerald else WarmSandText
                        )
                    }
                }
            }

            // 30-Day Golden Heatmap
            item {
                RoyalSectionTitle(bTxt("سجل آخر 30 يوماً", "Last 30 Days Record"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        last30Keys.chunked(6).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { dayKey ->
                                    val count = logsByDate[dayKey]?.size ?: 0
                                    val alpha = when (count) {
                                        5 -> 0.95f
                                        4 -> 0.72f
                                        3 -> 0.52f
                                        2 -> 0.34f
                                        1 -> 0.2f
                                        else -> 0.08f
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(RoyalGold.copy(alpha = alpha))
                                            .border(
                                                width = if (dayKey == todayKey) 1.5.dp else 0.5.dp,
                                                color = if (dayKey == todayKey) ChampagneGold else RoyalGold.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$count/5",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (count >= 4) ObsidianBlack else ChampagneGold
                                        )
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
