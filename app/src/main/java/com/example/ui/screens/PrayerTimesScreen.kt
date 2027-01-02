package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.content.RecitersCatalog
import com.example.data.local.UserSettings
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.MuezzinVoice
import com.example.data.model.PrayerKey
import com.example.data.model.PrayerTimeEntry
import com.example.data.prayer.PrayerTimesCalculator
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.components.RoyalGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalOutlinedGoldButton
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.components.bTxt
import com.example.ui.components.formatCountdownArabicOrEn
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmSandText
import com.example.ui.theme.goldBorderBrush
import com.google.android.gms.location.LocationServices
import java.util.Locale

@SuppressLint("MissingPermission")
@Composable
fun PrayerTimesScreen(
    settings: UserSettings,
    prayerTimes: List<PrayerTimeEntry>,
    nowMillis: Long,
    onBack: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onGpsLocation: (String, String, Double, Double) -> Unit,
    onMethodChange: (CalculationMethod) -> Unit,
    onHanafiToggle: (Boolean) -> Unit,
    onOffsetChange: (PrayerKey, Int) -> Unit,
    onMuezzinChange: (MuezzinVoice) -> Unit,
    onPreviewMuezzin: (MuezzinVoice) -> Unit,
    onAdhanNotifToggle: (Boolean) -> Unit,
    onPrayerNotifToggle: (PrayerKey, Boolean) -> Unit,
    onPreReminderChange: (Int) -> Unit,
    onAdhanVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isArabic = settings.isArabic
    val (nextPrayer, remainingSec) = remember(prayerTimes, nowMillis) {
        PrayerTimesCalculator.getNextPrayer(prayerTimes, nowMillis)
    }

    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf<String?>(null) }

    val fetchGps: () -> Unit = {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                var cityAr = "موقعي الحالي"
                var cityEn = "Current Location"
                try {
                    @Suppress("DEPRECATION")
                    val list = Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)
                    val first = list?.firstOrNull()
                    if (first != null) {
                        cityAr = first.locality ?: first.adminArea ?: cityAr
                        cityEn = first.locality ?: first.adminArea ?: cityEn
                    }
                } catch (_: Exception) {
                }
                onGpsLocation(cityAr, cityEn, loc.latitude, loc.longitude)
                locationStatus = if (isArabic) "تم تحديث الموقع بنجاح" else "Location updated successfully"
            } else {
                locationStatus = if (isArabic) "تعذر تحديد الموقع، اختر مدينتك يدوياً" else "GPS unavailable; please select city manually"
            }
        }.addOnFailureListener {
            locationStatus = if (isArabic) "تعذر تحديد الموقع، اختر مدينتك يدوياً" else "GPS error; please pick city manually"
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            fetchGps()
        } else {
            locationStatus = if (isArabic) "لم يتم منح إذن الموقع، يمكنك اختيار المدينة يدوياً" else "Location denied; choose a city manually"
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onAdhanNotifToggle(true)
            PrayerNotificationScheduler.sendTestNotification(
                context,
                isArabic,
                if (isArabic) settings.muezzinVoice.nameAr else settings.muezzinVoice.nameEn
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        RoyalScreenHeader(
            title = bTxt("مواقيت الصلاة والأذان", "Prayer Times & Adhan"),
            subtitle = if (isArabic) settings.cityNameAr else settings.cityNameEn,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Countdown Hero
            item {
                RoyalGoldCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(bTxt("الصلاة القادمة", "Next Prayer"), style = MaterialTheme.typography.labelMedium, color = WarmSandText)
                        Text(
                            text = if (isArabic) nextPrayer.key.nameAr else nextPrayer.key.nameEn,
                            fontFamily = AmiriFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                        Text(
                            text = formatCountdownArabicOrEn(remainingSec),
                            style = MaterialTheme.typography.displayMedium,
                            color = RoyalGold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RoyalOutlinedGoldButton(
                                text = bTxt("تحديد GPS", "Auto GPS"),
                                icon = Icons.Rounded.MyLocation,
                                onClick = {
                                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (fine || coarse) fetchGps()
                                    else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            RoyalOutlinedGoldButton(
                                text = bTxt("اختر المدينة", "Pick City"),
                                icon = Icons.Rounded.LocationOn,
                                onClick = { showCityDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (locationStatus != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(locationStatus!!, style = MaterialTheme.typography.labelSmall, color = RoyalGold)
                        }
                    }
                }
            }

            // Daily Prayer Schedule with Manual Offset & Per-Prayer Alert Toggle
            item { RoyalSectionTitle(bTxt("جدول الصلوات والضبط اليدوي", "Daily Schedule & Manual Adjustment")) }
            items(prayerTimes, key = { it.key.id }) { entry ->
                val isNext = entry.key == nextPrayer.key
                val offset = settings.manualOffsets[entry.key] ?: 0
                val notifOn = settings.prayerNotificationMap[entry.key] ?: true

                RoyalGoldCard(
                    elevated = isNext,
                    borderAlpha = if (isNext) 0.95f else 0.45f,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) entry.key.nameAr else entry.key.nameEn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                                if (offset != 0) {
                                    Text(
                                        text = bTxt("ضبط يدوي: ${if (offset > 0) "+$offset" else "$offset"} دقيقة", "Offset: ${if (offset > 0) "+$offset" else "$offset"} min"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalGold
                                    )
                                }
                            }
                            Text(
                                text = entry.formatted(isArabic),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                            if (entry.key.isTrackable) {
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(onClick = { onPrayerNotifToggle(entry.key, !notifOn) }) {
                                    Icon(
                                        imageVector = if (notifOn) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                        contentDescription = bTxt("تنبيه الصلاة", "Prayer Alert"),
                                        tint = if (notifOn) RoyalGold else WarmSandText.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                        // Manual adjustment stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = bTxt("تعديل الدقائق", "Adjust Minutes"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onOffsetChange(entry.key, offset - 1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "-1", tint = RoyalGold)
                                }
                                Text(
                                    text = if (offset >= 0) "+$offset" else "$offset",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold
                                )
                                IconButton(onClick = { onOffsetChange(entry.key, offset + 1) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "+1", tint = RoyalGold)
                                }
                            }
                        }
                    }
                }
            }

            // Calculation Method
            item {
                RoyalSectionTitle(bTxt("طريقة الحساب", "Calculation Method"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard(onClick = { showMethodDialog = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) settings.calculationMethod.nameAr else settings.calculationMethod.nameEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                            Text(
                                text = bTxt("اضغط لتغيير طريقة الحساب الفلكي", "Tap to switch calculation authority"),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(bTxt("حساب العصر (المذهب الحنفي)", "Hanafi Asr Method"), color = ChampagneGold, style = MaterialTheme.typography.titleSmall)
                        Switch(
                            checked = settings.hanafiAsr,
                            onCheckedChange = onHanafiToggle,
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                        )
                    }
                }
            }

            // Adhan & Muezzin Voices
            item {
                RoyalSectionTitle(bTxt("الأذان وصوت المؤذن", "Adhan & Muezzin Voice"))
                Spacer(modifier = Modifier.height(8.dp))
                RoyalGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(bTxt("تفعيل إشعارات الأذان", "Enable Adhan Alerts"), color = ChampagneGold, style = MaterialTheme.typography.titleSmall)
                            Switch(
                                checked = settings.adhanNotificationsEnabled,
                                onCheckedChange = onAdhanNotifToggle,
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                            )
                        }
                        Text(
                            text = bTxt("تنبيه قبل الصلاة: ${settings.prePrayerReminderMinutes} دقيقة", "Pre-prayer alert: ${settings.prePrayerReminderMinutes} min before"),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmSandText
                        )
                        Slider(
                            value = settings.prePrayerReminderMinutes.toFloat(),
                            onValueChange = { onPreReminderChange(it.toInt()) },
                            valueRange = 0f..30f,
                            steps = 5,
                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = RoyalGold)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(bTxt("مستوى صوت الأذان: ${(settings.adhanVolume * 100).toInt()}%", "Adhan Volume: ${(settings.adhanVolume * 100).toInt()}%"), style = MaterialTheme.typography.labelMedium, color = WarmSandText)
                        }
                        Slider(
                            value = settings.adhanVolume,
                            onValueChange = onAdhanVolumeChange,
                            valueRange = 0.1f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = RoyalGold)
                        )
                        RoyalGoldButton(
                            text = bTxt("إرسال إشعار اختبار للأذان", "Test Adhan Notification"),
                            icon = Icons.Rounded.NotificationsActive,
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    PrayerNotificationScheduler.sendTestNotification(
                                        context,
                                        isArabic,
                                        if (isArabic) settings.muezzinVoice.nameAr else settings.muezzinVoice.nameEn
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            items(MuezzinVoice.entries, key = { it.id }) { voice ->
                val selected = settings.muezzinVoice == voice
                RoyalGoldCard(
                    onClick = { onMuezzinChange(voice) },
                    elevated = selected,
                    borderAlpha = if (selected) 1f else 0.45f,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (selected) RoyalGold else RoyalGold.copy(alpha = 0.2f))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) voice.nameAr else voice.nameEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                            Text(
                                text = if (isArabic) voice.originAr else voice.originEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandText
                            )
                        }
                        IconButton(onClick = { onPreviewMuezzin(voice) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = bTxt("معاينة الأذان", "Preview Adhan"), tint = RoyalGold)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            containerColor = VelvetCharcoal,
            title = { Text(bTxt("اختر المدينة", "Select City"), color = ChampagneGold) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RecitersCatalog.cityPresets, key = { it.id }) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(0.8.dp, goldBorderBrush(0.4f), RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectCity(city)
                                    showCityDialog = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isArabic) city.nameAr else city.nameEn, color = ChampagneGold, style = MaterialTheme.typography.titleSmall)
                            Text(if (isArabic) city.countryAr else city.countryEn, color = WarmSandText, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text(bTxt("إغلاق", "Close"), color = RoyalGold)
                }
            }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            containerColor = VelvetCharcoal,
            title = { Text(bTxt("طريقة حساب المواقيت", "Calculation Method"), color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalculationMethod.entries.forEach { method ->
                        val active = settings.calculationMethod == method
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) RoyalGold.copy(alpha = 0.2f) else ObsidianBlack.copy(alpha = 0.4f))
                                .border(1.dp, goldBorderBrush(if (active) 0.9f else 0.35f), RoundedCornerShape(12.dp))
                                .clickable {
                                    onMethodChange(method)
                                    showMethodDialog = false
                                }
                                .padding(12.dp)
                        ) {
                            Text(if (isArabic) method.nameAr else method.nameEn, color = ChampagneGold, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) {
                    Text(bTxt("إغلاق", "Close"), color = RoyalGold)
                }
            }
        )
    }
}
