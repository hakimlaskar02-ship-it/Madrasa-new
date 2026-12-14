package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String,
    val designation: String = "সাধারণ সদস্য",
    val monthlyDue: Int = 500,
    val avatarColorIndex: Int = 0,
    val photoUrl: String = "",
    val joinedDate: String = "",
    val isActive: Boolean = true
)

@Entity(
    tableName = "dues_records",
    indices = [Index(value = ["memberId", "year", "month"], unique = true)]
)
data class DueRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val year: Int,
    val month: Int,
    val isPaid: Boolean,
    val amountPaid: Int,
    val paymentDate: String = "",
    val paymentMethod: String = "ক্যাশ (Cash)",
    val receiptNote: String = ""
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val amount: Int,
    val expenseDate: String,
    val recordedBy: String = "কোষাধ্যক্ষ",
    val voucherNumber: String = "",
    val receiptPhotoUrl: String = ""
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val date: String,
    val priority: String = "সাধারণ",
    val isPinned: Boolean = false
)

@Entity(tableName = "projects")
data class MadrasaProject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val targetAmount: Long,
    val raisedAmount: Long,
    val status: String = "চলমান", // চলমান, পরিকল্পিত, সম্পন্ন
    val startDate: String = ""
)

data class MemberWithDueStatus(
    val member: Member,
    val dueRecord: DueRecord?
)
