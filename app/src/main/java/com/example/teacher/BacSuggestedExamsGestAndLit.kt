package com.example.teacher

/**
 * Full `/20` suggested Baccalaureate Mathematics exams for:
 *  - GEST (تسيير واقتصاد — 3 exercises = 20 pts, 3h30, coeff 5)
 *  - PHILO (آداب وفلسفة — 3 exercises = 20 pts, 2h30, coeff 2 — strictly NO exp/ln/complex!)
 *  - LANG (لغات أجنبية — 3 exercises = 20 pts, 2h30, coeff 2 — strictly NO exp/ln/complex!)
 */
object BacSuggestedExamsGestAndLit {
    val exams: List<BacFullSuggestedExam> = listOf(
        // ==================== GEST — FULL SUGGESTED EXAM (/20) ====================
        BacFullSuggestedExam(
            id = "full_gest_1",
            editionBadge = "الموضوع المقترح 01 • شعبة تسيير واقتصاد (معامل 5)",
            title = "بكالوريا تجريبي شامل — تسيير واقتصاد (مالية + احتمالات + دالة اقتصادية)",
            stream = BacStream.GEST,
            durationMinutes = 210,
            coefficient = 5,
            accentHex = 0xFF0F766E,
            goldenIdeas = listOf(
                "الفائدة المركبة وحساب عدد السنوات باستعمال ln",
                "الاحتمالات والتوفيقات وقانون الاحتمال",
                "دراسة دالة اقتصادية: الكلفة الحدية والربح الأعظمي",
                "حساب مرونة الطلب وتفسيرها اقتصادياً"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "gest1_ex1",
                    code = "التمرين الأول (05 نقاط) • المتتاليات المالية",
                    title = "الفائدة المركبة ومضاعفة رأس المال",
                    totalPoints = 5f,
                    streams = setOf(BacStream.GEST),
                    topicBadge = "مالية",
                    accentHex = 0xFF0F766E,
                    difficultyLabel = "05 نقاط",
                    intro = "وضع شخص مبلغاً مالياً قدره C₀ = 200 000 DA في بنك بفائدة مركبة سنوية نسبتها 5%.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب المبلغ C₁ بعد سنة واحدة و C₂ بعد سنتين.",
                                    points = 1.5f,
                                    correctionText = "الزيادة بنسبة 5% تعني الضرب في 1.05.",
                                    correctionFormula = "C₁ = 210000 DA  |  C₂ = 220500 DA"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "بيّن أن (Cₙ) متتالية هندسية واكتب عبارة حدها العام Cₙ بدلالة n.",
                                    points = 1.5f,
                                    correctionText = "Cₙ₊₁ = 1.05 × Cₙ، إذن هندسية أساسها q = 1.05.",
                                    correctionFormula = "Cₙ = 200000 × (1.05)ⁿ"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "بعد كم سنة يتضاعف المبلغ الأولي على الأقل؟ (استعمل ln).",
                                    points = 2.0f,
                                    correctionText = "(1.05)ⁿ ≥ 2 ⇒ n·ln(1.05) ≥ ln(2) ⇒ n ≥ 14.21، نقرّب للأعلى.",
                                    correctionFormula = "n ≥ ln(2)/ln(1.05) ≈ 14.2 ⇒ بعد 15 سنة"
                                )
                            )
                        )
                    ),
                    gradingTip = "في مسائل السنوات باللوغاريتم قرّب دائماً إلى العدد الطبيعي الأكبر!"
                ),
                BacOfficialExamPaper(
                    id = "gest1_ex2",
                    code = "التمرين الثاني (04 نقاط) • الاحتمالات",
                    title = "سحب ملفات عشوائياً وقانون الاحتمال",
                    totalPoints = 4f,
                    streams = setOf(BacStream.GEST),
                    topicBadge = "احتمالات",
                    accentHex = 0xFFDB2777,
                    difficultyLabel = "04 نقاط",
                    intro = "في مؤسسة 10 ملفات: 6 مقبولة و 4 مرفوضة. نختار عشوائياً في آن واحد ملفين.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب احتمال الحادثة A: «الملفان مقبولان معاً».",
                                    points = 2.0f,
                                    correctionText = "عدد الحالات الكلي C₁₀² = 45.",
                                    correctionFormula = "P(A) = C₆²/C₁₀² = 15/45 = 1/3"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب احتمال الحادثة B: «ملف واحد مقبول على الأقل».",
                                    points = 2.0f,
                                    correctionText = "بالحادثة العكسية: كلاهما مرفوض.",
                                    correctionFormula = "P(B) = 1 − C₄²/C₁₀² = 1 − 6/45 = 13/15"
                                )
                            )
                        )
                    ),
                    gradingTip = "استعمل الحادثة العكسية كلما رأيت عبارة «على الأقل واحد»!"
                ),
                BacOfficialExamPaper(
                    id = "gest1_ex3",
                    code = "التمرين الثالث — المسألة الاقتصادية (11 نقطة)",
                    title = "دالة الكلفة، الربح الأعظمي، ومرونة الطلب",
                    totalPoints = 11f,
                    streams = setOf(BacStream.GEST),
                    topicBadge = "مسألة 11 ن",
                    accentHex = 0xFF1877F2,
                    difficultyLabel = "11 نقطة",
                    intro = "تُنتج مؤسسة x طناً (x ∈ [0 ; 10]). الكلفة الإجمالية بآلاف الدنانير هي C(x) = x³ − 9x² + 27x + 20، وسعر بيع الطن 27 ألف دينار.",
                    parts = listOf(
                        BacExamPart(
                            label = "الجزء الأول (I): دالة الكلفة والربح",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب دالة الكلفة الحدية C'(x) واستنتج أن الكلفة الإجمالية متزايدة.",
                                    points = 2.5f,
                                    correctionText = "C'(x) = 3x² − 18x + 27 = 3(x − 3)² ≥ 0 على [0 ; 10].",
                                    correctionFormula = "C'(x) = 3(x − 3)² ≥ 0"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "عبّر عن الإيراد R(x) والربح B(x) = R(x) − C(x) بدلالة x.",
                                    points = 2.5f,
                                    correctionText = "R(x) = 27x، نطرح C(x) بعناية مع توزيع الإشارة السالبة.",
                                    correctionFormula = "B(x) = −x³ + 9x² − 20"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "ادرس اتجاه تغير B(x) وحدّد الإنتاج الذي يحقق أقصى ربح وقيمة هذا الربح.",
                                    points = 3.0f,
                                    correctionText = "B'(x) = −3x² + 18x = −3x(x − 6) تنعدم عند 0 و 6: الربح أعظمي عند x = 6 أطنان!",
                                    correctionFormula = "B(6) = −216 + 324 − 20 = 88 (ألف دينار)"
                                )
                            )
                        ),
                        BacExamPart(
                            label = "الجزء الثاني (II): مرونة الطلب",
                            intro = "دالة الطلب على المنتوج تعطى بـ f(x) = 100·e^(−0.2x) حيث x السعر.",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب مرونة الطلب E(x) وفسّر طبيعة الطلب عند السعر x = 10.",
                                    points = 3.0f,
                                    correctionText = "بما أن |E(10)| = 2 > 1 فإن الطلب مرن عند السعر 10.",
                                    correctionFormula = "E(x) = x × f'(x)/f(x) = −0.2x  ⇒  E(10) = −2"
                                )
                            )
                        )
                    ),
                    variationTable = BacVariationTableSpec(
                        title = "جدول تغيرات دالة الربح B(x) = −x³ + 9x² − 20 على [0 ; 10]",
                        xValues = listOf("0", "6", "10"),
                        signSegments = listOf("+", "0", "−"),
                        variationPoints = listOf("−20" to false, "88" to true, "−120" to false)
                    ),
                    gradingTip = "اكتب الوحدة الاقتصادية (ألف دينار / طن) في الخاتمة لتضمن النقطة الكاملة!"
                )
            )
        ),

        // ==================== PHILO — FULL SUGGESTED EXAM (/20, NO exp/ln/complex!) ====================
        BacFullSuggestedExam(
            id = "full_philo_1",
            editionBadge = "الموضوع المقترح 01 • شعبة آداب وفلسفة (معامل 2)",
            title = "بكالوريا تجريبي شامل — آداب وفلسفة (موافقات + متتاليات + كثير حدود)",
            stream = BacStream.PHILO,
            durationMinutes = 150,
            coefficient = 2,
            accentHex = 0xFFEA580C,
            goldenIdeas = listOf(
                "بواقي القسمة الإقليدية ودورية قوى 2ⁿ بترديد 7",
                "المتتالية الحسابية ومجموع حدودها المتتابعة",
                "دراسة كثير حدود من الدرجة الثالثة + المماس",
                "مطابق 100% للبرنامج الأدبي (بدون أسية أو لوغاريتم)"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "philo1_ex1",
                    code = "التمرين الأول (07 نقاط) • الموافقات والقسمة في ℤ",
                    title = "الموافقات ودورية البواقي بترديد 7",
                    totalPoints = 7f,
                    streams = setOf(BacStream.PHILO),
                    topicBadge = "موافقات 7 ن",
                    accentHex = 0xFFEA580C,
                    difficultyLabel = "07 نقاط",
                    intro = "نعتبر العددين الطبيعيين a = 2025 و b = 1954.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "عيّن باقي القسمة الإقليدية لكل من a و b على 7.",
                                    points = 2.0f,
                                    correctionText = "2025 = 7 × 289 + 2 و 1954 = 7 × 279 + 1.",
                                    correctionFormula = "2025 ≡ 2 [7]  |  1954 ≡ 1 [7]"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "استنتج باقي قسمة العددين a + b و a × b على 7.",
                                    points = 1.5f,
                                    correctionText = "نعوض كل عدد بباقيه مباشرة.",
                                    correctionFormula = "a + b ≡ 3 [7]  |  a × b ≡ 2 [7]"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "ادرس تبعاً لقيم n باقي قسمة 2ⁿ على 7.",
                                    points = 2.0f,
                                    correctionText = "2⁰ ≡ 1، 2¹ ≡ 2، 2² ≡ 4، 2³ ≡ 1 [7]. الدور = 3.",
                                    correctionFormula = "2^(3k) ≡ 1 | 2^(3k+1) ≡ 2 | 2^(3k+2) ≡ 4 [7]"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "استنتج باقي قسمة 2025¹⁴⁴⁶ + 1954²⁰²⁶ على 7.",
                                    points = 1.5f,
                                    correctionText = "1446 مضاعف لـ 3 فـ 2¹⁴⁴⁶ ≡ 1 [7]، و 1²⁰²⁶ ≡ 1 [7].",
                                    correctionFormula = "1 + 1 ≡ 2 [7]"
                                )
                            )
                        )
                    ),
                    gradingTip = "تأكد دائماً أن الباقي النهائي موجب وأصغر من 7!"
                ),
                BacOfficialExamPaper(
                    id = "philo1_ex2",
                    code = "التمرين الثاني (06 نقاط) • المتتاليات العددية",
                    title = "المتتالية الحسابية والوسط الحسابي والمجموع",
                    totalPoints = 6f,
                    streams = setOf(BacStream.PHILO),
                    topicBadge = "متتاليات 6 ن",
                    accentHex = 0xFF0891B2,
                    difficultyLabel = "06 نقاط",
                    intro = "(uₙ) متتالية حسابية حدها الأول u₀ = 3 وأساسها r = 4.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب الحدود u₁، u₂، و u₃، ثم اكتب عبارة الحد العام uₙ بدلالة n.",
                                    points = 2.0f,
                                    correctionText = "نضيف الأساس r = 4 في كل مرة، والحد العام uₙ = u₀ + n·r.",
                                    correctionFormula = "u₁ = 7 | u₂ = 11 | u₃ = 15 | uₙ = 3 + 4n"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "بيّن أن العدد 2027 حد من حدود المتتالية وعيّن رتبته.",
                                    points = 2.0f,
                                    correctionText = "نحل 3 + 4n = 2027 ⇒ 4n = 2024 ⇒ n = 506 ∈ ℕ.",
                                    correctionFormula = "n = 506 (الحد 507)"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "احسب المجموع S = u₀ + u₁ + ... + u₁₀.",
                                    points = 2.0f,
                                    correctionText = "عدد الحدود 11، و u₁₀ = 3 + 40 = 43.",
                                    correctionFormula = "S = 11 × (3 + 43)/2 = 253"
                                )
                            )
                        )
                    ),
                    gradingTip = "لا تنسَ +1 في عدد الحدود عند حساب المجموع!"
                ),
                BacOfficialExamPaper(
                    id = "philo1_ex3",
                    code = "التمرين الثالث (07 نقاط) • الدالة كثير حدود",
                    title = "دراسة الدالة f(x) = x³ − 3x² + 2 ومعادلة المماس",
                    totalPoints = 7f,
                    streams = setOf(BacStream.PHILO),
                    topicBadge = "دالة 7 ن",
                    accentHex = 0xFF1877F2,
                    difficultyLabel = "07 نقاط",
                    intro = "نعتبر الدالة f المعرّفة على ℝ بالعبارة f(x) = x³ − 3x² + 2.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب النهايتين عند −∞ و +∞.",
                                    points = 1.0f,
                                    correctionText = "نأخذ نهاية الحد الأعلى درجة x³.",
                                    correctionFormula = "lim(x→−∞) f(x) = −∞  |  lim(x→+∞) f(x) = +∞"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب المشتقة f'(x)، ادرس إشارتها وشكّل جدول تغيرات f.",
                                    points = 3.0f,
                                    correctionText = "f'(x) = 3x² − 6x = 3x(x − 2) تنعدم عند 0 و 2. f(0) = 2 و f(2) = −2.",
                                    correctionFormula = "f'(x) = 3x(x − 2)"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "اكتب معادلة المماس (T) للمنحنى عند الفاصلة x₀ = 1.",
                                    points = 1.5f,
                                    correctionText = "f(1) = 0 و f'(1) = −3.",
                                    correctionFormula = "(T) : y = −3(x − 1) = −3x + 3"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "احسب f(1) ثم حلّل f(x) لتعيين نقط تقاطع المنحنى مع محور الفواصل.",
                                    points = 1.5f,
                                    correctionText = "1 جذر ظاهر ⇒ f(x) = (x − 1)(x² − 2x − 2) ⇒ الجذور 1 و 1 ± √3.",
                                    correctionFormula = "x = 1  |  x = 1 − √3  |  x = 1 + √3"
                                )
                            )
                        )
                    ),
                    variationTable = BacVariationTableSpec(
                        title = "جدول تغيرات f(x) = x³ − 3x² + 2",
                        xValues = listOf("−∞", "0", "2", "+∞"),
                        signSegments = listOf("+", "0", "−", "0", "+"),
                        variationPoints = listOf("−∞" to false, "2" to true, "−2" to false, "+∞" to true)
                    ),
                    gradingTip = "هكذا تُضمن 20/20 في بكالوريا الآداب بكل بساطة: دقة في الإشارة + جدول مرتب!"
                )
            )
        ),

        // ==================== LANG — FULL SUGGESTED EXAM (/20, NO exp/ln/complex!) ====================
        BacFullSuggestedExam(
            id = "full_lang_1",
            editionBadge = "الموضوع المقترح 01 • شعبة لغات أجنبية (معامل 2)",
            title = "بكالوريا تجريبي شامل — لغات أجنبية (موافقات + هندسية + دالة تناظرية)",
            stream = BacStream.LANG,
            durationMinutes = 150,
            coefficient = 2,
            accentHex = 0xFFDB2777,
            goldenIdeas = listOf(
                "بواقي القسمة على 5 ودورية القوى",
                "المتتالية الهندسية والمجموع بالأساس q",
                "الدالة التناظرية والمقارب العمودي والأفقي",
                "مطابق 100% لشعبة اللغات الأجنبية"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "lang1_ex1",
                    code = "التمرين الأول (07 نقاط) • الموافقات بترديد 5",
                    title = "بواقي القسمة ودورية قوى العدد 3 على 5",
                    totalPoints = 7f,
                    streams = setOf(BacStream.LANG),
                    topicBadge = "موافقات 7 ن",
                    accentHex = 0xFFEA580C,
                    difficultyLabel = "07 نقاط",
                    intro = "نعتبر العددين a = 2023 و b = 1962.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "عيّن باقي قسمة a و b على 5.",
                                    points = 2.0f,
                                    correctionText = "ننظر مباشرة إلى رقم الآحاد: 3 و 2.",
                                    correctionFormula = "2023 ≡ 3 [5]  |  1962 ≡ 2 [5]"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "ادرس تبعاً لقيم n باقي قسمة 3ⁿ على 5.",
                                    points = 3.0f,
                                    correctionText = "3⁰≡1، 3¹≡3، 3²≡4، 3³≡2، 3⁴≡1 [5]. الدور = 4.",
                                    correctionFormula = "3⁴ ≡ 1 [5]  (الدور = 4)"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "استنتج باقي قسمة 2023²⁰²⁴ على 5.",
                                    points = 2.0f,
                                    correctionText = "2024 مضاعف لـ 4 إذن الباقي هو 1.",
                                    correctionFormula = "2023²⁰²⁴ ≡ 3²⁰²⁴ ≡ 1 [5]"
                                )
                            )
                        )
                    ),
                    gradingTip = "حيلة سريعة للباقي على 5: خذ رقم الآحاد فقط (أو نقص منه 5 إن كان ≥ 5)!"
                ),
                BacOfficialExamPaper(
                    id = "lang1_ex2",
                    code = "التمرين الثاني (06 نقاط) • المتتالية الهندسية",
                    title = "المتتالية الهندسية وحدّها العام ومجموعها",
                    totalPoints = 6f,
                    streams = setOf(BacStream.LANG),
                    topicBadge = "متتاليات 6 ن",
                    accentHex = 0xFF0891B2,
                    difficultyLabel = "06 نقاط",
                    intro = "(vₙ) متتالية هندسية حدها الأول v₀ = 2 وأساسها q = 3.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب v₁، v₂، و v₃، ثم اكتب عبارة الحد العام vₙ بدلالة n.",
                                    points = 3.0f,
                                    correctionText = "نضرب في 3 كل مرة. والحد العام vₙ = v₀ × qⁿ.",
                                    correctionFormula = "v₁ = 6 | v₂ = 18 | v₃ = 54 | vₙ = 2 × 3ⁿ"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب المجموع S = v₀ + v₁ + v₂ + v₃ + v₄.",
                                    points = 3.0f,
                                    correctionText = "عدد الحدود 5: نطبق قانون مجموع الهندسية.",
                                    correctionFormula = "S = 2 × (3⁵ − 1)/(3 − 1) = 243 − 1 = 242"
                                )
                            )
                        )
                    ),
                    gradingTip = "تأكد بالجمع اليدوي: 2 + 6 + 18 + 54 + 162 = 242 ✓!"
                ),
                BacOfficialExamPaper(
                    id = "lang1_ex3",
                    code = "التمرين الثالث (07 نقاط) • الدالة التناظرية",
                    title = "دراسة الدالة f(x) = (2x + 1)/(x − 1) والمقاربين",
                    totalPoints = 7f,
                    streams = setOf(BacStream.LANG),
                    topicBadge = "دالة 7 ن",
                    accentHex = 0xFF1877F2,
                    difficultyLabel = "07 نقاط",
                    intro = "نعتبر الدالة f المعرّفة على ℝ \\ {1} بالعبارة التالية:",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            introFormula = "f(x) = (2x + 1)/(x − 1)",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب النهايات عند أطراف مجموعة التعريف واستنتج المقاربين.",
                                    points = 2.5f,
                                    correctionText = "عند ±∞ النتيجة 2 (أفقي y = 2). عند 1⁻: −∞، وعند 1⁺: +∞ (عمودي x = 1).",
                                    correctionFormula = "y = 2 (أفقي)  |  x = 1 (عمودي)"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب المشتقة f'(x) واستنتج اتجاه تغير f.",
                                    points = 2.5f,
                                    correctionText = "المشتقة سالبة تماماً على المجالين إذن f متناقصة تماماً.",
                                    correctionFormula = "f'(x) = [2(x−1) − (2x+1)]/(x−1)² = −3/(x−1)² < 0"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "اكتب معادلة المماس (T) عند x₀ = 2.",
                                    points = 2.0f,
                                    correctionText = "f(2) = 5 و f'(2) = −3.",
                                    correctionFormula = "(T) : y = −3(x − 2) + 5 = −3x + 11"
                                )
                            )
                        )
                    ),
                    gradingTip = "في الدالة التناظرية راجع دائماً إشارة المحدد ad − bc لتكون مشتقتك مضمونة 100%!"
                )
            )
        )
    )
}
