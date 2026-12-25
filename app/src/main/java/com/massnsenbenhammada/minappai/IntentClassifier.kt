package com.massnsenbenhammada.minappai

internal object IntentClassifier {
    private val statusPrefixedDestinationMarkers =
        setOf(
            "evenement d hiver",
            "winter event",
        )

    fun findIntentMatch(
        text: String,
        clickable: Boolean,
    ): RuleMatch? {
        val statusPrefixedDestination =
            statusPrefixedDestinationMarkers.firstOrNull { marker ->
                clickable &&
                    text.startsWith("active ") &&
                    SemanticTextNormalizer.containsPhrase(text, marker)
            }
        if (statusPrefixedDestination != null) {
            return RuleMatch(
                SemanticIntent.NAVIGATE,
                SemanticRisk.LOW,
                statusPrefixedDestination,
            )
        }

        val candidates =
            SemanticLexicon.normalizedIntentRules.flatMap { rule ->
                rule.markers.mapNotNull { marker ->
                    if (!clickable && marker in SemanticLexicon.clickableDestinationMarkers) {
                        return@mapNotNull null
                    }
                    val pattern =
                        Regex("""(^|[^\\p{L}\\p{N}])${Regex.escape(marker)}([^\\p{L}\\p{N}]|$)""")
                    val match = pattern.find(text) ?: return@mapNotNull null
                    match.range.first to RuleMatch(rule.intent, rule.risk, marker)
                }
            }
        return candidates.minByOrNull { it.first }?.second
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
