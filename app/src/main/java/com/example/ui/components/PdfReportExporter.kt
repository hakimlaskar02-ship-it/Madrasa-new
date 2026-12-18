package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.MadrasaProfile
import com.example.ui.viewmodel.MemberDuesSummary
import com.example.ui.viewmodel.MonthlyFullReportItem
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 36f
    private const val BOTTOM_LIMIT = 790f

    fun buildPdfDocument(
        madrasaProfile: MadrasaProfile,
        summary: DashboardSummary,
        monthsReport: List<MonthlyFullReportItem>,
        memberSummaries: List<MemberDuesSummary>
    ): PdfDocument {
        val document = PdfDocument()
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = 36f

        val emeraldBgPaint = Paint().apply {
            color = Color.parseColor("#002D20")
            style = Paint.Style.FILL
        }
        val goldPaint = Paint().apply {
            color = Color.parseColor("#D9B64C")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5D76E")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#003F2D")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10f
        }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15803D")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DC2626")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boxBgPaint = Paint().apply {
            color = Color.parseColor("#F5F8F3")
            style = Paint.Style.FILL
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        fun nextPage() {
            document.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            page = document.startPage(pageInfo)
            canvas = page.canvas
            y = 42f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > BOTTOM_LIMIT) {
                nextPage()
            }
        }

        // Top Institutional Banner
        canvas.drawRoundRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 76f, 12f, 12f, emeraldBgPaint)
        canvas.drawRoundRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 76f, 12f, 12f, goldPaint)
        canvas.drawText(madrasaProfile.name, MARGIN_X + 14f, y + 28f, headerTitlePaint)
        canvas.drawText(madrasaProfile.subtitle, MARGIN_X + 14f, y + 46f, headerSubPaint)
        val genDate = SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.US).format(Date())
        canvas.drawText("${madrasaProfile.address} • রিপোর্ট তারিখ: $genDate", MARGIN_X + 14f, y + 63f, headerSubPaint)
        y += 94f

        // Overall Financial Summary Box
        val totalPendingAll = memberSummaries.sumOf { it.totalDueAmount }
        canvas.drawRoundRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 64f, 10f, 10f, boxBgPaint)
        canvas.drawRoundRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 64f, 10f, 10f, dividerPaint)
        canvas.drawText("সার্বিক তহবিল সারসংক্ষেপ", MARGIN_X + 12f, y + 18f, sectionPaint)
        canvas.drawText(
            "সর্বমোট আদায়: ${BengaliNumberUtils.formatTaka(summary.totalCollectionAllTime)}   |   সর্বমোট ব্যয়: ${BengaliNumberUtils.formatTaka(summary.totalExpensesAllTime)}",
            MARGIN_X + 12f,
            y + 36f,
            greenPaint
        )
        canvas.drawText(
            "বর্তমান তহবিল: ${BengaliNumberUtils.formatTaka(summary.currentBalance)}   |   সদস্যদের মোট বকেয়া: ${BengaliNumberUtils.formatTaka(totalPendingAll)}",
            MARGIN_X + 12f,
            y + 53f,
            bodyPaint
        )
        y += 84f

        // Section 1: Month-by-Month Breakdown
        canvas.drawText("মাসভিত্তিক আদায়, ব্যয় ও বকেয়া রিপোর্ট", MARGIN_X, y, sectionPaint)
        y += 10f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, dividerPaint)
        y += 16f

        if (monthsReport.isEmpty()) {
            canvas.drawText("কোনো মাসের হিসাব রেকর্ড পাওয়া যায়নি।", MARGIN_X, y, bodyPaint)
            y += 20f
        } else {
            monthsReport.forEach { mItem ->
                ensureSpace(64f)
                val monthTitle = "${BengaliNumberUtils.getMonthName(mItem.month)} ${BengaliNumberUtils.toBengali(mItem.year)}"
                canvas.drawText(
                    "$monthTitle  (${BengaliNumberUtils.toBengali(mItem.collectionPercentage)}% আদায়)",
                    MARGIN_X,
                    y,
                    sectionPaint
                )
                y += 15f
                canvas.drawText(
                    "উঠেছে: ${BengaliNumberUtils.formatTaka(mItem.totalCollected)}  |  ব্যয়: ${BengaliNumberUtils.formatTaka(mItem.totalExpenses)}  |  দিয়েছেন: ${BengaliNumberUtils.toBengali(mItem.paidEntries.size)} জন  |  বাকি: ${BengaliNumberUtils.toBengali(mItem.unpaidMembers.size)} জন",
                    MARGIN_X,
                    y,
                    bodyPaint
                )
                y += 14f

                if (mItem.paidEntries.isNotEmpty()) {
                    val paidLine = "পরিশোধ: " + mItem.paidEntries.joinToString(", ") {
                        "${it.member.name} (${BengaliNumberUtils.formatTaka(it.amountPaid)})"
                    }
                    for (chunk in wrapText(paidLine, 84)) {
                        ensureSpace(14f)
                        canvas.drawText(chunk, MARGIN_X + 8f, y, greenPaint)
                        y += 13f
                    }
                }
                if (mItem.unpaidMembers.isNotEmpty()) {
                    val unpaidLine = "বাকি: " + mItem.unpaidMembers.joinToString(", ") {
                        "${it.name} (${BengaliNumberUtils.formatTaka(it.monthlyDue)})"
                    }
                    for (chunk in wrapText(unpaidLine, 84)) {
                        ensureSpace(14f)
                        canvas.drawText(chunk, MARGIN_X + 8f, y, redPaint)
                        y += 13f
                    }
                }
                y += 6f
                canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, dividerPaint)
                y += 14f
            }
        }

        // Section 2: Member-wise Summary
        ensureSpace(44f)
        y += 6f
        canvas.drawText("সদস্যভিত্তিক মোট জমা ও বকেয়া তালিকা", MARGIN_X, y, sectionPaint)
        y += 16f

        memberSummaries.sortedByDescending { it.totalDueAmount }.forEachIndexed { index, mSum ->
            ensureSpace(28f)
            val statusStr = if (mSum.unpaidMonthsCount > 0) {
                "বাকি: ${BengaliNumberUtils.toBengali(mSum.unpaidMonthsCount)} মাস (${BengaliNumberUtils.formatTaka(mSum.totalDueAmount)})"
            } else {
                "সকল মাস পরিশোধিত ✓"
            }
            val line = "${BengaliNumberUtils.toBengali(index + 1)}. ${mSum.member.name} (${mSum.member.designation}) — মোট জমা: ${BengaliNumberUtils.formatTaka(mSum.totalPaidAmount)} | $statusStr"
            for (chunk in wrapText(line, 86)) {
                ensureSpace(14f)
                canvas.drawText(chunk, MARGIN_X, y, if (mSum.unpaidMonthsCount > 0) redPaint else bodyPaint)
                y += 13f
            }
            y += 2f
        }

        document.finishPage(page)
        return document
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        if (text.length <= maxChars) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxChars) {
            var splitIdx = remaining.lastIndexOf(' ', maxChars)
            if (splitIdx <= 0) splitIdx = maxChars
            result.add(remaining.substring(0, splitIdx).trim())
            remaining = remaining.substring(splitIdx).trim()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
    }

    fun sharePdfReport(
        context: Context,
        madrasaProfile: MadrasaProfile,
        summary: DashboardSummary,
        monthsReport: List<MonthlyFullReportItem>,
        memberSummaries: List<MemberDuesSummary>
    ) {
        try {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(reportsDir, "madrasa_hisab_report.pdf")
            val doc = buildPdfDocument(madrasaProfile, summary, monthsReport, memberSummaries)
            FileOutputStream(pdfFile).use { out ->
                doc.writeTo(out)
            }
            doc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${madrasaProfile.name} — পূর্ণ হিসাব রিপোর্ট (PDF)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "PDF রিপোর্ট শেয়ার করুন"))
        } catch (e: Exception) {
            Toast.makeText(context, "PDF তৈরি করতে সমস্যা হয়েছে: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun printOrSavePdf(
        context: Context,
        madrasaProfile: MadrasaProfile,
        summary: DashboardSummary,
        monthsReport: List<MonthlyFullReportItem>,
        memberSummaries: List<MemberDuesSummary>
    ) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                sharePdfReport(context, madrasaProfile, summary, monthsReport, memberSummaries)
                return
            }
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(reportsDir, "madrasa_print_report.pdf")
            val doc = buildPdfDocument(madrasaProfile, summary, monthsReport, memberSummaries)
            FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
            doc.close()

            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("madrasa_hisab_report.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    }
                }
            }

            printManager.print("${madrasaProfile.name} হিসাব রিপোর্ট", adapter, PrintAttributes.Builder().build())
        } catch (e: Exception) {
            Toast.makeText(context, "প্রিন্ট/PDF সংরক্ষণ ব্যর্থ হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }
}
