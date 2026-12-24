package com.massnsenbenhammada.minappai

import java.util.Locale

object TelegramInspectionPolicy {
    const val TELEGRAM_PACKAGE = "org.telegram.messenger"
    const val MAX_DEPTH = 12
    const val MAX_NODES = 120
    const val MAX_SEARCH_NODES = 300
    const val MAX_TEXT_LENGTH = 160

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

    fun extract(
        packageName: String?,
        root: AccessibilityNodeSnapshot?,
    ): List<InspectionElement>? {
        if (packageName != TELEGRAM_PACKAGE || root == null) return null

        val webView = findWebView(root, 0, intArrayOf(0)) ?: return null
        val result = mutableListOf<InspectionElement>()
        val visited = intArrayOf(0)
        collect(webView, 0, visited, result)
        return result
    }

    private fun findWebView(
        node: AccessibilityNodeSnapshot,
        depth: Int,
        visited: IntArray,
    ): AccessibilityNodeSnapshot? {
        if (depth > MAX_DEPTH || visited[0] >= MAX_SEARCH_NODES) return null
        visited[0] += 1
        if (node.className.contains("webview", ignoreCase = true)) return node

        for (child in node.children) {
            val match = findWebView(child, depth + 1, visited)
            if (match != null) return match
        }
        return null
    }

    private fun collect(
        node: AccessibilityNodeSnapshot,
        depth: Int,
        visited: IntArray,
        result: MutableList<InspectionElement>,
    ) {
        if (depth > MAX_DEPTH || visited[0] >= MAX_NODES) return
        visited[0] += 1

        if (isSensitiveMetadata(
                node.editable,
                node.password,
                node.className,
                node.viewIdResourceName,
                node.text,
                node.contentDescription,
            ) || node.sensitive
        ) {
            return
        }

        val value = (node.text ?: node.contentDescription).orEmpty().trim()
        if (value.isNotEmpty()) {
            result +=
                InspectionElement(
                    text = value.take(MAX_TEXT_LENGTH),
                    type = node.className.ifBlank { "unknown" },
                    clickable = node.clickable,
                )
        }

        for (child in node.children) {
            if (visited[0] >= MAX_NODES) break
            collect(child, depth + 1, visited, result)
        }
    }

    private fun containsSensitiveMarker(value: String): Boolean {
        val normalized = value.lowercase(Locale.ROOT)
        return sensitiveMarkers.any(normalized::contains)
    }
}
