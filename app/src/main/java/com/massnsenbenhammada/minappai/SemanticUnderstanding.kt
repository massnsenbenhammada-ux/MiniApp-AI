package com.massnsenbenhammada.minappai

import java.util.Locale

object SemanticUnderstanding {
    fun interpret(element: InspectionElement): SemanticInterpretation {
        val normalizedText = SemanticTextNormalizer.normalize(element.text)
        val role =
            IntentClassifier.classifyRole(
                element.type.lowercase(Locale.ROOT),
                element.clickable,
            )
        val match = IntentClassifier.findIntentMatch(normalizedText, element.clickable)
        val intent = IntentClassifier.resolveIntent(match, normalizedText, element, role)
        val contextText =
            SemanticTextNormalizer.normalize(element.sectionTitle + " " + element.sectionDescription)
        val context = ContextAnalyzer.analyzeContext(contextText, intent)
        val language =
            match
                ?.marker
                ?.let(LanguageDetector::detectLanguage)
                ?.takeUnless { it == SemanticLanguage.UNKNOWN }
                ?: LanguageDetector
                    .detectLanguage(normalizedText)
                    .takeUnless { it == SemanticLanguage.UNKNOWN }
                ?: LanguageDetector.detectLanguage(contextText)

        return SemanticInterpretation(
            role = role,
            intent = intent,
            risk = match?.risk ?: SemanticRisk.LOW,
            confidence =
                ContextAnalyzer.calculateConfidence(match?.marker, role, element, context),
            evidence = ContextAnalyzer.buildEvidence(match?.marker, role, element, context),
            language = language,
        )
    }
}
