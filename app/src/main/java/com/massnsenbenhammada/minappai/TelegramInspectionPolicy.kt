package com.massnsenbenhammada.minappai

import java.util.Locale

object TelegramInspectionPolicy {
    const val TELEGRAM_PACKAGE = "org.telegram.messenger"
    const val MAX_DEPTH = 12
    const val MAX_NODES = 120
    const val MAX_SEARCH_NODES = 300
    const val MAX_TEXT_LENGTH = 160
    private const val MAX_CONTEXT_LENGTH = 240

    fun isSensitiveMetadata(
        editable: Boolean,
        password: Boolean,
        className: String,
        viewIdResourceName: String?,
        text: String?,
        contentDescription: String?,
    ): Boolean =
        InspectionSensitivity.isSensitiveMetadata(
            editable,
            password,
            className,
            viewIdResourceName,
            text,
            contentDescription,
        )

    fun extract(
        packageName: String?,
        root: AccessibilityNodeSnapshot?,
    ): List<InspectionElement>? {
        if (packageName == TELEGRAM_PACKAGE && root != null) {
            val safeRoot = RedactionGate.redactAccessibilityTree(root)
            val webView = findWebView(safeRoot, 0, intArrayOf(0))
            if (webView != null) {
                val result = mutableListOf<InspectionElement>()
                val visited = intArrayOf(0)
                collect(webView, 0, visited, result, SemanticContext())
                return result
            }
        }
        return null
    }

    private fun findWebView(
        node: AccessibilityNodeSnapshot,
        depth: Int,
        visited: IntArray,
    ): AccessibilityNodeSnapshot? {
        var match: AccessibilityNodeSnapshot? = null
        if (depth <= MAX_DEPTH && visited[0] < MAX_SEARCH_NODES) {
            visited[0] += 1
            if (node.className.contains("webview", ignoreCase = true)) {
                match = node
            } else {
                var index = 0
                while (
                    index < node.children.size &&
                    match == null &&
                    visited[0] < MAX_SEARCH_NODES
                ) {
                    match = findWebView(node.children[index], depth + 1, visited)
                    index += 1
                }
            }
        }
        return match
    }

    private fun collect(
        node: AccessibilityNodeSnapshot,
        depth: Int,
        visited: IntArray,
        result: MutableList<InspectionElement>,
        context: SemanticContext,
    ) {
        if (depth > MAX_DEPTH || visited[0] >= MAX_NODES) return
        visited[0] += 1
        if (InspectionSensitivity.isSensitiveNode(node)) return

        appendVisibleElement(node, context, result)
        val descendantContext = contextForNode(node, context)
        collectChildren(node.children, depth, visited, result, descendantContext)
    }

    private fun appendVisibleElement(
        node: AccessibilityNodeSnapshot,
        context: SemanticContext,
        result: MutableList<InspectionElement>,
    ) {
        val value = visibleValue(node)
        if (value.isNotEmpty()) {
            result +=
                InspectionElement(
                    text = value.take(MAX_TEXT_LENGTH),
                    type = node.className.ifBlank { "unknown" },
                    clickable = node.clickable,
                    sectionTitle = context.sectionTitle,
                    sectionDescription = context.sectionDescription,
                    nodeId = node.nodeId,
                    parentId = node.parentId,
                    boundsInScreen = node.boundsInScreen,
                    boundsInParent = node.boundsInParent,
                    redacted = node.redacted,
                )
        }
    }

    private fun contextForNode(
        node: AccessibilityNodeSnapshot,
        inherited: SemanticContext,
    ): SemanticContext {
        val value = visibleValue(node)
        return if (value.isNotEmpty() && !node.clickable && !node.redacted) {
            inherited.withLabel(value)
        } else {
            inherited
        }
    }

    private fun collectChildren(
        children: List<AccessibilityNodeSnapshot>,
        depth: Int,
        visited: IntArray,
        result: MutableList<InspectionElement>,
        descendantContext: SemanticContext,
    ) {
        val precedingLabels = mutableListOf<String>()
        for (child in children) {
            if (visited[0] >= MAX_NODES) break
            val childContext = contextForPrecedingLabels(descendantContext, precedingLabels)
            collect(child, depth + 1, visited, result, childContext)
            if (child.clickable) {
                precedingLabels.clear()
            } else if (!child.redacted && !InspectionSensitivity.isSensitiveNode(child)) {
                val childLabel = visibleValue(child)
                if (childLabel.isNotEmpty()) {
                    precedingLabels += childLabel.take(MAX_CONTEXT_LENGTH)
                    while (precedingLabels.size > 2) precedingLabels.removeAt(0)
                }
            }
        }
    }

    private fun visibleValue(node: AccessibilityNodeSnapshot): String {
        val value = node.text ?: node.contentDescription
        return value.orEmpty().trim()
    }

    private fun contextForPrecedingLabels(
        inherited: SemanticContext,
        precedingLabels: List<String>,
    ): SemanticContext {
        if (precedingLabels.isEmpty()) return inherited
        return inherited.copy(
            sectionTitle = precedingLabels.first().take(MAX_CONTEXT_LENGTH),
            sectionDescription = precedingLabels.drop(1).joinToString(" ").take(MAX_CONTEXT_LENGTH),
        )
    }

    private data class SemanticContext(
        val sectionTitle: String = "",
        val sectionDescription: String = "",
    ) {
        fun withLabel(label: String): SemanticContext =
            if (sectionTitle.isBlank()) {
                copy(sectionTitle = label.take(MAX_CONTEXT_LENGTH))
            } else {
                copy(
                    sectionDescription =
                        (listOf(sectionDescription, label).filter(String::isNotBlank).joinToString(" "))
                            .take(MAX_CONTEXT_LENGTH),
                )
            }
    }
}

private object InspectionSensitivity {
    private val sensitiveMarkers =
        listOf(
            "password",
            "passcode",
            "one-time code",
            "verification code",
            "otp",
            "secret",
            "token",
            "private key",
            "seed phrase",
            "recovery phrase",
            "cvv",
            "card number",
            "wallet",
            "كلمة المرور",
            "كلمه المرور",
            "رمز التحقق",
            "رمز التأكيد",
            "الرقم السري",
            "المحفظة",
            "مفتاح خاص",
            "عبارة الاسترداد",
        )

    fun isSensitiveNode(node: AccessibilityNodeSnapshot): Boolean =
        node.sensitive ||
            isSensitiveMetadata(
                node.editable,
                node.password,
                node.className,
                node.viewIdResourceName,
                node.text,
                node.contentDescription,
            )

    fun isSensitiveMetadata(
        editable: Boolean,
        password: Boolean,
        className: String,
        viewIdResourceName: String?,
        text: String?,
        contentDescription: String?,
    ): Boolean {
        if (editable || password || className.contains("edittext", ignoreCase = true)) {
            return true
        }
        return listOfNotNull(viewIdResourceName, text, contentDescription)
            .any(::containsSensitiveMarker)
    }

    private fun containsSensitiveMarker(value: String): Boolean {
        val normalized = value.lowercase(Locale.ROOT)
        return sensitiveMarkers.any(normalized::contains)
    }
}
