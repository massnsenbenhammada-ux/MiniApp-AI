package com.massnsenbenhammada.minappai

internal enum class StructuralTraceStage {
    SNAPSHOT,
    REDACTION,
    WEBVIEW,
    COLLECT,
    EXTRACT,
    INSPECTION_LOG,
    CORRELATION,
}

internal enum class StructuralTraceOutcome {
    OBSERVED,
    KEPT,
    TRAVERSED_ONLY_NO_ELEMENT,
    DROPPED,
    STOPPED,
    MATCHED,
    UNMATCHED,
}

internal enum class StructuralTraceReason {
    OUT_OF_WEBVIEW_SCOPE,
    ANCESTOR_STOPPED,
    LIMIT_REACHED,
    SENSITIVE_EXCLUDED,
    NO_ACTIVE_WINDOW,
    TELEGRAM_REQUIRED,
    WEBVIEW_NOT_FOUND,
    EXTRACTION_FAILED,
    UNKNOWN,
}

internal enum class StructuralTraceTruncationReason {
    NODE_LIMIT,
    JSON_SIZE_LIMIT,
    DURATION_LIMIT,
    STORAGE_LIMIT,
    SERIALIZATION_LIMIT,
}

internal enum class StructuralTraceStatus {
    COMPLETE,
    TRUNCATED,
}

/**
 * The recorder reserves space for the bounded snapshot envelope when enforcing maxBytesPerScan.
 * maxScans and maxTotalBytes are shared policy limits reserved for the P1-D store.
 */
internal data class StructuralTraceBudget(
    val maxNodes: Int = DEFAULT_MAX_NODES,
    val maxBytesPerScan: Int = DEFAULT_MAX_BYTES_PER_SCAN,
    val maxDurationMs: Long = DEFAULT_MAX_DURATION_MS,
    val maxScans: Int = DEFAULT_MAX_SCANS,
    val maxTotalBytes: Int = DEFAULT_MAX_TOTAL_BYTES,
) {
    init {
        require(maxNodes > 0)
        require(maxBytesPerScan >= MAX_SNAPSHOT_ENVELOPE_BYTES + EMPTY_JSON_ARRAY_BYTES)
        require(maxDurationMs > 0)
        require(maxDurationMs <= Long.MAX_VALUE / NANOS_PER_MILLISECOND)
        require(maxScans > 0)
        require(maxTotalBytes > 0)
    }

    companion object {
        const val DEFAULT_MAX_NODES = 120
        const val DEFAULT_MAX_BYTES_PER_SCAN = 64 * 1024
        const val DEFAULT_MAX_DURATION_MS = 2_000L
        const val DEFAULT_MAX_SCANS = 10
        const val DEFAULT_MAX_TOTAL_BYTES = 256 * 1024
        const val NANOS_PER_MILLISECOND = 1_000_000L
        const val EMPTY_JSON_ARRAY_BYTES = 2
        const val MAX_SNAPSHOT_ENVELOPE_BYTES = 512
    }
}

/**
 * A metadata-only event. UI text, content descriptions, account data, and balances are
 * intentionally absent from this model.
 */
internal data class StructuralTraceEvent(
    val stage: StructuralTraceStage,
    val outcome: StructuralTraceOutcome,
    val nodeId: String? = null,
    val parentId: String? = null,
    val reason: StructuralTraceReason? = null,
) {
    /**
     * Returns the exact UTF-8 JSON size, or null as soon as [maxBytes] is exceeded.
     * Counts escaped JSON directly without building an intermediate JSON string.
     */
    internal fun serializedSizeBytes(maxBytes: Int = Int.MAX_VALUE): Int? {
        require(maxBytes >= 0)

        val counter = BoundedJsonSizeCounter(maxBytes)
        val withinLimit =
            counter.addAscii("{\"stage\":") &&
                counter.addJsonString(stage.name) &&
                counter.addAscii(",\"outcome\":") &&
                counter.addJsonString(outcome.name) &&
                counter.addAscii(",\"nodeId\":") &&
                counter.addNullableJsonString(nodeId) &&
                counter.addAscii(",\"parentId\":") &&
                counter.addNullableJsonString(parentId) &&
                counter.addAscii(",\"reason\":") &&
                counter.addNullableJsonString(reason?.name) &&
                counter.addAscii("}")

        return if (withinLimit) counter.size else null
    }
}

internal data class StructuralTraceTruncation(
    val reason: StructuralTraceTruncationReason,
    val stage: StructuralTraceStage,
    val knownNodeCount: Int,
    val unknownNodeCount: Int? = null,
)

internal data class StructuralTraceSnapshot(
    val scanId: String,
    val startedAtEpochMs: Long,
    val events: List<StructuralTraceEvent>,
    val status: StructuralTraceStatus,
    val truncation: StructuralTraceTruncation?,
    val knownNodeCount: Int,
    val unknownNodeCount: Int?,
    /** UTF-8 size of the events JSON array, including brackets and separators. */
    val serializedBytes: Int,
    val observerFailureCount: Int,
)

internal fun interface StructuralTraceObserver {
    fun onEvent(event: StructuralTraceEvent)
}

private const val JSON_CONTROL_CHARACTER_LIMIT = 0x20
private const val JSON_UTF8_ONE_BYTE_MAX = 0x7F
private const val JSON_UTF8_TWO_BYTE_MAX = 0x7FF

private class BoundedJsonSizeCounter(
    private val maxBytes: Int,
) {
    var size: Int = 0
        private set

    fun addAscii(value: String): Boolean = add(value.length)

    fun addNullableJsonString(value: String?): Boolean =
        if (value == null) {
            addAscii("null")
        } else {
            addJsonString(value)
        }

    fun addJsonString(value: String): Boolean {
        var withinLimit = add(2)
        var index = 0
        while (index < value.length && withinLimit) {
            val character = value[index]
            val byteCount =
                when (character) {
                    '"', '\\', '\b', '\u000C', '\n', '\r', '\t' -> 2
                    else -> {
                        when {
                            character.code < JSON_CONTROL_CHARACTER_LIMIT -> 6
                            Character.isHighSurrogate(character) &&
                                index + 1 < value.length &&
                                Character.isLowSurrogate(value[index + 1]) -> {
                                index += 1
                                4
                            }
                            Character.isSurrogate(character) -> 1
                            character.code <= JSON_UTF8_ONE_BYTE_MAX -> 1
                            character.code <= JSON_UTF8_TWO_BYTE_MAX -> 2
                            else -> 3
                        }
                    }
                }
            withinLimit = add(byteCount)
            index += 1
        }
        return withinLimit
    }

    private fun add(byteCount: Int): Boolean =
        if (byteCount > maxBytes - size) {
            false
        } else {
            size += byteCount
            true
        }
}
