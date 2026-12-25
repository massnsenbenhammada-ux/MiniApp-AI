package com.massnsenbenhammada.minappai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SemanticUnderstandingTest {
    @Test
    fun classifiesArabicClickableButtonAndPurchaseIntentAsSensitive() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("شراء الآن", "android.widget.Button", true),
            )

        assertEquals(SemanticRole.BUTTON, result.role)
        assertEquals(SemanticIntent.PURCHASE, result.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, result.risk)
        assertTrue(result.confidence in 0.0f..1.0f)
        assertTrue(result.evidence.contains("شراء"))
    }

    @Test
    fun classifiesEnglishTextLinkAndNavigationIntent() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Open profile", "android.widget.TextView", true),
            )

        assertEquals(SemanticRole.LINK, result.role)
        assertEquals(SemanticIntent.NAVIGATE, result.intent)
        assertEquals(SemanticRisk.LOW, result.risk)
    }

    @Test
    fun identifiesTransferAndDeletionAsActionsRequiringApproval() {
        val transfer =
            SemanticUnderstanding.interpret(
                InspectionElement("سحب الرصيد", "android.widget.Button", true),
            )
        val deletion =
            SemanticUnderstanding.interpret(
                InspectionElement("Delete account", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.TRANSFER, transfer.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, transfer.risk)
        assertEquals(SemanticIntent.DELETE, deletion.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, deletion.risk)
    }

    @Test
    fun doesNotInventAnIntentWhenLabelHasNoKnownAction() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Available balance", "android.widget.TextView", false),
            )

        assertEquals(SemanticRole.TEXT, result.role)
        assertEquals(SemanticIntent.DISPLAY, result.intent)
        assertEquals(SemanticRisk.LOW, result.risk)
        assertTrue(result.confidence < 0.6f)
    }


    @Test
    fun classifiesFrenchMiniAppActions() {
        val cases =
            listOf(
                "OUVRIR" to SemanticIntent.NAVIGATE,
                "ACHETER" to SemanticIntent.PURCHASE,
                "RETIRER" to SemanticIntent.TRANSFER,
                "VALIDER" to SemanticIntent.SUBMIT,
                "ANNULER" to SemanticIntent.CLOSE,
                "CONTINUER" to SemanticIntent.SUBMIT,
            )

        cases.forEach { (label, expectedIntent) ->
            val result =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.Button", true),
                )
            assertEquals(label, expectedIntent, result.intent)
        }
    }

    @Test
    fun recognizesInputAndCheckableRolesWithoutInferringAnAction() {
        val input =
            SemanticUnderstanding.interpret(
                InspectionElement("Email", "android.widget.EditText", false),
            )
        val checkable =
            SemanticUnderstanding.interpret(
                InspectionElement("Remember me", "android.widget.CheckBox", true),
            )

        assertEquals(SemanticRole.INPUT, input.role)
        assertEquals(SemanticIntent.DISPLAY, input.intent)
        assertEquals(SemanticRole.CHECKABLE, checkable.role)
    }
}
