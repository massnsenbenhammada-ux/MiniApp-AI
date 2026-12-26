package com.massnsenbenhammada.minappai.fixtures

import com.massnsenbenhammada.minappai.AccessibilityNodeSnapshot

object DailyTasksScreenFixture {
    fun root() =
        node(
            "android.webkit.WebView",
            children =
                listOf(
                    node("android.widget.TextView", "Bonus quotidien"),
                    node("android.widget.TextView", "3 / 7"),
                    node("android.widget.TextView", "+200"),
                    node("android.widget.Button", "RÉCUPÉRER", clickable = true),
                ),
        )

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ) = AccessibilityNodeSnapshot(className, text = text, clickable = clickable, children = children)
}
