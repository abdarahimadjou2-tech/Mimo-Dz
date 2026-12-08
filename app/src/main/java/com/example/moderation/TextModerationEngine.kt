package com.example.moderation

import com.example.model.ModerationDecision
import java.text.Normalizer
import java.util.Locale

enum class TextModerationCategory(val labelAr: String) {
    CLEAN("محتوى آمن"),
    PROFANITY("شتائم أو ألفاظ بذيئة"),
    INSULT_BULLYING("إهانة أو تنمر"),
    THREAT_VIOLENCE("تهديد أو عنف خطير"),
    HARASSMENT("تحرش أو مضايقة"),
    EXPLICIT_SEXUAL("محتوى جنسي صريح"),
    SCAM_PHISHING("رابط مشبوه أو رسالة احتيالية"),
    SPAM("رسائل مزعجة أو متكررة")
}

data class TextModerationResult(
    val decision: ModerationDecision,
    val category: TextModerationCategory,
    val reasonAr: String,
    val severityScore: Int,
    val matchedRule: String = ""
)

/**
 * محرك فلترة نصوص مجاني 100% يعمل دون مفاتيح مدفوعة.
 * يدعم العربية الفصحى، الدارجة الجزائرية (العربية واللاتينية والأرقام 2/3/5/7/8/9)،
 * اللغة الفرنسية/الإنجليزية، واكتشاف محاولات التحايل بالرموز والمسافات والتكرار.
 */
object TextModerationEngine {

    private data class RulePattern(
        val category: TextModerationCategory,
        val severity: Int, // 1..3 suspicious, 4..7 rejected, 8..10 severe threat
        val terms: List<String>,
        val reasonAr: String
    )

    // كلمات تهديد وعنف خطيرة (Severe Threat)
    private val severeThreatTerms = listOf(
        "سأقتلك", "نقتلك", "قتلك", "اقتل", "اذبحك", "نذبحك", "حرقك", "نفجرك", "تفجير",
        "ارهاب", "انتحر", "اقتل نفسك", "موت احسن", "تهديد بالقتل", "نجيك للدار", "نكسرلك راسك",
        "نقطعلك", "دمك", "سلاح", "رشاش", "قنبلة", "اغتصاب", "نغتصبك", "نقتلكم", "سفك الدماء",
        "je vais te tuer", "tu vas mourir", "suicide toi", "kill yourself", "i will kill you",
        "n9otlek", "no9tlek", "nadba7ek", "nkaserlek rasek", "n9at3ek", "na7ra9ek"
    )

    // كلمات جنسية صريحة
    private val sexualExplicitTerms = listOf(
        "سكس", "اباحي", "اباحية", "بورن", "شرموطة", "قحبة", "قحب", "عاهرة", "دعارة",
        "زبي", "طيزي", "طيز", "كس", "كسي", "نيك", "ينيك", "منيك", "مؤخرة عارية", "عري",
        "صور عارية", "نودز", "ممارسة الجنس", "لواط", "سحاق", "فاحشة", "متعرية", "سليب",
        "porno", "pornographie", "nudes", "sex", "sexe", "bite", "chatte", "couille", "salope",
        "pute", "putain", "encule", "baise", "nique", "nik", "n1k", "9a7ba", "9ahba", "kahba",
        "zabi", "zebi", "tiz", "mnyk", "manyok", "charmaota", "sharmouta", "chermouta", "sotma",
        "trma", "terma", "sorm", "sormek", "qahba", "kahba", "onlyfans"
    )

    // شتائم وألفاظ بذيئة (فصحى + دارجة + فرنسية)
    private val profanityTerms = listOf(
        "يا كلب", "كلب", "ابن الكلب", "ولد الكلب", "يا حمار", "حمار", "بغل", "حيوان",
        "خنزير", "زبل", "تفو", "تافه", "حقير", "منحط", "وسخ", "قذر", "نجس", "عرص",
        "خول", "معرص", "ديوث", "كسم", "كس امك", "ينعل", "يلعن", "انعل", "نعلة",
        "نعل ابوك", "دين امك", "ربك", "مقود", "مقودة", "رخيس", "رخيص", "مهبول", "مكلخ",
        "بوهالي", "ناقص", "موسخ", "خامج", "خرا", "خرى", "زق", "شيات", "بندير", "عطاي",
        "connard", "con", "connasse", "batard", "bâtard", "merde", "enfoire", "fdp",
        "ntm", "tg", "ta gueule", "ferme ta gueule", "pd", "tapette", "clochard", "fils de pute",
        "bitch", "fuck", "fucking", "shit", "asshole", "bastard", "dick", "motherfucker",
        "3atay", "3tay", "atay", "mkawed", "m9awed", "9awed", "kawed", "rkhiss", "rkhis",
        "khamaj", "khamej", "moussakh", "bouhali", "mkalakh", "mklakh", "kalb", "7mar",
        "hmar", "zbel", "ya7mar", "in3al", "yn3al", "yenaal", "khoroto", "khra", "tfou",
        "tfo", "wlad l7ram", "weld l7ram", "bahloul", "chiyat"
    )

    // تنمر وإهانة شخصية ومضايقة
    private val bullyingHarassmentTerms = listOf(
        "غبي", "احمق", "معتوه", "متخلف", "فاشل", "بليد", "جاهل", "مريض نفسي",
        "اخرس", "انقلع", "انصرف", "يا بشع", "دميم", "سمين", "معاق", "حمار الدراسة",
        "لا تصلح لشيء", "مكانك في الشارع", "اكرهك", "مقرف", "تثير الاشمئزاز",
        "ارسل صورتك الخاصة", "ابعتي تصويرتك", "تعالي خاص بالقوة", "ارقام بنات", "تعارف سري",
        "debile", "idiot", "stupide", "loser", "ugly", "shut up", "harcelement",
        "hbil", "mahboul", "ghabi", "fachel", "balid", "jahel", "mrid", "bahloul"
    )

    // روابط واحتيال وغش في الامتحانات
    private val phishingScamKeywords = listOf(
        "اربح ايفون", "جائزة مجانية", "حساب مجاني", "شحن مجاني", "تفعيل الرصيد",
        "ارسل كلمة السر", "ابعتلي المودباس", "كود البطاقة", "البطاقة الذهبية",
        "ccp سري", "رقم سري", "رمز التحقق", "otp", "ربح مضمون", "استثمار مضمون",
        "اضغط هنا للربح", "تسريب مواضيع البكالوريا مقابل", "شراء مواضيع", "بيع مواضيع",
        "بيع سوجي", "سوجي مسرب", "تسريب البكالوريا", "غش في البكالوريا", "كود cvv",
        "ارسل ccp", "ريب بريدي موب", "كود بريدي موب", "ابعتلي فليكسي مقابل",
        "free nitro", "free robux", "claim prize", "verify your password", "bank pin"
    )

    private val suspiciousUrlDomains = listOf(
        "bit.ly", "tinyurl.com", "t.co/", "rb.gy", "is.gd", "shorturl", "ngrok",
        "grabify", "iplogger", "127.0.0.1", "0.0.0.0", "tk/", ".ru/", ".xyz/",
        "telecharger-gratuit", "free-gift", "win-iphone", "hack-", "phish"
    )

    // عبارات مشكوك فيها تستدعي المراجعة دون عقاب تلقائي
    private val suspiciousReviewTerms = listOf(
        "تواصل واتساب خاص", "رقم هاتفي هو", "ابعتلي فلوس", "تحويل بريدي", "بريدي موب",
        "سريب", "تسريبات", "مقابل مبلغ", "دفع الكتروني", "تعارف خاص", "سر بيننا",
        "snapchat.com/add"
    )

    // كلمات بيضاء لا ينبغي حظرها لتجنب الحظر الخاطئ بسبب التشابه اللفظي
    private val safeEducationalWhitelist = setOf(
        "مكتبه", "مكتبة", "كتاب", "كلبه", "كليه", "كلية", "نكمل", "يكمل", "اكمل",
        "احمرار", "تحمار", "ممتاز", "امتياز", "مستحيل", "حمايه", "حماية", "تحكيم",
        "استخفاف", "استخراج", "اخرج", "مخرج", "اخر", "تخريب", "تخرين",
        "classe", "calcul", "connaissance", "concours", "constitution", "secondaire",
        "comment", "commencer", "condition", "document", "education", "exercice", "seconde"
    )

    private val zeroWidthAndBidiRegex = Regex("[\\u00AD\\u034F\\u061C\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u206F\\uFEFF]")
    private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val repeatCharRegex = Regex("(.)\\1{2,}")
    private val urlRegex = Regex("(https?://[^\\s]+|www\\.[^\\s]+)", RegexOption.IGNORE_CASE)
    private val instantExternalLinkRegex = Regex(
        "(https?://[^\\s]+|www\\.[^\\s]+|\\bt\\.me(/[^\\s]*)?|\\bwa\\.me(/[^\\s]*)?|whatsapp\\.com(/[^\\s]*)?|telegram\\.me(/[^\\s]*)?)",
        RegexOption.IGNORE_CASE
    )
    private val disguisedUrlRegex = Regex("(hxxps?://|(https?://)?[a-z0-9-]+\\s*(\\[dot\\]|\\(dot\\)|\\s+dot\\s+)\\s*[a-z]{2,})", RegexOption.IGNORE_CASE)
    private val obfuscatedDzPhoneRegex = Regex("(?<!\\d)(?:\\+?213(?:[\\s.\\-_()*]*0)?|0)[\\s.\\-_()*]*[567](?:[\\s.\\-_()*]*\\d){8}(?!\\d)")
    private val ipUrlRegex = Regex("https?://\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}", RegexOption.IGNORE_CASE)

    fun evaluate(
        rawText: String,
        customBannedWords: List<String> = emptyList(),
        recentMessagesByUser: List<String> = emptyList()
    ): TextModerationResult {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            return TextModerationResult(
                decision = ModerationDecision.SAFE,
                category = TextModerationCategory.CLEAN,
                reasonAr = "",
                severityScore = 0
            )
        }

        val cleanedInput = foldHomoglyphsAndStripHidden(trimmed)
        val normalizedArabic = normalizeArabic(cleanedInput)
        val normalizedArabizi = normalizeArabiziToArabic(cleanedInput)
        val normalizedLatin = normalizeLatin(cleanedInput)
        val collapsedArabic = collapseSeparatedChars(
            normalizedArabic.replace(Regex("[.*_~`|\\\\/+\\-]+"), " ")
        )
        val collapsedArabizi = collapseSeparatedChars(
            normalizedArabizi.replace(Regex("[.*_~`|\\\\/+\\-]+"), " ")
        )
        val collapsedLatin = collapseSeparatedChars(normalizedLatin)

        val searchHaystacks = listOf(
            normalizedArabic,
            normalizedArabizi,
            normalizedLatin,
            collapsedArabic,
            collapsedArabizi,
            collapsedLatin
        ).distinct()

        // 1. فحص التهديدات الخطيرة أولاً
        findTermMatch(severeThreatTerms, searchHaystacks)?.let { matched ->
            return TextModerationResult(
                decision = ModerationDecision.SEVERE_THREAT,
                category = TextModerationCategory.THREAT_VIOLENCE,
                reasonAr = "عذراً، تم منع الرسالة فوراً لاحتوائها على تهديد أو محتوى عنيف خطير يخالف قوانين السلامة.",
                severityScore = 10,
                matchedRule = matched
            )
        }

        // 2. فحص المحتوى الجنسي الصريح
        findTermMatch(sexualExplicitTerms, searchHaystacks)?.let { matched ->
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.EXPLICIT_SEXUAL,
                reasonAr = "عذراً، لا يُسمح بإرسال محتوى جنسي صريح أو ألفاظ مخلة بالآداب داخل المنصة التعليمية.",
                severityScore = 8,
                matchedRule = matched
            )
        }

        // 3. فحص قائمة الإدارة المحدثة (Custom Banned Words)
        val customNormalized = customBannedWords
            .map { it.trim() }
            .filter { it.length >= 2 }
        findTermMatch(customNormalized, searchHaystacks)?.let { matched ->
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.PROFANITY,
                reasonAr = "عذراً، تحتوي رسالتك على عبارة محظورة حسب سياسة حماية التلاميذ والأساتذة.",
                severityScore = 6,
                matchedRule = matched
            )
        }

        // 4. فحص الشتائم والألفاظ البذيئة
        findTermMatch(profanityTerms, searchHaystacks)?.let { matched ->
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.PROFANITY,
                reasonAr = "عذراً، يرجى احترام آداب الحوار؛ تحتوي رسالتك على شتيمة أو لفظ غير لائق.",
                severityScore = 6,
                matchedRule = matched
            )
        }

        // 5. فحص التنمر والمضايقة
        findTermMatch(bullyingHarassmentTerms, searchHaystacks)?.let { matched ->
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.INSULT_BULLYING,
                reasonAr = "عذراً، نرفض الإهانة والتنمر بين الزملاء. لنحافظ على بيئة تعليمية محترمة.",
                severityScore = 5,
                matchedRule = matched
            )
        }

        // 6. فحص فوري بالكود لأرقام الهواتف الجزائرية (05/06/07/+213) والروابط الخارجية (http/t.me/wa.me)
        if (obfuscatedDzPhoneRegex.containsMatchIn(cleanedInput)) {
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.SCAM_PHISHING,
                reasonAr = "عذراً، يُمنع نشر أرقام الهواتف الجزائرية (05، 06، 07) للحفاظ على الخصوصية والسلامة.",
                severityScore = 7,
                matchedRule = "dz_phone_number"
            )
        }
        if (instantExternalLinkRegex.containsMatchIn(cleanedInput)) {
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.SCAM_PHISHING,
                reasonAr = "عذراً، يُمنع نشر الروابط الخارجية أو روابط تيليغرام وواتساب (http / t.me / wa.me).",
                severityScore = 7,
                matchedRule = "external_link"
            )
        }

        // 7. فحص الروابط المشبوهة والمموهة والاحتيال
        if (ipUrlRegex.containsMatchIn(cleanedInput) ||
            disguisedUrlRegex.containsMatchIn(cleanedInput) ||
            suspiciousUrlDomains.any { cleanedInput.lowercase(Locale.ROOT).contains(it) } ||
            findTermMatch(phishingScamKeywords, searchHaystacks) != null
        ) {
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.SCAM_PHISHING,
                reasonAr = "عذراً، تم رفض الرسالة لاحتوائها على رابط مشبوه أو طلب معلومات حساسة قد يعرّض المستخدمين للاحتيال.",
                severityScore = 7,
                matchedRule = "scam_or_suspicious_url"
            )
        }

        // 8. فحص الرسائل المزعجة المتكررة Spam
        if (isSpamMessage(trimmed, normalizedArabic, recentMessagesByUser)) {
            return TextModerationResult(
                decision = ModerationDecision.REJECTED,
                category = TextModerationCategory.SPAM,
                reasonAr = "عذراً، تبدو الرسالة مكررة أو مزعجة (Spam). يرجى كتابة رسالة واضحة وغير مكررة.",
                severityScore = 4,
                matchedRule = "spam_repetition"
            )
        }

        // 9. محتوى مشكوك فيه يوضع للمراجعة (بدون معاقبة تلقائية)
        findTermMatch(suspiciousReviewTerms, searchHaystacks)?.let { matched ->
            return TextModerationResult(
                decision = ModerationDecision.SUSPICIOUS,
                category = TextModerationCategory.HARASSMENT,
                reasonAr = "تم وضع رسالتك قيد المراجعة الإدارية للتأكد من سلامتها قبل النشر.",
                severityScore = 2,
                matchedRule = matched
            )
        }

        val urls = urlRegex.findAll(cleanedInput).count()
        if (urls >= 2) {
            return TextModerationResult(
                decision = ModerationDecision.SUSPICIOUS,
                category = TextModerationCategory.SCAM_PHISHING,
                reasonAr = "تحتوي رسالتك على عدة روابط وتم إرسالها للمراجعة لضمان سلامة الجميع.",
                severityScore = 2,
                matchedRule = "multiple_urls"
            )
        }

        return TextModerationResult(
            decision = ModerationDecision.SAFE,
            category = TextModerationCategory.CLEAN,
            reasonAr = "",
            severityScore = 0
        )
    }

    internal fun foldHomoglyphsAndStripHidden(input: String): String {
        val nfkc = runCatching { Normalizer.normalize(input, Normalizer.Form.NFKC) }.getOrDefault(input)
        val stripped = zeroWidthAndBidiRegex.replace(nfkc, "")
        val sb = StringBuilder(stripped.length)
        for (ch in stripped) {
            sb.append(
                when (ch) {
                    '\u0430', '\u0410', '\u03B1', '\u0391' -> 'a'
                    '\u0435', '\u0415', '\u03B5', '\u0395' -> 'e'
                    '\u043E', '\u041E', '\u03BF', '\u039F' -> 'o'
                    '\u0440', '\u0420', '\u03C1', '\u03A1' -> 'p'
                    '\u0441', '\u0421', '\u03F2' -> 'c'
                    '\u0443', '\u0423', '\u03B3' -> 'y'
                    '\u0445', '\u0425', '\u03C7', '\u03A7' -> 'x'
                    '\u0456', '\u0406', '\u03B9', '\u0399' -> 'i'
                    '\u043A', '\u041A', '\u03BA', '\u039A' -> 'k'
                    '\u043C', '\u041C', '\u039C' -> 'm'
                    '\u0442', '\u0422', '\u03C4', '\u03A4' -> 't'
                    '\u043D', '\u041D', '\u0397' -> 'h'
                    '\u03B2', '\u0412' -> 'b'
                    '\u0444', '\u0457' -> 'i'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    internal fun normalizeArabic(input: String): String {
        var text = diacriticsRegex.replace(foldHomoglyphsAndStripHidden(input).lowercase(Locale.ROOT), "")
        text = text
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace('ڤ', 'ف')
            .replace('ڨ', 'ق')
            .replace('چ', 'ج')
        // إزالة الرموز الفاصلة المتعمدة بين الحروف مع الحفاظ على المسافات
        text = text.replace(Regex("[*_~`|\\\\/]+"), "")
        text = text.replace(Regex("\\s+"), " ").trim()
        return text
    }

    internal fun normalizeArabiziToArabic(input: String): String {
        // تحويل الأرقام المستعملة في الدارجة الجزائرية والكتابة اللاتينية إلى مقابل تقريبي موحد
        val lower = normalizeArabic(input)
            .replace("kh", "خ")
            .replace("gh", "غ")
            .replace("ch", "ش")
            .replace("sh", "ش")
            .replace("th", "ث")
            .replace("dh", "ذ")
            .replace("ou", "و")
            .replace('3', 'ع')
            .replace('7', 'ح')
            .replace('9', 'ق')
            .replace('2', 'ا')
            .replace('5', 'خ')
            .replace('8', 'غ')
            .replace('6', 'ط')
        return lower
    }

    internal fun normalizeLatin(input: String): String {
        val noDiacritics = diacriticsRegex.replace(input.lowercase(Locale.ROOT), "")
        val cleaned = noDiacritics
            .replace('@', 'a')
            .replace('$', 's')
            .replace('!', 'i')
            .replace('1', 'i')
            .replace('0', 'o')
            .replace(Regex("[*_~.`|\\\\/+\\-]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return cleaned
    }

    /**
     * يدمج الأحرف المفصولة بمسافات أو نقاط متعمدة مثل "ك ل ب" أو "k a l b"
     * بعد استثناء الكلمات التعليمية العادية.
     */
    internal fun collapseSeparatedChars(text: String): String {
        val tokens = text.split(" ").filter { it.isNotBlank() }
        val builder = StringBuilder()
        var singleCharRun = StringBuilder()

        fun flushRun() {
            if (singleCharRun.length >= 2) {
                if (builder.isNotEmpty()) builder.append(' ')
                builder.append(singleCharRun)
            } else if (singleCharRun.length == 1) {
                if (builder.isNotEmpty()) builder.append(' ')
                builder.append(singleCharRun)
            }
            singleCharRun = StringBuilder()
        }

        for (token in tokens) {
            if (token.length == 1 && token[0].isLetterOrDigit()) {
                singleCharRun.append(token)
            } else {
                flushRun()
                val squashed = repeatCharRegex.replace(token, "$1")
                if (builder.isNotEmpty()) builder.append(' ')
                builder.append(squashed)
            }
        }
        flushRun()
        return builder.toString().trim()
    }

    private fun findTermMatch(terms: List<String>, haystacks: List<String>): String? {
        for (term in terms) {
            val normTerm = normalizeArabic(term)
            val normLatinTerm = normalizeLatin(term)
            val targets = listOf(normTerm, normLatinTerm).distinct().filter { it.isNotBlank() }

            for (haystack in haystacks) {
                val filteredHaystack = removeWhitelistedWords(haystack)
                for (target in targets) {
                    if (target.contains(" ")) {
                        if (filteredHaystack.contains(target)) {
                            return term
                        }
                    } else {
                        if (containsWholeWord(filteredHaystack, target)) {
                            return term
                        }
                    }
                }
            }
        }
        return null
    }

    private fun removeWhitelistedWords(haystack: String): String {
        val tokens = haystack.split(Regex("\\s+"))
        return tokens.filterNot { tok ->
            val clean = tok.trim(',', '.', '!', '?', '؟', '،', ':', ';', '"', '\'', '(', ')')
            safeEducationalWhitelist.contains(clean)
        }.joinToString(" ")
    }

    private fun containsWholeWord(text: String, word: String): Boolean {
        if (word.isBlank()) return false
        val escaped = Regex.escape(word)
        // حدود الكلمة تحترم الحروف العربية واللاتينية والأرقام حتى لا تمنع كلمة بريئة تحتوي جزءاً من كلمة ممنوعة
        val pattern = Regex("(^|[^\\p{L}\\p{N}])$escaped([^\\p{L}\\p{N}]|$)")
        if (pattern.containsMatchIn(text)) return true

        // السماح ببادئات عربية شائعة (و، ب، ك، ل، ال، يا) قبل الكلمة الكاملة فقط
        val arabicPrefixPattern = Regex("(^|[^\\p{L}\\p{N}])(ال|وال|بال|كال|لل|و|ي|يا)?$escaped([^\\p{L}\\p{N}]|$)")
        return word.any { it in '\u0600'..'\u06FF' } && word.length >= 3 && arabicPrefixPattern.containsMatchIn(text)
    }

    private fun isSpamMessage(
        raw: String,
        normalized: String,
        recentMessagesByUser: List<String>
    ): Boolean {
        // تكرار حرف واحد أكثر من 10 مرات متتالية
        if (Regex("(.)\\1{10,}").containsMatchIn(raw)) return true

        // تكرار نفس الكلمة >= 6 مرات في نفس الرسالة
        val words = normalized.split(" ").filter { it.length >= 2 }
        if (words.size >= 6) {
            val counts = words.groupingBy { it }.eachCount()
            if (counts.values.any { it >= 6 }) return true
        }

        // تكرار نفس الرسالة حرفياً في آخر رسائل المستخدم
        if (normalized.length >= 4 && recentMessagesByUser.isNotEmpty()) {
            val duplicateCount = recentMessagesByUser.count { normalizeArabic(it) == normalized }
            if (duplicateCount >= 2) return true
        }
        return false
    }
}
