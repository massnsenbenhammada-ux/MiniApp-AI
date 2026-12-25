package com.massnsenbenhammada.minappai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramInspectionPolicyTest {
    @Test
    fun rejectsEveryPackageExceptOfficialTelegram() {
        assertNull(TelegramInspectionPolicy.extract("com.example.other", webView("Hello")))
    }

    @Test
    fun requiresWebViewInActiveTelegramTree() {
        val root = node("android.widget.FrameLayout", children = listOf(node("android.widget.TextView", "chat")))
        assertNull(TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root))
    }

    @Test
    fun extractsTextTypeAndClickableOnlyFromWebViewSubtree() {
        val root =
            node(
                "android.widget.FrameLayout",
                children =
                    listOf(
                        node(
                            "org.telegram.ui.SomeWebView",
                            children = listOf(node("android.widget.Button", "Continue", clickable = true)),
                        ),
                        node("android.widget.TextView", "Outside webview"),
                    ),
            )

        val result = TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root)

        assertEquals(1, result?.size)
        assertEquals("Continue", result?.single()?.text)
        assertEquals("android.widget.Button", result?.single()?.type)
        assertTrue(result?.single()?.clickable == true)
    }

    @Test
    fun excludesEditablePasswordAndSensitiveLabelSubtrees() {
        val root =
            webView(
                children =
                    listOf(
                        node("android.widget.EditText", "typed-secret", editable = true),
                        node("android.widget.TextView", "Password"),
                        node(
                            "android.widget.TextView",
                            "OTP",
                            children = listOf(node("android.widget.TextView", "123456")),
                        ),
                        node("android.widget.TextView", "Public label"),
                    ),
            )

        val result = TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root)

        assertEquals(listOf("Public label"), result?.map(InspectionElement::text))
        assertFalse(result?.any { it.text.contains("secret", ignoreCase = true) } == true)
    }

    @Test
    fun preservesRepeatedLabelsAsDistinctNodes() {
        val root =
            webView(
                children =
                    listOf(
                        node("android.widget.Button", "Open", clickable = true),
                        node("android.widget.Button", "Open", clickable = true),
                    ),
            )

        val result = TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, root)

        assertEquals(2, result?.size)
    }

    @Test
    fun enforcesMaximumNodeCountAndDepth() {
        val manyChildren = (1..200).map { node("android.widget.TextView", "Item " + it) }
        val largeTree = webView(children = manyChildren)
        val result = TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, largeTree)
        assertTrue((result?.size ?: 0) <= TelegramInspectionPolicy.MAX_NODES)

        var deep = node("android.widget.TextView", "Too deep")
        repeat(TelegramInspectionPolicy.MAX_DEPTH + 4) {
            deep = node("android.widget.FrameLayout", children = listOf(deep))
        }
        val deepTree = webView(children = listOf(deep))
        val deepResult = TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, deepTree)
        assertFalse(deepResult?.any { it.text == "Too deep" } == true)
    }

    @Test
    fun associatesButtonWithPrecedingSectionTitleAndDescription() {
        val section =
            node(
                "android.widget.FrameLayout",
                children =
                    listOf(
                        node("android.widget.TextView", "Tâches vidéo"),
                        node("android.widget.TextView", "Regardez des vidéos, likez et abonnez-vous sur YouTube"),
                        node("android.widget.Button", "OUVRIR", clickable = true),
                    ),
            )

        val result =
            TelegramInspectionPolicy.extract(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                webView(children = listOf(section)),
            )

        val button = result?.first { it.text == "OUVRIR" }
        assertEquals("Tâches vidéo", button?.sectionTitle)
        assertEquals("Regardez des vidéos, likez et abonnez-vous sur YouTube", button?.sectionDescription)
    }

    @Test
    fun returnsEmptyListForAnEmptyWebView() {
        assertEquals(
            emptyList<InspectionElement>(),
            TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, webView()),
        )
    }

    @Test
    fun doesNotUseSensitiveSiblingAsSectionContext() {
        val section =
            node(
                "android.widget.FrameLayout",
                children =
                    listOf(
                        node("android.widget.TextView", "Password"),
                        node("android.widget.Button", "Continue", clickable = true),
                    ),
            )

        val result =
            TelegramInspectionPolicy.extract(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                webView(children = listOf(section)),
            )
        val button = result?.single { it.text == "Continue" }

        assertEquals("", button?.sectionTitle)
        assertEquals("", button?.sectionDescription)
    }

    @Test
    fun doesNotUseClickableSiblingAsSectionContext() {
        val section =
            node(
                "android.widget.FrameLayout",
                children =
                    listOf(
                        node("android.widget.Button", "Open another section", clickable = true),
                        node("android.widget.Button", "Continue", clickable = true),
                    ),
            )

        val result =
            TelegramInspectionPolicy.extract(
                TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                webView(children = listOf(section)),
            )
        val button = result?.last { it.text == "Continue" }

        assertEquals("", button?.sectionTitle)
        assertEquals("", button?.sectionDescription)
    }

    private fun webView(
        text: String? = null,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ): AccessibilityNodeSnapshot = node("android.webkit.WebView", text, children = children)

    private fun node(
        className: String,
        text: String? = null,
        clickable: Boolean = false,
        editable: Boolean = false,
        password: Boolean = false,
        children: List<AccessibilityNodeSnapshot> = emptyList(),
    ): AccessibilityNodeSnapshot =
        AccessibilityNodeSnapshot(
            className = className,
            text = text,
            clickable = clickable,
            editable = editable,
            password = password,
            children = children,
        )
}
