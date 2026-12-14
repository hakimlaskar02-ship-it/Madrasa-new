package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MadrasaDatabase
import com.example.data.model.DueRecord
import com.example.data.model.Expense
import com.example.data.model.MadrasaProject
import com.example.data.model.Member
import com.example.data.model.Notice
import com.example.data.repository.MadrasaRepository
import com.example.data.sync.CloudSyncStatus
import com.example.data.sync.FirebaseSyncManager
import com.example.ui.components.ShareStatementUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DashboardSummary(
    val totalMembers: Int = 0,
    val thisMonthCollection: Long = 0,
    val thisMonthExpected: Long = 0,
    val thisMonthExpenses: Long = 0,
    val totalCollectionAllTime: Long = 0,
    val totalExpensesAllTime: Long = 0,
    val currentBalance: Long = 0,
    val paidMembersCount: Int = 0,
    val unpaidMembersCount: Int = 0,
    val collectionPercentage: Int = 0
)

enum class AppThemePreset(val id: String, val title: String) {
    EMERALD("emerald", "পান্না সবুজ ও সোনালী (Royal Emerald)"),
    NAVY("navy", "ক্লাসিক নেভি ব্লু (Midnight Navy)"),
    AMBER("amber", "উষ্ণ আম্বর ও ব্রোঞ্জ (Warm Amber)"),
    HIGH_CONTRAST("high_contrast", "হাই কনট্রাস্ট স্লেট (High Contrast Slate)")
}

data class PaymentInfo(
    val phonePeNumber: String = "+91 98301 23456",
    val googlePayNumber: String = "+91 98301 23456",
    val paytmNumber: String = "+91 98301 23456",
    val upiId: String = "madrasa@sbi",
    val bankName: String = "State Bank of India (SBI)",
    val bankAccountName: String = "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি",
    val bankAccountNumber: String = "39201948572",
    val bankIfsc: String = "SBIN0000001",
    val bankBranch: String = "কলকাতা পার্ক স্ট্রিট শাখা (Kolkata)",
    val referenceInstruction: String = "ইউপিআই বা ব্যাংকে পাঠানোর সময় রেফারেন্সে সদস্যের নাম বা মোবাইল নম্বর লিখুন।"
)

class MadrasaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MadrasaRepository
    private val syncManager: FirebaseSyncManager
    val syncStatus: StateFlow<CloudSyncStatus>
    private val prefs = application.getSharedPreferences("madrasa_prefs", Context.MODE_PRIVATE)

    // Theme preset
    private val _themePreset = MutableStateFlow(
        AppThemePreset.values().find { it.id == prefs.getString("theme_preset", "emerald") } ?: AppThemePreset.EMERALD
    )
    val themePreset: StateFlow<AppThemePreset> = _themePreset.asStateFlow()

    fun setThemePreset(preset: AppThemePreset) {
        _themePreset.value = preset
        prefs.edit().putString("theme_preset", preset.id).apply()
    }

    // Admin authorization state
    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _adminPin: MutableStateFlow<String> = run {
        val current = prefs.getString("admin_pin", null)
        val validPin = if (current == null || current == "1234") {
            prefs.edit().putString("admin_pin", "hakimlaskar@973").apply()
            "hakimlaskar@973"
        } else {
            current
        }
        MutableStateFlow(validPin)
    }
    val adminPin: StateFlow<String> = _adminPin.asStateFlow()

    // Month & Year Navigation (default to current device month/year)
    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    // Member Search & Filters
    private val _memberSearchQuery = MutableStateFlow("")
    val memberSearchQuery: StateFlow<String> = _memberSearchQuery.asStateFlow()

    private val _selectedDesignationFilter = MutableStateFlow("সব")
    val selectedDesignationFilter: StateFlow<String> = _selectedDesignationFilter.asStateFlow()

    // Payment Info (Kolkata, West Bengal - PhonePe, GPay, Paytm, Bank)
    private val _paymentInfo = MutableStateFlow(
        run {
            val savedBankName = prefs.getString("bank_name", null)
            val savedBranch = prefs.getString("bank_branch", null)
            val isOldBd = savedBankName?.contains("বাংলাদেশ") == true ||
                savedBankName?.contains("ইসলামী") == true ||
                savedBankName?.contains("Bangladesh", ignoreCase = true) == true ||
                savedBankName?.contains("Islami", ignoreCase = true) == true ||
                savedBranch?.contains("ঢাকা") == true ||
                savedBranch?.contains("Dhaka", ignoreCase = true) == true
            val effectiveBankName = if (isOldBd || savedBankName.isNullOrBlank()) "State Bank of India (SBI)" else savedBankName
            val effectiveBranch = if (isOldBd || savedBranch.isNullOrBlank()) "কলকাতা পার্ক স্ট্রিট শাখা (Kolkata)" else savedBranch
            if (isOldBd) {
                prefs.edit()
                    .putString("bank_name", effectiveBankName)
                    .putString("bank_branch", effectiveBranch)
                    .apply()
            }
            PaymentInfo(
                phonePeNumber = prefs.getString("phonepe_no", "+91 98301 23456") ?: "+91 98301 23456",
                googlePayNumber = prefs.getString("gpay_no", "+91 98301 23456") ?: "+91 98301 23456",
                paytmNumber = prefs.getString("paytm_no", "+91 98301 23456") ?: "+91 98301 23456",
                upiId = prefs.getString("upi_id", "madrasa@sbi") ?: "madrasa@sbi",
                bankName = effectiveBankName,
                bankAccountName = prefs.getString("bank_ac_name", "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি") ?: "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি",
                bankAccountNumber = prefs.getString("bank_ac", "39201948572") ?: "39201948572",
                bankIfsc = prefs.getString("bank_ifsc", "SBIN0000001") ?: "SBIN0000001",
                bankBranch = effectiveBranch,
                referenceInstruction = prefs.getString("ref_inst", "ইউপিআই বা ব্যাংকে পাঠানোর সময় রেফারেন্সে সদস্যের নাম বা মোবাইল নম্বর লিখুন।") ?: "ইউপিআই বা ব্যাংকে পাঠানোর সময় রেফারেন্সে সদস্যের নাম বা মোবাইল নম্বর লিখুন।"
            )
        }
    )
    val paymentInfo: StateFlow<PaymentInfo> = _paymentInfo.asStateFlow()

    // Quote rotation index
    private val _quoteIndex = MutableStateFlow(0)
    val quoteIndex: StateFlow<Int> = _quoteIndex.asStateFlow()

    init {
        val database = MadrasaDatabase.getDatabase(application, viewModelScope)
        val dao = database.madrasaDao()
        syncManager = FirebaseSyncManager(application, dao, viewModelScope)
        repository = MadrasaRepository(dao, syncManager)
        syncStatus = syncManager.syncStatus
        viewModelScope.launch {
            syncManager.pullAllFromCloud()
        }
        // Listen to live payment settings synced across all devices
        viewModelScope.launch {
            syncManager.livePaymentInfo.collect { live ->
                if (live != null) {
                    _paymentInfo.value = live
                }
            }
        }
    }

    val members: StateFlow<List<Member>> = repository.allMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<Notice>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<MadrasaProject>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDues: StateFlow<List<DueRecord>> = repository.allDues
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dues for currently selected month & year
    val currentMonthDues: StateFlow<List<DueRecord>> = combine(
        _selectedYear,
        _selectedMonth
    ) { year, month ->
        Pair(year, month)
    }.flatMapLatest { (year, month) ->
        repository.getDuesForMonth(year, month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered members list
    val filteredMembers: StateFlow<List<Member>> = combine(
        members,
        _memberSearchQuery,
        _selectedDesignationFilter
    ) { list, query, designation ->
        list.filter { member ->
            val matchesQuery = query.isBlank() ||
                    member.name.contains(query, ignoreCase = true) ||
                    member.phone.contains(query, ignoreCase = true) ||
                    member.address.contains(query, ignoreCase = true) ||
                    member.designation.contains(query, ignoreCase = true)
            val matchesDesignation = designation == "সব" || member.designation == designation
            matchesQuery && matchesDesignation
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard dynamic calculation
    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        members,
        currentMonthDues,
        allDues,
        expenses
    ) { memberList, monthDues, allDuesList, expenseList ->
        val totalMembers = memberList.size
        val existingMemberIds = memberList.map { it.id }.toSet()

        // Strict isolation: only consider dues for members that currently exist!
        val validMonthDues = if (totalMembers == 0) emptyList() else monthDues.filter { it.memberId in existingMemberIds }
        val validAllDues = if (totalMembers == 0) emptyList() else allDuesList.filter { it.memberId in existingMemberIds }

        val thisMonthCollection = validMonthDues.filter { it.isPaid }.sumOf { it.amountPaid.toLong() }
        val thisMonthExpected = memberList.sumOf { it.monthlyDue.toLong() }

        // Current month expense calculation
        val currentYearStr = _selectedYear.value.toString()
        val currentMonthStr = String.format(Locale.US, "%02d", _selectedMonth.value)
        val thisMonthExpenses = expenseList.filter {
            // matches e.g. "02-09-2026"
            it.expenseDate.contains("-$currentMonthStr-$currentYearStr") ||
            it.expenseDate.contains("-$currentMonthStr-")
        }.sumOf { it.amount.toLong() }

        val totalCollectionAllTime = validAllDues.filter { it.isPaid }.sumOf { it.amountPaid.toLong() }
        val totalExpensesAllTime = expenseList.sumOf { it.amount.toLong() }
        val currentBalance = totalCollectionAllTime - totalExpensesAllTime

        val paidMembersCount = validMonthDues.count { it.isPaid }
        val unpaidMembersCount = (totalMembers - paidMembersCount).coerceAtLeast(0)
        val percentage = if (totalMembers > 0) {
            ((paidMembersCount.toDouble() / totalMembers.toDouble()) * 100).toInt()
        } else 0

        DashboardSummary(
            totalMembers = totalMembers,
            thisMonthCollection = thisMonthCollection,
            thisMonthExpected = thisMonthExpected,
            thisMonthExpenses = thisMonthExpenses,
            totalCollectionAllTime = totalCollectionAllTime,
            totalExpensesAllTime = totalExpensesAllTime,
            currentBalance = currentBalance,
            paidMembersCount = paidMembersCount,
            unpaidMembersCount = unpaidMembersCount,
            collectionPercentage = percentage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    fun resetAllDuesToZero() {
        viewModelScope.launch {
            repository.resetAllDues()
        }
    }

    // Admin actions
    fun unlockAdmin(pin: String): Boolean {
        return if (pin == _adminPin.value) {
            _isAdminMode.value = true
            true
        } else {
            false
        }
    }

    fun lockAdmin() {
        _isAdminMode.value = false
    }

    fun changeAdminPin(oldPin: String, newPin: String): Boolean {
        if (oldPin == _adminPin.value && newPin.length >= 4) {
            _adminPin.value = newPin
            prefs.edit().putString("admin_pin", newPin).apply()
            return true
        }
        return false
    }

    // Month navigation
    fun navigateMonth(delta: Int) {
        var year = _selectedYear.value
        var month = _selectedMonth.value + delta
        if (month > 12) {
            month = 1
            year += 1
        } else if (month < 1) {
            month = 12
            year -= 1
        }
        _selectedYear.value = year
        _selectedMonth.value = month
    }

    fun setMonthAndYear(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month.coerceIn(1, 12)
    }

    fun setMemberSearchQuery(query: String) {
        _memberSearchQuery.value = query
    }

    fun setDesignationFilter(designation: String) {
        _selectedDesignationFilter.value = designation
    }

    fun nextQuote() {
        _quoteIndex.value = (_quoteIndex.value + 1) % 4
    }

    // Member CRUD
    fun addMember(name: String, phone: String, address: String, designation: String, monthlyDue: Int, photoUrl: String = "") {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val member = Member(
                name = name,
                phone = phone,
                address = address,
                designation = designation,
                monthlyDue = monthlyDue,
                avatarColorIndex = (name.hashCode().coerceAtLeast(0)) % 6,
                photoUrl = photoUrl,
                joinedDate = dateStr
            )
            repository.insertMember(member)
        }
    }

    fun updateMember(member: Member) {
        viewModelScope.launch {
            repository.updateMember(member)
        }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch {
            repository.deleteMember(member)
        }
    }

    // Dues Payment Actions
    fun toggleDueStatus(member: Member, currentRecord: DueRecord?) {
        viewModelScope.launch {
            val willBePaid = !(currentRecord?.isPaid ?: false)
            val dateStr = if (willBePaid) SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date()) else ""
            repository.setDuePaymentStatus(
                memberId = member.id,
                year = _selectedYear.value,
                month = _selectedMonth.value,
                isPaid = willBePaid,
                amount = if (willBePaid) member.monthlyDue else 0,
                paymentMethod = currentRecord?.paymentMethod?.takeIf { it.isNotBlank() && it != "নগদ" } ?: "ক্যাশ (Cash)",
                receiptNote = currentRecord?.receiptNote ?: "",
                paymentDate = dateStr
            )
        }
    }

    fun recordDuePayment(
        memberId: Long,
        amount: Int,
        isPaid: Boolean,
        paymentMethod: String,
        receiptNote: String,
        paymentDate: String
    ) {
        viewModelScope.launch {
            repository.setDuePaymentStatus(
                memberId = memberId,
                year = _selectedYear.value,
                month = _selectedMonth.value,
                isPaid = isPaid,
                amount = amount,
                paymentMethod = paymentMethod,
                receiptNote = receiptNote,
                paymentDate = paymentDate
            )
        }
    }

    // Expense CRUD
    fun addExpense(title: String, category: String, amount: Int, date: String, voucher: String, receiptPhotoUrl: String = "") {
        viewModelScope.launch {
            val expense = Expense(
                title = title,
                category = category,
                amount = amount,
                expenseDate = date,
                voucherNumber = voucher,
                receiptPhotoUrl = receiptPhotoUrl
            )
            repository.insertExpense(expense)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    // Notice CRUD
    fun addNotice(title: String, content: String, priority: String, isPinned: Boolean) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val notice = Notice(
                title = title,
                content = content,
                date = dateStr,
                priority = priority,
                isPinned = isPinned
            )
            repository.insertNotice(notice)
        }
    }

    fun updateNotice(notice: Notice) {
        viewModelScope.launch {
            repository.updateNotice(notice)
        }
    }

    fun deleteNotice(notice: Notice) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
        }
    }

    // Project CRUD
    fun addProject(title: String, description: String, targetAmount: Long, raisedAmount: Long, status: String) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val project = MadrasaProject(
                title = title,
                description = description,
                targetAmount = targetAmount,
                raisedAmount = raisedAmount,
                status = status,
                startDate = dateStr
            )
            repository.insertProject(project)
        }
    }

    fun updateProject(project: MadrasaProject) {
        viewModelScope.launch {
            repository.updateProject(project)
        }
    }

    fun deleteProject(project: MadrasaProject) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }

    // Payment settings update (Kolkata / India: PhonePe, GPay, Paytm, UPI, Bank)
    fun updatePaymentSettings(
        phonePe: String,
        gPay: String,
        paytm: String,
        upiId: String,
        bankAccount: String,
        bankIfsc: String,
        bankName: String = "State Bank of India (SBI)",
        bankAccountName: String = "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি",
        bankBranch: String = "কলকাতা পার্ক স্ট্রিট শাখা (Kolkata)",
        referenceInstruction: String = "ইউপিআই বা ব্যাংকে পাঠানোর সময় রেফারেন্সে সদস্যের নাম বা মোবাইল নম্বর লিখুন।"
    ) {
        val updated = _paymentInfo.value.copy(
            phonePeNumber = phonePe,
            googlePayNumber = gPay,
            paytmNumber = paytm,
            upiId = upiId,
            bankAccountNumber = bankAccount,
            bankIfsc = bankIfsc,
            bankName = bankName,
            bankAccountName = bankAccountName,
            bankBranch = bankBranch,
            referenceInstruction = referenceInstruction
        )
        _paymentInfo.value = updated
        prefs.edit()
            .putString("phonepe_no", phonePe)
            .putString("gpay_no", gPay)
            .putString("paytm_no", paytm)
            .putString("upi_id", upiId)
            .putString("bank_ac", bankAccount)
            .putString("bank_ifsc", bankIfsc)
            .putString("bank_name", bankName)
            .putString("bank_ac_name", bankAccountName)
            .putString("bank_branch", bankBranch)
            .putString("ref_inst", referenceInstruction)
            .apply()

        viewModelScope.launch {
            syncManager.uploadPaymentSettings(updated)
        }
    }

    // Reset / clear all local dummy data so app stays 100% clean
    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }

    // Cloud Sync Operations
    fun refreshFromCloud() {
        viewModelScope.launch {
            syncManager.pullAllFromCloud()
        }
    }

    fun syncAllToCloud() {
        viewModelScope.launch {
            syncManager.syncAllLocalToCloud(
                members = members.value,
                dues = allDues.value,
                expenses = expenses.value,
                notices = notices.value,
                projects = projects.value,
                paymentInfo = _paymentInfo.value
            )
        }
    }

    fun configureCustomFirebase(projectId: String, apiKey: String, appId: String): Boolean {
        return syncManager.configureCustomFirebase(projectId, apiKey, appId)
    }

    fun shareReportToWhatsApp(context: Context) {
        val monthNames = listOf(
            "", "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val monthName = monthNames.getOrElse(_selectedMonth.value) { "চলতি মাস" }
        ShareStatementUtils.shareMonthlyReportToWhatsApp(
            context = context,
            monthName = monthName,
            year = _selectedYear.value,
            summary = dashboardSummary.value,
            members = members.value,
            dues = currentMonthDues.value,
            paymentInfo = _paymentInfo.value
        )
    }
}
