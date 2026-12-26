package com.massnsenbenhammada.minappai.fixtures

import com.massnsenbenhammada.minappai.AccessibilityNodeSnapshot

object WalletScreenFixture {
    fun root() =
        node(
            "android.webkit.WebView",
            children =
                listOf(
                    node("android.widget.TextView", "Wallet"),
                    node("android.widget.TextView", "Available balance"),
                    node("android.widget.TextView", "withdraw your bonus"),
                    node("android.widget.TextView", "Transaction history"),
                ),
        )

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ) = AccessibilityNodeSnapshot(className, text = text, clickable = clickable, children = children)
}
