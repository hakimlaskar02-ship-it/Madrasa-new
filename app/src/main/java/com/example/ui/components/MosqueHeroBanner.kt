package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.sync.CloudSyncStatus
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.AppThemePreset

@Composable
fun MosqueHeroBanner(
    isAdmin: Boolean,
    onAdminClick: () -> Unit,
    quoteIndex: Int,
    onNextQuote: () -> Unit,
    syncStatus: CloudSyncStatus = CloudSyncStatus.Disconnected,
    onSyncClick: () -> Unit = {},
    currentTheme: AppThemePreset = AppThemePreset.EMERALD,
    onSelectTheme: (AppThemePreset) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val quote = BengaliNumberUtils.HADITH_QUOTES[quoteIndex % BengaliNumberUtils.HADITH_QUOTES.size]
    var showThemeDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(296.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        // Mosque Hero Image
        Image(
            painter = painterResource(id = R.drawable.img_mosque_hero),
            contentDescription = "Mosque Architecture",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Ultra-deep contrast gradient overlay ensuring 100% sharp text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF030D08).copy(alpha = 0.65f),
                            Color(0xFF04140D).copy(alpha = 0.85f),
                            Color(0xFF020A06).copy(alpha = 0.98f)
                        )
                    )
                )
        )

        // Banner Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar with Arabic Bismillah, Theme Picker, Cloud Sync & Admin Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Arabic invocation
                Text(
                    text = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ",
                    color = Color(0xFFFDE047),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )

                // Action Badges (Theme Selector + Cloud Sync + Admin Mode)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Theme Selector Icon Button
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE047).copy(alpha = 0.6f)),
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { showThemeDialog = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Change Theme",
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Cloud Sync Badge Button
                    val (syncIcon, syncTint, syncBg, syncLabel) = when (syncStatus) {
                        is CloudSyncStatus.Connected -> Tuple4(
                            Icons.Default.CloudDone,
                            SuccessGreen,
                            Color(0xFFE8F5E9),
                            "লাইভ"
                        )
                        is CloudSyncStatus.Syncing -> Tuple4(
                            Icons.Default.CloudUpload,
                            Gold400,
                            Color.Black.copy(alpha = 0.5f),
                            "সিঙ্ক..."
                        )
                        is CloudSyncStatus.Error -> Tuple4(
                            Icons.Default.CloudOff,
                            Color(0xFFEF4444),
                            Color(0xFFFFEBEE),
                            "ত্রুটি"
                        )
                        else -> Tuple4(
                            Icons.Default.Cloud,
                            Color.White,
                            Color.Black.copy(alpha = 0.4f),
                            "সিঙ্ক"
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = syncBg,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = syncTint.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.clickable { onSyncClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = syncIcon,
                                contentDescription = "Cloud Sync",
                                tint = syncTint,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = syncLabel,
                                color = when (syncStatus) {
                                    is CloudSyncStatus.Connected -> Color(0xFF062D1C)
                                    is CloudSyncStatus.Error -> Color(0xFFB91C1C)
                                    else -> Color.White
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Admin status indicator / toggle button
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isAdmin) Gold500.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.45f),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (isAdmin) Gold400 else Color.White.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.clickable { onAdminClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = "Admin Mode",
                                tint = if (isAdmin) Gold400 else Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAdmin) "অ্যাডমিন" else "দর্শক",
                                color = if (isAdmin) Gold100 else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Main Titles with crystal clear high-contrast rendering
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "আল আজগার সিদ্দিকিয়া মাদ্রাসা",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFDE047))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "সদস্য চাঁদা ও আয়-ব্যয় ব্যবস্থাপনা কমিটি (Kolkata)",
                        color = Color(0xFFFDE047),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Rotating Quran / Hadith quote card with solid high-contrast dark backdrop
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF091F16),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNextQuote() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatQuote,
                        contentDescription = "Hadith",
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AnimatedContent(
                        targetState = quote,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier.weight(1f),
                        label = "quote_transition"
                    ) { (quoteText, quoteSource) ->
                        Column {
                            Text(
                                text = quoteText,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = quoteSource,
                                color = Color(0xFFFDE047),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = onNextQuote,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Next Quote",
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    // Theme Picker Dialog (Onek rokom color theme)
    if (showThemeDialog) {
        ThemePickerDialog(
            currentPreset = currentTheme,
            onSelect = {
                onSelectTheme(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }
}

@Composable
fun ThemePickerDialog(
    currentPreset: AppThemePreset,
    onSelect: (AppThemePreset) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("পছন্দের থিম নির্বাচন করুন", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "লেখাগুলো স্পষ্টভাবে পড়ার সুবিধার্থে আপনার পছন্দের রঙ বেছে নিন:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AppThemePreset.values().forEach { preset ->
                    val isSelected = currentPreset == preset
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(preset) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = preset.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (isSelected) {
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
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

private data class Tuple4<A, B, C, D>(
    val a: A, val b: B, val c: C, val d: D
)
