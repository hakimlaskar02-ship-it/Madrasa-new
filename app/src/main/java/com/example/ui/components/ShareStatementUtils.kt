package com.example.ui.components

import android.content.Context
import android.content.Intent
import com.example.data.model.DueRecord
import com.example.data.model.Expense
import com.example.data.model.Member
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.PaymentInfo

object ShareStatementUtils {

    fun shareMonthlyReportToWhatsApp(
        context: Context,
        monthName: String,
        year: Int,
        summary: DashboardSummary,
        members: List<Member>,
        dues: List<DueRecord>,
        paymentInfo: PaymentInfo
    ) {
        val paidMemberIds = dues.filter { it.isPaid }.map { it.memberId }.toSet()
        val paidCount = dues.count { it.isPaid }
        val unpaidMembers = members.filter { !paidMemberIds.contains(it.id) }

        val builder = StringBuilder()
        builder.append("🕌 *আলী আজগার সিদ্দিকিয়া মাদ্রাসা*\n")
        builder.append("📊 *মাসিক চাঁদা আদায় ও আর্থিক বিবরণী*\n")
        builder.append("🗓️ মাস: $monthName, $year\n\n")

        builder.append("💰 *আর্থিক সারসংক্ষেপ:*\n")
        builder.append("• বর্তমান তহবিল স্থিতি: ${BengaliNumberUtils.formatTaka(summary.currentBalance)}\n")
        builder.append("• চলতি মাসে আদায়: ${BengaliNumberUtils.formatTaka(summary.thisMonthCollection)}\n")
        builder.append("• চলতি মাসে ব্যয়: ${BengaliNumberUtils.formatTaka(summary.thisMonthExpenses)}\n")
        builder.append("• চাঁদা প্রদানকারী: ${BengaliNumberUtils.toBengali(paidCount)} জন (মোট ${BengaliNumberUtils.toBengali(summary.totalMembers)} জনের মধ্যে)\n\n")

        if (unpaidMembers.isNotEmpty()) {
            builder.append("⚠️ *বকেয়া সদস্য তালিকা:*\n")
            unpaidMembers.take(15).forEachIndexed { index, m ->
                builder.append("${BengaliNumberUtils.toBengali(index + 1)}. ${m.name} (${m.designation}) - ${BengaliNumberUtils.toBengali(m.monthlyDue)} টাকা\n")
            }
            if (unpaidMembers.size > 15) {
                builder.append("... এবং আরো ${BengaliNumberUtils.toBengali(unpaidMembers.size - 15)} জন।\n")
            }
            builder.append("\n")
        }

        builder.append("📱 *চাঁদা ও অনুদান পরিশোধের মাধ্যম (PhonePe / GPay / Paytm / Bank):*\n")
        builder.append("• PhonePe: ${paymentInfo.phonePeNumber}\n")
        builder.append("• Google Pay: ${paymentInfo.googlePayNumber}\n")
        builder.append("• Paytm: ${paymentInfo.paytmNumber}\n")
        builder.append("• UPI ID: ${paymentInfo.upiId}\n")
        builder.append("• ${paymentInfo.bankName}\n")
        builder.append("  হিসাব নম্বর: ${paymentInfo.bankAccountNumber}\n")
        builder.append("  IFSC কোড: ${paymentInfo.bankIfsc}\n")
        builder.append("  হিসাবের নাম: ${paymentInfo.bankAccountName}\n")
        builder.append("  শাখা: ${paymentInfo.bankBranch}\n\n")
        builder.append("📌 *বিশেষ অনুরোধ:* ${paymentInfo.referenceInstruction}\n\n")
        builder.append("সকল সদস্য ও দ্বীনি ভাইদের সময়মতো মাদ্রাসার চাঁদা পরিশোধের অনুরোধ করা হচ্ছে। জাযাকাল্লাহু খাইরান।")

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, builder.toString())
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "মাদ্রাসার হিসাব বিবরণী শেয়ার করুন")
        context.startActivity(shareIntent)
    }
}
