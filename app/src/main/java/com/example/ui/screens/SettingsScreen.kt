package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.UserSettings
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.RoyalGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalOutlinedGoldButton
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.components.SaudiIslamikEmblem
import com.example.ui.components.bTxt
import com.example.ui.theme.BrightHaramGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldObsidian
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoseChampagne
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalThemeVariant
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: UserSettings,
    downloads: List<DownloadedAudioEntity>,
    backupMessage: String?,
    onBack: () -> Unit,
    onLanguageChange: (Boolean) -> Unit,
    onThemeChange: (RoyalThemeVariant) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onAnimatedBgChange: (Boolean) -> Unit,
    onTasbihVibrationChange: (Boolean) -> Unit,
    onAzkarReminderChange: (Boolean) -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenReciters: () -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: (String) -> Unit,
    onBackupSaved: () -> Unit,
    onClearBackupMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = settings.isArabic

    val totalDownloadMb = downloads.sumOf { it.fileSizeBytes } / 1_048_576.0

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackup()
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray(Charsets.UTF_8))
                }
                onBackupSaved()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) {
                onImportBackup(content)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("مركز الإعدادات", "Settings Center"),
            subtitle = bTxt("التخصيص، اللغة، التنزيلات والنسخ الاحتياطي", "Appearance, Language, Storage & Backup"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language
            item {
                RoyalSectionTitle(bTxt("اللغة / Language", "Language / اللغة"))
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(true to "العربية (RTL)", false to "English (LTR)").forEach { (ar, label) ->
                        val active = isArabic == ar
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) goldLinearBrush() else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, ObsidianBlack)))
                                .border(1.dp, goldBorderBrush(if (active) 1f else 0.45f), RoundedCornerShape(14.dp))
                                .clickable { onLanguageChange(ar) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (active) ObsidianBlack else ChampagneGold)
                        }
                    }
                }
            }

            // Royal Theme Variants
            item {
                RoyalSectionTitle(bTxt("مظهر التطبيق الملكي", "Royal Theme Variant"))
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(RoyalThemeVariant.ROYAL_BLACK_GOLD, ObsidianBlack to RoyalGold, bTxt("أسود ملكي وذهبي (الافتراضي)", "Royal Black & Gold")),
                        Triple(RoyalThemeVariant.MIDNIGHT_CHAMPAGNE, MidnightBlack to RoseChampagne, bTxt("ليل الكعبة وذهبي شامبانيا", "Midnight Champagne Gold")),
                        Triple(RoyalThemeVariant.HARAM_EMERALD_GOLD, EmeraldObsidian to BrightHaramGold, bTxt("زمرد الحرم والذهبي اللامع", "Haram Emerald & Gold"))
                    ).forEach { (variant, colors, title) ->
                        val selected = settings.themeVariant == variant
                        RoyalGoldCard(
                            onClick = { onThemeChange(variant) },
                            elevated = selected,
                            borderAlpha = if (selected) 1f else 0.4f,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colors.first)
                                        .border(3.dp, colors.second, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold, modifier = Modifier.weight(1f))
                                if (selected) {
                                    Text(bTxt("مفعّل", "Active"), style = MaterialTheme.typography.labelSmall, color = SacredEmerald)
                                }
                            }
                        }
                    }
                }
            }

            // Display & Motion
            item {
                RoyalSectionTitle(bTxt("العرض والخطوط", "Display & Typography"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = bTxt("حجم الخط العام: ${(settings.fontScale * 100).toInt()}%", "Global Font Scale: ${(settings.fontScale * 100).toInt()}%"),
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                        Slider(
                            value = settings.fontScale,
                            onValueChange = onFontScaleChange,
                            valueRange = 0.85f..1.25f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = RoyalGold)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bTxt("الخلفيات الليلية المتحركة", "Animated Night Sky Background"), style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                Text(bTxt("نجوم ذهبية متلألئة (أوقفها لتوفير البطارية)", "Twinkling gold dust (disable for battery saver)"), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
                            }
                            Switch(
                                checked = settings.animatedBackground,
                                onCheckedChange = onAnimatedBgChange,
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                            )
                        }
                    }
                }
            }

            // Notifications & Haptics
            item {
                RoyalSectionTitle(bTxt("التنبيهات والتفاعل", "Alerts & Feedback"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(bTxt("اهتزاز السبحة والأذكار", "Tasbih & Azkar Haptics"), style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                            Switch(
                                checked = settings.tasbihVibrationEnabled,
                                onCheckedChange = onTasbihVibrationChange,
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(bTxt("تذكير الأذكار اليومية", "Daily Azkar Reminders"), style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                            Switch(
                                checked = settings.azkarDailyReminderEnabled,
                                onCheckedChange = onAzkarReminderChange,
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                            )
                        }
                        RoyalOutlinedGoldButton(
                            text = bTxt("إدارة الأذان وطريقة حساب المواقيت والموقع", "Manage Adhan, Calculation & Location"),
                            icon = Icons.Rounded.NotificationsActive,
                            onClick = onOpenPrayerTimes,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Offline Content Manager
            item {
                RoyalSectionTitle(bTxt("المحتوى المحمّل دون إنترنت", "Offline Content Storage"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard(onClick = onOpenReciters) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bTxt("التلاوات المحمّلة: ${downloads.size} سورة", "Downloaded Surahs: ${downloads.size}"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                            Text(
                                text = bTxt("المساحة المستخدمة: ${"%.1f".format(totalDownloadMb)} ميجابايت", "Storage used: ${"%.1f".format(totalDownloadMb)} MB"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                        androidx.compose.material3.Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = RoyalGold)
                    }
                }
            }

            // Backup & Restore
            item {
                RoyalSectionTitle(bTxt("النسخ الاحتياطي والاستعادة", "Backup & Restore"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = bTxt("احفظ تقدمك في الصلاة والسبحة والعلامات المرجعية والإعدادات كملف محلي واستعده في أي وقت.", "Export your prayer tracker, tasbih, bookmarks & settings to a local JSON file."),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandText
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RoyalGoldButton(
                                text = bTxt("تصدير نسخة", "Export"),
                                icon = Icons.Rounded.Backup,
                                onClick = { exportLauncher.launch("saudi_islamik_backup.json") },
                                modifier = Modifier.weight(1f)
                            )
                            RoyalOutlinedGoldButton(
                                text = bTxt("استعادة", "Restore"),
                                icon = Icons.Rounded.Restore,
                                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (backupMessage != null) {
                            Text(
                                text = backupMessage,
                                style = MaterialTheme.typography.labelMedium,
                                color = SacredEmerald,
                                modifier = Modifier.clickable { onClearBackupMessage() }
                            )
                        }
                    }
                }
            }

            // Creator Attribution
            item {
                RoyalGoldCard(elevated = true) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        SaudiIslamikEmblem(size = 56.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("SAUDI ISLAMIK • سعودي إسلامك", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                        GoldOrnamentDivider(modifier = Modifier.fillMaxWidth(0.55f))
                        Text(bTxt("تصميم وتطوير: حامد السعودي", "Designed & Developed by Hamed Al Saudi"), style = MaterialTheme.typography.bodySmall, color = RoyalGold)
                        Text(bTxt("الإصدار 1.0 • رفيق المسلم في كل يوم", "Version 1.0 • Muslim's Daily Companion"), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
                    }
                }
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}
