package com.example.teacher

/**
 * Rich extra BAC exercises, quizzes, and formula cards organized by unit ID,
 * merged into [BacMathCurriculum] to keep each source file focused and modular.
 */
object BacMathStreamExpansions {

    val extraExercisesByUnit: Map<String, List<MathExercise>> = mapOf(
        "bac_functions" to listOf(
            MathExercise(
                id = "fn_ex14",
                unitId = "bac_functions",
                title = "دالة ناطقة وتعيين المقارب المائل (علوم + تسيير)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "أساسي في الباك",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "f(x) = (x² + 2x + 4) / (x + 1) المعرّفة على ℝ\\{−1}.",
                formulaDisplay = "f(x) = x + 1 + 3/(x + 1)",
                subQuestions = listOf(
                    "تحقّق من الكتابة أعلاه.",
                    "استنتج معادلة المقارب المائل والوضعية النسبية لـ (Cf) بالنسبة إليه."
                ),
                hints = listOf("احسب f(x) − (x + 1)."),
                solutionSteps = listOf(
                    "(x+1) + 3/(x+1) = [(x+1)² + 3]/(x+1) = (x²+2x+4)/(x+1).",
                    "lim(±∞) 3/(x+1) = 0 ⇒ (Δ): y = x+1 مقارب مائل. الوضعية: تحت من أجل x < −1، فوق من أجل x > −1."
                ),
                finalAnswer = "مقارب مائل y = x+1 | تحت عند x<−1، فوق عند x>−1."
            ),
            MathExercise(
                id = "fn_ex15",
                unitId = "bac_functions",
                title = "مركز تناظر لمنحنى دالة تناظرية (آداب + علوم)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "مشهور في الباك",
                streams = BacStream.ALL_STREAMS,
                statement = "أثبت أن النقطة Ω(1, 2) مركز تناظر لمنحنى الدالة f(x) = (2x + 1) / (x − 1).",
                formulaDisplay = "f(2a - x) + f(x) = 2b",
                subQuestions = listOf(
                    "تحقّق أن مجموعة التعريف متناظرة بالنسبة إلى 1.",
                    "احسب f(2 − x) + f(x)."
                ),
                hints = listOf("عوّض x بـ 2−x في عبارة f."),
                solutionSteps = listOf(
                    "إذا x ≠ 1 فإن 2−x ≠ 1 (متناظرة).",
                    "f(2−x) = [2(2−x)+1]/[(2−x)−1] = (5−2x)/(1−x) = (2x−5)/(x−1).",
                    "f(2−x) + f(x) = (2x−5+2x+1)/(x−1) = (4x−4)/(x−1) = 4 = 2(2) ⇒ Ω(1,2) مركز تناظر!"
                ),
                finalAnswer = "f(2−x) + f(x) = 4 ⇒ Ω(1, 2) مركز تناظر."
            )
        ),
        "bac_exp_ln" to listOf(
            MathExercise(
                id = "el_ex9",
                unitId = "bac_exp_ln",
                title = "متراجحات أسية متقدمة (علوم + تقني + رياضيات)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تثبيت المهارات",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "حل في ℝ: (1) e^(2x) − 3eˣ + 2 = 0  |  (2) eˣ − e⁻ˣ ≥ 0.",
                formulaDisplay = "ضع X = eˣ > 0",
                subQuestions = listOf(
                    "حل المعادلة (1) بتغيير المتغير X = eˣ.",
                    "حل المتراجحة (2) بضرب الطرفين في eˣ."
                ),
                hints = listOf("eˣ > 0 دوماً، لذا الضرب فيه لا يغيّر اتجاه المتراجحة!"),
                solutionSteps = listOf(
                    "(1): X²−3X+2 = 0 ⇒ X=1 أو X=2 ⇒ eˣ=1 (x=0) أو eˣ=2 (x=ln 2).",
                    "(2): e^(2x) − 1 ≥ 0 ⇔ e^(2x) ≥ 1 ⇔ 2x ≥ 0 ⇔ x ≥ 0."
                ),
                finalAnswer = "(1) {0, ln 2}  |  (2) [0, +∞[."
            ),
            MathExercise(
                id = "el_ex10",
                unitId = "bac_exp_ln",
                title = "نهاية ln بالتبديل والعدد المشتق",
                difficulty = ExerciseDifficulty.HARD,
                tag = "تقني + رياضيات",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "احسب النهايتين باستعمال العدد المشتق:",
                formulaDisplay = "A = lim(x→1) ln(x)/(x-1)  |  B = lim(x→0) (e^(3x)-1)/x",
                subQuestions = listOf("احسب A و B بالتفصيل."),
                hints = listOf("ln'(1) = 1/1 = 1."),
                solutionSteps = listOf(
                    "A = lim (ln x − ln 1)/(x − 1) = ln'(1) = 1.",
                    "B = 3 · lim (e^(3x) − e⁰)/(3x) = 3 · exp'(0) = 3."
                ),
                finalAnswer = "A = 1  |  B = 3."
            )
        ),
        "bac_sequences" to listOf(
            MathExercise(
                id = "sq_ex12",
                unitId = "bac_sequences",
                title = "إثبات متتالية هندسية عبر ln (تسيير + علوم)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "باك مميّز",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "نضع uₙ₊₁ = e² · uₙ مع u₀ = 1، ونعرّف vₙ = ln(uₙ).",
                formulaDisplay = "vₙ = ln(uₙ)   |   uₙ₊₁ = e²·uₙ",
                subQuestions = listOf(
                    "بيّن أن (vₙ) متتالية حسابية أساسها 2.",
                    "استنتج vₙ ثم uₙ بدلالة n."
                ),
                hints = listOf("ln(e²·uₙ) = 2 + ln(uₙ)!"),
                solutionSteps = listOf(
                    "vₙ₊₁ = ln(e²·uₙ) = 2 + vₙ ⇒ حسابية أساسها r = 2 و v₀ = ln(1) = 0.",
                    "vₙ = 2n ⇒ uₙ = e^(2n)."
                ),
                finalAnswer = "vₙ = 2n  |  uₙ = e^(2n)."
            ),
            MathExercise(
                id = "sq_ex13",
                unitId = "bac_sequences",
                title = "متتالية حسابية وتوفير شهري (آداب + لغات)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "مسألة حياتية",
                streams = BacStream.ALL_STREAMS,
                statement = "يوفر تلميذ 1,000 دج في الشهر الأول، ويزيد كل شهر 200 دج عن الشهر السابق لمدة 12 شهراً.",
                formulaDisplay = "u₁ = 1000  |  r = 200  |  n = 12",
                subQuestions = listOf(
                    "كم يوفّر في الشهر 12؟",
                    "ما مجموع ما وفّره خلال السنة كاملة؟"
                ),
                hints = listOf("u₁₂ = u₁ + 11r."),
                solutionSteps = listOf(
                    "u₁₂ = 1000 + 11×200 = 3,200 دج.",
                    "S = 12 × (1000 + 3200)/2 = 6 × 4200 = 25,200 دج."
                ),
                finalAnswer = "الشهر 12: 3,200 دج | المجموع: 25,200 دج."
            ),
            MathExercise(
                id = "sq_ex14",
                unitId = "bac_sequences",
                title = "متتالية حسابية من العلاقة التراجعية (آداب ولغات)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "باك آداب + لغات",
                streams = BacStream.LIT_AND_LANG,
                statement = "نعتبر المتتالية (uₙ) المعرّفة بـ u₀ = 3 و uₙ₊₁ = uₙ − 4.",
                formulaDisplay = "uₙ = 3 - 4n",
                subQuestions = listOf(
                    "حدّد طبيعة المتتالية وأساسها.",
                    "ادرس اتجاه تغيرها واحسب الحد u₁₀."
                ),
                hints = listOf("uₙ₊₁ − uₙ = −4 ثابت وسالب."),
                solutionSteps = listOf(
                    "حسابية أساسها r = −4 وحدّها الأول u₀ = 3.",
                    "بما أن r = −4 < 0 فالمتتالية متناقصة تماماً. u₁₀ = 3 − 4(10) = −37."
                ),
                finalAnswer = "حسابية r=−4، متناقصة تماماً، u₁₀ = −37."
            )
        ),
        "bac_integrals" to listOf(
            MathExercise(
                id = "in_ex8",
                unitId = "bac_integrals",
                title = "القيمة المتوسطة لدالة أسية",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تطبيق فيزياء + رياضيات",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "احسب القيمة المتوسطة للدالة f(x) = eˣ على المجال [0, ln 4].",
                formulaDisplay = "m = (1 / (b-a)) ∫ₐᵇ f(x) dx",
                subQuestions = listOf("احسب التكامل ثم القيمة المتوسطة m."),
                hints = listOf("الدالة الأصلية لـ eˣ هي نفسها eˣ!"),
                solutionSteps = listOf(
                    "∫₀^(ln 4) eˣ dx = e^(ln 4) − e⁰ = 4 − 1 = 3.",
                    "m = 3 / (ln 4 − 0) = 3 / (2 ln 2)."
                ),
                finalAnswer = "m = 3 / (2 ln 2) ≈ 2.16."
            ),
            MathExercise(
                id = "in_ex9",
                unitId = "bac_integrals",
                title = "حساب مساحة محصورة بين منحنى ومستقيم",
                difficulty = ExerciseDifficulty.HARD,
                tag = "سؤال ختامي في الباك",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "احسب مساحة الحيز المحصور بين (Cf): y = x² والمستقيم (Δ): y = x على [0, 1].",
                formulaDisplay = "A = ∫₀¹ (x - x²) dx",
                subQuestions = listOf(
                    "تحقّق أن x ≥ x² على [0, 1].",
                    "احسب المساحة A بـ u.a."
                ),
                hints = listOf("x − x² = x(1−x) ≥ 0 على [0,1]."),
                solutionSteps = listOf(
                    "على [0,1]: x ≥ 0 و 1−x ≥ 0 ⇒ x ≥ x².",
                    "A = [x²/2 − x³/3]₀¹ = 1/2 − 1/3 = 1/6 u.a."
                ),
                finalAnswer = "A = 1/6 u.a."
            )
        ),
        "bac_complex" to listOf(
            MathExercise(
                id = "cx_ex10",
                unitId = "bac_complex",
                title = "الجذران التربيعيان لعدد مركب غير حقيقي",
                difficulty = ExerciseDifficulty.HARD,
                tag = "رياضيات + تقني + علوم",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "أوجد الجذرين التربيعيين للعدد المركب Z = 3 + 4i.",
                formulaDisplay = "δ = x + iy  |  δ² = 3 + 4i",
                subQuestions = listOf(
                    "اكتب الجملة المكافئة لـ δ² = 3 + 4i مع |δ|² = |Z|.",
                    "استنتج الجذرين δ₁ و δ₂."
                ),
                hints = listOf("|Z| = √(9+16) = 5 ⇒ x²+y²=5 و x²−y²=3."),
                solutionSteps = listOf(
                    "x² + y² = 5، x² − y² = 3، و 2xy = 4 > 0.",
                    "بالجمع: 2x² = 8 ⇒ x = ±2. بالطرح: 2y² = 2 ⇒ y = ±1. لأن xy > 0 لهما نفس الإشارة: δ₁ = 2 + i و δ₂ = −2 − i."
                ),
                finalAnswer = "δ₁ = 2 + i  |  δ₂ = -2 - i."
            ),
            MathExercise(
                id = "cx_ex11",
                unitId = "bac_complex",
                title = "إخطاط cos²(x) باستعمال صيغة أولير",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "رياضيات + تقني",
                streams = BacStream.MATH_TECH,
                statement = "أخطّط cos²(x) ثم استنتج ∫₀^(π/2) cos²(x) dx.",
                formulaDisplay = "cos x = (e^(ix) + e^(-ix)) / 2",
                subQuestions = listOf(
                    "ربّع صيغة أولير لإظهار cos(2x).",
                    "احسب التكامل على [0, π/2]."
                ),
                hints = listOf("e^(2ix) + e^(-2ix) = 2cos(2x)."),
                solutionSteps = listOf(
                    "cos²(x) = [e^(2ix) + 2 + e^(-2ix)] / 4 = [2cos(2x) + 2] / 4 = (1 + cos 2x)/2.",
                    "∫₀^(π/2) (1 + cos 2x)/2 dx = [x/2 + sin(2x)/4]₀^(π/2) = π/4."
                ),
                finalAnswer = "cos²x = (1+cos 2x)/2 | التكامل = π/4."
            )
        ),
        "bac_probability" to listOf(
            MathExercise(
                id = "pr_ex9",
                unitId = "bac_probability",
                title = "حساب عدد كلمات المرور (قوائم وترتيبات)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "ممتع وتطبيقي",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "قفل هاتف مكوّن من 4 أرقام من 0 إلى 9.",
                formulaDisplay = "10 أرقام {0..9}  |  طول الرمز 4",
                subQuestions = listOf(
                    "كم رمزاً ممكناً إذا كان التكرار مسموحاً؟",
                    "كم رمزاً ممكناً إذا كانت الأرقام الأربعة مختلفة؟"
                ),
                hints = listOf("التكرار مسموح = قائمة 10⁴، بدون تكرار = ترتيبة A(10,4)."),
                solutionSteps = listOf(
                    "مع التكرار: 10⁴ = 10,000 رمز.",
                    "بدون تكرار: A(10,4) = 10×9×8×7 = 5,040 رمزاً."
                ),
                finalAnswer = "10,000 | 5,040."
            ),
            MathExercise(
                id = "pr_ex10",
                unitId = "bac_probability",
                title = "سحب 3 كرات مع متغير عشوائي لعدد الكرات البيضاء",
                difficulty = ExerciseDifficulty.HARD,
                tag = "تسيير + علوم",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "كيس فيه 4 بيضاء و 2 سوداء. نسحب 2 معاً وليكن X عدد الكرات البيضاء المسحوبة.",
                formulaDisplay = "4B + 2N = 6  |  سحب 2 معاً",
                subQuestions = listOf(
                    "أعطِ قانون احتمال X.",
                    "احسب E(X)."
                ),
                hints = listOf("الكل C(6,2) = 15."),
                solutionSteps = listOf(
                    "P(X=0)=C(2,2)/15=1/15 | P(X=1)=4×2/15=8/15 | P(X=2)=C(4,2)/15=6/15.",
                    "E(X) = 0 + 8/15 + 12/15 = 20/15 = 4/3."
                ),
                finalAnswer = "E(X) = 4/3."
            )
        ),
        "bac_arithmetic" to listOf(
            MathExercise(
                id = "ar_ex11",
                unitId = "bac_arithmetic",
                title = "اختبار قابلية القسمة على 11 بالموافقات (آداب + رياضيات)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "خدعة ذكية",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "نريد معرفة إن كان العدد 9284 يقبل القسمة على 11 بدون قسمة مطوّلة!",
                formulaDisplay = "10 ≡ -1 [11] ⇒ 10ⁿ ≡ (-1)ⁿ [11]",
                subQuestions = listOf(
                    "طبّق قاعدة الموافقات بترديد 11 على 9284.",
                    "استنتج هل يقبل القسمة على 11."
                ),
                hints = listOf("9284 = 9×10³ + 2×10² + 8×10 + 4."),
                solutionSteps = listOf(
                    "9(−1) + 2(1) + 8(−1) + 4(1) = −9 + 2 − 8 + 4 = −11 ≡ 0 [11]!",
                    "نعم! 9284 = 11 × 844 يقبل القسمة على 11."
                ),
                finalAnswer = "−11 ≡ 0 [11] ⇒ يقبل القسمة على 11."
            ),
            MathExercise(
                id = "ar_ex12",
                unitId = "bac_arithmetic",
                title = "تعيين PGCD(2n+1, 3n+2) بالجمع والاختزال (رياضيات/تقني)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "موضوع بكالوريا",
                streams = BacStream.MATH_TECH,
                statement = "ليكن d = PGCD(2n+1, 3n+2) من أجل n ∈ ℕ.",
                formulaDisplay = "d | (2n+1)  و  d | (3n+2)",
                subQuestions = listOf(
                    "برهن أن d = 1 من أجل كل n ∈ ℕ."
                ),
                hints = listOf("تخلّص من n: 2(3n+2) − 3(2n+1)."),
                solutionSteps = listOf(
                    "d يقسم 2(3n+2) − 3(2n+1) = 6n+4 − 6n−3 = 1.",
                    "بما أن d > 0 و d يقسم 1 فإن d = 1 دائماً!"
                ),
                finalAnswer = "d = 1 لكل n ∈ ℕ."
            ),
            MathExercise(
                id = "ar_ex13",
                unitId = "bac_arithmetic",
                title = "باقي مجموع قوى كبيرة بترديد 7 (آداب وفلسفة)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "باك آداب 100%",
                streams = BacStream.LIT_AND_LANG,
                statement = "بيّن أن العدد A = 6²⁰²⁶ + 8²⁰²⁵ − 2 يقبل القسمة على 7.",
                formulaDisplay = "6 ≡ -1 [7]   |   8 ≡ 1 [7]",
                subQuestions = listOf(
                    "استبدل 6 و 8 بموافقاتهما البسيطة بترديد 7.",
                    "احسب A بترديد 7 واستنتج."
                ),
                hints = listOf("(−1) زوجي = 1، و 1 لأي أس = 1!"),
                solutionSteps = listOf(
                    "6²⁰²⁶ ≡ (−1)²⁰²⁶ = 1 [7]، و 8²⁰²⁵ ≡ 1²⁰²⁵ = 1 [7].",
                    "A ≡ 1 + 1 − 2 = 0 [7] ⇒ A يقبل القسمة على 7!"
                ),
                finalAnswer = "A ≡ 0 [7] (يقبل القسمة على 7)."
            )
        ),
        "bac_space_diff" to listOf(
            MathExercise(
                id = "sd_ex9",
                unitId = "bac_space_diff",
                title = "مجموع مستويين متعامدين (علوم + رياضيات)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تحقّق سريع",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "(P₁): x − 2y + z = 3 و (P₂): 2x + y = 5.",
                formulaDisplay = "n₁·n₂ = 0 ⇔ P₁ ⊥ P₂",
                subQuestions = listOf(
                    "بيّن أن المستويين متعامدان."
                ),
                hints = listOf("n₁(1,−2,1) و n₂(2,1,0)."),
                solutionSteps = listOf(
                    "n₁·n₂ = 1(2) + (−2)(1) + 1(0) = 2 − 2 + 0 = 0 ⇒ متعامدان!"
                ),
                finalAnswer = "n₁·n₂ = 0 ⇒ (P₁) ⊥ (P₂)."
            ),
            MathExercise(
                id = "sd_ex10",
                unitId = "bac_space_diff",
                title = "تقدير مبيعات بمستقيم الانحدار (تسيير)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "باك تسيير",
                streams = setOf(BacStream.GEST),
                statement = "معادلة مستقيم الانحدار لمبيعات شركة هي y = 4.5x + 12 (x ترتيب السنة، y بالمليون).",
                formulaDisplay = "y = 4.5x + 12",
                subQuestions = listOf(
                    "قدّر المبيعات المتوقعة في السنة x = 10.",
                    "في أي سنة تتجاوز المبيعات 75 مليوناً؟"
                ),
                hints = listOf("حل 4.5x + 12 > 75."),
                solutionSteps = listOf(
                    "عند x = 10: y = 45 + 12 = 57 مليوناً.",
                    "4.5x > 63 ⇒ x > 14 ⇒ ابتداءً من السنة 15."
                ),
                finalAnswer = "57 مليوناً | تتجاوز 75 في السنة 15."
            )
        )
    )

    val extraQuizzesByUnit: Map<String, List<MathQuizQuestion>> = mapOf(
        "bac_functions" to listOf(
            MathQuizQuestion("fn_q21", "bac_functions", "مشتقة الدالة f(x) = 1/x² هي:", "", listOf("-2/x³", "2/x³", "-1/x³", "1/(2x)"), 0, "نكتب x⁻² فمشتقتها −2x⁻³ = −2/x³."),
            MathQuizQuestion("fn_q22", "bac_functions", "إذا كان f''(x) ينعدم ويغيّر إشارته عند x₀، فالنقطة (x₀, f(x₀)) هي:", "", listOf("نقطة انعطاف", "قيمة حدية كبرى", "مقارب عمودي", "مركز تناظر"), 0, "تغير تقعر المنحنى يعطي نقطة انعطاف!"),
            MathQuizQuestion("fn_q23", "bac_functions", "الدالة f(x) = x³ + x هي دالة:", "", listOf("فردية", "زوجية", "دورية", "ثابتة"), 0, "f(−x) = −x³−x = −f(x) ⇒ فردية."),
            MathQuizQuestion("fn_q24", "bac_functions", "إذا كان f'(x₀) = 0 فالمماس عند x₀ يكون:", "", listOf("أفقياً (موازياً لمحور الفواصل)", "عمودياً", "مائلاً بـ 45°", "غير موجود"), 0, "معامل التوجيه 0 يعني مستقيم أفقي y = f(x₀).")
        ),
        "bac_exp_ln" to listOf(
            MathQuizQuestion("el_q19", "bac_exp_ln", "مشتقة ln(2x + 1) هي:", "", listOf("2/(2x+1)", "1/(2x+1)", "2·ln(2x+1)", "2x/(2x+1)"), 0, "مشتقة ln(u) هي u'/u.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("el_q20", "bac_exp_ln", "قيمة ln(e³) − e^(ln 2) هي:", "", listOf("1", "5", "e", "0"), 0, "3 − 2 = 1!", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("el_q21", "bac_exp_ln", "حل المعادلة eˣ = −3 في ℝ هو:", "", listOf("مجموعة خالية ∅", "ln(-3)", "-ln(3)", "0"), 0, "eˣ > 0 دوماً، مستحيل تساوي −3!", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("el_q22", "bac_exp_ln", "مجموعة تعريف ln(x² + 1) هي:", "", listOf("ℝ كلها", "]0, +∞[", "[-1, 1]", "ℝ\\{0}"), 0, "x² + 1 ≥ 1 > 0 دوماً!", streams = BacStream.SCIENTIFIC_AND_GEST)
        ),
        "bac_sequences" to listOf(
            MathQuizQuestion("sq_q19", "bac_sequences", "متتالية حسابية u₁ = 5 و r = −2، ما قيمة u₄؟", "", listOf("-1", "1", "11", "-3"), 0, "u₄ = 5 + 3(−2) = −1."),
            MathQuizQuestion("sq_q20", "bac_sequences", "إذا كان u₀ = 1 و uₙ₊₁ = 3uₙ فإن u₃ =", "", listOf("27", "9", "10", "81"), 0, "uₙ = 3ⁿ ⇒ u₃ = 27."),
            MathQuizQuestion("sq_q21", "bac_sequences", "متتالية uₙ = (−2)ⁿ عند n→+∞:", "", listOf("متباعدة بلا نهاية", "تؤول إلى 0", "تؤول إلى +∞", "تؤول إلى −∞"), 0, "تتذبذب وتتضخم إشارة ومقداراً!"),
            MathQuizQuestion("sq_q22", "bac_sequences", "إذا كان 1 + q + q² + ... (|q|<1) فمجموعها النهائي هو:", "", listOf("1 / (1 - q)", "1 / (1 + q)", "q / (1 - q)", "+∞"), 0, "لأن qⁿ → 0 عندما |q| < 1!", streams = BacStream.SCIENTIFIC_AND_GEST)
        ),
        "bac_integrals" to listOf(
            MathQuizQuestion("in_q16", "bac_integrals", "قيمة ∫₂² f(x) dx لأي دالة مستمرة تساوي:", "", listOf("0", "2", "f(2)", "1"), 0, "المجال عرضه 0 فالمساحة 0.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("in_q17", "bac_integrals", "الدالة الأصلية لـ 2e^(2x) هي:", "", listOf("e^(2x)", "2e^(2x)", "4e^(2x)", "0.5e^(2x)"), 0, "مشتقة e^(2x) هي 2e^(2x).", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("in_q18", "bac_integrals", "إذا ∫₁³ f = 5 و ∫₃⁶ f = −2 فإن ∫₁⁶ f =", "", listOf("3", "7", "-7", "10"), 0, "علاقة شال: 5 + (−2) = 3.", streams = BacStream.SCIENTIFIC_AND_GEST)
        ),
        "bac_complex" to listOf(
            MathQuizQuestion("cx_q19", "bac_complex", "العدد z = −1 + i يقع في الربع:", "", listOf("الثاني", "الأول", "الثالث", "الرابع"), 0, "Re = −1 < 0 و Im = +1 > 0 ⇒ الربع الثاني.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q20", "bac_complex", "ما طويلة z = 1 − i ؟", "", listOf("√2", "2", "0", "1"), 0, "√(1² + (−1)²) = √2.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q21", "bac_complex", "مقلوب z̄ هو مرافق:", "", listOf("1/z", "-z", "z²", "|z|"), 0, "المرافق يحفظ القسمة والضرب.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q22", "bac_complex", "صورة المبدأ O بالدوران R(O, π/2) هي:", "", listOf("O نفسها", "النقطة (0,1)", "النقطة (1,0)", "(-1,0)"), 0, "المركز دوماً نقطة صامدة!", streams = BacStream.SCIENTIFIC_ONLY)
        ),
        "bac_probability" to listOf(
            MathQuizQuestion("pr_q19", "bac_probability", "قيمة C(n, n) دائماً تساوي:", "", listOf("1", "n", "0", "n!"), 0, "طريقة واحدة لاختيار الكل.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q20", "bac_probability", "رمي زهر متوازن: ما احتمال ظهور عدد أولي؟", "", listOf("1/2", "1/3", "2/3", "1/6"), 0, "الأعداد الأولية {2, 3, 5} = 3 من 6 = 1/2.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q21", "bac_probability", "قيمة C(5, 3) تساوي C(5, ?):", "", listOf("2", "3 فقط", "1", "4"), 0, "C(5,3) = C(5, 5−3) = C(5,2) = 10.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q22", "bac_probability", "إذا كان A ⊂ B فإن P(A ∩ B) =", "", listOf("P(A)", "P(B)", "0", "P(A)·P(B)"), 0, "تقاطع مجموعة مع ما يحتويها هو هي نفسها.", streams = BacStream.SCIENTIFIC_AND_GEST)
        ),
        "bac_arithmetic" to listOf(
            MathQuizQuestion("ar_q19", "bac_arithmetic", "باقي قسمة 2026 على 2 هو:", "", listOf("0", "1", "2", "6"), 0, "عدد زوجي ⇒ باقي 0.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q20", "bac_arithmetic", "إذا كان x ≡ 2 [4] و y ≡ 3 [4] فباقي x + y على 4:", "", listOf("1", "5", "0", "2"), 0, "2 + 3 = 5 ≡ 1 [4].", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q21", "bac_arithmetic", "أي عدد يقبل القسمة على 9 إذا كان:", "", listOf("مجموع أرقامه يقبل القسمة على 9", "آحاده 9 فقط", "رقمه الأول 9", "عدداً فردياً"), 0, "لأن 10ⁿ ≡ 1 [9]!", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q22", "bac_arithmetic", "إذا كان PGCD(a, b) = 1 فإن PPCM(a, b) =", "", listOf("|a · b|", "1", "a + b", "a / b"), 0, "من العلاقة PGCD × PPCM = |ab|.", streams = BacStream.MATH_TECH)
        ),
        "bac_space_diff" to listOf(
            MathQuizQuestion("sd_q17", "bac_space_diff", "شعاع ناظمي للمستوي y = 5 هو:", "", listOf("(0, 1, 0)", "(1, 0, 0)", "(0, 0, 1)", "(0, 5, 0)"), 0, "معادلة المستوي 0x + 1y + 0z − 5 = 0.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q18", "bac_space_diff", "إذا كان y' = −y و y(0) = 5 فإن y(x) =", "", listOf("5e^(-x)", "-5e^(-x)", "5e^x", "5 - x"), 0, "الحل الخاص C·e^(-x) مع C = 5.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q19", "bac_space_diff", "الارتباط الخطي يقال إنه قوي إذا كان معامل الارتباط |r|:", "", listOf("قريباً من 1", "قريباً من 0", "يساوي 0.1", "أكبر من 2"), 0, "معامل الارتباط دوماً بين −1 و +1.", streams = setOf(BacStream.GEST))
        )
    )

    val extraFormulasByUnit: Map<String, List<MathFormulaCard>> = mapOf(
        "bac_functions" to listOf(
            MathFormulaCard("fn_f11", "bac_functions", "تناظر", "مركز التناظر Ω(a,b)", "f(2a - x) + f(x) = 2b", "عوض x بـ 2a−x واجمع مع f(x)!"),
            MathFormulaCard("fn_f12", "bac_functions", "تناظر", "محور التناظر x = a", "f(2a - x) = f(x)", "صورة النظير = نفس الصورة!")
        ),
        "bac_complex" to listOf(
            MathFormulaCard("cx_f10", "bac_complex", "تحويلات", "التحاكي والدوران", "تحاكي: z'-ω=k(z-ω) | دوران: z'-ω=e^(iθ)(z-ω)", "النسبة k حقيقية للتحاكي وطويلتها 1 للدوران.", BacStream.SCIENTIFIC_ONLY)
        ),
        "bac_arithmetic" to listOf(
            MathFormulaCard("ar_f9", "bac_arithmetic", "قابلية القسمة", "قواعد 3 و 9 و 11", "10ⁿ≡1 [9]  |  10ⁿ≡(-1)ⁿ [11]", "الجمع المباشر لـ 9، والمتناوب (+−) لـ 11!", setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH))
        ),
        "bac_probability" to listOf(
            MathFormulaCard("pr_f10", "bac_probability", "توزيعات", "برنولي", "P(X=k) = C(n,k)·pᵏ·(1-p)^(n-k)", "k نجاح من n تجربة مستقلة.", BacStream.SCIENTIFIC_ONLY)
        )
    )

    fun enrich(unit: MathUnit): MathUnit {
        val ex = extraExercisesByUnit[unit.id].orEmpty()
        val qz = extraQuizzesByUnit[unit.id].orEmpty()
        val fm = extraFormulasByUnit[unit.id].orEmpty()
        if (ex.isEmpty() && qz.isEmpty() && fm.isEmpty()) return unit
        return unit.copy(
            exercises = unit.exercises + ex,
            quizzes = unit.quizzes + qz,
            formulas = unit.formulas + fm
        )
    }
}
