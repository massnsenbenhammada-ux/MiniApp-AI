package com.massnsenbenhammada.minappai

internal object IntentClassifier {
    fun findIntentMatch(
        text: String,
        clickable: Boolean,
    ): RuleMatch? {
        for (rule in SemanticLexicon.normalizedIntentRules) {
            val marker =
                rule.markers.firstOrNull { SemanticTextNormalizer.containsPhrase(text, it) }
            if (marker != null) {
                if (!clickable && marker in SemanticLexicon.clickableDestinationMarkers) continue
                return RuleMatch(rule.intent, rule.risk, marker)
            }
        }
        return null
    }

    fun resolveIntent(
        match: RuleMatch?,
        normalizedText: String,
        element: InspectionElement,
        role: SemanticRole,
    ): SemanticIntent =
        match?.intent ?: when {
            normalizedText.isBlank() -> SemanticIntent.UNKNOWN
            element.clickable || role == SemanticRole.BUTTON || role == SemanticRole.LINK ->
                SemanticIntent.UNKNOWN
            else -> SemanticIntent.DISPLAY
        }

    fun classifyRole(
        type: String,
        clickable: Boolean,
    ): SemanticRole =
        when {
            type.contains("edittext") || type.contains("textfield") -> SemanticRole.INPUT
            type.contains("checkbox") ||
                type.contains("switch") ||
                type.contains("radiobutton") -> SemanticRole.CHECKABLE
            type.contains("button") -> SemanticRole.BUTTON
            clickable && (type.contains("textview") || type.contains("link")) ->
                SemanticRole.LINK
            clickable -> SemanticRole.BUTTON
            type.contains("textview") || type.contains("text") -> SemanticRole.TEXT
            else -> SemanticRole.UNKNOWN
        }
}
