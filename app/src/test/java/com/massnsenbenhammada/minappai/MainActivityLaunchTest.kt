package com.massnsenbenhammada.minappai

import android.view.ViewGroup
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.massnsenbenhammada.minappai.core.FoundationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MainActivityLaunchTest {
    @Test
    fun mainActivityLaunchesWithScrollableContentAndRequiredControls() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.setup()

        try {
            val activity = controller.get()
            val content = activity.findViewById<ViewGroup>(android.R.id.content)

            assertNotNull(content)
            assertEquals(1, content.childCount)
            val scrollView = content.getChildAt(0) as ScrollView
            assertTrue(scrollView.isFillViewport)

            val layout = scrollView.getChildAt(0) as LinearLayout
            assertEquals(6, layout.childCount)
            val status = layout.getChildAt(0) as TextView
            assertEquals(FoundationStatus.MESSAGE, status.text.toString())
            assertEquals("foundation-status", status.tag)
            assertEquals("نسخ جميع النتائج", (layout.getChildAt(4) as Button).text.toString())

            val appearance = activity.window.insetsController?.systemBarsAppearance ?: 0
            assertTrue(appearance.and(WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS) != 0)
            assertTrue(appearance.and(WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS) != 0)
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
