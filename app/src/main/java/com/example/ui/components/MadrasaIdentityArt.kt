package com.example.ui.components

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.util.SmartImage
import com.example.ui.viewmodel.MadrasaProfile

/**
 * Custom Islamic pointed / scalloped arch top frame matching Reference Image 1.
 */
fun islamicArchFrameShape(): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cornerRadius = h * 0.12f
    val shoulderY = h * 0.28f

    moveTo(0f, shoulderY)
    // Left gentle Islamic arch curve sweeping toward the top arch
    cubicTo(
        x1 = w * 0.03f, y1 = h * 0.09f,
        x2 = w * 0.22f, y2 = h * 0.02f,
        x3 = w * 0.50f, y3 = 0f
    )
    // Right symmetric arch curve
    cubicTo(
        x1 = w * 0.78f, y1 = h * 0.02f,
        x2 = w * 0.97f, y2 = h * 0.09f,
        x3 = w, y3 = shoulderY
    )
    lineTo(w, h - cornerRadius)
    quadraticTo(w, h, w - cornerRadius, h)
    lineTo(cornerRadius, h)
    quadraticTo(0f, h, 0f, h - cornerRadius)
    close()
}

private fun buildArchBorderPath(w: Float, h: Float): Path {
    val cornerRadius = h * 0.12f
    val shoulderY = h * 0.28f
    return Path().apply {
        moveTo(0f, shoulderY)
        cubicTo(w * 0.03f, h * 0.09f, w * 0.22f, h * 0.02f, w * 0.50f, 0f)
        cubicTo(w * 0.78f, h * 0.02f, w * 0.97f, h * 0.09f, w, shoulderY)
        lineTo(w, h - cornerRadius)
        quadraticTo(w, h, w - cornerRadius, h)
        lineTo(cornerRadius, h)
        quadraticTo(0f, h, 0f, h - cornerRadius)
        close()
    }
}

/**
 * Custom golden institutional crest emblem (open book + Islamic arch + crescent).
 */
@Composable
fun MadrasaCrestLogo(
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    accentColor: Color = LocalMadrasaColors.current.headerAccent,
    innerBgColor: Color = LocalMadrasaColors.current.headerBg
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
        drawPath(path = archPath, color = innerBgColor.copy(alpha = 0.92f))
        drawPath(
            path = archPath,
            color = accentColor,
            style = Stroke(width = w * 0.048f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val domePath = Path().apply {
            moveTo(w * 0.34f, h * 0.62f)
            lineTo(w * 0.34f, h * 0.47f)
            quadraticTo(w * 0.50f, h * 0.28f, w * 0.66f, h * 0.47f)
            lineTo(w * 0.66f, h * 0.62f)
            close()
        }
        drawPath(path = domePath, color = Color(0xFFF5F8F3).copy(alpha = 0.94f))

        drawRect(
            color = Color(0xFFF5F8F3).copy(alpha = 0.88f),
            topLeft = Offset(w * 0.25f, h * 0.38f),
            size = Size(w * 0.055f, h * 0.25f)
        )
        drawRect(
            color = Color(0xFFF5F8F3).copy(alpha = 0.88f),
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
        drawPath(path = leftBook, color = accentColor.copy(alpha = 0.96f))
        drawPath(path = rightBook, color = accentColor.copy(alpha = 0.84f))
    }
}

/**
 * Header thumbnail showing real Madrasa building photo when uploaded,
 * or the institutional crest logo when not yet uploaded.
 */
@Composable
fun MadrasaHeaderIdentityBadge(
    photoUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val madrasaColors = LocalMadrasaColors.current
    if (photoUrl.isNotBlank()) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, madrasaColors.headerAccent, RoundedCornerShape(14.dp))
                .background(madrasaColors.headerBg)
        ) {
            SmartImage(
                model = photoUrl,
                contentDescription = "আল আজগার সিদ্দিকিয়া মাদ্রাসা",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            ) {
                MadrasaCrestLogo(size = size)
            }
        }
    } else {
        MadrasaCrestLogo(
            modifier = modifier,
            size = size,
            accentColor = madrasaColors.headerAccent,
            innerBgColor = madrasaColors.headerBg
        )
    }
}

/**
 * Delicate Islamic geometric lattice & warm glowing hanging golden lanterns.
 */
@Composable
fun IslamicHeaderOrnamentOverlay(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalMadrasaColors.current.headerAccent
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle Islamic diamond lattice background
        val gridAlpha = 0.055f
        val step = w * 0.11f
        var x = -h
        while (x < w + h) {
            drawLine(
                color = accentColor.copy(alpha = gridAlpha),
                start = Offset(x, 0f),
                end = Offset(x + h * 0.55f, h * 0.55f),
                strokeWidth = 1.2f
            )
            drawLine(
                color = accentColor.copy(alpha = gridAlpha),
                start = Offset(x + h * 0.55f, 0f),
                end = Offset(x, h * 0.55f),
                strokeWidth = 1.2f
            )
            x += step
        }

        fun drawLantern(cx: Float, cordBottomY: Float, scale: Float) {
            drawLine(
                color = accentColor.copy(alpha = 0.72f),
                start = Offset(cx, 0f),
                end = Offset(cx, cordBottomY),
                strokeWidth = 2.2f
            )
            val lw = 19f * scale
            val lh = 30f * scale
            // Soft outer warm glow halo
            drawCircle(
                color = accentColor.copy(alpha = 0.14f),
                radius = lw * 1.9f,
                center = Offset(cx, cordBottomY + lh * 0.55f)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.25f),
                radius = lw * 1.15f,
                center = Offset(cx, cordBottomY + lh * 0.55f)
            )
            val body = Path().apply {
                moveTo(cx, cordBottomY)
                lineTo(cx + lw * 0.45f, cordBottomY + lh * 0.25f)
                lineTo(cx + lw * 0.36f, cordBottomY + lh * 0.80f)
                lineTo(cx, cordBottomY + lh)
                lineTo(cx - lw * 0.36f, cordBottomY + lh * 0.80f)
                lineTo(cx - lw * 0.45f, cordBottomY + lh * 0.25f)
                close()
            }
            drawPath(path = body, color = accentColor.copy(alpha = 0.88f))
            drawPath(
                path = body,
                color = Color(0xFFFFFBEB),
                style = Stroke(width = 1.4f)
            )
        }

        drawLantern(cx = w * 0.068f, cordBottomY = h * 0.20f, scale = 0.95f)
        drawLantern(cx = w * 0.932f, cordBottomY = h * 0.19f, scale = 1.0f)
    }
}

/**
 * Displays the actual uploaded Madrasa building photo inside an Islamic Arch frame
 * with golden border and dark emerald corner shading, matching Reference Image 1.
 * NEVER uses a fake generated building or generic mosque stock image.
 */
@Composable
fun MadrasaBuildingPhotoCard(
    profile: MadrasaProfile,
    isAdmin: Boolean,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 198.dp,
    showVerifiedBadge: Boolean = false,
    useIslamicArchFrame: Boolean = true
) {
    val madrasaColors = LocalMadrasaColors.current
    val shape = if (useIslamicArchFrame) {
        islamicArchFrameShape()
    } else {
        RoundedCornerShape(20.dp)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        madrasaColors.headerBgSecondary,
                        madrasaColors.headerBg
                    )
                )
            )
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

            // Subtle dark emerald top & bottom vignette keeping building crisp & bright
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to madrasaColors.headerBg.copy(alpha = 0.24f),
                            0.25f to Color.Transparent,
                            0.78f to Color.Transparent,
                            1.0f to madrasaColors.headerBg.copy(alpha = 0.55f)
                        )
                    )
            )

            // Bottom verified strip or admin edit pill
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
                        color = madrasaColors.headerBg.copy(alpha = 0.78f),
                        border = BorderStroke(0.8.dp, madrasaColors.headerAccent.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = madrasaColors.headerAccent,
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
                        color = Color.Black.copy(alpha = 0.65f),
                        border = BorderStroke(0.8.dp, madrasaColors.headerAccent.copy(alpha = 0.75f)),
                        modifier = Modifier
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
                                tint = madrasaColors.headerAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ছবি পরিবর্তন",
                                color = madrasaColors.headerAccent,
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

        // Crisp glowing Luxury Gold border rim drawn directly along the arch/rounded outline
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val borderBrush = Brush.verticalGradient(
                colors = listOf(
                    LuxuryBrightGold.copy(alpha = 0.92f),
                    LuxuryGold.copy(alpha = 0.65f),
                    LuxuryGold.copy(alpha = 0.38f)
                )
            )
            if (useIslamicArchFrame) {
                drawPath(
                    path = buildArchBorderPath(w, h),
                    brush = borderBrush,
                    style = Stroke(width = 3.2f)
                )
            } else {
                drawRoundRect(
                    brush = borderBrush,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
                    style = Stroke(width = 2.8f)
                )
            }
        }
    }
}

@Composable
private fun EmptyBuildingPhotoPlaceholder(
    madrasaName: String,
    isAdmin: Boolean,
    onUploadClick: () -> Unit
) {
    val madrasaColors = LocalMadrasaColors.current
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
            MadrasaCrestLogo(size = 56.dp)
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
                color = madrasaColors.headerSubtext.copy(alpha = 0.88f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = madrasaColors.headerAccent.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, madrasaColors.headerAccent.copy(alpha = 0.75f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = null,
                        tint = madrasaColors.headerAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAdmin) "আসল ছবি আপলোড করুন" else "অ্যাডমিন সেটিংস থেকে ছবি দিন",
                        color = madrasaColors.headerAccent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Stacked golden coins visual with ₹ medallion for the Balance Hero Card.
 */
@Composable
fun StackedCoinsVisual(modifier: Modifier = Modifier) {
    val goldBright = LuxuryBrightGold
    val goldMid = LuxuryGold
    val goldDark = Color(0xFF9E7818)

    Box(modifier = modifier.size(58.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            for (i in 0..3) {
                val topY = h * (0.64f - i * 0.11f)
                drawOval(
                    color = goldDark,
                    topLeft = Offset(w * 0.08f, topY + h * 0.04f),
                    size = Size(w * 0.44f, h * 0.15f)
                )
                drawOval(
                    color = goldMid,
                    topLeft = Offset(w * 0.08f, topY),
                    size = Size(w * 0.44f, h * 0.15f)
                )
                drawOval(
                    color = goldBright,
                    topLeft = Offset(w * 0.08f, topY),
                    size = Size(w * 0.44f, h * 0.15f),
                    style = Stroke(width = 1.5f)
                )
            }

            for (i in 0..1) {
                val topY = h * (0.48f - i * 0.11f)
                drawOval(
                    color = goldDark,
                    topLeft = Offset(w * 0.44f, topY + h * 0.04f),
                    size = Size(w * 0.42f, h * 0.14f)
                )
                drawOval(
                    color = goldMid,
                    topLeft = Offset(w * 0.44f, topY),
                    size = Size(w * 0.42f, h * 0.14f)
                )
                drawOval(
                    color = goldBright,
                    topLeft = Offset(w * 0.44f, topY),
                    size = Size(w * 0.42f, h * 0.14f),
                    style = Stroke(width = 1.5f)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(LuxuryBrightGold, LuxuryGold)
                    )
                )
                .border(1.5.dp, Color(0xFFFFFBEB), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "₹",
                color = LuxuryForestGreen,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Subtle glowing mosque & minaret silhouette inside the Balance Hero Card.
 */
@Composable
fun MosqueSkylineWatermark(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF45D6A0).copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.25f),
            size = Size(w * 0.055f, h * 0.75f)
        )
        drawCircle(color = tint, radius = w * 0.032f, center = Offset(w * 0.207f, h * 0.23f))

        val dome = Path().apply {
            moveTo(w * 0.30f, h)
            lineTo(w * 0.30f, h * 0.48f)
            quadraticTo(w * 0.54f, h * 0.06f, w * 0.78f, h * 0.48f)
            lineTo(w * 0.78f, h)
            close()
        }
        drawPath(path = dome, color = tint)

        drawRect(
            color = tint,
            topLeft = Offset(w * 0.84f, h * 0.20f),
            size = Size(w * 0.06f, h * 0.80f)
        )
        drawCircle(color = tint, radius = w * 0.035f, center = Offset(w * 0.87f, h * 0.18f))

        // Golden crescent moon
        drawCircle(
            color = LuxuryBrightGold.copy(alpha = 0.55f),
            radius = w * 0.048f,
            center = Offset(w * 0.54f, h * 0.16f)
        )
        drawCircle(
            color = Color(0xFF002719),
            radius = w * 0.038f,
            center = Offset(w * 0.56f, h * 0.145f)
        )
    }
}
