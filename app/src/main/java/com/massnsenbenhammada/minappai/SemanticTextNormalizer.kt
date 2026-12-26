package com.massnsenbenhammada.minappai

import java.text.Normalizer
import java.util.Locale

internal object SemanticTextNormalizer {
    private val whitespaceRegex = Regex("""\s+""")
    private val combiningMarksRegex = Regex("""\p{Mn}+""")
    private val arabicDiacriticsRegex = Regex("""[\u064B-\u065F\u0670]""")

    fun normalize(value: String): String =
        Normalizer
            .normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(combiningMarksRegex, "")
            .replace('ـ', ' ')
            .replace(arabicDiacriticsRegex, "")
            .replace(Regex("""['’ʼ]"""), " ")
            .replace(whitespaceRegex, " ")
            .trim()

    fun containsPhrase(
        text: String,
        phrase: String,
    ): Boolean {
        if (text.isBlank() || phrase.isBlank()) return false
        val pattern = Regex("""(^|[^\p{L}\p{N}])${Regex.escape(phrase)}([^\p{L}\p{N}]|$)""")
        return pattern.containsMatchIn(text)
    }
}
