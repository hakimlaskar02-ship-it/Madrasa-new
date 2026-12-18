package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryCreamWhite
import com.example.ui.theme.LuxuryDarkCard
import com.example.ui.theme.LuxuryDarkEmerald
import com.example.ui.theme.LuxuryForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryInnerGlass
import com.example.ui.theme.LuxuryMintGreen
import com.example.ui.theme.LuxuryRoyalEmerald
import com.example.ui.theme.LuxurySoftMint

@Composable
fun BalanceHeroCard(
    currentBalance: Long,
    thisMonthCollection: Long,
    thisMonthExpenses: Long,
    modifier: Modifier = Modifier
) {
    val madrasaColors = LocalMadrasaColors.current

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

    val cardShape = RoundedCornerShape(22.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp, shape = cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .border(
                    width = 1.3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            LuxuryBrightGold.copy(alpha = 0.85f),
                            LuxuryGold.copy(alpha = 0.45f),
                            LuxuryBrightGold.copy(alpha = 0.72f)
                        )
                    ),
                    shape = cardShape
                )
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            madrasaColors.headerBgSecondary,
                            LuxuryDarkCard,
                            LuxuryForestGreen
                        )
                    )
                )
        ) {
            // Subtle architectural mosque skyline watermark on bottom-right
            MosqueSkylineWatermark(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(175.dp)
                    .height(110.dp)
                    .padding(end = 10.dp),
                tint = LuxuryMintGreen.copy(alpha = 0.11f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        StackedCoinsVisual()
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "মাদ্রাসার বর্তমান মোট তহবিল",
                                color = LuxuryCreamWhite.copy(alpha = 0.94f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = BengaliNumberUtils.formatTaka(animatedBalance),
                                fontFamily = HindSiliguriFontFamily,
                                color = LuxuryBrightGold,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.3.sp
                            )
                        }
                    }

                    // Live Balance pill with glowing emerald indicator dot
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LuxuryInnerGlass.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.72f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(LuxuryMintGreen)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "লাইভ ব্যালেন্স",
                                color = LuxuryBrightGold,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Inner dark emerald glass breakdown container matching Reference Image 1
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LuxuryInnerGlass.copy(alpha = 0.78f),
                    border = BorderStroke(0.9.dp, LuxuryGold.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // This month collection
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(LuxuryMintGreen.copy(alpha = 0.22f))
                                    .border(1.dp, LuxuryMintGreen.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    tint = LuxuryMintGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = "চলতি মাসে মোট জমা",
                                    color = LuxuryCreamWhite.copy(alpha = 0.88f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = BengaliNumberUtils.formatTaka(animatedCollection),
                                    color = LuxuryMintGreen,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(LuxuryGold.copy(alpha = 0.25f))
                        )

                        // This month expenses
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(DangerCoral.copy(alpha = 0.22f))
                                    .border(1.dp, DangerCoral.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = null,
                                    tint = DangerCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(9.dp))
                            Column {
                                Text(
                                    text = "চলতি মাসে মোট ব্যয়",
                                    color = LuxuryCreamWhite.copy(alpha = 0.88f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = BengaliNumberUtils.formatTaka(animatedExpense),
                                    color = LuxuryBrightGold,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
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
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (madrasaColors.isDark) 4.dp else 2.dp)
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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

            Text(
                text = value,
                fontFamily = HindSiliguriFontFamily,
                color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtext,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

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
    val madrasaColors = LocalMadrasaColors.current
    val safeTargetFraction = if (expectedAmount > 0L) {
        (collectedAmount.toFloat() / expectedAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        (percentage.toFloat() / 100f).coerceIn(0f, 1f)
    }.let { if (it.isNaN()) 0f else it }

    val animatedProgress by animateFloatAsState(
        targetValue = safeTargetFraction,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "collection_progress"
    )

    val cardShape = RoundedCornerShape(20.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .border(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            LuxuryGold.copy(alpha = 0.52f),
                            LuxuryBrightGold.copy(alpha = 0.25f)
                        )
                    ),
                    cardShape
                )
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            LuxuryDarkCard,
                            LuxuryDarkEmerald
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "চাঁদা আদায়ের অগ্রগতি",
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryCreamWhite
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = LuxuryBrightGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = monthName,
                            fontSize = 12.5.sp,
                            color = LuxuryCreamWhite.copy(alpha = 0.88f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = LuxuryRoyalEmerald.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, LuxuryMintGreen.copy(alpha = 0.82f))
                ) {
                    Text(
                        text = "${BengaliNumberUtils.toBengali(percentage)}% আদায়",
                        color = LuxuryCreamWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Glowing animated progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(11.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(LuxuryInnerGlass)
                    .border(0.6.dp, LuxuryGold.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            ) {
                if (animatedProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(11.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        LuxuryMintGreen,
                                        LuxurySoftMint
                                    )
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrackChanges,
                        contentDescription = null,
                        tint = LuxuryCreamWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "পরিশোধ: ${BengaliNumberUtils.toBengali(paidCount)} / ${BengaliNumberUtils.toBengali(totalMembers)} জন",
                        fontSize = 12.sp,
                        color = LuxuryCreamWhite.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = LuxuryBrightGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${BengaliNumberUtils.formatTaka(collectedAmount)} / ${BengaliNumberUtils.formatTaka(expectedAmount)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryBrightGold
                    )
                }
            }
        }
    }
}
