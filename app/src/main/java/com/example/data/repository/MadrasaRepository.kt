package com.example.data.repository

import com.example.data.local.MadrasaDao
import com.example.data.local.MadrasaDatabase
import com.example.data.model.DueRecord
import com.example.data.model.Expense
import com.example.data.model.MadrasaProject
import com.example.data.model.Member
import com.example.data.model.Notice
import com.example.data.sync.FirebaseSyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MadrasaRepository(
    private val dao: MadrasaDao,
    private var syncManager: FirebaseSyncManager? = null
) {

    fun setSyncManager(manager: FirebaseSyncManager) {
        this.syncManager = manager
    }

    val allMembers: Flow<List<Member>> = dao.getAllMembers()
    val allExpenses: Flow<List<Expense>> = dao.getAllExpenses()
    val allNotices: Flow<List<Notice>> = dao.getAllNotices()
    val allProjects: Flow<List<MadrasaProject>> = dao.getAllProjects()
    val allDues: Flow<List<DueRecord>> = dao.getAllDues()

    fun getDuesForMonth(year: Int, month: Int): Flow<List<DueRecord>> {
        return dao.getDuesForMonth(year, month)
    }

    suspend fun checkAndSeedInitialData(): Unit = withContext(Dispatchers.IO) {
        // App starts clean without any static/fake/dummy data.
        // Never clear cloud dues here because local Room DB may be empty on fresh install
        // before Firestore finishes syncing members and dues.
    }

    suspend fun resetAllDues() = withContext(Dispatchers.IO) {
        dao.clearDues()
        syncManager?.clearAllCloudDues()
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        dao.clearAllData()
        syncManager?.clearAllCloudDues()
    }

    suspend fun insertMember(member: Member): Long = withContext(Dispatchers.IO) {
        val id = dao.insertMember(member)
        val saved = member.copy(id = id)
        syncManager?.uploadMember(saved)
        id
    }

    suspend fun updateMember(member: Member) = withContext(Dispatchers.IO) {
        dao.updateMember(member)
        syncManager?.uploadMember(member)
    }

    suspend fun deleteMember(member: Member) = withContext(Dispatchers.IO) {
        dao.deleteDuesByMemberId(member.id)
        dao.deleteMember(member)
        syncManager?.deleteMember(member)
    }

    suspend fun setDuePaymentStatus(
        memberId: Long,
        year: Int,
        month: Int,
        isPaid: Boolean,
        amount: Int,
        paymentMethod: String = "ক্যাশ (Cash)",
        receiptNote: String = "",
        paymentDate: String = ""
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getDueRecord(memberId, year, month)
        val record = if (existing != null) {
            existing.copy(
                isPaid = isPaid,
                amountPaid = if (isPaid) amount else 0,
                paymentMethod = paymentMethod,
                receiptNote = receiptNote,
                paymentDate = if (isPaid) paymentDate else ""
            )
        } else {
            DueRecord(
                memberId = memberId,
                year = year,
                month = month,
                isPaid = isPaid,
                amountPaid = if (isPaid) amount else 0,
                paymentMethod = paymentMethod,
                receiptNote = receiptNote,
                paymentDate = if (isPaid) paymentDate else ""
            )
        }
        dao.insertOrUpdateDue(record)
        syncManager?.uploadDueRecord(record)
    }

    suspend fun insertExpense(expense: Expense): Long = withContext(Dispatchers.IO) {
        val id = dao.insertExpense(expense)
        val saved = expense.copy(id = id)
        syncManager?.uploadExpense(saved)
        id
    }

    suspend fun updateExpense(expense: Expense) = withContext(Dispatchers.IO) {
        dao.updateExpense(expense)
        syncManager?.uploadExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) = withContext(Dispatchers.IO) {
        dao.deleteExpense(expense)
        syncManager?.deleteExpense(expense)
    }

    suspend fun insertNotice(notice: Notice): Long = withContext(Dispatchers.IO) {
        val id = dao.insertNotice(notice)
        val saved = notice.copy(id = id)
        syncManager?.uploadNotice(saved)
        id
    }

    suspend fun updateNotice(notice: Notice) = withContext(Dispatchers.IO) {
        dao.updateNotice(notice)
        syncManager?.uploadNotice(notice)
    }

    suspend fun deleteNotice(notice: Notice) = withContext(Dispatchers.IO) {
        dao.deleteNotice(notice)
        syncManager?.deleteNotice(notice)
    }

    suspend fun insertProject(project: MadrasaProject): Long = withContext(Dispatchers.IO) {
        val id = dao.insertProject(project)
        val saved = project.copy(id = id)
        syncManager?.uploadProject(saved)
        id
    }

    suspend fun updateProject(project: MadrasaProject) = withContext(Dispatchers.IO) {
        dao.updateProject(project)
        syncManager?.uploadProject(project)
    }

    suspend fun deleteProject(project: MadrasaProject) = withContext(Dispatchers.IO) {
        dao.deleteProject(project)
        syncManager?.deleteProject(project)
    }
}
