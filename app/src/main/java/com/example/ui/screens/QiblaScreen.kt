package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.HapticFeedbackConstants
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.data.prayer.PrayerTimesCalculator
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalOutlinedGoldButton
import com.example.ui.components.RoyalScreenHeader
import com.example.ui.components.bTxt
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmSandText
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val view = LocalView.current
    val isArabic = settings.isArabic

    val qiblaBearing = remember(settings.latitude, settings.longitude) {
        PrayerTimesCalculator.calculateQiblaBearing(settings.latitude, settings.longitude).toFloat()
    }
    val distanceKm = remember(settings.latitude, settings.longitude) {
        PrayerTimesCalculator.calculateDistanceToKaabaKm(settings.latitude, settings.longitude).toInt()
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    var showCalibrationDialog by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
            hasSensor = false
            return@DisposableEffect onDispose { }
        }

        val rMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)

        fun applyRemappedAzimuth() {
            val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rMatrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            deviceAzimuth = deg
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rMatrix, event.values)
                    applyRemappedAzimuth()
                } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    if (SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)) {
                        applyRemappedAzimuth()
                    }
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    if (SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)) {
                        applyRemappedAzimuth()
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sm.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose { sm.unregisterListener(listener) }
    }

    val diff = remember(qiblaBearing, deviceAzimuth) {
        val raw = ((qiblaBearing - deviceAzimuth) % 360f + 540f) % 360f - 180f
        raw
    }
    val isAligned = abs(diff) <= 3.5f

    LaunchedEffect(isAligned) {
        if (isAligned) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    val animatedCompassRot by animateFloatAsState(
        targetValue = -deviceAzimuth,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 90f),
        label = "compass_rot"
    )

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoyalScreenHeader(
            title = bTxt("اتجاه القبلة", "Qibla Compass"),
            subtitle = if (isArabic) "${settings.cityNameAr} • $distanceKm كم إلى الكعبة" else "${settings.cityNameEn} • $distanceKm km to Kaaba",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCalibrationDialog = true }) {
                    Icon(Icons.Rounded.Info, contentDescription = bTxt("معايرة البوصلة", "Calibration"), tint = RoyalGold)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Alignment Status Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isAligned) SacredEmerald.copy(alpha = 0.25f) else RoyalGold.copy(alpha = 0.14f))
                .border(1.dp, if (isAligned) SacredEmerald else RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(50))
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            if (isAligned) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SacredEmerald, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = when {
                    !hasSensor -> bTxt("زاوية القبلة: ${qiblaBearing.toInt()}° من الشمال", "Qibla Bearing: ${qiblaBearing.toInt()}° from North")
                    isAligned -> bTxt("أنت الآن باتجاه القبلة المشرفة ✓", "Aligned with the Kaaba ✓")
                    diff > 0 -> bTxt("استدر لليمين ${abs(diff).toInt()}°", "Turn right ${abs(diff).toInt()}°")
                    else -> bTxt("استدر لليسار ${abs(diff).toInt()}°", "Turn left ${abs(diff).toInt()}°")
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isAligned) SacredEmerald else ChampagneGold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Luxury Gold Canvas Compass
        Box(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Outer golden aura
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            (if (isAligned) SacredEmerald else RoyalGold).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = r
                    ),
                    radius = r
                )

                // Dark obsidian dial plate
                drawCircle(
                    color = ObsidianBlack,
                    radius = r * 0.88f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = if (isAligned) SacredEmerald else RoyalGold,
                    radius = r * 0.88f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 4.5f)
                )

                // Rotate dial + Qibla needle relative to true North
                rotate(degrees = animatedCompassRot, pivot = Offset(cx, cy)) {
                    // Degree ticks
                    for (deg in 0 until 360 step 10) {
                        val rad = Math.toRadians(deg.toDouble() - 90.0)
                        val isMajor = deg % 90 == 0
                        val isMed = deg % 30 == 0
                        val inner = r * (if (isMajor) 0.71f else if (isMed) 0.76f else 0.81f)
                        val outer = r * 0.86f
                        drawLine(
                            color = if (isMajor) ChampagneGold else RoyalGold.copy(alpha = 0.45f),
                            start = Offset(cx + inner * cos(rad).toFloat(), cy + inner * sin(rad).toFloat()),
                            end = Offset(cx + outer * cos(rad).toFloat(), cy + outer * sin(rad).toFloat()),
                            strokeWidth = if (isMajor) 4f else 2f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Golden Qibla Pointer Needle
                    rotate(degrees = qiblaBearing, pivot = Offset(cx, cy)) {
                        val needle = Path().apply {
                            moveTo(cx, cy - r * 0.72f)
                            lineTo(cx - r * 0.08f, cy)
                            lineTo(cx, cy + r * 0.14f)
                            lineTo(cx + r * 0.08f, cy)
                            close()
                        }
                        drawPath(
                            path = needle,
                            brush = Brush.verticalGradient(
                                listOf(ChampagneGold, RoyalGold, if (isAligned) SacredEmerald else Color(0xFF7D5F14))
                            )
                        )
                        // Mini Kaaba diamond at needle tip
                        drawCircle(
                            color = if (isAligned) SacredEmerald else ChampagneGold,
                            radius = 12f,
                            center = Offset(cx, cy - r * 0.76f)
                        )
                    }
                }

                // Fixed center hub
                drawCircle(color = ChampagneGold, radius = 14f, center = Offset(cx, cy))
                drawCircle(color = ObsidianBlack, radius = 6f, center = Offset(cx, cy))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(78.dp))
                Text(
                    text = "🕋",
                    fontSize = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        RoyalGoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(bTxt("زاوية القبلة", "Qibla Angle"), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
                    Text("${qiblaBearing.toInt()}°", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(bTxt("المسافة للكعبة", "Distance"), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
                    Text("$distanceKm ${bTxt("كم", "km")}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = RoyalGold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(bTxt("اتجاه الهاتف", "Heading"), style = MaterialTheme.typography.labelSmall, color = WarmSandText)
                    Text("${deviceAzimuth.toInt()}°", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        RoyalOutlinedGoldButton(
            text = bTxt("إرشادات معايرة البوصلة", "Compass Calibration Guide"),
            icon = Icons.Rounded.Info,
            onClick = { showCalibrationDialog = true }
        )
        if (!hasSensor) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = bTxt("هذا الجهاز لا يدعم مستشعر البوصلة، استخدم الزاوية المعروضة من الشمال.", "Magnetometer sensor unavailable; use bearing from true North."),
                style = MaterialTheme.typography.labelSmall,
                color = WarmSandText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            containerColor = VelvetCharcoal,
            title = { Text(bTxt("معايرة البوصلة", "Calibrate Compass"), fontFamily = AmiriFontFamily, color = ChampagneGold) },
            text = {
                Text(
                    text = bTxt(
                        "للحصول على أدق اتجاه للقبلة:\n1. ابتعد عن المعادن والأجهزة المغناطيسية.\n2. حرّك الهاتف في الهواء على شكل رقم (8) عدة مرات.\n3. ضع الهاتف مستوياً بشكل أفقي وموجهاً للأمام.",
                        "For best Qibla accuracy:\n1. Move away from metal objects & magnets.\n2. Wave your phone in a figure-8 motion several times.\n3. Hold the device flat and level."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSandText
                )
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) {
                    Text(bTxt("حسناً", "Got it"), color = RoyalGold)
                }
            }
        )
    }
}
