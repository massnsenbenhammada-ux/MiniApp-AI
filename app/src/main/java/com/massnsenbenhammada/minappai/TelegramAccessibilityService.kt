package com.massnsenbenhammada.minappai

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class TelegramAccessibilityService : AccessibilityService() {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        activeService = this
        InspectionNotification.show(this)
        InspectionStore(this).setStatus("الخدمة مفعّلة. افتح Telegram Mini App ثم استخدم زر الإشعار.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events are intentionally not read or retained. Scans are user-triggered only.
        if (event?.packageName?.toString() != TelegramInspectionPolicy.TELEGRAM_PACKAGE) return
    }

    override fun onInterrupt() {
        InspectionStore(this).setStatus("تمت مقاطعة خدمة القراءة.")
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        activeService = null
        InspectionNotification.cancel(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (activeService === this) activeService = null
        super.onDestroy()
    }

    private fun scanActiveTelegramWindow() {
        val root = rootInActiveWindow
        if (root == null) {
            InspectionStore(this).setStatus(NO_ACTIVE_WINDOW_STATUS)
        } else {
            try {
                inspectRoot(root)
            } finally {
                recycleNode(root)
            }
        }
    }

    private fun inspectRoot(root: AccessibilityNodeInfo) {
        val packageName = root.packageName?.toString()
        if (packageName != TelegramInspectionPolicy.TELEGRAM_PACKAGE) {
            InspectionStore(this).setStatus(TELEGRAM_REQUIRED_STATUS)
        } else {
            val webView = findWebView(root, 0, intArrayOf(0))
            if (webView == null) {
                InspectionStore(this).setStatus(MINI_APP_REQUIRED_STATUS)
            } else {
                try {
                    inspectWebView(packageName, webView)
                } finally {
                    recycleNode(webView)
                }
            }
        }
    }

    private fun inspectWebView(
        packageName: String,
        webView: AccessibilityNodeInfo,
    ) {
        val nodeSnapshot = snapshot(webView, 0, intArrayOf(0))
        val elements = TelegramInspectionPolicy.extract(packageName, nodeSnapshot)
        if (elements == null) {
            InspectionStore(this).setStatus("لم يتم الفحص: تعذر التحقق من نافذة Mini App.")
        } else {
            InspectionStore(this).append(elements)
            InspectionStore(this).setStatus("اكتمل الفحص: " + elements.size + " عنصر.")
        }
    }

    private fun findWebView(
        node: AccessibilityNodeInfo,
        depth: Int,
        visited: IntArray,
    ): AccessibilityNodeInfo? {
        var match: AccessibilityNodeInfo? = null
        if (depth <= TelegramInspectionPolicy.MAX_DEPTH &&
            visited[0] < TelegramInspectionPolicy.MAX_SEARCH_NODES
        ) {
            visited[0] += 1
            if (node.className?.toString()?.contains("webview", ignoreCase = true) == true) {
                match = AccessibilityNodeInfo.obtain(node)
            } else {
                var index = 0
                while (index < node.childCount &&
                    match == null &&
                    visited[0] < TelegramInspectionPolicy.MAX_SEARCH_NODES
                ) {
                    val child = node.getChild(index)
                    if (child != null) {
                        match =
                            try {
                                findWebView(child, depth + 1, visited)
                            } finally {
                                recycleNode(child)
                            }
                    }
                    index += 1
                }
            }
        }
        return match
    }

    private fun snapshot(
        node: AccessibilityNodeInfo,
        depth: Int,
        visited: IntArray,
    ): AccessibilityNodeSnapshot? {
        if (depth > TelegramInspectionPolicy.MAX_DEPTH ||
            visited[0] >= TelegramInspectionPolicy.MAX_NODES
        ) {
            return null
        }
        visited[0] += 1

        val metadata = readNodeMetadata(node)
        val children =
            if (metadata.sensitive) {
                emptyList()
            } else {
                snapshotChildren(node, depth, visited)
            }
        return AccessibilityNodeSnapshot(
            className = metadata.className,
            text = metadata.text,
            contentDescription = metadata.contentDescription,
            viewIdResourceName = metadata.viewIdResourceName,
            editable = metadata.editable,
            password = metadata.password,
            clickable = metadata.clickable,
            sensitive = metadata.sensitive,
            children = children,
        )
    }

    private fun readNodeMetadata(node: AccessibilityNodeInfo): NodeMetadata {
        val className = node.className?.toString().orEmpty()
        val editable = node.isEditable
        val password = node.isPassword
        val viewId = node.viewIdResourceName
        val candidateText = if (!editable && !password) node.text?.toString() else null
        val candidateDescription =
            if (!editable && !password) node.contentDescription?.toString() else null
        val sensitive =
            TelegramInspectionPolicy.isSensitiveMetadata(
                editable,
                password,
                className,
                viewId,
                candidateText,
                candidateDescription,
            )
        return NodeMetadata(
            className = className,
            text = if (sensitive) null else candidateText,
            contentDescription = if (sensitive) null else candidateDescription,
            viewIdResourceName = viewId,
            editable = editable,
            password = password,
            clickable = node.isClickable,
            sensitive = sensitive,
        )
    }

    private fun snapshotChildren(
        node: AccessibilityNodeInfo,
        depth: Int,
        visited: IntArray,
    ): List<AccessibilityNodeSnapshot> {
        val children = mutableListOf<AccessibilityNodeSnapshot>()
        if (depth < TelegramInspectionPolicy.MAX_DEPTH) {
            var index = 0
            while (index < node.childCount && visited[0] < TelegramInspectionPolicy.MAX_NODES) {
                val child = node.getChild(index)
                if (child != null) {
                    try {
                        snapshot(child, depth + 1, visited)?.let(children::add)
                    } finally {
                        recycleNode(child)
                    }
                }
                index += 1
            }
        }
        return children
    }

    @Suppress("DEPRECATION")
    private fun recycleNode(node: AccessibilityNodeInfo) {
        node.recycle()
    }

    private data class NodeMetadata(
        val className: String,
        val text: String?,
        val contentDescription: String?,
        val viewIdResourceName: String?,
        val editable: Boolean,
        val password: Boolean,
        val clickable: Boolean,
        val sensitive: Boolean,
    )

    companion object {
        private const val SCAN_REQUEST_DELAY_MILLIS = 450L
        private const val NO_ACTIVE_WINDOW_STATUS = "لم يتم الفحص: لا توجد نافذة نشطة قابلة للقراءة."
        private const val TELEGRAM_REQUIRED_STATUS = "لم يتم الفحص: يجب أن تكون داخل Telegram."
        private const val MINI_APP_REQUIRED_STATUS =
            "لم يتم الفحص: لم تظهر شجرة Mini App من نوع WebView في Telegram."

        @Volatile
        private var activeService: TelegramAccessibilityService? = null

        fun requestScan(): Boolean {
            val service = activeService ?: return false
            service.mainHandler.postDelayed(
                { if (activeService === service) service.scanActiveTelegramWindow() },
                SCAN_REQUEST_DELAY_MILLIS,
            )
            return true
        }
    }
}
