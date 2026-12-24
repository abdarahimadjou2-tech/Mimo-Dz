package com.example.ui.screens.mimo_teacher

import com.example.teacher.BacSubject
import com.example.teacher.MathMascotMood
import java.util.Calendar

/**
 * Personalized, reactive dialogue engine for "المعلم MIMO".
 * Addresses the student by their real first name (or nickname) and reacts dynamically
 * to time of day, quiz answers, combo streaks, hints, scratchpad usage, and taps.
 */
object MimoCoachEngine {

    /** Extracts a friendly first name from fullName or falls back to "يا بطل". */
    fun friendlyName(rawName: String?): String {
        val trimmed = rawName?.trim().orEmpty()
        if (trimmed.isEmpty()) return "بطل"
        val first = trimmed.substringBefore(" ").trim()
        return first.ifEmpty { "بطل" }
    }

    fun greeting(name: String, subject: BacSubject, humorEnabled: Boolean, streakDays: Int, hourOfDay: Int = currentHour()): String {
        if (!humorEnabled) {
            return "مرحباً يا $name! جاهز لمراجعة ${subject.labelAr} اليوم؟"
        }
        val timeGreeting = when (hourOfDay) {
            in 5..11 -> "صباح الهمّة يا $name! القهوة واجدة؟"
            in 12..17 -> "مساء النور يا $name! ساعة تركيز تصنع الفرق!"
            in 18..22 -> "سهرة أبطال يا $name!"
            else -> "ما زلت تقرا في الليل يا $name؟ والله غير تعبك ما يضيعش!"
        }
        val streakSuffix = if (streakDays >= 2) " (${streakDays} أيام متتالية 🔥)" else ""
        val subjectHook = when (subject) {
            BacSubject.MATH -> "اليوم نكسّرو التمارين على ورقة الكراس!"
            BacSubject.PHYSICS -> "اليوم نروضو RC وRL والميكانيك وجدول التقدم!"
            BacSubject.NATURAL_SCI -> "اليوم نضبطو النص العلمي والمناعة والإنزيمات!"
            BacSubject.ARABIC -> "اليوم نجمعو نقاط الإعراب والصور البيانية والبناء الفكري!"
            BacSubject.PHILOSOPHY -> "اليوم نبنيو مقالة فلسفية متماسكة تجيب 17+!"
            BacSubject.ISLAMIC -> "اليوم نضمنو نقاط الشريعة والميراث والربا بسهولة!"
            BacSubject.HISTORY -> "اليوم نضمنو التواريخ والحيل والمقال بلا حفظ أعمى!"
            BacSubject.GEOGRAPHY -> "اليوم نضبطو الخرائط والدائرة النسبية ونقطة 20/20!"
            BacSubject.FRENCH -> "اليوم نضمنو نقاط الفهم والـ Compte Rendu!"
            BacSubject.ENGLISH -> "اليوم نسيطرو على القواعد والفقرة الإنجليزية!"
            BacSubject.GESTION_ECO -> "اليوم نضبطو الاهتلاك والميزانية الوظيفية والاقتصاد!"
            BacSubject.TECHNOLOGY -> "اليوم نكسّرو تمارين الهندسة والوحدات بتركيز!"
            BacSubject.THIRD_LANG -> "اليوم نرفعو المعدل بقواعد اللغة الثالثة!"
        }
        return "$timeGreeting $subjectHook$streakSuffix"
    }

    fun tapPepTalk(name: String, subject: BacSubject, seed: Int): Pair<MathMascotMood, String> {
        val mathTalks = listOf(
            MathMascotMood.HAPPY to "اسمعني يا $name: كي تشوف كسر طويل ما تتخلعش، اكتبه بخط مرتب على الكراس ويمشي معاك وحدو!",
            MathMascotMood.CELEBRATING to "عندي إحساس قوي يا $name إنو الباك هاد العام رايح يكون ليك وبمعدل يشرف!",
            MathMascotMood.TEASING to "يا $name… أمانة ما تنساش مجال التعريف D_f قبل ما تشتق! هاداك أكبر فخ في الورقة!",
            MathMascotMood.THINKING to "سرّ الـ 18/20 يا $name هو جدول التغيرات النظيف: إشارة المشتقة + الأسهم = نقاط مضمونة!",
            MathMascotMood.HAPPY to "جرّب «مسودة الكراس» يا $name وارسم المعادلة بيدك… الدماغ يحفظ بالكتابة أكثر بـ 3 مرات!"
        )
        val historyTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، في التاريخ: (ت.م.أ) = تكتلات + مشاريع + أحلاف… تحفظ كل استراتيجيات الحرب الباردة في ثانية!",
            MathMascotMood.TEASING to "ردّ بالك يا $name من الفخ الكلاسيكي: 20 أوت 55 هجومات زيغود، و20 أوت 56 مؤتمر الصومام!",
            MathMascotMood.CELEBRATING to "في المقال التاريخي يا $name: مقدمة + إشكالية (0.5ن) + مطّات واضحة (3ن) + خاتمة (0.5ن) = 4/4!",
            MathMascotMood.THINKING to "اسمعني يا $name: 15 دقيقة ببطاقات التواريخ والمصطلحات اليوم خير من سهر ليلة الباك!"
        )
        val geographyTalks = listOf(
            MathMascotMood.CELEBRATING to "رسم الدائرة النسبية يا $name: اضرب النسبة في 3.6 وما تنساش العنوان والمفتاح والمقياس!",
            MathMascotMood.TEASING to "انتبه يا $name من فخ الجغرافيا: أكبر منتج ليس دائماً أكبر مصدّر، وPIB يختلف تماماً عن IDH!",
            MathMascotMood.HAPPY to "التعليق على الجدول يا $name: تقديم + تفاوت + أكبر/أصغر + استخلاص = علامة كاملة بلا فلسفة!",
            MathMascotMood.THINKING to "الدول المؤسسة للأوبك (1960) يا $name تُحفظ بكلمة: (س.ع.إ.ك.ف) = سعودية، عراق، إيران، كويت، فنزويلا!"
        )
        val physicsTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، في الفيزياء: الوحدات هي نص النقطة! حوّل mL إلى L و kN إلى N قبل التعويض!",
            MathMascotMood.TEASING to "ردّ بالك يا $name: في الناقلية σ التركيز يكون بـ mol/m³ وليس mol/L (اضرب في 1000)!",
            MathMascotMood.CELEBRATING to "ثابت الزمن τ = R·C أو L/(R+r)… والنظام الدائم يبدأ عملياً عند 5τ يا $name!"
        )
        val naturalSciTalks = listOf(
            MathMascotMood.HAPPY to "في العلوم يا $name: التحليل 3 خطوات (عنوان الوثيقة ← ملاحظة ← استنتاج) — لا تقفز للتفسير!",
            MathMascotMood.THINKING to "LT4 هي قائدة الأوركسترا يا $name: تفرز IL-2 باش تحرك كل من LB وLT8!",
            MathMascotMood.CELEBRATING to "النص العلمي المنظم (مقدمة + إشكالية + عرض + خاتمة) يضمنلك العلامة الكاملة يا $name!"
        )
        val arabicTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، الجملة بعد الظرف (إذا، حين، مذ) تعرب دائماً في محل جر مضاف إليه!",
            MathMascotMood.TEASING to "في البناء الفكري يا $name: كل إجابة بلا تمثيل وشاهد من القصيدة تضيعلك نص النقطة!",
            MathMascotMood.CELEBRATING to "احفظ الفرق: في التشبيه البليغ نلقى الطرفين معاً، وفي الاستعارة ينحذف واحد منهم!"
        )
        val philoTalks = listOf(
            MathMascotMood.THINKING to "يا $name، الجدلية فيها 5 أركان واضحة، وفي الاستقصاء أنت محامٍ يدافع عن أطروحة واحدة فقط!",
            MathMascotMood.HAPPY to "قول واحد قصير لباشلار أو كانط في كل أطروحة يا $name يرفع نقطتك بـ 2 إلى 3 نقاط!",
            MathMascotMood.CELEBRATING to "النقد الموضوعي = اعترف بالمحاسن أولاً ثم أظهر الحدود — هاداك أسلوب المتفوقين يا $name!"
        )
        val islamicTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، في الإسلامية: الحكم الشرعي (وجوب/تحريم)، والفائدة (بيان/الحث على)!",
            MathMascotMood.TEASING to "في الميراث يا $name: دائماً تأكد هل يوجد فرع وارث قبل حساب نصيب الزوج أو الزوجة!",
            MathMascotMood.CELEBRATING to "ترتيب الضروريات الخمس يا $name: الدين ← النفس ← العقل ← النسل ← المال!"
        )
        val frenchTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، في الـ Compte Rendu Objectif ممنوع منعاً باتاً كتابة « je »!",
            MathMascotMood.CELEBRATING to "في النص التاريخي يا $name، الهدف (la visée) ديما informative ومرات commémorative!",
            MathMascotMood.THINKING to "في المبني للمجهول (voix passive) يا $name، حافظ على نفس زمن الفعل الأصلي!"
        )
        val englishTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، بعد It's high time و wish نرجعو الفعل للماضي البسيط (Past Simple)!",
            MathMascotMood.CELEBRATING to "قاعدة -ed الأخيرة يا $name: /ɪd/ بعد t/d، /t/ بعد p,k,f,s,sh,ch، و/d/ في الباقي!",
            MathMascotMood.THINKING to "الروابط (First, Moreover, Therefore, In conclusion) تخلي فقرتك تلمع يا $name!"
        )
        val gestionTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، في التسيير احسب TN بطريقتين (FRNG − BFR و خزينة الأصول − الخصوم) لتتأكد 100%!",
            MathMascotMood.TEASING to "ما تنساش التناسب الزمني بالأشهر عند حساب القسط الأول للاهتلاك الخطي يا $name!",
            MathMascotMood.CELEBRATING to "حفظ أرقام الحسابات (681، 2815، 2915) يختصرلك نصف الوقت يوم الامتحان يا $name!"
        )
        val techTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، تذكّر التحويل الذهبي في التكنولوجيا: 1 MPa = 1 N/mm² بلا صداع!",
            MathMascotMood.CELEBRATING to "مثلث الاستطاعات (0.6 ، 0.8 ، 1) يساعدك تتأكد من S و P و Q في ثوانٍ يا $name!",
            MathMascotMood.THINKING to "في العارضة البسيطة بحمولة منتظمة q: أقصى عزم انحناء هو q·L² / 8 يا $name!"
        )
        val thirdLangTalks = listOf(
            MathMascotMood.HAPPY to "يا $name، اللغة الثالثة هي الكنز لي يطلع معدلك بزاف في شعبة لغات أجنبية!",
            MathMascotMood.CELEBRATING to "يا $name، الإسبانية: SER للثابت و ESTAR للمكان والحالة المؤقتة! الألمانية: weil يرمي الفعل للآخر!",
            MathMascotMood.THINKING to "في الإيطالية يا $name، مع essere ما تنساش مطابقة -o / -a / -i / -e!"
        )
        val pool = when (subject) {
            BacSubject.MATH -> mathTalks
            BacSubject.PHYSICS -> physicsTalks
            BacSubject.NATURAL_SCI -> naturalSciTalks
            BacSubject.ARABIC -> arabicTalks
            BacSubject.PHILOSOPHY -> philoTalks
            BacSubject.ISLAMIC -> islamicTalks
            BacSubject.HISTORY -> historyTalks
            BacSubject.GEOGRAPHY -> geographyTalks
            BacSubject.FRENCH -> frenchTalks
            BacSubject.ENGLISH -> englishTalks
            BacSubject.GESTION_ECO -> gestionTalks
            BacSubject.TECHNOLOGY -> techTalks
            BacSubject.THIRD_LANG -> thirdLangTalks
        }
        return pool[((seed % pool.size) + pool.size) % pool.size]
    }

    fun quizThinking(name: String, questionIndex: Int): String {
        val lines = listOf(
            "ركّز مليح يا $name… الإجابة قريبة منك!",
            "خذ نفس يا $name وطبّق القاعدة خطوة بخطوة!",
            "شوف الرموز على الورقة يا $name… وينهي الإجابة الصح؟",
            "ما تزربش يا $name، فخ الباك ديما يتخبى في إشارة ناقص!"
        )
        return lines[questionIndex % lines.size]
    }

    fun quizCorrect(name: String, combo: Int, humorEnabled: Boolean, seed: Int): String {
        if (!humorEnabled) return "أحسنت يا $name! إجابة صحيحة."
        if (combo >= 5) return "ياللهول يا $name!! سلسلة $combo إجابات متتالية — أنت آلة بكالوريا رسمياً! 🏆🔥"
        if (combo >= 3) return "وااااو يا $name! كومبو x3!! الأستاذ رايح يوقفلك تصفيق! 🔥"
        if (combo == 2) return "زوز متتاليين يا $name! يدك سخنت على الورقة! ⚡"
        val lines = listOf(
            "صحّيت يا $name! ضربة معلم!",
            "برافو يا $name! عقلك راه يخدم بأعلى سرعة!",
            "هايلة يا $name! نقطة في جيبك يوم الباك!",
            "الله يبارك يا $name! كمّل على هاد النسق!"
        )
        return lines[seed % lines.size]
    }

    fun quizWrong(name: String, humorEnabled: Boolean, seed: Int): String {
        if (!humorEnabled) return "إجابة غير صحيحة يا $name. راجع الشرح بالأسفل."
        val lines = listOf(
            "معليش يا $name! هادي فخ مشهور وحتّى الأبطال يطيحو فيه!",
            "قريب بزاف يا $name… شوف الشرح وتفهمها في 3 ثواني!",
            "خلي قلبك كبير يا $name: غلطة اليوم = نقطة مضمونة في الباك!",
            "أوه يا $name، شوية تركيز في الإشارة والجاية ديالك!"
        )
        return lines[seed % lines.size]
    }

    fun quizVerdict(name: String, pct: Int): String = when {
        pct == 100 -> "أسطورة يا $name!! 100% بلا حتى غلطة — ترفع الراس! 👑"
        pct >= 80 -> "نتيجة خرافية يا $name ($pct%)! راك واجد للباك وبقوة! 🔥"
        pct >= 50 -> "خدمة مليحة يا $name ($pct%)! زيد مراجعة خفيفة وتوصل للقمة! 💪"
        else -> "لا تقلق يا $name! البداية صعيبة لكن مع MIMO راك تطلع بسرعة! 🚀"
    }

    fun exerciseStepReact(name: String, stepNumber: Int, totalSteps: Int): String = when {
        stepNumber >= totalSteps -> "هادي هي! شفت الحل كامل يا $name… دوك علّمو كمُحلول وخذ نقاطك! ✅"
        stepNumber == 1 -> "خطوة ممتازة يا $name! قارن السطر الأول مع محاولتك على الكراس!"
        else -> "كمّل يا $name، الخطوة $stepNumber من $totalSteps واضحة كي الشمس!"
    }

    fun hintReact(name: String): String =
        "هاهو تلميح صغير ليك يا $name… جرّب تكتبها في المسودة قبل ما تشوف الحل!"

    fun solvedReact(name: String, xp: Int): String =
        "يعطيك الصحة يا $name! ربحت +$xp XP وزدت قرّبت للـ 20/20! 🎉"

    private fun currentHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
}
