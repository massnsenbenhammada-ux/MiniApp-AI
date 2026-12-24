package com.massnsenbenhammada.minappai

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InspectionStoreTest {
    private lateinit var store: InspectionStore

    @Before
    fun setUp() {
        store = InspectionStore(RuntimeEnvironment.getApplication())
        store.clear()
    }

    @Test
    fun savesAndClearsLocalHistory() {
        store.append(listOf(InspectionElement("Visible", "TextView", false)))
        assertEquals(1, store.load().size)

        store.clear()

        assertTrue(store.load().isEmpty())
    }

    @Test
    fun keepsHistoryBoundedToTwentyRecords() {
        repeat(InspectionStore.MAX_RECORDS + 3) { index ->
            store.append(listOf(InspectionElement("Item " + index, "TextView", false)))
        }

        assertEquals(InspectionStore.MAX_RECORDS, store.load().size)
    }

    @Test
    fun storesStatusLocally() {
        store.setStatus("Ready")
        assertEquals("Ready", store.status())
    }
}
