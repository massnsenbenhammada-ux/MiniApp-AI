package com.massnsenbenhammada.minappai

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
    EXCHANGE("استبدال"),
    CLAIM_REWARD("استلام مكافأة"),
    ACTIVATE("تفعيل"),
    CHECK_IN("تسجيل الحضور"),
    DELETE("حذف"),
    SHARE("مشاركة"),
    CANCEL("إلغاء"),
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

enum class SemanticLanguage(
    val label: String,
) {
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

internal data class IntentRule(
    val intent: SemanticIntent,
    val risk: SemanticRisk,
    val markers: List<String>,
)

internal data class NormalizedIntentRule(
    val intent: SemanticIntent,
    val risk: SemanticRisk,
    val markers: List<String>,
)

internal data class RuleMatch(
    val intent: SemanticIntent,
    val risk: SemanticRisk,
    val marker: String,
)

internal data class ContextEvidence(
    val supportsIntent: Boolean,
    val conflictsWithIntent: Boolean,
)
