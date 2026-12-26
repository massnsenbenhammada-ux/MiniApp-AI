package com.massnsenbenhammada.minappai

import java.util.Locale

/**
 * Deterministic privacy boundary shared by early node capture and final persistence.
 * Matching identifiers and financial values are replaced before semantic analysis or storage.
 */
object RedactionGate {
    private const val REDACTED = "[REDACTED]"

    private val emailPattern =
        Regex("""[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}""", RegexOption.IGNORE_CASE)
    private val handlePattern =
        Regex("""(?<![A-Z0-9.])@[A-Z0-9_]{3,}""", RegexOption.IGNORE_CASE)
    private val trailingAtHandlePattern =
        Regex("""\b[A-Z][A-Z0-9_]{2,}@""", RegexOption.IGNORE_CASE)
    private val currencyPattern =
        Regex(
            """(?:[$€£]\s?\d[\d,.]*|\b\d[\d,.]*\s?(?:TON|USDT|USD|EUR|GBP)\b)""",
            RegexOption.IGNORE_CASE,
        )
    private val identityContextMarkers =
        listOf("profile", "account", "username", "user_name", "display_name", "nom", "profil", "اسم المستخدم")

    private val identifierLikeNamePattern =
        Regex("""(?<![\p{L}\p{N}])[\p{L}][\p{L}\p{N}]{1,24}_[\p{L}\p{N}_]{1,24}(?![\p{L}\p{N}])""")
    private val longNumericIdentifierPattern =
        Regex("""(?<![\p{L}\p{N}])\d{6,}(?![\p{L}\p{N}])""")
    private val numericValuePattern =
        Regex(
            """(?<![\p{L}\p{N}])\d{1,3}(?:[ ,\.]\d{3})+(?:[.,]\d{2,})?(?![\p{L}\p{N}])|""" +
                """(?<![\p{L}\p{N}])\d+[.,]\d{2,}(?![\p{L}\p{N}])""",
        )

    data class Result(
        val value: String,
        val redacted: Boolean,
    )

    fun redactText(
        value: String?,
        context: String = "",
    ): Result {
        var redacted = false
        var output = value.orEmpty()
        if (output.isNotBlank()) {
            if (identityContextMarkers.any(context.lowercase(Locale.ROOT)::contains)) {
                output = REDACTED
                redacted = true
            } else {
                fun replace(pattern: Regex) {
                    val next = pattern.replace(output, REDACTED)
                    if (next != output) redacted = true
                    output = next
                }

                replace(emailPattern)
                replace(handlePattern)
                replace(trailingAtHandlePattern)
                replace(currencyPattern)
                replace(identifierLikeNamePattern)
                replace(longNumericIdentifierPattern)
                replace(numericValuePattern)
            }
        }
        return Result(output, redacted)
    }

    fun redactAccessibilityTree(node: AccessibilityNodeSnapshot): AccessibilityNodeSnapshot {
        val hints = listOf(node.className, node.viewIdResourceName.orEmpty()).joinToString(" ")
        val text = redactText(node.text, hints)
        val description = redactText(node.contentDescription, hints)
        val changed = node.redacted || text.redacted || description.redacted
        return node.copy(
            text = text.value.takeIf(String::isNotEmpty),
            contentDescription = description.value.takeIf(String::isNotEmpty),
            redacted = changed,
            children = node.children.map(::redactAccessibilityTree),
        )
    }

    fun redactElement(element: InspectionElement): InspectionElement {
        val context = listOf(element.sectionTitle, element.sectionDescription, element.type).joinToString(" ")
        val text = redactText(element.text, context)
        val title = redactText(element.sectionTitle)
        val description = redactText(element.sectionDescription)
        val changed = element.redacted || text.redacted || title.redacted || description.redacted
        return element.copy(
            text = text.value,
            sectionTitle = title.value,
            sectionDescription = description.value,
            redacted = changed,
        )
    }

    fun redactSnapshot(snapshot: UIStateSnapshot): UIStateSnapshot =
        snapshot.copy(
            nodes = snapshot.nodes.map(::redactElement),
        )
}

data class ScreenBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

enum class InspectionSource {
    ACCESSIBILITY,
    OCR,
    OTHER,
}

enum class CaptureMode {
    USER_TRIGGERED_SCAN,
}

data class UIStateSnapshot(
    val capturedAt: Long,
    val packageName: String,
    val nodes: List<InspectionElement>,
)

enum class ActionRisk {
    SAFE_DISPLAY,
    NAVIGATE,
    CONFIRM_REQUIRED,
}
