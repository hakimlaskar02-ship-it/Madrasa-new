package com.example.ui.components

import java.text.NumberFormat
import java.util.Locale

object BengaliNumberUtils {
    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengali(number: Long): String {
        return toBengali(number.toString())
    }

    fun toBengali(number: Int): String {
        return toBengali(number.toString())
    }

    fun toBengali(text: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatEnglishNumber(amount: Long): String {
        return NumberFormat.getNumberInstance(Locale.US).format(amount)
    }

    fun formatTaka(amount: Long): String {
        return "₹ " + formatEnglishNumber(amount) + " টাকা"
    }

    fun formatTaka(amount: Int): String {
        return formatTaka(amount.toLong())
    }

    fun formatRupeeTaka(amount: Long): String {
        return formatTaka(amount)
    }

    fun formatRupeeTaka(amount: Int): String {
        return formatTaka(amount.toLong())
    }

    val BENGALI_MONTHS = listOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর"
    )

    fun getMonthName(monthNumber: Int): String {
        val index = (monthNumber - 1).coerceIn(0, 11)
        return BENGALI_MONTHS[index]
    }

    val HADITH_QUOTES = listOf(
        Pair(
            "“তোমাদের মধ্যে সর্বোত্তম ব্যক্তি সে, যে নিজে কুরআন শেখে এবং অন্যকে শেখায়।”",
            "সহীহ বুখারী — ৫০২৭"
        ),
        Pair(
            "“সাদাকা সম্পদ হ্রাস করে না, বরং আল্লাহ ক্ষমাশীলতার দ্বারা সম্মান বৃদ্ধি করেন।”",
            "সহীহ মুসলিম — ২৫৮৮"
        ),
        Pair(
            "“মানুষ যখন মারা যায়, তার সকল আমল বন্ধ হয়ে যায় তিনটি ছাড়া: সদকায়ে জারিয়া, কল্যাণকর জ্ঞান ও সুসন্তানের দোয়া।”",
            "সহীহ মুসলিম — ১৬৩১"
        ),
        Pair(
            "“যে ব্যক্তি দ্বীনি ইলম অর্জনের পথে চলে, আল্লাহ তার জন্য জান্নাতের পথ সহজ করে দেন।”",
            "জামে আত-তিরমিজী — ২৬৪৬"
        )
    )
}
