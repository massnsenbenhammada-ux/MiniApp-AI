package com.massnsenbenhammada.minappai

import android.util.TypedValue
import android.view.ViewGroup
import android.view.WindowInsetsController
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
    fun mainActivityLaunchesAndDisplaysFoundationMessage() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.setup()

        try {
            val activity = controller.get()
            val content = activity.findViewById<ViewGroup>(android.R.id.content)

            assertNotNull(content)
            assertEquals(1, content.childCount)

            val messageView = content.getChildAt(0)
            assertTrue(messageView is TextView)
            assertEquals(FoundationStatus.MESSAGE, (messageView as TextView).text.toString())

            val lightNavigationBar = TypedValue()
            assertTrue(
                activity.theme.resolveAttribute(
                    android.R.attr.windowLightNavigationBar,
                    lightNavigationBar,
                    true,
                ),
            )
            assertEquals(1, lightNavigationBar.data)

            val appearance = activity.window.insetsController?.systemBarsAppearance ?: 0
            assertTrue(
                appearance.and(WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS) != 0,
            )
            assertTrue(
                appearance.and(WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS) != 0,
            )
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
