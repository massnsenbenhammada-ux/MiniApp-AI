package com.massnsenbenhammada.minappai

import java.util.concurrent.atomic.AtomicLong

/**
 * Owns one in-memory structural trace for a single user-triggered scan.
 *
 * Only enum metadata is accepted here; UI text, content descriptions, and Android nodes
 * cannot be passed through this API.
 */
internal class StructuralTraceScanSession(
    private val recorder: StructuralTraceRecorder,
) {
    fun record(
        stage: StructuralTraceStage,
        outcome: StructuralTraceOutcome,
        reason: StructuralTraceReason? = null,
    ) {
        try {
            recorder.record(
                StructuralTraceEvent(
                    stage = stage,
                    outcome = outcome,
                    reason = reason,
                ),
            )
        } catch (_: Exception) {
            // Diagnostic recording must never change the functional scan result.
        }
    }

    fun snapshot(): StructuralTraceSnapshot? =
        try {
            recorder.snapshot()
        } catch (_: Exception) {
            null
        }

    companion object {
        private val scanSequence = AtomicLong()

        fun create(startedAtEpochMs: Long = System.currentTimeMillis()): StructuralTraceScanSession {
            val scanId = "scan-$startedAtEpochMs-${scanSequence.incrementAndGet()}"
            return StructuralTraceScanSession(
                StructuralTraceRecorder(
                    scanId = scanId,
                    startedAtEpochMs = startedAtEpochMs,
                ),
            )
        }
    }
}
