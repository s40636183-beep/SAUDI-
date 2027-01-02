package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TasbihItemEntity
import com.example.ui.components.RoyalGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.bTxt
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush

@Composable
fun TasbihScreen(
    items: List<TasbihItemEntity>,
    vibrationEnabled: Boolean,
    onBack: () -> Unit,
    onIncrement: (TasbihItemEntity) -> Unit,
    onResetCurrent: (TasbihItemEntity) -> Unit,
    onUpdateGoal: (TasbihItemEntity, Int) -> Unit,
    onAddCustom: (String, Int) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isArabic = LocalAppLanguageIsArabic.current
    val view = LocalView.current

    var selectedId by remember { mutableStateOf("subhanallah") }
    val activeItem = items.firstOrNull { it.id == selectedId } ?: items.firstOrNull()

    var showAddDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var customText by remember { mutableStateOf("") }
    var customGoal by remember { mutableStateOf("33") }
    var pulse by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pulse) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        finishedListener = { pulse = false },
        label = "tasbih_pulse"
    )

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("السبحة الإلكترونية", "Electronic Tasbih"),
            subtitle = bTxt("اذكر الله كثيراً • حفظ تلقائي للتسبيحات", "Auto-saved Dhikr Counter"),
            onBack = onBack,
            actions = {
                IconButton(onClick = { onToggleVibration(!vibrationEnabled) }) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = bTxt("تفعيل الاهتزاز", "Toggle Vibration"),
                        tint = if (vibrationEnabled) ChampagneGold else WarmSandText.copy(alpha = 0.4f)
                    )
                }
                IconButton(onClick = {
                    customText = ""
                    customGoal = "33"
                    showAddDialog = true
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = bTxt("إضافة ذكر خاص", "Add Custom Dhikr"), tint = RoyalGold)
                }
            }
        )

        if (activeItem == null) return@Column

        // Presets Carousel
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items, key = { it.id }) { item ->
                val selected = item.id == activeItem.id
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                        .border(1.dp, goldBorderBrush(if (selected) 1f else 0.45f), RoundedCornerShape(14.dp))
                        .clickable { selectedId = item.id }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) item.labelAr else item.labelEn,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) ObsidianBlack else ChampagneGold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Active Dhikr Text Card
            RoyalGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) activeItem.labelAr else activeItem.labelEn,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bTxt("الإجمالي التراكمي: ${activeItem.totalCount}", "All-time Total: ${activeItem.totalCount}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSandText
                    )
                    if (activeItem.isCustom) {
                        TextButton(onClick = { onDeleteCustom(activeItem.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(bTxt("حذف الذكر الخاص", "Delete Custom Dhikr"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Giant Golden Interactive Counter Ring
            val progress = (activeItem.currentCount.toFloat() / activeItem.dailyGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val goalReached = activeItem.currentCount >= activeItem.dailyGoal
            val sweep by animateFloatAsState(targetValue = progress * 360f, label = "tasbih_ring")

            Box(
                modifier = Modifier
                    .size(230.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                (if (goalReached) SacredEmerald else RoyalGold).copy(alpha = 0.24f),
                                ObsidianBlack
                            )
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = ChampagneGold.copy(alpha = 0.45f)),
                        onClick = {
                            pulse = true
                            if (vibrationEnabled) {
                                view.performHapticFeedback(
                                    if (activeItem.currentCount + 1 == activeItem.dailyGoal) {
                                        HapticFeedbackConstants.LONG_PRESS
                                    } else {
                                        HapticFeedbackConstants.VIRTUAL_KEY
                                    }
                                )
                            }
                            onIncrement(activeItem)
                        }
                    )
                    .testTag("tasbih_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    drawArc(
                        color = RoyalGold.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (goalReached) SacredEmerald else ChampagneGold,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${activeItem.currentCount}",
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Text(
                        text = "/ ${activeItem.dailyGoal}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (goalReached) SacredEmerald else RoyalGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (goalReached) bTxt("تم تحقيق الهدف ✓", "Goal Completed ✓") else bTxt("اضغط للتسبيح", "Tap to count"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (goalReached) SacredEmerald else WarmSandText
                    )
                }
            }

            // Bottom Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoyalGoldButton(
                    text = bTxt("تصفير العداد", "Reset"),
                    icon = Icons.Rounded.Refresh,
                    onClick = { onResetCurrent(activeItem) },
                    modifier = Modifier.weight(1f)
                )
                RoyalGoldButton(
                    text = bTxt("الهدف: ${activeItem.dailyGoal}", "Goal: ${activeItem.dailyGoal}"),
                    icon = Icons.Rounded.Flag,
                    onClick = {
                        customGoal = activeItem.dailyGoal.toString()
                        showGoalDialog = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = VelvetCharcoal,
            title = { Text(bTxt("إضافة ذكر خاص", "Add Custom Dhikr"), color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { customText = it },
                        label = { Text(bTxt("نص الذكر", "Dhikr text")) },
                        singleLine = false,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedTextColor = ChampagneGold, unfocusedTextColor = ChampagneGold)
                    )
                    OutlinedTextField(
                        value = customGoal,
                        onValueChange = { customGoal = it.filter { ch -> ch.isDigit() } },
                        label = { Text(bTxt("الهدف اليومي", "Daily Goal")) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedTextColor = ChampagneGold, unfocusedTextColor = ChampagneGold)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (customText.isNotBlank()) {
                        onAddCustom(customText, customGoal.toIntOrNull() ?: 33)
                        showAddDialog = false
                    }
                }) { Text(bTxt("حفظ", "Save"), color = RoyalGold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(bTxt("إلغاء", "Cancel"), color = WarmSandText) }
            }
        )
    }

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = VelvetCharcoal,
            title = { Text(bTxt("تحديد الهدف اليومي", "Set Daily Goal"), color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 99, 100, 1000).forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(RoyalGold.copy(alpha = 0.16f))
                                    .clickable { customGoal = preset.toString() }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("$preset", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customGoal,
                        onValueChange = { customGoal = it.filter { ch -> ch.isDigit() } },
                        label = { Text(bTxt("عدد مخصص", "Custom count")) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedTextColor = ChampagneGold, unfocusedTextColor = ChampagneGold)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    activeItem?.let { onUpdateGoal(it, customGoal.toIntOrNull() ?: 33) }
                    showGoalDialog = false
                }) { Text(bTxt("تحديث", "Update"), color = RoyalGold) }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text(bTxt("إلغاء", "Cancel"), color = WarmSandText) }
            }
        )
    }
}
