package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MadrasaProject
import com.example.data.model.Notice
import com.example.data.sync.CloudSyncStatus
import com.example.ui.components.AppScreen
import com.example.ui.components.BalanceHeroCard
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.components.ChadaImamAnimatedCard
import com.example.ui.components.CollectionProgressBarCard
import com.example.ui.components.Extruded3DText
import com.example.ui.components.GlossyGlowingCard
import com.example.ui.components.IslamicEmeraldRadialBackground
import com.example.ui.components.MadrasaBuildingPhotoCard
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.components.MiniStatCard
import com.example.ui.components.MosqueHeroBanner
import com.example.ui.components.VibrantGradientActionCard
import com.example.ui.theme.ActionGreenEnd
import com.example.ui.theme.ActionGreenStart
import com.example.ui.theme.ActionPurpleEnd
import com.example.ui.theme.ActionPurpleStart
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold600
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.IcyPillBg
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryDarkEmerald
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryMintGreen
import com.example.ui.theme.NavyDeepText
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.Sand100
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.Teal700
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.MadrasaProfile

@Composable
fun HomeScreen(
    madrasaProfile: MadrasaProfile,
    summary: DashboardSummary,
    selectedMonth: Int,
    selectedYear: Int,
    notices: List<Notice>,
    projects: List<MadrasaProject>,
    isAdmin: Boolean,
    quoteIndex: Int,
    onMenuClick: () -> Unit,
    onNextQuote: () -> Unit,
    onAdminClick: () -> Unit,
    onHeroPhotoClick: () -> Unit,
    onNavigateScreen: (AppScreen) -> Unit,
    onOpenQrDialog: () -> Unit,
    onAddMemberClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onOpenFullReport: () -> Unit = {},
    syncStatus: CloudSyncStatus = CloudSyncStatus.Disconnected,
    modifier: Modifier = Modifier
) {
    val monthName = BengaliNumberUtils.getMonthName(selectedMonth)
    val yearStr = BengaliNumberUtils.toBengali(selectedYear)
    val madrasaColors = LocalMadrasaColors.current

    IslamicEmeraldRadialBackground(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            // 1. Hero Royal Navy Header, Madrasa Identity Pill, Photo & Integrated Quote Banner + Dots
            item {
                MosqueHeroBanner(
                    madrasaProfile = madrasaProfile,
                    isAdmin = isAdmin,
                    noticeCount = notices.size,
                    quoteIndex = quoteIndex,
                    onMenuClick = onMenuClick,
                    onNotificationClick = { onNavigateScreen(AppScreen.NOTICES) },
                    onAdminClick = onAdminClick,
                    onHeroPhotoClick = onHeroPhotoClick,
                    onNextQuote = onNextQuote,
                    syncStatus = syncStatus
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 2. Main Financial Overview Card with Overlapping Dark Navy Heading Pill
            item {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    BalanceHeroCard(
                        currentBalance = summary.currentBalance,
                        thisMonthCollection = summary.thisMonthCollection,
                        thisMonthExpenses = summary.thisMonthExpenses,
                        onDetailsClick = onOpenFullReport
                    )
                }
                Spacer(modifier = Modifier.height(9.dp))
            }

            // 3. Side-by-Side Quick Action Cards (Green QR + Purple Members)
            item {
                Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChadaImamAnimatedCard(
                            title = "চাঁদা দিন (QR)",
                            subtitle = "PhonePe • GPay • Paytm",
                            gradientColors = listOf(ActionGreenStart, ActionGreenEnd),
                            borderColor = Color(0xFF68EB9E),
                            modifier = Modifier
                                .weight(1.26f)
                                .fillMaxHeight()
                                .testTag("home_qr_button"),
                            onClick = onOpenQrDialog
                        )

                        VibrantGradientActionCard(
                            title = "সকল সদস্য",
                            subtitle = "${BengaliNumberUtils.toBengali(summary.totalMembers)} জন",
                            icon = Icons.Default.Groups,
                            gradientColors = listOf(ActionPurpleStart, ActionPurpleEnd),
                            borderColor = Color(0xFFBB8AFF),
                            modifier = Modifier
                                .weight(0.92f)
                                .fillMaxHeight()
                                .testTag("home_members_button"),
                            onClick = { onNavigateScreen(AppScreen.MEMBERS) }
                        )
                    }

                    Spacer(modifier = Modifier.height(9.dp))
                }
            }

            // 4. Collection Progress Card
            item {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    CollectionProgressBarCard(
                        paidCount = summary.paidMembersCount,
                        totalMembers = summary.totalMembers,
                        collectedAmount = summary.thisMonthCollection,
                        expectedAmount = summary.thisMonthExpected,
                        percentage = summary.collectionPercentage,
                        monthName = "$monthName $yearStr"
                    )
                }
                Spacer(modifier = Modifier.height(9.dp))
            }

            // 5. Report Shortcut Bar (3D Glossy Ruby-Crimson Pill with Frost-White PDF Icon + White HD Text)
            item {
                Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                    GlossyGlowingCard(
                        cornerRadius = 18.dp,
                        showTopBottomFlares = false,
                        customBackgroundColors = listOf(
                            Color(0xFFDF3352),
                            Color(0xFFB41B38),
                            Color(0xFF850E26)
                        ),
                        customBorderColors = listOf(
                            Color(0xFFFFA6B6),
                            Color(0xFFE04561),
                            Color(0xFF6E081C)
                        ),
                        customShadowColor = Color(0xFF6E081C),
                        elevation = 10.dp,
                        showBottomBevel = true,
                        modifier = Modifier.testTag("home_full_report_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenFullReport)
                                .padding(horizontal = 14.dp, vertical = 10.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(33.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.White.copy(alpha = 0.94f))
                                    .border(0.9.dp, Color(0xFFFFC9D3), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "সব মাসের ফুল রিপোর্ট, চার্ট ও PDF",
                                    tint = Color(0xFFC41434),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Extruded3DText(
                                text = "সব মাসের ফুল রিপোর্ট, চার্ট ও PDF",
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = if (madrasaColors.isDark) LuxuryBrightGold else Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                extrudeColor = if (madrasaColors.isDark) Color(0xFF031430) else Color(0xFF560717),
                                shadowColor = Color.Black.copy(alpha = 0.48f),
                                extrudeOffsetX = 0.75.dp,
                                extrudeOffsetY = 1.1.dp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = if (madrasaColors.isDark) LuxuryBrightGold else Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onAddMemberClick,
                                border = BorderStroke(1.dp, Color(0xFF5D9DF0)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_add_member_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = LuxuryBrightGold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "নতুন সদস্য",
                                    fontSize = 12.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            OutlinedButton(
                                onClick = onAddExpenseClick,
                                border = BorderStroke(1.dp, Color(0xFF5D9DF0)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_add_expense_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = LuxuryBrightGold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "ব্যয় এন্ট্রি",
                                    fontSize = 12.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Below-the-fold sections (All-time Metrics, About Madrasa, Notices, Projects)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniStatCard(
                        title = "সর্বমোট আদায়",
                        value = BengaliNumberUtils.formatRupeeTaka(summary.totalCollectionAllTime),
                        subtext = "সর্বমোট চাঁদা জমা",
                        icon = Icons.Default.Payments,
                        iconBgColor = LuxuryMintGreen.copy(alpha = 0.18f),
                        iconTint = Color(0xFF4ADE80),
                        modifier = Modifier.weight(1f)
                    )

                    MiniStatCard(
                        title = "সর্বমোট ব্যয়",
                        value = BengaliNumberUtils.formatRupeeTaka(summary.totalExpensesAllTime),
                        subtext = "মাদ্রাসার যাবতীয় খরচ",
                        icon = Icons.Default.ReceiptLong,
                        iconBgColor = LuxuryBrightGold.copy(alpha = 0.18f),
                        iconTint = LuxuryBrightGold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                AboutMadrasaSection(
                    profile = madrasaProfile,
                    totalMembers = summary.totalMembers,
                    activeProjectsCount = projects.count { it.status == "চলমান" },
                    isAdmin = isAdmin,
                    onUploadOrEditClick = onHeroPhotoClick,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = "Notices",
                            tint = LuxuryBrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Extruded3DText(
                            text = "জরুরি নোটিশ বোর্ড",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            extrudeOffsetX = 0.85.dp,
                            extrudeOffsetY = 1.25.dp
                        )
                    }

                    TextButton(onClick = { onNavigateScreen(AppScreen.NOTICES) }) {
                        Text(
                            text = "সব নোটিশ",
                            fontSize = 12.sp,
                            color = LuxuryBrightGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val previewNotices = notices.take(2)
            if (previewNotices.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = madrasaColors.cardBg,
                        border = BorderStroke(1.dp, madrasaColors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "এখনও কোনো তথ্য পাওয়া যায়নি",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(previewNotices) { notice ->
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                        HomeNoticeItem(notice = notice)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Construction,
                            contentDescription = "Projects",
                            tint = LuxuryBrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Extruded3DText(
                            text = "মাদ্রাসার উন্নয়ন প্রকল্প",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            extrudeOffsetX = 0.85.dp,
                            extrudeOffsetY = 1.25.dp
                        )
                    }

                    TextButton(onClick = { onNavigateScreen(AppScreen.NOTICES) }) {
                        Text(
                            text = "বিস্তারিত",
                            fontSize = 12.sp,
                            color = LuxuryBrightGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val previewProjects = projects.take(2)
            if (previewProjects.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = madrasaColors.cardBg,
                        border = BorderStroke(1.dp, madrasaColors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "এখনও কোনো তথ্য পাওয়া যায়নি",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(previewProjects) { project ->
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                        HomeProjectItem(project = project)
                    }
                }
            }
        }
    }
}

@Composable
fun AboutMadrasaSection(
    profile: MadrasaProfile,
    totalMembers: Int,
    activeProjectsCount: Int,
    isAdmin: Boolean,
    onUploadOrEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val madrasaColors = LocalMadrasaColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = LuxuryBrightGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Extruded3DText(
                    text = "মাদ্রাসা পরিচিতি",
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    ),
                    extrudeColor = Color(0xFF031430),
                    highlightColor = Color.Transparent,
                    extrudeOffsetX = 0.85.dp,
                    extrudeOffsetY = 1.25.dp
                )
            }
            if (isAdmin) {
                TextButton(onClick = onUploadOrEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = LuxuryBrightGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "তথ্য ও ছবি পরিবর্তন",
                        fontSize = 12.sp,
                        color = LuxuryBrightGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = if (madrasaColors.isDark) 6.dp else 3.dp),
            border = BorderStroke(1.dp, madrasaColors.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(12.dp)) {
                    MadrasaBuildingPhotoCard(
                        profile = profile,
                        isAdmin = isAdmin,
                        onUploadClick = onUploadOrEditClick,
                        height = 172.dp,
                        showVerifiedBadge = false,
                        useIslamicArchFrame = false
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MadrasaHeaderIdentityBadge(
                            photoUrl = profile.photoUrl,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Extruded3DText(
                                text = profile.name,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryBrightGold
                                ),
                                extrudeColor = Color(0xFF031430),
                                highlightColor = Color.Transparent,
                                extrudeOffsetX = 0.85.dp,
                                extrudeOffsetY = 1.25.dp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFF4ADE80),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = profile.address,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF18468F),
                            border = BorderStroke(1.dp, madrasaColors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = LuxuryBrightGold,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = profile.establishedYear,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryBrightGold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = profile.aboutText,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = madrasaColors.cardBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "পরিচালনা কমিটি",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${BengaliNumberUtils.toBengali(totalMembers)} জন সক্রিয় সদস্য",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4ADE80)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "উন্নয়ন কার্যক্রম",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${BengaliNumberUtils.toBengali(activeProjectsCount)} টি চলমান প্রকল্প",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryBrightGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeNoticeItem(notice: Notice) {
    val madrasaColors = LocalMadrasaColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (madrasaColors.isDark) 3.dp else 1.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (notice.isPinned) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LuxuryBrightGold.copy(alpha = 0.2f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = "পিন্ড",
                                color = LuxuryBrightGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = notice.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = notice.date,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = notice.content,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun HomeProjectItem(project: MadrasaProject) {
    val madrasaColors = LocalMadrasaColors.current
    val percentage = if (project.targetAmount > 0) {
        ((project.raisedAmount.toDouble() / project.targetAmount.toDouble()) * 100).toInt()
    } else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (madrasaColors.isDark) 3.dp else 1.dp)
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
                    text = project.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (project.status) {
                        "সম্পন্ন" -> LuxuryMintGreen.copy(alpha = 0.20f)
                        "পরিকল্পিত" -> LuxuryBrightGold.copy(alpha = 0.20f)
                        else -> Color(0xFF1A4E9E)
                    }
                ) {
                    Text(
                        text = project.status,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (project.status) {
                            "সম্পন্ন" -> Color(0xFF6EE7B7)
                            "পরিকল্পিত" -> LuxuryBrightGold
                            else -> Color(0xFF93C5FD)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { (percentage.toFloat() / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (project.status == "সম্পন্ন") Color(0xFF4ADE80) else SkyBlueAccent,
                trackColor = Color(0xFF071E44)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "সংগৃহীত: ${BengaliNumberUtils.formatRupeeTaka(project.raisedAmount)}",
                    fontSize = 11.5.sp,
                    color = Color(0xFF4ADE80),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "লক্ষ্য: ${BengaliNumberUtils.formatRupeeTaka(project.targetAmount)} (${BengaliNumberUtils.toBengali(percentage)}%)",
                    fontSize = 11.5.sp,
                    color = LuxuryBrightGold
                )
            }
        }
    }
}
