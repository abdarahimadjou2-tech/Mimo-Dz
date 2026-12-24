package com.example.teacher

/**
 * Algerian BAC Physics — Part 2 (Units 4 & 5)
 *  - Unit 4: الأحماض والأسس + التحولات النووية (pH، pKₐ، التناقص الإشعاعي، طاقة الربط)
 *  - Unit 5: الاهتزازات والأسترة وحيل البكالوريا (الأخطاء القاتلة والوحدات الدولية)
 */
object BacPhysicsUnitsPart2 {

    val units: List<MathUnit> = listOf(acidsAndNuclearUnit(), estersAndTricksUnit())

    private fun acidsAndNuclearUnit(): MathUnit {
        val uid = "phy_acids_nuclear"
        return MathUnit(
            id = uid,
            order = 4,
            title = "الأحماض والأسس (pH) + التحولات النووية",
            shortTitle = "أحماض ونووي",
            subtitle = "pH • Kₐ و pKₐ • المعايرة • التناقص الإشعاعي • طاقة الربط والانشطار",
            accentHex = 0xFF9333EA,
            accentDarkHex = 0xFF6B21A8,
            symbolBadge = "pH/E",
            estimatedMinutes = 85,
            streams = BacStream.SCIENTIFIC_ONLY,
            subject = BacSubject.PHYSICS,
            funIntro = "محوران ذهبيان يملآن ورقة البكالوريا كل عام! اضبط 4 قوانين في الأحماض و4 في النووي واكسب 8 نقاط صافية.",
            lessons = listOf(
                MathLessonStep(
                    id = "pan_l1",
                    title = "الأحماض والأسس: pH ونسبة التقدم τ_f وثابت الحموضة pKₐ",
                    body = "الحمض يفقد بروتون H⁺ والأساس يكتسبه. نسبة التقدم النهائي τ_f = x_f / x_max تكشف هل التحوّل تام (τ_f = 1) أم محدود (τ_f < 1). وعلاقة هندرسون تربط pH بـ pKₐ، وثابت التوازن K = [A⁻][H₃O⁺]/[AH] = Kₐ.",
                    formula = "pH = −log[H₃O⁺]  |  pH = pKₐ + log([A⁻]/[AH])  |  τ_f = [H₃O⁺]_f / C",
                    quickExample = "عند نقطة نصف التكافؤ V_E/2 يكون [A⁻] = [AH] وبالتالي pH = pKₐ!",
                    funnyTip = "إذا كان pH < pKₐ فالحمض [AH] هو الغالب، وإذا كان pH > pKₐ فالأساس [A⁻] هو الغالب!",
                    commonTrap = "الخلط بين log العشري (في pH) و ln النيبيري (في النووي والكهرباء)!",
                    checkQuestion = "ما هي قيمة pH عند نقطة نصف التكافؤ في معايرة حمض ضعيف بأساس قوي؟",
                    checkOptions = listOf("pH = pKₐ", "pH = 7 دائماً", "pH = 0", "pH = 14"),
                    checkCorrectIndex = 0,
                    checkExplanation = "عند V = V_E/2 يتساوى تركيزا الحمض والأساس المرافق فيصبح log(1) = 0."
                ),
                MathLessonStep(
                    id = "pan_l2",
                    title = "التحولات النووية: النشاط الإشعاعي وقانون التناقص",
                    body = "قوانين صودي للانحفاظ: حفظ A (العدد الكتلي) وحفظ Z (العدد الشحني). أنماط التفكك: α (⁴₂He)، β⁻ (⁰₋₁e)، β⁺ (⁰₊₁e)، وإصدار γ (طاقة كهرومغناطيسية فقط). وقانون التناقص أسّي.",
                    formula = "N(t) = N₀·e^(−λt)  |  A(t) = λ·N(t)  |  t₁/₂ = ln(2)/λ",
                    quickExample = "بعد مرور n·t₁/₂ يتبقى N₀ / 2ⁿ من الأنوية المشعة.",
                    funnyTip = "تذكّر معادلة آينشتاين: E_l = Δm·c² — في وحدة u نضرب مباشرة في 931.5 للحصول على MeV!",
                    commonTrap = "نسيان حساب طاقة الربط لكل نوية E_l / A عند مقارنة استقرار نواتين!",
                    checkQuestion = "أي نواة تكون أكثر استقراراً عند المقارنة؟",
                    checkOptions = listOf("التي لها أكبر E_l / A", "التي لها أصغر A", "التي لها أكبر كتلة", "التي لها أكبر λ"),
                    checkCorrectIndex = 0,
                    checkExplanation = "معيار الاستقرار النووي هو طاقة الربط لكل نوية (E_l / A) الأكبر."
                ),
                MathLessonStep(
                    id = "pan_l3",
                    title = "المعايرة الـ pH-مترية: التكافؤ والكاشف الملون المناسب",
                    body = "• عند نقطة التكافؤ (E): C_a · V_a = C_b · V_bE.\n• لتحديد نقطة التكافؤ بيانياً نستعمل طريقة المماسين المتوازيين (حيث تقع E في منتصف المسافة العمودية بينهما) أو ذروة المشتقة dpH/dV.\n• طبيعة المحلول عند التكافؤ: حمض قوي + أساس قوي ⇒ pH_E = 7 | حمض ضعيف + أساس قوي ⇒ pH_E > 7 | حمض قوي + أساس ضعيف ⇒ pH_E < 7.\n• اختيار الكاشف الملون: يجب أن تنتمي نقطة التكافؤ pH_E إلى مجال تغيّر لون الكاشف!",
                    formula = "C_a · V_a = C_b · V_bE  |  pH_E ∈ [pH_1 , pH_2] للكاشف",
                    quickExample = "في معايرة حمض الإيثانويك بـ NaOH، يكون pH_E ≈ 8.5 ⇒ الفينولفتالين [8.2–10] هو الأنسب!",
                    funnyTip = "تذكّر قاعدة الطغيان: «القوي هو من يفرض لون الـ pH عند التكافؤ!» — أساس قوي ⇒ >7، حمض قوي ⇒ <7!",
                    commonTrap = "اختيار الهيليانتين [3.1–4.4] لمعايرة حمض ضعيف بأساس قوي (الذي تكافؤه قاعدي >7)!",
                    checkQuestion = "عند معايرة حمض ضعيف بأساس قوي، كيف تكون قيمة pH عند التكافؤ؟",
                    checkOptions = listOf("أكبر من 7 (pH > 7)", "تساوي 7 تماماً", "أصغر من 7", "تساوي pKₐ"),
                    checkCorrectIndex = 0,
                    checkExplanation = "عند التكافؤ يتكون الأساس المرافق A⁻ فيكسب المحلول طابعاً أساسياً (pH > 7)."
                ),
                MathLessonStep(
                    id = "pan_l4",
                    title = "الانشطار، الاندماج، ومنحنى أستون وحساب الطاقة المحررة",
                    body = "• الانشطار (Fission): انقسام نواة ثقيلة (مثل ²³⁵U) بعد قذفها بنيوترون بطيء إلى نواتين أخف + نيوترونات + طاقة.\n• الاندماج (Fusion): التحام نواتين خفيفتين (مثل نظيري الهيدروجين ²₁H و ³₁H) لتكوين نواة أثقل وأكثر استقراراً.\n• حساب الطاقة المحررة ΔE:\n  - بالكتل: ΔE = (m_نواتج − m_متفاعلات) × 931.5 (MeV) (تكون سالبة!).\n  - بطاقات الربط: ΔE = E_l(متفاعلات) − E_l(نواتج).\n• الطاقة المحررة E_lib = |ΔE| > 0.",
                    formula = "E_lib = |Δm| · 931.5 MeV  |  1 g يورانيوم ⇒ N = (m/M)·N_A",
                    quickExample = "منحنى أستون (−E_l/A بدلالة A): المنطقة الأكثر استقراراً تقع بين 50 < A < 190 (حول الحديد ⁵⁶Fe).",
                    funnyTip = "القاعدة: «كل تفاعل يتجه نحو قاع منحنى أستون (أعلى استقرار) يحرّر طاقة هائلة!»",
                    commonTrap = "الخلط بين E_lib (موجبة دوماً) و ΔE (سالبة لأن الجملة تفقد طاقة)، أو نسيان تحويل MeV إلى الجول (×1.6×10⁻¹³) عند حساب المردود الكهربائي!",
                    checkQuestion = "ما هي المنطقة التي توجد فيها الأنوية الأكثر استقراراً على منحنى أستون؟",
                    checkOptions = listOf("50 < A < 190 (حول الحديد)", "A < 20", "A > 230", "A = 1"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في هذه المنطقة تكون طاقة الربط لكل نوية E_l/A أعظمية (≈ 8.8 MeV/nucléon)."
                ),
                MathLessonStep(
                    id = "pan_l5",
                    title = "التأريخ بالكربون 14 واستغلال البيانات اللوغاريتمية",
                    body = "• لحساب عمر عينة (t) من النشاط الإشعاعي A(t) أو عدد الأنوية N(t): نستعمل ln:\n  t = (1/λ) · ln(A₀ / A(t)) = (t₁/₂ / ln 2) · ln(N₀ / N(t)).\n• في المنحنيات الخطية ln(N) = −λt + ln(N₀): معامل التوجيه (الميل) هو (−λ)، ونقطة التقاطع مع محور التراتيب هي ln(N₀)!\n• تذكّر تحويل الزمن في A(t) = λ·N(t): يجب أن تكون λ بوحدة s⁻¹ للحصول على A بوحدة البيكريل (Bq = تفكك/ثانية)!",
                    formula = "t = (t₁/₂ / ln 2) · ln(A₀ / A)  |  A (Bq) = λ (s⁻¹) · N",
                    quickExample = "إذا انخفض نشاط عينة من 100 Bq إلى 25 Bq (الربع = 1/2²) ⇒ عمرها t = 2·t₁/₂!",
                    funnyTip = "دائماً خذ ميل المستقيم ln(N) بدلالة t لتستخرج λ بسرعة البرق!",
                    commonTrap = "حساب A(t) بـ λ بوحدة (an⁻¹) أو (min⁻¹) وكتابة الوحدة Bq — يجب التحويل للثانية (×365.25×24×3600)!",
                    checkQuestion = "ما هي وحدة النشاط الإشعاعي A(t) في النظام الدولي؟",
                    checkOptions = listOf("البيكريل (Bq = s⁻¹)", "الكلفن (K)", "الميغا إلكترون فولت (MeV)", "المول (mol)"),
                    checkCorrectIndex = 0,
                    checkExplanation = "1 بيكريل يساوي تفككاً نووياً واحداً في الثانية (1 s⁻¹)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "pan_e1", unitId = uid, title = "حساب طاقة الربط لنواة الهيليوم ⁴₂He",
                    difficulty = ExerciseDifficulty.EASY, tag = "نووي • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "احسب النقص الكتلي Δm وطاقة الربط E_l وطاقة الربط لكل نوية علماً أن Δm = 0.0304 u.",
                    formulaDisplay = "E_l = Δm × 931.5 (MeV)",
                    subQuestions = listOf("احسب E_l بـ MeV.", "استنتج E_l / A."),
                    hints = listOf("A = 4 للهيليوم."),
                    solutionSteps = listOf(
                        "E_l = 0.0304 × 931.5 ≈ 28.32 MeV.",
                        "E_l / A = 28.32 / 4 ≈ 7.08 MeV/nucléon."
                    ),
                    finalAnswer = "E_l ≈ 28.32 MeV ، و E_l/A ≈ 7.08 MeV/nucléon."
                ),
                MathExercise(
                    id = "pan_e2", unitId = uid, title = "تحديد تركيز حمض من المعايرة ونوع الكاشف",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "معايرة • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "نعاير V_a = 20 mL من حمض الإيثانويك (ضعيف) بمحلول NaOH تركيزه C_b = 0.1 mol/L. يحدث التكافؤ عند V_bE = 16 mL و pH_E = 8.4.",
                    formulaDisplay = "C_a = (C_b · V_bE) / V_a",
                    subQuestions = listOf("احسب C_a.", "هل الكاشف الفينولفتالين [8.2–10] مناسب؟"),
                    hints = listOf("تأكد أن pH_E ينتمي لمجال الكاشف."),
                    solutionSteps = listOf(
                        "C_a = (0.1 × 16) / 20 = 0.08 mol/L.",
                        "بما أن pH_E = 8.4 ∈ [8.2 , 10] ← الفينولفتالين هو الكاشف المناسب."
                    ),
                    finalAnswer = "C_a = 0.08 mol/L (نعم مناسب)."
                ),
                MathExercise(
                    id = "pan_e3", unitId = uid, title = "حساب نسبة التقدم النهائي τ_f وتحديد قوة الحمض",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "أحماض • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "محلول حمض ميثانويك تركيزه C = 10⁻² mol/L و pH = 2.9. (علماً أن 10⁻²·⁹ ≈ 1.26×10⁻³).",
                    formulaDisplay = "τ_f = [H₃O⁺]_f / C = 10^(−pH) / C",
                    subQuestions = listOf("احسب τ_f.", "هل الحمض قوي أم ضعيف؟"),
                    hints = listOf("إذا τ_f < 1 فالحمض ضعيف والتحول محدود."),
                    solutionSteps = listOf(
                        "[H₃O⁺]_f = 10⁻²·⁹ ≈ 1.26×10⁻³ mol/L.",
                        "τ_f = (1.26×10⁻³) / 10⁻² = 0.126 = 12.6% < 1 ⇒ حمض ضعيف."
                    ),
                    finalAnswer = "τ_f = 12.6% (حمض ضعيف)."
                ),
                MathExercise(
                    id = "pan_e4", unitId = uid, title = "التأريخ بالكربون 14 (تقدير عمر عينة خشبية)",
                    difficulty = ExerciseDifficulty.HARD, tag = "نووي • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "عينة خشب قديمة نشاطها A(t) = 3.5 Bq، بينما عينة حية مماثلة A₀ = 14 Bq. علماً أن t₁/₂(¹⁴C) = 5700 ans.",
                    formulaDisplay = "t = (t₁/₂ / ln 2) · ln(A₀ / A(t))",
                    subQuestions = listOf("احسب النسبة A₀/A.", "استنتج عمر العينة t."),
                    hints = listOf("14 / 3.5 = 4 = 2² ⇒ ln(4) = 2·ln(2)!"),
                    solutionSteps = listOf(
                        "A₀ / A(t) = 14 / 3.5 = 4.",
                        "t = (5700 / ln 2) × ln(4) = 5700 × 2 = 11,400 ans."
                    ),
                    finalAnswer = "t = 11,400 سنة."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "pan_q1", unitId = uid, question = "ما هو الجسيم المنبعث في التفكك β⁻؟", options = listOf("إلكترون ⁰₋₁e", "نواة هيليوم ⁴₂He", "بوزيترون ⁰₊₁e", "نيوترون ¹₀n"), correctIndex = 0, explanation = "التفكك β⁻ يحوّل نيوتروناً إلى بروتون + إلكترون."),
                MathQuizQuestion(id = "pan_q2", unitId = uid, question = "علاقة زمن نصف العمر t₁/₂ بثابت التفكك λ:", options = listOf("ln(2) / λ", "λ / ln(2)", "1 / λ", "2·λ"), correctIndex = 0, explanation = "عند N = N₀/2 نجد e^(−λt₁/₂) = 1/2 ومنه t₁/₂ = ln(2)/λ."),
                MathQuizQuestion(id = "pan_q3", unitId = uid, question = "إذا كان pH = 4 و pKₐ = 4.8 فإن النوع الكيميائي الغالب هو:", options = listOf("الحمض AH", "الأساس A⁻", "متعادلان", "الماء النقي"), correctIndex = 0, explanation = "لأن pH < pKₐ يغلب الشكل الحمضي."),
                MathQuizQuestion(id = "pan_q4", unitId = uid, question = "كم تساوي قيمة pH عند نقطة التكافؤ لمعايرة حمض ضعيف بأساس قوي؟", options = listOf("pH > 7", "pH = 7", "pH < 7", "pH = 0"), correctIndex = 0, explanation = "المحلول الناتج عند التكافؤ ذو طابع أساسي خفيف."),
                MathQuizQuestion(id = "pan_q5", unitId = uid, question = "ما قيمة الجداء الشاردي للماء K_e عند 25°C؟", options = listOf("10⁻¹⁴", "10⁻⁷", "14", "10⁻¹²"), correctIndex = 0, explanation = "K_e = [H₃O⁺]·[OH⁻] = 10⁻¹⁴ ومنه pK_e = 14 عند 25°C."),
                MathQuizQuestion(id = "pan_q6", unitId = uid, question = "في معادلة تفكك نووي، أي مقدارين ينحفظان وفق قوانين صودي؟", options = listOf("العدد الكتلي A والعدد الشحني Z", "الكتلة m فقط", "الحجم والضغط", "عدد النيوترونات وحده"), correctIndex = 0, explanation = "مجموع A ومجموع Z قبل السهم يساوي مجموعهما بعد السهم."),
                MathQuizQuestion(id = "pan_q7", unitId = uid, question = "تُسمى عملية التحام نواتين خفيفتين لتكوين نواة أثقل وأكثر استقراراً:", options = listOf("الاندماج النووي (Fusion)", "الانشطار النووي", "التفكك α", "التأين"), correctIndex = 0, explanation = "الاندماج يحدث في النجوم والشمس ويحرر طاقة أكبر لكل نوية."),
                MathQuizQuestion(id = "pan_q8", unitId = uid, question = "بعد مرور 3 أنصاف أعمار (3·t₁/₂)، ما نسبة الأنوية المتبقية؟", options = listOf("12.5% (1/8)", "25% (1/4)", "33% (1/3)", "50% (1/2)"), correctIndex = 0, explanation = "1 / 2³ = 1/8 = 12.5%.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "pan_f1", unitId = uid, category = "أحماض وأسس", title = "علاقة هندرسون والمجال الغالب", formula = "pH = pKₐ + log([A⁻]/[AH])", memoryTrick = "عند نصف التكافؤ pH = pKₐ!"),
                MathFormulaCard(id = "pan_f2", unitId = uid, category = "نووي", title = "طاقة الربط والتناقص", formula = "E_l = Δm·931.5 MeV  |  N(t) = N₀·e^(−λt)", memoryTrick = "1 u = 931.5 MeV/c² — تتحول بها فوراً!"),
                MathFormulaCard(id = "pan_f3", unitId = uid, category = "أحماض وأسس", title = "ثابت التوازن pKₐ و K_e", formula = "pKₐ = −log(Kₐ)  |  K = Kₐ(1)/Kₐ(2) = 10^(pKₐ2 − pKₐ1)", memoryTrick = "إذا K > 10⁴ ⇒ التحوّل تام!"),
                MathFormulaCard(id = "pan_f4", unitId = uid, category = "معايرة", title = "علاقة التكافؤ السريعة", formula = "C_a · V_a = C_b · V_bE  |  τ_f = 10^(−pH)/C", memoryTrick = "القوي هو من يحدد pH_E!"),
                MathFormulaCard(id = "pan_f5", unitId = uid, category = "نووي", title = "التأريخ وحساب العمر", formula = "t = (t₁/₂ / ln 2) · ln(N₀/N)", memoryTrick = "ضع λ بوحدة s⁻¹ دائماً لحساب A بالـ Bq!"),
                MathFormulaCard(id = "pan_f6", unitId = uid, category = "نووي", title = "قوانين صودي الأربعة", formula = "α: ⁴₂He | β⁻: ⁰₋₁e | β⁺: ⁰₊₁e | γ: ⁰₀γ", memoryTrick = "تأكد من توازن A بالأعلى و Z بالأسفل!")
            )
        )
    }

    private fun estersAndTricksUnit(): MathUnit {
        val uid = "phy_esters_tricks"
        return MathUnit(
            id = uid,
            order = 5,
            title = "الأسترة، الاهتزازات وحيل الوحدات في البكالوريا",
            shortTitle = "أسترة وحيل",
            subtitle = "الأسترة والإماهة • التصبن • الاهتزازات • حيل الوحدات والـ 20/20",
            accentHex = 0xFF5B21B6,
            accentDarkHex = 0xFF4C1D95,
            symbolBadge = "r%",
            estimatedMinutes = 70,
            streams = BacStream.SCIENTIFIC_ONLY,
            subject = BacSubject.PHYSICS,
            funIntro = "لا تخسر ربع نقطة بسبب وحدة منسية أو خطأ تحويل! هذه الوحدة تجمع الأسترة والاهتزازات وقائمة الفحص الذهبية ليلة الامتحان.",
            lessons = listOf(
                MathLessonStep(
                    id = "pet_l1",
                    title = "تفاعل الأسترة والإماهة والمردود",
                    body = "حمض كربوكسيلي + كحول ⇌ إستر + ماء. تفاعل بطيء، لا حراري، ومحدود (ينتهي عند توازن). المردود r للمزيج المتساوي المولات: كحول أولي 67%، ثانوي 60%، ثالثي 5%–10%.",
                    formula = "K = n_ester·n_eau / (n_acide·n_alcool)  |  r = (n_exp / n_th)·100%",
                    quickExample = "لتحسين المردود: نستعمل أحد المتفاعلين بزيادة أو نزيل الماء/الإستر باستمرار (أو نستبدل الحمض بكلوريد الأسيل).",
                    funnyTip = "احفظ الثلاثي: أولي 67% ← ثانوي 60% ← ثالثي 5% (مثل تناقص الطاقة آخر الليل!).",
                    commonTrap = "الاعتقاد أن التسخين أو الوسيط (H₂SO₄) يرفع المردود r! بل يسرّع فقط بلوغ نفس حالة التوازن.",
                    checkQuestion = "ما هو مردود أسترة مزيج متساوي المولات من حمض وكحول أولي؟",
                    checkOptions = listOf("≈ 67%", "≈ 100%", "≈ 60%", "≈ 5%"),
                    checkCorrectIndex = 0,
                    checkExplanation = "ثابت التوازن K = 4 يوافق مردوداً 2/3 ≈ 66.7%."
                ),
                MathLessonStep(
                    id = "pet_l2",
                    title = "جدول التحويلات والوحدات القاتلة في البكالوريا",
                    body = "أكثر من نصف أخطاء الطلبة ليست في الفيزياء بل في التحويل: mL إلى L، µF إلى F، km إلى m، g إلى kg، min إلى s، و MeV إلى J!",
                    formula = "1 L = 10⁻³ m³ | 1 µF = 10⁻⁶ F | 1 km = 10³ m | 1 MeV = 1.6×10⁻¹³ J",
                    quickExample = "السرعة الحدية في الميكانيك بالـ m/s وليست بالـ km/h!",
                    funnyTip = "قبل تسليم الورقة: مرّ على كل نتيجة مؤطرة واسأل نفسك «هل كتبت وحدتها؟»",
                    commonTrap = "إدخال 100 µF كما هي في قانون الطاقة بدون ×10⁻⁶!",
                    checkQuestion = "كم يساوي 47 µF بالفاراد (F)؟",
                    checkOptions = listOf("4.7×10⁻⁵ F", "47×10⁻³ F", "4.7×10⁻⁷ F", "47000 F"),
                    checkCorrectIndex = 0,
                    checkExplanation = "47 µF = 47×10⁻⁶ F = 4.7×10⁻⁵ F."
                ),
                MathLessonStep(
                    id = "pet_l3",
                    title = "تفاعل التصبن والأسترة السريعة (كلوريد الأسيل)",
                    body = "• التصبن (Saponification): إستر + أساس قوي (NaOH/KOH) → كربوكسيلات (صابون) + كحول.\n  ميزته: تفاعل تام (مردوده 100%) وبطيء يُسرَّع بالتسخين بالارتداد (Chauffage à reflux).\n• الأسترة السريعة والتامة: كلوريد الأسيل (R-COCl) + كحول → إستر + HCl (تفاعل سريع، تام، وناشر للحرارة!).",
                    formula = "R-COO-R' + NaOH → R-COO⁻Na⁺ + R'-OH (تام)",
                    quickExample = "تفاعل كلوريد الإيثانويل مع الإيثانول ينتج إيثانوات الإيثيل بمردود 100%!",
                    funnyTip = "كلمتا سر للأسترة الكلاسيكية مقابل التصبن: «الأسترة = بطيئة محدودة»، «التصبن = بطيء تام»!",
                    commonTrap = "كتابة سهم التوازن ⇌ في معادلة التصبن — الصح هو سهم واحد (→) لأنه تفاعل تام!",
                    checkQuestion = "ما هي خصائص تفاعل التصبن؟",
                    checkOptions = listOf("بطيء وتام", "بطيء ومحدود", "سريع ومحدود", "لا يحدث إلا بالضوء"),
                    checkCorrectIndex = 0,
                    checkExplanation = "التصبن تفاعل تام (سهم واحد) وبطيء لذا نسخن لرفع سرعته."
                ),
                MathLessonStep(
                    id = "pet_l4",
                    title = "الاهتزازات الحرة (RLC الكهربائية والنواس المرن الميكانيكي)",
                    body = "• دارة LC مثالية (مقاومة r+R=0): معادلة تفاضلية d²q/dt² + (1/LC)·q = 0 ⇒ دور خاص T₀ = 2π·√(LC).\n• النواس المرن الأفقي (ثابت صلابة k وكتلة m): معادلة تفاضلية d²x/dt² + (k/m)·x = 0 ⇒ دور خاص T₀ = 2π·√(m/k).\n• التشابه الرياضي الكامل: q ↔ x ، i ↔ v ، L ↔ m ، 1/C ↔ k ، الطاقة الكهربائية (½q²/C) ↔ الكامنة المرونية (½kx²).",
                    formula = "T₀(LC) = 2π·√(L·C)  |  T₀(مرن) = 2π·√(m/k)",
                    quickExample = "الطاقة الكلية في دارة LC مثالية محفوظة: E_t = ½·C·U_max² = ½·L·I_max²!",
                    funnyTip = "إذا حفظت النواس المرن حفظت دارة LC تلقائياً بالتشابه: الكتلة = الذاتية L، وصلابة النابض = مقلوب السعة 1/C!",
                    commonTrap = "الخلط بين الدور T₀ ونصف الدور T₀/2 عند حساب زمن تغير الطاقة الكهربائية من عظمى إلى صغرى (T₀/4) أو عظمى إلى عظمى (T₀/2)!",
                    checkQuestion = "ما هو دور الطاقة (تواتر تذبذب الطاقة الكهربائية) في دارة LC دورها الخاص T₀؟",
                    checkOptions = listOf("T₀ / 2", "T₀", "2·T₀", "T₀ / 4"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الطاقة تتناسب مع مربع الجيب/جيب التمام فتكرر نفسها مرتين في كل دور T₀."
                ),
                MathLessonStep(
                    id = "pet_l5",
                    title = "قائمة الفحص الذهبية والتحليل البُعدي ليلة البكالوريا",
                    body = "1) اكتب القانون الحرفي المؤطر قبل أي تطبيق عددي.\n2) تأكد من التحليل البُعدي: [τ = R·C] = T (ثانية) ، [τ = L/R] = T ، [G] = N·m²·kg⁻².\n3) أعد قراءة المعطيات بالأسس (10⁻³، 10⁻⁶) قبل الضغط على الآلة الحاسبة.\n4) في الميكانيك والكهرباء: تأكد من رسم الجملة والمحاور والقوى بسهم مسطرة واضح.\n5) لا تترك سؤالاً فارغاً: قانون + تعويض = جزء معتبر من النقطة!",
                    formula = "[RC] = [L/R] = T  |  [2π√(LC)] = T  |  [2π√(m/k)] = T",
                    quickExample = "تحقق من معادلة السرعة v(t) بكونها تتناقص أو تتزايد نحو القيمة الحدية v_lim منطقياً!",
                    funnyTip = "لا تعبث بالآلة الحاسبة في آخر 5 دقائق: راجع الوحدات وإشارات السالب والفاصلة فقط!",
                    commonTrap = "الوقوع في خطأ التحويل بين الـ Radian والـ Degree عند استعمال cos/sin في المقذوفات والميكانيك!",
                    checkQuestion = "ما هو البعد الفيزيائي للمقدار (L / R) في الدارة الكهربائية RL؟",
                    checkOptions = listOf("الزمن [T]", "المقاومة [Ω]", "السرعة [L/T]", "الطاقة [J]"),
                    checkCorrectIndex = 0,
                    checkExplanation = "L/R هو ثابت الزمن τ في دارة RL ووحدته الثانية (s)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "pet_e1", unitId = uid, title = "حساب مردود تفاعل أسترة",
                    difficulty = ExerciseDifficulty.EASY, tag = "أسترة • سريع",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "نمزج 0.3 mol من حمض الإيثانويك مع 0.3 mol من الإيثانول، فتشكّل عند التوازن 0.2 mol من الإستر.",
                    formulaDisplay = "r = (n_exp / n_th) × 100%",
                    subQuestions = listOf("احسب مردود التفاعل واستنتج صنف الكحول."),
                    hints = listOf("n_th = 0.3 mol."),
                    solutionSteps = listOf(
                        "r = (0.2 / 0.3) × 100% ≈ 66.7%.",
                        "بما أن المزيج متساوي المولات و r ≈ 67%، فالكحول أولي."
                    ),
                    finalAnswer = "r ≈ 66.7% — كحول أولي."
                ),
                MathExercise(
                    id = "pet_e2", unitId = uid, title = "حساب الدور الخاص والطاقة العظمى في دارة LC",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "اهتزازات • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "مكثفة سعتها C = 10 µF مشحونة تحت U₀ = 10 V تُفرّغ في وشيعة مثالية ذاتيتها L = 0.1 H.",
                    formulaDisplay = "T₀ = 2π·√(LC) | E = ½·C·U₀²",
                    subQuestions = listOf("احسب الدور الخاص T₀.", "احسب الطاقة الكلية المحفوظة E."),
                    hints = listOf("C = 10⁻⁵ F ⇒ L·C = 10⁻⁶."),
                    solutionSteps = listOf(
                        "T₀ = 2π × √(0.1 × 10⁻⁵) = 2π × 10⁻³ ≈ 6.28 ms.",
                        "E = 0.5 × 10⁻⁵ × 100 = 5 × 10⁻⁴ J = 0.5 mJ."
                    ),
                    finalAnswer = "T₀ ≈ 6.28 ms ، E = 0.5 mJ."
                ),
                MathExercise(
                    id = "pet_e3", unitId = uid, title = "التحقق من التحليل البُعدي لثابت الزمن τ = R·C",
                    difficulty = ExerciseDifficulty.EASY, tag = "أبعاد • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "أثبت بالتحليل البُعدي أن للمقدار (R·C) بُعد الزمن [T].",
                    formulaDisplay = "U = R·I | I = C·(dU/dt)",
                    subQuestions = listOf("استنتج [R] و [C] ثم اضربهما."),
                    hints = listOf("[R] = [U]/[I] و [C] = [I]·[T]/[U]."),
                    solutionSteps = listOf("[R·C] = ([U]/[I]) × ([I]·[T]/[U]) = [T] (وحدته الثانية s)."),
                    finalAnswer = "[R·C] = [T]."
                ),
                MathExercise(
                    id = "pet_e4", unitId = uid, title = "معادلة التصبن وحساب كتلة الصابون الناتج",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "تصبن • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "يتفاعل 0.2 mol من إستر مع زيادة من NaOH فينتج صابون كتلته المولية M = 256 g/mol.",
                    formulaDisplay = "n_صابون = n_إستر (تفاعل تام) | m = n·M",
                    subQuestions = listOf("احسب كتلة الصابون المتشكل."),
                    hints = listOf("بما أن التفاعل تام و NaOH بزيادة فـ n_صابون = 0.2 mol."),
                    solutionSteps = listOf("m = 0.2 × 256 = 51.2 g."),
                    finalAnswer = "m = 51.2 g."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "pet_q1", unitId = uid, question = "كيف يمكن تحسين مردود الأسترة (رفع r)؟", options = listOf("نزع الماء أو استعمال متفاعل بزيادة", "إضافة قطرات من حمض الكبريت المركز فقط", "خفض درجة الحرارة", "ترك المزيج مغلقاً أكثر"), correctIndex = 0, explanation = "الوسيط والحرارة يغيّران السرعة فقط، أما نزع النواتج أو زيادة متفاعل فيزيح التوازن."),
                MathQuizQuestion(id = "pet_q2", unitId = uid, question = "قيمة ثابت التوازن K لأسترة كحول أولي عادة هي:", options = listOf("4", "1", "10", "0.25"), correctIndex = 0, explanation = "عند r = 2/3 تكون K = (2/3)² / (1/3)² = 4."),
                MathQuizQuestion(id = "pet_q3", unitId = uid, question = "1 MeV بالجول (J) يساوي:", options = listOf("1.6×10⁻¹³ J", "1.6×10⁻¹⁹ J", "10⁶ J", "931.5 J"), correctIndex = 0, explanation = "1 eV = 1.6×10⁻¹⁹ J ومنه 1 MeV = 10⁶ × 1.6×10⁻¹⁹ = 1.6×10⁻¹³ J."),
                MathQuizQuestion(id = "pet_q4", unitId = uid, question = "دور الوسيط (حمض الكبريت المركز H₂SO₄) في تفاعل الأسترة هو:", options = listOf("تسريع التفاعل دون تغيير المردود", "رفع المردود إلى 100%", "تبريد التفاعل", "منع تكون الماء"), correctIndex = 0, explanation = "الوسيط يقلل الزمن اللازم لبلوغ التوازن فقط."),
                MathQuizQuestion(id = "pet_q5", unitId = uid, question = "في التشابه الكهربائي–الميكانيكي، ما الذي يقابل الكتلة m في دارة LC؟", options = listOf("الذاتية L", "السعة C", "المقاومة R", "الشحنة q"), correctIndex = 0, explanation = "المعادلتان m·x'' + k·x = 0 و L·q'' + (1/C)·q = 0 متطابقتان شكلياً."),
                MathQuizQuestion(id = "pet_q6", unitId = uid, question = "التفاعل بين كلوريد الأسيل والكحول يتميز بأنه:", options = listOf("سريع وتام", "بطيء ومحدود", "بطيء وتام", "ماص للحرارة فقط"), correctIndex = 0, explanation = "يعطي إستراً بمردود 100% بسرعة عالية جداً."),
                MathQuizQuestion(id = "pet_q7", unitId = uid, question = "كم تساوي 500 mL بالمتر المكعب (m³)؟", options = listOf("5×10⁻⁴ m³", "0.5 m³", "5×10⁻³ m³", "500 m³"), correctIndex = 0, explanation = "500 mL = 0.5 L = 0.5 × 10⁻³ m³ = 5×10⁻⁴ m³."),
                MathQuizQuestion(id = "pet_q8", unitId = uid, question = "الطاقة الكامنة المرونية في نابض (ثابته k) مستطال بمقدار x هي:", options = listOf("½·k·x²", "k·x", "½·m·x²", "k/x"), correctIndex = 0, explanation = "E_pe = ½·k·x² وتقابلها في المكثفة ½·q²/C.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "pet_f1", unitId = uid, category = "أسترة", title = "مردود الكحولات الثلاثة", formula = "أولي 67% (K=4) • ثانوي 60% • ثالثي 5–10%", memoryTrick = "كلما تفرّع الكحول قلّ المردود!"),
                MathFormulaCard(id = "pet_f2", unitId = uid, category = "تحويلات", title = "تحويلات الباك الذهبية", formula = "µ=10⁻⁶ | m=10⁻³ | n=10⁻⁹ | k=10³ | M=10⁶", memoryTrick = "اكتب التحويل في أول سطر من إجابتك!"),
                MathFormulaCard(id = "pet_f3", unitId = uid, category = "تصبن", title = "الأسترة مقابل التصبن", formula = "أسترة: بطيئة محدودة | تصبن: بطيء تام | كلوريد الأسيل: سريع تام", memoryTrick = "التصبن وكلوريد الأسيل بسهم واحد →!"),
                MathFormulaCard(id = "pet_f4", unitId = uid, category = "اهتزازات", title = "الدور الخاص لـ LC والنواس", formula = "T₀ = 2π·√(LC)  |  T₀ = 2π·√(m/k)", memoryTrick = "دور الطاقة دائماً T₀ / 2!"),
                MathFormulaCard(id = "pet_f5", unitId = uid, category = "أبعاد", title = "التحليل البُعدي السريع", formula = "[RC] = [L/R] = [T] (s)", memoryTrick = "تأكد من توافق كل الوحدات مع الجمل الدولية SI!"),
                MathFormulaCard(id = "pet_f6", unitId = uid, category = "امتحان", title = "قائمة الفحص في آخر 5 دقائق", formula = "قانون ← تحويل ← نتيجة ← وحدة ← تأطير!", memoryTrick = "وحدة منسية = −0.25 مجانية لا تهدها للمصحح!")
            )
        )
    }
}
