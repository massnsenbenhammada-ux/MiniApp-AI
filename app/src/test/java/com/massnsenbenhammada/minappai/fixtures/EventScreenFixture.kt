package com.massnsenbenhammada.minappai.fixtures

import com.massnsenbenhammada.minappai.AccessibilityNodeSnapshot

object EventScreenFixture {
    fun root() =
        node(
            "android.webkit.WebView",
            children =
                listOf(
                    node("android.widget.TextView", "NOUVEAU"),
                    node("android.widget.TextView", "Événement spécial"),
                    node("android.widget.TextView", "0/10"),
                    node("android.widget.Button", "PARTICIPER", clickable = true),
                ),
        )

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ) = AccessibilityNodeSnapshot(className, text = text, clickable = clickable, children = children)
}
