package com.massnsenbenhammada.minappai

import java.text.Normalizer
import java.util.Locale

enum class SemanticRole(val label: String) {
    BUTTON("زر"),
    LINK("رابط"),
    INPUT("حقل إدخال"),
    CHECKABLE("عنصر اختيار"),
    TEXT("نص"),
    UNKNOWN("غير محدد"),
}

enum class SemanticIntent(val label: String) {
    NAVIGATE("تنقّل"),
    SEARCH("بحث"),
    AUTHENTICATE("مصادقة"),
    SUBMIT("إرسال أو تأكيد"),
    PURCHASE("شراء"),
    TRANSFER("تحويل أو سحب"),
    DELETE("حذف"),
    SHARE("مشاركة"),
    CANCEL("إلغاء"),
    BACK("رجوع"),
    CLOSE("إغلاق"),
    REFRESH("تحديث"),
    DISPLAY("عرض معلومات"),
    UNKNOWN("غير معروف"),
}

enum class SemanticRisk(val label: String) {
    LOW("منخفض"),
    REVIEW_REQUIRED("يتطلب مراجعة وموافقة"),
}

enum class SemanticLanguage(val label: String) {
    ARABIC("العربية"),
    FRENCH("الفرنسية"),
    ENGLISH("الإنجليزية"),
    MIXED("مختلط"),
    UNKNOWN("غير محدد"),
}

data class SemanticInterpretation(
    val role: SemanticRole,
    val intent: SemanticIntent,
    val risk: SemanticRisk,
    val confidence: Float,
    val evidence: String,
    val language: SemanticLanguage,
)

object SemanticUnderstanding {
    private data class IntentRule(
        val intent: SemanticIntent,
        val risk: SemanticRisk,
        val markers: List<String>,
    )

    private val intentRules =
        listOf(
            IntentRule(SemanticIntent.DELETE, SemanticRisk.REVIEW_REQUIRED, listOf("delete", "remove", "supprimer", "effacer", "حذف", "إزالة", "مسح")),
            IntentRule(SemanticIntent.TRANSFER, SemanticRisk.REVIEW_REQUIRED, listOf("transfer", "withdraw", "send money", "transférer", "transferer", "retirer", "retrait", "تحويل", "سحب", "إرسال الأموال")),
            IntentRule(SemanticIntent.PURCHASE, SemanticRisk.REVIEW_REQUIRED, listOf("buy", "purchase", "pay", "checkout", "acheter", "achat", "payer", "paiement", "commander", "شراء", "ادفع", "الدفع", "اشتر")),
            IntentRule(SemanticIntent.SHARE, SemanticRisk.REVIEW_REQUIRED, listOf("share", "publish", "post", "partager", "publier", "مشاركة", "نشر")),
            IntentRule(
                SemanticIntent.AUTHENTICATE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("sign in", "log in", "login", "password", "verify", "se connecter", "connexion", "vérifier", "verifier", "authentifier", "mot de passe", "code de vérification", "تسجيل الدخول", "كلمة المرور", "تحقق"),
            ),
            IntentRule(SemanticIntent.SEARCH, SemanticRisk.LOW, listOf("search", "find", "rechercher", "chercher", "recherche", "بحث", "ابحث")),
            IntentRule(SemanticIntent.BACK, SemanticRisk.LOW, listOf("back", "retour", "précédent", "precedent", "رجوع", "عودة")),
            IntentRule(SemanticIntent.CANCEL, SemanticRisk.REVIEW_REQUIRED, listOf("cancel", "annuler", "إلغاء")),
            IntentRule(SemanticIntent.CLOSE, SemanticRisk.LOW, listOf("close", "fermer", "إغلاق", "غلق")),
            IntentRule(SemanticIntent.REFRESH, SemanticRisk.LOW, listOf("refresh", "reload", "actualiser", "rafraîchir", "تحديث", "إعادة التحميل")),
            IntentRule(SemanticIntent.SUBMIT, SemanticRisk.LOW, listOf("submit", "continue", "confirm", "next", "valider", "continuer", "confirmer", "suivant", "soumettre", "إرسال", "متابعة", "تأكيد", "التالي")),
            IntentRule(SemanticIntent.NAVIGATE, SemanticRisk.LOW, listOf("open", "view", "go to", "ouvrir", "accéder", "acceder", "consulter", "فتح", "عرض", "انتقل")),
        )

    private val frenchMarkers =
        setOf("supprimer", "effacer", "transférer", "transferer", "retirer", "retrait", "acheter", "achat", "payer", "paiement", "commander", "partager", "publier", "se connecter", "connexion", "vérifier", "verifier", "authentifier", "mot de passe", "code de vérification", "rechercher", "chercher", "recherche", "retour", "précédent", "precedent", "annuler", "fermer", "actualiser", "rafraîchir", "valider", "continuer", "confirmer", "suivant", "soumettre", "ouvrir", "accéder", "acceder", "consulter")

    fun interpret(element: InspectionElement): SemanticInterpretation {
        val normalizedText = normalize(element.text)
        val normalizedType = element.type.lowercase(Locale.ROOT)
        val role = classifyRole(normalizedType, element.clickable)
        val matched =
            intentRules
                .flatMap { rule -> rule.markers.map { marker -> rule to normalize(marker) } }
                .firstOrNull { (_, marker) -> containsPhrase(normalizedText, marker) }

        val intent =
            matched?.first?.intent ?: when {
                normalizedText.isBlank() -> SemanticIntent.UNKNOWN
                element.clickable || role == SemanticRole.BUTTON || role == SemanticRole.LINK ->
                    SemanticIntent.UNKNOWN
                else -> SemanticIntent.DISPLAY
            }
        val marker = matched?.second
        val language = marker?.let(::detectLanguage) ?: detectLanguage(normalizedText)
        val contextText = normalize(element.sectionTitle + " " + element.sectionDescription)
        val contextMatches =
            intentRules
                .flatMap { rule -> rule.markers.map { candidate -> rule to normalize(candidate) } }
                .filter { (_, candidate) -> candidate.isNotBlank() && containsPhrase(contextText, candidate) }
        val matchingContext = contextMatches.any { it.first.intent == intent }
        val conflictingContext = contextMatches.any { it.first.intent != intent }
        val evidence = buildList {
            if (marker != null) add("مطابقة فعل ظاهر: $marker")
            if (element.sectionTitle.isNotBlank()) add("عنوان القسم: ${element.sectionTitle}")
            if (element.sectionDescription.isNotBlank()) add("وصف القسم: ${element.sectionDescription}")
            if (matchingContext) add("السياق يؤيد تصنيف الفعل")
            if (conflictingContext) add("تعارض بين الفعل والسياق")
            if (role != SemanticRole.UNKNOWN) add("نوع العنصر: ${element.type}")
            if (element.clickable) add("Android يحدد العنصر قابلاً للنقر")
            if (marker == null) add("لا توجد مطابقة فعل معروفة؛ لم تُخترع وظيفة")
        }.joinToString("؛ ")

        return SemanticInterpretation(
            role = role,
            intent = intent,
            risk = matched?.first?.risk ?: SemanticRisk.LOW,
            confidence = calculateConfidence(marker, role, element, matchingContext, conflictingContext),
            evidence = evidence,
            language = language,
        )
    }

    private fun calculateConfidence(
        marker: String?,
        role: SemanticRole,
        element: InspectionElement,
        matchingContext: Boolean,
        conflictingContext: Boolean,
    ): Float {
        if (marker == null) {
            val roleEvidence = if (role == SemanticRole.UNKNOWN) 0.08f else 0.16f
            val textEvidence = if (element.text.isBlank()) 0.0f else 0.06f
            return (roleEvidence + textEvidence).coerceIn(0.0f, 0.3f)
        }
        val wordEvidence = marker.split(Regex("\\s+")).size.coerceAtMost(3) * 0.035f
        val roleEvidence =
            when (role) {
                SemanticRole.BUTTON, SemanticRole.LINK -> 0.12f
                SemanticRole.CHECKABLE, SemanticRole.INPUT -> 0.04f
                SemanticRole.TEXT -> 0.07f
                SemanticRole.UNKNOWN -> 0.0f
            }
        val contextEvidence = if (matchingContext) 0.12f else 0.0f
        val conflictPenalty = if (conflictingContext) 0.18f else 0.0f
        val clickEvidence = if (element.clickable) 0.04f else 0.0f
        return (0.58f + wordEvidence + roleEvidence + contextEvidence + clickEvidence - conflictPenalty)
            .coerceIn(0.05f, 0.95f)
    }

    private fun detectLanguage(value: String): SemanticLanguage {
        if (value.isBlank()) return SemanticLanguage.UNKNOWN
        val hasArabic = value.any { it in '\\u0600'..'\\u06FF' }
        val hasLatin = value.any { it in 'a'..'z' }
        val hasFrench = frenchMarkers.any { containsPhrase(value, normalize(it)) }
        return when {
            hasArabic && hasLatin -> SemanticLanguage.MIXED
            hasArabic -> SemanticLanguage.ARABIC
            hasFrench -> SemanticLanguage.FRENCH
            hasLatin -> SemanticLanguage.ENGLISH
            else -> SemanticLanguage.UNKNOWN
        }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace('ـ', ' ')
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun containsPhrase(text: String, phrase: String): Boolean {
        if (text.isBlank() || phrase.isBlank()) return false
        val pattern = Regex("(^|[^\\p{L}\\p{N}])" + Regex.escape(phrase) + "([^\\p{L}\\p{N}]|$)")
        return pattern.containsMatchIn(text)
    }

    private fun classifyRole(type: String, clickable: Boolean): SemanticRole =
        when {
            type.contains("edittext") || type.contains("textfield") -> SemanticRole.INPUT
            type.contains("checkbox") || type.contains("switch") || type.contains("radiobutton") -> SemanticRole.CHECKABLE
            type.contains("button") -> SemanticRole.BUTTON
            clickable && (type.contains("textview") || type.contains("link")) -> SemanticRole.LINK
            clickable -> SemanticRole.BUTTON
            type.contains("textview") || type.contains("text") -> SemanticRole.TEXT
            else -> SemanticRole.UNKNOWN
        }
}
