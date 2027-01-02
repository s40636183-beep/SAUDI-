package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalAppLanguageIsArabic
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.goldBorderBrush
import com.example.ui.theme.goldLinearBrush
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarPoint(val x: Float, val y: Float, val r: Float, val phase: Float)

@Composable
fun RoyalAnimatedBackground(
    animated: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val royal = LocalRoyalColors.current
    val stars = remember {
        val list = mutableListOf<StarPoint>()
        var seed = 42L
        repeat(44) { idx ->
            seed = (seed * 6364136223846793005L + 1442695040888963407L)
            val rx = ((seed ushr 16) and 0xFFFF).toFloat() / 65535f
            seed = (seed * 6364136223846793005L + 1442695040888963407L)
            val ry = ((seed ushr 16) and 0xFFFF).toFloat() / 65535f
            list.add(
                StarPoint(
                    x = rx,
                    y = ry * 0.65f,
                    r = 1.1f + (idx % 3) * 0.85f,
                    phase = idx * 0.45f
                )
            )
        }
        list
    }

    val twinkleProgress = if (animated) {
        val transition = rememberInfiniteTransition(label = "sky_twinkle")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "twinkle"
        )
        value
    } else 0.7f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(royal.bgTop, royal.bgBottom, royal.bgTop)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft golden ambient halo near top-center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        royal.goldBright.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.08f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, size.height * 0.08f)
            )
            // Subtle crescent watermark in background
            val crescentCenter = Offset(size.width * 0.14f, size.height * 0.13f)
            drawArc(
                color = RoyalGold.copy(alpha = 0.06f),
                startAngle = 35f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(crescentCenter.x - 90f, crescentCenter.y - 90f),
                size = Size(180f, 180f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            // Twinkling golden stardust
            stars.forEach { star ->
                val pulse = if (animated) {
                    (0.32f + 0.55f * ((sin(twinkleProgress + star.phase) + 1f) * 0.5f))
                } else 0.35f
                drawCircle(
                    color = ChampagneGold.copy(alpha = pulse * 0.52f),
                    radius = star.r,
                    center = Offset(star.x * size.width, star.y * size.height)
                )
            }
            // Delicate arabesque bottom arch silhouette
            val mosqueY = size.height
            val baseColor = RoyalGold.copy(alpha = 0.03f)
            val path = Path().apply {
                moveTo(0f, mosqueY)
                lineTo(0f, mosqueY - 90f)
                quadraticTo(size.width * 0.25f, mosqueY - 140f, size.width * 0.5f, mosqueY - 210f)
                quadraticTo(size.width * 0.75f, mosqueY - 140f, size.width, mosqueY - 90f)
                lineTo(size.width, mosqueY)
                close()
            }
            drawPath(path, color = baseColor)
        }
        content()
    }
}

@Composable
fun RoyalGoldCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderAlpha: Float = 0.62f,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val royal = LocalRoyalColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = Brush.verticalGradient(
        colors = if (elevated) {
            listOf(royal.cardElevated.copy(alpha = 0.96f), MaterialTheme.colorScheme.surface.copy(alpha = 0.98f))
        } else {
            listOf(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f), royal.bgTop.copy(alpha = 0.95f))
        }
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = RoyalGold.copy(alpha = 0.35f)),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush, shape)
            .border(
                width = 1.dp,
                brush = goldBorderBrush(borderAlpha),
                shape = shape
            )
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun RoyalGoldIconFrame(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    filled: Boolean = false
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                if (filled) goldLinearBrush()
                else Brush.verticalGradient(
                    listOf(RoyalGold.copy(alpha = 0.18f), AntiqueGold.copy(alpha = 0.08f))
                )
            )
            .border(
                width = 1.dp,
                brush = goldBorderBrush(if (filled) 0.9f else 0.65f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (filled) ObsidianBlack else ChampagneGold,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun RoyalGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(
                if (enabled) goldLinearBrush()
                else Brush.horizontalGradient(listOf(Color(0xFF3E3828), Color(0xFF2B271C)))
            )
            .border(1.dp, ChampagneGold.copy(alpha = if (enabled) 0.85f else 0.25f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ObsidianBlack.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) ObsidianBlack else Color(0xFF8C8470),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) ObsidianBlack else Color(0xFF8C8470),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RoyalOutlinedGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, goldBorderBrush(0.75f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = RoyalGold.copy(alpha = 0.08f),
            contentColor = ChampagneGold
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun RoyalScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val isArabic = LocalAppLanguageIsArabic.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .testTag("header_back_button")
                    .border(1.dp, goldBorderBrush(0.45f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isArabic) "رجوع" else "Back",
                    tint = ChampagneGold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        } else {
            Spacer(modifier = Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = actions
        )
    }
}

@Composable
fun RoyalSectionTitle(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .background(goldLinearBrush(), RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ChampagneGold
            )
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onAction)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalGold
                    )
                }
            }
        }
    }
}

@Composable
fun SaudiIslamikEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 110.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Outer royal halo ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(RoyalGold.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.50f
            ),
            radius = w * 0.50f,
            center = Offset(cx, cy)
        )

        // Delicate outer geometric frame ring
        drawCircle(
            brush = goldBorderBrush(0.75f),
            radius = w * 0.45f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.015f)
        )

        // Crescent moon embracing the mosque
        val crescentBrush = Brush.linearGradient(
            colors = listOf(ChampagneGold, RoyalGold, BurnishedGold),
            start = Offset(cx - w * 0.3f, cy - h * 0.3f),
            end = Offset(cx + w * 0.3f, cy + h * 0.3f)
        )
        drawArc(
            brush = crescentBrush,
            startAngle = 50f,
            sweepAngle = 265f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.34f, cy - h * 0.34f),
            size = Size(w * 0.68f, h * 0.68f),
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
        )

        // Central Mosque Dome
        val domePath = Path().apply {
            moveTo(cx - w * 0.14f, cy + h * 0.11f)
            quadraticTo(cx - w * 0.14f, cy - h * 0.05f, cx, cy - h * 0.14f)
            quadraticTo(cx + w * 0.14f, cy - h * 0.05f, cx + w * 0.14f, cy + h * 0.11f)
            close()
        }
        drawPath(domePath, brush = crescentBrush)

        // Base plinth
        drawRect(
            brush = crescentBrush,
            topLeft = Offset(cx - w * 0.21f, cy + h * 0.11f),
            size = Size(w * 0.42f, h * 0.11f)
        )

        // Archway cutout
        val archPath = Path().apply {
            moveTo(cx - w * 0.045f, cy + h * 0.22f)
            lineTo(cx - w * 0.045f, cy + h * 0.155f)
            quadraticTo(cx, cy + h * 0.12f, cx + w * 0.045f, cy + h * 0.155f)
            lineTo(cx + w * 0.045f, cy + h * 0.22f)
            close()
        }
        drawPath(archPath, color = ObsidianBlack)

        // Twin minarets
        val minaretWidth = w * 0.042f
        val leftX = cx - w * 0.20f
        val rightX = cx + w * 0.158f
        drawRect(brush = crescentBrush, topLeft = Offset(leftX, cy - h * 0.12f), size = Size(minaretWidth, h * 0.24f))
        drawRect(brush = crescentBrush, topLeft = Offset(rightX, cy - h * 0.12f), size = Size(minaretWidth, h * 0.24f))

        // Minaret finials
        drawCircle(color = ChampagneGold, radius = w * 0.022f, center = Offset(leftX + minaretWidth / 2f, cy - h * 0.14f))
        drawCircle(color = ChampagneGold, radius = w * 0.022f, center = Offset(rightX + minaretWidth / 2f, cy - h * 0.14f))

        // Dome finial star
        val starY = cy - h * 0.21f
        drawLine(
            color = ChampagneGold,
            start = Offset(cx, cy - h * 0.14f),
            end = Offset(cx, starY + h * 0.02f),
            strokeWidth = w * 0.015f
        )
        drawCircle(
            color = ChampagneGold,
            radius = w * 0.026f,
            center = Offset(cx, starY)
        )

        // Subtle flanking stars
        val starOffset = w * 0.10f
        drawCircle(color = ChampagneGold.copy(alpha = 0.8f), radius = w * 0.012f, center = Offset(cx - starOffset, cy - h * 0.20f))
        drawCircle(color = ChampagneGold.copy(alpha = 0.8f), radius = w * 0.012f, center = Offset(cx + starOffset, cy - h * 0.20f))
    }
}

@Composable
fun GoldOrnamentDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(listOf(Color.Transparent, RoyalGold.copy(alpha = 0.6f)))
                )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Canvas(modifier = Modifier.size(10.dp)) {
            val p = Path().apply {
                moveTo(size.width / 2f, 0f)
                lineTo(size.width, size.height / 2f)
                lineTo(size.width / 2f, size.height)
                lineTo(0f, size.height / 2f)
                close()
            }
            drawPath(p, color = ChampagneGold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(listOf(RoyalGold.copy(alpha = 0.6f), Color.Transparent))
                )
        )
    }
}

fun formatCountdownArabicOrEn(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return "%02d:%02d:%02d".format(h, m, sec)
}

@Composable
fun bTxt(ar: String, en: String): String =
    if (LocalAppLanguageIsArabic.current) ar else en
