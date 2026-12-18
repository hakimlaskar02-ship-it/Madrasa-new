package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.IcyCardBorder
import com.example.ui.theme.IcyPillBg
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.NavyDeepText
import com.example.ui.theme.NavyHeaderMid
import com.example.ui.theme.NavyMutedText
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.sin

/**
 * Financial Dashboard Card matching Reference Image 4:
 * - Overlapping dark navy pill tab centered across top border
 * - Left stacked gold coins with ₹ medallion + Bold Deep Navy ₹ balance + Right icy-blue "বিস্তারিত দেখুন →" pill
 * - Subtle horizontal divider & 2 monthly metrics (green arrow down / red arrow up) split by vertical divider
 */
@Composable
fun BalanceHeroCard(
    currentBalance: Long,
    thisMonthCollection: Long,
    thisMonthExpenses: Long,
    modifier: Modifier = Modifier,
    onDetailsClick: () -> Unit = {}
) {
    val animatedBalance by animateIntAsState(
        targetValue = currentBalance.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "animated_balance"
    )
    val animatedCollection by animateIntAsState(
        targetValue = thisMonthCollection.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "animated_collection"
    )
    val animatedExpense by animateIntAsState(
        targetValue = thisMonthExpenses.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "animated_expense"
    )

    val zoomTransition = rememberInfiniteTransition(label = "balance_zoom_transition")
    val balanceZoomScale by zoomTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3400
                1.00f at 0
                1.00f at 250
                1.17f at 650 using FastOutSlowInEasing
                1.17f at 980
                1.00f at 1420 using FastOutSlowInEasing
                1.00f at 3400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "balance_zoom_scale"
    )

    val balanceDigits = BengaliNumberUtils.formatEnglishNumber(animatedBalance.toLong())
    val balanceAnnotated = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = Color(0xFFFFE270),
                fontSize = 24.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        ) {
            append("₹ ")
        }
        withStyle(
            SpanStyle(
                color = Color.White,
                fontSize = 24.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        ) {
            append(balanceDigits)
        }
        withStyle(
            SpanStyle(
                color = Color(0xFFEAF3FF),
                fontSize = 18.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        ) {
            append(" টাকা")
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        // Card body offset down so metallic gold pill tab overlaps its top border
        GlossyGlowingCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            cornerRadius = 22.dp,
            showTopBottomFlares = false,
            customBackgroundColors = listOf(
                Color(0xFF0E4A9E),
                Color(0xFF1760C2),
                Color(0xFF082E6B)
            ),
            customBorderColors = listOf(
                Color(0xFFFFEA9F),
                Color(0xFF6BA8F2),
                Color(0xFFD49D22)
            ),
            customShadowColor = Color(0xFF062354),
            elevation = 12.dp,
            showBottomBevel = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 11.dp, start = 12.dp, end = 12.dp)
            ) {
                // Main Balance Row: Coins + ₹ Amount + 3D Metallic Gold "বিস্তারিত দেখুন →" pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StackedCoinsVisual(modifier = Modifier.size(46.dp))

                    Spacer(modifier = Modifier.width(7.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .zIndex(2f)
                            .graphicsLayer {
                                scaleX = balanceZoomScale
                                scaleY = balanceZoomScale
                                transformOrigin = TransformOrigin(0.42f, 0.5f)
                            }
                    ) {
                        Extruded3DAnnotatedText(
                            text = balanceAnnotated,
                            style = TextStyle(fontFamily = HindSiliguriFontFamily),
                            extrudeColor = Color(0xFF031430),
                            shadowColor = Color.Black.copy(alpha = 0.55f),
                            extrudeOffsetX = 0.85.dp,
                            extrudeOffsetY = 1.25.dp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF8D2), Color(0xFFB87A08))
                            )
                        ),
                        modifier = Modifier
                            .shadow(
                                elevation = 7.dp,
                                shape = RoundedCornerShape(18.dp),
                                clip = false,
                                ambientColor = Color(0xFF031430).copy(alpha = 0.55f),
                                spotColor = Color(0xFF020F28).copy(alpha = 0.65f)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFFEE9E), Color(0xFFF5BE35), Color(0xFFD48F0D))
                                )
                            )
                            .clickable(onClick = onDetailsClick)
                            .testTag("balance_details_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                tint = Color(0xFF041A3E),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "বিস্তারিত দেখুন",
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color(0xFF041A3E),
                                    fontSize = 11.2.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    shadow = Shadow(
                                        color = Color(0xFFFFF4C2).copy(alpha = 0.65f),
                                        offset = Offset(0f, 0.8f),
                                        blurRadius = 0.0f
                                    )
                                )
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF041A3E),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Recessed 3D Navy-Sapphire Glass Sub-Panel for Monthly Collection & Expense
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF06214D).copy(alpha = 0.72f),
                                    Color(0xFF0A3370).copy(alpha = 0.65f)
                                )
                            )
                        )
                        .border(
                            width = 0.9.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF5A9BEE).copy(alpha = 0.45f),
                                    Color(0xFF9AC8FF).copy(alpha = 0.28f)
                                )
                            ),
                            shape = RoundedCornerShape(15.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glossy3DArrowCircle(
                            icon = Icons.Default.ArrowDownward,
                            topColor = SuccessGreen,
                            bottomColor = Color(0xFF0B9341)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "চলতি মাসে মোট জমা",
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color(0xFFD0E7FF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.45f),
                                        offset = Offset(0.5f, 0.9f),
                                        blurRadius = 0.3f
                                    )
                                )
                            )
                            Extruded3DText(
                                text = BengaliNumberUtils.formatRupeeTaka(animatedCollection),
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color(0xFF9CF8C4),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                extrudeColor = Color(0xFF031430),
                                shadowColor = Color.Black.copy(alpha = 0.48f),
                                extrudeOffsetX = 0.75.dp,
                                extrudeOffsetY = 1.1.dp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(Color(0xFF63A4F5).copy(alpha = 0.42f))
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glossy3DArrowCircle(
                            icon = Icons.Default.ArrowUpward,
                            topColor = DangerRed,
                            bottomColor = Color(0xFFC91818)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "চলতি মাসে মোট ব্যয়",
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color(0xFFD0E7FF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.45f),
                                        offset = Offset(0.5f, 0.9f),
                                        blurRadius = 0.3f
                                    )
                                )
                            )
                            Extruded3DText(
                                text = BengaliNumberUtils.formatRupeeTaka(animatedExpense),
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                extrudeColor = Color(0xFF031430),
                                shadowColor = Color.Black.copy(alpha = 0.48f),
                                extrudeOffsetX = 0.75.dp,
                                extrudeOffsetY = 1.1.dp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Overlapping 3D Metallic Gold Pill Heading Tab centered on top border
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .shadow(
                    elevation = 9.dp,
                    shape = RoundedCornerShape(22.dp),
                    clip = false,
                    ambientColor = Color(0xFF031430).copy(alpha = 0.55f),
                    spotColor = Color(0xFF020F28).copy(alpha = 0.70f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFF2A6), Color(0xFFF2BE34), Color(0xFFC88A0C))
                    )
                )
                .border(
                    width = 1.15.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFFBE2),
                            Color(0xFFA86F05)
                        )
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 22.dp, vertical = 5.dp)
        ) {
            Extruded3DText(
                text = "মাদ্রাসার বর্তমান মোট তহবিল",
                style = TextStyle(
                    fontFamily = HindSiliguriFontFamily,
                    color = Color(0xFF041A3E),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                extrudeColor = Color(0xFFFFF3BA),
                shadowColor = Color(0xFF7D5002).copy(alpha = 0.35f),
                extrudeOffsetX = 0.6.dp,
                extrudeOffsetY = 0.9.dp
            )
        }
    }
}

@Composable
fun MiniStatCard(
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    val madrasaColors = LocalMadrasaColors.current
    GlossyGlowingCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        showTopBottomFlares = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFFD0E6FF),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Extruded3DText(
                text = value,
                style = TextStyle(
                    fontFamily = HindSiliguriFontFamily,
                    color = LuxuryBrightGold,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                extrudeColor = Color(0xFF031430),
                highlightColor = Color.Transparent,
                shadowColor = Color.Black.copy(alpha = 0.45f),
                extrudeOffsetX = 0.85.dp,
                extrudeOffsetY = 1.25.dp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtext,
                color = Color(0xFFB5D3F8),
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Collection Progress Card matching Reference Image 4:
 * - Left crisp navy mosque silhouette + Bold "চাঁদা আদায়ের অগ্রগতি" + Right dark-navy "% আদায়" badge
 * - Icy-blue progress track with Royal Navy -> Sky Blue fill
 * - Bottom row split by thin vertical divider with target (X / Y জন) and wallet (₹ ... / ₹ ...)
 */
@Composable
fun CollectionProgressBarCard(
    paidCount: Int,
    totalMembers: Int,
    collectedAmount: Long,
    expectedAmount: Long,
    percentage: Int,
    monthName: String,
    modifier: Modifier = Modifier
) {
    val safeTargetFraction = if (expectedAmount > 0L) {
        (collectedAmount.toFloat() / expectedAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        (percentage.toFloat() / 100f).coerceIn(0f, 1f)
    }.let { if (it.isNaN()) 0f else it }

    val isDark = LocalMadrasaColors.current.isDark
    val animatedProgress by animateFloatAsState(
        targetValue = safeTargetFraction,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "collection_progress"
    )

    GlossyGlowingCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        showTopBottomFlares = false,
        customBackgroundColors = listOf(
            Color(0xFFFDF0CA),
            Color(0xFFF7DC97),
            Color(0xFFEBC063)
        ),
        customBorderColors = listOf(
            Color(0xFFFFF9E2),
            Color(0xFFE0AC38),
            Color(0xFFB57E14)
        ),
        customShadowColor = Color(0xFF8C5D08),
        elevation = 10.dp,
        showBottomBevel = true
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 60fps zero-recomposition fluid water-wave animation across the card
            WaterWaveOverlay(
                isDark = isDark,
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
            // Top Row: Peacock-Teal Mosque Icon + Bold Heading + Peacock-Teal 3D Percentage Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ProgressMosqueIcon(
                        color = if (isDark) Color(0xFF0A4D9C) else Color(0xFF05423D),
                        topColor = if (isDark) Color(0xFF5FA8F8) else Color(0xFF19A99B),
                        midColor = if (isDark) Color(0xFF2B7DE9) else Color(0xFF0B6F66),
                        accentHighlight = if (isDark) LuxuryBrightGold else Color(0xFF0B6F66),
                        windowColor = Color(0xFFFFE585)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Extruded3DText(
                            text = "চাঁদা আদায়ের অগ্রগতি",
                            style = TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) LuxuryBrightGold else Color(0xFF062044)
                            ),
                            extrudeColor = if (isDark) Color(0xFF031430) else Color(0xFFE5BB5A),
                            shadowColor = if (isDark) Color.Black.copy(alpha = 0.50f) else Color(0xFF6B4704).copy(alpha = 0.25f),
                            extrudeOffsetX = 0.75.dp,
                            extrudeOffsetY = 1.05.dp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = monthName,
                            style = TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                fontSize = 11.2.sp,
                                color = if (isDark) Color(0xFFD6E7FA) else Color(0xFF1A355B),
                                fontWeight = FontWeight.Bold,
                                shadow = Shadow(
                                    color = if (isDark) Color.Black.copy(alpha = 0.45f) else Color(0xFFFFF4CC).copy(alpha = 0.55f),
                                    offset = Offset(0f, 0.8f),
                                    blurRadius = 0.0f
                                )
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = 7.dp,
                            shape = RoundedCornerShape(18.dp),
                            clip = false,
                            ambientColor = Color(0xFF05423D).copy(alpha = 0.50f),
                            spotColor = Color(0xFF043430).copy(alpha = 0.65f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF18A699), Color(0xFF0B7269), Color(0xFF064842))
                            )
                        )
                        .border(
                            width = 1.05.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF8CF2E4), Color(0xFF075750))
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    Extruded3DText(
                        text = "${BengaliNumberUtils.toBengali(percentage)}% আদায়",
                        style = TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        extrudeColor = Color(0xFF032B27),
                        shadowColor = Color.Black.copy(alpha = 0.50f),
                        extrudeOffsetX = 0.65.dp,
                        extrudeOffsetY = 1.0.dp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            // Horizontal 3D Progress Bar (Warm Gold inset groove + Peacock-Teal 3D fill)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(11.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFDFB85F), Color(0xFFF6DF9E))
                        )
                    )
                    .border(
                        width = 0.95.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFB88622), Color(0xFFFFF3CC))
                        ),
                        shape = RoundedCornerShape(6.dp)
                    )
            ) {
                if (animatedProgress > 0f) {
                    ProgressWaterFillBar(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(11.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            // Bottom Row: Paid Members vs Collected/Expected ₹ Amount split by vertical divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(0.88f)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrackChanges,
                        contentDescription = null,
                        tint = if (isDark) LuxuryBrightGold else Color(0xFF085C55),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "পরিশোধ: ${BengaliNumberUtils.toBengali(paidCount)} / ${BengaliNumberUtils.toBengali(totalMembers)} জন",
                        style = TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 11.5.sp,
                            color = if (isDark) Color.White else Color(0xFF062044),
                            fontWeight = FontWeight.ExtraBold,
                            shadow = Shadow(
                                color = if (isDark) Color.Black.copy(alpha = 0.45f) else Color(0xFFFFF4CC).copy(alpha = 0.55f),
                                offset = Offset(0f, 0.8f),
                                blurRadius = 0.0f
                            )
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(1.dp)
                        .height(18.dp)
                        .background(if (isDark) Color(0xFF4B8EE0).copy(alpha = 0.5f) else Color(0xFFC89730))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1.32f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = if (isDark) LuxuryBrightGold else Color(0xFF085C55),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${BengaliNumberUtils.formatRupeeTaka(collectedAmount)} / ${BengaliNumberUtils.formatRupeeTaka(expectedAmount)}",
                        style = TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 10.8.sp,
                            letterSpacing = (-0.15).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color.White else Color(0xFF062044),
                            shadow = Shadow(
                                color = if (isDark) Color.Black.copy(alpha = 0.45f) else Color(0xFFFFF4CC).copy(alpha = 0.55f),
                                offset = Offset(0f, 0.8f),
                                blurRadius = 0.0f
                            )
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun WaterWaveOverlay(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val waveTransition = rememberInfiniteTransition(label = "water_wave_60fps")
    val wavePhase = waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "water_wave_phase"
    )

    val backWavePath = remember { Path() }
    val midWavePath = remember { Path() }
    val frontWavePath = remember { Path() }
    val crestPath1 = remember { Path() }
    val crestPath2 = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val p = wavePhase.value
        val step = 6f
        val twoPi = (2.0 * PI).toFloat()

        // 1. Deep gentle swell wave (back layer)
        backWavePath.reset()
        val base1 = h * 0.56f
        val amp1 = h * 0.085f
        backWavePath.moveTo(0f, h)
        var x = 0f
        while (x <= w + step) {
            val clampedX = x.coerceAtMost(w)
            val normX = clampedX / w
            val y = base1 + sin(normX * twoPi * 1.4f + p) * amp1
            backWavePath.lineTo(clampedX, y)
            x += step
        }
        backWavePath.lineTo(w, h)
        backWavePath.close()

        drawPath(
            path = backWavePath,
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF2B7DE9).copy(alpha = 0.22f),
                        Color(0xFF0A397A).copy(alpha = 0.14f)
                    )
                } else {
                    listOf(
                        Color(0xFF0F8E83).copy(alpha = 0.16f),
                        Color(0xFF075C55).copy(alpha = 0.22f)
                    )
                },
                startY = base1 - amp1,
                endY = h
            )
        )

        // 2. Shimmering mid water wave + luminous crest
        midWavePath.reset()
        crestPath1.reset()
        val base2 = h * 0.68f
        val amp2 = h * 0.075f
        midWavePath.moveTo(0f, h)
        x = 0f
        var firstMid = true
        while (x <= w + step) {
            val clampedX = x.coerceAtMost(w)
            val normX = clampedX / w
            val y = base2 + sin(normX * twoPi * 2.0f - p * 2f + 0.9f) * amp2
            midWavePath.lineTo(clampedX, y)
            if (firstMid) {
                crestPath1.moveTo(clampedX, y)
                firstMid = false
            } else {
                crestPath1.lineTo(clampedX, y)
            }
            x += step
        }
        midWavePath.lineTo(w, h)
        midWavePath.close()

        drawPath(
            path = midWavePath,
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.20f),
                        Color(0xFF0D4E8C).copy(alpha = 0.12f)
                    )
                } else {
                    listOf(
                        Color(0xFF1CB8A8).copy(alpha = 0.20f),
                        Color(0xFF0B6F66).copy(alpha = 0.16f)
                    )
                },
                startY = base2 - amp2,
                endY = h
            )
        )
        drawPath(
            path = crestPath1,
            color = if (isDark) Color(0xFF93C5FD).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.46f),
            style = Stroke(width = 1.35.dp.toPx())
        )

        // 3. Front sparkling surface ripple wave
        frontWavePath.reset()
        crestPath2.reset()
        val base3 = h * 0.80f
        val amp3 = h * 0.055f
        frontWavePath.moveTo(0f, h)
        x = 0f
        var firstFront = true
        while (x <= w + step) {
            val clampedX = x.coerceAtMost(w)
            val normX = clampedX / w
            val y = base3 + sin(normX * twoPi * 2.5f + p + 2.2f) * amp3
            frontWavePath.lineTo(clampedX, y)
            if (firstFront) {
                crestPath2.moveTo(clampedX, y)
                firstFront = false
            } else {
                crestPath2.lineTo(clampedX, y)
            }
            x += step
        }
        frontWavePath.lineTo(w, h)
        frontWavePath.close()

        drawPath(
            path = frontWavePath,
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(
                        LuxuryBrightGold.copy(alpha = 0.14f),
                        Color(0xFF092A5E).copy(alpha = 0.10f)
                    )
                } else {
                    listOf(
                        Color(0xFFFFF8DC).copy(alpha = 0.24f),
                        Color(0xFF149E91).copy(alpha = 0.16f)
                    )
                },
                startY = base3 - amp3,
                endY = h
            )
        )
        drawPath(
            path = crestPath2,
            color = if (isDark) LuxuryBrightGold.copy(alpha = 0.34f) else Color(0xFFFFFBE6).copy(alpha = 0.50f),
            style = Stroke(width = 1.1.dp.toPx())
        )
    }
}

@Composable
private fun ProgressWaterFillBar(
    modifier: Modifier = Modifier
) {
    val flowTransition = rememberInfiniteTransition(label = "progress_water_flow_60fps")
    val flowPhase = flowTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_water_phase"
    )
    val ripplePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Rich teal-aqua liquid base gradient
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF064944),
                    Color(0xFF0E7C73),
                    Color(0xFF19B5A5)
                )
            )
        )

        // Flowing water wave surface inside the progress bar
        val p = flowPhase.value
        val twoPi = (2.0 * PI).toFloat()
        val step = 4f
        ripplePath.reset()
        ripplePath.moveTo(0f, 0f)
        var x = 0f
        while (x <= w + step) {
            val clampedX = x.coerceAtMost(w)
            val normX = clampedX / w.coerceAtLeast(1f)
            val y = h * 0.44f + sin(normX * twoPi * 2.2f - p) * (h * 0.16f)
            ripplePath.lineTo(clampedX, y)
            x += step
        }
        ripplePath.lineTo(w, 0f)
        ripplePath.close()

        drawPath(
            path = ripplePath,
            color = Color.White.copy(alpha = 0.30f)
        )

        // Gliding specular water sheen across the bar
        val sheenCenter = ((p / twoPi) * 1.6f - 0.3f) * w
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.36f),
                    Color.Transparent
                ),
                startX = sheenCenter - w * 0.25f,
                endX = sheenCenter + w * 0.25f
            )
        )
    }
}
