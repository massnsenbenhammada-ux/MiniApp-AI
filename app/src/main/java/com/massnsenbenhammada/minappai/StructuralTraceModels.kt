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
    internal fun serializedSizeBytes(): Int = toJson().toByteArray(Charsets.UTF_8).size

    private fun toJson(): String =
        buildString {
            append("{\"stage\":")
            append(stage.name.toJsonString())
            append(",\"outcome\":")
            append(outcome.name.toJsonString())
            append(",\"nodeId\":")
            append(nodeId?.toJsonString() ?: "null")
            append(",\"parentId\":")
            append(parentId?.toJsonString() ?: "null")
            append(",\"reason\":")
            append(reason?.name?.toJsonString() ?: "null")
            append('}')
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
private const val JSON_UNICODE_ESCAPE_RADIX = 16
private const val JSON_UNICODE_ESCAPE_WIDTH = 4

private fun String.toJsonString(): String =
    buildString {
        append('"')
        for (character in this@toJsonString) {
            when (character) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> {
                    if (character.code < JSON_CONTROL_CHARACTER_LIMIT) {
                        append("\\u")
                        append(
                            character.code
                                .toString(JSON_UNICODE_ESCAPE_RADIX)
                                .padStart(JSON_UNICODE_ESCAPE_WIDTH, '0'),
                        )
                    } else {
                        append(character)
                    }
                }
            }
        }
        append('"')
    }
