package com.example.ui.screens



import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.model.MadrasaProject
import com.example.data.model.Notice
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.components.Extruded3DText
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.Sand100
import com.example.ui.theme.Teal700
import com.example.ui.theme.WarningBg
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NOTICE_PRIORITIES = listOf("জরুরি", "সাধারণ", "মিটিং", "অন্যান্য")
private val PROJECT_STATUSES = listOf("চলমান", "পরিকল্পিত", "সম্পন্ন")

@Composable
fun NoticesProjectsScreen(
    notices: List<Notice>,
    projects: List<MadrasaProject>,
    isAdmin: Boolean,
    onAddNotice: (title: String, content: String, priority: String, isPinned: Boolean) -> Unit,
    onUpdateNotice: (Notice) -> Unit,
    onDeleteNotice: (Notice) -> Unit,
    onAddProject: (title: String, description: String, target: Long, raised: Long, status: String) -> Unit,
    onUpdateProject: (MadrasaProject) -> Unit,
    onDeleteProject: (MadrasaProject) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Notices, 1: Projects

    var showAddNoticeDialog by remember { mutableStateOf(false) }
    var noticeToEdit by remember { mutableStateOf<Notice?>(null) }
    var noticeToDelete by remember { mutableStateOf<Notice?>(null) }

    var showAddProjectDialog by remember { mutableStateOf(false) }
    var projectToEdit by remember { mutableStateOf<MadrasaProject?>(null) }
    var projectToDelete by remember { mutableStateOf<MadrasaProject?>(null) }

    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) showAddNoticeDialog = true else showAddProjectDialog = true
                    },
                    containerColor = madrasaColors.fabContainer,
                    contentColor = madrasaColors.fabContent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 72.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedTab == 0) "নতুন নোটিশ" else "নতুন প্রকল্প",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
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
            // Header Bar
            Surface(
                color = madrasaColors.headerBg,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Extruded3DText(
                        text = "নোটিশ ও উন্নয়ন প্রকল্পসমূহ",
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
                    Extruded3DText(
                        text = "মাদ্রাসার সার্বিক অগ্রগতি, ঘোষণা ও পরিকল্পনা",
                        style = androidx.compose.ui.text.TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            color = madrasaColors.headerSubtext,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        extrudeColor = Color(0xFF031430),
                        highlightColor = Color.Transparent,
                        shadowColor = Color.Black.copy(alpha = 0.45f),
                        extrudeOffsetX = 0.7.dp,
                        extrudeOffsetY = 1.1.dp
                    )
                }
            }

            // Tabs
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নোটিশ বোর্ড (${BengaliNumberUtils.toBengali(notices.size)})", fontSize = 13.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Construction, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("উন্নয়ন প্রকল্প (${BengaliNumberUtils.toBengali(projects.size)})", fontSize = 13.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                )
            }

            // Content
            if (selectedTab == 0) {
                // Notices Tab
                if (notices.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp), contentAlignment = Alignment.Center) {
                        Text("এখনও কোনো তথ্য পাওয়া যায়নি", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(notices, key = { it.id }) { notice ->
                            NoticeCard(
                                notice = notice,
                                isAdmin = isAdmin,
                                onEdit = { noticeToEdit = notice },
                                onDelete = { noticeToDelete = notice }
                            )
                        }
                    }
                }
            } else {
                // Projects Tab
                if (projects.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp), contentAlignment = Alignment.Center) {
                        Text("এখনও কোনো তথ্য পাওয়া যায়নি", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(projects, key = { it.id }) { project ->
                            ProjectCard(
                                project = project,
                                isAdmin = isAdmin,
                                onEdit = { projectToEdit = project },
                                onDelete = { projectToDelete = project }
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Notice Dialog
    if (showAddNoticeDialog) {
        NoticeFormDialog(
            title = "নতুন নোটিশ প্রকাশ করুন",
            initialTitle = "",
            initialContent = "",
            initialPriority = "সাধারণ",
            initialIsPinned = false,
            onDismiss = { showAddNoticeDialog = false },
            onSave = { title, content, priority, isPinned ->
                onAddNotice(title, content, priority, isPinned)
                showAddNoticeDialog = false
            }
        )
    }

    // Edit Notice Dialog
    noticeToEdit?.let { notice ->
        NoticeFormDialog(
            title = "নোটিশ সম্পাদনা",
            initialTitle = notice.title,
            initialContent = notice.content,
            initialPriority = notice.priority,
            initialIsPinned = notice.isPinned,
            onDismiss = { noticeToEdit = null },
            onSave = { title, content, priority, isPinned ->
                onUpdateNotice(
                    notice.copy(
                        title = title,
                        content = content,
                        priority = priority,
                        isPinned = isPinned
                    )
                )
                noticeToEdit = null
            }
        )
    }

    // Delete Notice Dialog
    noticeToDelete?.let { notice ->
        AlertDialog(
            onDismissRequest = { noticeToDelete = null },
            title = { Text("নোটিশ মুছুন") },
            text = { Text("আপনি কি নিশ্চিতভাবে \"${notice.title}\" নোটিশটি মুছে ফেলতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNotice(notice)
                        noticeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = { TextButton(onClick = { noticeToDelete = null }) { Text("বাতিল") } }
        )
    }

    // Add Project Dialog
    if (showAddProjectDialog) {
        ProjectFormDialog(
            dialogTitle = "নতুন উন্নয়ন প্রকল্প যোগ করুন",
            initialTitle = "",
            initialDescription = "",
            initialTarget = 100000,
            initialRaised = 0,
            initialStatus = "চলমান",
            onDismiss = { showAddProjectDialog = false },
            onSave = { title, desc, target, raised, status ->
                onAddProject(title, desc, target, raised, status)
                showAddProjectDialog = false
            }
        )
    }

    // Edit Project Dialog
    projectToEdit?.let { project ->
        ProjectFormDialog(
            dialogTitle = "প্রকল্প সম্পাদনা",
            initialTitle = project.title,
            initialDescription = project.description,
            initialTarget = project.targetAmount,
            initialRaised = project.raisedAmount,
            initialStatus = project.status,
            onDismiss = { projectToEdit = null },
            onSave = { title, desc, target, raised, status ->
                onUpdateProject(
                    project.copy(
                        title = title,
                        description = desc,
                        targetAmount = target,
                        raisedAmount = raised,
                        status = status
                    )
                )
                projectToEdit = null
            }
        )
    }

    // Delete Project Dialog
    projectToDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            title = { Text("প্রকল্প মুছুন") },
            text = { Text("আপনি কি নিশ্চিতভাবে \"${project.title}\" প্রকল্পটি মুছে ফেলতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProject(project)
                        projectToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = { TextButton(onClick = { projectToDelete = null }) { Text("বাতিল") } }
        )
    }
}

@Composable
fun NoticeCard(
    notice: Notice,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                            color = com.example.ui.theme.LuxuryBrightGold.copy(alpha = 0.20f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.PushPin, contentDescription = null, tint = com.example.ui.theme.LuxuryBrightGold, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("পিন্ড", color = com.example.ui.theme.LuxuryBrightGold, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (notice.priority) {
                            "জরুরি" -> com.example.ui.theme.LuxuryBrightGold.copy(alpha = 0.20f)
                            else -> com.example.ui.theme.LuxuryMintGreen.copy(alpha = 0.20f)
                        }
                    ) {
                        Text(
                            text = notice.priority,
                            color = when (notice.priority) {
                                "জরুরি" -> com.example.ui.theme.LuxuryBrightGold
                                else -> Color(0xFF6EE7B7)
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = notice.date,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = notice.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = notice.content,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )

            if (isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = com.example.ui.theme.LuxuryBrightGold, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = com.example.ui.theme.DangerCoral, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectCard(
    project: MadrasaProject,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current
    val percentage = if (project.targetAmount > 0) {
        ((project.raisedAmount.toDouble() / project.targetAmount.toDouble()) * 100).toInt()
    } else 0

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = project.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (project.status) {
                        "সম্পন্ন" -> com.example.ui.theme.LuxuryMintGreen.copy(alpha = 0.20f)
                        "পরিকল্পিত" -> com.example.ui.theme.LuxuryBrightGold.copy(alpha = 0.20f)
                        else -> Color(0xFF1A4E9E)
                    }
                ) {
                    Text(
                        text = project.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (project.status) {
                            "সম্পন্ন" -> Color(0xFF6EE7B7)
                            "পরিকল্পিত" -> com.example.ui.theme.LuxuryBrightGold
                            else -> Color(0xFF93C5FD)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (project.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = project.description,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { (percentage.toFloat() / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (project.status == "সম্পন্ন") Color(0xFF4ADE80) else com.example.ui.theme.LuxuryBrightGold,
                trackColor = Color(0xFF071E44)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("সংগৃহীত অনুদান:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = BengaliNumberUtils.formatTaka(project.raisedAmount),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF6EE7B7)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("মোট বাজেট / লক্ষ্যমাত্রা:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${BengaliNumberUtils.formatTaka(project.targetAmount)} (${BengaliNumberUtils.toBengali(percentage)}%)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = com.example.ui.theme.LuxuryBrightGold
                    )
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = com.example.ui.theme.LuxuryBrightGold, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = com.example.ui.theme.DangerCoral, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeFormDialog(
    title: String,
    initialTitle: String,
    initialContent: String,
    initialPriority: String,
    initialIsPinned: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, priority: String, isPinned: Boolean) -> Unit
) {
    var noticeTitle by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var priority by remember { mutableStateOf(initialPriority) }
    var isPinned by remember { mutableStateOf(initialIsPinned) }
    var isPriorityExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = noticeTitle,
                    onValueChange = { noticeTitle = it },
                    label = { Text("নোটিশের শিরোনাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = isPriorityExpanded,
                    onExpandedChange = { isPriorityExpanded = !isPriorityExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = priority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("গুরুত্ব / ক্যাটাগরি") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isPriorityExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isPriorityExpanded,
                        onDismissRequest = { isPriorityExpanded = false }
                    ) {
                        NOTICE_PRIORITIES.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    priority = item
                                    isPriorityExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("নোটিশের বিস্তারিত বিবরণ *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("উপরে পিন করে রাখুন", fontSize = 13.sp)
                    Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (noticeTitle.isNotBlank() && content.isNotBlank()) {
                        onSave(noticeTitle.trim(), content.trim(), priority, isPinned)
                    }
                },
                enabled = noticeTitle.isNotBlank() && content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("প্রকাশ করুন")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
            ) { Text("বাতিল") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectFormDialog(
    dialogTitle: String,
    initialTitle: String,
    initialDescription: String,
    initialTarget: Long,
    initialRaised: Long,
    initialStatus: String,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, target: Long, raised: Long, status: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf(initialDescription) }
    var targetText by remember { mutableStateOf(initialTarget.toString()) }
    var raisedText by remember { mutableStateOf(initialRaised.toString()) }
    var status by remember { mutableStateOf(initialStatus) }
    var isStatusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("প্রকল্পের নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("প্রকল্পের বিবরণ") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("প্রয়োজনীয় বাজেট / লক্ষ্যমাত্রা (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = raisedText,
                    onValueChange = { raisedText = it },
                    label = { Text("সংগৃহীত অনুদান (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = isStatusExpanded,
                    onExpandedChange = { isStatusExpanded = !isStatusExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("প্রকল্পের অবস্থা") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isStatusExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isStatusExpanded,
                        onDismissRequest = { isStatusExpanded = false }
                    ) {
                        PROJECT_STATUSES.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    status = item
                                    isStatusExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetText.toLongOrNull() ?: 0L
                    val raised = raisedText.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && target > 0) {
                        onSave(title.trim(), description.trim(), target, raised, status)
                    }
                },
                enabled = title.isNotBlank() && (targetText.toLongOrNull() ?: 0L) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
            ) { Text("বাতিল") }
        }
    )
}
