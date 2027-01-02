package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush

@Composable
fun MiniAudioPlayerBar(
    state: AudioPlaybackState,
    onTogglePlay: () -> Unit,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalAppLanguageIsArabic.current
    val royal = LocalRoyalColors.current

    AnimatedVisibility(
        visible = state.isActive,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        val progress = if (state.durationMs > 0) {
            (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(royal.cardElevated.copy(alpha = 0.98f), VelvetCharcoal.copy(alpha = 0.98f))
                    )
                )
                .border(1.dp, goldBorderBrush(0.75f), RoundedCornerShape(16.dp))
                .clickable(onClick = onExpand)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalGoldIconFrame(
                    icon = if (state.isOfflineFile) Icons.Rounded.OfflinePin else Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) state.titleAr else state.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.errorMessage ?: if (isArabic) state.subtitleAr else state.subtitleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.errorMessage != null) royal.danger else WarmSandText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (state.isBuffering) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = RoyalGold,
                            strokeWidth = 2.dp
                        )
                    }
                } else {
                    IconButton(onClick = onTogglePlay) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isArabic) "تشغيل أو إيقاف" else "Play or Pause",
                            tint = ChampagneGold
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق المشغل" else "Close Player",
                        tint = WarmSandText
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = RoyalGold,
                trackColor = RoyalGold.copy(alpha = 0.15f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullAudioPlayerSheet(
    state: AudioPlaybackState,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleRepeat: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val isArabic = LocalAppLanguageIsArabic.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VelvetCharcoal,
        contentColor = ChampagneGold
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SaudiIslamikEmblem(size = 120.dp)
            Spacer(modifier = Modifier.height(14.dp))
            if (state.isOfflineFile) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SacredEmerald.copy(alpha = 0.2f))
                        .border(1.dp, SacredEmerald.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = SacredEmerald, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "تشغيل دون إنترنت" else "Offline Playback",
                        style = MaterialTheme.typography.labelSmall,
                        color = SacredEmerald
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            Text(
                text = if (isArabic) state.titleAr else state.titleEn,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isArabic) state.subtitleAr else state.subtitleEn,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandText
            )
            Spacer(modifier = Modifier.height(20.dp))

            val maxMs = state.durationMs.coerceAtLeast(1)
            Slider(
                value = state.positionMs.coerceIn(0, maxMs).toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..maxMs.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = ChampagneGold,
                    activeTrackColor = RoyalGold,
                    inactiveTrackColor = RoyalGold.copy(alpha = 0.22f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatMs(state.positionMs), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
                Text(formatMs(state.durationMs), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speed button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(1.dp, goldBorderBrush(0.45f), CircleShape)
                        .clickable(onClick = onCycleSpeed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${state.speed}x",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGold
                    )
                }

                IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = if (isArabic) "السورة السابقة" else "Previous Surah",
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(goldLinearBrush())
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = ObsidianBlack,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isArabic) "تشغيل أو إيقاف" else "Play or Pause",
                            tint = ObsidianBlack,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = if (isArabic) "السورة التالية" else "Next Surah",
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(
                    onClick = onToggleRepeat,
                    modifier = Modifier
                        .size(48.dp)
                        .border(
                            1.dp,
                            if (state.repeatOne) RoyalGold else RoyalGold.copy(alpha = 0.35f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (state.repeatOne) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = if (isArabic) "تكرار السورة" else "Repeat Surah",
                        tint = if (state.repeatOne) ChampagneGold else WarmSandText
                    )
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
