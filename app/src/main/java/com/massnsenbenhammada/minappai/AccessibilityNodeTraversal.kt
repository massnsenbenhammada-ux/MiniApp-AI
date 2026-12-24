package com.massnsenbenhammada.minappai

import android.view.accessibility.AccessibilityNodeInfo
import java.util.ArrayDeque

internal object AccessibilityNodeTraversal {
    fun findWebView(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (isWebView(root)) return AccessibilityNodeInfo.obtain(root)

        val pending = ArrayDeque<PendingNode>()
        val discovered = intArrayOf(1)
        enqueueChildren(root, 0, pending, discovered)
        var match: AccessibilityNodeInfo? = null

        try {
            while (pending.isNotEmpty() && match == null) {
                val candidate = pending.removeLast()
                if (isWebView(candidate.node)) {
                    match = candidate.node
                } else {
                    try {
                        enqueueChildren(candidate.node, candidate.depth, pending, discovered)
                    } finally {
                        recycleNode(candidate.node)
                    }
                }
            }
            return match
        } finally {
            recyclePending(pending)
        }
    }

    private fun enqueueChildren(
        parent: AccessibilityNodeInfo,
        depth: Int,
        pending: ArrayDeque<PendingNode>,
        discovered: IntArray,
    ) {
        if (depth >= TelegramInspectionPolicy.MAX_DEPTH) return

        var index = parent.childCount - 1
        while (index >= 0 && discovered[0] < TelegramInspectionPolicy.MAX_SEARCH_NODES) {
            val child = parent.getChild(index)
            if (child != null) {
                pending.addLast(PendingNode(child, depth + 1))
                discovered[0] += 1
            }
            index -= 1
        }
    }

    private fun recyclePending(pending: ArrayDeque<PendingNode>) {
        while (pending.isNotEmpty()) {
            recycleNode(pending.removeLast().node)
        }
    }

    private fun isWebView(node: AccessibilityNodeInfo): Boolean =
        node.className
            ?.toString()
            ?.contains(
                "webview",
                ignoreCase = true,
            ) == true

    @Suppress("DEPRECATION")
    fun recycleNode(node: AccessibilityNodeInfo) {
        node.recycle()
    }

    private data class PendingNode(
        val node: AccessibilityNodeInfo,
        val depth: Int,
    )
}
