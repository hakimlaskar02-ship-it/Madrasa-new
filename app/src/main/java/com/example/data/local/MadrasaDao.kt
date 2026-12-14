package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.DueRecord
import com.example.data.model.Expense
import com.example.data.model.MadrasaProject
import com.example.data.model.Member
import com.example.data.model.Notice
import kotlinx.coroutines.flow.Flow

@Dao
interface MadrasaDao {

    // --- Members ---
    @Query("SELECT * FROM members ORDER BY id ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Long): Member?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<Member>)

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)

    @Query("DELETE FROM members WHERE id = :id")
    suspend fun deleteMemberById(id: Long)

    @Query("DELETE FROM members")
    suspend fun clearMembers()

    @Transaction
    suspend fun syncMembers(members: List<Member>) {
        clearMembers()
        if (members.isNotEmpty()) {
            insertMembers(members)
        }
    }

    @Query("SELECT id FROM members")
    suspend fun getAllMemberIds(): List<Long>

    @Query("DELETE FROM dues_records WHERE memberId NOT IN (SELECT id FROM members)")
    suspend fun deleteOrphanedDues()

    @Query("DELETE FROM dues_records WHERE memberId = :memberId")
    suspend fun deleteDuesByMemberId(memberId: Long)

    // --- Dues ---
    @Query("SELECT * FROM dues_records WHERE year = :year AND month = :month")
    fun getDuesForMonth(year: Int, month: Int): Flow<List<DueRecord>>

    @Query("SELECT * FROM dues_records")
    fun getAllDues(): Flow<List<DueRecord>>

    @Query("SELECT * FROM dues_records WHERE memberId = :memberId AND year = :year AND month = :month LIMIT 1")
    suspend fun getDueRecord(memberId: Long, year: Int, month: Int): DueRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDue(dueRecord: DueRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDues(dues: List<DueRecord>)

    @Query("DELETE FROM dues_records WHERE id = :id")
    suspend fun deleteDueById(id: Long)

    @Query("DELETE FROM dues_records")
    suspend fun clearDues()

    @Transaction
    suspend fun syncDues(dues: List<DueRecord>) {
        clearDues()
        if (dues.isNotEmpty()) {
            insertDues(dues)
        }
    }

    // --- Expenses ---
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<Expense>)

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Transaction
    suspend fun syncExpenses(expenses: List<Expense>) {
        clearExpenses()
        if (expenses.isNotEmpty()) {
            insertExpenses(expenses)
        }
    }

    // --- Notices ---
    @Query("SELECT * FROM notices ORDER BY isPinned DESC, id DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<Notice>)

    @Update
    suspend fun updateNotice(notice: Notice)

    @Delete
    suspend fun deleteNotice(notice: Notice)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: Long)

    @Query("DELETE FROM notices")
    suspend fun clearNotices()

    @Transaction
    suspend fun syncNotices(notices: List<Notice>) {
        clearNotices()
        if (notices.isNotEmpty()) {
            insertNotices(notices)
        }
    }

    // --- Projects ---
    @Query("SELECT * FROM projects ORDER BY id ASC")
    fun getAllProjects(): Flow<List<MadrasaProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: MadrasaProject): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<MadrasaProject>)

    @Update
    suspend fun updateProject(project: MadrasaProject)

    @Delete
    suspend fun deleteProject(project: MadrasaProject)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    @Query("DELETE FROM projects")
    suspend fun clearProjects()

    @Transaction
    suspend fun syncProjects(projects: List<MadrasaProject>) {
        clearProjects()
        if (projects.isNotEmpty()) {
            insertProjects(projects)
        }
    }

    @Query("SELECT COUNT(*) FROM members")
    suspend fun getMemberCount(): Int

    @Transaction
    suspend fun clearAllData() {
        clearMembers()
        clearDues()
        clearExpenses()
        clearNotices()
        clearProjects()
    }
}
