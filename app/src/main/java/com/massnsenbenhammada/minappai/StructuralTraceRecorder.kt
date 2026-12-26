package com.massnsenbenhammada.minappai

internal class StructuralTraceRecorder(
    private val scanId: String,
    private val startedAtEpochMs: Long,
    private val budget: StructuralTraceBudget = StructuralTraceBudget(),
    private val nanoTime: () -> Long = System::nanoTime,
) {
    private val startedAtNanos = nanoTime()
    private val events = mutableListOf<StructuralTraceEvent>()
    private val observedNodeIds = linkedSetOf<String>()

    private var serializedBytes = StructuralTraceBudget.EMPTY_JSON_ARRAY_BYTES
    private var truncation: StructuralTraceTruncation? = null
    private var observerFailureCount = 0

    init {
        require(scanId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
    }

    @Synchronized
    fun record(event: StructuralTraceEvent): Boolean {
        if (truncation != null) return false

        return recordWithinLimits(event)
    }

    private fun recordWithinLimits(event: StructuralTraceEvent): Boolean =
        !truncateIfDurationLimit(event) && recordWithinNodeAndByteLimits(event)

    private fun recordWithinNodeAndByteLimits(event: StructuralTraceEvent): Boolean {
        val newNodeId =
            event.nodeId?.takeIf(String::isNotBlank)?.takeIf { it !in observedNodeIds }

        return !truncateIfNodeLimit(event, newNodeId) &&
            recordWithinJsonSizeLimit(event, newNodeId)
    }

    private fun truncateIfDurationLimit(event: StructuralTraceEvent): Boolean {
        val elapsedNanos = (nanoTime() - startedAtNanos).coerceAtLeast(0L)
        if (
            elapsedNanos <
            budget.maxDurationMs * StructuralTraceBudget.NANOS_PER_MILLISECOND
        ) {
            return false
        }

        truncate(
            reason = StructuralTraceTruncationReason.DURATION_LIMIT,
            stage = event.stage,
            additionalKnownNode = event.nodeId?.takeIf(String::isNotBlank),
        )
        return true
    }

    private fun truncateIfNodeLimit(
        event: StructuralTraceEvent,
        newNodeId: String?,
    ): Boolean {
        if (newNodeId == null || observedNodeIds.size < budget.maxNodes) return false

        truncate(
            reason = StructuralTraceTruncationReason.NODE_LIMIT,
            stage = event.stage,
            additionalKnownNode = newNodeId,
        )
        return true
    }

    private fun recordWithinJsonSizeLimit(
        event: StructuralTraceEvent,
        newNodeId: String?,
    ): Boolean {
        val separatorBytes = if (events.isEmpty()) 0 else 1
        val remainingBytes =
            budget.maxBytesPerScan -
                StructuralTraceBudget.MAX_SNAPSHOT_ENVELOPE_BYTES -
                serializedBytes -
                separatorBytes
        val eventBytes = event.serializedSizeBytes(remainingBytes)
        if (eventBytes == null) {
            truncate(
                reason = StructuralTraceTruncationReason.JSON_SIZE_LIMIT,
                stage = event.stage,
                additionalKnownNode = newNodeId,
            )
            return false
        }

        events += event
        if (newNodeId != null) observedNodeIds += newNodeId
        serializedBytes += eventBytes + separatorBytes
        return true
    }

    /**
     * Diagnostic observers must never be allowed to break the functional caller.
     * Catch ordinary exceptions only; VM-fatal errors are deliberately not swallowed.
     */
    fun notifyObserverSafely(
        observer: StructuralTraceObserver?,
        event: StructuralTraceEvent,
    ) {
        if (observer == null) return

        try {
            observer.onEvent(event)
        } catch (_: Exception) {
            synchronized(this) {
                observerFailureCount += 1
            }
        }
    }

    @Synchronized
    fun snapshot(): StructuralTraceSnapshot {
        val currentTruncation = truncation
        return StructuralTraceSnapshot(
            scanId = scanId,
            startedAtEpochMs = startedAtEpochMs,
            events = events.toList(),
            status =
                if (currentTruncation == null) {
                    StructuralTraceStatus.COMPLETE
                } else {
                    StructuralTraceStatus.TRUNCATED
                },
            truncation = currentTruncation,
            knownNodeCount = currentTruncation?.knownNodeCount ?: observedNodeIds.size,
            unknownNodeCount = currentTruncation?.unknownNodeCount,
            serializedBytes = serializedBytes,
            observerFailureCount = observerFailureCount,
        )
    }

    private fun truncate(
        reason: StructuralTraceTruncationReason,
        stage: StructuralTraceStage,
        additionalKnownNode: String?,
    ) {
        val additionalNodeCount =
            if (
                additionalKnownNode != null && additionalKnownNode !in observedNodeIds
            ) {
                1
            } else {
                0
            }
        truncation =
            StructuralTraceTruncation(
                reason = reason,
                stage = stage,
                knownNodeCount = observedNodeIds.size + additionalNodeCount,
                unknownNodeCount = null,
            )
    }
}
