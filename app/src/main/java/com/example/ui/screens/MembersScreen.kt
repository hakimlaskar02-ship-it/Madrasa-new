package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DueRecord
import com.example.data.model.Member
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.components.Extruded3DText
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.SuccessBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.util.ImagePickerOptionDialog
import com.example.ui.util.ImageUtils
import com.example.ui.util.SmartImage
import com.example.ui.viewmodel.MemberDuesSummary
import com.example.ui.viewmodel.MonthDueItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AVATAR_COLORS = listOf(
    Color(0xFF064E3B),
    Color(0xFF086375),
    Color(0xFFB45309),
    Color(0xFF1E3A8A),
    Color(0xFF4C1D95),
    Color(0xFF701A75)
)

private val DESIGNATION_OPTIONS = listOf(
    "সভাপতি",
    "সহ-সভাপতি",
    "সাধারণ সম্পাদক",
    "যুগ্ম সাধারণ সম্পাদক",
    "কোষাধ্যক্ষ",
    "সহ-কোষাধ্যক্ষ",
    "সাংগঠনিক সম্পাদক",
    "প্রচার সম্পাদক",
    "কার্যনির্বাহী সদস্য",
    "সম্মানিত উপদেষ্টা",
    "সাধারণ সদস্য"
)

@Composable
fun MembersScreen(
    members: List<Member>,
    memberDuesSummaries: Map<Long, MemberDuesSummary>,
    allDues: List<DueRecord>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedDesignation: String,
    onDesignationSelected: (String) -> Unit,
    isAdmin: Boolean,
    onAddMember: (name: String, phone: String, address: String, designation: String, due: Int, photoUrl: String, joinedDate: String) -> Unit,
    onUpdateMember: (Member) -> Unit,
    onDeleteMember: (Member) -> Unit,
    onRecordDuePaymentForMonth: (memberId: Long, year: Int, month: Int, amount: Int, isPaid: Boolean, method: String, note: String, date: String) -> Unit,
    onShareMemberDue: (MemberDuesSummary) -> Unit,
    onOpenFullReport: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val madrasaColors = LocalMadrasaColors.current

    var showAddDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<Member?>(null) }
    var memberToDelete by remember { mutableStateOf<Member?>(null) }
    var memberIdToViewDetails by remember { mutableStateOf<Long?>(null) }
    var activeMonthPayment by remember { mutableStateOf<Pair<Member, MonthDueItem>?>(null) }

    // Due status filter: 0 = All, 1 = Has Unpaid Dues, 2 = All Paid
    var dueStatusFilter by remember { mutableIntStateOf(0) }
    var sortByHighestDue by remember { mutableStateOf(false) }

    val filterChips = listOf("সব") + DESIGNATION_OPTIONS.take(5)

    // Overall statistics for filtered/all members
    val allSummaries = remember(members, memberDuesSummaries) {
        members.map { m -> memberDuesSummaries[m.id] }
    }
    val membersWithDuesCount = remember(allSummaries) {
        allSummaries.count { (it?.unpaidMonthsCount ?: 0) > 0 }
    }
    val membersClearCount = remember(allSummaries) {
        allSummaries.count { (it?.unpaidMonthsCount ?: 0) == 0 }
    }
    val totalPendingAmountAllMembers = remember(allSummaries) {
        allSummaries.sumOf { it?.totalDueAmount ?: 0L }
    }

    val displayedMembers = remember(members, memberDuesSummaries, dueStatusFilter, sortByHighestDue) {
        val statusFiltered = when (dueStatusFilter) {
            1 -> members.filter { (memberDuesSummaries[it.id]?.unpaidMonthsCount ?: 0) > 0 }
            2 -> members.filter { (memberDuesSummaries[it.id]?.unpaidMonthsCount ?: 0) == 0 }
            else -> members
        }
        if (sortByHighestDue) {
            statusFiltered.sortedByDescending { memberDuesSummaries[it.id]?.totalDueAmount ?: 0L }
        } else {
            statusFiltered
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = madrasaColors.fabContainer,
                    contentColor = madrasaColors.fabContent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .padding(bottom = 72.dp)
                        .testTag("add_member_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "নতুন সদস্য")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন সদস্য", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(madrasaColors.canvasBgTop, madrasaColors.canvasBgBottom)
                    )
                )
                .padding(padding)
        ) {
            // Header Bar with high-contrast background
            Surface(
                color = madrasaColors.headerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Extruded3DText(
                                text = "কমিটির সদস্যবৃন্দ",
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                extrudeColor = Color(0xFF031430),
                                highlightColor = Color.Transparent,
                                shadowColor = Color.Black.copy(alpha = 0.55f),
                                extrudeOffsetX = 0.9.dp,
                                extrudeOffsetY = 1.5.dp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Extruded3DText(
                                text = "মোট ${BengaliNumberUtils.toBengali(members.size)} জন সদস্য নিবন্ধিত",
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = HindSiliguriFontFamily,
                                    color = madrasaColors.headerAccent,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                extrudeColor = Color(0xFF031430),
                                highlightColor = Color.Transparent,
                                shadowColor = Color.Black.copy(alpha = 0.50f),
                                extrudeOffsetX = 0.7.dp,
                                extrudeOffsetY = 1.2.dp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenFullReport,
                                modifier = Modifier.testTag("members_full_report_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "সব মাসের রিপোর্ট শেয়ার করুন",
                                    tint = madrasaColors.headerAccent
                                )
                            }

                            if (isAdmin) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = madrasaColors.fabContainer.copy(alpha = 0.3f),
                                    border = BorderStroke(1.dp, madrasaColors.headerAccent.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "অ্যাডমিন মোড",
                                        color = madrasaColors.headerAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Overall Dues Summary Card inside Header
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = madrasaColors.headerBgSecondary.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "বকেয়া বাকি আছে",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.5.sp
                                )
                                Text(
                                    text = "${BengaliNumberUtils.toBengali(membersWithDuesCount)} জন সদস্য",
                                    color = if (membersWithDuesCount > 0) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "সর্বমোট পাওনা বকেয়া",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.5.sp
                                )
                                Extruded3DText(
                                    text = BengaliNumberUtils.formatTaka(totalPendingAmountAllMembers),
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = HindSiliguriFontFamily,
                                        color = madrasaColors.headerAccent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    extrudeColor = Color(0xFF031430),
                                    highlightColor = Color.Transparent,
                                    shadowColor = Color.Black.copy(alpha = 0.55f),
                                    extrudeOffsetX = 0.8.dp,
                                    extrudeOffsetY = 1.3.dp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search Input with crisp high-contrast styling
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("member_search_input"),
                        placeholder = { Text("নাম, মোবাইল বা পদবি দিয়ে খুঁজুন...", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = madrasaColors.headerAccent)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = madrasaColors.headerBgSecondary.copy(alpha = 0.8f),
                            unfocusedContainerColor = madrasaColors.headerBgSecondary.copy(alpha = 0.45f),
                            focusedBorderColor = madrasaColors.headerAccent,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            // Due Status Filter & Sort Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = dueStatusFilter == 0,
                    onClick = { dueStatusFilter = 0 },
                    label = { Text("সবাই (${BengaliNumberUtils.toBengali(members.size)})", fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = Color(0xFF153E80),
                        labelColor = Color(0xFFD6E9FF)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                FilterChip(
                    selected = dueStatusFilter == 1,
                    onClick = { dueStatusFilter = 1 },
                    label = {
                        Text(
                            "বকেয়া আছে (${BengaliNumberUtils.toBengali(membersWithDuesCount)})",
                            fontSize = 11.5.sp,
                            fontWeight = if (dueStatusFilter == 1) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DangerRed,
                        selectedLabelColor = Color.White,
                        containerColor = com.example.ui.theme.DangerCoral.copy(alpha = 0.18f),
                        labelColor = Color(0xFFFCA5A5)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                FilterChip(
                    selected = dueStatusFilter == 2,
                    onClick = { dueStatusFilter = 2 },
                    label = { Text("পরিশোধিত (${BengaliNumberUtils.toBengali(membersClearCount)})", fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SuccessGreen,
                        selectedLabelColor = Color.White,
                        containerColor = com.example.ui.theme.LuxuryMintGreen.copy(alpha = 0.18f),
                        labelColor = Color(0xFF6EE7B7)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                FilterChip(
                    selected = sortByHighestDue,
                    onClick = { sortByHighestDue = !sortByHighestDue },
                    leadingIcon = {
                        Icon(
                            Icons.Default.SwapVert,
                            contentDescription = "Sort by due",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("বেশি বকেয়া আগে", fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        containerColor = Color(0xFF153E80),
                        labelColor = Color(0xFFD6E9FF)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Designation Filter Scrollable Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterChips.forEach { designation ->
                    val isSelected = selectedDesignation == designation
                    FilterChip(
                        selected = isSelected,
                        onClick = { onDesignationSelected(designation) },
                        label = { Text(designation, fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2B7DE9),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF143C7B),
                            labelColor = Color(0xFFCDE2FC)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            // Members List
            if (displayedMembers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "এখনও কোনো তথ্য পাওয়া যায়নি",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayedMembers, key = { it.id }) { member ->
                        val summary = memberDuesSummaries[member.id]
                        MemberCard(
                            member = member,
                            duesSummary = summary,
                            isAdmin = isAdmin,
                            onCardClick = { memberIdToViewDetails = member.id },
                            onEditClick = { memberToEdit = member },
                            onDeleteClick = { memberToDelete = member },
                            onCallClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }

    // Add Member Dialog
    if (showAddDialog) {
        val todayStr = remember { SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date()) }
        MemberFormDialog(
            title = "নতুন সদস্য যোগ করুন",
            initialName = "",
            initialPhone = "",
            initialAddress = "",
            initialDesignation = "সাধারণ সদস্য",
            initialDue = 500,
            initialPhotoUrl = "",
            initialJoinedDate = todayStr,
            onDismiss = { showAddDialog = false },
            onSave = { name, phone, address, designation, due, photoUrl, joinedDate ->
                onAddMember(name, phone, address, designation, due, photoUrl, joinedDate)
                showAddDialog = false
            }
        )
    }

    // Edit Member Dialog
    memberToEdit?.let { member ->
        MemberFormDialog(
            title = "সদস্য তথ্য সম্পাদনা",
            initialName = member.name,
            initialPhone = member.phone,
            initialAddress = member.address,
            initialDesignation = member.designation,
            initialDue = member.monthlyDue,
            initialPhotoUrl = member.photoUrl,
            initialJoinedDate = member.joinedDate,
            onDismiss = { memberToEdit = null },
            onSave = { name, phone, address, designation, due, photoUrl, joinedDate ->
                onUpdateMember(
                    member.copy(
                        name = name,
                        phone = phone,
                        address = address,
                        designation = designation,
                        monthlyDue = due,
                        photoUrl = photoUrl,
                        joinedDate = joinedDate
                    )
                )
                memberToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    memberToDelete?.let { member ->
        AlertDialog(
            onDismissRequest = { memberToDelete = null },
            title = { Text("সদস্য মুছে ফেলবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("${member.name} কে সদস্য তালিকা থেকে মুছে ফেলতে চান? ডাটাবেস থেকে এটি সাথে সাথে সবার ফোন থেকেও মুছে যাবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMember(member)
                        memberToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { memberToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
                ) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Member Details & Full Month-by-Month Dues Ledger Dialog
    memberIdToViewDetails?.let { targetId ->
        val currentMember = members.find { it.id == targetId }
        val currentSummary = memberDuesSummaries[targetId]
        if (currentMember != null) {
            MemberDetailsDialog(
                member = currentMember,
                duesSummary = currentSummary,
                isAdmin = isAdmin,
                onDismiss = { memberIdToViewDetails = null },
                onEdit = {
                    memberIdToViewDetails = null
                    memberToEdit = currentMember
                },
                onCall = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${currentMember.phone}"))
                    context.startActivity(intent)
                },
                onShareDue = {
                    if (currentSummary != null) {
                        onShareMemberDue(currentSummary)
                    }
                },
                onMonthClick = { monthItem ->
                    if (isAdmin) {
                        activeMonthPayment = Pair(currentMember, monthItem)
                    }
                }
            )
        }
    }

    // Per-Month Payment Entry Dialog (triggered from Member Details Ledger)
    activeMonthPayment?.let { (member, monthItem) ->
        val existingRecord = remember(allDues, member.id, monthItem.year, monthItem.month) {
            allDues.find {
                it.memberId == member.id && it.year == monthItem.year && it.month == monthItem.month
            }
        }
        val monthName = BengaliNumberUtils.getMonthName(monthItem.month)
        val yearStr = BengaliNumberUtils.toBengali(monthItem.year)
        PaymentEntryDialog(
            member = member,
            record = existingRecord,
            monthName = monthName,
            yearStr = yearStr,
            onDismiss = { activeMonthPayment = null },
            onSave = { amount, isPaid, method, note, date ->
                onRecordDuePaymentForMonth(
                    member.id,
                    monthItem.year,
                    monthItem.month,
                    amount,
                    isPaid,
                    method,
                    note,
                    date
                )
                activeMonthPayment = null
            }
        )
    }
}

@Composable
fun MemberCard(
    member: Member,
    duesSummary: MemberDuesSummary?,
    isAdmin: Boolean,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCallClick: () -> Unit
) {
    val madrasaColors = LocalMadrasaColors.current
    val initial = if (member.name.isNotBlank()) member.name.take(1) else "স"
    val avatarBg = AVATAR_COLORS[member.avatarColorIndex % AVATAR_COLORS.size]
    val unpaidCount = duesSummary?.unpaidMonthsCount ?: 0
    val totalDue = duesSummary?.totalDueAmount ?: 0L
    val paidCount = duesSummary?.paidMonthsCount ?: 0

    Card(
        onClick = onCardClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_card_${member.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar Circle with Photo Support
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(avatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (member.photoUrl.isNotBlank()) {
                        SmartImage(
                            model = member.photoUrl,
                            contentDescription = member.name,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = initial,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = initial,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Member Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = member.designation,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "${BengaliNumberUtils.formatTaka(member.monthlyDue)}/মাস",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = member.phone,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Action Buttons (48dp default touch target)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCallClick) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "কল করুন",
                            tint = Color(0xFF66B2FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (isAdmin) {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "সম্পাদনা",
                                tint = com.example.ui.theme.LuxuryBrightGold,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        IconButton(onClick = onDeleteClick) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "মুছে ফেলুন",
                                tint = com.example.ui.theme.DangerCoral,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Per-Member Dues Status Bar (Shows how many months & amount are pending)
            val dueAccentRed = com.example.ui.theme.DangerCoral
            val dueAccentGreen = Color(0xFF4ADE80)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (unpaidCount > 0) {
                    dueAccentRed.copy(alpha = 0.16f)
                } else {
                    dueAccentGreen.copy(alpha = 0.16f)
                },
                border = BorderStroke(
                    1.dp,
                    if (unpaidCount > 0) dueAccentRed.copy(alpha = 0.36f) else dueAccentGreen.copy(alpha = 0.36f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (unpaidCount > 0) Icons.Default.WarningAmber else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (unpaidCount > 0) dueAccentRed else dueAccentGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            if (unpaidCount > 0) {
                                Text(
                                    text = "${BengaliNumberUtils.toBengali(unpaidCount)} মাস বাকি • ${BengaliNumberUtils.formatTaka(totalDue)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = dueAccentRed
                                )
                                val monthsPreview = duesSummary?.unpaidMonthsList
                                    ?.take(3)
                                    ?.joinToString(", ") {
                                        "${BengaliNumberUtils.getMonthName(it.month).take(4)} ${BengaliNumberUtils.toBengali(it.year % 100)}"
                                    } ?: ""
                                val extraCount = (unpaidCount - 3).coerceAtLeast(0)
                                if (monthsPreview.isNotBlank()) {
                                    Text(
                                        text = if (extraCount > 0) {
                                            "বাকি: $monthsPreview +${BengaliNumberUtils.toBengali(extraCount)} মাস"
                                        } else {
                                            "বাকি: $monthsPreview"
                                        },
                                        fontSize = 10.5.sp,
                                        color = Color(0xFFFCA5A5),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Text(
                                    text = "কোনো বকেয়া নেই ✓",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = dueAccentGreen
                                )
                                Text(
                                    text = "জমা: ${BengaliNumberUtils.toBengali(paidCount)} মাস (${BengaliNumberUtils.formatTaka(duesSummary?.totalPaidAmount ?: 0L)})",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF86EFAC)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (unpaidCount > 0) DangerRed else MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = if (isAdmin && unpaidCount > 0) "হিসাব / জমা" else "বিস্তারিত",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberFormDialog(
    title: String,
    initialName: String,
    initialPhone: String,
    initialAddress: String,
    initialDesignation: String,
    initialDue: Int,
    initialPhotoUrl: String = "",
    initialJoinedDate: String = "",
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, address: String, designation: String, due: Int, photoUrl: String, joinedDate: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var address by remember { mutableStateOf(initialAddress) }
    var designation by remember { mutableStateOf(initialDesignation) }
    var dueText by remember { mutableStateOf(initialDue.toString()) }
    var photoUrl by remember { mutableStateOf(initialPhotoUrl) }
    var joinedDate by remember { mutableStateOf(initialJoinedDate) }
    var isDesignationExpanded by remember { mutableStateOf(false) }
    var showImagePickerDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            photoUrl = ImageUtils.bitmapToBase64(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUrl = ImageUtils.uriToBase64(context, uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Photo Selector Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable { showImagePickerDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUrl.isNotBlank()) {
                            SmartImage(
                                model = photoUrl,
                                contentDescription = "Member photo",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Upload Photo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (photoUrl.isNotBlank()) "ছবি যুক্ত করা হয়েছে" else "সদস্যের ছবি যোগ করুন (ঐচ্ছিক)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            TextButton(
                                onClick = { showImagePickerDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF93C5FD))
                            ) {
                                Text(if (photoUrl.isNotBlank()) "ছবি পরিবর্তন" else "ছবি তুলুন / বাছুন", fontSize = 11.5.sp)
                            }
                            if (photoUrl.isNotBlank()) {
                                TextButton(
                                    onClick = { photoUrl = "" },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("মুছে দিন", color = com.example.ui.theme.DangerCoral, fontSize = 11.5.sp)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("সদস্যের পুরো নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("ঠিকানা / গ্রাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Designation Dropdown
                ExposedDropdownMenuBox(
                    expanded = isDesignationExpanded,
                    onExpandedChange = { isDesignationExpanded = !isDesignationExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = designation,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("কমিটির পদবি") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDesignationExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isDesignationExpanded,
                        onDismissRequest = { isDesignationExpanded = false }
                    ) {
                        DESIGNATION_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    designation = option
                                    isDesignationExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dueText,
                    onValueChange = { dueText = it },
                    label = { Text("ধার্যকৃত মাসিক চাঁদা (টাকা ₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = joinedDate,
                    onValueChange = { joinedDate = it },
                    label = { Text("শুরুর / যোগদানের তারিখ (দিন-মাস-বছর)") },
                    placeholder = { Text("যেমন: 01-09-2026") },
                    supportingText = {
                        Text(
                            text = "এই মাস থেকেই বকেয়া হিসাব গণনা শুরু হবে",
                            fontSize = 10.5.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val due = dueText.toIntOrNull() ?: 500
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(name.trim(), phone.trim(), address.trim(), designation, due, photoUrl, joinedDate.trim())
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank(),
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

    if (showImagePickerDialog) {
        ImagePickerOptionDialog(
            onDismiss = { showImagePickerDialog = false },
            onPickFromGallery = {
                galleryLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onTakePhoto = {
                cameraLauncher.launch(null)
            }
        )
    }
}

@Composable
fun MemberDetailsDialog(
    member: Member,
    duesSummary: MemberDuesSummary?,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onCall: () -> Unit,
    onShareDue: () -> Unit,
    onMonthClick: (MonthDueItem) -> Unit
) {
    val unpaidCount = duesSummary?.unpaidMonthsCount ?: 0
    val totalDue = duesSummary?.totalDueAmount ?: 0L
    val paidCount = duesSummary?.paidMonthsCount ?: 0
    val totalPaid = duesSummary?.totalPaidAmount ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        if (member.photoUrl.isNotBlank()) {
                            SmartImage(
                                model = member.photoUrl,
                                contentDescription = member.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = member.name.take(1),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(member.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(member.designation, fontSize = 12.sp, color = com.example.ui.theme.LuxuryBrightGold, fontWeight = FontWeight.SemiBold)
                    }
                }

                IconButton(onClick = onShareDue) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "হিসাব শেয়ার করুন",
                        tint = com.example.ui.theme.LuxuryBrightGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Summary Box for Unpaid & Paid Months
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (unpaidCount > 0) Color(0xFF471525) else Color(0xFF093B2C),
                        border = BorderStroke(
                            1.dp,
                            if (unpaidCount > 0) Color(0xFFF87171).copy(alpha = 0.55f) else Color(0xFF4ADE80).copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "বকেয়া বাকি",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unpaidCount > 0) Color(0xFFFCA5A5) else Color(0xFF86EFAC)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (unpaidCount > 0) "${BengaliNumberUtils.toBengali(unpaidCount)} মাস" else "০ মাস ✓",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (unpaidCount > 0) Color(0xFFFF8A8A) else Color(0xFF4ADE80)
                            )
                            Text(
                                text = BengaliNumberUtils.formatTaka(totalDue),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF16438A),
                        border = BorderStroke(1.dp, Color(0xFF5CA4FF).copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "মোট পরিশোধ",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFBFDBFE)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${BengaliNumberUtils.toBengali(paidCount)} মাস",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = com.example.ui.theme.LuxuryBrightGold
                            )
                            Text(
                                text = BengaliNumberUtils.formatTaka(totalPaid),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Basic Info
                DetailRow(icon = Icons.Default.Phone, label = "মোবাইল:", value = member.phone)
                DetailRow(icon = Icons.Default.LocationOn, label = "ঠিকানা:", value = member.address.ifBlank { "উল্লেখ নেই" })
                DetailRow(icon = Icons.Default.Payments, label = "মাসিক চাঁদা:", value = "${BengaliNumberUtils.formatTaka(member.monthlyDue)} / প্রতি মাস")
                if (member.joinedDate.isNotBlank()) {
                    DetailRow(icon = Icons.Default.Person, label = "হিসাব শুরু:", value = member.joinedDate)
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 2.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )

                // Month-by-Month Breakdown Ledger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = com.example.ui.theme.LuxuryBrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "মাসভিত্তিক চাঁদার খাতা",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (isAdmin) {
                        Text(
                            text = "ট্যাপ করে জমা নিন",
                            fontSize = 10.5.sp,
                            color = com.example.ui.theme.LuxuryBrightGold,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                val trackedMonths = duesSummary?.allTrackedMonths.orEmpty()
                if (trackedMonths.isEmpty()) {
                    Text(
                        text = "কোনো মাসের রেকর্ড নেই",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        trackedMonths.forEach { item ->
                            val mName = BengaliNumberUtils.getMonthName(item.month)
                            val yStr = BengaliNumberUtils.toBengali(item.year)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (item.isPaid) Color(0xFF0A392C) else Color(0xFF431624),
                                border = BorderStroke(
                                    1.dp,
                                    if (item.isPaid) Color(0xFF34D399).copy(alpha = 0.45f) else Color(0xFFF87171).copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isAdmin) Modifier.clickable { onMonthClick(item) } else Modifier
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$mName $yStr",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = Color.White
                                        )
                                        if (item.isPaid) {
                                            val methodStr = item.paymentMethod.takeIf { it.isNotBlank() && it != "নগদ" } ?: "ক্যাশ (Cash)"
                                            Text(
                                                text = "${BengaliNumberUtils.formatTaka(item.amountPaid)} • $methodStr" +
                                                    if (item.paymentDate.isNotBlank()) " (${item.paymentDate})" else "",
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF6EE7B7)
                                            )
                                        } else {
                                            Text(
                                                text = "বকেয়া: ${BengaliNumberUtils.formatTaka(item.expectedAmount)}",
                                                fontSize = 10.5.sp,
                                                color = Color(0xFFFCA5A5),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (item.isPaid) SuccessGreen else DangerRed
                                    ) {
                                        Text(
                                            text = when {
                                                item.isPaid && isAdmin -> "পরিশোধিত ✎"
                                                item.isPaid -> "পরিশোধিত ✓"
                                                isAdmin -> "জমা নিন"
                                                else -> "বকেয়া"
                                            },
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কল")
                }
                if (isAdmin) {
                    OutlinedButton(
                        onClick = onEdit,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF93C5FD)),
                        border = BorderStroke(1.dp, Color(0xFF5CA4FF))
                    ) {
                        Text("সম্পাদনা")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
            ) {
                Text("বন্ধ করুন")
            }
        }
    )
}

@Composable
fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF66B2FF), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(6.dp))
        Text(value, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}
