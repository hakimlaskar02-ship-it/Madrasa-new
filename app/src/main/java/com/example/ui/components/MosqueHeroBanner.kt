package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.CloudSyncStatus
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryMintGreen
import com.example.ui.theme.NavyDeepText
import com.example.ui.theme.NavyMutedText
import com.example.ui.theme.extraColorsForPreset
import com.example.ui.viewmodel.AppThemePreset
import com.example.ui.viewmodel.MadrasaProfile

@Composable
fun MosqueHeroBanner(
    madrasaProfile: MadrasaProfile,
    isAdmin: Boolean,
    noticeCount: Int = 0,
    quoteIndex: Int,
    onMenuClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onAdminClick: () -> Unit,
    onHeroPhotoClick: () -> Unit,
    onNextQuote: () -> Unit,
    syncStatus: CloudSyncStatus = CloudSyncStatus.Disconnected,
    modifier: Modifier = Modifier
) {
    val madrasaColors = LocalMadrasaColors.current
    val displayMadrasaName = if (madrasaProfile.name.trim() == "আল আজগার সিদ্দিকিয়া মাদ্রাসা") {
        "আলী আজগার সিদ্দিকিয়া মাদ্রাসা"
    } else {
        madrasaProfile.name
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // 1. Royal Navy Arched Header Band + Unclipped Twin Lanterns + Bismillah Dome Crest
        Box(modifier = Modifier.fillMaxWidth()) {
            NavyArchedHeaderCanvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
            )
            HeaderLanternsOverlay(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("home_menu_button")
                ) {
                    GlossyCircleIconBadge(
                        icon = Icons.Default.Menu,
                        contentDescription = "মেনু",
                        size = 36.dp,
                        iconSize = 19.dp,
                        tint = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Extruded3DText(
                        text = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ",
                        style = TextStyle(
                            color = Color(0xFFF6FAFF),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp
                        ),
                        extrudeColor = Color(0xFF031430),
                        highlightColor = Color.Transparent,
                        shadowColor = Color.Black.copy(alpha = 0.65f),
                        extrudeOffsetX = 0.9.dp,
                        extrudeOffsetY = 1.6.dp,
                        textAlign = TextAlign.Center
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            GlossyCircleIconBadge(
                                icon = if (noticeCount > 0) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = "নোটিশসমূহ",
                                size = 36.dp,
                                iconSize = 18.dp,
                                tint = Color.White
                            )
                            if (noticeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF3333))
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = BengaliNumberUtils.toBengali(noticeCount.coerceAtMost(9)),
                                        color = Color.White,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier.testTag("admin_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            GlossyCircleIconBadge(
                                icon = Icons.Default.Settings,
                                contentDescription = if (isAdmin) "অ্যাডমিন সেটিংস" else "সেটিংস ও অ্যাডমিন লগইন",
                                size = 36.dp,
                                iconSize = 18.dp,
                                highlighted = isAdmin,
                                tint = if (isAdmin) LuxuryBrightGold else Color.White
                            )
                            val cloudDot = when (syncStatus) {
                                is CloudSyncStatus.Connected -> LuxuryMintGreen
                                is CloudSyncStatus.Syncing -> LuxuryBrightGold
                                is CloudSyncStatus.Error -> Color(0xFFEF3333)
                                else -> Color.Transparent
                            }
                            if (cloudDot != Color.Transparent) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(cloudDot)
                                        .border(1.dp, madrasaColors.headerBg, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Madrasa Identity Section anchored smoothly beneath header arch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 74.dp, start = 14.dp, end = 14.dp)
            ) {
                // Rich royal-blue mosque silhouette peeking behind right edge
                IdentityMosqueSilhouette(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(156.dp)
                        .height(82.dp)
                )

                // Layered 3D dark sapphire-gold identity card
                val pillShape = RoundedCornerShape(22.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.79f)
                        .align(Alignment.CenterStart)
                        .shadow(
                            elevation = 10.dp,
                            shape = pillShape,
                            clip = false,
                            ambientColor = Color(0xFF020C21).copy(alpha = 0.58f),
                            spotColor = Color(0xFF010817).copy(alpha = 0.68f)
                        )
                        .clip(pillShape)
                        .background(
                            Brush.linearGradient(
                                0.0f to Color(0xFF194B99),
                                0.52f to Color(0xFF113775),
                                1.0f to Color(0xFF0B2759)
                            )
                        )
                        .border(
                            width = 1.3.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF7CB7FA), Color(0xFF3E7BD6), Color(0xFFE2B84A))
                            ),
                            shape = pillShape
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MadrasaHeaderIdentityBadge(
                        photoUrl = madrasaProfile.photoUrl,
                        width = 56.dp,
                        height = 46.dp,
                        cornerRadius = 11.dp
                    )

                    Spacer(modifier = Modifier.width(9.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Extruded3DText(
                            text = displayMadrasaName,
                            style = TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 20.sp
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            shadowColor = Color.Black.copy(alpha = 0.50f),
                            extrudeOffsetX = 0.85.dp,
                            extrudeOffsetY = 1.25.dp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = LuxuryBrightGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = madrasaProfile.subtitle,
                                style = TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color(0xFFD2E7FF),
                                    fontSize = 9.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.15).sp,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.45f),
                                        offset = Offset(0.5f, 0.9f),
                                        blurRadius = 0.3f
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

        Spacer(modifier = Modifier.height(7.dp))

        // 3. Framed Real Madrasa Photo Banner + Integrated Solid Dark Navy Curved Quote + 4 Slider Dots
        MadrasaBannerWithQuoteCard(
            profile = madrasaProfile.copy(name = displayMadrasaName),
            isAdmin = isAdmin,
            quoteIndex = quoteIndex,
            onUploadClick = onHeroPhotoClick,
            onNextQuote = onNextQuote,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
    }
}

@Composable
fun ThemePickerDialog(
    currentPreset: AppThemePreset,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelect: (AppThemePreset) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("অ্যাপের থিম ও ডার্ক মোড", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleDarkMode(!isDarkMode) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isDarkMode) "ডিপ মিডনাইট মোড" else "রয়েল স্যাফায়ার ডার্ক মোড",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isDarkMode) "অতি গাঢ় নেভি ও সোনালী প্রিমিয়াম লুক" else "গাঢ় রয়েল ব্লু ও সোনালী প্রিমিয়াম লুক",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Text(
                    text = "পছন্দের রঙের থিম বেছে নিন:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AppThemePreset.values().forEach { preset ->
                    val isSelected = currentPreset == preset
                    val swatch = extraColorsForPreset(preset, isDarkMode)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(preset) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            }
                        ),
                        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(swatch.previewPrimary)
                                        .border(2.dp, swatch.previewSecondary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(swatch.previewSecondary)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = preset.title,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (preset.isNew) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = swatch.previewSecondary
                                            ) {
                                                Text(
                                                    text = "নতুন ✨",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF041A3E),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = preset.subtitle,
                                        fontSize = 11.sp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
            ) {
                Text("বন্ধ করুন")
            }
        }
    )
}
