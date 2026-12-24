package com.massnsenbenhammada.minappai

import android.view.ViewGroup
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
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
