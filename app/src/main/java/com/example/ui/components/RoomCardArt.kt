package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.VoiceRoom
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BundledImage(
    resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun RoomCardBackdrop(
    room: VoiceRoom,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            room.useBannerImage -> {
                BundledImage(
                    resId = R.drawable.img_banner_party,
                    contentDescription = room.title,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            room.useDragonImage -> {
                BundledImage(
                    resId = R.drawable.img_dragon_event,
                    contentDescription = room.title,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                // Rich layered radial/linear illustration backdrop
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(room.theme.palette))
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Decorative starburst rays
                    val center = Offset(size.width * 0.5f, size.height * 0.38f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                            center = center,
                            radius = size.maxDimension * 0.65f,
                        ),
                        radius = size.maxDimension * 0.65f,
                        center = center,
                    )
                    for (i in 0 until 8) {
                        val angle = Math.toRadians(i * 45.0)
                        val ex = center.x + cos(angle).toFloat() * size.width
                        val ey = center.y + sin(angle).toFloat() * size.height
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = center,
                            end = Offset(ex, ey),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }
                    // Subtle floating bokeh dots
                    val dots = listOf(
                        Offset(0.18f, 0.22f) to 14f,
                        Offset(0.84f, 0.18f) to 10f,
                        Offset(0.75f, 0.62f) to 18f,
                        Offset(0.22f, 0.68f) to 12f,
                    )
                    dots.forEach { (pt, r) ->
                        drawCircle(
                            color = StarGoldBright.copy(alpha = 0.22f),
                            radius = r.dp.toPx(),
                            center = Offset(size.width * pt.x, size.height * pt.y),
                        )
                    }
                }
                // Centered host emblem
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-12).dp),
                ) {
                    PartyAvatarWithFrame(
                        initials = room.hostInitials,
                        avatarColor = room.hostColor,
                        frameStyle = if (room.badgeTop == "TOP2") {
                            com.example.model.FrameStyle.PHOENIX_FLAME
                        } else {
                            com.example.model.FrameStyle.GOLDEN_CROWN
                        },
                        size = 56.dp,
                        showWings = room.badgeTop == "TOP1" || room.badgeTop == "TOP2",
                    )
                }
            }
        }

        // Bottom readability scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC0D0A1D))
                    )
                )
        )
    }
}

@Composable
fun TreasureIconArt(
    iconKey: String,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val icon = when (iconKey) {
        "LAMP" -> Icons.Rounded.AutoAwesome
        "CRYSTAL" -> Icons.Rounded.Diamond
        "SCROLL" -> Icons.Rounded.MenuBook
        "CARPET" -> Icons.Rounded.Style
        "POTION" -> Icons.Rounded.Science
        "KEY" -> Icons.Rounded.Key
        "RING" -> Icons.Rounded.Favorite
        "NECKLACE" -> Icons.Rounded.Stars
        else -> Icons.Rounded.CardGiftcard
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.42f), Color(0xFF140E2C))
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconKey,
            tint = accent,
            modifier = Modifier.size(size * 0.58f),
        )
    }
}

@Composable
fun GiftIconArt(
    effectTag: String,
    accent: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val icon = when (effectTag) {
        "YACHT" -> Icons.Rounded.DirectionsBoat
        "CAR" -> Icons.Rounded.DirectionsCar
        "ROCKET" -> Icons.Rounded.RocketLaunch
        "DRAGON" -> Icons.Rounded.LocalFireDepartment
        "CROWN" -> Icons.Rounded.WorkspacePremium
        else -> Icons.Rounded.CardGiftcard
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.35f), accent.copy(alpha = 0.12f))
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = effectTag,
            tint = accent,
            modifier = Modifier.size(size * 0.58f),
        )
    }
}

@Composable
fun RoyalCrestCanvas(
    primary: Color,
    secondary: Color,
    title: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.36f
            // Aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.85f,
                ),
                radius = r * 1.85f,
                center = Offset(cx, cy),
            )
            // Outer diamond shield rays
            for (i in 0 until 12) {
                val rad = Math.toRadians(i * 30.0)
                val sx = cx + cos(rad).toFloat() * (r * 0.9f)
                val sy = cy + sin(rad).toFloat() * (r * 0.9f)
                val ex = cx + cos(rad).toFloat() * (r * (if (i % 2 == 0) 1.48f else 1.2f))
                val ey = cy + sin(rad).toFloat() * (r * (if (i % 2 == 0) 1.48f else 1.2f))
                drawLine(
                    brush = Brush.linearGradient(listOf(primary, secondary), Offset(sx, sy), Offset(ex, ey)),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (i % 2 == 0) 4.dp.toPx() else 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            // Inner ornate hexagon ring
            drawCircle(
                brush = Brush.sweepGradient(listOf(primary, Color.White, secondary, primary)),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 5.dp.toPx()),
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(secondary.copy(alpha = 0.85f), Color(0xFF1A0F28), secondary.copy(alpha = 0.85f))),
                topLeft = Offset(cx - r * 1.15f, cy + r * 0.58f),
                size = Size(r * 2.3f, r * 0.46f),
                cornerRadius = CornerRadius(18f, 18f),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = title,
                tint = primary,
                modifier = Modifier.size(34.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title.uppercase(),
                color = StarGoldBright,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            )
        }
    }
}
