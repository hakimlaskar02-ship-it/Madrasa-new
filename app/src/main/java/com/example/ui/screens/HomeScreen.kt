package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.CollectionProgressBarCard
import com.example.ui.components.MadrasaBuildingPhotoCard
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.components.MiniStatCard
import com.example.ui.components.MosqueHeroBanner
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryCreamWhite
import com.example.ui.theme.LuxuryDarkEmerald
import com.example.ui.theme.LuxuryForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryMintGreen
import com.example.ui.theme.LuxurySoftMint
import com.example.ui.theme.Sand100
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        madrasaColors.canvasBgTop,
                        madrasaColors.canvasBgBottom
                    )
                )
            ),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Hero Madrasa Header, Arch Real Building Photo & Quote Banner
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
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Main Financial Overview Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                BalanceHeroCard(
                    currentBalance = summary.currentBalance,
                    thisMonthCollection = summary.thisMonthCollection,
                    thisMonthExpenses = summary.thisMonthExpenses
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Side-by-Side QR Payment & Members Action Cards matching Reference Image 1
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gold QR Card
                    QuickActionButton(
                        title = "চাঁদা দিন (QR)",
                        subtitle = "PhonePe • GPay • Paytm",
                        icon = Icons.Default.QrCode2,
                        gradientColors = listOf(Color(0xFFF9E27D), LuxuryBrightGold, Color(0xFFE3B93B)),
                        borderColor = Color(0xFFFFF3B0),
                        iconBgColor = Color(0xFFE0B434),
                        iconTint = LuxuryForestGreen,
                        titleColor = LuxuryForestGreen,
                        subtitleColor = Color(0xFF283008),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_qr_button"),
                        onClick = onOpenQrDialog
                    )

                    // Mint Green Members Card
                    QuickActionButton(
                        title = "সকল সদস্য",
                        subtitle = "${BengaliNumberUtils.toBengali(summary.totalMembers)} জন",
                        icon = Icons.Default.Groups,
                        gradientColors = listOf(Color(0xFFBDF8DF), LuxurySoftMint, Color(0xFF66E4B2)),
                        borderColor = Color(0xFFA7F3D0),
                        iconBgColor = Color(0xFF39C68D).copy(alpha = 0.28f),
                        iconTint = LuxuryForestGreen,
                        titleColor = LuxuryForestGreen,
                        subtitleColor = Color(0xFF04432F),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_members_button"),
                        onClick = { onNavigateScreen(AppScreen.MEMBERS) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        // This Month Collection Progress Bar
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                CollectionProgressBarCard(
                    paidCount = summary.paidMembersCount,
                    totalMembers = summary.totalMembers,
                    collectedAmount = summary.thisMonthCollection,
                    expectedAmount = summary.thisMonthExpected,
                    percentage = summary.collectionPercentage,
                    monthName = "$monthName $yearStr"
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Full All-Months Report, Charts & PDF + WhatsApp Group Share Card
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                QuickActionButton(
                    title = "সব মাসের ফুল রিপোর্ট, চার্ট ও PDF",
                    subtitle = "কে দিয়েছে • কে দেয়নি • WhatsApp গ্রুপে শেয়ার",
                    icon = Icons.Default.Assessment,
                    gradientColors = if (madrasaColors.isDark) {
                        listOf(LuxuryDarkEmerald, Color(0xFF005338))
                    } else {
                        listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0))
                    },
                    borderColor = if (madrasaColors.isDark) LuxuryGold else Color(0xFF059669),
                    iconBgColor = if (madrasaColors.isDark) LuxuryBrightGold.copy(alpha = 0.18f) else Color(0xFF059669).copy(alpha = 0.16f),
                    iconTint = if (madrasaColors.isDark) LuxuryBrightGold else LuxuryForestGreen,
                    titleColor = if (madrasaColors.isDark) LuxuryBrightGold else LuxuryForestGreen,
                    subtitleColor = if (madrasaColors.isDark) LuxuryCreamWhite.copy(alpha = 0.85f) else Color(0xFF065F46),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_full_report_button"),
                    onClick = onOpenFullReport
                )

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAddMemberClick,
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_add_member_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন সদস্য", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onAddExpenseClick,
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_add_expense_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ব্যয় এন্ট্রি", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Two Mini Metric Cards (All-time totals)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniStatCard(
                    title = "সর্বমোট আদায়",
                    value = BengaliNumberUtils.formatTaka(summary.totalCollectionAllTime),
                    subtext = "সর্বমোট চাঁদা জমা",
                    icon = Icons.Default.Payments,
                    iconBgColor = if (madrasaColors.isDark) LuxuryMintGreen.copy(alpha = 0.18f) else Emerald100,
                    iconTint = if (madrasaColors.isDark) LuxuryMintGreen else Emerald700,
                    modifier = Modifier.weight(1f)
                )

                MiniStatCard(
                    title = "সর্বমোট ব্যয়",
                    value = BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime),
                    subtext = "মাদ্রাসার যাবতীয় খরচ",
                    icon = Icons.Default.ReceiptLong,
                    iconBgColor = if (madrasaColors.isDark) LuxuryBrightGold.copy(alpha = 0.18f) else Gold100,
                    iconTint = if (madrasaColors.isDark) LuxuryBrightGold else Gold600,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // About Madrasa Section (Institutional Identity + Real Building Photo)
        item {
            AboutMadrasaSection(
                profile = madrasaProfile,
                totalMembers = summary.totalMembers,
                activeProjectsCount = projects.count { it.status == "চলমান" },
                isAdmin = isAdmin,
                onUploadOrEditClick = onHeroPhotoClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Notice Board Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Notices",
                        tint = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "জরুরি নোটিশ বোর্ড",
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                TextButton(onClick = { onNavigateScreen(AppScreen.NOTICES) }) {
                    Text(
                        text = "সব নোটিশ",
                        fontSize = 12.sp,
                        color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Latest Notices Preview (Up to 2 items)
        val previewNotices = notices.take(2)
        if (previewNotices.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = madrasaColors.cardBg,
                    border = BorderStroke(1.dp, madrasaColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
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
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    HomeNoticeItem(notice = notice)
                }
            }
        }

        // Madrasa Development Projects Section Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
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
                    Text(
                        text = "মাদ্রাসার উন্নয়ন প্রকল্প",
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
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

        // Development Projects Preview (Up to 2 items)
        val previewProjects = projects.take(2)
        if (previewProjects.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = madrasaColors.cardBg,
                    border = BorderStroke(1.dp, madrasaColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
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
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    HomeProjectItem(project = project)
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
                    tint = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "মাদ্রাসা পরিচিতি",
                    fontFamily = HindSiliguriFontFamily,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (isAdmin) {
                TextButton(onClick = onUploadOrEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "তথ্য ও ছবি পরিবর্তন",
                        fontSize = 12.sp,
                        color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary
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
                            Text(
                                text = profile.name,
                                fontFamily = HindSiliguriFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = if (madrasaColors.isDark) LuxuryMintGreen else MaterialTheme.colorScheme.primary,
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
                            color = if (madrasaColors.isDark) LuxuryDarkEmerald else madrasaColors.headerBg.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = profile.establishedYear,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary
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
                                color = if (madrasaColors.isDark) LuxuryMintGreen else MaterialTheme.colorScheme.primary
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
                                color = if (madrasaColors.isDark) LuxuryBrightGold else Gold600
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    borderColor: Color,
    iconBgColor: Color,
    iconTint: Color,
    titleColor: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .shadow(elevation = 6.dp, shape = shape)
            .border(1.1.dp, borderColor.copy(alpha = 0.78f), shape),
        shape = shape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(9.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = HindSiliguriFontFamily,
                    color = titleColor,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = titleColor.copy(alpha = 0.85f),
                modifier = Modifier.size(19.dp)
            )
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
                            color = if (madrasaColors.isDark) LuxuryBrightGold.copy(alpha = 0.2f) else Gold100,
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = "পিন্ড",
                                color = if (madrasaColors.isDark) LuxuryBrightGold else Gold600,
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
                    color = when {
                        madrasaColors.isDark && project.status == "সম্পন্ন" -> LuxuryMintGreen.copy(alpha = 0.2f)
                        madrasaColors.isDark && project.status == "পরিকল্পিত" -> LuxuryBrightGold.copy(alpha = 0.2f)
                        madrasaColors.isDark -> LuxuryDarkEmerald
                        project.status == "সম্পন্ন" -> Emerald100
                        project.status == "পরিকল্পিত" -> Gold100
                        else -> Teal700.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = project.status,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            madrasaColors.isDark && project.status == "সম্পন্ন" -> LuxuryMintGreen
                            madrasaColors.isDark -> LuxuryBrightGold
                            project.status == "সম্পন্ন" -> Emerald700
                            project.status == "পরিকল্পিত" -> Gold600
                            else -> Teal700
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
                color = if (project.status == "সম্পন্ন") LuxuryMintGreen else Gold500,
                trackColor = if (madrasaColors.isDark) Color(0xFF001911) else Sand100
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "সংগৃহীত: ${BengaliNumberUtils.formatTaka(project.raisedAmount)}",
                    fontSize = 11.5.sp,
                    color = if (madrasaColors.isDark) LuxuryMintGreen else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "লক্ষ্য: ${BengaliNumberUtils.formatTaka(project.targetAmount)} (${BengaliNumberUtils.toBengali(percentage)}%)",
                    fontSize = 11.5.sp,
                    color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
