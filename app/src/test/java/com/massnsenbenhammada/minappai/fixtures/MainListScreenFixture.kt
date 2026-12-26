package com.massnsenbenhammada.minappai.fixtures

import com.massnsenbenhammada.minappai.AccessibilityNodeSnapshot

object MainListScreenFixture {
    fun root() =
        node(
            "android.webkit.WebView",
            children =
                listOf(
                    node(
                        "android.widget.FrameLayout",
                        children =
                            listOf(
                                node("android.widget.TextView", "Tâches vidéo"),
                                node("android.widget.TextView", "Regardez des vidéos"),
                                node("android.widget.Button", "OUVRIR", clickable = true),
                            ),
                    ),
                    node(
                        "android.widget.FrameLayout",
                        children =
                            listOf(
                                node("android.widget.TextView", "Tirages au sort"),
                                node("android.widget.TextView", "Des tickets pour les tâches"),
                                node("android.widget.Button", "CONCOURS DE PARRAINAGE", clickable = true),
                            ),
                    ),
                ),
        )

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ) = AccessibilityNodeSnapshot(className, text = text, clickable = clickable, children = children)
}
