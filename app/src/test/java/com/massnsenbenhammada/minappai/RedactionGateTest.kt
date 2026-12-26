package com.massnsenbenhammada.minappai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedactionGateTest {
    @Test
    fun redactsHandlesEmailsAndIdentifierLikeDisplayNames() {
        val result = RedactionGate.redactText("Example_User @examplehandle19 examplehandle19@ sample.user@example.com")

        assertTrue(result.redacted)
        assertFalse(result.value.contains("Example_User"))
        assertFalse(result.value.contains("@examplehandle19"))
        assertFalse(result.value.contains("examplehandle19@"))
        assertFalse(result.value.contains("sample.user@example.com"))
    }

    @Test
    fun earlyTreeGateRedactsProfileDisplayNameBeforeContextCanUseIt() {
        val raw =
            AccessibilityNodeSnapshot(
                className = "android.widget.TextView",
                text = "Sample User",
                viewIdResourceName = "profile_display_name",
            )

        val safe = RedactionGate.redactAccessibilityTree(raw)

        assertEquals("[REDACTED]", safe.text)
        assertTrue(safe.redacted)
    }

    @Test
    fun redactsDisplayNamesWhenAccessibilityMetadataIdentifiesProfileFields() {
        val result = RedactionGate.redactText("Sample User", "profile_display_name")

        assertEquals("[REDACTED]", result.value)
        assertTrue(result.redacted)
    }

    @Test
    fun redactsFormattedBalancesAndLongNumericIdentifiers() {
        val first = RedactionGate.redactText("987,654")
        val second = RedactionGate.redactText("0.1234")
        val accountId = RedactionGate.redactText("987654321")

        assertEquals("[REDACTED]", first.value)
        assertEquals("[REDACTED]", second.value)
        assertEquals("[REDACTED]", accountId.value)
    }

    @Test
    fun preservesOrdinaryTaskLabelsAndUncontextualizedNumbers() {
        val label = RedactionGate.redactText("Tâches vidéo")
        val number = RedactionGate.redactText("10 tâches")
        val balanceLike = RedactionGate.redactText("0.1234")

        assertEquals("Tâches vidéo", label.value)
        assertEquals("10 tâches", number.value)
        assertEquals("[REDACTED]", balanceLike.value)
        assertFalse(label.redacted)
        assertFalse(number.redacted)
    }

    @Test
    fun finalGateRedactsElementAndMarksIt() {
        val element =
            InspectionElement(
                text = "0.1234 TON",
                type = "android.widget.TextView",
                clickable = false,
                sectionTitle = "Wallet balance",
            )

        val safe = RedactionGate.redactElement(element)

        assertEquals("[REDACTED]", safe.text)
        assertEquals("Wallet balance", safe.sectionTitle)
        assertTrue(safe.redacted)
    }
}
