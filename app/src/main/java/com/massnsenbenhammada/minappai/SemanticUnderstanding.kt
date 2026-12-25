package com.massnsenbenhammada.minappai

import java.text.Normalizer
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

object SemanticUnderstanding {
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

    private val whitespaceRegex = Regex("""\s+""")
    private val combiningMarksRegex = Regex("""\p{Mn}+""")
    private val arabicDiacriticsRegex = Regex("""[\u064B-\u065F\u0670]""")

    private data class IntentRule(
        val intent: SemanticIntent,
        val risk: SemanticRisk,
        val markers: List<String>,
    )

    private data class NormalizedIntentRule(
        val intent: SemanticIntent,
        val risk: SemanticRisk,
        val markers: List<String>,
    )

    private data class RuleMatch(
        val intent: SemanticIntent,
        val risk: SemanticRisk,
        val marker: String,
    )

    private data class ContextEvidence(
        val supportsIntent: Boolean,
        val conflictsWithIntent: Boolean,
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
                listOf(
                    "transfer",
                    "withdraw",
                    "send money",
                    "transférer",
                    "transferer",
                    "retirer",
                    "retrait",
                    "تحويل",
                    "سحب",
                    "إرسال الأموال",
                ),
            ),
            IntentRule(
                SemanticIntent.EXCHANGE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf(
                    "exchange",
                    "swap",
                    "convert",
                    "echanger",
                    "echange",
                    "echanges",
                    "echangez",
                    "echangent",
                    "convertir",
                    "echanger des pieces",
                    "pieces → cadeaux",
                    "pieces -> cadeaux",
                    "pièces → cadeaux",
                    "coins → gifts",
                    "coins to gifts",
                    "pieces to gifts",
                    "استبدال",
                    "تبادل",
                    "تحويل العملات",
                ),
            ),
            IntentRule(
                SemanticIntent.PURCHASE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf(
                    "buy",
                    "purchase",
                    "pay",
                    "checkout",
                    "acheter",
                    "achat",
                    "payer",
                    "paiement",
                    "commander",
                    "شراء",
                    "ادفع",
                    "الدفع",
                    "اشتر",
                ),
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
                SemanticIntent.CANCEL,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("cancel", "annuler", "إلغاء"),
            ),
            IntentRule(
                SemanticIntent.CLOSE,
                SemanticRisk.LOW,
                listOf("close", "fermer", "إغلاق", "غلق"),
            ),
            IntentRule(
                SemanticIntent.REFRESH,
                SemanticRisk.LOW,
                listOf("refresh", "reload", "actualiser", "rafraîchir", "تحديث", "إعادة التحميل"),
            ),
            IntentRule(
                SemanticIntent.SUBMIT,
                SemanticRisk.LOW,
                listOf(
                    "submit",
                    "continue",
                    "confirm",
                    "next",
                    "valider",
                    "continuer",
                    "confirmer",
                    "suivant",
                    "soumettre",
                    "إرسال",
                    "متابعة",
                    "تأكيد",
                    "التالي",
                ),
            ),
            IntentRule(
                SemanticIntent.CLAIM_REWARD,
                SemanticRisk.LOW,
                listOf(
                    "claim reward",
                    "collect reward",
                    "get reward",
                    "claim",
                    "collect",
                    "redeem reward",
                    "recuperer",
                    "recupere",
                    "recuperes",
                    "recuperez",
                    "reclamer",
                    "reclamez",
                    "collecter",
                    "collectez",
                    "obtenir la recompense",
                    "استلم المكافأة",
                    "استلام المكافأة",
                    "احصل على المكافأة",
                    "اجمع المكافأة",
                ),
            ),
            IntentRule(
                SemanticIntent.ACTIVATE,
                SemanticRisk.REVIEW_REQUIRED,
                listOf("activate", "enable", "activer", "activer le code", "تفعيل", "فعّل"),
            ),
            IntentRule(
                SemanticIntent.CHECK_IN,
                SemanticRisk.LOW,
                listOf(
                    "check in",
                    "check-in",
                    "daily check-in",
                    "pointer",
                    "pointage",
                    "marquer ma presence",
                    "تسجيل الحضور",
                    "سجل حضورك",
                ),
            ),
            IntentRule(
                SemanticIntent.NAVIGATE,
                SemanticRisk.LOW,
                listOf(
                    "open",
                    "view",
                    "go to",
                    "ouvrir",
                    "accéder",
                    "acceder",
                    "consulter",
                    "فتح",
                    "عرض",
                    "انتقل",
                    "shop",
                    "store",
                    "tasks",
                    "task",
                    "menu",
                    "home",
                    "profile",
                    "settings",
                    "boutique",
                    "magasin",
                    "taches",
                    "missions",
                    "accueil",
                    "profil",
                    "parametres",
                    "reglages",
                    "bonus quotidien",
                    "daily bonus",
                    "daily reward",
                    "recompense quotidienne",
                    "pass saisonnier",
                    "season pass",
                    "taches video",
                    "video tasks",
                    "distribution de ton",
                    "concours de parrainage",
                    "tirage au sort",
                    "tirages au sort",
                    "tirage d etoiles",
                    "ton giveaway",
                    "referral contest",
                    "referral program",
                    "توزيع تون",
                    "مسابقة الإحالة",
                    "برنامج الإحالة",
                    "المتجر",
                    "المهام",
                    "القائمة",
                    "الرئيسية",
                    "الإعدادات",
                    "الاعدادات",
                    "الملف الشخصي",
                ),
            ),
        )

    private val normalizedIntentRules =
        intentRules.map { rule ->
            NormalizedIntentRule(
                intent = rule.intent,
                risk = rule.risk,
                markers = rule.markers.map(::normalize),
            )
        }

    private val clickableDestinationMarkers =
        setOf(
            "shop",
            "store",
            "tasks",
            "task",
            "menu",
            "home",
            "profile",
            "settings",
            "boutique",
            "magasin",
            "taches",
            "missions",
            "accueil",
            "profil",
            "parametres",
            "reglages",
            "bonus quotidien",
            "daily bonus",
            "daily reward",
            "recompense quotidienne",
            "pass saisonnier",
            "season pass",
            "taches video",
            "video tasks",
            "distribution de ton",
            "concours de parrainage",
            "tirages au sort",
            "tirage d etoiles",
            "ton giveaway",
            "referral contest",
            "referral program",
            "توزيع تون",
            "مسابقة الإحالة",
            "برنامج الإحالة",
            "المتجر",
            "المهام",
            "القائمة",
            "الرئيسية",
            "الإعدادات",
            "الاعدادات",
            "الملف الشخصي",
        ).mapTo(mutableSetOf(), ::normalize)

    private val frenchMarkers =
        setOf(
            "supprimer",
            "effacer",
            "transférer",
            "transferer",
            "retirer",
            "retrait",
            "acheter",
            "achat",
            "payer",
            "paiement",
            "commander",
            "partager",
            "publier",
            "se connecter",
            "connexion",
            "vérifier",
            "verifier",
            "authentifier",
            "mot de passe",
            "code de vérification",
            "rechercher",
            "chercher",
            "recherche",
            "retour",
            "précédent",
            "precedent",
            "annuler",
            "fermer",
            "actualiser",
            "rafraîchir",
            "valider",
            "continuer",
            "confirmer",
            "suivant",
            "soumettre",
            "ouvrir",
            "accéder",
            "acceder",
            "consulter",
            "echanger",
            "echange",
            "echanges",
            "echangez",
            "echangent",
            "convertir",
            "recuperer",
            "recupere",
            "recuperes",
            "recuperez",
            "reclamer",
            "reclamez",
            "collecter",
            "collectez",
            "boutique",
            "magasin",
            "taches",
            "missions",
            "accueil",
            "profil",
            "parametres",
            "reglages",
            "bonus quotidien",
            "recompense quotidienne",
            "pass saisonnier",
            "cadeaux",
            "distribution de ton",
            "concours de parrainage",
            "gagner",
            "offres",
            "vitrine",
            "jeux",
            "applications",
            "sondages",
            "vous avez",
            "les moderateurs",
            "publient",
            "publicitez",
            "nouveaux codes",
            "notre groupe",
            "dans notre groupe",
            "taches quotidiennes",
            "regardez une publicite",
            "publicite",
            "aujourd hui",
            "chaque semaine",
            "clics illimites",
            "illimites",
            "etoiles",
            "cadeaux",
            "tirages",
            "au sort",
            "activer",
        ).mapTo(mutableSetOf(), ::normalize)

    private val englishMarkers =
        setOf(
            "the",
            "and",
            "you",
            "your",
            "click",
            "watch",
            "today",
            "earn",
            "gold",
            "tasks",
            "invite",
            "friends",
            "daily",
            "reward",
            "claim",
            "open",
            "view",
            "ads",
            "advertisement",
            "complete",
            "get",
            "settings",
            "profile",
            "available",
        ).mapTo(mutableSetOf(), ::normalize)

    fun interpret(element: InspectionElement): SemanticInterpretation {
        val normalizedText = normalize(element.text)
        val role = classifyRole(element.type.lowercase(Locale.ROOT), element.clickable)
        val match = findIntentMatch(normalizedText, element.clickable)
        val intent = resolveIntent(match, normalizedText, element, role)
        val contextText = normalize(element.sectionTitle + " " + element.sectionDescription)
        val context = analyzeContext(contextText, intent)
        val language =
            match?.marker?.let(::detectLanguage)
                ?: detectLanguage(normalizedText).takeUnless { it == SemanticLanguage.UNKNOWN }
                ?: detectLanguage(normalize(element.sectionTitle + " " + element.sectionDescription))

        return SemanticInterpretation(
            role = role,
            intent = intent,
            risk = match?.risk ?: SemanticRisk.LOW,
            confidence = calculateConfidence(match?.marker, role, element, context),
            evidence = buildEvidence(match?.marker, role, element, context),
            language = language,
        )
    }

    private fun findIntentMatch(
        text: String,
        clickable: Boolean,
    ): RuleMatch? {
        for (rule in normalizedIntentRules) {
            val marker = rule.markers.firstOrNull { containsPhrase(text, it) }
            if (marker != null) {
                if (!clickable && marker in clickableDestinationMarkers) continue
                return RuleMatch(rule.intent, rule.risk, marker)
            }
        }
        return null
    }

    private fun resolveIntent(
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

    private fun analyzeContext(
        contextText: String,
        intent: SemanticIntent,
    ): ContextEvidence {
        var supportsIntent = false
        var conflictsWithIntent = false
        for (rule in normalizedIntentRules) {
            val hasMarker = rule.markers.any { containsPhrase(contextText, it) }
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

    private fun buildEvidence(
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

    private fun calculateConfidence(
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
            marker.split(whitespaceRegex).size.coerceAtMost(MAX_EVIDENCE_WORDS) *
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

    private fun detectLanguage(value: String): SemanticLanguage {
        if (value.isBlank()) return SemanticLanguage.UNKNOWN
        val hasArabic = value.any { it in '\u0600'..'\u06FF' }
        val hasLatin = value.any { it in 'a'..'z' }
        val frenchScore = frenchMarkers.count { containsPhrase(value, it) }
        val englishScore = englishMarkers.count { containsPhrase(value, it) }
        return when {
            hasArabic && hasLatin -> SemanticLanguage.MIXED
            hasArabic -> SemanticLanguage.ARABIC
            frenchScore > 0 && englishScore > 0 -> SemanticLanguage.MIXED
            frenchScore > englishScore -> SemanticLanguage.FRENCH
            englishScore > frenchScore -> SemanticLanguage.ENGLISH
            else -> SemanticLanguage.UNKNOWN
        }
    }

    private fun normalize(value: String): String =
        Normalizer
            .normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(combiningMarksRegex, "")
            .replace('ـ', ' ')
            .replace(arabicDiacriticsRegex, "")
            .replace(whitespaceRegex, " ")
            .trim()

    private fun containsPhrase(
        text: String,
        phrase: String,
    ): Boolean {
        if (text.isBlank() || phrase.isBlank()) return false
        val pattern = Regex("""(^|[^\p{L}\p{N}])${Regex.escape(phrase)}([^\p{L}\p{N}]|$)""")
        return pattern.containsMatchIn(text)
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
            clickable && (type.contains("textview") || type.contains("link")) ->
                SemanticRole.LINK
            clickable -> SemanticRole.BUTTON
            type.contains("textview") || type.contains("text") -> SemanticRole.TEXT
            else -> SemanticRole.UNKNOWN
        }
}
