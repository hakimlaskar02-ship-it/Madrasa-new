package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.components.PdfReportExporter
import com.example.ui.components.ShareStatementUtils
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Gold600
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryMintGreen
import com.example.ui.theme.SuccessBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.MadrasaProfile
import com.example.ui.viewmodel.MemberDuesSummary
import com.example.ui.viewmodel.MonthlyFullReportItem
import com.example.ui.viewmodel.PaymentInfo

@Composable
fun FullReportDialog(
    madrasaProfile: MadrasaProfile,
    summary: DashboardSummary,
    monthsReport: List<MonthlyFullReportItem>,
    memberSummaries: List<MemberDuesSummary>,
    paymentInfo: PaymentInfo,
    initialSelectedYear: Int,
    initialSelectedMonth: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val madrasaColors = LocalMadrasaColors.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0: মাসভিত্তিক, 1: সদস্যভিত্তিক, 2: চার্ট ও গ্রাফ
    var includePaymentDetails by remember { mutableStateOf(true) }
    var expandedMonthKey by remember {
        mutableStateOf("${initialSelectedYear}_${initialSelectedMonth}")
    }

    val totalPendingAll = remember(memberSummaries) {
        memberSummaries.sumOf { it.totalDueAmount }
    }

    fun generateCurrentTabReportText(): String {
        return if (selectedTab == 1) {
            ShareStatementUtils.buildMemberWiseAllMonthsReportText(
                madrasaProfile = madrasaProfile,
                summary = summary,
                memberSummaries = memberSummaries,
                paymentInfo = paymentInfo,
                includePaymentDetails = includePaymentDetails
            )
        } else {
            ShareStatementUtils.buildFullAllMonthsReportText(
                madrasaProfile = madrasaProfile,
                summary = summary,
                monthsReport = monthsReport,
                memberSummaries = memberSummaries,
                paymentInfo = paymentInfo,
                includePaymentDetails = includePaymentDetails
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(22.dp)),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(color = madrasaColors.headerBg) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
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
                                    MadrasaHeaderIdentityBadge(
                                        photoUrl = madrasaProfile.photoUrl,
                                        size = 40.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "সব মাসের সম্পূর্ণ হিসাব রিপোর্ট",
                                            fontFamily = HindSiliguriFontFamily,
                                            color = madrasaColors.headerAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = "কে দিয়েছে • কে দেয়নি • চার্ট ও PDF",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("close_full_report_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "বন্ধ করুন",
                                        tint = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Black.copy(alpha = 0.30f),
                                border = BorderStroke(1.dp, madrasaColors.headerAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ReportMiniMetric(
                                        label = "মোট উঠেছে",
                                        value = BengaliNumberUtils.formatTaka(summary.totalCollectionAllTime),
                                        valueColor = LuxuryMintGreen
                                    )
                                    ReportMiniMetric(
                                        label = "মোট ব্যয়",
                                        value = BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime),
                                        valueColor = madrasaColors.headerAccent
                                    )
                                    ReportMiniMetric(
                                        label = "বর্তমান তহবিল",
                                        value = BengaliNumberUtils.formatTaka(summary.currentBalance),
                                        valueColor = Color.White
                                    )
                                    ReportMiniMetric(
                                        label = "মোট বকেয়া",
                                        value = BengaliNumberUtils.formatTaka(totalPendingAll),
                                        valueColor = DangerCoral
                                    )
                                }
                            }
                        }
                    }

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = madrasaColors.cardBg,
                        contentColor = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    text = "মাসভিত্তিক (${BengaliNumberUtils.toBengali(monthsReport.size)})",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    text = "সদস্যভিত্তিক (${BengaliNumberUtils.toBengali(memberSummaries.size)})",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = {
                                Text(
                                    text = "চার্ট ও গ্রাফ",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = madrasaColors.cardBg,
                    shadowElevation = 8.dp,
                    border = BorderStroke(0.8.dp, madrasaColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { includePaymentDetails = !includePaymentDetails },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = includePaymentDetails,
                                onCheckedChange = { includePaymentDetails = it }
                            )
                            Text(
                                text = "মেসেজের নিচে PhonePe / GPay / Bank নম্বর যুক্ত রাখুন",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ShareStatementUtils.copyReportToClipboard(
                                        context = context,
                                        text = generateCurrentTabReportText()
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("copy_full_report_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "কপি", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("কপি", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    PdfReportExporter.sharePdfReport(
                                        context = context,
                                        madrasaProfile = madrasaProfile,
                                        summary = summary,
                                        monthsReport = monthsReport,
                                        memberSummaries = memberSummaries
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("pdf_share_report_button")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF শেয়ার", tint = DangerCoral, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    ShareStatementUtils.shareTextToWhatsApp(
                                        context = context,
                                        text = generateCurrentTabReportText(),
                                        chooserTitle = "WhatsApp গ্রুপে সম্পূর্ণ রিপোর্ট শেয়ার করুন"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF15803D),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_whatsapp_full_report_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WhatsApp শেয়ার",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            when (selectedTab) {
                0 -> {
                    if (monthsReport.isEmpty()) {
                        EmptyReportBox(modifier = Modifier.padding(innerPadding))
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(monthsReport, key = { "${it.year}_${it.month}" }) { monthItem ->
                                val key = "${monthItem.year}_${monthItem.month}"
                                val isExpanded = expandedMonthKey == key
                                MonthFullReportCard(
                                    item = monthItem,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        expandedMonthKey = if (isExpanded) "" else key
                                    },
                                    onShareThisMonth = {
                                        val singleText = ShareStatementUtils.buildSingleMonthFullReportText(
                                            madrasaProfile = madrasaProfile,
                                            summary = summary,
                                            monthItem = monthItem,
                                            paymentInfo = paymentInfo,
                                            includePaymentDetails = includePaymentDetails
                                        )
                                        ShareStatementUtils.shareTextToWhatsApp(
                                            context = context,
                                            text = singleText,
                                            chooserTitle = "${BengaliNumberUtils.getMonthName(monthItem.month)} মাসের রিপোর্ট শেয়ার"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (memberSummaries.isEmpty()) {
                        EmptyReportBox(modifier = Modifier.padding(innerPadding))
                    } else {
                        val sortedMembers = remember(memberSummaries) {
                            memberSummaries.sortedWith(
                                compareByDescending<MemberDuesSummary> { it.totalDueAmount }
                                    .thenBy { it.member.name }
                            )
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(sortedMembers, key = { it.member.id }) { mSummary ->
                                MemberOverallReportCard(summary = mSummary)
                            }
                        }
                    }
                }
                else -> {
                    if (monthsReport.isEmpty()) {
                        EmptyReportBox(modifier = Modifier.padding(innerPadding))
                    } else {
                        ChartsAnalyticsTab(
                            monthsReport = monthsReport,
                            summary = summary,
                            totalPendingAll = totalPendingAll,
                            onPrintOrSavePdf = {
                                PdfReportExporter.printOrSavePdf(
                                    context = context,
                                    madrasaProfile = madrasaProfile,
                                    summary = summary,
                                    monthsReport = monthsReport,
                                    memberSummaries = memberSummaries
                                )
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartsAnalyticsTab(
    monthsReport: List<MonthlyFullReportItem>,
    summary: DashboardSummary,
    totalPendingAll: Long,
    onPrintOrSavePdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val madrasaColors = LocalMadrasaColors.current
    val recentMonths = remember(monthsReport) {
        monthsReport.take(6).reversed()
    }
    val maxBarValue = remember(recentMonths) {
        recentMonths.maxOfOrNull { maxOf(it.totalCollected, it.totalExpenses) }?.coerceAtLeast(1L) ?: 1L
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Monthly Collection vs Expense Bar Chart Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
                border = BorderStroke(1.dp, madrasaColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                tint = LuxuryBrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "মাসিক জমা বনাম ব্যয় গ্রাফ",
                                fontFamily = HindSiliguriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Legend
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(LuxuryMintGreen))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("আদায় (জমা)", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(LuxuryBrightGold))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("খরচ (ব্যয়)", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Canvas Bar Chart
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                    ) {
                        val barGroupCount = recentMonths.size.coerceAtLeast(1)
                        val groupWidth = size.width / barGroupCount
                        val singleBarWidth = (groupWidth * 0.28f).coerceAtMost(32f)
                        val chartHeight = size.height - 12f

                        // Subtle horizontal baseline & gridlines
                        for (g in 0..3) {
                            val gy = chartHeight * (g / 3f)
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.22f),
                                start = Offset(0f, gy),
                                end = Offset(size.width, gy),
                                strokeWidth = 1f
                            )
                        }

                        recentMonths.forEachIndexed { idx, item ->
                            val centerX = idx * groupWidth + groupWidth / 2f
                            val colRatio = (item.totalCollected.toFloat() / maxBarValue.toFloat()).coerceIn(0f, 1f)
                            val expRatio = (item.totalExpenses.toFloat() / maxBarValue.toFloat()).coerceIn(0f, 1f)

                            val colHeight = (chartHeight * colRatio).coerceAtLeast(if (item.totalCollected > 0) 6f else 0f)
                            val expHeight = (chartHeight * expRatio).coerceAtLeast(if (item.totalExpenses > 0) 6f else 0f)

                            if (colHeight > 0f) {
                                drawRoundRect(
                                    color = LuxuryMintGreen,
                                    topLeft = Offset(centerX - singleBarWidth - 3f, chartHeight - colHeight),
                                    size = Size(singleBarWidth, colHeight),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                            if (expHeight > 0f) {
                                drawRoundRect(
                                    color = LuxuryBrightGold,
                                    topLeft = Offset(centerX + 3f, chartHeight - expHeight),
                                    size = Size(singleBarWidth, expHeight),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Month Labels Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        recentMonths.forEach { item ->
                            Text(
                                text = BengaliNumberUtils.getMonthName(item.month).take(3),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Collection vs Expenses Overall Ratio Card
        item {
            val totalPool = (summary.totalCollectionAllTime + summary.totalExpensesAllTime + totalPendingAll).coerceAtLeast(1L)
            val collectedShare = summary.totalCollectionAllTime.toFloat() / totalPool.toFloat()
            val expenseShare = summary.totalExpensesAllTime.toFloat() / totalPool.toFloat()
            val pendingShare = totalPendingAll.toFloat() / totalPool.toFloat()

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
                border = BorderStroke(1.dp, madrasaColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "সামগ্রিক আর্থিক অনুপাত",
                        fontFamily = HindSiliguriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                    ) {
                        if (collectedShare > 0.01f) {
                            Box(modifier = Modifier.weight(collectedShare).fillMaxSize().background(LuxuryMintGreen))
                        }
                        if (expenseShare > 0.01f) {
                            Box(modifier = Modifier.weight(expenseShare).fillMaxSize().background(LuxuryBrightGold))
                        }
                        if (pendingShare > 0.01f) {
                            Box(modifier = Modifier.weight(pendingShare).fillMaxSize().background(DangerCoral))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("আদায়: ${BengaliNumberUtils.formatTaka(summary.totalCollectionAllTime)}", fontSize = 11.5.sp, color = LuxuryMintGreen, fontWeight = FontWeight.Bold)
                        Text("ব্যয়: ${BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime)}", fontSize = 11.5.sp, color = LuxuryBrightGold, fontWeight = FontWeight.Bold)
                        Text("বকেয়া: ${BengaliNumberUtils.formatTaka(totalPendingAll)}", fontSize = 11.5.sp, color = DangerCoral, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Print / Save as Official PDF Card
        item {
            OutlinedButton(
                onClick = onPrintOrSavePdf,
                border = BorderStroke(1.dp, LuxuryGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Print, contentDescription = null, tint = LuxuryBrightGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "অফিসিয়াল হিসাব প্রিন্ট / Save as PDF করুন",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (madrasaColors.isDark) LuxuryBrightGold else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ReportMiniMetric(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
        Text(text = value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyReportBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Assessment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "এখনও কোনো তথ্য পাওয়া যায়নি",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthFullReportCard(
    item: MonthlyFullReportItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onShareThisMonth: () -> Unit
) {
    val madrasaColors = LocalMadrasaColors.current
    val monthTitle = "${BengaliNumberUtils.getMonthName(item.month)} ${BengaliNumberUtils.toBengali(item.year)}"
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, madrasaColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = monthTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${BengaliNumberUtils.toBengali(item.collectionPercentage)}% আদায়",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "উঠেছে: ${BengaliNumberUtils.formatTaka(item.totalCollected)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen
                        )
                        Text(
                            text = "ব্যয়: ${BengaliNumberUtils.formatTaka(item.totalExpenses)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (madrasaColors.isDark) LuxuryBrightGold else Gold600
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "✅ দিয়েছেন: ${BengaliNumberUtils.toBengali(item.paidEntries.size)} জন",
                            fontSize = 11.5.sp,
                            color = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "❌ বাকি: ${BengaliNumberUtils.toBengali(item.unpaidMembers.size)} জন",
                            fontSize = 11.5.sp,
                            color = if (madrasaColors.isDark) DangerCoral else DangerRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onShareThisMonth) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "এই মাসের রিপোর্ট শেয়ার করুন",
                            tint = if (madrasaColors.isDark) LuxuryMintGreen else Color(0xFF15803D)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = madrasaColors.cardBorder)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (madrasaColors.isDark) LuxuryMintGreen.copy(alpha = 0.12f) else SuccessBg.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, (if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "যারা চাঁদা দিয়েছেন (${BengaliNumberUtils.toBengali(item.paidEntries.size)} জন)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen
                                )
                            }
                            if (item.paidEntries.isEmpty()) {
                                Text(
                                    text = "এই মাসে এখনো কেউ পরিশোধ করেননি।",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                item.paidEntries.forEachIndexed { idx, entry ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${BengaliNumberUtils.toBengali(idx + 1)}. ${entry.member.name}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${BengaliNumberUtils.formatTaka(entry.amountPaid)}${if (entry.paymentMethod.isNotBlank()) " (${entry.paymentMethod})" else ""}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (madrasaColors.isDark) DangerCoral.copy(alpha = 0.12f) else DangerBg.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, (if (madrasaColors.isDark) DangerCoral else DangerRed).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = if (madrasaColors.isDark) DangerCoral else DangerRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "যারা এখনো দেননি (${BengaliNumberUtils.toBengali(item.unpaidMembers.size)} জন)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (madrasaColors.isDark) DangerCoral else DangerRed
                                )
                            }
                            if (item.unpaidMembers.isEmpty()) {
                                Text(
                                    text = "আলহামদুলিল্লাহ, এই মাসে কোনো বকেয়া নেই!",
                                    fontSize = 11.5.sp,
                                    color = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen
                                )
                            } else {
                                item.unpaidMembers.forEachIndexed { idx, m ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${BengaliNumberUtils.toBengali(idx + 1)}. ${m.name} (${m.designation})",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = BengaliNumberUtils.formatTaka(m.monthlyDue),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (madrasaColors.isDark) DangerCoral else DangerRed
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onShareThisMonth,
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = if (madrasaColors.isDark) LuxuryMintGreen else Color(0xFF15803D), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "শুধু $monthTitle মাসের রিপোর্ট WhatsApp-এ শেয়ার করুন",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (madrasaColors.isDark) LuxuryMintGreen else Color(0xFF15803D)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberOverallReportCard(summary: MemberDuesSummary) {
    val madrasaColors = LocalMadrasaColors.current
    val hasDue = summary.unpaidMonthsCount > 0
    val accentRed = if (madrasaColors.isDark) DangerCoral else DangerRed
    val accentGreen = if (madrasaColors.isDark) LuxuryMintGreen else SuccessGreen
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = BorderStroke(
            1.dp,
            if (hasDue) accentRed.copy(alpha = 0.4f) else accentGreen.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.member.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${summary.member.designation} • ${BengaliNumberUtils.formatTaka(summary.member.monthlyDue)}/মাস",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasDue) accentRed.copy(alpha = 0.16f) else accentGreen.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (hasDue) {
                            "${BengaliNumberUtils.toBengali(summary.unpaidMonthsCount)} মাস বাকি"
                        } else {
                            "পরিশোধিত ✓"
                        },
                        color = if (hasDue) accentRed else accentGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "মোট দিয়েছেন: ${BengaliNumberUtils.toBengali(summary.paidMonthsCount)} মাস (${BengaliNumberUtils.formatTaka(summary.totalPaidAmount)})",
                    fontSize = 11.5.sp,
                    color = accentGreen,
                    fontWeight = FontWeight.Medium
                )
                if (hasDue) {
                    Text(
                        text = "বকেয়া: ${BengaliNumberUtils.formatTaka(summary.totalDueAmount)}",
                        fontSize = 11.5.sp,
                        color = accentRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (hasDue && summary.unpaidMonthsList.isNotEmpty()) {
                val monthsStr = summary.unpaidMonthsList.joinToString(", ") {
                    "${BengaliNumberUtils.getMonthName(it.month)} ${BengaliNumberUtils.toBengali(it.year % 100)}"
                }
                Text(
                    text = "বাকি মাসসমূহ: $monthsStr",
                    fontSize = 11.sp,
                    color = accentRed.copy(alpha = 0.9f)
                )
            }
        }
    }
}
