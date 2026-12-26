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
    fun recognizesFrenchRewardClaimsAndMarksExchangeForReview() {
        val claim =
            SemanticUnderstanding.interpret(
                InspectionElement("Récupérez", "android.widget.Button", true),
            )
        val exchange =
            SemanticUnderstanding.interpret(
                InspectionElement("Échanger", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.CLAIM_REWARD, claim.intent)
        assertEquals(SemanticRisk.LOW, claim.risk)
        assertEquals(SemanticLanguage.FRENCH, claim.language)
        assertEquals(SemanticIntent.EXCHANGE, exchange.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, exchange.risk)
        assertEquals(SemanticLanguage.FRENCH, exchange.language)
    }

    @Test
    fun recognizesCombinedDailyRewardButtonLabel() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    "Jour 1 sur 7 — la récompense vous attend Récupérer Pass saisonnier",
                    "android.widget.Button",
                    true,
                ),
            )

        assertEquals(SemanticIntent.CLAIM_REWARD, result.intent)
        assertEquals(SemanticRisk.LOW, result.risk)
        assertEquals(SemanticLanguage.FRENCH, result.language)
    }

    @Test
    fun recognizesNavigationDestinationsOnlyWhenClickable() {
        val labels = listOf("shop", "Tasks", "Menu", "Boutique", "Tâches")

        labels.forEach { label ->
            val clickable =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.Button", true),
                )
            val staticText =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.TextView", false),
                )

            assertEquals(label, SemanticIntent.NAVIGATE, clickable.intent)
            assertEquals(label, SemanticIntent.DISPLAY, staticText.intent)
            assertEquals(SemanticRole.TEXT, staticText.role)
            assertTrue(staticText.evidence.contains("لا يحدد العنصر قابلاً للنقر"))
        }
    }

    @Test
    fun preservesTextRoleWhenBackLabelIsNotMarkedClickable() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Go Back", "android.widget.TextView", false),
            )

        assertEquals(SemanticRole.TEXT, result.role)
        assertEquals(SemanticIntent.BACK, result.intent)
        assertTrue(result.evidence.contains("لا يحدد العنصر قابلاً للنقر"))
    }

    @Test
    fun recognizesArabicRewardClaimWithoutChangingItsRiskClassification() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("استلم المكافأة", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.CLAIM_REWARD, result.intent)
        assertEquals(SemanticRisk.LOW, result.risk)
        assertEquals(SemanticLanguage.ARABIC, result.language)
    }

    @Test
    fun classifiesDailyBonusAndSeasonPassCardsAsNavigationWhenClickable() {
        val labels =
            listOf(
                "Bonus quotidien",
                "Pass saisonnier",
                "Daily reward",
                "Tâches vidéo",
                "Distribution de TON",
                "Concours de parrainage",
            )

        labels.forEach { label ->
            val result =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.Button", true),
                )

            assertEquals(label, SemanticIntent.NAVIGATE, result.intent)
            if (label != "Daily reward") {
                assertEquals(label, SemanticLanguage.FRENCH, result.language)
            }
        }
    }

    @Test
    fun marksCoinToGiftConversionAsReviewRequiredExchange() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Pièces → cadeaux", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.EXCHANGE, result.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, result.risk)
        assertEquals(SemanticLanguage.FRENCH, result.language)
    }

    @Test
    fun detectsFrenchLabelsFromTheObservedMiniAppSamples() {
        val frenchLabels =
            listOf(
                "GAGNER DE L'OR",
                "Plus d'offres",
                "Publicitez ici",
                "TON / 7 jours, clics illimités",
                "TIRAGES AU SORT",
                "Vous avez un code promo ?",
                "Les modérateurs publient de nouveaux codes dans notre groupe",
                "TÂCHES QUOTIDIENNES",
                "Regardez une publicité pour pointer aujourd'hui",
            )

        frenchLabels.forEach { label ->
            val result =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.TextView", false),
                )
            assertEquals(label, SemanticLanguage.FRENCH, result.language)
        }
    }

    @Test
    fun doesNotGuessLanguageForAmbiguousShortPromoLabel() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("CODE PROMO", "android.widget.TextView", false),
            )

        assertEquals(SemanticLanguage.UNKNOWN, result.language)
    }

    @Test
    fun recognizesActivationAndCheckInActionsWithoutGrantingClickability() {
        val activate =
            SemanticUnderstanding.interpret(
                InspectionElement("ACTIVER", "android.widget.Button", false),
            )
        val checkIn =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    "Pointer",
                    "android.widget.Button",
                    false,
                    sectionTitle = "TÂCHES QUOTIDIENNES",
                    sectionDescription = "Regardez une publicité pour pointer aujourd'hui",
                ),
            )

        assertEquals(SemanticIntent.ACTIVATE, activate.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, activate.risk)
        assertEquals(SemanticLanguage.FRENCH, activate.language)
        assertEquals(SemanticIntent.CHECK_IN, checkIn.intent)
        assertEquals(SemanticLanguage.FRENCH, checkIn.language)
        assertTrue(checkIn.evidence.contains("Android لا يحدد العنصر قابلاً للنقر"))
    }

    @Test
    fun recognizesFrenchGiveawayDestinationsOnlyWhenClickable() {
        val clickable =
            SemanticUnderstanding.interpret(
                InspectionElement("TIRAGES AU SORT", "android.widget.Button", true),
            )
        val staticText =
            SemanticUnderstanding.interpret(
                InspectionElement("TIRAGES AU SORT", "android.widget.TextView", false),
            )

        assertEquals(SemanticIntent.NAVIGATE, clickable.intent)
        assertEquals(SemanticIntent.DISPLAY, staticText.intent)
        assertEquals(SemanticLanguage.FRENCH, clickable.language)
    }

    @Test
    fun recognizesSingularFrenchGiveawayDestinationWhenClickable() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("TIRAGE AU SORT", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.NAVIGATE, result.intent)
        assertEquals(SemanticLanguage.FRENCH, result.language)
    }

    @Test
    fun keepsSingularFrenchGiveawayDestinationAsDisplayWhenNotClickable() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("TIRAGE AU SORT", "android.widget.TextView", false),
            )

        assertEquals(SemanticIntent.DISPLAY, result.intent)
        assertEquals(SemanticLanguage.FRENCH, result.language)
    }

    @Test
    fun keepsRewardIntentSeparateFromAndroidClickability() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Récupérer", "android.widget.TextView", false),
            )

        assertEquals(SemanticIntent.CLAIM_REWARD, result.intent)
        assertEquals(SemanticRole.TEXT, result.role)
    }

    @Test
    fun classifiesCommanderAsPurchaseRatherThanRewardClaim() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("COMMANDER", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.PURCHASE, result.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, result.risk)
    }

    @Test
    fun classifiesClickableWinterEventCardAsNavigationNotStatusActivation() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    "Active ÉVÉNEMENT D'HIVER Collectez des flocons, échangez-les contre des prix",
                    "android.widget.Button",
                    true,
                ),
            )

        assertEquals(SemanticIntent.NAVIGATE, result.intent)
        assertEquals(SemanticRisk.LOW, result.risk)
        assertEquals(SemanticLanguage.FRENCH, result.language)
    }

    @Test
    fun keepsStandaloneActiveButtonAsActivation() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Active", "android.widget.Button", true),
            )

        assertEquals(SemanticIntent.ACTIVATE, result.intent)
        assertEquals(SemanticRisk.REVIEW_REQUIRED, result.risk)
    }

    @Test
    fun doesNotTreatStaticWinterEventStatusAsAnActivationAction() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement(
                    "Active ÉVÉNEMENT D'HIVER Collectez des flocons",
                    "android.widget.TextView",
                    false,
                ),
            )

        assertEquals(SemanticIntent.DISPLAY, result.intent)
        assertEquals(SemanticRole.TEXT, result.role)
    }

    @Test
    fun recognizesFrenchStarDrawAndPromoDestinationsOnlyWhenClickable() {
        val labels =
            listOf(
                "TIRAGE D'ÉTOILES",
                "Codes dans notre groupe",
                "Codes promo dans votre chaîne",
            )

        labels.forEach { label ->
            val clickable =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.Button", true),
                )
            val staticText =
                SemanticUnderstanding.interpret(
                    InspectionElement(label, "android.widget.TextView", false),
                )

            assertEquals(label, SemanticIntent.NAVIGATE, clickable.intent)
            assertEquals(label, SemanticIntent.DISPLAY, staticText.intent)
        }
    }

    @Test
    fun detectsFrenchLanguageInPointezSimplementLabel() {
        val result =
            SemanticUnderstanding.interpret(
                InspectionElement("Pointez simplement", "android.widget.TextView", false),
            )

        assertEquals(SemanticLanguage.FRENCH, result.language)
    }
}
