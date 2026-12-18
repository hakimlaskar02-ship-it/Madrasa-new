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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DueRecord
import com.example.data.model.Member
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.components.Extruded3DText
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.Sand100
import com.example.ui.theme.SuccessBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal800
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PAYMENT_METHODS = listOf(
    "PhonePe",
    "Google Pay (GPay)",
    "Paytm",
    "UPI ট্রান্সফার",
    "ব্যাংক জমা (NEFT/IMPS)",
    "ক্যাশ (Cash)"
)

@Composable
fun DuesScreen(
    members: List<Member>,
    dues: List<DueRecord>,
    selectedYear: Int,
    selectedMonth: Int,
    isAdmin: Boolean,
    onNavigateMonth: (Int) -> Unit,
    onToggleDueStatus: (Member, DueRecord?) -> Unit,
    onRecordDuePayment: (memberId: Long, amount: Int, isPaid: Boolean, method: String, note: String, date: String) -> Unit,
    onShareReport: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Paid, 2: Unpaid
    var searchQuery by remember { mutableStateOf("") }
    var activePaymentMember by remember { mutableStateOf<Pair<Member, DueRecord?>?>(null) }

    val monthName = BengaliNumberUtils.getMonthName(selectedMonth)
    val yearStr = BengaliNumberUtils.toBengali(selectedYear)

    val memberIds = remember(members) { members.map { it.id }.toSet() }
    val validDues = remember(dues, memberIds) { dues.filter { it.memberId in memberIds } }

    // Compute status map: memberId -> DueRecord
    val duesMap = remember(validDues) {
        validDues.associateBy { it.memberId }
    }

    val totalMembers = members.size
    val paidDues = validDues.filter { it.isPaid }
    val paidCount = paidDues.size
    val unpaidCount = (totalMembers - paidCount).coerceAtLeast(0)
    val totalCollected = paidDues.sumOf { it.amountPaid.toLong() }
    val expectedTotal = members.sumOf { it.monthlyDue.toLong() }
    val pendingAmount = (expectedTotal - totalCollected).coerceAtLeast(0)

    // Filter members list based on tab and search
    val filteredMemberList = members.filter { member ->
        val record = duesMap[member.id]
        val isPaid = record?.isPaid ?: false

        val matchesTab = when (selectedTab) {
            1 -> isPaid
            2 -> !isPaid
            else -> true
        }

        val matchesSearch = searchQuery.isBlank() ||
                member.name.contains(searchQuery, ignoreCase = true) ||
                member.phone.contains(searchQuery, ignoreCase = true) ||
                member.designation.contains(searchQuery, ignoreCase = true)

        matchesTab && matchesSearch
    }

    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(madrasaColors.canvasBgTop, madrasaColors.canvasBgBottom)
                )
            )
    ) {
        // Month-Year Navigation Bar
        Surface(
            color = madrasaColors.headerBg,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onNavigateMonth(-1) }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "পূর্ববর্তী মাস",
                            tint = Gold400
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Extruded3DText(
                            text = "$monthName $yearStr",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            shadowColor = Color.Black.copy(alpha = 0.55f),
                            extrudeOffsetX = 0.9.dp,
                            extrudeOffsetY = 1.5.dp
                        )
                        Extruded3DText(
                            text = "মাসিক চাঁদা আদায় খাতা",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                color = Gold100,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            shadowColor = Color.Black.copy(alpha = 0.50f),
                            extrudeOffsetX = 0.7.dp,
                            extrudeOffsetY = 1.1.dp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onShareReport != null) {
                            IconButton(
                                onClick = onShareReport
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "সব মাসের রিপোর্ট শেয়ার করুন",
                                    tint = Gold300
                                )
                            }
                        }
                        IconButton(
                            onClick = { onNavigateMonth(1) }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "পরবর্তী মাস",
                                tint = Gold400
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mini stats row inside header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DuesHeaderMetric(label = "পরিশোধিত", value = "${BengaliNumberUtils.toBengali(paidCount)} জন", color = Emerald100)
                    DuesHeaderMetric(label = "বকেয়া", value = "${BengaliNumberUtils.toBengali(unpaidCount)} জন", color = Gold100)
                    DuesHeaderMetric(label = "মোট আদায়", value = BengaliNumberUtils.formatTaka(totalCollected), color = Gold400)
                    DuesHeaderMetric(label = "বকেয়া টাকা", value = BengaliNumberUtils.formatTaka(pendingAmount), color = Color.White.copy(alpha = 0.8f))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("সদস্যের নাম বা মোবাইল খুঁজুন...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = madrasaColors.headerBgSecondary.copy(alpha = 0.7f),
                        unfocusedContainerColor = madrasaColors.headerBgSecondary.copy(alpha = 0.4f),
                        focusedBorderColor = madrasaColors.headerAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    )
                )
            }
        }

        // Filter Tabs (সব, পরিশোধিত, বকেয়া)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF0E3066),
            contentColor = com.example.ui.theme.LuxuryBrightGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = com.example.ui.theme.LuxuryBrightGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        "সকল (${BengaliNumberUtils.toBengali(totalMembers)})",
                        fontSize = 12.5.sp,
                        color = if (selectedTab == 0) com.example.ui.theme.LuxuryBrightGold else Color(0xFFCDE2FC),
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        "পরিশোধিত (${BengaliNumberUtils.toBengali(paidCount)})",
                        fontSize = 12.5.sp,
                        color = Color(0xFF6EE7B7),
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    Text(
                        "বকেয়া (${BengaliNumberUtils.toBengali(unpaidCount)})",
                        fontSize = 12.5.sp,
                        color = Color(0xFFF87171),
                        fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }

        // Member Dues List
        if (filteredMemberList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "এখনও কোনো তথ্য পাওয়া যায়নি",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredMemberList, key = { it.id }) { member ->
                    val record = duesMap[member.id]
                    MemberDueCard(
                        member = member,
                        dueRecord = record,
                        isAdmin = isAdmin,
                        onQuickToggle = { onToggleDueStatus(member, record) },
                        onOpenPaymentDialog = { activePaymentMember = Pair(member, record) }
                    )
                }
            }
        }
    }

    // Payment Details Dialog (Admin)
    activePaymentMember?.let { (member, record) ->
        PaymentEntryDialog(
            member = member,
            record = record,
            monthName = monthName,
            yearStr = yearStr,
            onDismiss = { activePaymentMember = null },
            onSave = { amount, isPaid, method, note, date ->
                onRecordDuePayment(member.id, amount, isPaid, method, note, date)
                activePaymentMember = null
            }
        )
    }
}

@Composable
fun DuesHeaderMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 10.5.sp)
        Text(text = value, color = color, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MemberDueCard(
    member: Member,
    dueRecord: DueRecord?,
    isAdmin: Boolean,
    onQuickToggle: () -> Unit,
    onOpenPaymentDialog: () -> Unit
) {
    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current
    val isPaid = dueRecord?.isPaid ?: false
    val paidAmount = dueRecord?.amountPaid ?: 0
    val accentGreen = Color(0xFF4ADE80)
    val accentRed = com.example.ui.theme.DangerCoral

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Icon Indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isPaid) accentGreen.copy(alpha = 0.16f) else accentRed.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPaid) Icons.Default.CheckCircle else Icons.Default.HourglassBottom,
                    contentDescription = null,
                    tint = if (isPaid) accentGreen else accentRed,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Member Info & Due Amount
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = member.designation,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "•",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ধার্য: ${BengaliNumberUtils.formatTaka(member.monthlyDue)}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = com.example.ui.theme.LuxuryBrightGold
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Payment Meta
                if (isPaid) {
                    Text(
                        text = "পরিশোধিত: ${BengaliNumberUtils.formatTaka(paidAmount)} (${dueRecord?.paymentMethod?.takeIf { it.isNotBlank() && it != "নগদ" } ?: "ক্যাশ (Cash)"}${if (dueRecord?.paymentDate?.isNotBlank() == true) " • ${dueRecord.paymentDate}" else ""})",
                        fontSize = 10.5.sp,
                        color = accentGreen,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = "বকেয়া রয়েছে",
                        fontSize = 10.5.sp,
                        color = accentRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Action Buttons for Admin or Status Tag for Viewer
            if (isAdmin) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPaid) {
                        OutlinedButton(
                            onClick = onOpenPaymentDialog,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF569BF0)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("সম্পাদনা", fontSize = 11.sp, color = Color(0xFFD6E9FF))
                        }
                    } else {
                        Button(
                            onClick = onOpenPaymentDialog,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("জমা দিন", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPaid) accentGreen.copy(alpha = 0.16f) else accentRed.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isPaid) "পরিশোধিত" else "বকেয়া",
                        color = if (isPaid) accentGreen else accentRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentEntryDialog(
    member: Member,
    record: DueRecord?,
    monthName: String,
    yearStr: String,
    onDismiss: () -> Unit,
    onSave: (amount: Int, isPaid: Boolean, method: String, note: String, date: String) -> Unit
) {
    val initialAmount = if (record != null && record.amountPaid > 0) record.amountPaid else member.monthlyDue
    val initialPaid = record?.isPaid ?: true
    val rawMethod = record?.paymentMethod ?: ""
    val initialMethod = when {
        rawMethod.isBlank() -> "PhonePe"
        rawMethod == "নগদ" -> "ক্যাশ (Cash)"
        rawMethod.contains("বিকাশ") || rawMethod.contains("bKash", ignoreCase = true) -> "PhonePe"
        rawMethod.contains("নগদ অ্যাপ") || rawMethod.contains("Nagad", ignoreCase = true) -> "Google Pay (GPay)"
        rawMethod.contains("রকেট") || rawMethod.contains("Rocket", ignoreCase = true) -> "Paytm"
        else -> rawMethod
    }
    val initialNote = record?.receiptNote ?: ""
    val initialDate = record?.paymentDate?.ifBlank {
        SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
    } ?: SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())

    var amountText by remember { mutableStateOf(initialAmount.toString()) }
    var isPaid by remember { mutableStateOf(initialPaid) }
    var paymentMethod by remember { mutableStateOf(initialMethod) }
    var receiptNote by remember { mutableStateOf(initialNote) }
    var paymentDate by remember { mutableStateOf(initialDate) }
    var isMethodExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "চাঁদা জমা এন্ট্রি",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text(
                    text = "${member.name} • $monthName $yearStr",
                    fontSize = 12.sp,
                    color = com.example.ui.theme.LuxuryBrightGold,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Paid / Unpaid Switch Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isPaid = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaid) SuccessGreen else Color(0xFF1A4994),
                            contentColor = if (isPaid) Color.White else Color(0xFFD6E9FF)
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("পরিশোধিত", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { isPaid = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isPaid) DangerRed else Color(0xFF1A4994),
                            contentColor = if (!isPaid) Color.White else Color(0xFFD6E9FF)
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("বকেয়া", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (isPaid) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("জমার পরিমাণ (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Payment Method Dropdown
                    ExposedDropdownMenuBox(
                        expanded = isMethodExpanded,
                        onExpandedChange = { isMethodExpanded = !isMethodExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = paymentMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("পরিশোধের মাধ্যম") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMethodExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = isMethodExpanded,
                            onDismissRequest = { isMethodExpanded = false }
                        ) {
                            PAYMENT_METHODS.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method) },
                                    onClick = {
                                        paymentMethod = method
                                        isMethodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = paymentDate,
                        onValueChange = { paymentDate = it },
                        label = { Text("পরিশোধের তারিখ (দিন-মাস-বছর)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = receiptNote,
                        onValueChange = { receiptNote = it },
                        label = { Text("রশিদ নম্বর / নোট (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "সদস্যের এই মাসের স্ট্যাটাস বকেয়া হিসেবে সেভ হবে।",
                        fontSize = 12.5.sp,
                        color = com.example.ui.theme.DangerCoral
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: member.monthlyDue
                    onSave(amount, isPaid, paymentMethod, receiptNote, paymentDate)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
            ) {
                Text("বাতিল")
            }
        }
    )
}
