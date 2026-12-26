package com.massnsenbenhammada.minappai.fixtures

import com.massnsenbenhammada.minappai.AccessibilityNodeSnapshot

object ExchangeScreenFixture {
    fun root() =
        node(
            "android.webkit.WebView",
            children =
                listOf(
                    node(
                        "android.widget.FrameLayout",
                        clickable = true,
                        children = listOf(node("android.widget.TextView", "ÉCHANGER")),
                    ),
                    node("android.widget.TextView", "Exchange your points for rewards"),
                    node("android.widget.Button", "ÉCHANGER", clickable = true),
                ),
        )

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ) = AccessibilityNodeSnapshot(className, text = text, clickable = clickable, children = children)
}
