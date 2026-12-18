package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.CloudSyncStatus
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryCreamWhite
import com.example.ui.theme.LuxuryDarkEmerald
import com.example.ui.theme.LuxuryForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryMintGreen
import com.example.ui.viewmodel.AppThemePreset
import com.example.ui.viewmodel.MadrasaProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MadrasaMenuSheet(
    madrasaProfile: MadrasaProfile,
    isAdmin: Boolean,
    isDarkMode: Boolean,
    currentTheme: AppThemePreset,
    syncStatus: CloudSyncStatus,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenFullReport: () -> Unit,
    onOpenQrDialog: () -> Unit,
    onOpenCloudSync: () -> Unit,
    onOpenAdminSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val madrasaColors = LocalMadrasaColors.current

    val lightAwareAccent = LuxuryBrightGold
    val lightAwareGreen = Color(0xFF4ADE80)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = madrasaColors.canvasBgTop,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Institutional Identity Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = madrasaColors.headerBgSecondary,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MadrasaHeaderIdentityBadge(
                        photoUrl = madrasaProfile.photoUrl,
                        size = 50.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = madrasaProfile.name,
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = LuxuryBrightGold
                        )
                        Text(
                            text = madrasaProfile.address,
                            fontSize = 11.5.sp,
                            color = LuxuryCreamWhite.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val statusText = when (syncStatus) {
                            is CloudSyncStatus.Connected -> "● অনলাইন ক্লাউড সক্রিয়"
                            is CloudSyncStatus.Syncing -> "● সিঙ্ক হচ্ছে..."
                            is CloudSyncStatus.Error -> "● ক্লাউড সংযোগ ত্রুটি"
                            else -> "● অফলাইন মোড"
                        }
                        val statusColor = when (syncStatus) {
                            is CloudSyncStatus.Connected -> LuxuryMintGreen
                            is CloudSyncStatus.Syncing -> LuxuryBrightGold
                            is CloudSyncStatus.Error -> Color(0xFFFCA5A5)
                            else -> Color.LightGray
                        }
                        Text(
                            text = statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                }
            }

            // Dark / Light Mode Quick Switch
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = madrasaColors.cardBg,
                border = BorderStroke(1.dp, madrasaColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDarkMode(!isDarkMode) }
                    .testTag("menu_dark_mode_toggle")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(lightAwareAccent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = lightAwareAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isDarkMode) "ডিপ মিডনাইট মোড" else "রয়েল স্যাফায়ার ডার্ক মোড সক্রিয়",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "পছন্দমতো রঙ ও লাইট/ডার্ক থিম পরিবর্তন করুন",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LuxuryForestGreen,
                            checkedTrackColor = LuxuryBrightGold
                        )
                    )
                }
            }

            HorizontalDivider(color = madrasaColors.cardBorder)

            MenuActionRow(
                icon = Icons.Default.Assessment,
                iconTint = lightAwareGreen,
                title = "পূর্ণ রিপোর্ট, চার্ট ও PDF",
                subtitle = "মাসভিত্তিক ও সদস্যভিত্তিক হিসাব, গ্রাফ ও WhatsApp শেয়ার",
                onClick = {
                    onDismiss()
                    onOpenFullReport()
                }
            )

            MenuActionRow(
                icon = Icons.Default.QrCode2,
                iconTint = lightAwareAccent,
                title = "চাঁদা ও অনুদান QR / ব্যাংক",
                subtitle = "PhonePe, GPay, Paytm ও ব্যাংক অ্যাকাউন্ট তথ্য",
                onClick = {
                    onDismiss()
                    onOpenQrDialog()
                }
            )

            MenuActionRow(
                icon = Icons.Default.Palette,
                iconTint = lightAwareAccent,
                title = "রঙের থিম নির্বাচন",
                subtitle = currentTheme.title,
                onClick = {
                    onDismiss()
                    onOpenThemePicker()
                }
            )

            MenuActionRow(
                icon = Icons.Default.Cloud,
                iconTint = lightAwareGreen,
                title = "অনলাইন ক্লাউড সিঙ্ক",
                subtitle = "সব সদস্যের ফোনে রিয়েল-টাইম ডাটাবেস সিঙ্ক",
                onClick = {
                    onDismiss()
                    onOpenCloudSync()
                }
            )

            MenuActionRow(
                icon = Icons.Default.Settings,
                iconTint = lightAwareAccent,
                title = if (isAdmin) "অ্যাডমিন সেটিংস ও মাদ্রাসা ছবি" else "অ্যাডমিন লগইন ও সেটিংস",
                subtitle = if (isAdmin) "মাদ্রাসার আসল ছবি ও তথ্য পরিবর্তন করুন" else "পিন কোড দিয়ে অ্যাডমিন সুবিধা চালু করুন",
                onClick = {
                    onDismiss()
                    onOpenAdminSettings()
                }
            )
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val madrasaColors = LocalMadrasaColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = madrasaColors.cardBg,
        border = BorderStroke(0.8.dp, madrasaColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
