package com.massnsenbenhammada.minappai

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class TelegramAccessibilityService : AccessibilityService() {
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    internal var latestStructuralTraceSnapshot: StructuralTraceSnapshot? = null
        private set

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
        latestStructuralTraceSnapshot = null
        super.onDestroy()
    }

    private fun scanActiveTelegramWindow() {
        val traceSession = StructuralTraceScanSession.createOrNull()
        try {
            val root = rootInActiveWindow
            if (root == null) {
                traceSession?.record(
                    StructuralTraceStage.SNAPSHOT,
                    StructuralTraceOutcome.STOPPED,
                    StructuralTraceReason.NO_ACTIVE_WINDOW,
                )
                InspectionStore(this).setStatus(NO_ACTIVE_WINDOW_STATUS)
            } else {
                try {
                    inspectRoot(root, traceSession)
                } finally {
                    AccessibilityNodeTraversal.recycleNode(root)
                }
            }
        } finally {
            latestStructuralTraceSnapshot = traceSession?.snapshot()
        }
    }

    private fun inspectRoot(
        root: AccessibilityNodeInfo,
        traceSession: StructuralTraceScanSession?,
    ) {
        val packageName = root.packageName?.toString()
        if (packageName != TelegramInspectionPolicy.TELEGRAM_PACKAGE) {
            traceSession?.record(
                StructuralTraceStage.WEBVIEW,
                StructuralTraceOutcome.UNMATCHED,
                StructuralTraceReason.TELEGRAM_REQUIRED,
            )
            InspectionStore(this).setStatus(TELEGRAM_REQUIRED_STATUS)
        } else {
            val webView = AccessibilityNodeTraversal.findWebView(root)
            if (webView == null) {
                traceSession?.record(
                    StructuralTraceStage.WEBVIEW,
                    StructuralTraceOutcome.UNMATCHED,
                    StructuralTraceReason.WEBVIEW_NOT_FOUND,
                )
                InspectionStore(this).setStatus(MINI_APP_REQUIRED_STATUS)
            } else {
                traceSession?.record(
                    StructuralTraceStage.WEBVIEW,
                    StructuralTraceOutcome.MATCHED,
                )
                try {
                    inspectWebView(packageName, webView, traceSession)
                } finally {
                    AccessibilityNodeTraversal.recycleNode(webView)
                }
            }
        }
    }

    private fun inspectWebView(
        packageName: String,
        webView: AccessibilityNodeInfo,
        traceSession: StructuralTraceScanSession?,
    ) {
        val nodeSnapshot = snapshot(webView, 0, intArrayOf(0), null, intArrayOf(0))
        traceSession?.record(StructuralTraceStage.SNAPSHOT, StructuralTraceOutcome.OBSERVED)
        traceSession?.record(StructuralTraceStage.COLLECT, StructuralTraceOutcome.OBSERVED)
        val elements = TelegramInspectionPolicy.extract(packageName, nodeSnapshot)
        if (elements == null) {
            traceSession?.record(
                StructuralTraceStage.EXTRACT,
                StructuralTraceOutcome.UNMATCHED,
                StructuralTraceReason.EXTRACTION_FAILED,
            )
            InspectionStore(this).setStatus("لم يتم الفحص: تعذر التحقق من نافذة Mini App.")
        } else {
            traceSession?.record(StructuralTraceStage.EXTRACT, StructuralTraceOutcome.MATCHED)
            val captured = UIStateSnapshot(System.currentTimeMillis(), packageName, elements)
            val safeSnapshot = RedactionGate.redactSnapshot(captured)
            traceSession?.record(StructuralTraceStage.REDACTION, StructuralTraceOutcome.OBSERVED)
            InspectionStore(this).append(safeSnapshot.nodes)
            InspectionStore(this).setStatus("اكتمل الفحص: " + safeSnapshot.nodes.size + " عنصر.")
            traceSession?.record(StructuralTraceStage.INSPECTION_LOG, StructuralTraceOutcome.KEPT)
        }
    }

    private fun snapshot(
        node: AccessibilityNodeInfo,
        depth: Int,
        visited: IntArray,
        parentId: String?,
        nextNodeId: IntArray,
    ): AccessibilityNodeSnapshot? {
        if (depth > TelegramInspectionPolicy.MAX_DEPTH ||
            visited[0] >= TelegramInspectionPolicy.MAX_NODES
        ) {
            return null
        }
        visited[0] += 1
        val nodeId = "node-" + nextNodeId[0]++
        val metadata = readNodeMetadata(node)
        val children =
            if (metadata.sensitive) {
                emptyList()
            } else {
                snapshotChildren(node, depth, visited, nodeId, nextNodeId)
            }
        val screenRect = Rect()
        val parentRect = Rect()
        node.getBoundsInScreen(screenRect)
        node.getBoundsInParent(parentRect)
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
            nodeId = nodeId,
            parentId = parentId,
            boundsInScreen = screenRect.toScreenBounds(),
            boundsInParent = parentRect.toScreenBounds(),
            redacted = metadata.redacted,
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
        val contextHints = listOf(className, viewId.orEmpty()).joinToString(" ")
        val safeText = RedactionGate.redactText(candidateText, contextHints)
        val safeDescription = RedactionGate.redactText(candidateDescription, contextHints)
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
            text = if (sensitive) null else safeText.value,
            contentDescription = if (sensitive) null else safeDescription.value,
            viewIdResourceName = viewId,
            editable = editable,
            password = password,
            clickable = node.isClickable,
            sensitive = sensitive,
            redacted = sensitive || safeText.redacted || safeDescription.redacted,
        )
    }

    private fun snapshotChildren(
        node: AccessibilityNodeInfo,
        depth: Int,
        visited: IntArray,
        parentId: String,
        nextNodeId: IntArray,
    ): List<AccessibilityNodeSnapshot> {
        val children = mutableListOf<AccessibilityNodeSnapshot>()
        if (depth < TelegramInspectionPolicy.MAX_DEPTH) {
            var index = 0
            while (index < node.childCount && visited[0] < TelegramInspectionPolicy.MAX_NODES) {
                val child = node.getChild(index)
                if (child != null) {
                    try {
                        snapshot(child, depth + 1, visited, parentId, nextNodeId)?.let(children::add)
                    } finally {
                        AccessibilityNodeTraversal.recycleNode(child)
                    }
                }
                index += 1
            }
        }
        return children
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
        val redacted: Boolean,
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

private fun Rect.toScreenBounds(): ScreenBounds = ScreenBounds(left, top, right, bottom)
