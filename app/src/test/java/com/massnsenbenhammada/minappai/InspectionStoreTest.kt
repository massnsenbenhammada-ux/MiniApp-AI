package com.massnsenbenhammada.minappai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun readsLegacyRecordsWithoutContextAndPersistsNewContext() {
        val preferences =
            RuntimeEnvironment.getApplication().getSharedPreferences(
                InspectionStore.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE,
            )
        preferences
            .edit()
            .putString(
                "history",
                """[{"timestamp":1,"elements":[{"text":"Old","type":"TextView","clickable":false}]}]""",
            ).commit()

        val legacy =
            store
                .load()
                .single()
                .elements
                .single()
        assertEquals("", legacy.sectionTitle)
        assertEquals("", legacy.sectionDescription)

        store.append(
            listOf(
                InspectionElement(
                    "OUVRIR",
                    "Button",
                    true,
                    sectionTitle = "Tâches vidéo",
                    sectionDescription = "Regardez des vidéos",
                ),
            ),
        )

        val saved =
            store
                .load()
                .last()
                .elements
                .single()
        assertEquals("Tâches vidéo", saved.sectionTitle)
        assertEquals("Regardez des vidéos", saved.sectionDescription)
    }

    @Test
    fun persistsAndRestoresStructuralSnapshotMetadata() {
        val bounds = ScreenBounds(10, 20, 110, 60)
        store.append(
            listOf(
                InspectionElement(
                    text = "OUVRIR",
                    type = "android.widget.Button",
                    clickable = true,
                    nodeId = "node-2",
                    parentId = "node-1",
                    boundsInScreen = bounds,
                    boundsInParent = ScreenBounds(2, 4, 102, 44),
                    source = InspectionSource.ACCESSIBILITY,
                    captureMode = CaptureMode.USER_TRIGGERED_SCAN,
                    sectionId = "section-1",
                ),
            ),
        )

        val restored =
            store
                .load()
                .single()
                .elements
                .single()
        assertEquals("node-2", restored.nodeId)
        assertEquals("node-1", restored.parentId)
        assertEquals(bounds, restored.boundsInScreen)
        assertEquals(ScreenBounds(2, 4, 102, 44), restored.boundsInParent)
        assertEquals(InspectionSource.ACCESSIBILITY, restored.source)
        assertEquals(CaptureMode.USER_TRIGGERED_SCAN, restored.captureMode)
        assertEquals("section-1", restored.sectionId)
    }

    @Test
    fun finalPersistenceGateRedactsIdentityAndBalanceFromAllContextFields() {
        store.append(
            listOf(
                InspectionElement(
                    text = "Example_User",
                    type = "android.widget.TextView",
                    clickable = false,
                    sectionTitle = "Wallet balance",
                    sectionDescription = "987,654",
                ),
            ),
        )

        val saved =
            store
                .load()
                .single()
                .elements
                .single()
        assertEquals("[REDACTED]", saved.text)
        assertEquals("Wallet balance", saved.sectionTitle)
        assertEquals("[REDACTED]", saved.sectionDescription)
        assertTrue(saved.redacted)
        val rawHistory =
            RuntimeEnvironment
                .getApplication()
                .getSharedPreferences(InspectionStore.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
                .getString("history", "[]")
                .orEmpty()
        assertFalse(rawHistory.contains("Example_User"))
        assertFalse(rawHistory.contains("987,654"))
    }

    @Test
    fun sanitizesLegacyHistoryBeforeReturningOrKeepingItOnDisk() {
        val preferences =
            RuntimeEnvironment.getApplication().getSharedPreferences(
                InspectionStore.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE,
            )
        preferences
            .edit()
            .putString(
                "history",
                """
                [
                    {
                        "timestamp": 1,
                        "elements": [
                            {
                                "text": "Example_User",
                                "type": "TextView",
                                "clickable": false,
                                "sectionTitle": "Wallet balance",
                                "sectionDescription": "987,654"
                            }
                        ]
                    }
                ]
                """.trimIndent(),
            ).commit()

        val safe =
            store
                .load()
                .single()
                .elements
                .single()
        val rawHistory =
            preferences
                .getString("history", "[]")
                .orEmpty()

        assertEquals("[REDACTED]", safe.text)
        assertEquals("[REDACTED]", safe.sectionDescription)
        assertFalse(rawHistory.contains("Example_User"))
        assertFalse(rawHistory.contains("987,654"))
    }

    @Test
    fun storesStatusLocally() {
        store.setStatus("Ready")
        assertEquals("Ready", store.status())
    }
}
