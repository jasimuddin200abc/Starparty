package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.FrameStyle
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PartyAvatarWithFrame(
    initials: String,
    avatarColor: Color,
    frameStyle: FrameStyle,
    size: Dp = 64.dp,
    isSpeaking: Boolean = false,
    showWings: Boolean = false,
    showCrown: Boolean = false,
    avatarUri: String? = null,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val outerSize = if (showWings) size * 1.48f else size * 1.24f

    Box(
        modifier = modifier.size(width = outerSize, height = size * 1.28f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f + if (showCrown) this.size.height * 0.04f else 0f
            val radius = (size.toPx() / 2f) * 1.06f

            // Speaking animated ripple ring
            if (isSpeaking) {
                drawCircle(
                    color = frameStyle.primary.copy(alpha = glowAlpha * 0.55f),
                    radius = radius * pulse * 1.08f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }

            // Use bespoke custom artwork for the 16 paid Store frames
            if (frameStyle.isCustomStoreFrame()) {
                drawCustomStoreFrame(
                    frameStyle = frameStyle,
                    cx = cx,
                    cy = cy,
                    radius = radius,
                    glowAlpha = glowAlpha,
                )
            } else {
                // Optional regal wings for TOP1/SVIP/Host frames
                if (showWings) {
                    val wingBrush = Brush.linearGradient(
                        colors = listOf(frameStyle.primary, Color(0xFFFFF3C4), frameStyle.secondary),
                        start = Offset(cx - radius * 2.1f, cy - radius),
                        end = Offset(cx + radius * 2.1f, cy + radius),
                    )
                    for (side in listOf(-1f, 1f)) {
                        for (feather in 0..3) {
                            val angle = side * (-28f + feather * 17f)
                            val fLen = radius * (1.28f - feather * 0.14f)
                            val fThick = radius * (0.28f - feather * 0.03f)
                            val path = Path().apply {
                                moveTo(cx + side * radius * 0.72f, cy + feather * radius * 0.08f)
                                quadraticBezierTo(
                                    cx + side * (radius * 0.72f + fLen * 0.55f),
                                    cy - radius * 0.42f + feather * radius * 0.2f,
                                    cx + side * (radius * 0.72f + fLen),
                                    cy - radius * 0.18f + feather * radius * 0.34f,
                                )
                                quadraticBezierTo(
                                    cx + side * (radius * 0.72f + fLen * 0.55f),
                                    cy + fThick + feather * radius * 0.18f,
                                    cx + side * radius * 0.72f,
                                    cy + fThick * 0.6f + feather * radius * 0.12f,
                                )
                                close()
                            }
                            rotate(degrees = angle * 0.15f, pivot = Offset(cx, cy)) {
                                drawPath(path, brush = wingBrush)
                                drawPath(path, color = Color(0x995E3500), style = Stroke(width = 1.dp.toPx()))
                            }
                        }
                    }
                }

                // Ornamental frame ring with diamond studs
                val ringBrush = Brush.sweepGradient(
                    colors = listOf(
                        frameStyle.primary,
                        Color(0xFFFFF6D6),
                        frameStyle.secondary,
                        frameStyle.primary,
                    ),
                    center = Offset(cx, cy),
                )
                drawCircle(
                    brush = ringBrush,
                    radius = radius * 1.03f,
                    center = Offset(cx, cy),
                    style = Stroke(width = (size.toPx() * 0.085f).coerceAtLeast(3.dp.toPx())),
                )

                // Outer jewel spikes
                val spikeCount = when (frameStyle) {
                    FrameStyle.DRAGON_EMPEROR -> 12
                    FrameStyle.PHOENIX_FLAME -> 10
                    FrameStyle.LION_SOVEREIGN -> 8
                    else -> 6
                }
                for (i in 0 until spikeCount) {
                    val rad = Math.toRadians((i * (360.0 / spikeCount)) - 90.0)
                    val sx = cx + cos(rad).toFloat() * (radius * 1.06f)
                    val sy = cy + sin(rad).toFloat() * (radius * 1.06f)
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFF9C4) else frameStyle.secondary,
                        radius = (size.toPx() * 0.045f).coerceAtLeast(2.dp.toPx()),
                        center = Offset(sx, sy),
                    )
                }

                // Optional golden crown at top
                if (showCrown) {
                    val cw = radius * 0.92f
                    val ch = radius * 0.50f
                    val topY = cy - radius * 1.08f
                    val crownPath = Path().apply {
                        moveTo(cx - cw * 0.5f, topY + ch * 0.55f)
                        lineTo(cx - cw * 0.58f, topY - ch * 0.25f)
                        lineTo(cx - cw * 0.22f, topY + ch * 0.10f)
                        lineTo(cx, topY - ch * 0.55f)
                        lineTo(cx + cw * 0.22f, topY + ch * 0.10f)
                        lineTo(cx + cw * 0.58f, topY - ch * 0.25f)
                        lineTo(cx + cw * 0.5f, topY + ch * 0.55f)
                        close()
                    }
                    drawPath(
                        crownPath,
                        brush = Brush.verticalGradient(listOf(StarGoldBright, StarGold, StarGoldDeep)),
                    )
                    drawPath(crownPath, color = Color(0xFF6B3E00), style = Stroke(width = 1.dp.toPx()))
                    drawCircle(StarCoral, radius = 2.6.dp.toPx(), center = Offset(cx, topY + ch * 0.24f))
                }
            }
        }

        // Inner circular gradient avatar portrait
        Box(
            modifier = Modifier
                .size(size * 0.92f)
                .offset(y = if (showCrown) size * 0.04f else 0.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            avatarColor.copy(alpha = 0.95f),
                            avatarColor.copy(alpha = 0.65f),
                            StageIndigo,
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = initials,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = (size.value * 0.34f).sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
            }
        }
    }
}

@Composable
fun LiveAudioBars(
    color: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "audio_bars")
    val b1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1",
    )
    val b2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "b2",
    )
    val b3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(370), RepeatMode.Reverse),
        label = "b3",
    )

    Canvas(modifier = modifier.size(width = 12.dp, height = 11.dp)) {
        val w = size.width / 4.2f
        val heights = listOf(b1, b2, b3)
        heights.forEachIndexed { idx, frac ->
            val bh = size.height * frac.coerceIn(0.2f, 1f)
            drawRoundRect(
                color = color,
                topLeft = Offset(idx * (w * 1.55f), size.height - bh),
                size = Size(w, bh),
                cornerRadius = CornerRadius(w / 2f, w / 2f),
            )
        }
    }
}

@Composable
fun LevelBadge(
    level: Int,
    modifier: Modifier = Modifier,
) {
    val (bgStart, bgEnd) = when {
        level >= 70 -> Color(0xFF8E24AA) to Color(0xFFFF4081)
        level >= 40 -> Color(0xFFE91E63) to Color(0xFFFF6E40)
        level >= 20 -> Color(0xFF1E88E5) to Color(0xFF00ACC1)
        else -> Color(0xFF00897B) to Color(0xFF26A69A)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
            .border(0.8.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = StarGoldBright,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = "Lv.$level",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
fun SvipBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(listOf(Color(0xFF4A148C), Color(0xFFAA00FF))))
            .border(0.8.dp, StarGoldBright.copy(alpha = 0.8f), RoundedCornerShape(50))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = StarGoldBright,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = label,
            color = StarGoldBright,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
fun CountryChip(code: String, modifier: Modifier = Modifier) {
    val clean = code.uppercase()
    val flag = com.example.util.CountryUtils.flagEmoji(clean)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1F2740))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(text = flag, fontSize = 10.sp)
        Text(
            text = clean,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
        )
    }
}
