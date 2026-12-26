package com.massnsenbenhammada.minappai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StructuralTraceRecorderTest {
    @Test
    fun defaultBudgetMatchesApprovedLimits() {
        val budget = StructuralTraceBudget()

        assertEquals(120, budget.maxNodes)
        assertEquals(64 * 1024, budget.maxBytesPerScan)
        assertEquals(2_000L, budget.maxDurationMs)
        assertEquals(10, budget.maxScans)
        assertEquals(256 * 1024, budget.maxTotalBytes)
    }

    @Test
    fun scanIdsKeepIdenticalNodeIdsIsolated() {
        val first = recorder("scan-a")
        val second = recorder("scan-b")
        val event = event(nodeId = "node-0")

        assertTrue(first.record(event))
        assertTrue(second.record(event))

        assertEquals("scan-a", first.snapshot().scanId)
        assertEquals("scan-b", second.snapshot().scanId)
        assertEquals(1, first.snapshot().knownNodeCount)
        assertEquals(1, second.snapshot().knownNodeCount)
    }

    @Test
    fun nodeLimitCountsDistinctNodeIdsAndReportsTheFirstUnrecordedKnownNode() {
        val recorder =
            recorder(
                budget =
                    StructuralTraceBudget(
                        maxNodes = 1,
                        maxBytesPerScan = 4_096,
                        maxDurationMs = 2_000,
                    ),
            )

        assertTrue(recorder.record(event(nodeId = "node-0")))
        assertTrue(recorder.record(event(nodeId = "node-0", stage = StructuralTraceStage.COLLECT)))
        assertFalse(recorder.record(event(nodeId = "node-1")))

        val snapshot = recorder.snapshot()
        assertEquals(2, snapshot.events.size)
        assertEquals(2, snapshot.knownNodeCount)
        assertEquals(StructuralTraceStatus.TRUNCATED, snapshot.status)
        assertEquals(StructuralTraceTruncationReason.NODE_LIMIT, snapshot.truncation?.reason)
        assertNull(snapshot.unknownNodeCount)
    }

    @Test
    fun byteLimitTruncatesWithoutAppendingTheOversizedEvent() {
        val budget =
            StructuralTraceBudget(
                maxNodes = 10,
                maxBytesPerScan = 1_000,
                maxDurationMs = 2_000,
            )
        val recorder = recorder(budget = budget)

        assertTrue(recorder.record(event(nodeId = "node-0")))
        assertFalse(recorder.record(event(nodeId = "node-" + "x".repeat(1_000))))

        val snapshot = recorder.snapshot()
        assertEquals(1, snapshot.events.size)
        assertEquals(StructuralTraceTruncationReason.JSON_SIZE_LIMIT, snapshot.truncation?.reason)
        assertEquals(2, snapshot.knownNodeCount)
        assertTrue(
            snapshot.serializedBytes <=
                budget.maxBytesPerScan - StructuralTraceBudget.MAX_SNAPSHOT_ENVELOPE_BYTES,
        )
    }

    @Test
    fun durationLimitStopsRecordingOnly() {
        var nowNanos = 0L
        val recorder =
            StructuralTraceRecorder(
                scanId = "scan-duration",
                startedAtEpochMs = 1L,
                budget = StructuralTraceBudget(maxDurationMs = 2L),
                nanoTime = { nowNanos },
            )

        assertTrue(recorder.record(event(nodeId = "node-0")))
        nowNanos = 2_000_000L
        assertFalse(recorder.record(event(nodeId = "node-1")))

        val snapshot = recorder.snapshot()
        assertEquals(1, snapshot.events.size)
        assertEquals(StructuralTraceTruncationReason.DURATION_LIMIT, snapshot.truncation?.reason)
        assertEquals(2, snapshot.knownNodeCount)
    }

    @Test
    fun durationLimitDoesNotCountBlankNodeIds() {
        listOf("", "   ").forEach { blankNodeId ->
            var nowNanos = 0L
            val recorder =
                StructuralTraceRecorder(
                    scanId = "scan-blank-duration",
                    startedAtEpochMs = 1L,
                    budget = StructuralTraceBudget(maxDurationMs = 2L),
                    nanoTime = { nowNanos },
                )

            nowNanos = 2_000_000L
            assertFalse(recorder.record(event(nodeId = blankNodeId)))

            val snapshot = recorder.snapshot()
            assertEquals(0, snapshot.knownNodeCount)
            assertEquals(StructuralTraceStatus.TRUNCATED, snapshot.status)
            assertEquals(
                StructuralTraceTruncationReason.DURATION_LIMIT,
                snapshot.truncation?.reason,
            )
        }
    }

    @Test
    fun observerExceptionIsContainedAndCounted() {
        val recorder = recorder()
        val observer =
            StructuralTraceObserver {
                throw IllegalStateException("observer failure")
            }

        recorder.notifyObserverSafely(observer, event(nodeId = "node-0"))

        assertTrue(recorder.record(event(nodeId = "node-0")))
        assertEquals(1, recorder.snapshot().observerFailureCount)
        assertEquals(1, recorder.snapshot().events.size)
    }

    @Test
    fun observerSuccessDoesNotAlterRecordedTrace() {
        val recorder = recorder()
        var observedCount = 0
        val observer = StructuralTraceObserver { observedCount += 1 }

        recorder.notifyObserverSafely(observer, event(nodeId = "node-0"))

        assertEquals(1, observedCount)
        assertEquals(0, recorder.snapshot().observerFailureCount)
        assertTrue(recorder.snapshot().events.isEmpty())
    }

    @Test
    fun eventsWithoutNodeIdentityDoNotInventNodeCounts() {
        val recorder = recorder()
        val event =
            StructuralTraceEvent(
                stage = StructuralTraceStage.SNAPSHOT,
                outcome = StructuralTraceOutcome.OBSERVED,
            )

        assertTrue(recorder.record(event))
        assertEquals(0, recorder.snapshot().knownNodeCount)
        assertNull(recorder.snapshot().unknownNodeCount)
    }

    @Test
    fun recorderRemainsStoppedAfterItsFirstTruncation() {
        val recorder =
            recorder(
                budget =
                    StructuralTraceBudget(
                        maxNodes = 1,
                        maxBytesPerScan = 4_096,
                    ),
            )

        assertTrue(recorder.record(event(nodeId = "node-0")))
        assertFalse(recorder.record(event(nodeId = "node-1")))
        val truncatedSnapshot = recorder.snapshot()

        assertFalse(recorder.record(event(nodeId = "node-2")))
        assertEquals(truncatedSnapshot, recorder.snapshot())
    }

    @Test
    fun absentObserverIsANoOp() {
        val recorder = recorder()

        recorder.notifyObserverSafely(null, event(nodeId = "node-0"))

        assertEquals(0, recorder.snapshot().observerFailureCount)
        assertTrue(recorder.snapshot().events.isEmpty())
    }

    @Test
    fun eventSizeUsesUtf8AndEscapedJsonBytes() {
        val event =
            StructuralTraceEvent(
                stage = StructuralTraceStage.SNAPSHOT,
                outcome = StructuralTraceOutcome.OBSERVED,
                nodeId = """a"b\c""" + '\n',
                parentId = "é",
                reason = StructuralTraceReason.UNKNOWN,
            )
        val expectedJson =
            """{"stage":"SNAPSHOT","outcome":"OBSERVED","nodeId":"a\"b\\c\n","parentId":"é","reason":"UNKNOWN"}"""

        val expectedBytes = expectedJson.toByteArray(Charsets.UTF_8).size

        assertEquals(expectedBytes, event.serializedSizeBytes(maxBytes = expectedBytes))
    }

    @Test
    fun durationLimitTakesPriorityWhenNodeLimitIsAlsoExceeded() {
        var nowNanos = 0L
        val recorder =
            StructuralTraceRecorder(
                scanId = "scan-priority",
                startedAtEpochMs = 1L,
                budget =
                    StructuralTraceBudget(
                        maxNodes = 1,
                        maxBytesPerScan = 4_096,
                        maxDurationMs = 2L,
                    ),
                nanoTime = { nowNanos },
            )

        assertTrue(recorder.record(event(nodeId = "node-0")))
        nowNanos = 2_000_000L
        assertFalse(recorder.record(event(nodeId = "node-1")))

        assertEquals(
            StructuralTraceTruncationReason.DURATION_LIMIT,
            recorder.snapshot().truncation?.reason,
        )
        assertEquals(2, recorder.snapshot().knownNodeCount)
    }

    @Test
    fun oversizedIdentityIsRejectedWithinTheSuppliedByteLimit() {
        val event = event(nodeId = "x".repeat(1_000_000))

        assertNull(event.serializedSizeBytes(maxBytes = 1_000))
    }

    @Test
    fun boundedJsonSizeMatchesUtf8ForUnicodeAndEscapes() {
        val event =
            StructuralTraceEvent(
                stage = StructuralTraceStage.SNAPSHOT,
                outcome = StructuralTraceOutcome.OBSERVED,
                nodeId = "é😀\n\\" + '\u0001',
                parentId = "العربية",
                reason = StructuralTraceReason.UNKNOWN,
            )
        val expectedJson =
            """{"stage":"SNAPSHOT","outcome":"OBSERVED","nodeId":"é😀\n\\\u0001","parentId":"العربية","reason":"UNKNOWN"}"""
        val expectedBytes = expectedJson.toByteArray(Charsets.UTF_8).size

        assertEquals(expectedBytes, event.serializedSizeBytes(maxBytes = expectedBytes))
        assertNull(event.serializedSizeBytes(maxBytes = expectedBytes - 1))
    }

    @Test
    fun invalidBudgetsAreRejected() {
        assertIllegalArgument { StructuralTraceBudget(maxNodes = 0) }
        assertIllegalArgument { StructuralTraceBudget(maxBytesPerScan = 513) }
        assertIllegalArgument { StructuralTraceRecorder("bad scan id", 1L) }
        assertIllegalArgument { StructuralTraceBudget(maxDurationMs = 0L) }
        assertIllegalArgument { StructuralTraceBudget(maxDurationMs = Long.MAX_VALUE) }
        assertIllegalArgument { StructuralTraceBudget(maxScans = 0) }
        assertIllegalArgument { StructuralTraceBudget(maxTotalBytes = 0) }
    }

    private fun recorder(
        scanId: String = "scan-test",
        budget: StructuralTraceBudget = StructuralTraceBudget(),
    ) = StructuralTraceRecorder(
        scanId = scanId,
        startedAtEpochMs = 1L,
        budget = budget,
    )

    private fun event(
        nodeId: String,
        stage: StructuralTraceStage = StructuralTraceStage.SNAPSHOT,
    ) = StructuralTraceEvent(
        stage = stage,
        outcome = StructuralTraceOutcome.OBSERVED,
        nodeId = nodeId,
    )

    private fun assertIllegalArgument(block: () -> Unit) {
        val exception = runCatching(block).exceptionOrNull()
        assertTrue(exception is IllegalArgumentException)
    }
}
