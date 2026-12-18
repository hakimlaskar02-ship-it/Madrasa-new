package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppBottomNavBar
import com.example.ui.components.AppScreen
import com.example.ui.components.HelicopterSalamOverlay
import com.example.ui.components.ThemePickerDialog
import com.example.ui.screens.AdminAuthDialog
import com.example.ui.screens.CloudSyncDialog
import com.example.ui.screens.DuesScreen
import com.example.ui.screens.ExpenseFormDialog
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.FullReportDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MadrasaMenuSheet
import com.example.ui.screens.MemberFormDialog
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.NoticesProjectsScreen
import com.example.ui.screens.PaymentQrDialog
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.MadrasaAppTheme
import com.example.ui.viewmodel.MadrasaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MadrasaViewModel = viewModel()
            val themePreset by viewModel.themePreset.collectAsState()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            MadrasaAppTheme(themePreset = themePreset, darkTheme = isDarkMode) {
                MadrasaMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MadrasaMainApp(
    viewModel: MadrasaViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showPaymentQrDialog by remember { mutableStateOf(false) }
    var showQuickAddMemberDialog by remember { mutableStateOf(false) }
    var showQuickAddExpenseDialog by remember { mutableStateOf(false) }
    var showCloudSyncDialog by remember { mutableStateOf(false) }
    var showFullReportDialog by remember { mutableStateOf(false) }
    var showHelicopterIntro by remember { mutableStateOf(true) }

    // Collect states
    val context = LocalContext.current
    val madrasaColors = LocalMadrasaColors.current
    val isAdmin by viewModel.isAdminMode.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val themePreset by viewModel.themePreset.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val members by viewModel.filteredMembers.collectAsState()
    val rawMembers by viewModel.members.collectAsState()
    val dues by viewModel.currentMonthDues.collectAsState()
    val allDues by viewModel.allDues.collectAsState()
    val memberDuesSummaries by viewModel.memberDuesSummaries.collectAsState()
    val allMonthsReport by viewModel.allMonthsReport.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val dashboardSummary by viewModel.dashboardSummary.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val searchQuery by viewModel.memberSearchQuery.collectAsState()
    val selectedDesignation by viewModel.selectedDesignationFilter.collectAsState()
    val paymentInfo by viewModel.paymentInfo.collectAsState()
    val madrasaProfile by viewModel.madrasaProfile.collectAsState()
    val quoteIndex by viewModel.quoteIndex.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(madrasaColors.canvasBgBottom)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(madrasaColors.headerBg)
                .align(Alignment.TopCenter)
        )
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                AppBottomNavBar(
                    currentScreen = currentScreen,
                    onScreenSelected = { currentScreen = it }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            madrasaProfile = madrasaProfile,
                            summary = dashboardSummary,
                            selectedMonth = selectedMonth,
                            selectedYear = selectedYear,
                            notices = notices,
                            projects = projects,
                            isAdmin = isAdmin,
                            quoteIndex = quoteIndex,
                            onMenuClick = { showMenuSheet = true },
                            onNextQuote = { viewModel.nextQuote() },
                            onAdminClick = { showAdminDialog = true },
                            onHeroPhotoClick = { showAdminDialog = true },
                            onNavigateScreen = { currentScreen = it },
                            onOpenQrDialog = { showPaymentQrDialog = true },
                            onAddMemberClick = { showQuickAddMemberDialog = true },
                            onAddExpenseClick = { showQuickAddExpenseDialog = true },
                            onOpenFullReport = { showFullReportDialog = true },
                            syncStatus = syncStatus
                        )

                        AppScreen.MEMBERS -> MembersScreen(
                            members = members,
                            memberDuesSummaries = memberDuesSummaries,
                            allDues = allDues,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setMemberSearchQuery(it) },
                            selectedDesignation = selectedDesignation,
                            onDesignationSelected = { viewModel.setDesignationFilter(it) },
                            isAdmin = isAdmin,
                            onAddMember = { name, phone, address, desig, due, photoUrl, joinedDate ->
                                viewModel.addMember(name, phone, address, desig, due, photoUrl, joinedDate)
                            },
                            onUpdateMember = { viewModel.updateMember(it) },
                            onDeleteMember = { viewModel.deleteMember(it) },
                            onRecordDuePaymentForMonth = { memberId, year, month, amount, isPaid, method, note, date ->
                                viewModel.recordDuePaymentForMonth(memberId, year, month, amount, isPaid, method, note, date)
                            },
                            onShareMemberDue = { summary ->
                                viewModel.shareMemberDueToWhatsApp(context, summary)
                            },
                            onOpenFullReport = { showFullReportDialog = true }
                        )

                        AppScreen.DUES -> DuesScreen(
                            members = rawMembers,
                            dues = dues,
                            selectedYear = selectedYear,
                            selectedMonth = selectedMonth,
                            isAdmin = isAdmin,
                            onNavigateMonth = { delta -> viewModel.navigateMonth(delta) },
                            onToggleDueStatus = { member, record ->
                                viewModel.toggleDueStatus(member, record)
                            },
                            onRecordDuePayment = { memberId, amount, isPaid, method, note, date ->
                                viewModel.recordDuePayment(memberId, amount, isPaid, method, note, date)
                            },
                            onShareReport = { showFullReportDialog = true }
                        )

                        AppScreen.EXPENSES -> ExpensesScreen(
                            expenses = expenses,
                            isAdmin = isAdmin,
                            onAddExpense = { title, cat, amount, date, voucher, receiptPhotoUrl ->
                                viewModel.addExpense(title, cat, amount, date, voucher, receiptPhotoUrl)
                            },
                            onUpdateExpense = { viewModel.updateExpense(it) },
                            onDeleteExpense = { viewModel.deleteExpense(it) }
                        )

                        AppScreen.NOTICES -> NoticesProjectsScreen(
                            notices = notices,
                            projects = projects,
                            isAdmin = isAdmin,
                            onAddNotice = { title, content, priority, isPinned ->
                                viewModel.addNotice(title, content, priority, isPinned)
                            },
                            onUpdateNotice = { viewModel.updateNotice(it) },
                            onDeleteNotice = { viewModel.deleteNotice(it) },
                            onAddProject = { title, desc, target, raised, status ->
                                viewModel.addProject(title, desc, target, raised, status)
                            },
                            onUpdateProject = { viewModel.updateProject(it) },
                            onDeleteProject = { viewModel.deleteProject(it) }
                        )
                    }
                }
            }
        }

        // 6-second VFX Helicopter Banner Intro flying over the whole app
        if (showHelicopterIntro) {
            HelicopterSalamOverlay(
                onFinished = { showHelicopterIntro = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    // Quick Menu Bottom Sheet (from Top-Left Menu button)
    if (showMenuSheet) {
        MadrasaMenuSheet(
            madrasaProfile = madrasaProfile,
            isAdmin = isAdmin,
            isDarkMode = isDarkMode,
            currentTheme = themePreset,
            syncStatus = syncStatus,
            onToggleDarkMode = { viewModel.setDarkMode(it) },
            onOpenThemePicker = { showThemeDialog = true },
            onOpenFullReport = { showFullReportDialog = true },
            onOpenQrDialog = { showPaymentQrDialog = true },
            onOpenCloudSync = { showCloudSyncDialog = true },
            onOpenAdminSettings = { showAdminDialog = true },
            onDismiss = { showMenuSheet = false }
        )
    }

    // Theme & Dark Mode Picker Dialog
    if (showThemeDialog) {
        ThemePickerDialog(
            currentPreset = themePreset,
            isDarkMode = isDarkMode,
            onToggleDarkMode = { viewModel.setDarkMode(it) },
            onSelect = {
                viewModel.setThemePreset(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    // Admin Auth Dialog
    if (showAdminDialog) {
        AdminAuthDialog(
            isAdmin = isAdmin,
            madrasaProfile = madrasaProfile,
            onUnlock = { pin -> viewModel.unlockAdmin(pin) },
            onLock = { viewModel.lockAdmin() },
            onChangePin = { oldPin, newPin -> viewModel.changeAdminPin(oldPin, newPin) },
            onUpdateMadrasaPhoto = { photoUrl -> viewModel.updateMadrasaPhoto(photoUrl) },
            onUpdateMadrasaProfile = { name, subtitle, address, est, about, photoUrl ->
                viewModel.updateMadrasaProfile(name, subtitle, address, est, about, photoUrl)
            },
            onResetDues = { viewModel.resetAllDuesToZero() },
            onDismiss = { showAdminDialog = false }
        )
    }

    // Payment QR Dialog
    if (showPaymentQrDialog) {
        PaymentQrDialog(
            paymentInfo = paymentInfo,
            isAdmin = isAdmin,
            madrasaPhotoUrl = madrasaProfile.photoUrl,
            onDismiss = { showPaymentQrDialog = false },
            onUpdatePaymentSettings = { phonePe, gPay, paytm, upiId, bank, ifsc, bankName, bankBranch ->
                viewModel.updatePaymentSettings(phonePe, gPay, paytm, upiId, bank, ifsc, bankName, "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি", bankBranch)
            }
        )
    }

    // Quick Add Member Dialog (from Home screen)
    if (showQuickAddMemberDialog) {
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
            onDismiss = { showQuickAddMemberDialog = false },
            onSave = { name, phone, address, designation, due, photoUrl, joinedDate ->
                viewModel.addMember(name, phone, address, designation, due, photoUrl, joinedDate)
                showQuickAddMemberDialog = false
            }
        )
    }

    // Quick Add Expense Dialog (from Home screen)
    if (showQuickAddExpenseDialog) {
        ExpenseFormDialog(
            title = "নতুন খরচ রেকর্ড করুন",
            initialTitle = "",
            initialCategory = "শিক্ষক ও স্টাফ বেতন",
            initialAmount = 0,
            initialDate = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date()),
            initialVoucher = "",
            initialReceiptPhotoUrl = "",
            onDismiss = { showQuickAddExpenseDialog = false },
            onSave = { title, category, amount, date, voucher, receiptPhotoUrl ->
                viewModel.addExpense(title, category, amount, date, voucher, receiptPhotoUrl)
                showQuickAddExpenseDialog = false
            }
        )
    }

    // Cloud Sync Dialog
    if (showCloudSyncDialog) {
        CloudSyncDialog(
            syncStatus = syncStatus,
            isAdmin = isAdmin,
            madrasaProfile = madrasaProfile,
            onDismiss = { showCloudSyncDialog = false },
            onRefreshFromCloud = { viewModel.refreshFromCloud() },
            onUploadAllToCloud = { viewModel.syncAllToCloud() },
            onShareReportToWhatsApp = {
                showCloudSyncDialog = false
                showFullReportDialog = true
            },
            onConfigureFirebase = { pid, key, appid ->
                viewModel.configureCustomFirebase(pid, key, appid)
            }
        )
    }

    // Full All-Months Report, Charts & PDF + WhatsApp Share Dialog
    if (showFullReportDialog) {
        FullReportDialog(
            madrasaProfile = madrasaProfile,
            summary = dashboardSummary,
            monthsReport = allMonthsReport,
            memberSummaries = memberDuesSummaries.values.toList(),
            paymentInfo = paymentInfo,
            initialSelectedYear = selectedYear,
            initialSelectedMonth = selectedMonth,
            onDismiss = { showFullReportDialog = false }
        )
    }
}
