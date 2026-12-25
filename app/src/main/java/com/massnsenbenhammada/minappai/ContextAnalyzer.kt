package com.massnsenbenhammada.minappai

internal object ContextAnalyzer {
    private const val UNKNOWN_ROLE_CONFIDENCE = 0.08f
    private const val KNOWN_ROLE_CONFIDENCE = 0.16f
    private const val EMPTY_TEXT_CONFIDENCE = 0.0f
    private const val NON_EMPTY_TEXT_CONFIDENCE = 0.06f
    private const val MAX_UNKNOWN_CONFIDENCE = 0.3f
    private const val WORD_CONFIDENCE_WEIGHT = 0.035f
    private const val MAX_EVIDENCE_WORDS = 3
    private const val BUTTON_ROLE_WEIGHT = 0.12f
    private const val INPUT_ROLE_WEIGHT = 0.04f
    private const val TEXT_ROLE_WEIGHT = 0.07f
    private const val CONTEXT_CONFIDENCE_WEIGHT = 0.12f
    private const val CONFLICT_CONFIDENCE_PENALTY = 0.18f
    private const val CLICK_CONFIDENCE_WEIGHT = 0.04f
    private const val BASE_CONFIDENCE = 0.58f
    private const val MIN_CONFIDENCE = 0.05f
    private const val MAX_CONFIDENCE = 0.95f
    private val whitespaceRegex = Regex("""\\s+""")

    fun analyzeContext(
        contextText: String,
        intent: SemanticIntent,
    ): ContextEvidence {
        var supportsIntent = false
        var conflictsWithIntent = false
        for (rule in SemanticLexicon.normalizedIntentRules) {
            val hasMarker =
                rule.markers.any { SemanticTextNormalizer.containsPhrase(contextText, it) }
            if (hasMarker) {
                if (rule.intent == intent) {
                    supportsIntent = true
                } else {
                    conflictsWithIntent = true
                }
            }
        }
        return ContextEvidence(supportsIntent, conflictsWithIntent)
    }

    fun buildEvidence(
        marker: String?,
        role: SemanticRole,
        element: InspectionElement,
        context: ContextEvidence,
    ): String =
        buildList {
            if (marker != null) add("مطابقة فعل ظاهر: $marker")
            if (element.sectionTitle.isNotBlank()) {
                add("عنوان القسم: ${element.sectionTitle}")
            }
            if (element.sectionDescription.isNotBlank()) {
                add("وصف القسم: ${element.sectionDescription}")
            }
            if (context.supportsIntent) add("السياق يؤيد تصنيف الفعل")
            if (context.conflictsWithIntent) add("تعارض بين الفعل والسياق")
            if (role != SemanticRole.UNKNOWN) add("نوع العنصر: ${element.type}")
            if (element.clickable) {
                add("Android يحدد العنصر قابلاً للنقر")
            } else {
                add("Android لا يحدد العنصر قابلاً للنقر")
            }
            if (marker == null) add("لا توجد مطابقة فعل معروفة؛ لم تُخترع وظيفة")
        }.joinToString("؛ ")

    fun calculateConfidence(
        marker: String?,
        role: SemanticRole,
        element: InspectionElement,
        context: ContextEvidence,
    ): Float {
        if (marker == null) {
            val roleEvidence =
                if (role == SemanticRole.UNKNOWN) {
                    UNKNOWN_ROLE_CONFIDENCE
                } else {
                    KNOWN_ROLE_CONFIDENCE
                }
            val textEvidence =
                if (element.text.isBlank()) EMPTY_TEXT_CONFIDENCE else NON_EMPTY_TEXT_CONFIDENCE
            return (roleEvidence + textEvidence).coerceIn(0.0f, MAX_UNKNOWN_CONFIDENCE)
        }

        val wordEvidence =
            marker.split(Regex("""\s+""")).size.coerceAtMost(MAX_EVIDENCE_WORDS) *
                WORD_CONFIDENCE_WEIGHT
        val roleEvidence =
            when (role) {
                SemanticRole.BUTTON, SemanticRole.LINK -> BUTTON_ROLE_WEIGHT
                SemanticRole.CHECKABLE, SemanticRole.INPUT -> INPUT_ROLE_WEIGHT
                SemanticRole.TEXT -> TEXT_ROLE_WEIGHT
                SemanticRole.UNKNOWN -> 0.0f
            }
        val contextEvidence =
            if (context.supportsIntent) CONTEXT_CONFIDENCE_WEIGHT else 0.0f
        val conflictPenalty =
            if (context.conflictsWithIntent) CONFLICT_CONFIDENCE_PENALTY else 0.0f
        val clickEvidence =
            if (element.clickable) CLICK_CONFIDENCE_WEIGHT else 0.0f

        return (
            BASE_CONFIDENCE + wordEvidence + roleEvidence + contextEvidence +
                clickEvidence - conflictPenalty
        ).coerceIn(MIN_CONFIDENCE, MAX_CONFIDENCE)
    }
}
