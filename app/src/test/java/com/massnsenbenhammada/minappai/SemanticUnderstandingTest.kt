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
    fun separatesLexicalConfidenceStructuralEvidenceAndActionRisk() {
        val navigation =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    text = "OUVRIR",
                    type = "android.widget.Button",
                    clickable = true,
                    nodeId = "node-2",
                    parentId = "node-1",
                    boundsInScreen = ScreenBounds(10, 20, 110, 60),
                ),
            )
        val purchase =
            SemanticUnderstanding.interpret(
                InspectionElement("COMMANDER", "android.widget.Button", true),
            )
        val submit =
            SemanticUnderstanding.interpret(
                InspectionElement("VALIDER", "android.widget.Button", true),
            )
        val display =
            SemanticUnderstanding.interpret(
                InspectionElement("TÂCHES QUOTIDIENNES", "android.widget.TextView", false),
            )

        assertTrue(navigation.lexicalConfidence > 0f)
        assertTrue(navigation.confidence > navigation.lexicalConfidence)
        assertEquals(0.75f, navigation.structuralConfidence, 0f)
        assertEquals(ActionRisk.NAVIGATE, navigation.actionRisk)
        assertEquals(0f, purchase.structuralConfidence, 0f)
        assertEquals(ActionRisk.CONFIRM_REQUIRED, purchase.actionRisk)
        assertEquals(ActionRisk.CONFIRM_REQUIRED, submit.actionRisk)
        assertEquals(ActionRisk.SAFE_DISPLAY, display.actionRisk)
        assertEquals(0f, display.lexicalConfidence, 0f)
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
                "ANNULER" to SemanticIntent.CANCEL,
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
    fun unknownClickableLabelRemainsUnknownWithLowConfidence() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Découvrir", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.UNKNOWN, result.intent)
        assertTrue(result.confidence < 0.4f)
        assertTrue(result.evidence.contains("لم تُخترع وظيفة"))
    }

    @Test
    fun contextualEvidenceIncreasesConfidenceAndIsExplained() {
        val isolated =
            SemanticUnderstanding.interpret(
                InspectionElement("OUVRIR", "android.widget.Button", true),
            )
        val contextual =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    "OUVRIR",
                    "android.widget.Button",
                    true,
                    sectionTitle = "Accéder aux tâches vidéo",
                    sectionDescription = "Consulter les vidéos disponibles",
                ),
            )

        assertTrue(contextual.confidence > isolated.confidence)
        assertTrue(contextual.evidence.contains("عنوان القسم"))
        assertTrue(contextual.evidence.contains("السياق يؤيد تصنيف الفعل"))
        assertEquals(SemanticLanguage.FRENCH, contextual.language)
    }

    @Test
    fun normalizesFrenchAccentsAndArabicDiacritics() {
        val french =
            SemanticUnderstanding.interpret(
                InspectionElement("VÉRIFIER", "android.widget.Button", true),
            )
        val arabic =
            SemanticUnderstanding.interpret(
                InspectionElement("تَحَقَّق", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.AUTHENTICATE, french.intent)
        assertEquals(SemanticLanguage.FRENCH, french.language)
        assertEquals(SemanticIntent.AUTHENTICATE, arabic.intent)
        assertEquals(SemanticLanguage.ARABIC, arabic.language)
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

    @Test
    fun conflictingContextReducesConfidenceButKeepsExplicitHighRiskLabel() {
        val isolated =
            SemanticUnderstanding.interpret(
                InspectionElement("Buy now", "android.widget.Button", true),
            )
        val conflicting =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    "Buy now",
                    "android.widget.Button",
                    true,
                    sectionTitle = "Delete account",
                ),
            )

        assertTrue(conflicting.confidence < isolated.confidence)
        assertEquals(SemanticIntent.PURCHASE, conflicting.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, conflicting.risk)
        assertTrue(conflicting.evidence.contains("تعارض بين الفعل والسياق"))
    }

    @Test
    fun descriptiveFinancialLanguageDoesNotBecomeAnActionWithoutClickEvidence() {
        val descriptions =
            listOf(
                "Download the app and withdraw free welcome bonus",
                "Exchange your points for rewards",
                "Buy products to earn points",
            )

        descriptions.forEach { description ->
            val result =
                SemanticUnderstanding.interpret(
                    InspectionElement(description, "android.widget.TextView", false),
                )
            assertEquals(description, SemanticIntent.DISPLAY, result.intent)
            assertEquals(description, SemanticRisk.LOW, result.risk)
            assertEquals(description, ActionRisk.SAFE_DISPLAY, result.actionRisk)
        }
    }

    @Test
    fun financialIntentOnStandaloneClickableControlsRequiresApproval() {
        val withdraw =
            SemanticUnderstanding.interpret(
                InspectionElement("RETIRER", "android.widget.Button", true),
            )
        val purchase =
            SemanticUnderstanding.interpret(
                InspectionElement("ACHETER", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.TRANSFER, withdraw.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, withdraw.risk)
        assertEquals(ActionRisk.CONFIRM_REQUIRED, withdraw.actionRisk)
        assertEquals(SemanticIntent.PURCHASE, purchase.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, purchase.risk)
        assertEquals(ActionRisk.CONFIRM_REQUIRED, purchase.actionRisk)
    }

    @Test
    fun clickableCompositeContainerDoesNotTurnItsTextDescendantIntoAnAction() {
        val containerLabel =
            SemanticUnderstanding.interpret(
                InspectionElement("ÉCHANGER", "android.widget.TextView", false, parentId = "card-1"),
            )
        val standaloneButton =
            SemanticUnderstanding.interpret(
                InspectionElement("ÉCHANGER", "android.widget.Button", true, parentId = "screen-1"),
            )

        assertEquals(SemanticIntent.DISPLAY, containerLabel.intent)
        assertEquals(ActionRisk.SAFE_DISPLAY, containerLabel.actionRisk)
        assertEquals(SemanticIntent.TRANSFER, standaloneButton.intent)
        assertEquals(ActionRisk.CONFIRM_REQUIRED, standaloneButton.actionRisk)
    }

}
