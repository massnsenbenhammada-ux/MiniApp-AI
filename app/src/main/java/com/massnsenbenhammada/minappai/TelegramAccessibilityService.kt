package com.massnsenbenhammada.minappai

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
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
            InspectionStore(this).setStatus("لم يتم الفحص: لا توجد نافذة نشطة قابلة للقراءة.")
            return
        }

        try {
            val packageName = root.packageName?.toString()
            if (packageName != TelegramInspectionPolicy.TELEGRAM_PACKAGE) {
                InspectionStore(this).setStatus("لم يتم الفحص: يجب أن تكون داخل Telegram.")
                return
            }

            val webView = findWebView(root, 0, intArrayOf(0))
            if (webView == null) {
                InspectionStore(this).setStatus(
                    "لم يتم الفحص: لم تظهر شجرة Mini App من نوع WebView في Telegram.",
                )
                return
            }

            try {
                val snapshot = snapshot(webView, 0, intArrayOf(0))
                val elements = TelegramInspectionPolicy.extract(packageName, snapshot)
                if (elements == null) {
                    InspectionStore(this).setStatus("لم يتم الفحص: تعذر التحقق من نافذة Mini App.")
                    return
                }
                InspectionStore(this).append(elements)
                InspectionStore(this).setStatus("اكتمل الفحص: " + elements.size + " عنصر.")
            } finally {
                recycleNode(webView)
            }
        } finally {
            recycleNode(root)
        }
    }

    private fun findWebView(
        node: AccessibilityNodeInfo,
        depth: Int,
        visited: IntArray,
    ): AccessibilityNodeInfo? {
        if (depth > TelegramInspectionPolicy.MAX_DEPTH ||
            visited[0] >= TelegramInspectionPolicy.MAX_SEARCH_NODES
        ) {
            return null
        }
        visited[0] += 1
        if (node.className?.toString()?.contains("webview", ignoreCase = true) == true) {
            return AccessibilityNodeInfo.obtain(node)
        }

        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val match =
                try {
                    findWebView(child, depth + 1, visited)
                } finally {
                    recycleNode(child)
                }
            if (match != null) return match
        }
        return null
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

        val children = mutableListOf<AccessibilityNodeSnapshot>()
        if (!sensitive && depth < TelegramInspectionPolicy.MAX_DEPTH) {
            for (index in 0 until node.childCount) {
                if (visited[0] >= TelegramInspectionPolicy.MAX_NODES) break
                val child = node.getChild(index) ?: continue
                try {
                    snapshot(child, depth + 1, visited)?.let(children::add)
                } finally {
                    recycleNode(child)
                }
            }
        }

        return AccessibilityNodeSnapshot(
            className = className,
            text = if (sensitive) null else candidateText,
            contentDescription = if (sensitive) null else candidateDescription,
            viewIdResourceName = viewId,
            editable = editable,
            password = password,
            clickable = node.isClickable,
            sensitive = sensitive,
            children = children,
        )
    }

    @Suppress("DEPRECATION")
    private fun recycleNode(node: AccessibilityNodeInfo) {
        node.recycle()
    }

    companion object {
        @Volatile
        private var activeService: TelegramAccessibilityService? = null

        fun requestScan(): Boolean {
            val service = activeService ?: return false
            service.mainHandler.postDelayed(
                { if (activeService === service) service.scanActiveTelegramWindow() },
                450L,
            )
            return true
        }
    }
}
