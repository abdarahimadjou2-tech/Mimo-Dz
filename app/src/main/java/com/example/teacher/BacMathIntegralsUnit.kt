package com.example.teacher

object BacMathIntegralsUnit {
    val unit: MathUnit = MathUnit(
        id = "bac_integrals",
        order = 4,
        title = "الدوال الأصلية، التكامل والمساحات",
        shortTitle = "التكامل والمساحات",
        subtitle = "احسب أي مساحة كيما الشاف وتذكّر خدعة ALPES!",
        accentHex = 0xFF7C3AED,
        accentDarkHex = 0xFF5B21B6,
        symbolBadge = "∫dx",
        estimatedMinutes = 80,
        streams = BacStream.SCIENTIFIC_AND_GEST,
        funIntro = "الدوال الأصلية هي العكس تماماً تاع المشتقات! يعني إذا راك شاطر في الاشتقاق، ما عليك غير ترجّع الفيلم للوراء. واللي يميّزها في الباك: حساب المساحة بالوحدة (cm²)!",
        lessons = listOf(
            MathLessonStep(
                id = "int_l1",
                title = "جدول الدوال الأصلية الشهيرة",
                body = "الدالة الأصلية F لـ f تحقق F' = f. أهم القوانين: أصلية xⁿ هي xⁿ⁺¹/(n+1)، أصلية u'/u هي ln|u|، أصلية u'·eᵘ هي eᵘ، وأصلية u'·uⁿ هي uⁿ⁺¹/(n+1).",
                formula = "∫u'·eᵘ = eᵘ  |  ∫u'/u = ln|u|  |  ∫u'·uⁿ = uⁿ⁺¹/(n+1)",
                funnyTip = "باش تتأكد أنك ما غلطتش في الباك: اشتق جوابك! إذا رجعتلك الدالة الأصلية راك ملك التكامل!",
                commonTrap = "ما تنساش القيمة المطلقة في ln|u| إذا لم تكن متأكداً أن u موجبة على المجال!",
                quickExample = "∫(2x)/(x²+1) dx = ln(x² + 1) + C.",
                checkQuestion = "ما هي الدالة الأصلية لـ f(x) = e^(3x) (مع C = 0)؟",
                checkOptions = listOf("3e^(3x)", "e^(3x)", "(1/3)e^(3x)", "e^(3x+1)"),
                checkCorrectIndex = 2,
                checkExplanation = "مشتقة (1/3)e^(3x) هي (1/3)×3e^(3x) = e^(3x)."
            ),
            MathLessonStep(
                id = "int_l2",
                title = "المكاملة بالتجزئة وخدعة ALPES السحرية!",
                body = "عند حساب ∫u(x)·v'(x) dx = [u(x)·v(x)] − ∫u'(x)·v(x) dx، كيف تختار u(x)؟ اتبع ترتيب ALPES من اليسار لليمين: A (معكوس مثلثي)، L (لوغاريتم ln)، P (كثير حدود xⁿ)، E (أسية eˣ)، S (مثلثي sin/cos). الأول اللي تلقاه هو u!",
                formula = "∫u·v' = [u·v]ₐᵇ - ∫u'·v   (ترتيب اختيار u: L → P → E → S)",
                funnyTip = "احفظ كلمة «لباس / ALPES»: اللوغاريتم (L) هو الزعيم دائماً نختاروه u باش نشتقوه ويتهدم لـ 1/x!",
                commonTrap = "في الباك، إذا عطاوك ∫ln(x) dx ضع u(x) = ln(x) و v'(x) = 1 (إذن v(x) = x) فتخرج x·ln(x) − x!",
                quickExample = "∫₀¹ x·eˣ dx: نضع u=x و v'=eˣ ⇒ [x·eˣ]₀¹ − ∫₀¹ eˣ dx = e − (e − 1) = 1.",
                checkQuestion = "في التكامل ∫ x·ln(x) dx، ما هو أفضل اختيار لـ u(x) حسب ALPES؟",
                checkOptions = listOf("u(x) = x", "u(x) = ln(x)", "u(x) = 1", "u(x) = x·ln(x)"),
                checkCorrectIndex = 1,
                checkExplanation = "اللوغاريتم L يسبق كثير الحدود P، لذا نختار u(x) = ln(x) و v'(x) = x."
            ),
            MathLessonStep(
                id = "int_l3",
                title = "حساب المساحات والقيمة المتوسطة",
                body = "مساحة الحيّز المحصور بين (Cf) و (Δ): y = ax+b بين a و b (a < b) هي ∫ₐᵇ |f(x) − (ax+b)| dx مضروبة في وحدة المساحة u.a (جداء طولَي شعاعَي الأساس i و j!). والقيمة المتوسطة هي μ = [1/(b−a)]·∫ₐᵇ f(x) dx.",
                formula = "S = (∫ₐᵇ |f(x) - g(x)| dx) × u.a   |   μ = (1/(b-a)) ∫ₐᵇ f(x) dx",
                funnyTip = "أوعك تنسى وحدة المساحة (u.a = 4 cm² مثلاً إذا كان ||i|| = ||j|| = 2 cm)! ناس بزاف يربحو التكامل ويخسروها على cm²!",
                commonTrap = "إذا كان المنحنى تحت محور الفواصل، لازم تضرب التكامل في ناقص (−) لأن المساحة دوماً موجبة!",
                quickExample = "||i|| = 2cm, ||j|| = 2cm ⇒ u.a = 4 cm².",
                checkQuestion = "إذا كان معلم متعامد فيه ||i|| = 2 cm و ||j|| = 3 cm، فإن وحدة المساحة u.a هي:",
                checkOptions = listOf("5 cm²", "6 cm²", "4 cm²", "1 cm²"),
                checkCorrectIndex = 1,
                checkExplanation = "وحدة المساحة = ||i|| × ||j|| = 2 × 3 = 6 cm²."
            ),
            MathLessonStep(
                id = "int_l4",
                title = "حجم مجسّم الدوران (للشعب العلمية)",
                body = "إذا دار الحيّز المحصور بين (Cf) ومحور الفواصل على المجال [a, b] دورة كاملة حول محور الفواصل، فإن حجمه هو π × ∫ₐᵇ [f(x)]² dx بوحدة الحجم u.v = ||i||²·||j||.",
                formula = "V = π · (∫ₐᵇ [f(x)]² dx) × u.v",
                funnyTip = "تذكّر مساحة القرص π·r²! هنا نصف القطر في كل نقطة هو f(x)، فتولي π·∫(f(x))² dx!",
                commonTrap = "لا تنسَ π ولا التربيع [f(x)]²!",
                quickExample = "دوران y = x على [0, 2]: V = π·∫₀² x² dx = π·[8/3] = 8π/3 u.v.",
                checkQuestion = "قانون حجم مجسم الدوران حول محور الفواصل يحتوي على المعامل:",
                checkOptions = listOf("2π", "π", "1/2", "π²"),
                checkCorrectIndex = 1,
                checkExplanation = "قانون الحجم هو V = π ∫ₐᵇ [f(x)]² dx."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "int_ex1",
                unitId = "bac_integrals",
                title = "سلسلة تكاملات أساسية (u'/u و u'·eᵘ)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "تسخين",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "احسب التكاملات التالية:",
                formulaDisplay = "I = ∫₀¹ (2x+1)/(x²+x+1) dx   |   J = ∫₀¹ x·e^(x²) dx",
                subQuestions = listOf("احسب التكامل I.", "احسب التكامل J.", "احسب K = ∫₁ᵉ (ln x)/x dx."),
                hints = listOf("لاحظ في I أن البسط مشتقة المقام تماماً.", "في J و K أظهر u'·eᵘ و u'·u."),
                solutionSteps = listOf(
                    "I = [ln(x²+x+1)]₀¹ = ln(3) − ln(1) = ln(3).",
                    "J = (1/2)∫₀¹ 2x·e^(x²) dx = (1/2)[e^(x²)]₀¹ = (e − 1)/2.",
                    "K = ∫₁ᵉ (1/x)·ln(x) dx = [(ln x)²/2]₁ᵉ = (1 − 0)/2 = 1/2."
                ),
                finalAnswer = "I = ln 3  |  J = (e−1)/2  |  K = 1/2."
            ),
            MathExercise(
                id = "int_ex2",
                unitId = "bac_integrals",
                title = "مكاملة بالتجزئة مزدوجة (نمط بكالوريا)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "كلاسيكي بكالوريا",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "باستعمال المكاملة بالتجزئة احسب:",
                formulaDisplay = "I = ∫₀¹ (2x - 1)eˣ dx   |   J = ∫₁ᵉ x²·ln(x) dx",
                subQuestions = listOf("احسب I.", "احسب J."),
                hints = listOf("في I اختر u = 2x−1 و v' = eˣ.", "في J اختر u = ln x و v' = x²."),
                solutionSteps = listOf(
                    "I = [(2x−1)eˣ]₀¹ − ∫₀¹ 2eˣ dx = (e − (−1)) − 2(e − 1) = 3 − e.",
                    "J = [(x³/3)ln x]₁ᵉ − ∫₁ᵉ (x²/3) dx = e³/3 − [x³/9]₁ᵉ = e³/3 − e³/9 + 1/9 = (2e³ + 1)/9."
                ),
                finalAnswer = "I = 3 − e  |  J = (2e³ + 1)/9."
            ),
            MathExercise(
                id = "int_ex3",
                unitId = "bac_integrals",
                title = "حساب مساحة حيّز محصور بين (Cf) ومقارب مائل",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "سؤال ختام الدالة",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "f(x) = x + 1 + 2/(x+1) على [0, e−1] ومقاربها المائل (Δ): y = x + 1. الوحدة 2 cm.",
                formulaDisplay = "S = ∫₀^(e-1) |f(x) - y| dx × u.a",
                subQuestions = listOf("ادرس إشارة f(x) − (x+1) على المجال.", "احسب المساحة S بالـ cm²."),
                hints = listOf("u.a = 2 × 2 = 4 cm²."),
                solutionSteps = listOf(
                    "f(x) − (x+1) = 2/(x+1) > 0 على [0, e−1]، إذن (Cf) فوق (Δ).",
                    "∫₀^(e−1) 2/(x+1) dx = [2ln(x+1)]₀^(e−1) = 2ln(e) − 2ln(1) = 2 u.a. وبما أن u.a = 4 cm² فإن S = 8 cm²."
                ),
                finalAnswer = "S = 2 u.a = 8 cm²."
            ),
            MathExercise(
                id = "int_ex4",
                unitId = "bac_integrals",
                title = "المتتالية المحدّدة بالتكامل Iₙ = ∫₀¹ xⁿe⁻ˣ dx",
                difficulty = ExerciseDifficulty.BAC,
                tag = "أقوى أسئلة الباك",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "من أجل كل n ∈ ℕ نضع Iₙ = ∫₀¹ xⁿ·e⁻ˣ dx.",
                formulaDisplay = "Iₙ = ∫₀¹ xⁿ · e⁻ˣ dx",
                subQuestions = listOf(
                    "احسب I₀.",
                    "بيّن أن (Iₙ) متناقصة وموجبة، ثم استنتج أنها متقاربة.",
                    "بالمكاملة بالتجزئة برهن أن Iₙ₊₁ = (n+1)Iₙ − 1/e.",
                    "باستعمال حصر e⁻ˣ بين 1/e و 1 احسب lim Iₙ."
                ),
                hints = listOf(
                    "لإثبات التناقص قارن xⁿ⁺¹ مع xⁿ على المجال [0, 1] (xⁿ⁺¹ ≤ xⁿ!)."
                ),
                solutionSteps = listOf(
                    "I₀ = [−e⁻ˣ]₀¹ = 1 − 1/e.",
                    "على [0,1]: xⁿ⁺¹e⁻ˣ ≤ xⁿe⁻ˣ و xⁿe⁻ˣ ≥ 0 ⇒ 0 ≤ Iₙ₊₁ ≤ Iₙ، فهي متناقصة ومحدودة من الأسفل بـ 0 ⇒ متقاربة.",
                    "بوضع u = xⁿ⁺¹ و v' = e⁻ˣ: Iₙ₊₁ = [−xⁿ⁺¹e⁻ˣ]₀¹ + (n+1)∫₀¹ xⁿe⁻ˣ dx = −1/e + (n+1)Iₙ.",
                    "1/e ≤ e⁻ˣ ≤ 1 ⇒ (1/e)∫₀¹ xⁿ dx ≤ Iₙ ≤ ∫₀¹ xⁿ dx ⇒ 1/[e(n+1)] ≤ Iₙ ≤ 1/(n+1). الطرفان يؤولان إلى 0 ⇒ lim Iₙ = 0."
                ),
                finalAnswer = "I₀ = 1 − 1/e  |  Iₙ₊₁ = (n+1)Iₙ − 1/e  |  lim Iₙ = 0."
            ),
            MathExercise(
                id = "int_ex5",
                unitId = "bac_integrals",
                title = "تفكيك الكسر لإيجاد الدالة الأصلية",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "حيلة ممتازة",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "احسب التكامل L = ∫₀¹ (2x + 3) / (x + 1) dx.",
                formulaDisplay = "(2x + 3) / (x + 1) = a + b/(x + 1)",
                subQuestions = listOf("عيّن a و b.", "استنتج قيمة L."),
                hints = listOf("2x + 3 = 2(x + 1) + 1."),
                solutionSteps = listOf(
                    "(2x+3)/(x+1) = 2 + 1/(x+1).",
                    "L = [2x + ln(x+1)]₀¹ = 2 + ln(2)."
                ),
                finalAnswer = "L = 2 + ln(2)."
            ),
            MathExercise(
                id = "int_ex6",
                unitId = "bac_integrals",
                title = "حساب القيمة المتوسطة لدالة على مجال",
                difficulty = ExerciseDifficulty.EASY,
                tag = "تسيير + علوم",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "احسب القيمة المتوسطة μ للدالة f(x) = 3x² − 2x + 1 على المجال [0, 2].",
                formulaDisplay = "μ = (1/2) ∫₀² (3x² - 2x + 1) dx",
                subQuestions = listOf("أوجد دالة أصلية F لـ f.", "احسب μ."),
                hints = listOf("μ = [F(2) − F(0)] / (2 − 0)."),
                solutionSteps = listOf(
                    "F(x) = x³ − x² + x.",
                    "F(2) = 8 − 4 + 2 = 6، و F(0) = 0. إذن μ = 6 / 2 = 3."
                ),
                finalAnswer = "μ = 3."
            ),
            MathExercise(
                id = "int_ex7",
                unitId = "bac_integrals",
                title = "حجم مجسّم دوران مخروط/أسطوانة",
                difficulty = ExerciseDifficulty.HARD,
                tag = "هندسة وتكامل",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "يدور الحيّز المحصور بين y = √(x) ومحور الفواصل على [0, 4] حول محور الفواصل.",
                formulaDisplay = "V = π ∫₀⁴ (√x)² dx",
                subQuestions = listOf("احسب الحجم بوحدة الحجوم u.v.", "إذا كانت الوحدة 2 cm، احسب الحجم بـ cm³."),
                hints = listOf("u.v = 2³ = 8 cm³."),
                solutionSteps = listOf(
                    "V = π ∫₀⁴ x dx = π [x²/2]₀⁴ = 8π u.v.",
                    "بالسنتيمتر المكعب: V = 8π × 8 = 64π cm³."
                ),
                finalAnswer = "V = 8π u.v = 64π cm³."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("in_q1", "bac_integrals", "أصلية f(x) = 1/x على ]0, +∞[ هي:", "", listOf("−1/x²", "ln(x) + C", "eˣ", "√x"), 1, "مشتقة ln(x) هي 1/x."),
            MathQuizQuestion("in_q2", "bac_integrals", "قيمة ∫ₐᵃ f(x) dx تساوي:", "", listOf("f(a)", "2f(a)", "0", "1"), 2, "حدّا التكامل متطابقان إذن المساحة صفر."),
            MathQuizQuestion("in_q3", "bac_integrals", "قيمة ∫₁ᵉ (1/x) dx تساوي:", "", listOf("0", "1", "e", "e−1"), 1, "ln(e) − ln(1) = 1 − 0 = 1."),
            MathQuizQuestion("in_q4", "bac_integrals", "حسب علاقة شال: ∫ₐᵇ f + ∫ᵇᶜ f =", "", listOf("∫ₐᶜ f", "∫ᶜₐ f", "0", "2∫ₐᶜ f"), 0, "∫ₐᵇ + ∫ᵇᶜ = ∫ₐᶜ."),
            MathQuizQuestion("in_q5", "bac_integrals", "إذا كانت f دالة فردية، فإن ∫₋ₐᵃ f(x) dx =", "", listOf("2∫₀ᵃ f", "0", "f(a)", "−f(a)"), 1, "المساحتان متساويتان ومتعاكستان بالإشارة فتُلغي بعضهما!"),
            MathQuizQuestion("in_q6", "bac_integrals", "إذا كانت f دالة زوجية، فإن ∫₋ₐᵃ f(x) dx =", "", listOf("0", "2∫₀ᵃ f(x)dx", "∫₀ᵃ f(x)dx", "f(0)"), 1, "التناظر حول محور التراتيب يضاعف المساحة."),
            MathQuizQuestion("in_q7", "bac_integrals", "قيمة ∫₀¹ eˣ dx هي:", "", listOf("e", "1", "e − 1", "e + 1"), 2, "[eˣ]₀¹ = e¹ − e⁰ = e − 1."),
            MathQuizQuestion("in_q8", "bac_integrals", "أصلية f(x) = cos(x) هي:", "", listOf("−sin(x)", "sin(x)", "cos(x)", "−cos(x)"), 1, "مشتقة sin(x) هي cos(x)."),
            MathQuizQuestion("in_q9", "bac_integrals", "أصلية f(x) = sin(x) هي:", "", listOf("cos(x)", "−cos(x)", "sin(x)", "−sin(x)"), 1, "مشتقة −cos(x) هي +sin(x).", funnyWrong = "ديما اشتق جوابك: (−cos)' = −(−sin) = +sin!"),
            MathQuizQuestion("in_q10", "bac_integrals", "قيمة ∫₀² 3 dx تساوي:", "", listOf("3", "6", "9", "2"), 1, "3 × (2 − 0) = 6."),
            MathQuizQuestion("in_q11", "bac_integrals", "مبادلة حدّي التكامل ∫ᵇₐ f(x) dx تساوي:", "", listOf("∫ₐᵇ f(x) dx", "−∫ₐᵇ f(x) dx", "0", "1/∫ₐᵇ f(x) dx"), 1, "تغيير ترتيب الحدّين يضرب النتيجة في −1."),
            MathQuizQuestion("in_q12", "bac_integrals", "في ∫x·eˣ dx بالتجزئة نختار u =", "", listOf("eˣ", "x", "x·eˣ", "1"), 1, "في ALPES، كثير الحدود P (x) يسبق الأسية E (eˣ)."),
            MathQuizQuestion("in_q13", "bac_integrals", "أصلية f(x) = 1/x² هي:", "", listOf("−1/x", "1/x", "ln(x²)", "−2/x³"), 0, "مشتقة −1/x هي +1/x²."),
            MathQuizQuestion("in_q14", "bac_integrals", "أصلية f(x) = 1/(2√x) هي:", "", listOf("√x", "2√x", "1/√x", "x√x"), 0, "من المشتقات الشهيرة: (√x)' = 1/(2√x)."),
            MathQuizQuestion("in_q15", "bac_integrals", "إذا كان f(x) ≥ 0 على [a,b] (a<b) فإن ∫ₐᵇ f(x) dx:", "", listOf("سالب", "غير سالب (≥ 0)", "يساوي 0", "يساوي 1"), 1, "خاصية الموجبية في التكامل.")
        ),
        formulas = listOf(
            MathFormulaCard("in_f1", "bac_integrals", "أصلية", "قوى", "∫xⁿ dx = xⁿ⁺¹/(n+1) + C  (n ≠ −1)", "زيد للأس واحد واقسم عليه"),
            MathFormulaCard("in_f2", "bac_integrals", "أصلية", "كسر مشتق", "∫u'/u dx = ln|u| + C", "إذا البسط مشتق المقام → ln!"),
            MathFormulaCard("in_f3", "bac_integrals", "أصلية", "أسية", "∫u'·eᵘ dx = eᵘ + C", "وفر u' جنب eᵘ والباقي واجد"),
            MathFormulaCard("in_f4", "bac_integrals", "تجزئة", "المكاملة بالتجزئة", "∫u·v' = [u·v] − ∫u'·v", "اختيار u بقاعدة ALPES: لوغاريتم ← كثير حدود ← أسية"),
            MathFormulaCard("in_f5", "bac_integrals", "مساحات", "القيمة المتوسطة", "μ = [1/(b−a)] · ∫ₐᵇ f(x) dx", "المساحة مقسومة على عرض المجال"),
            MathFormulaCard("in_f6", "bac_integrals", "مساحات", "المساحة بين منحنيين", "S = ∫ₐᵇ |f(x) − g(x)| dx × u.a", "الفوقاني ناقص التحتاني × u.a"),
            MathFormulaCard("in_f7", "bac_integrals", "حجوم", "حجم الدوران", "V = π · ∫ₐᵇ [f(x)]² dx × u.v", "دوران حول محور الفواصل")
        )
    )
}
