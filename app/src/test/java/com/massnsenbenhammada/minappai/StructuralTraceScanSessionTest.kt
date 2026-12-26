package com.massnsenbenhammada.minappai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StructuralTraceScanSessionTest {
    @Test
    fun recordsOnlyBoundedEnumMetadataForOneScan() {
        val session =
            StructuralTraceScanSession.createOrNull(startedAtEpochMs = 123L)
                ?: error("Trace session unavailable")

        session.record(StructuralTraceStage.WEBVIEW, StructuralTraceOutcome.MATCHED)
        session.record(
            StructuralTraceStage.EXTRACT,
            StructuralTraceOutcome.UNMATCHED,
            StructuralTraceReason.WEBVIEW_NOT_FOUND,
        )

        val snapshot = session.snapshot()

        assertEquals(2, snapshot?.events?.size)
        assertEquals(StructuralTraceStatus.COMPLETE, snapshot?.status)
        assertEquals(StructuralTraceStage.WEBVIEW, snapshot?.events?.first()?.stage)
        assertEquals(StructuralTraceOutcome.MATCHED, snapshot?.events?.first()?.outcome)
        assertEquals(StructuralTraceReason.WEBVIEW_NOT_FOUND, snapshot?.events?.last()?.reason)
        assertTrue(snapshot?.events?.all { it.nodeId == null && it.parentId == null } == true)
        assertFalse(snapshot.toString().contains("contentDescription"))
    }

    @Test
    fun rejectionReasonsRemainDistinctAndContainNoUiContent() {
        val session =
            StructuralTraceScanSession.createOrNull(startedAtEpochMs = 456L)
                ?: error("Trace session unavailable")

        session.record(
            StructuralTraceStage.WEBVIEW,
            StructuralTraceOutcome.UNMATCHED,
            StructuralTraceReason.TELEGRAM_REQUIRED,
        )
        session.record(
            StructuralTraceStage.WEBVIEW,
            StructuralTraceOutcome.UNMATCHED,
            StructuralTraceReason.WEBVIEW_NOT_FOUND,
        )
        session.record(
            StructuralTraceStage.SNAPSHOT,
            StructuralTraceOutcome.STOPPED,
            StructuralTraceReason.NO_ACTIVE_WINDOW,
        )

        val snapshot = session.snapshot() ?: error("Expected an in-memory trace snapshot")

        assertEquals(
            listOf(
                StructuralTraceReason.TELEGRAM_REQUIRED,
                StructuralTraceReason.WEBVIEW_NOT_FOUND,
                StructuralTraceReason.NO_ACTIVE_WINDOW,
            ),
            snapshot.events.mapNotNull(StructuralTraceEvent::reason),
        )
        assertFalse(snapshot.toString().contains("Telegram Mini App"))
        assertFalse(snapshot.toString().contains("contentDescription"))
    }

    @Test
    fun eachSessionHasAnIndependentRecorderAndSnapshot() {
        val first =
            StructuralTraceScanSession.createOrNull(startedAtEpochMs = 789L)
                ?: error("Trace session unavailable")
        val second =
            StructuralTraceScanSession.createOrNull(startedAtEpochMs = 789L)
                ?: error("Trace session unavailable")

        first.record(StructuralTraceStage.SNAPSHOT, StructuralTraceOutcome.OBSERVED)

        val firstSnapshot = first.snapshot()
        val secondSnapshot = second.snapshot()

        assertNotEquals(firstSnapshot?.scanId, secondSnapshot?.scanId)
        assertEquals(1, firstSnapshot?.events?.size)
        assertTrue(secondSnapshot?.events?.isEmpty() == true)
        assertNull(secondSnapshot?.truncation)
    }
}
