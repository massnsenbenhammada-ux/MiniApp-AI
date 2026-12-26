package com.massnsenbenhammada.minappai

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TelegramAccessibilityServiceTraceIntegrationTest {
    private lateinit var store: InspectionStore

    @Before
    fun setUp() {
        store = InspectionStore(RuntimeEnvironment.getApplication())
        store.clear()
    }

    @Test
    fun traceDoesNotChangeInspectionStoreElementsOrderCountOrStatus() {
        val root =
            webView(
                children =
                    listOf(
                        node("android.widget.TextView", "Daily tasks"),
                        node("android.widget.Button", "Continue", clickable = true),
                        node("android.widget.Button", "Claim", clickable = true),
                    ),
            )

        val withoutTrace = runSyntheticScan(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root, false)
        val withTrace = runSyntheticScan(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root, true)

        assertEquals(withoutTrace.elements, withTrace.elements)
        assertEquals(withoutTrace.status, withTrace.status)
        assertEquals(1, withTrace.elements.size)
        assertEquals(3, withTrace.elements.single().size)
        assertEquals(
            listOf("Daily tasks", "Continue", "Claim"),
            withTrace.elements.single().map(InspectionElement::text),
        )
        assertEquals(
            listOf(
                StructuralTraceStage.WEBVIEW,
                StructuralTraceStage.SNAPSHOT,
                StructuralTraceStage.REDACTION,
                StructuralTraceStage.COLLECT,
                StructuralTraceStage.EXTRACT,
                StructuralTraceStage.INSPECTION_LOG,
            ),
            withTrace.traceSnapshot?.events?.map(StructuralTraceEvent::stage),
        )
    }

    @Test
    fun traceDoesNotChangeTelegramPackageRejection() {
        val root = webView(children = listOf(node("android.widget.Button", "Continue", clickable = true)))

        val withoutTrace = runSyntheticScan("com.example.other", root, false)
        val withTrace = runSyntheticScan("com.example.other", root, true)

        assertEquals(withoutTrace.elements, withTrace.elements)
        assertEquals(withoutTrace.status, withTrace.status)
        assertTrue(withTrace.elements.isEmpty())
        assertEquals(
            StructuralTraceReason.TELEGRAM_REQUIRED,
            withTrace.traceSnapshot
                ?.events
                ?.singleOrNull()
                ?.reason,
        )
    }

    @Test
    fun traceDoesNotChangeMissingWebViewRejection() {
        val root = node("android.widget.FrameLayout", children = listOf(node("android.widget.TextView", "Chat")))

        val withoutTrace = runSyntheticScan(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root, false)
        val withTrace = runSyntheticScan(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root, true)

        assertEquals(withoutTrace.elements, withTrace.elements)
        assertEquals(withoutTrace.status, withTrace.status)
        assertTrue(withTrace.elements.isEmpty())
        assertEquals(
            StructuralTraceReason.WEBVIEW_NOT_FOUND,
            withTrace.traceSnapshot
                ?.events
                ?.singleOrNull()
                ?.reason,
        )
    }

    @Test
    fun serviceTraceDoesNotChangeMultipleExtractedElementsOrderCountContentOrStatus() {
        val controller = Robolectric.buildService(TelegramAccessibilityService::class.java).create()
        val service = controller.get()
        val withoutTraceRoot = serviceTreeWithMultipleElements()
        val withTraceRoot = serviceTreeWithMultipleElements()

        try {
            invokeInspectRoot(service, withoutTraceRoot, null)
            val withoutTrace = currentStoreResult()

            store.clear()
            val trace = StructuralTraceScanSession.createOrNull() ?: error("Trace session unavailable")
            invokeInspectRoot(service, withTraceRoot, trace)
            val withTrace = currentStoreResult()

            assertEquals(withoutTrace, withTrace)
            assertEquals(1, withTrace.elements.size)
            assertEquals(3, withTrace.elements.single().size)
            assertEquals(
                listOf("Daily tasks", "Continue", "Claim"),
                withTrace.elements.single().map(InspectionElement::text),
            )
            assertEquals(
                listOf(
                    StructuralTraceStage.WEBVIEW,
                    StructuralTraceStage.SNAPSHOT,
                    StructuralTraceStage.REDACTION,
                    StructuralTraceStage.COLLECT,
                    StructuralTraceStage.EXTRACT,
                    StructuralTraceStage.INSPECTION_LOG,
                ),
                trace.snapshot()?.events?.map(StructuralTraceEvent::stage),
            )
            assertTrue(withTrace.status.startsWith("اكتمل الفحص:"))
        } finally {
            AccessibilityNodeTraversal.recycleNode(withoutTraceRoot)
            AccessibilityNodeTraversal.recycleNode(withTraceRoot)
            controller.destroy()
        }
    }

    @Test
    fun serviceRecordsTelegramRejectionWithoutChangingStatusOrHistory() {
        val controller = Robolectric.buildService(TelegramAccessibilityService::class.java).create()
        val service = controller.get()
        val root = nodeInfo("com.example.other", "android.widget.FrameLayout")

        try {
            invokeInspectRoot(service, root, null)
            val withoutTrace = currentStoreResult()

            store.clear()
            val trace = StructuralTraceScanSession.createOrNull() ?: error("Trace session unavailable")
            invokeInspectRoot(service, root, trace)
            val withTrace = currentStoreResult()

            assertEquals(withoutTrace, withTrace)
            assertEquals(
                StructuralTraceReason.TELEGRAM_REQUIRED,
                trace
                    .snapshot()
                    ?.events
                    ?.singleOrNull()
                    ?.reason,
            )
        } finally {
            AccessibilityNodeTraversal.recycleNode(root)
            controller.destroy()
        }
    }

    @Test
    fun serviceRecordsMissingWebViewWithoutChangingStatusOrHistory() {
        val controller = Robolectric.buildService(TelegramAccessibilityService::class.java).create()
        val service = controller.get()
        val root =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.widget.FrameLayout",
            )

        try {
            invokeInspectRoot(service, root, null)
            val withoutTrace = currentStoreResult()

            store.clear()
            val trace = StructuralTraceScanSession.createOrNull() ?: error("Trace session unavailable")
            invokeInspectRoot(service, root, trace)
            val withTrace = currentStoreResult()

            assertEquals(withoutTrace, withTrace)
            assertEquals(
                StructuralTraceReason.WEBVIEW_NOT_FOUND,
                trace
                    .snapshot()
                    ?.events
                    ?.singleOrNull()
                    ?.reason,
            )
        } finally {
            AccessibilityNodeTraversal.recycleNode(root)
            controller.destroy()
        }
    }

    @Test
    fun serviceStoresOnlyAnInMemorySnapshotAfterAnEmptyWebViewScan() {
        val controller = Robolectric.buildService(TelegramAccessibilityService::class.java).create()
        val service = controller.get()
        val webView =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.webkit.WebView",
            )

        try {
            val withoutTrace = runServiceWebView(service, webView, null)
            store.clear()
            val trace = StructuralTraceScanSession.createOrNull() ?: error("Trace session unavailable")
            val withTrace = runServiceWebView(service, webView, trace)

            assertEquals(withoutTrace, withTrace)
            assertEquals(1, withTrace.elements.size)
            assertTrue(withTrace.elements.single().isEmpty())
            assertEquals(
                listOf(
                    StructuralTraceStage.SNAPSHOT,
                    StructuralTraceStage.REDACTION,
                    StructuralTraceStage.COLLECT,
                    StructuralTraceStage.EXTRACT,
                    StructuralTraceStage.INSPECTION_LOG,
                ),
                trace.snapshot()?.events?.map(StructuralTraceEvent::stage),
            )
        } finally {
            AccessibilityNodeTraversal.recycleNode(webView)
            controller.destroy()
        }
    }

    private fun invokeInspectRoot(
        service: TelegramAccessibilityService,
        root: AccessibilityNodeInfo,
        trace: StructuralTraceScanSession?,
    ) {
        service.javaClass
            .getDeclaredMethod(
                "inspectRoot",
                AccessibilityNodeInfo::class.java,
                StructuralTraceScanSession::class.java,
            ).apply {
                isAccessible = true
            }.invoke(service, root, trace)
    }

    private fun runServiceWebView(
        service: TelegramAccessibilityService,
        webView: AccessibilityNodeInfo,
        trace: StructuralTraceScanSession?,
    ): StoreResult {
        service.javaClass
            .getDeclaredMethod(
                "inspectWebView",
                String::class.java,
                AccessibilityNodeInfo::class.java,
                StructuralTraceScanSession::class.java,
            ).apply {
                isAccessible = true
            }.invoke(service, TelegramInspectionPolicy.TELEGRAM_PACKAGE, webView, trace)

        return currentStoreResult()
    }

    private fun serviceTreeWithMultipleElements(): AccessibilityNodeInfo {
        val root =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.widget.FrameLayout",
            )
        val webView =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.webkit.WebView",
            )
        val dailyTasks =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.widget.TextView",
            ).apply {
                text = "Daily tasks"
            }
        val continueButton =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.widget.Button",
            ).apply {
                text = "Continue"
                isClickable = true
            }
        val claimButton =
            nodeInfo(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                "android.widget.Button",
            ).apply {
                text = "Claim"
                isClickable = true
            }

        webView.addChild(dailyTasks)
        webView.addChild(continueButton)
        webView.addChild(claimButton)
        root.addChild(webView)
        return root
    }

    private fun nodeInfo(
        packageName: String,
        className: String,
    ): AccessibilityNodeInfo =
        AccessibilityNodeInfo.obtain().apply {
            setPackageName(packageName)
            setClassName(className)
        }

    private fun currentStoreResult(): StoreResult =
        StoreResult(
            elements = store.load().map(InspectionRecord::elements),
            status = store.status(),
        )

    private data class StoreResult(
        val elements: List<List<InspectionElement>>,
        val status: String,
    )

    @Test
    fun traceDoesNotChangeSuccessfulEmptyWebViewResult() {
        val withoutTrace =
            runSyntheticScan(TelegramInspectionPolicy.TELEGRAM_PACKAGE, webView(), false)
        val withTrace =
            runSyntheticScan(TelegramInspectionPolicy.TELEGRAM_PACKAGE, webView(), true)

        assertEquals(withoutTrace.elements, withTrace.elements)
        assertEquals(withoutTrace.status, withTrace.status)
        assertEquals(1, withTrace.elements.size)
        assertTrue(withTrace.elements.single().isEmpty())
        assertTrue(
            withTrace.traceSnapshot?.events?.any {
                it.stage == StructuralTraceStage.INSPECTION_LOG &&
                    it.outcome == StructuralTraceOutcome.KEPT
            } == true,
        )
    }

    private fun runSyntheticScan(
        packageName: String,
        root: AccessibilityNodeSnapshot,
        traceEnabled: Boolean,
    ): SyntheticScanResult {
        store.clear()
        val trace =
            if (traceEnabled) {
                StructuralTraceScanSession.createOrNull() ?: error("Trace session unavailable")
            } else {
                null
            }

        if (packageName != TelegramInspectionPolicy.TELEGRAM_PACKAGE) {
            trace?.record(
                StructuralTraceStage.WEBVIEW,
                StructuralTraceOutcome.UNMATCHED,
                StructuralTraceReason.TELEGRAM_REQUIRED,
            )
            store.setStatus(TELEGRAM_REQUIRED_STATUS)
        } else if (!root.containsWebView()) {
            trace?.record(
                StructuralTraceStage.WEBVIEW,
                StructuralTraceOutcome.UNMATCHED,
                StructuralTraceReason.WEBVIEW_NOT_FOUND,
            )
            store.setStatus(MINI_APP_REQUIRED_STATUS)
        } else {
            trace?.record(StructuralTraceStage.WEBVIEW, StructuralTraceOutcome.MATCHED)
            trace?.record(StructuralTraceStage.SNAPSHOT, StructuralTraceOutcome.OBSERVED)
            trace?.record(StructuralTraceStage.REDACTION, StructuralTraceOutcome.OBSERVED)
            trace?.record(StructuralTraceStage.COLLECT, StructuralTraceOutcome.OBSERVED)
            val elements = TelegramInspectionPolicy.extract(packageName, root)
            if (elements == null) {
                trace?.record(
                    StructuralTraceStage.EXTRACT,
                    StructuralTraceOutcome.UNMATCHED,
                    StructuralTraceReason.EXTRACTION_FAILED,
                )
                store.setStatus(EXTRACTION_FAILED_STATUS)
            } else {
                trace?.record(StructuralTraceStage.EXTRACT, StructuralTraceOutcome.MATCHED)
                val captured = UIStateSnapshot(System.currentTimeMillis(), packageName, elements)
                val safeSnapshot = RedactionGate.redactSnapshot(captured)
                store.append(safeSnapshot.nodes)
                store.setStatus("اكتمل الفحص: " + safeSnapshot.nodes.size + " عنصر.")
                trace?.record(StructuralTraceStage.INSPECTION_LOG, StructuralTraceOutcome.KEPT)
            }
        }

        return SyntheticScanResult(
            elements = store.load().map(InspectionRecord::elements),
            status = store.status(),
            traceSnapshot = trace?.snapshot(),
        )
    }

    private fun AccessibilityNodeSnapshot.containsWebView(): Boolean =
        className.contains("webview", ignoreCase = true) || children.any { it.containsWebView() }

    private fun webView(children: List<AccessibilityNodeSnapshot> = emptyList()): AccessibilityNodeSnapshot =
        node("android.webkit.WebView", children = children)

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ): AccessibilityNodeSnapshot =
        AccessibilityNodeSnapshot(
            className = className,
            text = text,
            clickable = clickable,
            children = children,
        )

    private data class SyntheticScanResult(
        val elements: List<List<InspectionElement>>,
        val status: String,
        val traceSnapshot: StructuralTraceSnapshot?,
    )

    companion object {
        private const val TELEGRAM_REQUIRED_STATUS = "لم يتم الفحص: يجب أن تكون داخل Telegram."
        private const val MINI_APP_REQUIRED_STATUS =
            "لم يتم الفحص: لم تظهر شجرة Mini App من نوع WebView في Telegram."
        private const val EXTRACTION_FAILED_STATUS = "لم يتم الفحص: تعذر التحقق من نافذة Mini App."
    }
}
