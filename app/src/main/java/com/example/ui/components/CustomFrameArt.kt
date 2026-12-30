package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.FrameStyle
import kotlin.math.cos
import kotlin.math.sin

internal fun FrameStyle.isCustomStoreFrame(): Boolean = when (this) {
    FrameStyle.BD_HERITAGE,
    FrameStyle.IN_HERITAGE,
    FrameStyle.PK_HERITAGE,
    FrameStyle.COUPLE_LOVE,
    FrameStyle.CRIMSON_HEART,
    FrameStyle.LION_ROYAL_WINGS,
    FrameStyle.PURPLE_ROYAL_WINGS,
    FrameStyle.GAMER_PLASMA,
    FrameStyle.DIAMOND_ICE,
    FrameStyle.FIRE_DRAGON,
    FrameStyle.ANGEL_HALO,
    FrameStyle.AZURE_BANNER,
    FrameStyle.CYBER_GAMER,
    FrameStyle.GOLDEN_ROSE,
    FrameStyle.PURPLE_BUTTERFLY,
    FrameStyle.SHADOW_PHOENIX -> true
    else -> false
}

/**
 * Draws the distinct ornate frame overlay for each of the 16 paid Store frames.
 */
internal fun DrawScope.drawCustomStoreFrame(
    frameStyle: FrameStyle,
    cx: Float,
    cy: Float,
    radius: Float,
    glowAlpha: Float,
) {
    val ringW = (radius * 0.14f).coerceAtLeast(3.5f)
    when (frameStyle) {
        FrameStyle.BD_HERITAGE -> drawBdHeritage(cx, cy, radius, ringW)
        FrameStyle.IN_HERITAGE -> drawInHeritage(cx, cy, radius, ringW)
        FrameStyle.PK_HERITAGE -> drawPkHeritage(cx, cy, radius, ringW)
        FrameStyle.COUPLE_LOVE -> drawCoupleLove(cx, cy, radius, ringW, glowAlpha)
        FrameStyle.CRIMSON_HEART -> drawCrimsonHeart(cx, cy, radius, ringW)
        FrameStyle.LION_ROYAL_WINGS -> drawLionRoyalWings(cx, cy, radius, ringW)
        FrameStyle.PURPLE_ROYAL_WINGS -> drawPurpleRoyalWings(cx, cy, radius, ringW)
        FrameStyle.GAMER_PLASMA -> drawGamerPlasma(cx, cy, radius, ringW, glowAlpha)
        FrameStyle.DIAMOND_ICE -> drawDiamondIce(cx, cy, radius, ringW)
        FrameStyle.FIRE_DRAGON -> drawFireDragon(cx, cy, radius, ringW, glowAlpha)
        FrameStyle.ANGEL_HALO -> drawAngelHalo(cx, cy, radius, ringW)
        FrameStyle.AZURE_BANNER -> drawAzureBanner(cx, cy, radius, ringW)
        FrameStyle.CYBER_GAMER -> drawCyberGamer(cx, cy, radius, ringW, glowAlpha)
        FrameStyle.GOLDEN_ROSE -> drawGoldenRose(cx, cy, radius, ringW)
        FrameStyle.PURPLE_BUTTERFLY -> drawPurpleButterfly(cx, cy, radius, ringW)
        FrameStyle.SHADOW_PHOENIX -> drawShadowPhoenix(cx, cy, radius, ringW, glowAlpha)
        else -> Unit
    }
}

private fun DrawScope.drawTinyCrown(cx: Float, topY: Float, cw: Float, ch: Float, primary: Color = Color(0xFFFFD54F), gem: Color = Color(0xFFFF1744)) {
    val path = Path().apply {
        moveTo(cx - cw * 0.5f, topY + ch * 0.6f)
        lineTo(cx - cw * 0.58f, topY - ch * 0.15f)
        lineTo(cx - cw * 0.22f, topY + ch * 0.18f)
        lineTo(cx, topY - ch * 0.45f)
        lineTo(cx + cw * 0.22f, topY + ch * 0.18f)
        lineTo(cx + cw * 0.58f, topY - ch * 0.15f)
        lineTo(cx + cw * 0.5f, topY + ch * 0.6f)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(Color(0xFFFFF59D), primary, Color(0xFFE65100))))
    drawPath(path, Color(0xFF5D3A00), style = Stroke(width = 1.2f))
    drawCircle(gem, radius = cw * 0.10f, center = Offset(cx, topY + ch * 0.28f))
}

private fun DrawScope.drawWingPair(cx: Float, cy: Float, radius: Float, colors: List<Color>, stroke: Color) {
    val wingBrush = Brush.linearGradient(colors, start = Offset(cx - radius * 1.9f, cy - radius), end = Offset(cx + radius * 1.9f, cy + radius))
    for (side in listOf(-1f, 1f)) {
        for (i in 0..3) {
            val len = radius * (1.18f - i * 0.13f)
            val yBase = cy + (i - 1.2f) * radius * 0.18f
            val path = Path().apply {
                moveTo(cx + side * radius * 0.85f, yBase)
                quadraticBezierTo(
                    cx + side * (radius * 0.85f + len * 0.55f),
                    yBase - radius * 0.42f,
                    cx + side * (radius * 0.85f + len),
                    yBase - radius * 0.12f,
                )
                quadraticBezierTo(
                    cx + side * (radius * 0.85f + len * 0.5f),
                    yBase + radius * 0.22f,
                    cx + side * radius * 0.85f,
                    yBase + radius * 0.14f,
                )
                close()
            }
            drawPath(path, wingBrush)
            drawPath(path, stroke, style = Stroke(width = 1f))
        }
    }
}

private fun DrawScope.drawRoseFlower(center: Offset, r: Float, color: Color) {
    for (i in 0 until 5) {
        val a = Math.toRadians(i * 72.0)
        drawCircle(
            color = color.copy(alpha = 0.9f),
            radius = r * 0.62f,
            center = Offset(center.x + cos(a).toFloat() * r * 0.42f, center.y + sin(a).toFloat() * r * 0.42f),
        )
    }
    drawCircle(Color(0xFFFFF3E0), radius = r * 0.34f, center = center)
}

private fun DrawScope.drawHeart(center: Offset, s: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.65f)
        cubicTo(center.x - s * 1.1f, center.y - s * 0.05f, center.x - s * 0.6f, center.y - s * 0.9f, center.x, center.y - s * 0.3f)
        cubicTo(center.x + s * 0.6f, center.y - s * 0.9f, center.x + s * 1.1f, center.y - s * 0.05f, center.x, center.y + s * 0.65f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawDiamondFacet(center: Offset, s: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - s)
        lineTo(center.x + s * 0.78f, center.y)
        lineTo(center.x, center.y + s)
        lineTo(center.x - s * 0.78f, center.y)
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(Color.White, color, Color(0xFF01579B))))
    drawPath(path, Color.White.copy(alpha = 0.85f), style = Stroke(width = 1f))
}

private fun DrawScope.drawFlagBadge(topLeft: Offset, w: Float, h: Float, bg: Color, accent: Color, stripeMid: Color? = null) {
    drawRoundRect(bg, topLeft = topLeft, size = Size(w, h), cornerRadius = CornerRadius(3f, 3f))
    if (stripeMid != null) {
        drawRect(stripeMid, topLeft = Offset(topLeft.x, topLeft.y + h / 3f), size = Size(w, h / 3f))
        drawRect(accent, topLeft = Offset(topLeft.x, topLeft.y + (h * 2f) / 3f), size = Size(w, h / 3f))
    } else {
        drawCircle(accent, radius = h * 0.30f, center = Offset(topLeft.x + w * 0.48f, topLeft.y + h * 0.5f))
    }
    drawRoundRect(Color(0xFFFFD54F), topLeft = topLeft, size = Size(w, h), cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 1.2f))
}

// 1. Bangladesh Heritage
private fun DrawScope.drawBdHeritage(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Brush.sweepGradient(listOf(Color(0xFF006A4E), Color(0xFFE53935), Color(0xFF00A859), Color(0xFFFFD54F), Color(0xFF006A4E))), r * 1.03f, Offset(cx, cy), style = Stroke(ringW))
    drawFlagBadge(Offset(cx - r * 1.22f, cy - r * 0.42f), r * 0.62f, r * 0.38f, Color(0xFF006A4E), Color(0xFFF42A41))
    drawRoseFlower(Offset(cx - r * 0.82f, cy + r * 0.72f), r * 0.24f, Color(0xFFE53935))
    // Golden Shaheed Minar silhouette on right
    val mx = cx + r * 0.90f
    drawLine(Color(0xFFFFD54F), Offset(mx, cy - r * 0.1f), Offset(mx, cy + r * 0.72f), strokeWidth = 3f)
    drawLine(Color(0xFFFFD54F), Offset(mx - r * 0.14f, cy + r * 0.15f), Offset(mx - r * 0.14f, cy + r * 0.72f), strokeWidth = 2.2f)
    drawLine(Color(0xFFFFD54F), Offset(mx + r * 0.14f, cy + r * 0.15f), Offset(mx + r * 0.14f, cy + r * 0.72f), strokeWidth = 2.2f)
}

// 2. India Heritage
private fun DrawScope.drawInHeritage(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFF9933), Color.White, Color(0xFF138808), Color(0xFF1565C0), Color(0xFFFF9933))), r * 1.03f, Offset(cx, cy), style = Stroke(ringW))
    drawFlagBadge(Offset(cx - r * 1.22f, cy - r * 0.42f), r * 0.62f, r * 0.38f, Color(0xFFFF9933), Color(0xFF138808), Color.White)
    // Taj Mahal mini dome at bottom
    drawCircle(Color.White, r * 0.18f, Offset(cx, cy + r * 0.95f))
    drawRect(Color(0xFFFFF8E1), Offset(cx - r * 0.32f, cy + r * 0.95f), Size(r * 0.64f, r * 0.2f))
    drawCircle(Color(0xFF1565C0), r * 0.08f, Offset(cx + r * 0.92f, cy - r * 0.55f))
}

// 3. Pakistan Heritage
private fun DrawScope.drawPkHeritage(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Brush.sweepGradient(listOf(Color(0xFF01411C), Color.White, Color(0xFF1B8A4E), Color(0xFF01411C))), r * 1.03f, Offset(cx, cy), style = Stroke(ringW))
    drawRoundRect(Color(0xFF01411C), Offset(cx - r * 1.22f, cy - r * 0.42f), Size(r * 0.62f, r * 0.38f), CornerRadius(3f, 3f))
    drawRect(Color.White, Offset(cx - r * 1.22f, cy - r * 0.42f), Size(r * 0.16f, r * 0.38f))
    drawCircle(Color.White, r * 0.09f, Offset(cx - r * 0.84f, cy - r * 0.23f))
    drawCircle(Color(0xFF01411C), r * 0.075f, Offset(cx - r * 0.80f, cy - r * 0.25f))
    drawRoseFlower(Offset(cx - r * 0.82f, cy + r * 0.72f), r * 0.22f, Color.White)
    // Minar spire on right
    drawLine(Color(0xFFFFF59D), Offset(cx + r * 0.96f, cy - r * 0.22f), Offset(cx + r * 0.96f, cy + r * 0.78f), strokeWidth = 3.2f)
}

// 4. Couple Love Crown
private fun DrawScope.drawCoupleLove(cx: Float, cy: Float, r: Float, ringW: Float, glow: Float) {
    drawCircle(Color(0xFFFF4081).copy(alpha = glow * 0.45f), r * 1.18f, Offset(cx, cy))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFF4081), Color(0xFFFF80AB), Color(0xFFFF1744), Color(0xFFFF4081))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.1f))
    drawTinyCrown(cx, cy - r * 1.16f, r * 0.72f, r * 0.42f)
    drawHeart(Offset(cx - r * 0.96f, cy - r * 0.35f), r * 0.22f, Color(0xFFFF4081))
    drawHeart(Offset(cx + r * 0.96f, cy - r * 0.28f), r * 0.20f, Color(0xFFFF80AB))
    drawHeart(Offset(cx + r * 0.86f, cy + r * 0.62f), r * 0.26f, Color(0xFFFF1744))
    drawRoseFlower(Offset(cx - r * 0.80f, cy + r * 0.72f), r * 0.24f, Color(0xFFE91E63))
}

// 5. Crimson Heart Rose
private fun DrawScope.drawCrimsonHeart(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFD50000), Color(0xFFFF5252), Color(0xFFFFD54F), Color(0xFFD50000))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.2f))
    drawHeart(Offset(cx, cy + r * 0.96f), r * 0.28f, Color(0xFFFFD54F))
    drawHeart(Offset(cx + r * 0.95f, cy + r * 0.15f), r * 0.22f, Color(0xFFFF1744))
    drawRoseFlower(Offset(cx - r * 0.90f, cy + r * 0.45f), r * 0.28f, Color(0xFFD50000))
    drawRoseFlower(Offset(cx + r * 0.78f, cy - r * 0.55f), r * 0.18f, Color(0xFFFF1744))
}

// 6. Lion Sovereign Wings
private fun DrawScope.drawLionRoyalWings(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawWingPair(cx, cy, r, listOf(Color(0xFFFFEA00), Color(0xFFFFB300), Color(0xFFE65100)), Color(0xFF5D2E00))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFFD54F), Color(0xFFC62828), Color(0xFFFFD54F))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.1f))
    drawTinyCrown(cx, cy - r * 1.18f, r * 0.85f, r * 0.48f, gem = Color(0xFFFF1744))
    // Crimson bottom drape
    drawArc(Color(0xFFC62828), 25f, 130f, false, Offset(cx - r * 1.08f, cy - r * 1.08f), Size(r * 2.16f, r * 2.16f), style = Stroke(width = ringW * 1.2f))
}

// 7. Royal Purple Wings
private fun DrawScope.drawPurpleRoyalWings(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawWingPair(cx, cy, r, listOf(Color(0xFFE040FB), Color(0xFFFFD54F), Color(0xFF7B1FA2)), Color(0xFF3A0057))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFFD54F), Color(0xFFE040FB), Color(0xFF9C27B0), Color(0xFFFFD54F))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW))
    drawTinyCrown(cx, cy - r * 1.18f, r * 0.80f, r * 0.46f, gem = Color(0xFFE040FB))
    drawRoseFlower(Offset(cx - r * 0.78f, cy + r * 0.75f), r * 0.22f, Color(0xFFAB47BC))
    drawRoseFlower(Offset(cx + r * 0.78f, cy + r * 0.75f), r * 0.22f, Color(0xFFAB47BC))
}

// 8. Pro Gamer Plasma
private fun DrawScope.drawGamerPlasma(cx: Float, cy: Float, r: Float, ringW: Float, glow: Float) {
    drawCircle(Brush.radialGradient(listOf(Color(0xFF2979FF).copy(alpha = glow * 0.5f), Color.Transparent), Offset(cx, cy), r * 1.55f), r * 1.55f, Offset(cx, cy))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFFAA00FF), Color(0xFF00E5FF))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.15f))
    // Headphones arc over top
    drawArc(Color(0xFF80D8FF), 195f, 150f, false, Offset(cx - r * 1.18f, cy - r * 1.18f), Size(r * 2.36f, r * 2.36f), style = Stroke(width = ringW * 0.9f))
    // Controller pill at bottom
    drawRoundRect(Color(0xFF1A237E), Offset(cx - r * 0.42f, cy + r * 0.82f), Size(r * 0.84f, r * 0.36f), CornerRadius(r * 0.18f, r * 0.18f))
    drawCircle(Color(0xFF00E5FF), r * 0.08f, Offset(cx - r * 0.22f, cy + r * 1.0f))
    drawCircle(Color(0xFFFF4081), r * 0.08f, Offset(cx + r * 0.22f, cy + r * 1.0f))
}

// 9. Diamond Ice Crown
private fun DrawScope.drawDiamondIce(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Brush.sweepGradient(listOf(Color.White, Color(0xFF80D8FF), Color(0xFF0288D1), Color(0xFFB3E5FC), Color.White)), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.1f))
    drawDiamondFacet(Offset(cx, cy - r * 1.08f), r * 0.30f, Color(0xFF40C4FF))
    drawDiamondFacet(Offset(cx, cy + r * 1.04f), r * 0.24f, Color(0xFF80D8FF))
    drawDiamondFacet(Offset(cx - r * 1.02f, cy), r * 0.20f, Color(0xFFB3E5FC))
    drawDiamondFacet(Offset(cx + r * 1.02f, cy), r * 0.20f, Color(0xFFB3E5FC))
}

// 10. Inferno Fire Dragon
private fun DrawScope.drawFireDragon(cx: Float, cy: Float, r: Float, ringW: Float, glow: Float) {
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF6D00).copy(alpha = glow * 0.55f), Color.Transparent), Offset(cx, cy), r * 1.55f), r * 1.55f, Offset(cx, cy))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFFD50000), Color(0xFF212121), Color(0xFFFF6D00))), r * 1.05f, Offset(cx, cy), style = Stroke(ringW * 1.4f))
    // Flame spikes around ring
    for (i in 0 until 8) {
        val a = Math.toRadians(i * 45.0)
        val p = Offset(cx + cos(a).toFloat() * r * 1.24f, cy + sin(a).toFloat() * r * 1.24f)
        drawCircle(if (i % 2 == 0) Color(0xFFFFEA00) else Color(0xFFFF3D00), r * 0.13f, p)
    }
    // Dragon horn crest on left top
    val crest = Path().apply {
        moveTo(cx - r * 0.9f, cy - r * 0.5f)
        lineTo(cx - r * 0.35f, cy - r * 1.22f)
        lineTo(cx + r * 0.12f, cy - r * 0.85f)
        close()
    }
    drawPath(crest, Brush.verticalGradient(listOf(Color(0xFF212121), Color(0xFFD50000))))
}

// 11. Angel Halo Wings
private fun DrawScope.drawAngelHalo(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawWingPair(cx, cy, r, listOf(Color.White, Color(0xFFE3F2FD), Color(0xFFB3E5FC)), Color(0xFF90CAF9))
    drawCircle(Brush.sweepGradient(listOf(Color.White, Color(0xFFFFD740), Color.White)), r * 1.03f, Offset(cx, cy), style = Stroke(ringW))
    // Golden floating halo ellipse above
    drawOval(
        color = Color(0xFFFFD740),
        topLeft = Offset(cx - r * 0.52f, cy - r * 1.38f),
        size = Size(r * 1.04f, r * 0.24f),
        style = Stroke(width = 3.2f),
    )
    // Soft cloud puffs at bottom
    drawCircle(Color.White.copy(alpha = 0.92f), r * 0.22f, Offset(cx - r * 0.3f, cy + r * 1.05f))
    drawCircle(Color.White.copy(alpha = 0.95f), r * 0.26f, Offset(cx, cy + r * 1.08f))
    drawCircle(Color.White.copy(alpha = 0.92f), r * 0.22f, Offset(cx + r * 0.3f, cy + r * 1.05f))
}

// 12. Azure Royal Banner
private fun DrawScope.drawAzureBanner(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawWingPair(cx, cy, r, listOf(Color(0xFFFFD54F), Color(0xFF2962FF), Color(0xFFFFB300)), Color(0xFF0D47A1))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFF2962FF), Color(0xFFFFD54F), Color(0xFF1565C0), Color(0xFFFFD54F))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.1f))
    drawTinyCrown(cx, cy - r * 1.18f, r * 0.82f, r * 0.46f, gem = Color(0xFF40C4FF))
    // Royal blue ribbon drape at bottom
    drawArc(Color(0xFF1565C0), 20f, 140f, false, Offset(cx - r * 1.06f, cy - r * 1.06f), Size(r * 2.12f, r * 2.12f), style = Stroke(width = ringW * 1.25f))
}

// 13. Cyber Gamer Neon
private fun DrawScope.drawCyberGamer(cx: Float, cy: Float, r: Float, ringW: Float, glow: Float) {
    drawCircle(Color(0xFF00E5FF).copy(alpha = glow * 0.4f), r * 1.18f, Offset(cx, cy), style = Stroke(width = ringW * 1.6f))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color(0xFFFF00E5), Color(0xFF651FFF), Color(0xFF00E5FF))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW))
    drawTinyCrown(cx - r * 0.55f, cy - r * 1.05f, r * 0.52f, r * 0.30f, primary = Color(0xFFFF00E5), gem = Color(0xFF00E5FF))
    drawRoundRect(Color(0xFF651FFF), Offset(cx + r * 0.25f, cy + r * 0.72f), Size(r * 0.72f, r * 0.32f), CornerRadius(r * 0.16f, r * 0.16f))
    drawCircle(Color(0xFF00E5FF), r * 0.08f, Offset(cx + r * 0.44f, cy + r * 0.88f))
    drawCircle(Color(0xFFFF00E5), r * 0.08f, Offset(cx + r * 0.76f, cy + r * 0.88f))
}

// 14. Golden Rose Wreath
private fun DrawScope.drawGoldenRose(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Color(0xFF1A1A1A), r * 1.06f, Offset(cx, cy), style = Stroke(ringW * 1.35f))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFA000), Color(0xFFFFF59D), Color(0xFFFFD54F))), r * 1.02f, Offset(cx, cy), style = Stroke(ringW * 0.85f))
    drawTinyCrown(cx, cy - r * 1.15f, r * 0.72f, r * 0.42f, gem = Color(0xFFD50000))
    drawRoseFlower(Offset(cx - r * 0.76f, cy + r * 0.74f), r * 0.24f, Color(0xFFD32F2F))
    drawRoseFlower(Offset(cx + r * 0.76f, cy + r * 0.74f), r * 0.24f, Color(0xFFD32F2F))
}

// 15. Amethyst Butterfly
private fun DrawScope.drawPurpleButterfly(cx: Float, cy: Float, r: Float, ringW: Float) {
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFEA80FC), Color(0xFF7B1FA2), Color(0xFFCE93D8), Color(0xFFAA00FF))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.1f))
    drawRoseFlower(Offset(cx - r * 0.90f, cy - r * 0.25f), r * 0.26f, Color(0xFFAB47BC))
    drawRoseFlower(Offset(cx - r * 0.72f, cy + r * 0.65f), r * 0.22f, Color(0xFF8E24AA))
    // Butterfly silhouettes on right
    for (p in listOf(Offset(cx + r * 0.98f, cy - r * 0.35f), Offset(cx + r * 0.86f, cy + r * 0.55f))) {
        rotate(-20f, p) {
            drawOval(Color(0xFFEA80FC), Offset(p.x - r * 0.18f, p.y - r * 0.12f), Size(r * 0.18f, r * 0.24f))
            drawOval(Color(0xFFCE93D8), Offset(p.x, p.y - r * 0.12f), Size(r * 0.18f, r * 0.24f))
        }
    }
}

// 16. Shadow Flame Phoenix
private fun DrawScope.drawShadowPhoenix(cx: Float, cy: Float, r: Float, ringW: Float, glow: Float) {
    drawWingPair(cx, cy, r, listOf(Color(0xFF424242), Color(0xFFFF6D00), Color(0xFF212121)), Color(0xFFFFAB40))
    drawCircle(Brush.sweepGradient(listOf(Color(0xFFFFAB40), Color(0xFF212121), Color(0xFFFF3D00), Color(0xFFFFD54F))), r * 1.04f, Offset(cx, cy), style = Stroke(ringW * 1.15f))
    drawTinyCrown(cx, cy - r * 1.18f, r * 0.78f, r * 0.44f, gem = Color(0xFFFF6D00))
    drawDiamondFacet(Offset(cx, cy + r * 1.02f), r * 0.24f, Color(0xFFFFB74D).copy(alpha = glow.coerceAtLeast(0.7f)))
}
