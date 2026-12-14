package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.BengaliNumberUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("আলী আজগার সিদ্দিকিয়া মাদ্রাসা", appName)
  }

  @Test
  fun `test bengali numeral conversions`() {
    assertEquals("০", BengaliNumberUtils.toBengali(0))
    assertEquals("১২৩৪৫৬৭৮৯০", BengaliNumberUtils.toBengali(1234567890))
    assertEquals("৳১,৫০০", BengaliNumberUtils.formatTaka(1500))
  }
}
