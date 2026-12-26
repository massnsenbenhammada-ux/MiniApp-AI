package com.massnsenbenhammada.minappai

internal object LanguageDetector {
    fun detectLanguage(value: String): SemanticLanguage {
        if (value.isBlank()) return SemanticLanguage.UNKNOWN
        val hasArabic = value.any { it in '\u0600'..'\u06FF' }
        val hasLatin = value.any { it in 'a'..'z' }
        val frenchScore =
            LanguageLexicon.frenchMarkers.count { SemanticTextNormalizer.containsPhrase(value, it) }
        val englishScore =
            LanguageLexicon.englishMarkers.count { SemanticTextNormalizer.containsPhrase(value, it) }
        return when {
            hasArabic && hasLatin -> SemanticLanguage.MIXED
            hasArabic -> SemanticLanguage.ARABIC
            frenchScore > 0 && englishScore > 0 -> SemanticLanguage.MIXED
            frenchScore > englishScore -> SemanticLanguage.FRENCH
            englishScore > frenchScore -> SemanticLanguage.ENGLISH
            else -> SemanticLanguage.UNKNOWN
        }
    }
}
