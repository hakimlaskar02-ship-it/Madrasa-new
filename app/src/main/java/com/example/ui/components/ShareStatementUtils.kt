package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.data.model.DueRecord
import com.example.data.model.Member
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.MadrasaProfile
import com.example.ui.viewmodel.MemberDuesSummary
import com.example.ui.viewmodel.MonthlyFullReportItem
import com.example.ui.viewmodel.PaymentInfo

object ShareStatementUtils {

    fun buildFullAllMonthsReportText(
        madrasaProfile: MadrasaProfile,
        summary: DashboardSummary,
        monthsReport: List<MonthlyFullReportItem>,
        memberSummaries: List<MemberDuesSummary>,
        paymentInfo: PaymentInfo,
        includePaymentDetails: Boolean = true
    ): String {
        val totalPendingAll = memberSummaries.sumOf { it.totalDueAmount }
        val builder = StringBuilder()
        builder.append("🕌 *${madrasaProfile.name}*\n")
        builder.append("📍 ${madrasaProfile.address}\n")
        builder.append("📊 *সকল মাসের সম্পূর্ণ চাঁদা আদায় ও বকেয়া রিপোর্ট*\n")
        builder.append("━━━━━━━━━━━━━━━━━━━━\n\n")

        builder.append("💰 *সর্বমোট আর্থিক সারসংক্ষেপ:*\n")
        builder.append("• সর্বমোট আদায়: *${BengaliNumberUtils.formatTaka(summary.totalCollectionAllTime)}*\n")
        builder.append("• সর্বমোট ব্যয়: *${BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime)}*\n")
        builder.append("• বর্তমান মোট তহবিল: *${BengaliNumberUtils.formatTaka(summary.currentBalance)}*\n")
        builder.append("• মোট বকেয়া পাওনা: *${BengaliNumberUtils.formatTaka(totalPendingAll)}*\n")
        builder.append("• মোট সদস্য: ${BengaliNumberUtils.toBengali(summary.totalMembers)} জন\n\n")

        if (monthsReport.isEmpty()) {
            builder.append("কোনো মাসের হিসাব পাওয়া যায়নি।\n\n")
        } else {
            monthsReport.forEach { monthItem ->
                val mName = BengaliNumberUtils.getMonthName(monthItem.month)
                val yStr = BengaliNumberUtils.toBengali(monthItem.year)
                builder.append("📅 *━━ $mName $yStr ━━*\n")
                builder.append("• মোট উঠেছে: *${BengaliNumberUtils.formatTaka(monthItem.totalCollected)}* (লক্ষ্য: ${BengaliNumberUtils.formatTaka(monthItem.totalExpected)})\n")
                builder.append("• এই মাসে ব্যয়: ${BengaliNumberUtils.formatTaka(monthItem.totalExpenses)}\n")
                builder.append("• পরিশোধ: ${BengaliNumberUtils.toBengali(monthItem.paidEntries.size)} জন | বাকি: ${BengaliNumberUtils.toBengali(monthItem.unpaidMembers.size)} জন (${BengaliNumberUtils.toBengali(monthItem.collectionPercentage)}%)\n\n")

                builder.append("✅ *যারা দিয়েছেন (${BengaliNumberUtils.toBengali(monthItem.paidEntries.size)} জন):*\n")
                if (monthItem.paidEntries.isEmpty()) {
                    builder.append("   কেউ এখনো পরিশোধ করেননি।\n")
                } else {
                    monthItem.paidEntries.forEachIndexed { idx, entry ->
                        val methodTag = entry.paymentMethod.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                        builder.append("   ${BengaliNumberUtils.toBengali(idx + 1)}. ${entry.member.name} — ${BengaliNumberUtils.formatTaka(entry.amountPaid)}$methodTag\n")
                    }
                }
                builder.append("\n")

                builder.append("❌ *যারা এখনো দেননি (${BengaliNumberUtils.toBengali(monthItem.unpaidMembers.size)} জন):*\n")
                if (monthItem.unpaidMembers.isEmpty()) {
                    builder.append("   আলহামদুলিল্লাহ, এই মাসে কোনো বকেয়া নেই!\n")
                } else {
                    monthItem.unpaidMembers.forEachIndexed { idx, m ->
                        builder.append("   ${BengaliNumberUtils.toBengali(idx + 1)}. ${m.name} (${m.designation}) — ${BengaliNumberUtils.formatTaka(m.monthlyDue)}\n")
                    }
                }
                builder.append("\n")
            }
        }

        if (includePaymentDetails) {
            appendPaymentFooter(builder, paymentInfo)
        }
        return builder.toString()
    }

    fun buildSingleMonthFullReportText(
        madrasaProfile: MadrasaProfile,
        summary: DashboardSummary,
        monthItem: MonthlyFullReportItem,
        paymentInfo: PaymentInfo,
        includePaymentDetails: Boolean = true
    ): String {
        val mName = BengaliNumberUtils.getMonthName(monthItem.month)
        val yStr = BengaliNumberUtils.toBengali(monthItem.year)
        val builder = StringBuilder()
        builder.append("🕌 *${madrasaProfile.name}*\n")
        builder.append("📍 ${madrasaProfile.address}\n")
        builder.append("📊 *মাসিক পূর্ণাঙ্গ চাঁদা রিপোর্ট — $mName $yStr*\n")
        builder.append("━━━━━━━━━━━━━━━━━━━━\n\n")

        builder.append("💰 *এই মাসের হিসাব:*\n")
        builder.append("• মোট উঠেছে: *${BengaliNumberUtils.formatTaka(monthItem.totalCollected)}*\n")
        builder.append("• ধার্যকৃত মোট লক্ষ্য: ${BengaliNumberUtils.formatTaka(monthItem.totalExpected)}\n")
        builder.append("• এই মাসে ব্যয়: ${BengaliNumberUtils.formatTaka(monthItem.totalExpenses)}\n")
        builder.append("• বর্তমান মোট তহবিল: *${BengaliNumberUtils.formatTaka(summary.currentBalance)}*\n")
        builder.append("• আদায় হার: ${BengaliNumberUtils.toBengali(monthItem.collectionPercentage)}% (${BengaliNumberUtils.toBengali(monthItem.paidEntries.size)}/${BengaliNumberUtils.toBengali(monthItem.paidEntries.size + monthItem.unpaidMembers.size)} জন)\n\n")

        builder.append("✅ *যারা চাঁদা দিয়েছেন (${BengaliNumberUtils.toBengali(monthItem.paidEntries.size)} জন):*\n")
        if (monthItem.paidEntries.isEmpty()) {
            builder.append("   কেউ এখনো পরিশোধ করেননি।\n")
        } else {
            monthItem.paidEntries.forEachIndexed { idx, entry ->
                val datePart = if (entry.paymentDate.isNotBlank()) ", ${entry.paymentDate}" else ""
                val methodPart = if (entry.paymentMethod.isNotBlank()) " (${entry.paymentMethod}$datePart)" else ""
                builder.append("${BengaliNumberUtils.toBengali(idx + 1)}. ${entry.member.name} — *${BengaliNumberUtils.formatTaka(entry.amountPaid)}*$methodPart\n")
            }
        }
        builder.append("\n")

        builder.append("❌ *যারা এখনো দেননি (${BengaliNumberUtils.toBengali(monthItem.unpaidMembers.size)} জন):*\n")
        if (monthItem.unpaidMembers.isEmpty()) {
            builder.append("   আলহামদুলিল্লাহ, এই মাসে কোনো সদস্যের চাঁদা বাকি নেই।\n")
        } else {
            monthItem.unpaidMembers.forEachIndexed { idx, m ->
                builder.append("${BengaliNumberUtils.toBengali(idx + 1)}. ${m.name} (${m.designation}) — ${BengaliNumberUtils.formatTaka(m.monthlyDue)}\n")
            }
        }
        builder.append("\n")

        if (includePaymentDetails) {
            appendPaymentFooter(builder, paymentInfo)
        }
        return builder.toString()
    }

    fun buildMemberWiseAllMonthsReportText(
        madrasaProfile: MadrasaProfile,
        summary: DashboardSummary,
        memberSummaries: List<MemberDuesSummary>,
        paymentInfo: PaymentInfo,
        includePaymentDetails: Boolean = true
    ): String {
        val unpaidMembers = memberSummaries.filter { it.unpaidMonthsCount > 0 }
            .sortedByDescending { it.totalDueAmount }
        val clearedMembers = memberSummaries.filter { it.unpaidMonthsCount == 0 }
            .sortedByDescending { it.totalPaidAmount }
        val totalPendingAll = memberSummaries.sumOf { it.totalDueAmount }

        val builder = StringBuilder()
        builder.append("🕌 *${madrasaProfile.name}*\n")
        builder.append("📍 ${madrasaProfile.address}\n")
        builder.append("📋 *সদস্যভিত্তিক সব মাসের জমা ও বকেয়া রিপোর্ট*\n")
        builder.append("━━━━━━━━━━━━━━━━━━━━\n\n")

        builder.append("💰 *মোট হিসাব:*\n")
        builder.append("• সর্বমোট উঠেছে: *${BengaliNumberUtils.formatTaka(summary.totalCollectionAllTime)}*\n")
        builder.append("• সর্বমোট ব্যয়: *${BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime)}*\n")
        builder.append("• বর্তমান তহবিল: *${BengaliNumberUtils.formatTaka(summary.currentBalance)}*\n")
        builder.append("• মোট বকেয়া বাকি: *${BengaliNumberUtils.formatTaka(totalPendingAll)}*\n")
        builder.append("• বকেয়া আছে: ${BengaliNumberUtils.toBengali(unpaidMembers.size)} জন | পরিশোধিত: ${BengaliNumberUtils.toBengali(clearedMembers.size)} জন\n\n")

        builder.append("⚠️ *যাদের চাঁদা বাকি আছে (${BengaliNumberUtils.toBengali(unpaidMembers.size)} জন):*\n")
        if (unpaidMembers.isEmpty()) {
            builder.append("   আলহামদুলিল্লাহ, কারো কোনো বকেয়া নেই!\n")
        } else {
            unpaidMembers.forEachIndexed { idx, s ->
                val monthsText = s.unpaidMonthsList.joinToString(", ") {
                    "${BengaliNumberUtils.getMonthName(it.month)} ${BengaliNumberUtils.toBengali(it.year % 100)}"
                }
                builder.append("${BengaliNumberUtils.toBengali(idx + 1)}. *${s.member.name}* (${s.member.designation})\n")
                builder.append("   • বাকি: *${BengaliNumberUtils.toBengali(s.unpaidMonthsCount)} মাস* (${BengaliNumberUtils.formatTaka(s.totalDueAmount)})\n")
                builder.append("   • বকেয়া মাস: $monthsText\n")
                builder.append("   • মোট জমা দিয়েছেন: ${BengaliNumberUtils.toBengali(s.paidMonthsCount)} মাস (${BengaliNumberUtils.formatTaka(s.totalPaidAmount)})\n")
            }
        }
        builder.append("\n")

        builder.append("✅ *যারা সম্পূর্ণ পরিশোধ করেছেন (${BengaliNumberUtils.toBengali(clearedMembers.size)} জন):*\n")
        if (clearedMembers.isEmpty()) {
            builder.append("   তালিকা ফাঁকা।\n")
        } else {
            clearedMembers.forEachIndexed { idx, s ->
                builder.append("${BengaliNumberUtils.toBengali(idx + 1)}. ${s.member.name} — মোট জমা ${BengaliNumberUtils.toBengali(s.paidMonthsCount)} মাস (*${BengaliNumberUtils.formatTaka(s.totalPaidAmount)}*)\n")
            }
        }
        builder.append("\n")

        if (includePaymentDetails) {
            appendPaymentFooter(builder, paymentInfo)
        }
        return builder.toString()
    }

    private fun appendPaymentFooter(builder: StringBuilder, paymentInfo: PaymentInfo) {
        builder.append("📱 *চাঁদা ও অনুদান পরিশোধের মাধ্যম (PhonePe / GPay / Paytm / Bank):*\n")
        builder.append("• PhonePe: ${paymentInfo.phonePeNumber}\n")
        builder.append("• Google Pay: ${paymentInfo.googlePayNumber}\n")
        builder.append("• Paytm: ${paymentInfo.paytmNumber}\n")
        builder.append("• UPI ID: ${paymentInfo.upiId}\n")
        builder.append("• ${paymentInfo.bankName}\n")
        builder.append("  হিসাব নম্বর: ${paymentInfo.bankAccountNumber} | IFSC: ${paymentInfo.bankIfsc}\n")
        builder.append("  হিসাবের নাম: ${paymentInfo.bankAccountName}\n")
        builder.append("  শাখা: ${paymentInfo.bankBranch}\n\n")
        builder.append("📌 *বিশেষ অনুরোধ:* ${paymentInfo.referenceInstruction}\n")
        builder.append("সকল সদস্য ও দ্বীনি ভাইদের সময়মতো মাদ্রাসার চাঁদা পরিশোধের অনুরোধ করা হচ্ছে। জাযাকাল্লাহু খাইরান।")
    }

    fun shareTextToWhatsApp(context: Context, text: String, chooserTitle: String = "WhatsApp গ্রুপে রিপোর্ট শেয়ার করুন") {
        val packageManager = context.packageManager
        val whatsAppPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
        val targetPackage = whatsAppPackages.firstOrNull { pkg ->
            val testIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(pkg)
            }
            testIntent.resolveActivity(packageManager) != null
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }

        try {
            if (targetPackage != null) {
                context.startActivity(sendIntent)
            } else {
                context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
            }
        } catch (e: Exception) {
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(fallbackIntent, chooserTitle))
        }
    }

    fun shareTextWithChooser(context: Context, text: String, chooserTitle: String = "রিপোর্ট শেয়ার করুন") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
    }

    fun copyReportToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Madrasa Full Report", text))
        Toast.makeText(context, "সম্পূর্ণ রিপোর্ট কপি করা হয়েছে! WhatsApp-এ পেস্ট করুন", Toast.LENGTH_SHORT).show()
    }

    fun shareMonthlyReportToWhatsApp(
        context: Context,
        monthName: String,
        year: Int,
        summary: DashboardSummary,
        members: List<Member>,
        dues: List<DueRecord>,
        paymentInfo: PaymentInfo
    ) {
        val paidMap = dues.filter { it.isPaid }.associateBy { it.memberId }
        val paidMembers = members.filter { paidMap.containsKey(it.id) }
        val unpaidMembers = members.filter { !paidMap.containsKey(it.id) }
        val yStr = BengaliNumberUtils.toBengali(year)

        val builder = StringBuilder()
        builder.append("🕌 *আলী আজগার সিদ্দিকিয়া মাদ্রাসা*\n")
        builder.append("📊 *মাসিক চাঁদা আদায় ও আর্থিক বিবরণী*\n")
        builder.append("🗓️ মাস: $monthName, $yStr\n\n")

        builder.append("💰 *আর্থিক সারসংক্ষেপ:*\n")
        builder.append("• বর্তমান তহবিল স্থিতি: ${BengaliNumberUtils.formatTaka(summary.currentBalance)}\n")
        builder.append("• চলতি মাসে আদায়: ${BengaliNumberUtils.formatTaka(summary.thisMonthCollection)}\n")
        builder.append("• চলতি মাসে ব্যয়: ${BengaliNumberUtils.formatTaka(summary.thisMonthExpenses)}\n")
        builder.append("• চাঁদা প্রদানকারী: ${BengaliNumberUtils.toBengali(paidMembers.size)} জন (মোট ${BengaliNumberUtils.toBengali(summary.totalMembers)} জনের মধ্যে)\n\n")

        if (paidMembers.isNotEmpty()) {
            builder.append("✅ *যারা চাঁদা দিয়েছেন (${BengaliNumberUtils.toBengali(paidMembers.size)} জন):*\n")
            paidMembers.forEachIndexed { index, m ->
                val rec = paidMap[m.id]
                val amt = rec?.amountPaid?.takeIf { it > 0 } ?: m.monthlyDue
                builder.append("${BengaliNumberUtils.toBengali(index + 1)}. ${m.name} — ${BengaliNumberUtils.formatTaka(amt)}\n")
            }
            builder.append("\n")
        }

        if (unpaidMembers.isNotEmpty()) {
            builder.append("❌ *যারা এখনো দেননি (${BengaliNumberUtils.toBengali(unpaidMembers.size)} জন):*\n")
            unpaidMembers.forEachIndexed { index, m ->
                builder.append("${BengaliNumberUtils.toBengali(index + 1)}. ${m.name} (${m.designation}) - ${BengaliNumberUtils.formatTaka(m.monthlyDue)}\n")
            }
            builder.append("\n")
        }

        appendPaymentFooter(builder, paymentInfo)
        shareTextToWhatsApp(context, builder.toString(), "মাদ্রাসার হিসাব বিবরণী শেয়ার করুন")
    }

    fun shareMemberDueNotice(
        context: Context,
        summary: MemberDuesSummary,
        paymentInfo: PaymentInfo
    ) {
        val m = summary.member
        val builder = StringBuilder()
        builder.append("🕌 *আলী আজগার সিদ্দিকিয়া মাদ্রাসা*\n")
        builder.append("আসসালামু আলাইকুম, *${m.name}* (${m.designation})\n\n")

        if (summary.unpaidMonthsCount > 0) {
            builder.append("📋 *চাঁদার বকেয়া বিবরণী:*\n")
            builder.append("• মাসিক ধার্যকৃত চাঁদা: ${BengaliNumberUtils.formatTaka(m.monthlyDue)}\n")
            builder.append("• মোট বকেয়া মাস: *${BengaliNumberUtils.toBengali(summary.unpaidMonthsCount)} মাস*\n")
            builder.append("• সর্বমোট বকেয়া পরিমাণ: *${BengaliNumberUtils.formatTaka(summary.totalDueAmount)}*\n\n")
            builder.append("🗓️ *বকেয়া মাসসমূহ:*\n")
            summary.unpaidMonthsList.forEachIndexed { idx, item ->
                val mName = BengaliNumberUtils.getMonthName(item.month)
                val yStr = BengaliNumberUtils.toBengali(item.year)
                builder.append("${BengaliNumberUtils.toBengali(idx + 1)}. $mName $yStr — ${BengaliNumberUtils.formatTaka(item.expectedAmount)}\n")
            }
            builder.append("\n")
        } else {
            builder.append("✅ আপনার বর্তমান কোনো মাসিক চাঁদা বকেয়া নেই।\n")
            builder.append("• মোট পরিশোধিত: ${BengaliNumberUtils.toBengali(summary.paidMonthsCount)} মাস (${BengaliNumberUtils.formatTaka(summary.totalPaidAmount)})\n\n")
        }

        builder.append("📱 *পরিশোধের মাধ্যম (PhonePe / GPay / Paytm / Bank):*\n")
        builder.append("• PhonePe: ${paymentInfo.phonePeNumber}\n")
        builder.append("• Google Pay: ${paymentInfo.googlePayNumber}\n")
        builder.append("• Paytm: ${paymentInfo.paytmNumber}\n")
        builder.append("• UPI ID: ${paymentInfo.upiId}\n")
        builder.append("• ${paymentInfo.bankName} (A/C: ${paymentInfo.bankAccountNumber}, IFSC: ${paymentInfo.bankIfsc})\n\n")
        builder.append("📌 ${paymentInfo.referenceInstruction}\n")
        builder.append("জাযাকাল্লাহু খাইরান।")

        shareTextToWhatsApp(context, builder.toString(), "সদস্যের চাঁদার বিবরণী শেয়ার করুন")
    }
}
