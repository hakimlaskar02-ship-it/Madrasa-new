package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryDeepGold
import com.example.ui.theme.NavyHeaderMid
import com.example.ui.theme.NavyHeaderTop

enum class AppScreen(
    val titleBengali: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("হোম", Icons.Filled.Home, Icons.Outlined.Home),
    MEMBERS("সদস্য", Icons.Filled.People, Icons.Outlined.People),
    DUES("চাঁদা", Icons.Filled.Payments, Icons.Outlined.Payments),
    EXPENSES("ব্যয় ও রিপোর্ট", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NOTICES("নোটিশ ও প্রকল্প", Icons.Filled.Campaign, Icons.Outlined.Campaign)
}

/**
 * Deep Royal Navy curved dome navigation bar matching Reference Image 4:
 * - Subtle navy mosque skyline silhouettes peeking cleanly along the top edge
 * - Raised center arch curve traced with a crisp golden upper border
 * - Glowing royal-blue highlight circle + golden icon & label for active tab
 * - Pure white icons & labels for inactive tabs
 */
@Composable
fun AppBottomNavBar(
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        // Curved Navy Dome Backdrop + Mosque Silhouettes + Golden Top Border
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height
            val shoulderTop = 19.dp.toPx()
            val archPeak = 3.5.dp.toPx()

            // 1. Rich sky-to-royal-blue mosque skyline silhouettes peeking cleanly along the top shoulders
            val silhouetteBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF4E9BFF), Color(0xFF1557B8), Color(0xFF0A2E6D)),
                startY = 0f,
                endY = shoulderTop + 12.dp.toPx()
            )
            fun drawMiniDome(cx: Float, domeW: Float, baseY: Float, peakY: Float) {
                drawLine(
                    color = LuxuryBrightGold.copy(alpha = 0.85f),
                    start = Offset(cx, peakY - 3.5.dp.toPx()),
                    end = Offset(cx, peakY),
                    strokeWidth = 1.dp.toPx()
                )
                val p = Path().apply {
                    moveTo(cx - domeW * 0.5f, baseY)
                    cubicTo(cx - domeW * 0.55f, baseY - (baseY - peakY) * 0.5f, cx - domeW * 0.25f, peakY + 2f, cx, peakY)
                    cubicTo(cx + domeW * 0.25f, peakY + 2f, cx + domeW * 0.55f, baseY - (baseY - peakY) * 0.5f, cx + domeW * 0.5f, baseY)
                    close()
                }
                drawPath(p, brush = silhouetteBrush)
            }
            fun drawEdgeMinaret(cx: Float, topY: Float) {
                val mw = 5.5.dp.toPx()
                drawLine(
                    color = LuxuryBrightGold,
                    start = Offset(cx, topY - 4.5.dp.toPx()),
                    end = Offset(cx, topY),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawRect(
                    brush = silhouetteBrush,
                    topLeft = Offset(cx - mw * 0.5f, topY + 2.dp.toPx()),
                    size = Size(mw, shoulderTop + 14.dp.toPx())
                )
                drawCircle(color = LuxuryBrightGold, radius = mw * 0.52f, center = Offset(cx, topY + 1.5.dp.toPx()))
                drawRect(
                    color = Color(0xFFB5D8FF).copy(alpha = 0.70f),
                    topLeft = Offset(cx - 1.2.dp.toPx(), topY + 7.dp.toPx()),
                    size = Size(2.4.dp.toPx(), 4.dp.toPx())
                )
            }

            drawEdgeMinaret(cx = 9.dp.toPx(), topY = 3.dp.toPx())
            drawEdgeMinaret(cx = w - 9.dp.toPx(), topY = 3.dp.toPx())
            drawMiniDome(cx = w * 0.145f, domeW = 36.dp.toPx(), baseY = shoulderTop + 10.dp.toPx(), peakY = 5.5.dp.toPx())
            drawMiniDome(cx = w * 0.245f, domeW = 24.dp.toPx(), baseY = shoulderTop + 10.dp.toPx(), peakY = 9.5.dp.toPx())
            drawMiniDome(cx = w * 0.32f, domeW = 18.dp.toPx(), baseY = shoulderTop + 10.dp.toPx(), peakY = 12.dp.toPx())
            drawMiniDome(cx = w * 0.68f, domeW = 18.dp.toPx(), baseY = shoulderTop + 10.dp.toPx(), peakY = 12.dp.toPx())
            drawMiniDome(cx = w * 0.755f, domeW = 24.dp.toPx(), baseY = shoulderTop + 10.dp.toPx(), peakY = 9.5.dp.toPx())
            drawMiniDome(cx = w * 0.855f, domeW = 36.dp.toPx(), baseY = shoulderTop + 10.dp.toPx(), peakY = 5.5.dp.toPx())

            // 2. Curved Navy Bar Body with Raised Central Arch
            val barPath = Path().apply {
                moveTo(0f, shoulderTop + 11.dp.toPx())
                quadraticTo(w * 0.04f, shoulderTop, w * 0.18f, shoulderTop)
                lineTo(w * 0.33f, shoulderTop)
                cubicTo(w * 0.405f, shoulderTop, w * 0.435f, archPeak, w * 0.50f, archPeak)
                cubicTo(w * 0.565f, archPeak, w * 0.595f, shoulderTop, w * 0.67f, shoulderTop)
                lineTo(w * 0.82f, shoulderTop)
                quadraticTo(w * 0.96f, shoulderTop, w, shoulderTop + 11.dp.toPx())
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            drawPath(
                path = barPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A3C84),
                        NavyHeaderMid,
                        NavyHeaderTop,
                        Color(0xFF03122D)
                    ),
                    startY = archPeak,
                    endY = h
                )
            )

            // Gentle sky-blue radial ambient glow inside the central dome & active left zone
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3E94F7).copy(alpha = 0.28f),
                        Color(0xFF1A62C4).copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, archPeak + 28.dp.toPx()),
                    radius = w * 0.28f
                ),
                radius = w * 0.28f,
                center = Offset(w * 0.50f, archPeak + 28.dp.toPx())
            )

            // 3. Crisp 3D Metallic Golden Top Border + subtle upward drop shadow tracing the curved arch contour
            val goldTopBorder = Path().apply {
                moveTo(0f, shoulderTop + 11.dp.toPx())
                quadraticTo(w * 0.04f, shoulderTop, w * 0.18f, shoulderTop)
                lineTo(w * 0.33f, shoulderTop)
                cubicTo(w * 0.405f, shoulderTop, w * 0.435f, archPeak, w * 0.50f, archPeak)
                cubicTo(w * 0.565f, archPeak, w * 0.595f, shoulderTop, w * 0.67f, shoulderTop)
                lineTo(w * 0.82f, shoulderTop)
                quadraticTo(w * 0.96f, shoulderTop, w, shoulderTop + 11.dp.toPx())
            }
            drawPath(
                path = goldTopBorder,
                color = Color(0xFF06214D).copy(alpha = 0.24f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = goldTopBorder,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFB87D0B),
                        LuxuryBrightGold,
                        Color(0xFFFFF6C2),
                        LuxuryBrightGold,
                        Color(0xFFB87D0B)
                    )
                ),
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppScreen.values().forEach { screen ->
                val isSelected = currentScreen == screen
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true, color = LuxuryBrightGold),
                            onClick = { onScreenSelected(screen) }
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(36.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    clip = false,
                                    ambientColor = Color(0xFF4CA4FF),
                                    spotColor = Color(0xFF3E98FF)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF3C96F8),
                                            Color(0xFF1A5FC2),
                                            Color(0xFF0B377C)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.15.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFFB5DBFF),
                                            Color(0xFF4E98ED)
                                        )
                                    ),
                                    shape = RoundedCornerShape(18.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = screen.selectedIcon,
                                contentDescription = screen.titleBengali,
                                tint = LuxuryBrightGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.height(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = screen.unselectedIcon,
                                contentDescription = screen.titleBengali,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Extruded3DText(
                        text = screen.titleBengali,
                        style = TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            color = if (isSelected) LuxuryBrightGold else Color.White,
                            fontSize = 10.8.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold
                        ),
                        extrudeColor = Color(0xFF020F28),
                        highlightColor = Color.Transparent,
                        shadowColor = Color.Black.copy(alpha = 0.65f),
                        extrudeOffsetX = 0.6.dp,
                        extrudeOffsetY = 1.2.dp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
