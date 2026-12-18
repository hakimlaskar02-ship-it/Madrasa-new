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

enum class AppThemePreset(val id: String, val title: String, val subtitle: String, val isNew: Boolean = false) {
    ROYAL_TURQUOISE("royal_turquoise", "রাজকীয় ফিরোজা ও সোনালী (Royal Turquoise)", "নতুন সমরকন্দ ফিরোজা ও উজ্জ্বল মুক্তা থিম", isNew = true),
    EMERALD("emerald", "পান্না সবুজ ও সোনালী (Royal Emerald)", "ঐতিহ্যবাহী সবুজ ও সোনালী থিম"),
    NAVY("navy", "ক্লাসিক নেভি ব্লু (Midnight Navy)", "গভীর নীল ও সোনালী থিম"),
    AMBER("amber", "উষ্ণ আম্বর ও ব্রোঞ্জ (Warm Amber)", "উষ্ণ সোনালী ও মরুভূমি থিম"),
    HIGH_CONTRAST("high_contrast", "হাই কনট্রাস্ট স্লেট (High Contrast Slate)", "অত্যন্ত স্পষ্ট সাদা-কালো ও সবুজ থিম")
}

data class MonthDueItem(
    val year: Int,
    val month: Int,
    val isPaid: Boolean,
    val amountPaid: Int,
    val expectedAmount: Int,
    val paymentMethod: String,
    val paymentDate: String,
    val receiptNote: String
)

data class MemberDuesSummary(
    val member: Member,
    val trackingStartYear: Int,
    val trackingStartMonth: Int,
    val paidMonthsCount: Int,
    val unpaidMonthsCount: Int,
    val totalPaidAmount: Long,
    val totalDueAmount: Long,
    val unpaidMonthsList: List<MonthDueItem>,
    val allTrackedMonths: List<MonthDueItem>,
    val lastPaymentDate: String
)

data class PaidMemberReportEntry(
    val member: Member,
    val amountPaid: Int,
    val paymentMethod: String,
    val paymentDate: String,
    val receiptNote: String
)

data class MonthlyFullReportItem(
    val year: Int,
    val month: Int,
    val totalCollected: Long,
    val totalExpected: Long,
    val totalExpenses: Long,
    val paidEntries: List<PaidMemberReportEntry>,
    val unpaidMembers: List<Member>,
    val collectionPercentage: Int
)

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

data class MadrasaProfile(
    val name: String = "আলী আজগার সিদ্দিকিয়া মাদ্রাসা",
    val subtitle: String = "সদস্য চাঁদা ও আয়-ব্যয় ব্যবস্থাপনা কমিটি (Kolkata)",
    val address: String = "কলকাতা, পশ্চিমবঙ্গ, ভারত",
    val establishedYear: String = "প্রতিষ্ঠিত: ২০২১",
    val aboutText: String = "দ্বীনি ও নৈতিক শিক্ষার প্রসার এবং সামাজিক কল্যাণমূলক কার্যক্রমে নিবেদিত একটি ঐতিহ্যবাহী ইসলামী শিক্ষা প্রতিষ্ঠান।",
    val photoUrl: String = ""
)

class MadrasaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MadrasaRepository
    private val syncManager: FirebaseSyncManager
    val syncStatus: StateFlow<CloudSyncStatus>
    private val prefs = application.getSharedPreferences("madrasa_prefs", Context.MODE_PRIVATE)

    // Default theme matching the Royal Navy & Icy Blue Reference Screenshot
    private val _themePreset = MutableStateFlow(
        run {
            val initialized = prefs.getBoolean("navy_ref_default_v1", false)
            if (!initialized) {
                prefs.edit()
                    .putBoolean("navy_ref_default_v1", true)
                    .putString("theme_preset", AppThemePreset.NAVY.id)
                    .putBoolean("is_dark_mode", false)
                    .apply()
                AppThemePreset.NAVY
            } else {
                AppThemePreset.values().find { it.id == prefs.getString("theme_preset", AppThemePreset.NAVY.id) }
                    ?: AppThemePreset.NAVY
            }
        }
    )
    val themePreset: StateFlow<AppThemePreset> = _themePreset.asStateFlow()

    private val _isDarkMode = MutableStateFlow(
        prefs.getBoolean("is_dark_mode", false)
    )
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun setThemePreset(preset: AppThemePreset) {
        _themePreset.value = preset
        prefs.edit().putString("theme_preset", preset.id).apply()
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        prefs.edit().putBoolean("is_dark_mode", enabled).apply()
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

    // Institution Profile & Real Building Photo (synced via Firestore & cached in SharedPreferences)
    private val _madrasaProfile = MutableStateFlow(
        MadrasaProfile(
            name = prefs.getString("inst_name", null)
                ?.ifBlank { null }
                ?.let { if (it == "আল আজগার সিদ্দিকিয়া মাদ্রাসা") "আলী আজগার সিদ্দিকিয়া মাদ্রাসা" else it }
                ?: "আলী আজগার সিদ্দিকিয়া মাদ্রাসা",
            subtitle = prefs.getString("inst_subtitle", null)?.ifBlank { null } ?: "সদস্য চাঁদা ও আয়-ব্যয় ব্যবস্থাপনা কমিটি (Kolkata)",
            address = prefs.getString("inst_address", null)?.ifBlank { null } ?: "কলকাতা, পশ্চিমবঙ্গ, ভারত",
            establishedYear = prefs.getString("inst_established", null)?.ifBlank { null } ?: "প্রতিষ্ঠিত: ২০২১",
            aboutText = prefs.getString("inst_about", null)?.ifBlank { null }
                ?: "দ্বীনি ও নৈতিক শিক্ষার প্রসার এবং সামাজিক কল্যাণমূলক কার্যক্রমে নিবেদিত একটি ঐতিহ্যবাহী ইসলামী শিক্ষা প্রতিষ্ঠান।",
            photoUrl = prefs.getString("inst_photo_url", "") ?: ""
        )
    )
    val madrasaProfile: StateFlow<MadrasaProfile> = _madrasaProfile.asStateFlow()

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
        // Listen to live institution profile & real photo synced across all devices
        viewModelScope.launch {
            syncManager.liveMadrasaProfile.collect { liveProfile ->
                if (liveProfile != null) {
                    _madrasaProfile.value = liveProfile
                    saveMadrasaProfileToPrefs(liveProfile)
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

    // Per-member full dues summary across all tracked months (from joinedDate / earliest record to current month)
    val memberDuesSummaries: StateFlow<Map<Long, MemberDuesSummary>> = combine(
        members,
        allDues
    ) { memberList, allDuesList ->
        val cal = Calendar.getInstance()
        val nowYear = cal.get(Calendar.YEAR)
        val nowMonth = cal.get(Calendar.MONTH) + 1
        val nowYm = nowYear * 12 + (nowMonth - 1)

        val validMemberIds = memberList.map { it.id }.toSet()
        val validAllDues = allDuesList.filter { it.memberId in validMemberIds }
        val earliestAppYm = validAllDues.minOfOrNull { it.year * 12 + (it.month - 1) }

        val duesByMember = validAllDues.groupBy { it.memberId }

        memberList.associate { member ->
            val mDues = duesByMember[member.id].orEmpty()
            val duesByYm = mDues.associateBy { it.year * 12 + (it.month - 1) }
            val earliestMemberYm = mDues.minOfOrNull { it.year * 12 + (it.month - 1) }
            val joinYm = parseJoinedYearMonth(member.joinedDate)

            val rawStartYm = when {
                joinYm != null && earliestMemberYm != null -> minOf(joinYm, earliestMemberYm)
                joinYm != null -> joinYm
                earliestMemberYm != null -> earliestMemberYm
                earliestAppYm != null -> maxOf(earliestAppYm, nowYm - 11)
                else -> nowYm
            }
            val startYm = rawStartYm.coerceIn(nowYm - 59, nowYm)

            val trackedMonths = mutableListOf<MonthDueItem>()
            for (ym in startYm..nowYm) {
                val y = ym / 12
                val m = (ym % 12) + 1
                val rec = duesByYm[ym]
                val isPaid = rec?.isPaid == true
                trackedMonths.add(
                    MonthDueItem(
                        year = y,
                        month = m,
                        isPaid = isPaid,
                        amountPaid = if (isPaid) (rec?.amountPaid ?: member.monthlyDue) else 0,
                        expectedAmount = member.monthlyDue,
                        paymentMethod = rec?.paymentMethod ?: "",
                        paymentDate = rec?.paymentDate ?: "",
                        receiptNote = rec?.receiptNote ?: ""
                    )
                )
            }

            // Include any advance paid months beyond nowYm
            val advancePaidMonths = mDues
                .filter { (it.year * 12 + (it.month - 1)) > nowYm && it.isPaid }
                .sortedBy { it.year * 12 + (it.month - 1) }
                .map { rec ->
                    MonthDueItem(
                        year = rec.year,
                        month = rec.month,
                        isPaid = true,
                        amountPaid = rec.amountPaid,
                        expectedAmount = member.monthlyDue,
                        paymentMethod = rec.paymentMethod,
                        paymentDate = rec.paymentDate,
                        receiptNote = rec.receiptNote
                    )
                }

            val combinedMonths = (trackedMonths + advancePaidMonths).sortedByDescending { it.year * 12 + (it.month - 1) }
            val unpaidList = trackedMonths.filter { !it.isPaid }.sortedBy { it.year * 12 + (it.month - 1) }
            val paidItems = combinedMonths.filter { it.isPaid }

            val totalPaid = paidItems.sumOf { it.amountPaid.toLong() }
            val totalDue = unpaidList.size.toLong() * member.monthlyDue.toLong()
            val lastPayDate = paidItems.firstOrNull { it.paymentDate.isNotBlank() }?.paymentDate ?: ""

            member.id to MemberDuesSummary(
                member = member,
                trackingStartYear = startYm / 12,
                trackingStartMonth = (startYm % 12) + 1,
                paidMonthsCount = paidItems.size,
                unpaidMonthsCount = unpaidList.size,
                totalPaidAmount = totalPaid,
                totalDueAmount = totalDue,
                unpaidMonthsList = unpaidList,
                allTrackedMonths = combinedMonths,
                lastPaymentDate = lastPayDate
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Full Month-by-Month Report (every tracked month with full Paid list, Unpaid list, Collected & Expenses)
    val allMonthsReport: StateFlow<List<MonthlyFullReportItem>> = combine(
        members,
        allDues,
        expenses,
        memberDuesSummaries
    ) { memberList, allDuesList, expenseList, summariesMap ->
        if (memberList.isEmpty()) return@combine emptyList()

        val memberById = memberList.associateBy { it.id }
        val validMemberIds = memberById.keys
        val validDues = allDuesList.filter { it.memberId in validMemberIds }

        val cal = Calendar.getInstance()
        val nowYm = cal.get(Calendar.YEAR) * 12 + cal.get(Calendar.MONTH)

        val ymSet = mutableSetOf<Int>()
        ymSet.add(nowYm)
        summariesMap.values.forEach { summary ->
            summary.allTrackedMonths.forEach { item ->
                ymSet.add(item.year * 12 + (item.month - 1))
            }
        }
        validDues.forEach { d ->
            ymSet.add(d.year * 12 + (d.month - 1))
        }
        expenseList.forEach { exp ->
            parseJoinedYearMonth(exp.expenseDate)?.let { ym ->
                ymSet.add(ym)
            }
        }

        val duesByYm = validDues.groupBy { it.year * 12 + (it.month - 1) }
        val expensesByYm = expenseList.groupBy { parseJoinedYearMonth(it.expenseDate) }

        ymSet.sortedDescending().map { ym ->
            val y = ym / 12
            val m = (ym % 12) + 1
            val monthDues = duesByYm[ym].orEmpty()
            val paidMap = monthDues.filter { it.isPaid }.associateBy { it.memberId }

            val paidEntries = paidMap.values.mapNotNull { rec ->
                val member = memberById[rec.memberId] ?: return@mapNotNull null
                PaidMemberReportEntry(
                    member = member,
                    amountPaid = if (rec.amountPaid > 0) rec.amountPaid else member.monthlyDue,
                    paymentMethod = rec.paymentMethod,
                    paymentDate = rec.paymentDate,
                    receiptNote = rec.receiptNote
                )
            }.sortedBy { it.member.name }

            val unpaidMembers = memberList.filter { member ->
                if (paidMap.containsKey(member.id)) {
                    false
                } else {
                    val summary = summariesMap[member.id]
                    val trackedForMonth = summary?.allTrackedMonths?.any { it.year == y && it.month == m } ?: false
                    trackedForMonth || ym == nowYm
                }
            }.sortedBy { it.name }

            val totalCollected = paidEntries.sumOf { it.amountPaid.toLong() }
            val totalExpected = totalCollected + unpaidMembers.sumOf { it.monthlyDue.toLong() }
            val totalExpenses = expensesByYm[ym].orEmpty().sumOf { it.amount.toLong() }
            val totalCount = paidEntries.size + unpaidMembers.size
            val pct = if (totalCount > 0) ((paidEntries.size * 100.0) / totalCount).toInt() else 0

            MonthlyFullReportItem(
                year = y,
                month = m,
                totalCollected = totalCollected,
                totalExpected = totalExpected,
                totalExpenses = totalExpenses,
                paidEntries = paidEntries,
                unpaidMembers = unpaidMembers,
                collectionPercentage = pct
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun parseJoinedYearMonth(dateStr: String): Int? {
        val trimmed = dateStr.trim()
        if (trimmed.isBlank()) return null
        val parts = trimmed.split("-", "/", ".")
        if (parts.size != 3) return null
        val p0 = parts[0].toIntOrNull() ?: return null
        val p1 = parts[1].toIntOrNull() ?: return null
        val p2 = parts[2].toIntOrNull() ?: return null
        return when {
            p2 in 2000..2100 && p1 in 1..12 -> p2 * 12 + (p1 - 1)
            p0 in 2000..2100 && p1 in 1..12 -> p0 * 12 + (p1 - 1)
            else -> null
        }
    }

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
    fun addMember(name: String, phone: String, address: String, designation: String, monthlyDue: Int, photoUrl: String = "", joinedDate: String = "") {
        viewModelScope.launch {
            val dateStr = joinedDate.ifBlank {
                SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            }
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
        recordDuePaymentForMonth(
            memberId = memberId,
            year = _selectedYear.value,
            month = _selectedMonth.value,
            amount = amount,
            isPaid = isPaid,
            paymentMethod = paymentMethod,
            receiptNote = receiptNote,
            paymentDate = paymentDate
        )
    }

    fun recordDuePaymentForMonth(
        memberId: Long,
        year: Int,
        month: Int,
        amount: Int,
        isPaid: Boolean,
        paymentMethod: String,
        receiptNote: String,
        paymentDate: String
    ) {
        viewModelScope.launch {
            repository.setDuePaymentStatus(
                memberId = memberId,
                year = year,
                month = month,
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

    // Institution Profile & Real Photo Management
    private fun saveMadrasaProfileToPrefs(profile: MadrasaProfile) {
        prefs.edit()
            .putString("inst_name", profile.name)
            .putString("inst_subtitle", profile.subtitle)
            .putString("inst_address", profile.address)
            .putString("inst_established", profile.establishedYear)
            .putString("inst_about", profile.aboutText)
            .putString("inst_photo_url", profile.photoUrl)
            .apply()
    }

    fun updateMadrasaProfile(
        name: String,
        subtitle: String,
        address: String,
        establishedYear: String,
        aboutText: String,
        photoUrl: String
    ) {
        val updated = MadrasaProfile(
            name = name.ifBlank { "আলী আজগার সিদ্দিকিয়া মাদ্রাসা" },
            subtitle = subtitle.ifBlank { "সদস্য চাঁদা ও আয়-ব্যয় ব্যবস্থাপনা কমিটি (Kolkata)" },
            address = address.ifBlank { "কলকাতা, পশ্চিমবঙ্গ, ভারত" },
            establishedYear = establishedYear.ifBlank { "প্রতিষ্ঠিত: ২০২১" },
            aboutText = aboutText.ifBlank { "দ্বীনি ও নৈতিক শিক্ষার প্রসার এবং সামাজিক কল্যাণমূলক কার্যক্রমে নিবেদিত একটি ঐতিহ্যবাহী ইসলামী শিক্ষা প্রতিষ্ঠান।" },
            photoUrl = photoUrl
        )
        _madrasaProfile.value = updated
        saveMadrasaProfileToPrefs(updated)
        viewModelScope.launch {
            syncManager.uploadMadrasaProfile(updated)
        }
    }

    fun updateMadrasaPhoto(photoUrl: String) {
        val current = _madrasaProfile.value
        updateMadrasaProfile(
            name = current.name,
            subtitle = current.subtitle,
            address = current.address,
            establishedYear = current.establishedYear,
            aboutText = current.aboutText,
            photoUrl = photoUrl
        )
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
                paymentInfo = _paymentInfo.value,
                madrasaProfile = _madrasaProfile.value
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

    fun shareMemberDueToWhatsApp(context: Context, summary: MemberDuesSummary) {
        ShareStatementUtils.shareMemberDueNotice(
            context = context,
            summary = summary,
            paymentInfo = _paymentInfo.value
        )
    }
}
