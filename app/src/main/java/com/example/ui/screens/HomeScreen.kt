package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.MiniStatCard
import com.example.ui.components.MosqueHeroBanner
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.Sand100
import com.example.ui.theme.Teal700
import com.example.ui.theme.Teal900
import com.example.ui.viewmodel.DashboardSummary

@Composable
fun HomeScreen(
    summary: DashboardSummary,
    selectedMonth: Int,
    selectedYear: Int,
    notices: List<Notice>,
    projects: List<MadrasaProject>,
    isAdmin: Boolean,
    quoteIndex: Int,
    onNextQuote: () -> Unit,
    onAdminClick: () -> Unit,
    onNavigateScreen: (AppScreen) -> Unit,
    onOpenQrDialog: () -> Unit,
    onAddMemberClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    syncStatus: CloudSyncStatus = CloudSyncStatus.Disconnected,
    onOpenSyncDialog: () -> Unit = {},
    currentTheme: com.example.ui.viewmodel.AppThemePreset = com.example.ui.viewmodel.AppThemePreset.EMERALD,
    onSelectTheme: (com.example.ui.viewmodel.AppThemePreset) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val monthName = BengaliNumberUtils.getMonthName(selectedMonth)
    val yearStr = BengaliNumberUtils.toBengali(selectedYear)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Hero Mosque Section with Quote & Admin indicator
        item {
            MosqueHeroBanner(
                isAdmin = isAdmin,
                onAdminClick = onAdminClick,
                quoteIndex = quoteIndex,
                onNextQuote = onNextQuote,
                syncStatus = syncStatus,
                onSyncClick = onOpenSyncDialog,
                currentTheme = currentTheme,
                onSelectTheme = onSelectTheme
            )
            Spacer(modifier = Modifier.height(16.dp))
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
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Quick Action Grid / Buttons
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // QR Payment Button
                    QuickActionButton(
                        title = "চাঁদা দিন (QR)",
                        subtitle = "PhonePe • GPay • Paytm",
                        icon = Icons.Default.QrCodeScanner,
                        containerColor = Color(0xFFD97706),
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenQrDialog
                    )

                    // Members List Button
                    QuickActionButton(
                        title = "সকল সদস্য",
                        subtitle = "${BengaliNumberUtils.toBengali(summary.totalMembers)} জন",
                        icon = Icons.Default.Groups,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateScreen(AppScreen.MEMBERS) }
                    )
                }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAddMemberClick,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন সদস্য", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onAddExpenseClick,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ব্যয় এন্ট্রি", fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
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
                    iconBgColor = Emerald100,
                    iconTint = Emerald700,
                    modifier = Modifier.weight(1f)
                )

                MiniStatCard(
                    title = "সর্বমোট ব্যয়",
                    value = BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime),
                    subtext = "মাদ্রাসার যাবতীয় খরচ",
                    icon = Icons.Default.ReceiptLong,
                    iconBgColor = Gold100,
                    iconTint = Gold600,
                    modifier = Modifier.weight(1f)
                )
            }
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
                        tint = Emerald800,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "জরুরি নোটিশ বোর্ড",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                TextButton(onClick = { onNavigateScreen(AppScreen.NOTICES) }) {
                    Text("সব নোটিশ", fontSize = 12.sp, color = Emerald800)
                }
            }
        }

        // Latest Notices Preview (Up to 2 items)
        val previewNotices = notices.take(2)
        if (previewNotices.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("কোনো সক্রিয় নোটিশ নেই", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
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
                        tint = Gold600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "মাদ্রাসার উন্নয়ন প্রকল্প",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                TextButton(onClick = { onNavigateScreen(AppScreen.NOTICES) }) {
                    Text("বিস্তারিত", fontSize = 12.sp, color = Gold600)
                }
            }
        }

        // Development Projects Preview (Up to 2 items)
        val previewProjects = projects.take(2)
        items(previewProjects) { project ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                HomeProjectItem(project = project)
            }
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = title,
                    color = contentColor,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = contentColor.copy(alpha = 0.85f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun HomeNoticeItem(notice: Notice) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (notice.isPinned) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Gold100,
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = "পিন্ড",
                                color = Gold600,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = notice.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
    val percentage = if (project.targetAmount > 0) {
        ((project.raisedAmount.toDouble() / project.targetAmount.toDouble()) * 100).toInt()
    } else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (project.status) {
                        "সম্পন্ন" -> Emerald100
                        "পরিকল্পিত" -> Gold100
                        else -> Teal700.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = project.status,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (project.status) {
                            "সম্পন্ন" -> Emerald700
                            "পরিকল্পিত" -> Gold600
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
                color = if (project.status == "সম্পন্ন") Emerald700 else Gold500,
                trackColor = Sand100
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "সংগৃহীত: ${BengaliNumberUtils.formatTaka(project.raisedAmount)}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "লক্ষ্য: ${BengaliNumberUtils.formatTaka(project.targetAmount)} (${BengaliNumberUtils.toBengali(percentage)}%)",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
