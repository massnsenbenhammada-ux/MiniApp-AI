package com.massnsenbenhammada.minappai

import java.util.Locale

enum class SemanticRole(
    val label: String,
) {
    BUTTON("زر"),
    LINK("رابط"),
    INPUT("حقل إدخال"),
    CHECKABLE("عنصر اختيار"),
    TEXT("نص"),
    UNKNOWN("غير محدد"),
}

enum class SemanticIntent(
    val label: String,
) {
    NAVIGATE("تنقّل"),
    SEARCH("بحث"),
    AUTHENTICATE("مصادقة"),
    SUBMIT("إرسال أو تأكيد"),
    PURCHASE("شراء"),
    TRANSFER("تحويل أو سحب"),
    DELETE("حذف"),
    SHARE("مشاركة"),
    BACK("رجوع"),
    CLOSE("إغلاق"),
    REFRESH("تحديث"),
    DISPLAY("عرض معلومات"),
    UNKNOWN("غير معروف"),
}

enum class SemanticRisk(
    val label: String,
) {
    LOW("منخفض"),
    REVIEW_REQUIRED("يتطلب مراجعة وموافقة"),
}

data class SemanticInterpretation(
    val role: SemanticRole,
    val intent: SemanticIntent,
    val risk: SemanticRisk,
    val confidence: Float,
    val evidence: String,
)

object SemanticUnderstanding {
    private const val MATCH_CONFIDENCE = 0.78f
    private const val ROLE_CONFIDENCE = 0.55f
    private const val LABEL_CONFIDENCE = 0.45f

    private data class IntentRule(
        val intent: SemanticIntent,
        val risk: SemanticRisk,
        val markers: List<String>,
    )

    private val intentRules =
        listOf(
            IntentRule(
                SemanticIntent.DELETE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("delete", "remove", "supprimer", "effacer", "حذف", "إزالة", "مسح"),
            ),
            IntentRule(
                SemanticIntent.TRANSFER,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("transfer", "withdraw", "send money", "transférer", "transferer", "retirer", "retrait", "تحويل", "سحب", "إرسال الأموال"),
            ),
            IntentRule(
                SemanticIntent.PURCHASE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("buy", "purchase", "pay", "checkout", "acheter", "achat", "payer", "paiement", "commander", "شراء", "ادفع", "الدفع", "اشتر"),
            ),
            IntentRule(
                SemanticIntent.SHARE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("share", "publish", "post", "partager", "publier", "مشاركة", "نشر"),
            ),
            IntentRule(
                SemanticIntent.AUTHENTICATE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf(
                    "sign in",
                    "log in",
                    "login",
                    "password",
                    "verify",
                    "se connecter",
                    "connexion",
                    "vérifier",
                    "verifier",
                    "authentifier",
                    "mot de passe",
                    "code de vérification",
                    "تسجيل الدخول",
                    "كلمة المرور",
                    "تحقق",
                ),
            ),
            IntentRule(
                SemanticIntent.SEARCH,
                SemanticRisk.LOW,
                listOf("search", "find", "rechercher", "chercher", "recherche", "بحث", "ابحث"),
            ),
            IntentRule(
                SemanticIntent.BACK,
                SemanticRisk.LOW,
                listOf("back", "retour", "précédent", "precedent", "رجوع", "عودة"),
            ),
            IntentRule(
                SemanticIntent.CLOSE,
                SemanticRisk.LOW,
                listOf("close", "cancel", "fermer", "إغلاق", "غلق", "إلغاء"),
            ),
            IntentRule(
                SemanticIntent.REFRESH,
                SemanticRisk.LOW,
                listOf("refresh", "reload", "تحديث", "إعادة التحميل"),
            ),
            IntentRule(
                SemanticIntent.SUBMIT,
                SemanticRisk.LOW,
                listOf("submit", "continue", "confirm", "next", "valider", "continuer", "confirmer", "suivant", "soumettre", "إرسال", "متابعة", "تأكيد", "التالي"),
            ),
            IntentRule(
                SemanticIntent.NAVIGATE,
                SemanticRisk.LOW,
                listOf("open", "view", "go to", "ouvrir", "accéder", "acceder", "consulter", "فتح", "عرض", "انتقل"),
            ),
        )

    fun interpret(element: InspectionElement): SemanticInterpretation {
        val normalizedText = element.text.lowercase(Locale.ROOT).trim()
        val normalizedType = element.type.lowercase(Locale.ROOT)
        val role = classifyRole(normalizedType, element.clickable)
        val matchedRule =
            intentRules.firstOrNull { rule ->
                rule.markers.any { marker -> normalizedText.contains(marker) }
            }

        val intent =
            matchedRule?.intent ?: if (normalizedText.isBlank()) {
                SemanticIntent.UNKNOWN
            } else {
                SemanticIntent.DISPLAY
            }
        val confidence =
            when {
                matchedRule != null -> MATCH_CONFIDENCE
                role != SemanticRole.UNKNOWN -> ROLE_CONFIDENCE
                normalizedText.isNotBlank() -> LABEL_CONFIDENCE
                else -> 0.0f
            }
        val evidence =
            if (matchedRule == null) {
                "تصنيف أولي من نوع العنصر فقط؛ لم تُطابق عبارة دلالية."
            } else {
                "مطابقة نصية لعبارة ظاهرة: " + matchedRule.markers.first { marker -> normalizedText.contains(marker) }
            }

        return SemanticInterpretation(
            role = role,
            intent = intent,
            risk = matchedRule?.risk ?: SemanticRisk.LOW,
            confidence = confidence,
            evidence = evidence,
        )
    }

    private fun classifyRole(
        type: String,
        clickable: Boolean,
    ): SemanticRole =
        when {
            type.contains("edittext") || type.contains("textfield") -> SemanticRole.INPUT
            type.contains("checkbox") ||
                type.contains("switch") ||
                type.contains("radiobutton") -> SemanticRole.CHECKABLE
            type.contains("button") -> SemanticRole.BUTTON
            clickable && (type.contains("textview") || type.contains("link")) -> SemanticRole.LINK
            clickable -> SemanticRole.BUTTON
            type.contains("textview") || type.contains("text") -> SemanticRole.TEXT
            else -> SemanticRole.UNKNOWN
        }
}
