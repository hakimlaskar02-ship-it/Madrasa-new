package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryDeepGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NavyDeepText
import com.example.ui.theme.NavyHeaderMid
import com.example.ui.theme.NavyHeaderTop
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.util.SmartImage
import com.example.ui.viewmodel.MadrasaProfile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun islamicArchFrameShape(): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    addPath(buildArchBorderPath(w, h))
}

private fun buildArchBorderPath(w: Float, h: Float): Path {
    val cornerRadius = h * 0.11f
    val shoulderY = h * 0.30f
    return Path().apply {
        moveTo(0f, shoulderY)
        cubicTo(
            x1 = w * 0.02f, y1 = h * 0.14f,
            x2 = w * 0.12f, y2 = h * 0.09f,
            x3 = w * 0.22f, y3 = h * 0.06f
        )
        cubicTo(
            x1 = w * 0.34f, y1 = h * 0.03f,
            x2 = w * 0.43f, y2 = h * 0.015f,
            x3 = w * 0.50f, y3 = 0f
        )
        cubicTo(
            x1 = w * 0.57f, y1 = h * 0.015f,
            x2 = w * 0.66f, y2 = h * 0.03f,
            x3 = w * 0.78f, y3 = h * 0.06f
        )
        cubicTo(
            x1 = w * 0.88f, y1 = h * 0.09f,
            x2 = w * 0.98f, y2 = h * 0.14f,
            x3 = w, y3 = shoulderY
        )
        lineTo(w, h - cornerRadius)
        quadraticTo(w, h, w - cornerRadius, h)
        lineTo(cornerRadius, h)
        quadraticTo(0f, h, 0f, h - cornerRadius)
        close()
    }
}

/**
 * Institutional crest logo fallback when building photo has not yet been uploaded.
 */
@Composable
fun MadrasaCrestLogo(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    accentColor: Color = LuxuryBrightGold,
    innerBgColor: Color = NavyHeaderTop
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val archPath = Path().apply {
            moveTo(w * 0.14f, h * 0.80f)
            lineTo(w * 0.14f, h * 0.42f)
            quadraticTo(w * 0.14f, h * 0.18f, w * 0.50f, h * 0.06f)
            quadraticTo(w * 0.86f, h * 0.18f, w * 0.86f, h * 0.42f)
            lineTo(w * 0.86f, h * 0.80f)
            quadraticTo(w * 0.50f, h * 0.94f, w * 0.14f, h * 0.80f)
            close()
        }
        drawPath(path = archPath, color = innerBgColor.copy(alpha = 0.96f))
        drawPath(
            path = archPath,
            brush = Brush.verticalGradient(listOf(LuxuryBrightGold, LuxuryDeepGold)),
            style = Stroke(width = w * 0.052f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val domePath = Path().apply {
            moveTo(w * 0.34f, h * 0.62f)
            lineTo(w * 0.34f, h * 0.47f)
            quadraticTo(w * 0.50f, h * 0.28f, w * 0.66f, h * 0.47f)
            lineTo(w * 0.66f, h * 0.62f)
            close()
        }
        drawPath(path = domePath, color = Color(0xFFF5F8FC).copy(alpha = 0.96f))

        drawRect(
            color = Color(0xFFF5F8FC).copy(alpha = 0.90f),
            topLeft = Offset(w * 0.25f, h * 0.38f),
            size = Size(w * 0.055f, h * 0.25f)
        )
        drawRect(
            color = Color(0xFFF5F8FC).copy(alpha = 0.90f),
            topLeft = Offset(w * 0.695f, h * 0.38f),
            size = Size(w * 0.055f, h * 0.25f)
        )

        drawCircle(
            color = accentColor,
            radius = w * 0.068f,
            center = Offset(w * 0.50f, h * 0.245f)
        )
        drawCircle(
            color = innerBgColor,
            radius = w * 0.053f,
            center = Offset(w * 0.525f, h * 0.23f)
        )

        val leftBook = Path().apply {
            moveTo(w * 0.50f, h * 0.68f)
            quadraticTo(w * 0.33f, h * 0.61f, w * 0.20f, h * 0.71f)
            lineTo(w * 0.20f, h * 0.80f)
            quadraticTo(w * 0.35f, h * 0.73f, w * 0.50f, h * 0.82f)
            close()
        }
        val rightBook = Path().apply {
            moveTo(w * 0.50f, h * 0.68f)
            quadraticTo(w * 0.67f, h * 0.61f, w * 0.80f, h * 0.71f)
            lineTo(w * 0.80f, h * 0.80f)
            quadraticTo(w * 0.65f, h * 0.73f, w * 0.50f, h * 0.82f)
            close()
        }
        drawPath(path = leftBook, color = accentColor)
        drawPath(path = rightBook, color = LuxuryDeepGold)
    }
}

/**
 * Identity thumbnail showing the real Madrasa building photo cleanly rounded,
 * or the institutional crest logo if photoUrl is blank.
 */
@Composable
fun MadrasaHeaderIdentityBadge(
    photoUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    width: Dp = size,
    height: Dp = size,
    cornerRadius: Dp = 13.dp,
    borderColor: Color = Color(0xFFBBD7F6)
) {
    val madrasaColors = LocalMadrasaColors.current
    if (photoUrl.isNotBlank()) {
        Box(
            modifier = modifier
                .width(width)
                .height(height)
                .shadow(
                    elevation = 5.dp,
                    shape = RoundedCornerShape(cornerRadius),
                    clip = false,
                    ambientColor = Color(0xFF13468E).copy(alpha = 0.28f),
                    spotColor = Color(0xFF0C3673).copy(alpha = 0.34f)
                )
                .clip(RoundedCornerShape(cornerRadius))
                .border(1.4.dp, Color(0xFF70ADFA), RoundedCornerShape(cornerRadius))
                .background(Color(0xFF0C2A5E))
        ) {
            SmartImage(
                model = photoUrl,
                contentDescription = "আলী আজগার সিদ্দিকিয়া মাদ্রাসা",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            ) {
                MadrasaCrestLogo(size = minOf(width, height))
            }
        }
    } else {
        MadrasaCrestLogo(
            modifier = modifier,
            size = minOf(width, height),
            accentColor = LuxuryBrightGold,
            innerBgColor = madrasaColors.headerBg
        )
    }
}

/**
 * Royal Navy arched header canvas matching the top of the reference screenshot:
 * - Curved deep royal navy backdrop (#062657 -> #0B3D80)
 * - Subtle Islamic geometric lattice pattern inside the navy band
 * - Central scalloped arch crest framing the Bismillah
 * - Twin golden glowing Islamic lanterns hanging near the upper curve shoulders
 */
@Composable
fun NavyArchedHeaderCanvas(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sideBottomY = h * 0.78f
        val centerBottomY = h * 0.94f

        val headerPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, sideBottomY)
            cubicTo(
                w * 0.80f, h * 0.76f,
                w * 0.66f, centerBottomY,
                w * 0.50f, centerBottomY
            )
            cubicTo(
                w * 0.34f, centerBottomY,
                w * 0.20f, h * 0.76f,
                0f, sideBottomY
            )
            close()
        }

        // Fill navy gradient inside arched shape
        drawPath(
            path = headerPath,
            brush = Brush.verticalGradient(
                colors = listOf(NavyHeaderTop, NavyHeaderMid, Color(0xFF0A397A)),
                startY = 0f,
                endY = h
            )
        )

        // Subtle royal-blue ambient light behind Bismillah dome
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2874DB).copy(alpha = 0.42f),
                    Color(0xFF1452A8).copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.42f),
                radius = w * 0.36f
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.42f)
        )

        // Subtle Islamic geometric lattice across top navy band
        val step = 26.dp.toPx()
        val latticeColor = Color(0xFF569BF0).copy(alpha = 0.18f)
        var gy = 0f
        while (gy < sideBottomY) {
            var gx = 0f
            while (gx < w + step) {
                val half = step * 0.5f
                val dPath = Path().apply {
                    moveTo(gx, gy - half)
                    lineTo(gx + half, gy)
                    lineTo(gx, gy + half)
                    lineTo(gx - half, gy)
                    close()
                }
                drawPath(dPath, color = latticeColor, style = Stroke(width = 0.8.dp.toPx()))
                gx += step
            }
            gy += step
        }

        // Scalloped central Islamic arch framing Bismillah
        val archLinePath = Path().apply {
            moveTo(w * 0.23f, sideBottomY - 3.dp.toPx())
            cubicTo(
                w * 0.29f, h * 0.46f,
                w * 0.35f, h * 0.16f,
                w * 0.50f, h * 0.06f
            )
            cubicTo(
                w * 0.65f, h * 0.16f,
                w * 0.71f, h * 0.46f,
                w * 0.77f, sideBottomY - 3.dp.toPx()
            )
        }
        drawPath(
            path = archLinePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF63A4F5).copy(alpha = 0.30f),
                    Color(0xFFC2DFFF).copy(alpha = 0.88f),
                    Color(0xFF63A4F5).copy(alpha = 0.30f)
                )
            ),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = LuxuryBrightGold,
            radius = 2.2.dp.toPx(),
            center = Offset(w * 0.50f, h * 0.06f)
        )

        // Subtle golden-silver bottom edge contour on navy arch
        val bottomEdgePath = Path().apply {
            moveTo(0f, sideBottomY)
            cubicTo(
                w * 0.20f, h * 0.76f,
                w * 0.34f, centerBottomY,
                w * 0.50f, centerBottomY
            )
            cubicTo(
                w * 0.66f, centerBottomY,
                w * 0.80f, h * 0.76f,
                w, sideBottomY
            )
        }
        drawPath(
            path = bottomEdgePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF6BA6EE).copy(alpha = 0.45f),
                    Color(0xFFFFE79E).copy(alpha = 0.85f),
                    Color(0xFFE0ECFA).copy(alpha = 0.90f),
                    Color(0xFFFFE79E).copy(alpha = 0.85f),
                    Color(0xFF6BA6EE).copy(alpha = 0.45f)
                )
            ),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

/**
 * Unclipped overlay drawing rich 3D golden Islamic lanterns hanging gracefully from the top header
 * clear of the left Menu and right Bell/Settings circular buttons.
 */
@Composable
fun HeaderLanternsOverlay(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun drawOrnateGoldenLantern(cx: Float, cordTopY: Float, cordBottomY: Float, lanternScale: Float) {
            val lw = 21.dp.toPx() * lanternScale
            val lh = 35.dp.toPx() * lanternScale

            // Metallic hanging chain
            drawLine(
                brush = Brush.verticalGradient(listOf(LuxuryDeepGold, LuxuryBrightGold)),
                start = Offset(cx, cordTopY),
                end = Offset(cx, cordBottomY),
                strokeWidth = 1.3.dp.toPx()
            )
            drawCircle(
                color = LuxuryBrightGold,
                radius = 2.0.dp.toPx(),
                center = Offset(cx, cordBottomY),
                style = Stroke(width = 1.1.dp.toPx())
            )

            // Warm golden-amber radial halo
            val lightCenter = Offset(cx, cordBottomY + lh * 0.54f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF7C2).copy(alpha = 0.48f),
                        Color(0xFFFFCF40).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = lightCenter,
                    radius = lw * 1.25f
                ),
                radius = lw * 1.25f,
                center = lightCenter
            )

            // Moorish dome cap
            val capPath = Path().apply {
                moveTo(cx, cordBottomY + lh * 0.03f)
                quadraticTo(cx + lw * 0.38f, cordBottomY + lh * 0.15f, cx + lw * 0.45f, cordBottomY + lh * 0.27f)
                lineTo(cx - lw * 0.45f, cordBottomY + lh * 0.27f)
                quadraticTo(cx - lw * 0.38f, cordBottomY + lh * 0.15f, cx, cordBottomY + lh * 0.03f)
                close()
            }
            drawPath(
                path = capPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB37D10), LuxuryBrightGold, Color(0xFFFFF4B8), LuxuryDeepGold),
                    startX = cx - lw * 0.45f,
                    endX = cx + lw * 0.45f
                )
            )

            // Outer hexagonal frame
            val outerBody = Path().apply {
                moveTo(cx - lw * 0.49f, cordBottomY + lh * 0.27f)
                lineTo(cx + lw * 0.49f, cordBottomY + lh * 0.27f)
                lineTo(cx + lw * 0.37f, cordBottomY + lh * 0.80f)
                lineTo(cx, cordBottomY + lh * 0.94f)
                lineTo(cx - lw * 0.37f, cordBottomY + lh * 0.80f)
                close()
            }
            drawPath(path = outerBody, color = Color(0xFF4A3104))

            // Warm glowing inner lantern glass
            val innerGlass = Path().apply {
                moveTo(cx - lw * 0.35f, cordBottomY + lh * 0.31f)
                lineTo(cx + lw * 0.35f, cordBottomY + lh * 0.31f)
                lineTo(cx + lw * 0.26f, cordBottomY + lh * 0.77f)
                lineTo(cx, cordBottomY + lh * 0.88f)
                lineTo(cx - lw * 0.26f, cordBottomY + lh * 0.77f)
                close()
            }
            drawPath(
                path = innerGlass,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFFEE94),
                        Color(0xFFF5B82E),
                        Color(0xFFC48010)
                    ),
                    center = lightCenter,
                    radius = lh * 0.45f
                )
            )
            // Delicate vertical lantern mullions
            drawLine(
                color = Color(0xFF9E6A0C).copy(alpha = 0.75f),
                start = Offset(cx - lw * 0.14f, cordBottomY + lh * 0.31f),
                end = Offset(cx - lw * 0.10f, cordBottomY + lh * 0.80f),
                strokeWidth = 0.9.dp.toPx()
            )
            drawLine(
                color = Color(0xFF9E6A0C).copy(alpha = 0.75f),
                start = Offset(cx + lw * 0.14f, cordBottomY + lh * 0.31f),
                end = Offset(cx + lw * 0.10f, cordBottomY + lh * 0.80f),
                strokeWidth = 0.9.dp.toPx()
            )

            drawPath(
                path = outerBody,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF4B8), LuxuryBrightGold, Color(0xFFAD7912))),
                style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
            )

            // Bottom finial
            drawLine(
                color = LuxuryBrightGold,
                start = Offset(cx, cordBottomY + lh * 0.94f),
                end = Offset(cx, cordBottomY + lh + 5.dp.toPx()),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFFFFF4B8), radius = 1.7.dp.toPx(), center = Offset(cx, cordBottomY + lh + 6.dp.toPx()))
        }

        // Left lantern positioned neatly right of Menu circle, draping slightly into identity band
        drawOrnateGoldenLantern(cx = w * 0.215f, cordTopY = 0f, cordBottomY = h * 0.14f, lanternScale = 1.18f)
        // Right lantern positioned neatly left of Notification Bell circle (clear of icon!)
        drawOrnateGoldenLantern(cx = w * 0.695f, cordTopY = 0f, cordBottomY = h * 0.28f, lanternScale = 0.86f)
    }
}

/**
 * Rich royal-blue & sky-blue mosque skyline silhouette placed cleanly on the right
 * behind the Madrasa Identity Pill card (matching Reference Image 2).
 */
@Composable
fun IdentityMosqueSilhouette(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mosqueBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF3E94FF).copy(alpha = 0.85f),
                Color(0xFF2366CA).copy(alpha = 0.65f),
                Color(0xFF0F3678).copy(alpha = 0.28f)
            )
        )
        val spireColor = Color(0xFF8EC5FF).copy(alpha = 0.92f)
        val windowLight = Color(0xFFFFE79E).copy(alpha = 0.88f)

        fun drawSlimMinaret(cx: Float, mw: Float, topY: Float) {
            drawLine(
                color = spireColor,
                start = Offset(cx, topY - h * 0.08f),
                end = Offset(cx, topY),
                strokeWidth = 1.4.dp.toPx()
            )
            val cap = Path().apply {
                moveTo(cx, topY)
                quadraticTo(cx + mw * 0.62f, topY + h * 0.07f, cx + mw * 0.52f, topY + h * 0.14f)
                lineTo(cx - mw * 0.52f, topY + h * 0.14f)
                quadraticTo(cx - mw * 0.62f, topY + h * 0.07f, cx, topY)
                close()
            }
            drawPath(cap, brush = mosqueBrush)
            drawRect(
                brush = mosqueBrush,
                topLeft = Offset(cx - mw * 0.45f, topY + h * 0.14f),
                size = Size(mw * 0.90f, h - (topY + h * 0.14f))
            )
        }

        fun drawDome(cx: Float, domeW: Float, baseY: Float, peakY: Float) {
            drawLine(
                color = spireColor,
                start = Offset(cx, peakY - h * 0.08f),
                end = Offset(cx, peakY),
                strokeWidth = 1.4.dp.toPx()
            )
            val dome = Path().apply {
                moveTo(cx - domeW * 0.48f, baseY)
                cubicTo(
                    cx - domeW * 0.56f, baseY - (baseY - peakY) * 0.48f,
                    cx - domeW * 0.25f, peakY + (baseY - peakY) * 0.18f,
                    cx, peakY
                )
                cubicTo(
                    cx + domeW * 0.25f, peakY + (baseY - peakY) * 0.18f,
                    cx + domeW * 0.56f, baseY - (baseY - peakY) * 0.48f,
                    cx + domeW * 0.48f, baseY
                )
                close()
            }
            drawPath(dome, brush = mosqueBrush)
        }

        drawSlimMinaret(cx = w * 0.18f, mw = w * 0.075f, topY = h * 0.22f)
        drawSlimMinaret(cx = w * 0.89f, mw = w * 0.075f, topY = h * 0.20f)
        drawDome(cx = w * 0.34f, domeW = w * 0.19f, baseY = h * 0.70f, peakY = h * 0.44f)
        drawDome(cx = w * 0.73f, domeW = w * 0.19f, baseY = h * 0.70f, peakY = h * 0.44f)
        drawDome(cx = w * 0.54f, domeW = w * 0.35f, baseY = h * 0.70f, peakY = h * 0.22f)

        // Crescent over central dome
        val mc = Offset(w * 0.54f, h * 0.10f)
        drawCircle(color = LuxuryBrightGold, radius = 4.2.dp.toPx(), center = mc)
        drawCircle(color = Color(0xFF0A244E), radius = 3.2.dp.toPx(), center = Offset(mc.x + 1.5.dp.toPx(), mc.y - 0.8.dp.toPx()))

        // Mosque facade body + glowing arched windows
        drawRect(
            brush = mosqueBrush,
            topLeft = Offset(w * 0.16f, h * 0.69f),
            size = Size(w * 0.75f, h * 0.31f)
        )
        listOf(0.32f, 0.43f, 0.54f, 0.65f, 0.75f).forEachIndexed { idx, wx ->
            val ww = if (idx == 2) w * 0.055f else w * 0.036f
            val wh = if (idx == 2) h * 0.16f else h * 0.11f
            drawRoundRect(
                color = windowLight,
                topLeft = Offset(w * wx - ww * 0.5f, h * 0.77f),
                size = Size(ww, wh),
                cornerRadius = CornerRadius(ww * 0.5f)
            )
        }
    }
}

/**
 * Wide landscape Madrasa building photo card with integrated dark royal-navy lower quote banner,
 * golden corner wing flourishes, and 4 small slider indicator dots beneath (matching Reference Image 4).
 */
@Composable
fun MadrasaBannerWithQuoteCard(
    profile: MadrasaProfile,
    isAdmin: Boolean,
    quoteIndex: Int,
    onUploadClick: () -> Unit,
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quotes = BengaliNumberUtils.HADITH_QUOTES
    val currentQuote = quotes[quoteIndex % quotes.size]
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    val innerShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 20.dp, bottomEnd = 20.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = Color(0xFF020C21).copy(alpha = 0.55f),
                    spotColor = Color(0xFF010817).copy(alpha = 0.65f)
                )
                .clip(shape)
                .background(Color(0xFF0C2A5E))
                .border(
                    width = 2.6.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF6BA8F2), Color(0xFF2D6CC7), Color(0xFFE2B84A))
                    ),
                    shape = shape
                )
                .padding(1.2.dp)
                .clip(innerShape)
                .border(1.dp, Color(0xFF4C8CE2), innerShape)
        ) {
            // 1. Real Madrasa Photograph (occupies upper frame cleanly above solid navy quote bar)
            if (profile.photoUrl.isNotBlank()) {
                SmartImage(
                    model = profile.photoUrl,
                    contentDescription = "${profile.name} আসল ভবনের ছবি",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                ) {
                    EmptyBuildingPhotoPlaceholder(
                        madrasaName = profile.name,
                        isAdmin = isAdmin,
                        onUploadClick = onUploadClick
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(NavyHeaderTop, NavyHeaderMid)))
                ) {
                    EmptyBuildingPhotoPlaceholder(
                        madrasaName = profile.name,
                        isAdmin = isAdmin,
                        onUploadClick = onUploadClick
                    )
                }
            }

            // Admin photo edit pill neatly tucked in top-right when photo is present
            if (isAdmin && profile.photoUrl.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NavyHeaderTop.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, LuxuryBrightGold.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .testTag("change_madrasa_photo_chip")
                        .clickable { onUploadClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "ছবি পরিবর্তন",
                            tint = LuxuryBrightGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ছবি পরিবর্তন",
                            color = LuxuryBrightGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Solid Opaque Deep Royal Navy Quote Banner with Golden Curved Wing Ribbons
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clickable { onNextQuote() }
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height

                    // Thin crisp fade at very top (0..14%) then 100% solid deep royal navy so text is ultra-sharp
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color(0xFF07285C).copy(alpha = 0.45f),
                            0.14f to Color(0xFF082E6B),
                            0.55f to Color(0xFF05214E),
                            1.0f to Color(0xFF031536)
                        )
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFE0AC2A).copy(alpha = 0.78f),
                                Color(0xFF7BB8FA).copy(alpha = 0.75f),
                                Color(0xFFE0AC2A).copy(alpha = 0.78f)
                            )
                        ),
                        start = Offset(w * 0.05f, 1.dp.toPx()),
                        end = Offset(w * 0.95f, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Left golden curved wing ribbon at bottom-left corner
                    val leftWing = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(w * 0.045f, h * 0.46f, w * 0.095f, h * 0.85f, w * 0.165f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        path = leftWing,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFE580), Color(0xFFF0BA36), Color(0xFFB37D10))
                        )
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(0f, h * 0.28f)
                            quadraticTo(w * 0.055f, h * 0.68f, w * 0.115f, h)
                        },
                        color = Color(0xFF8C5D06).copy(alpha = 0.65f),
                        style = Stroke(width = 1.1.dp.toPx())
                    )

                    // Right golden curved wing ribbon at bottom-right corner
                    val rightWing = Path().apply {
                        moveTo(w, 0f)
                        cubicTo(w * 0.955f, h * 0.46f, w * 0.905f, h * 0.85f, w * 0.835f, h)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = rightWing,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFE580), Color(0xFFF0BA36), Color(0xFFB37D10))
                        )
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(w, h * 0.28f)
                            quadraticTo(w * 0.945f, h * 0.68f, w * 0.885f, h)
                        },
                        color = Color(0xFF8C5D06).copy(alpha = 0.65f),
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 26.dp, end = 26.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "❝",
                        style = TextStyle(
                            color = LuxuryBrightGold,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            shadow = Shadow(
                                color = Color(0xFF021029).copy(alpha = 0.80f),
                                offset = Offset(0.9f, 1.4f),
                                blurRadius = 0.4f
                            )
                        ),
                        modifier = Modifier.align(Alignment.Top)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    AnimatedContent(
                        targetState = currentQuote,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier.weight(1f),
                        label = "integrated_quote_transition"
                    ) { (quoteText, quoteSource) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Extruded3DText(
                                text = quoteText,
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color(0xFFF2F7FE),
                                    fontSize = 11.4.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 15.5.sp
                                ),
                                extrudeColor = Color(0xFF021029),
                                highlightColor = Color.Transparent,
                                shadowColor = Color.Black.copy(alpha = 0.65f),
                                extrudeOffsetX = 0.7.dp,
                                extrudeOffsetY = 1.2.dp,
                                textAlign = TextAlign.Center
                            )
                            Extruded3DText(
                                text = "— $quoteSource —",
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = LuxuryBrightGold,
                                    fontSize = 10.8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                extrudeColor = Color(0xFF021029),
                                highlightColor = Color.Transparent,
                                shadowColor = Color.Black.copy(alpha = 0.65f),
                                extrudeOffsetX = 0.7.dp,
                                extrudeOffsetY = 1.2.dp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 3. Four clean slider indicator dots beneath banner
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dotCount = quotes.size.coerceAtMost(4)
            val activeDot = quoteIndex % dotCount
            for (i in 0 until dotCount) {
                if (i == activeDot) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(LuxuryBrightGold)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .border(1.3.dp, Color(0xFF70ADFA), CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * Sculpted royal-to-sky blue mosque skyline icon for the Collection Progress card header.
 */
@Composable
fun ProgressMosqueIcon(
    modifier: Modifier = Modifier,
    color: Color = NavyPrimaryDark,
    topColor: Color = Color(0xFF2B7DE9),
    midColor: Color = Color(0xFF0E4B9E),
    accentHighlight: Color = Color(0xFF5FA8F8),
    windowColor: Color = Color(0xFFC8E3FF).copy(alpha = 0.85f)
) {
    Canvas(modifier = modifier.size(width = 48.dp, height = 30.dp)) {
        val w = size.width
        val h = size.height
        val mosqueBrush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, color),
            startY = 0f,
            endY = h
        )

        fun minaret(cx: Float, mw: Float, topY: Float) {
            drawLine(color = accentHighlight, start = Offset(cx, topY - h * 0.10f), end = Offset(cx, topY), strokeWidth = 1.2.dp.toPx())
            drawRect(brush = mosqueBrush, topLeft = Offset(cx - mw * 0.45f, topY + h * 0.10f), size = Size(mw * 0.90f, h - topY - h * 0.10f))
            drawCircle(brush = mosqueBrush, radius = mw * 0.58f, center = Offset(cx, topY + h * 0.08f))
            drawCircle(color = accentHighlight, radius = mw * 0.25f, center = Offset(cx, topY - h * 0.08f))
        }

        fun dome(cx: Float, domeW: Float, baseY: Float, peakY: Float) {
            drawLine(color = accentHighlight, start = Offset(cx, peakY - h * 0.10f), end = Offset(cx, peakY), strokeWidth = 1.2.dp.toPx())
            val p = Path().apply {
                moveTo(cx - domeW * 0.5f, baseY)
                cubicTo(cx - domeW * 0.55f, baseY - (baseY - peakY) * 0.5f, cx - domeW * 0.25f, peakY + 2f, cx, peakY)
                cubicTo(cx + domeW * 0.25f, peakY + 2f, cx + domeW * 0.55f, baseY - (baseY - peakY) * 0.5f, cx + domeW * 0.5f, baseY)
                close()
            }
            drawPath(p, brush = mosqueBrush)
        }

        minaret(w * 0.11f, w * 0.075f, h * 0.22f)
        minaret(w * 0.89f, w * 0.075f, h * 0.22f)
        dome(w * 0.29f, w * 0.19f, h * 0.67f, h * 0.41f)
        dome(w * 0.71f, w * 0.19f, h * 0.67f, h * 0.41f)
        dome(w * 0.50f, w * 0.30f, h * 0.65f, h * 0.22f)

        // Crescent moon finial above main dome
        drawCircle(color = accentHighlight, radius = 2.4.dp.toPx(), center = Offset(w * 0.50f, h * 0.08f))
        drawCircle(color = Color(0xFFFDF0CA), radius = 1.8.dp.toPx(), center = Offset(w * 0.515f, h * 0.065f))

        // Base facade with tiny luminous arched windows
        drawRect(brush = mosqueBrush, topLeft = Offset(w * 0.09f, h * 0.64f), size = Size(w * 0.82f, h * 0.36f))
        listOf(0.24f, 0.37f, 0.50f, 0.63f, 0.76f).forEach { wx ->
            val ww = if (wx == 0.50f) w * 0.08f else w * 0.055f
            val wh = if (wx == 0.50f) h * 0.20f else h * 0.15f
            drawRoundRect(
                color = windowColor,
                topLeft = Offset(w * wx - ww * 0.5f, h * 0.74f),
                size = Size(ww, wh),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(ww * 0.5f, ww * 0.5f)
            )
        }
    }
}

/**
 * Legacy card kept for AboutMadrasaSection below the fold.
 */
@Composable
fun MadrasaBuildingPhotoCard(
    profile: MadrasaProfile,
    isAdmin: Boolean,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    showVerifiedBadge: Boolean = false,
    useIslamicArchFrame: Boolean = false
) {
    val madrasaColors = LocalMadrasaColors.current
    val shape = if (useIslamicArchFrame) islamicArchFrameShape() else RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(madrasaColors.headerBg)
            .border(1.5.dp, Color(0xFFBBD7F6), shape)
    ) {
        if (profile.photoUrl.isNotBlank()) {
            SmartImage(
                model = profile.photoUrl,
                contentDescription = "${profile.name} আসল ভবনের ছবি",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            ) {
                EmptyBuildingPhotoPlaceholder(
                    madrasaName = profile.name,
                    isAdmin = isAdmin,
                    onUploadClick = onUploadClick
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showVerifiedBadge) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = madrasaColors.headerBg.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, LuxuryBrightGold.copy(alpha = 0.75f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = LuxuryBrightGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = profile.name,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavyHeaderTop.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, LuxuryGold),
                        modifier = Modifier.clickable { onUploadClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "ছবি পরিবর্তন",
                                tint = LuxuryBrightGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ছবি পরিবর্তন",
                                color = LuxuryBrightGold,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            EmptyBuildingPhotoPlaceholder(
                madrasaName = profile.name,
                isAdmin = isAdmin,
                onUploadClick = onUploadClick
            )
        }
    }
}

@Composable
private fun EmptyBuildingPhotoPlaceholder(
    madrasaName: String,
    isAdmin: Boolean,
    onUploadClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onUploadClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MadrasaCrestLogo(size = 54.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = madrasaName,
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isAdmin) {
                    "এখনই মাদ্রাসার আসল ভবনের ছবি আপলোড করুন"
                } else {
                    "মাদ্রাসার আসল ভবনের ছবি এখনো যুক্ত করা হয়নি"
                },
                color = Color(0xFFD8E7FB),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LuxuryBrightGold.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, LuxuryGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = null,
                        tint = LuxuryBrightGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAdmin) "আসল ছবি আপলোড করুন" else "অ্যাডমিন সেটিংস থেকে ছবি দিন",
                        color = LuxuryBrightGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Stacked golden coins visual with ₹ Rupee medallion for the Financial Dashboard Card.
 */
@Composable
fun StackedCoinsVisual(modifier: Modifier = Modifier) {
    val goldSpecular = Color(0xFFFFF5B8)
    val goldBright = LuxuryBrightGold
    val goldMid = LuxuryGold
    val goldDark = Color(0xFF9C6D0A)

    Box(modifier = modifier.size(56.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            for (i in 0..3) {
                val topY = h * (0.64f - i * 0.11f)
                drawOval(
                    color = goldDark,
                    topLeft = Offset(w * 0.05f, topY + h * 0.045f),
                    size = Size(w * 0.45f, h * 0.15f)
                )
                drawOval(
                    brush = Brush.horizontalGradient(listOf(goldMid, goldSpecular, goldBright)),
                    topLeft = Offset(w * 0.05f, topY),
                    size = Size(w * 0.45f, h * 0.15f)
                )
                drawOval(
                    color = goldSpecular,
                    topLeft = Offset(w * 0.05f, topY),
                    size = Size(w * 0.45f, h * 0.15f),
                    style = Stroke(width = 1.3f)
                )
            }

            for (i in 0..2) {
                val topY = h * (0.50f - i * 0.11f)
                drawOval(
                    color = goldDark,
                    topLeft = Offset(w * 0.42f, topY + h * 0.045f),
                    size = Size(w * 0.43f, h * 0.145f)
                )
                drawOval(
                    brush = Brush.horizontalGradient(listOf(goldMid, goldSpecular, goldBright)),
                    topLeft = Offset(w * 0.42f, topY),
                    size = Size(w * 0.43f, h * 0.145f)
                )
                drawOval(
                    color = goldSpecular,
                    topLeft = Offset(w * 0.42f, topY),
                    size = Size(w * 0.43f, h * 0.145f),
                    style = Stroke(width = 1.3f)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(27.dp)
                .shadow(elevation = 4.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFF5B8), LuxuryBrightGold, LuxuryDeepGold)
                    )
                )
                .border(1.3.dp, Color(0xFFFFFBEB), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "₹",
                color = NavyDeepText,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
