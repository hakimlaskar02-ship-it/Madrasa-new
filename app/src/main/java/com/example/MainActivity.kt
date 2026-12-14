package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppBottomNavBar
import com.example.ui.components.AppScreen
import com.example.ui.screens.AdminAuthDialog
import com.example.ui.screens.CloudSyncDialog
import com.example.ui.screens.DuesScreen
import com.example.ui.screens.ExpenseFormDialog
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemberFormDialog
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.NoticesProjectsScreen
import com.example.ui.screens.PaymentQrDialog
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
            MadrasaAppTheme(themePreset = themePreset) {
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
    var showAdminDialog by remember { mutableStateOf(false) }
    var showPaymentQrDialog by remember { mutableStateOf(false) }
    var showQuickAddMemberDialog by remember { mutableStateOf(false) }
    var showQuickAddExpenseDialog by remember { mutableStateOf(false) }
    var showCloudSyncDialog by remember { mutableStateOf(false) }

    // Collect states
    val context = LocalContext.current
    val isAdmin by viewModel.isAdminMode.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val themePreset by viewModel.themePreset.collectAsState()
    val members by viewModel.filteredMembers.collectAsState()
    val rawMembers by viewModel.members.collectAsState()
    val dues by viewModel.currentMonthDues.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val dashboardSummary by viewModel.dashboardSummary.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val searchQuery by viewModel.memberSearchQuery.collectAsState()
    val selectedDesignation by viewModel.selectedDesignationFilter.collectAsState()
    val paymentInfo by viewModel.paymentInfo.collectAsState()
    val quoteIndex by viewModel.quoteIndex.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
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
                        summary = dashboardSummary,
                        selectedMonth = selectedMonth,
                        selectedYear = selectedYear,
                        notices = notices,
                        projects = projects,
                        isAdmin = isAdmin,
                        quoteIndex = quoteIndex,
                        onNextQuote = { viewModel.nextQuote() },
                        onAdminClick = { showAdminDialog = true },
                        onNavigateScreen = { currentScreen = it },
                        onOpenQrDialog = { showPaymentQrDialog = true },
                        onAddMemberClick = { showQuickAddMemberDialog = true },
                        onAddExpenseClick = { showQuickAddExpenseDialog = true },
                        syncStatus = syncStatus,
                        onOpenSyncDialog = { showCloudSyncDialog = true },
                        currentTheme = themePreset,
                        onSelectTheme = { viewModel.setThemePreset(it) }
                    )

                    AppScreen.MEMBERS -> MembersScreen(
                        members = members,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { viewModel.setMemberSearchQuery(it) },
                        selectedDesignation = selectedDesignation,
                        onDesignationSelected = { viewModel.setDesignationFilter(it) },
                        isAdmin = isAdmin,
                        onAddMember = { name, phone, address, desig, due, photoUrl ->
                            viewModel.addMember(name, phone, address, desig, due, photoUrl)
                        },
                        onUpdateMember = { viewModel.updateMember(it) },
                        onDeleteMember = { viewModel.deleteMember(it) }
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
                        onShareReport = { viewModel.shareReportToWhatsApp(context) }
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

    // Admin Auth Dialog
    if (showAdminDialog) {
        AdminAuthDialog(
            isAdmin = isAdmin,
            onUnlock = { pin -> viewModel.unlockAdmin(pin) },
            onLock = { viewModel.lockAdmin() },
            onChangePin = { oldPin, newPin -> viewModel.changeAdminPin(oldPin, newPin) },
            onResetDues = { viewModel.resetAllDuesToZero() },
            onDismiss = { showAdminDialog = false }
        )
    }

    // Payment QR Dialog
    if (showPaymentQrDialog) {
        PaymentQrDialog(
            paymentInfo = paymentInfo,
            isAdmin = isAdmin,
            onDismiss = { showPaymentQrDialog = false },
            onUpdatePaymentSettings = { phonePe, gPay, paytm, upiId, bank, ifsc, bankName, bankBranch ->
                viewModel.updatePaymentSettings(phonePe, gPay, paytm, upiId, bank, ifsc, bankName, "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি", bankBranch)
            }
        )
    }

    // Quick Add Member Dialog (from Home screen)
    if (showQuickAddMemberDialog) {
        MemberFormDialog(
            title = "নতুন সদস্য যোগ করুন",
            initialName = "",
            initialPhone = "",
            initialAddress = "",
            initialDesignation = "সাধারণ সদস্য",
            initialDue = 500,
            initialPhotoUrl = "",
            onDismiss = { showQuickAddMemberDialog = false },
            onSave = { name, phone, address, designation, due, photoUrl ->
                viewModel.addMember(name, phone, address, designation, due, photoUrl)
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
            onDismiss = { showCloudSyncDialog = false },
            onRefreshFromCloud = { viewModel.refreshFromCloud() },
            onUploadAllToCloud = { viewModel.syncAllToCloud() },
            onShareReportToWhatsApp = { viewModel.shareReportToWhatsApp(context) },
            onConfigureFirebase = { pid, key, appid ->
                viewModel.configureCustomFirebase(pid, key, appid)
            }
        )
    }
}
