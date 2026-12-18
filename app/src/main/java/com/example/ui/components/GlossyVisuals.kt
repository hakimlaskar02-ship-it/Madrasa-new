package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionJetBlack
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldGlow
import com.example.ui.theme.LuxuryRadialCenterGreen
import com.example.ui.theme.LuxuryRadialEdgeGreen
import com.example.ui.theme.LuxuryRadialMidGreen
import com.example.ui.theme.NavyHeaderMid
import com.example.ui.theme.NavyHeaderTop

/**
 * Rich icy-blue & soft white background with gentle sky-blue ambient lighting
 * and subtle Islamic geometric lattice pattern (matching Reference Image 2 styling).
 */
@Composable
fun IslamicEmeraldRadialBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val madrasaColors = LocalMadrasaColors.current
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (madrasaColors.isDark) {
                val center = Offset(w * 0.5f, h * 0.30f)
                val radius = maxOf(w, h) * 0.85f
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to LuxuryRadialCenterGreen,
                        0.50f to LuxuryRadialMidGreen,
                        1.0f to LuxuryRadialEdgeGreen,
                        center = center,
                        radius = radius
                    )
                )
                val step = (w * 0.16f).coerceAtLeast(48f)
                val lineColor = madrasaColors.mintAccent.copy(alpha = 0.10f)
                var y = 0f
                while (y < h + step) {
                    var x = 0f
                    while (x < w + step) {
                        val half = step * 0.5f
                        val diamond = Path().apply {
                            moveTo(x, y - half)
                            lineTo(x + half, y)
                            lineTo(x, y + half)
                            lineTo(x - half, y)
                            close()
                        }
                        drawPath(diamond, color = lineColor, style = Stroke(width = 1.0f))
                        x += step
                    }
                    y += step
                }
            } else {
                // Rich deep Royal Sapphire gradient backdrop with luminous blue geometric accents
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to madrasaColors.canvasBgTop,
                        0.32f to Color(0xFF123670),
                        0.70f to Color(0xFF0D2B5C),
                        1.0f to madrasaColors.canvasBgBottom
                    )
                )

                // Soft sapphire ambient radial lighting behind upper & mid dashboard
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2974DC).copy(alpha = 0.22f),
                            Color(0xFF1B57B5).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.22f),
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.5f, h * 0.22f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1D5BBF).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.68f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.5f, h * 0.68f)
                )

                // Subtle Islamic geometric lattice & star-diamond texture across dark sapphire canvas
                val step = (w * 0.135f).coerceAtLeast(44f)
                val diamondColor = Color(0xFF4E94F0).copy(alpha = 0.13f)
                val innerSquareColor = Color(0xFF70ADFA).copy(alpha = 0.09f)
                var y = 0f
                while (y < h + step) {
                    var x = 0f
                    while (x < w + step) {
                        val half = step * 0.5f
                        val diamond = Path().apply {
                            moveTo(x, y - half)
                            lineTo(x + half, y)
                            lineTo(x, y + half)
                            lineTo(x - half, y)
                            close()
                        }
                        drawPath(diamond, color = diamondColor, style = Stroke(width = 0.9.dp.toPx()))
                        drawRect(
                            color = innerSquareColor,
                            topLeft = Offset(x - half * 0.56f, y - half * 0.56f),
                            size = Size(step * 0.56f, step * 0.56f),
                            style = Stroke(width = 0.7.dp.toPx())
                        )
                        x += step
                    }
                    y += step
                }
            }
        }
        content()
    }
}

/**
 * Premium icy-blue layered card with soft white-to-ice-blue gradient,
 * delicate blue-silver border, balanced specular highlights, and realistic soft shadows.
 */
@Composable
fun GlossyGlowingCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    showTopBottomFlares: Boolean = true,
    showDiagonalGlassShine: Boolean = false,
    customBackgroundColors: List<Color>? = null,
    customBorderColors: List<Color>? = null,
    customShadowColor: Color? = null,
    elevation: Dp = 10.dp,
    showBottomBevel: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val madrasaColors = LocalMadrasaColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val useCustomColors = !madrasaColors.isDark && customBackgroundColors != null && customBackgroundColors.size >= 2

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = when {
                    madrasaColors.isDark -> Color.Black.copy(alpha = 0.70f)
                    customShadowColor != null -> customShadowColor.copy(alpha = 0.45f)
                    else -> Color(0xFF020C21).copy(alpha = 0.52f)
                },
                spotColor = when {
                    madrasaColors.isDark -> Color.Black.copy(alpha = 0.80f)
                    customShadowColor != null -> customShadowColor.copy(alpha = 0.62f)
                    else -> Color(0xFF010817).copy(alpha = 0.65f)
                }
            )
            .clip(shape)
            .background(
                when {
                    madrasaColors.isDark -> Brush.linearGradient(
                        0.0f to madrasaColors.cardBgSecondary,
                        0.60f to madrasaColors.cardBg,
                        1.0f to madrasaColors.canvasBgBottom,
                        start = Offset(0f, 0f),
                        end = Offset(820f, 580f)
                    )
                    useCustomColors -> Brush.linearGradient(
                        colors = customBackgroundColors!!,
                        start = Offset(0f, 0f),
                        end = Offset(780f, 560f)
                    )
                    else -> Brush.linearGradient(
                        0.0f to Color(0xFF184894),
                        0.50f to Color(0xFF113672),
                        1.0f to Color(0xFF0A2452),
                        start = Offset(0f, 0f),
                        end = Offset(720f, 540f)
                    )
                }
            )
            .border(
                width = if (madrasaColors.isDark) 1.5.dp else if (useCustomColors) 1.35.dp else 1.3.dp,
                brush = when {
                    madrasaColors.isDark -> Brush.verticalGradient(
                        colors = listOf(Color(0xFFF3D778), LuxuryGold, Color(0xFFC5992C))
                    )
                    customBorderColors != null && customBorderColors.size >= 2 -> Brush.verticalGradient(
                        colors = customBorderColors
                    )
                    else -> Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6AAAF7),
                            Color(0xFF3674CE),
                            Color(0xFF1C4F9E)
                        )
                    )
                },
                shape = shape
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            if (madrasaColors.isDark) {
                if (showDiagonalGlassShine) {
                    val shinePath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.44f, 0f)
                        lineTo(w * 0.14f, h * 0.56f)
                        lineTo(0f, h * 0.34f)
                        close()
                    }
                    drawPath(
                        path = shinePath,
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                            start = Offset(0f, 0f),
                            end = Offset(w * 0.35f, h * 0.45f)
                        )
                    )
                }

                if (showTopBottomFlares) {
                    val flareWidth = w * 0.42f
                    val cx = w * 0.5f
                    val leftX = cx - flareWidth * 0.5f
                    val rightX = cx + flareWidth * 0.5f
                    val glintBrush = Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.26f to LuxuryGoldGlow,
                        0.50f to Color.White,
                        0.74f to LuxuryGoldGlow,
                        1.0f to Color.Transparent,
                        startX = leftX,
                        endX = rightX
                    )
                    val topY = 0.9.dp.toPx()
                    val bottomY = h - 0.9.dp.toPx()
                    drawLine(brush = glintBrush, start = Offset(leftX, topY), end = Offset(rightX, topY), strokeWidth = 2.dp.toPx())
                    drawLine(brush = glintBrush, start = Offset(leftX, bottomY), end = Offset(rightX, bottomY), strokeWidth = 2.dp.toPx())
                }
            } else {
                // Layered 3D sheen & crisp top/bottom bevel rims
                val topSheen = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.52f, 0f)
                    lineTo(w * 0.18f, h * 0.55f)
                    lineTo(0f, h * 0.32f)
                    close()
                }
                drawPath(
                    path = topSheen,
                    brush = Brush.linearGradient(
                        colors = if (useCustomColors) {
                            listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent
                            )
                        } else {
                            listOf(
                                Color(0xFF69AAFA).copy(alpha = 0.16f),
                                Color(0xFF3E83E0).copy(alpha = 0.06f),
                                Color.Transparent
                            )
                        },
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.4f, h * 0.5f)
                    )
                )

                // Soft ambient corner tint in bottom-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (customShadowColor ?: Color(0xFF04132C)).copy(alpha = if (useCustomColors) 0.20f else 0.36f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.88f, h * 0.88f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(w * 0.88f, h * 0.88f)
                )

                // Delicate top inner highlight & crisp 3D bottom bevel edge depth
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (useCustomColors) 0.22f else 0.10f),
                            Color.White.copy(alpha = if (useCustomColors) 0.65f else 0.32f),
                            Color.White.copy(alpha = if (useCustomColors) 0.22f else 0.10f)
                        )
                    ),
                    start = Offset(16.dp.toPx(), 1.3.dp.toPx()),
                    end = Offset(w - 16.dp.toPx(), 1.3.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = if (showBottomBevel) {
                            listOf(
                                Color.Black.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.34f),
                                Color.Black.copy(alpha = 0.14f)
                            )
                        } else {
                            listOf(
                                Color.Black.copy(alpha = 0.10f),
                                Color.Black.copy(alpha = 0.30f),
                                Color.Black.copy(alpha = 0.10f)
                            )
                        }
                    ),
                    start = Offset(10.dp.toPx(), h - 1.5.dp.toPx()),
                    end = Offset(w - 10.dp.toPx(), h - 1.5.dp.toPx()),
                    strokeWidth = if (showBottomBevel) 2.4.dp.toPx() else 1.6.dp.toPx()
                )
            }
        }
        content()
    }
}

/**
 * Circular Royal Navy icon button with crisp metallic gold border and white icon.
 */
@Composable
fun GlossyCircleIconBadge(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    iconSize: Dp = 19.dp,
    highlighted: Boolean = false,
    tint: Color = Color.White
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 7.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color(0xFF041636).copy(alpha = 0.55f),
                spotColor = Color(0xFF020F28).copy(alpha = 0.72f)
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (highlighted) {
                        listOf(Color(0xFF2874DB), Color(0xFF104998), NavyHeaderTop)
                    } else {
                        listOf(Color(0xFF1B5CB4), NavyHeaderMid, Color(0xFF041B44))
                    },
                    center = Offset(24f, 18f),
                    radius = 90f
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF4BC), LuxuryBrightGold, Color(0xFFB57F12))
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                    startY = 0f,
                    endY = this.size.height * 0.48f
                ),
                radius = this.size.minDimension * 0.42f,
                center = Offset(this.size.width * 0.5f, this.size.height * 0.46f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Rich 3D Gradient Action Card preserving original Green (QR) and Purple (Members) colors
 * with realistic soft shadow, top highlight rim, subtle diagonal sheen, and lower 3D lip.
 */
@Composable
fun VibrantGradientActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                clip = false,
                ambientColor = gradientColors.last().copy(alpha = 0.48f),
                spotColor = gradientColors.last().copy(alpha = 0.62f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        gradientColors.first(),
                        gradientColors.first().copy(alpha = 0.94f),
                        gradientColors.last()
                    )
                )
            )
            .border(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.65f), borderColor.copy(alpha = 0.85f), gradientColors.last())
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val sheen = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.48f, 0f)
                lineTo(w * 0.18f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = sheen,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.4f, h)
                )
            )
            // Top inner light highlight
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.78f),
                        Color.White.copy(alpha = 0.22f)
                    )
                ),
                start = Offset(12.dp.toPx(), 1.2.dp.toPx()),
                end = Offset(w - 12.dp.toPx(), 1.2.dp.toPx()),
                strokeWidth = 1.1.dp.toPx()
            )
            // Subtle darker 3D lower bevel rim
            drawLine(
                color = Color.Black.copy(alpha = 0.22f),
                start = Offset(6.dp.toPx(), h - 1.5.dp.toPx()),
                end = Offset(w - 6.dp.toPx(), h - 1.5.dp.toPx()),
                strokeWidth = 2.4.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                val darkExtrude = gradientColors.last().copy(alpha = 0.92f)
                Extruded3DText(
                    text = title,
                    style = TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    extrudeColor = darkExtrude,
                    highlightColor = Color.Transparent,
                    shadowColor = Color.Black.copy(alpha = 0.45f),
                    extrudeOffsetX = 0.75.dp,
                    extrudeOffsetY = 1.15.dp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        color = Color.White,
                        fontSize = 9.6.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.55f),
                            offset = Offset(0.8f, 1.3f),
                            blurRadius = 0.4f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.95f),
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * Ultra-crisp HD 3D extruded typography for Bengali & English headings, financial amounts,
 * and banner/pill labels: uses a razor-sharp 3D bevel step with minimal blur so every character
 * and matra stays pin-sharp HD without ghostly halos.
 */
@Composable
fun Extruded3DText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    extrudeColor: Color = Color(0xFF6B9FE0),
    highlightColor: Color = Color.Transparent,
    shadowColor: Color = Color(0xFF06204A).copy(alpha = 0.30f),
    extrudeOffsetX: Dp = 0.8.dp,
    extrudeOffsetY: Dp = 1.1.dp,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Box(modifier = modifier) {
        Text(
            text = text,
            style = style.copy(
                color = extrudeColor,
                shadow = Shadow(
                    color = shadowColor,
                    offset = Offset(1.0f, 1.6f),
                    blurRadius = 0.5f
                )
            ),
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            modifier = Modifier.offset(x = extrudeOffsetX.coerceAtMost(0.85.dp), y = extrudeOffsetY.coerceAtMost(1.2.dp))
        )
        Text(
            text = text,
            style = style.copy(shadow = null),
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

/**
 * Ultra-crisp HD 3D extruded variant for AnnotatedString (used for large ₹ financial amounts).
 */
@Composable
fun Extruded3DAnnotatedText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(fontFamily = HindSiliguriFontFamily),
    extrudeColor: Color = Color(0xFF6B9FE0),
    highlightColor: Color = Color.Transparent,
    shadowColor: Color = Color(0xFF06204A).copy(alpha = 0.34f),
    extrudeOffsetX: Dp = 0.9.dp,
    extrudeOffsetY: Dp = 1.3.dp,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val recoloredBevel = buildAnnotatedString {
        append(text.text)
        text.spanStyles.forEach { range ->
            addStyle(
                range.item.copy(color = extrudeColor, shadow = null),
                range.start,
                range.end
            )
        }
    }

    Box(modifier = modifier) {
        Text(
            text = recoloredBevel,
            style = style.copy(
                shadow = Shadow(
                    color = shadowColor,
                    offset = Offset(1.2f, 1.8f),
                    blurRadius = 0.5f
                )
            ),
            maxLines = maxLines,
            overflow = overflow,
            modifier = Modifier.offset(x = extrudeOffsetX.coerceAtMost(0.95.dp), y = extrudeOffsetY.coerceAtMost(1.35.dp))
        )
        Text(
            text = text,
            style = style.copy(shadow = null),
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

@Composable
fun Glossy3DActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    borderColor: Color,
    iconBgColors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(17.dp)
    Box(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(Brush.verticalGradient(gradientColors))
            .border(width = 1.2.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(iconBgColors))
                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ActionJetBlack,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(7.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        color = ActionJetBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        color = ActionJetBlack.copy(alpha = 0.92f),
                        fontSize = 9.8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = ActionJetBlack,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * Clean circular directional arrow indicator with subtle top highlight and realistic shadow.
 */
@Composable
fun Glossy3DArrowCircle(
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(33.dp)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = bottomColor.copy(alpha = 0.55f),
                spotColor = bottomColor.copy(alpha = 0.68f)
            )
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.72f), bottomColor.copy(alpha = 0.85f))
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.48f
                ),
                radius = size.minDimension * 0.38f,
                center = Offset(size.width * 0.5f, size.height * 0.36f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}
