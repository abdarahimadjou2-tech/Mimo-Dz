package com.example.teacher

/**
 * Algerian BAC Physics — Part 1 (Units 1..3) — Exhaustive textbook-grade enrichment
 *  - Unit 1: المتابعة الزمنية لتحوّل كيميائي (أكسدة-إرجاع، جدول التقدم، السرعات، الناقلية، المعايرة، t₁/₂)
 *  - Unit 2: تطور جملة ميكانيكية (نيوتن، الكواكب والأقمار، السقوط، المستوي المائل، القذيفة، الطاقة)
 *  - Unit 3: الظواهر الكهربائية (RC، RL، المعادلات التفاضلية، الربط، الطاقة، الصمام الثنائي)
 */
object BacPhysicsUnitsPart1 {

    val units: List<MathUnit> = listOf(kineticsUnit(), mechanicsUnit(), circuitsUnit())

    private fun kineticsUnit(): MathUnit {
        val uid = "phy_kinetics"
        return MathUnit(
            id = uid,
            order = 1,
            title = "المتابعة الزمنية لتحوّل كيميائي في وسط مائي",
            shortTitle = "المتابعة الزمنية",
            subtitle = "أكسدة-إرجاع • جدول التقدم • السرعات • الناقلية • المعايرة • العوامل الحركية",
            accentHex = 0xFF7C3AED,
            accentDarkHex = 0xFF5B21B6,
            symbolBadge = "t₁/₂",
            estimatedMinutes = 95,
            streams = BacStream.SCIENTIFIC_ONLY,
            subject = BacSubject.PHYSICS,
            funIntro = "الفيزياء يا بطل مش تعويض أعمى! جدول التقدم هو مفتاح الحل: املأه نظيفاً واستخرج منه كل العلاقات (التركيز، الغاز، الضغط، الناقلية، السرعة) لتضمن 6/6 في تمرين الكيمياء!",
            lessons = listOf(
                MathLessonStep(
                    id = "pk_l1",
                    title = "المعادلات النصفية والأكسدة والإرجاع والتمييز بين المؤكسد والمرجع",
                    body = "• المؤكسد (Ox): كل فرد كيميائي قادر على اكتساب إلكترون أو أكثر خلال تحوّل كيميائي.\n• المرجع (Red): كل فرد كيميائي قادر على فقدان إلكترون أو أكثر.\n• الأكسدة = فقدان إلكترونات (توضع e⁻ في النواتج). الإرجاع = اكتساب إلكترونات (توضع e⁻ في المتفاعلات).\n• خطوات الموازنة الأربع بالترتيب: (1) الذرات الأخرى عدا O و H. (2) ذرات O بإضافة جزيئات ماء H₂O. (3) ذرات H بإضافة بروتونات H⁺ (أو H₃O⁺). (4) الشحنة الكهربائية بإضافة إلكترونات e⁻.",
                    formula = "Ox + n·e⁻ ⇌ Red  |  المؤكسد يكتسب، والمرجع يفقد",
                    quickExample = "ثنائية MnO₄⁻/Mn²⁺: MnO₄⁻ + 8H⁺ + 5e⁻ ⇌ Mn²⁺ + 4H₂O (إرجاع).\nثنائية Cr₂O₇²⁻/Cr³⁺: Cr₂O₇²⁻ + 14H⁺ + 6e⁻ ⇌ 2Cr³⁺ + 7H₂O.",
                    funnyTip = "احفظ: «المرجع يرجّع إلكترونات (يفقدها)» و«المؤكسد يأخذها» — لن تخلط بينهما في الامتحان أبداً!",
                    commonTrap = "نسيان ضرب إحدى المعادلتين النصفيتين (أو كلتيهما) لمساواة عدد الإلكترونات قبل الجمع!",
                    checkQuestion = "في المعادلة MnO₄⁻ + 8H⁺ + 5e⁻ ⇌ Mn²⁺ + 4H₂O ما هو دور MnO₄⁻؟",
                    checkOptions = listOf("مؤكسد لأنه اكتسب إلكترونات", "مرجع لأنه فقد إلكترونات", "وسيط فقط", "حمض ضعيف"),
                    checkCorrectIndex = 0,
                    checkExplanation = "كل فرد كيميائي قادر على اكتساب إلكترون أو أكثر فهو مؤكسد (Ox)."
                ),
                MathLessonStep(
                    id = "pk_l_table",
                    title = "جدول التقدم واستخراج x_max والمتفاعل المحد وتصنيف التحولات",
                    body = "• جدول التقدم يربط كمية المادة الابتدائية والوسطية والنهائية بالتقدم x (mol).\n• المتفاعل المحد: هو الذي ينتهي أولاً ويحدد التقدم الأعظمي x_max (نختار أصغر قيمة لـ x من معادلتَي الانعدام). وإذا انعدم المتفاعلان معاً نقول إن المزيج «ستوكيومتري»!\n• تصنيف التحولات حسب المدة: سريعة (تحدث لحظياً كالتفاعل مع OH⁻)، بطيئة (تستغرق ثوانٍ لدقائق ويمكن متابعتها بالناقلية/المعايرة)، بطيئة جداً (أيام كالصدأ).\n• قوانين كمية المادة الأساسية: n = C·V (للمحاليل)، n = m/M (للأجسام الصلبة/السائلة)، n = V_g / V_M (للغازات)، n = P·V / (R·T) (غاز مثالي).",
                    formula = "n = C·V = m/M = V_g/V_M = P·V/(R·T)  |  R = 8.314 SI",
                    quickExample = "في وسط غازي: P(t) = (n_gaz(t)·R·T) / V ⇒ إذا كان V و T ثابتين فإن ΔP تتناسب طردياً مع x(t)!",
                    funnyTip = "تحقق دائماً من وحدة الحجم في الغاز المثالي: P بالـ Pa، V بالـ m³ (1 L = 10⁻³ m³)، و T بالكلفن (θ + 273)!",
                    commonTrap = "حساب x_max باختيار أكبر قيمة بدل أصغر قيمة، أو نسيان القسمة على المعامل الستوكيومتري!",
                    checkQuestion = "متى نقول إن المزيج الابتدائي «ستوكيومتري»؟",
                    checkOptions = listOf("عندما ينتهي المتفاعلان معاً في آن واحد (n₁/a = n₂/b)", "عندما يتساوى حجماهما فقط", "عندما يساوي التقدم صفراً", "عندما يكون التفاعل بطيئاً جداً"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في الشروط الستوكيوميترية يكون للمتفاعلين نفس قيمة x_max وينعدمان معاً."
                ),
                MathLessonStep(
                    id = "pk_l2",
                    title = "سرعة التفاعل، السرعة الحجمية، وزمن نصف التفاعل t₁/₂",
                    body = "• سرعة التفاعل: v(t) = dx/dt (mol/s أو mol/min) وهي معامل توجيه المماس لمنحنى x(t).\n• السرعة الحجمية للتفاعل: v_vol(t) = (1/V_T)·(dx/dt) (حيث V_T هو الحجم الكلي للمزيج التفاعلي!).\n• سرعة تشكل ناتج C (معامله c): v_C(t) = dn_C/dt = c·v(t). سرعة اختفاء متفاعل A (معامله a): v_A(t) = −dn_A/dt = a·v(t).\n• زمن نصف التفاعل t₁/₂: الزمن اللازم لبلوغ التقدم نصف قيمته النهائية: x(t₁/₂) = x_f / 2 (وفي التحول التام x_max / 2). أهميته: مقارنة سرعة تفاعلين وتقدير زمن انتهاء التفاعل (≈ 4 إلى 7 أضعاف t₁/₂).",
                    formula = "v_vol(t) = (1/V_T)·(dx/dt)  |  v_vol(A)/a = v_vol(C)/c = v_vol  |  x(t₁/₂) = x_f/2",
                    quickExample = "إذا أعطى التمرين منحنى [I₂](t) وكان n(I₂) = x فإن v_vol(t) = d[I₂]/dt مباشرة (ميل المماس للمنحنى)!.",
                    funnyTip = "السرعة الحجمية لاختفاء متفاعل لها إشارة ناقص (−dn/dt) حتى تكون موجبة دائماً!",
                    commonTrap = "القسمة على حجم أحد المحلولين فقط بدل الحجم الكلي V_T = V₁ + V₂، أو حساب t₁/₂ كأنه نصف زمن نهاية التفاعل!",
                    checkQuestion = "متى تبلغ سرعة التفاعل قيمتها العظمى عادةً؟",
                    checkOptions = listOf("عند اللحظة t = 0", "عند t = t₁/₂", "عند نهاية التفاعل", "ثابتة دوماً"),
                    checkCorrectIndex = 0,
                    checkExplanation = "عند t = 0 تكون التراكيز الابتدائية للمتفاعلات أعظمية، ما يكثر التصادمات الفعالة."
                ),
                MathLessonStep(
                    id = "pk_l3",
                    title = "المتابعة عن طريق الناقلية G والمعايرة اللونية",
                    body = "• المتابعة بقياس الناقلية (عند وجود شوارد): G = K·σ (حيث K = S/L ثابت الخلية بالمتر) و قانون كولروش: σ(t) = Σ λᵢ·[Xᵢ](t).\n  - انتبه للتحويل القاتل: [Xᵢ] يجب أن يكون بـ mol/m³ (1 mol/L = 10³ mol/m³)!\n  - نستخرج عبارة خطية: σ(t) = a·x(t) + b ⇒ عند t = t₁/₂ تكون σ(t₁/₂) = (σ₀ + σ_f) / 2!\n• المتابعة بالمعايرة اللونية: نأخذ عينات متماثلة في أزمنة مختلفة، نوقف تفاعلها مؤقتاً بـ «السقي الكيميائي» (ماء بارد + جليد)، ثم نعايرها ونطبّق علاقة التكافؤ: n_A / a = n_B / b.",
                    formula = "σ = Σ λᵢ·[Xᵢ] (mol/m³)  |  σ(t₁/₂) = (σ₀ + σ_f)/2  |  n_A/a = n_B/b",
                    quickExample = "الهدف من إضافة الماء البارد والجليد قبل المعايرة هو «توقيف التفاعل لحظياً» (عامل حركي: خفض الحرارة والتمديد).",
                    funnyTip = "الـ t₁/₂ في أي مقدار خطي (x, V_g, P, σ, [X]) يُستخرج مباشرة من منتصف القيمتين الابتدائية والنهائية!",
                    commonTrap = "التعويض بـ C (mol/L) مباشرة داخل σ = λ·C بينما λ بـ S·m²/mol!",
                    checkQuestion = "ما الهدف من إضافة ماء بارد وجليد إلى العينة قبل المعايرة اللونية؟",
                    checkOptions = listOf("توقيف التفاعل (السقي الفيزيائي) لضمان دقة القياس", "تسريع التفاعل", "زيادة كمية النواتج", "تغيير المعامل الستوكيومتري"),
                    checkCorrectIndex = 0,
                    checkExplanation = "التبريد والتمديد عاملان حركيان يوقفان التفاعل مؤقتاً دون تغيير كمية المادة الحالية."
                ),
                MathLessonStep(
                    id = "pk_l4",
                    title = "العوامل الحركية ودور الوسيط والتفسير المجهري",
                    body = "• العوامل الحركية التي تسرّع التفاعل (تقلّل t₁/₂ وتزيد ميل المماس عند t = 0 دون تغيير x_max!):\n  1) درجة الحرارة (رفع T ← زيادة الطاقة الحركية ← زيادة تواتر التصادمات الفعالة).\n  2) التراكيز الابتدائية للمتفاعلات (زيادة التركيز ← تقارب الأفراد ← تصادمات أكثر).\n  3) الوسيط (يخفض طاقة التنشيط ويوفر مسلكاً أسهل: متجانس أو غير متجانس أو إنزيمي).\n  4) مساحة سطح التلامس (تحويل الصلب إلى مسحوق ناعم).",
                    formula = "العامل الحركي: ↓ t₁/₂ و ↑ v(0)  |  لا يغيّر x_max أبداً!",
                    quickExample = "منحنيان بنفس السقف x_f لكن أحدهما يرتفع بسرعة أكبر (t₁/₂ أصغر) ⇒ يدل على درجة حرارة أعلى أو تركيز أكبر أو وجود وسيط.",
                    funnyTip = "الوسيط مثل الجسر فوق النهر: يقرب المسافة ويختصر الزمن، لكنه لا يغيّر نقطة الوصول (x_max)!",
                    commonTrap = "الاعتقاد أن إضافة وسيط أو رفع الحرارة يزيد كمية النواتج النهائية!",
                    checkQuestion = "ما أثر إضافة وسيط مناسب على قيمة التقدم الأعظمي x_max؟",
                    checkOptions = listOf("لا تتغير قيمة x_max", "تتضاعف x_max", "تنقص للنصف", "تنعدم"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الوسيط عامل حركي يسرّع التفاعل ويقلل t₁/₂ دون التأثير على الحصيلة النهائية."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "pk_e1", unitId = uid, title = "تعيين t₁/₂ والسرعة الحجمية من جدول",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "متابعة زمنية • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "نمزج حجماً V₁ = 50 mL مع V₂ = 50 mL، فنحصل على x_f = 4 mmol ومنحنى x(t) يبلغ 2 mmol عند t = 12 min.",
                    formulaDisplay = "V_T = 100 mL = 0.1 L  |  x_f = 4 mmol",
                    subQuestions = listOf("عيّن قيمة زمن نصف التفاعل t₁/₂.", "احسب السرعة الحجمية إذا كان ميل المماس عند t = 0 هو 0.25 mmol/min."),
                    hints = listOf("ابحث عن الزمن الموافق لـ x = x_f / 2.", "v_vol = (1/V_T) × (dx/dt)."),
                    solutionSteps = listOf(
                        "x(t₁/₂) = x_f / 2 = 4 / 2 = 2 mmol.",
                        "من المعطيات، x = 2 mmol عند t = 12 min إذن t₁/₂ = 12 min.",
                        "v_vol(0) = (1 / 0.1) × 0.25 = 2.5 mmol·L⁻¹·min⁻¹."
                    ),
                    finalAnswer = "t₁/₂ = 12 min ، و v_vol(0) = 2.5 mmol/(L·min)."
                ),
                MathExercise(
                    id = "pk_e2", unitId = uid, title = "موازنة معادلة أكسدة-إرجاع (برمنغنات / بيروكسيد)",
                    difficulty = ExerciseDifficulty.EASY, tag = "معادلات • أساسي",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "اكتب المعادلتين النصفيتين والمعادلة الإجمالية لتفاعل MnO₄⁻ / Mn²⁺ مع O₂ / H₂O₂ في وسط حمضي.",
                    formulaDisplay = "MnO₄⁻/Mn²⁺  و  O₂/H₂O₂",
                    subQuestions = listOf("اكتب المعادلتين النصفيتين.", "استنتج المعادلة الإجمالية."),
                    hints = listOf("اضرب الأولى في 2 والثانية في 5 لمساواة الإلكترونات (10e⁻)."),
                    solutionSteps = listOf(
                        "الإرجاع: MnO₄⁻ + 8H⁺ + 5e⁻ ⇌ Mn²⁺ + 4H₂O (×2).",
                        "الأكسدة: H₂O₂ ⇌ O₂ + 2H⁺ + 2e⁻ (×5).",
                        "بالجمع واختزال 10H⁺ و10e⁻: 2MnO₄⁻ + 5H₂O₂ + 6H⁺ → 2Mn²⁺ + 5O₂ + 8H₂O."
                    ),
                    finalAnswer = "2MnO₄⁻ + 5H₂O₂ + 6H⁺ → 2Mn²⁺ + 5O₂ + 8H₂O."
                ),
                MathExercise(
                    id = "pk_e3", unitId = uid, title = "تحديد المتفاعل المحد وعلاقة سرعة التشكل بالسرعة الحجمية",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "جدول تقدم • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "في التفاعل 2A + B → 3C، نمزج n₀(A) = 0.4 mol و n₀(B) = 0.3 mol في حجم كلي V_T = 0.5 L.",
                    formulaDisplay = "A: 0.4 − 2x = 0 | B: 0.3 − x = 0",
                    subQuestions = listOf("حدّد المتفاعل المحد وقيمة x_max.", "عبّر عن v_vol(t) بدلالة تركيز الناتج [C]."),
                    hints = listOf("اختر أصغر قيمة بين x₁ و x₂."),
                    solutionSteps = listOf(
                        "لفرض A محداً: x₁ = 0.4 / 2 = 0.2 mol. لفرض B محداً: x₂ = 0.3 mol.",
                        "الأصغر هو x₁ = 0.2 mol ⇒ A هو المتفاعل المحد و x_max = 0.2 mol.",
                        "n(C) = 3x ⇒ [C] = 3x / V_T ⇒ x / V_T = [C]/3 ⇒ v_vol = (1/3)·d[C]/dt."
                    ),
                    finalAnswer = "المحد: A ، x_max = 0.2 mol ، v_vol = (1/3)·d[C]/dt."
                ),
                MathExercise(
                    id = "pk_e4", unitId = uid, title = "استخراج t₁/₂ من منحنى الناقلية σ(t)",
                    difficulty = ExerciseDifficulty.HARD, tag = "ناقلية • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "خلال تحوّل تام تتغير الناقلية خطياً مع x(t) من σ₀ = 4.2 S/m إلى σ_f = 1.8 S/m.",
                    formulaDisplay = "σ(t₁/₂) = (σ₀ + σ_f) / 2",
                    subQuestions = listOf("احسب قيمة σ(t₁/₂) ثم اشرح طريقة تعيين t₁/₂ بيانياً."),
                    hints = listOf("بما أن العلاقة خطية، فمنتصف القيمتين يوافق نصف التقدم."),
                    solutionSteps = listOf(
                        "σ(t₁/₂) = (4.2 + 1.8) / 2 = 3.0 S/m.",
                        "نسقط القيمة 3.0 S/m على المنحنى ثم على محور الزمن فنجد t₁/₂ مباشرة."
                    ),
                    finalAnswer = "σ(t₁/₂) = 3.0 S/m."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "pk_q1", unitId = uid, question = "زمن نصف التفاعل t₁/₂ يوافق:", options = listOf("x(t₁/₂) = x_f / 2", "x(t₁/₂) = 2·x_f", "v = 0", "t = t_f / 2"), correctIndex = 0, explanation = "يُعرّف زمن نصف التفاعل بقيمة التقدم (نصف النهائي) وليس بنصف الزمن الكلي!"),
                MathQuizQuestion(id = "pk_q2", unitId = uid, question = "أي وحدة صحيحة للسرعة الحجمية؟", options = listOf("mol·L⁻¹·s⁻¹", "mol·s", "L·s⁻¹", "mol·L"), correctIndex = 0, explanation = "السرعة الحجمية = كمية المادة ÷ (الحجم × الزمن)."),
                MathQuizQuestion(id = "pk_q3", unitId = uid, question = "ما هي العملية التي يحدث فيها اكتساب إلكترونات؟", options = listOf("الإرجاع", "الأكسدة", "التصبّن", "الأسترة"), correctIndex = 0, explanation = "الإرجاع = اكتساب e⁻، والأكسدة = فقدان e⁻."),
                MathQuizQuestion(id = "pk_q4", unitId = uid, question = "عند تسخين مزيج تفاعلي في المتابعة الزمنية فإن t₁/₂:", options = listOf("يتناقص", "يزداد", "لا يتغير", "يصبح سالباً"), correctIndex = 0, explanation = "الحرارة تسرّع التفاعل فيصل إلى نصف تقدمه في زمن أقصر."),
                MathQuizQuestion(id = "pk_q5", unitId = uid, question = "لتحويل 0.05 mol/L إلى mol/m³ نضرب في:", options = listOf("10³ (أي 1000)", "10⁻³", "10²", "10"), correctIndex = 0, explanation = "1 m³ = 1000 L إذن التركيز في متر مكعب أكبر بألف مرة."),
                MathQuizQuestion(id = "pk_q6", unitId = uid, question = "أي طريقة متابعة لا تُستعمل إلا بوجود شوارد في الوسط؟", options = listOf("قياس الناقلية", "قياس حجم غاز", "المعايرة اللونية", "قياس الضغط"), correctIndex = 0, explanation = "الناقلية الكهربائية للماء النقي ضعيفة وتعتمد أساساً على الشوارد."),
                MathQuizQuestion(id = "pk_q7", unitId = uid, question = "لماذا نضيف ماءً مثلجاً للعينة قبل معايرتها؟", options = listOf("لتوقيف التفاعل لحظياً (سقي فيزيائي)", "لزيادة حجم الغاز", "لرفع درجة الحرارة", "لتغيير x_max"), correctIndex = 0, explanation = "البرودة والتمديد يوقفان التفاعل حتى نعاير الكمية الحالية بدقة."),
                MathQuizQuestion(id = "pk_q8", unitId = uid, question = "في تفاعل A + 2B → C، إذا كانت سرعة اختفاء A هي 0.2 mol/min فما سرعة اختفاء B؟", options = listOf("0.4 mol/min", "0.1 mol/min", "0.2 mol/min", "0.6 mol/min"), correctIndex = 0, explanation = "v(A)/1 = v(B)/2 ⇒ v(B) = 2 × 0.2 = 0.4 mol/min."),
                MathQuizQuestion(id = "pk_q9", unitId = uid, question = "ماذا يمثل ميل المماس لمنحنى كمية مادة ناتج n(t) عند لحظة t؟", options = listOf("سرعة تشكل الناتج", "زمن نصف التفاعل", "التقدم الأعظمي", "التركيز الابتدائي"), correctIndex = 0, explanation = "v_C(t) = dn_C/dt."),
                MathQuizQuestion(id = "pk_q10", unitId = uid, question = "إذا كان ΔP = a·x وكانت P₀ = 100 kPa و P_f = 160 kPa فما هي P(t₁/₂)؟", options = listOf("130 kPa", "80 kPa", "120 kPa", "150 kPa"), correctIndex = 0, explanation = "(100 + 160) / 2 = 130 kPa."),
                MathQuizQuestion(id = "pk_q11", unitId = uid, question = "قيمة ثابت الغازات المثالية R في النظام الدولي (SI) هي:", options = listOf("8.314 J/(mol·K)", "0.082", "9.8", "6.02×10²³"), correctIndex = 0, explanation = "يُستعمل 8.314 مع P بـ Pa و V بـ m³ و T بـ K."),
                MathQuizQuestion(id = "pk_q12", unitId = uid, question = "التفاعل الذي يستغرق عدة دقائق ويمكن متابعته بالمعايرة يُصنف:", options = listOf("تحول بطيء", "تحول سريع", "تحول بطيء جداً", "تحول نووي"), correctIndex = 0, explanation = "المتابعة الزمنية تخص التحولات البطيئة.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "pk_f1", unitId = uid, category = "السرعات", title = "السرعة الحجمية للتفاعل", formula = "v_vol(t) = (1/V_T) · (dx/dt)", memoryTrick = "لا تنس أن V_T هو الحجم الكلي للمزيج!"),
                MathFormulaCard(id = "pk_f2", unitId = uid, category = "الزمن", title = "زمن نصف التفاعل", formula = "x(t₁/₂) = x_f / 2  |  y(t₁/₂) = (y₀ + y_f)/2", memoryTrick = "صالحة لأي مقدار خطي: P، V، σ، [X]!"),
                MathFormulaCard(id = "pk_f3", unitId = uid, category = "ناقلية", title = "قانون كولروش", formula = "σ = Σ λᵢ · [Xᵢ]  ([Xᵢ] بـ mol/m³)", memoryTrick = "حوّل دائماً من mol/L إلى mol/m³ بالضرب في 10³!"),
                MathFormulaCard(id = "pk_f4", unitId = uid, category = "غازات", title = "قانون الغازات المثالية", formula = "P·V = n·R·T  (R = 8.314 ، T = θ + 273)", memoryTrick = "1 L = 10⁻³ m³ و 1 hPa = 100 Pa!"),
                MathFormulaCard(id = "pk_f5", unitId = uid, category = "حركية", title = "العوامل الحركية الأربعة", formula = "الحرارة • التراكيز • الوسيط • مساحة التلامس", memoryTrick = "تغيّر t₁/₂ والسرعة… ولا تغيّر x_max!"),
                MathFormulaCard(id = "pk_f6", unitId = uid, category = "نسب", title = "علاقة سرعات الاختفاء والتشكل", formula = "v = v(A)/a = v(B)/b = v(C)/c", memoryTrick = "اقسم كل سرعة على معاملها الستوكيومتري!")
            )
        )
    }

    private fun mechanicsUnit(): MathUnit {
        val uid = "phy_mechanics"
        return MathUnit(
            id = uid,
            order = 2,
            title = "تطور جملة ميكانيكية (نيوتن، الأقمار، السقوط، المائل، القذيفة)",
            shortTitle = "الميكانيك",
            subtitle = "قوانين نيوتن • كبلر والأقمار • السقوط • المستوي المائل • القذيفة • الطاقة",
            accentHex = 0xFF6D28D9,
            accentDarkHex = 0xFF4C1D95,
            symbolBadge = "F=ma",
            estimatedMinutes = 110,
            streams = BacStream.SCIENTIFIC_ONLY,
            subject = BacSubject.PHYSICS,
            funIntro = "أربع خطوات ثابتة في كل تمرين ميكانيك: الجملة ← المرجع الغاليلي ← القوى الخارجية ← القانون الثاني لنيوتن ΣF_ext = m·a! احفظها وخذ نقاط الميكانيك مضمونة!",
            lessons = listOf(
                MathLessonStep(
                    id = "pm_l_newton",
                    title = "المراجع الغاليلية وقوانين نيوتن الثلاثة ومنهجية الحل",
                    body = "• المرجع السطحي الأرضي: لحركة قريبة من سطح الأرض ومدة قصيرة (القذيفة، السقوط، المستوي المائل).\n• المرجع الجيومركزي (مركز الأرض): لدراسة الأقمار الصناعية والقمر الطبيعي.\n• المرجع الهيليومركزي (مركز الشمس): لدراسة الكواكب والمذنبات حول الشمس.\n• قوانين نيوتن: (1) العطالة: ΣF = 0 ⇔ حركة مستقيمة منتظمة أو سكون. (2) ΣF_ext = m·a_G. (3) الفعلين المتبادلين: F_{A/B} = −F_{B/A}.",
                    formula = "ΣF_ext = m·a_G  |  التسارع: a = dv/dt = d²x/dt²",
                    quickExample = "عندما يكون التسارع موجباً ومتوافقاً مع جهة السرعة (a·v > 0): حركة متسارعة؛ وإذا (a·v < 0): حركة متباطئة!",
                    funnyTip = "الـ 4 سطور التي تضمن لك 0.75 نقطة مجانية في أول كل سؤال ميكانيك: «الجملة — المرجع — القوى — بتطبيق القانون الثاني لنيوتن»!",
                    commonTrap = "كتابة a·v > 0 دون مراعاة إشارة السرعة (في حركة نزول سالبة وتسارع سالب تكون متسارعة!).",
                    checkQuestion = "ما هي القيمة العددية لجداء (a·v) في حركة متباطئة؟",
                    checkOptions = listOf("سالبة (a·v < 0)", "موجبة (a·v > 0)", "معدومة", "ثابتة = 9.8"),
                    checkCorrectIndex = 0,
                    checkExplanation = "عندما يتعاكس اتجاه التسارع والسرعة تتباطأ الحركة."
                ),
                MathLessonStep(
                    id = "pm_l1",
                    title = "الأقمار الصناعية والكواكب وقوانين كبلر الثلاثة",
                    body = "• قانون كبلر 1: تدور الكواكب في مدارات إهليلجية تحتل الشمس إحدى بؤرتيها.\n• قانون كبلر 2: يمسح الشعاع الواصل بين الشمس والكوكب مساحات متساوية خلال أزمنة متساوية.\n• قانون كبلر 3: T² / r³ = 4π² / (G·M) = ثابت (لا يتعلق بكتلة القمر أو الكوكب!).\n• القوة الوحيدة هي الجذب العام: F = G·M·m / r². بالإسقاط على الناظم n في معلم فريني (a_n = v²/r): نجد السرعة المدارية v والدور T.",
                    formula = "v = √(G·M/r)  |  T = 2π·√(r³/(G·M))  |  T²/r³ = 4π²/(G·M)",
                    quickExample = "قمر جيو-مستقر: (1) مداره في مستوى خط الاستواء، (2) يدور في نفس جهة دوران الأرض، (3) دوره T ≈ 24 h (86400 s).",
                    funnyTip = "لاحظ أن كتلة القمر m تُختزل! يعني السرعة لا تعتمد على وزن القمر بل على ارتفاعه r = R_T + h فقط!",
                    commonTrap = "نسيان إضافة نصف قطر الأرض R_T إلى الارتفاع h: r = R_T + h، وتحويل km إلى m!",
                    checkQuestion = "ما هي الشروط الثلاثة للقمر الجيومستقر؟",
                    checkOptions = listOf("مدار استوائي + جهة دوران الأرض + دور ≈ 24h", "مدار قطبي + دور 12h", "عكس دوران الأرض", "ثابت على ارتفاع 100km فقط"),
                    checkCorrectIndex = 0,
                    checkExplanation = "ليبدو ساكناً بالنسبة لملاحظ على الأرض يجب أن يطابق دور الأرض ومستواها الاستوائي وجهتها."
                ),
                MathLessonStep(
                    id = "pm_l2",
                    title = "السقوط الشاقولي الحقيقي (معادلة تفاضلية، v_l، τ)",
                    body = "• القوى الثلاث المؤثرة: الثقل P = m·g (للأسفل)، دافعة أرخميدس Π = ρ₀·V·g (للأعلى)، والاحتكاك مع المائع f = k·v أو f = k·v² (للأعلى).\n• بتطبيق القانون الثاني لنيوتن على محور نحو الأسفل:\n  m·(dv/dt) = m·g − ρ₀·V·g − k·v ⇒ dv/dt + (k/m)·v = g·(1 − ρ₀/ρ).\n• النظام الدائم: dv/dt = 0 ⇒ v_l = (m·g/k)·(1 − ρ₀/ρ). التسارع الابتدائي (v = 0): a₀ = g·(1 − ρ₀/ρ).\n• ثابت الزمن τ = m / k = v_l / a₀ (تقاطع المماس عند t = 0 مع المستقيم المقارب v = v_l!).",
                    formula = "dv/dt + (k/m)·v = g·(1 − ρ₀/ρ)  |  τ = m/k = v_l / a₀",
                    quickExample = "في السقوط الحر (نهمل الاحتكاك وأرخميدس): a = g ⇒ v(t) = g·t + v₀ و z(t) = ½·g·t² + v₀·t + z₀.",
                    funnyTip = "الميل عند t = 0 يعطيك التسارع الابتدائي a₀، وتقاطعه مع v_l يعطيك ثابت الزمن τ — ومنه تجد k = m / τ!",
                    commonTrap = "إهمال دافعة أرخميدس في سقوط داخل مائع إلا إذا نصّ التمرين على إهمالها، أو نسيان أن ρ₀ هي للمائع و ρ للجسم!",
                    checkQuestion = "ماذا يساوي تسارع الجسم عند بلوغ السرعة الحدية v_l؟",
                    checkOptions = listOf("a = 0", "a = g", "a = 2g", "a = −g"),
                    checkCorrectIndex = 0,
                    checkExplanation = "السرعة ثابتة في النظام الدائم ومشتقة الثابت معدومة."
                ),
                MathLessonStep(
                    id = "pm_l_plane",
                    title = "الحركة على المستوي الأفقي والمائل + قوة الاحتكاك f",
                    body = "• نختار محوراً Ox موازياً للمستوي في جهة الحركة، و Oy عمودياً عليه.\n• إسقاط الثقل P على مستوي مائل بزاوية α:\n  - المركبة الموازية: P_x = m·g·sin(α).\n  - المركبة العمودية: P_y = m·g·cos(α).\n• في حالة الصعود: a = −g·sin(α) − f/m (تباطؤ حتى التوقف). في حالة النزول: a = g·sin(α) − f/m.\n• رد الفعل الناظمي R_N = P_y = m·g·cos(α).",
                    formula = "نزول باحتكاك: a = g·sin(α) − f/m  |  صعود باحتكاك: a = −g·sin(α) − f/m",
                    quickExample = "من منحنى v(t) على مستوي مائل: الميل = التسارع a، ومساحة المثلث تحت المنحنى = المسافة المقطوعة d!",
                    funnyTip = "لا تخلط بين sin و cos في المستوي المائل: «المستوي ينزلق بـ sin(α) ويضغط على الأرض بـ cos(α)!»",
                    commonTrap = "إعطاء إشارة خاطئة لقوة الاحتكاك f (هي دائماً تعاكس جهة الحركة، سواء صعوداً أو نزولاً!).",
                    checkQuestion = "ما هي المركبة المماسية (الموازية للمستوي) للثقل P على مستوي مائل بزاوية α؟",
                    checkOptions = listOf("m·g·sin(α)", "m·g·cos(α)", "m·g·tan(α)", "m·g"),
                    checkCorrectIndex = 0,
                    checkExplanation = "المقابل للزاوية α هو المركبة الموازية لخط الميل الأكبر."
                ),
                MathLessonStep(
                    id = "pm_l3",
                    title = "حركة القذيفة ومعادلة المسار والذروة والمدى",
                    body = "• بشروط ابتدائية (x₀, y₀) وزاوية قذف α وسرعة ابتدائية v₀:\n  - على Ox: a_x = 0 ⇒ v_x = v₀·cos(α) = ثابت ⇒ x(t) = v₀·cos(α)·t + x₀.\n  - على Oy: a_y = −g ⇒ v_y(t) = −g·t + v₀·sin(α) ⇒ y(t) = −½·g·t² + v₀·sin(α)·t + y₀.\n• بحذف الزمن t نجد معادلة المسار القطعي المكافئ.\n• الذروة S (أعلى نقطة): v_y = 0 ⇒ t_S = v₀·sin(α)/g ، y_S = v₀²·sin²(α)/(2g) + y₀.\n• المدى P (نقطة السقوط على نفس المستوى): y = 0 ⇒ x_P = v₀²·sin(2α)/g (أكبر مدى عند α = 45°!).",
                    formula = "y(x) = −g/(2v₀²cos²α)·x² + tan(α)·x + y₀",
                    quickExample = "يمكن حساب السرعة عند أي نقطة (مثلاً عند السقوط) بمبرهنة الطاقة الحركية: ½mv² − ½mv₀² = m·g·Δh!",
                    funnyTip = "تذكّر الكلمتين الذهبيتين: الذروة = (v_y = 0)، المدى = (y = 0)!",
                    commonTrap = "استعمال α بالراديان في الحاسبة بدل الدرجة (Deg)، أو اعتبار v = 0 عند الذروة (تبقى v = v_x = v₀·cos α ≠ 0!).",
                    checkQuestion = "ما هي المركبة التي تنعدم عند أعلى نقطة (الذروة) في حركة قذيفة؟",
                    checkOptions = listOf("v_y = 0", "v_x = 0", "v = 0 تماماً", "التسارع g = 0"),
                    checkCorrectIndex = 0,
                    checkExplanation = "تبقى v_x = v₀·cos(α) ثابتة بينما تتوقف القذيفة عمودياً لحظياً عند الذروة."
                ),
                MathLessonStep(
                    id = "pm_l_energy",
                    title = "معادلة انحفاظ الطاقة ومبرهنة الطاقة الحركية في الميكانيك",
                    body = "• الطاقة الحركية: E_c = ½·m·v² (J).\n• الطاقة الكامنة الثقالية: E_pp = m·g·z (حيث z الارتفاع عن المستوى المرجعي).\n• عمل قوة ثابتة: W(F) = F·d·cos(θ) (عمل الاحتكاك سالب مقاوم: W(f) = −f·d).\n• مبرهنة الطاقة الحركية (بين A و B): ΔE_c = E_c(B) − E_c(A) = ΣW(F_ext).\n• معادلة انحفاظ الطاقة: E_c(A) + E_pp(A) + W_محرك = E_c(B) + E_pp(B) + |W_احتكاك|.",
                    formula = "½·m·v_B² − ½·m·v_A² = ΣW(F_ext)  |  W(f) = −f·d",
                    quickExample = "في مستوي مائل خشن طوله AB وارتفاعه h: ½m·v_B² − ½m·v_A² = m·g·h − f·AB (في النزول!).",
                    funnyTip = "العمل هو جسر السرعة دون زمن! متى طلب منك التمرين سرعة ولا يوجد زمن في المعطيات، افتح مبرهنة الطاقة الحركية فوراً!",
                    commonTrap = "إهمال إشارة السالب لعمل الثقل في الصعود (−m·g·h) أو عمل الاحتكاك (−f·d)!",
                    checkQuestion = "ما قيمة عمل قوة رد الفعل الناظمي R على سطح مائل أو أفقي؟",
                    checkOptions = listOf("0 (معدوم دائماً)", "m·g·d", "−f·d", "m·g·h"),
                    checkCorrectIndex = 0,
                    checkExplanation = "لأن R عمودي دائماً على شعاع الانتقال AB (cos 90° = 0)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "pm_e1", unitId = uid, title = "حساب سرعة ودور قمر اصطناعي حول الأرض",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "أقمار • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "قمر صناعي يدور على ارتفاع h = 600 km فوق سطح الأرض (R_T = 6400 km، G·M_T = 4×10¹⁴ SI).",
                    formulaDisplay = "r = R_T + h = 7×10⁶ m",
                    subQuestions = listOf("احسب نصف قطر المدار r بالمتر.", "احسب السرعة المدارية v والدور T."),
                    hints = listOf("r = (6400 + 600)×10³ m.", "v = √(GM/r) و T = 2πr/v."),
                    solutionSteps = listOf(
                        "r = 6400 + 600 = 7000 km = 7×10⁶ m.",
                        "v = √(4×10¹⁴ / 7×10⁶) ≈ 7.56×10³ m/s.",
                        "T = 2π × 7×10⁶ / 7560 ≈ 5818 s ≈ 97 min."
                    ),
                    finalAnswer = "v ≈ 7560 m/s ، و T ≈ 97 min."
                ),
                MathExercise(
                    id = "pm_e2", unitId = uid, title = "حساب التسارع وقوة الاحتكاك على مستوي مائل",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "مستوي مائل • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "جسم كتلته m = 2 kg ينزلق من السكون على مستوي مائل بزاوية α = 30° ويقطع مسافة 4 m في زمن 2 s (g = 10 m/s²).",
                    formulaDisplay = "x = ½·a·t² | f = m·(g·sin α − a)",
                    subQuestions = listOf("احسب التسارع a.", "احسب شدة قوة الاحتكاك f."),
                    hints = listOf("4 = ½ × a × 4 ⇒ a = 2 m/s²."),
                    solutionSteps = listOf(
                        "من x = ½·a·t²: 4 = 0.5 × a × 2² ⇒ a = 2 m/s².",
                        "m·g·sin(30°) − f = m·a ⇒ 2×10×0.5 − f = 2×2 ⇒ 10 − f = 4 ⇒ f = 6 N."
                    ),
                    finalAnswer = "a = 2 m/s² ، f = 6 N."
                ),
                MathExercise(
                    id = "pm_e3", unitId = uid, title = "استخراج ثابت الاحتكاك k من السقوط الشاقولي",
                    difficulty = ExerciseDifficulty.EASY, tag = "سقوط • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "كرة كتلتها m = 0.5 kg تسقط شاقولياً (مع إهمال دافعة أرخميدس) فتبلغ سرعة حدية v_l = 10 m/s (g = 10 m/s²).",
                    formulaDisplay = "عند v = v_l: f = P ⇒ k·v_l = m·g",
                    subQuestions = listOf("احسب ثابت الاحتكاك k و ثابت الزمن τ."),
                    hints = listOf("k = m·g / v_l و τ = m / k."),
                    solutionSteps = listOf(
                        "k = (0.5 × 10) / 10 = 0.5 kg/s.",
                        "τ = 0.5 / 0.5 = 1.0 s."
                    ),
                    finalAnswer = "k = 0.5 SI ، τ = 1.0 s."
                ),
                MathExercise(
                    id = "pm_e4", unitId = uid, title = "حساب ارتفاع الذروة والمدى الأفقي لقذيفة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "قذيفة • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "تُقذف كرة من سطح الأرض بسرعة v₀ = 20 m/s وزاوية α = 30° (g = 10 m/s²).",
                    formulaDisplay = "y_S = v₀²sin²α / (2g) | x_P = v₀²sin(2α) / g",
                    subQuestions = listOf("احسب أقصى ارتفاع (الذروة) والمدى الأفقي."),
                    hints = listOf("sin(30°) = 0.5 ، sin(60°) ≈ 0.866."),
                    solutionSteps = listOf(
                        "y_S = (400 × 0.25) / 20 = 5 m.",
                        "x_P = (400 × 0.866) / 10 ≈ 34.64 m."
                    ),
                    finalAnswer = "y_S = 5 m ، x_P ≈ 34.64 m."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "pm_q1", unitId = uid, question = "أي مرجع يُستعمل لدراسة حركة الكواكب حول الشمس؟", options = listOf("المرجع الهيليومركزي", "المرجع الجيومركزي", "المرجع السطحي الأرضي", "المرجع الذري"), correctIndex = 0, explanation = "مركز الشمس = هيليومركزي، مركز الأرض = جيومركزي."),
                MathQuizQuestion(id = "pm_q2", unitId = uid, question = "في حركة قذيفة مهملة الاحتكاك، تكون السرعة الأفقية v_x:", options = listOf("ثابتة دوماً", "متزايدة خطياً", "تنعدم عند الذروة", "تساوي −gt"), correctIndex = 0, explanation = "لا توجد قوة أفقية (a_x = 0) إذن v_x = v₀·cos(α) = ثابت."),
                MathQuizQuestion(id = "pm_q3", unitId = uid, question = "قانون كبلر الثالث يُعبّر عنه بالعلاقة:", options = listOf("T² / r³ = ثابت", "T / r = ثابت", "T³ / r² = ثابت", "T·r = ثابت"), correctIndex = 0, explanation = "نسبة مربع الدور إلى مكعب نصف المحور الأكبر ثابتة لنفس الجاذب المركزي."),
                MathQuizQuestion(id = "pm_q4", unitId = uid, question = "عند لحظة بداية السقوط الحقيقي (v₀ = 0)، قوة الاحتكاك f تساوي:", options = listOf("0", "P", "Π", "m·g"), correctIndex = 0, explanation = "بما أن f = k·vⁿ فعند v = 0 تكون f = 0."),
                MathQuizQuestion(id = "pm_q5", unitId = uid, question = "ما شرط الحصول على أكبر مدى أفقي لقذيفة من سطح الأرض؟", options = listOf("زاوية قذف α = 45°", "α = 90°", "α = 0°", "α = 30°"), correctIndex = 0, explanation = "المدى يتناسب مع sin(2α) الذي يبلغ قيمته العظمى 1 عند α = 45°."),
                MathQuizQuestion(id = "pm_q6", unitId = uid, question = "هل تتعلق سرعة القمر الصناعي المدارية بكتلته m؟", options = listOf("لا، تُختزل كتلة القمر m", "نعم، تتناسب طردياً مع m", "تتناسب عكسياً مع m", "فقط عند القطبين"), correctIndex = 0, explanation = "v = √(G·M_T / r) تعتمد على كتلة الكوكب الجاذب ونصف قطر المدار فقط."),
                MathQuizQuestion(id = "pm_q7", unitId = uid, question = "في السقوط الشاقولي الحقيقي، ما قيمة التسارع الابتدائي a₀ عند إهمال دافعة أرخميدس؟", options = listOf("g", "0", "g/2", "2g"), correctIndex = 0, explanation = "عند t = 0 تكون f = 0 فتؤثر فقط قوة الثقل P = m·g."),
                MathQuizQuestion(id = "pm_q8", unitId = uid, question = "ماذا تمثل مساحة الحيز المحصور تحت منحنى v(t)؟", options = listOf("المسافة المقطوعة d", "التسارع a", "القوة F", "الكتلة m"), correctIndex = 0, explanation = "المسافة هي تكامل السرعة بالنسبة للزمن."),
                MathQuizQuestion(id = "pm_q9", unitId = uid, question = "ما هي وحدة ثابت الجذب العام G في النظام الدولي؟", options = listOf("N·m²·kg⁻²", "N/kg", "m/s²", "J·s"), correctIndex = 0, explanation = "من F = G·M·m/r² نجد G = F·r²/(M·m)."),
                MathQuizQuestion(id = "pm_q10", unitId = uid, question = "على مستوي مائل بزاوية α، ما قيمة عمل قوة الثقل عند النزول لمسافة d؟", options = listOf("+m·g·d·sin(α)", "−m·g·d·sin(α)", "m·g·d·cos(α)", "0"), correctIndex = 0, explanation = "الارتفاع العمودي h = d·sin(α) وفي النزول يكون العمل موجباً محركاً."),
                MathQuizQuestion(id = "pm_q11", unitId = uid, question = "ما سرعة قمر جيو-مستقر بالنسبة لسطح الأرض؟", options = listOf("يبدو ساكناً (دوره 24 ساعة)", "يدور مرتين يومياً", "يسقط نحو القطب", "سرعته صفر في الفضاء"), correctIndex = 0, explanation = "يطابق دوران الأرض حول نفسها فيظهر ثابتاً في نفس البقعة."),
                MathQuizQuestion(id = "pm_q12", unitId = uid, question = "في معلم فريني لحركة دائرية منتظمة، التسارع الناظمي a_n يساوي:", options = listOf("v² / r", "dv / dt", "v · r", "0"), correctIndex = 0, explanation = "التسارع المماسي معدوم ويبقى الناظمي v²/r موجهاً نحو المركز.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "pm_f1", unitId = uid, category = "أقمار", title = "سرعة ودور القمر الصناعي", formula = "v = √(G·M / r)  |  T²/r³ = 4π²/(G·M)", memoryTrick = "لا تنس: r = R_T + h وبالمتر!"),
                MathFormulaCard(id = "pm_f2", unitId = uid, category = "قذيفة", title = "الشرط الذهبي للذروة والمدى", formula = "الذروة: v_y = 0  |  المدى: y = 0 (أقصاه عند 45°)", memoryTrick = "تحلّ 90% من أسئلة القذيفة بهذه الكلمتين!"),
                MathFormulaCard(id = "pm_f3", unitId = uid, category = "سقوط", title = "معادلة السقوط الحقيقي", formula = "dv/dt + (k/m)v = g(1−ρ₀/ρ)  |  τ = v_l/a₀", memoryTrick = "تقاطع المماس عند 0 مع v_l يعطيك τ!"),
                MathFormulaCard(id = "pm_f4", unitId = uid, category = "مائل", title = "إسقاط الثقل على المائل", formula = "P_x = m·g·sin(α)  |  P_y = m·g·cos(α)", memoryTrick = "الـ f دائماً عكس جهة الحركة!"),
                MathFormulaCard(id = "pm_f5", unitId = uid, category = "طاقة", title = "مبرهنة الطاقة الحركية", formula = "½mv_B² − ½mv_A² = ΣW(F_ext)  |  W(f) = −f·d", memoryTrick = "استعملها كلما غاب الزمن في التمرين!"),
                MathFormulaCard(id = "pm_f6", unitId = uid, category = "قوانين", title = "القانون الثاني لنيوتن", formula = "ΣF_ext = m·a_G  |  a_n = v²/r", memoryTrick = "ابدأ دوماً بـ: الجملة ← المرجع ← القوى!")
            )
        )
    }

    private fun circuitsUnit(): MathUnit {
        val uid = "phy_circuits"
        return MathUnit(
            id = uid,
            order = 3,
            title = "الظواهر الكهربائية (ثنائيات القطب RC و RL)",
            shortTitle = "الظواهر الكهربائية",
            subtitle = "الشحن والتفريغ • إقامة وانقطاع التيار • المعادلات التفاضلية • الطاقة • الربط",
            accentHex = 0xFF2563EB,
            accentDarkHex = 0xFF1E40AF,
            symbolBadge = "RC/RL",
            estimatedMinutes = 95,
            streams = BacStream.SCIENTIFIC_ONLY,
            subject = BacSubject.PHYSICS,
            funIntro = "الكهرباء في البكالوريا أسهل من شرب الماء! أربع معادلات تفاضلية ثابتة بحلولها الأسّية، ونفس النسب السحرية (63% و 37% و 5τ) تتكرر كل عام!",
            lessons = listOf(
                MathLessonStep(
                    id = "pc_l1",
                    title = "المكثفة ثنائي القطب RC: شحن وتفريغ والمعادلة التفاضلية",
                    body = "• العلاقات الأساسية: q(t) = C·u_C(t) و i(t) = dq/dt = C·(du_C/dt).\n• الشحن (مولد توتر E): u_C + u_R = E ⇒ RC·(du_C/dt) + u_C = E.\n  - الحل: u_C(t) = E·(1 − e^(−t/τ)) ، q(t) = C·E·(1 − e^(−t/τ)) ، i(t) = (E/R)·e^(−t/τ).\n• التفريغ (u_C(0) = E دون مولد): RC·(du_C/dt) + u_C = 0.\n  - الحل: u_C(t) = E·e^(−t/τ) ، i(t) = −(E/R)·e^(−t/τ).\n• ثابت الزمن τ = R·C: عند t = τ تبلغ u_C نسبة 63% في الشحن و 37% في التفريغ. النظام الدائم يبدأ عملياً عند t = 5τ!",
                    formula = "RC·du_C/dt + u_C = E  ⇒  u_C(t) = E·(1 − e^(−t/τ))  |  τ = R·C",
                    quickExample = "عند t = 0 في الشحن: u_C(0) = 0 و i(0) = E/R (أعظمي). في النظام الدائم: u_C = E و i = 0 (قاطعة مفتوحة!).",
                    funnyTip = "الرقمان السحريان: «63% في الصعود (الشحن)، و 37% في النزول (التفريغ)»!",
                    commonTrap = "نسيان إشارة الناقص في شدة تيار التفريغ i(t) = −(E/R)·e^(−t/τ) أو نسيان تحويل µF إلى F (×10⁻⁶)!",
                    checkQuestion = "ما قيمة u_C عند t = τ أثناء شحن مكثفة ابتدائياً فارغة؟",
                    checkOptions = listOf("0.63·E", "0.37·E", "0.5·E", "E"),
                    checkCorrectIndex = 0,
                    checkExplanation = "1 − e⁻¹ ≈ 1 − 0.37 = 0.63."
                ),
                MathLessonStep(
                    id = "pc_l_rc_energy",
                    title = "الطاقة المخزنة في المكثفة وزمن نصف الشحن t₁/₂ وربط المكثفات",
                    body = "• الطاقة الكهربائية: E_C(t) = ½·C·u_C²(t) = ½·q²(t)/C. الطاقة الأعظمية: E_max = ½·C·E².\n• زمن نصف الشحن/التفريغ: t₁/₂ = τ·ln(2) ≈ 0.69·τ.\n• في منحنى الطاقة E_C(t): ثابت الزمن يقرأ من u_C(τ) = 0.63E، لكن عند t = τ تبلغ E_C نسبة (0.63)² ≈ 0.40·E_max في الشحن و (0.37)² ≈ 0.14·E_max في التفريغ!\n• ربط المكثفات: على التفرع (التوازي) C_eq = C₁ + C₂ | على التسلسل 1/C_eq = 1/C₁ + 1/C₂ (عكس المقاومات!).",
                    formula = "E_C = ½·C·u_C²  |  t₁/₂ = τ·ln(2)  |  تفرع: C_eq = C₁+C₂",
                    quickExample = "مكثفة C = 100 µF تحت E = 10 V ⇒ E_max = 0.5 × 10⁻⁴ × 100 = 5 mJ.",
                    funnyTip = "الـ E_C فيها مربع! لذا عند t = τ في الشحن ليست 63% بل (0.63)² ≈ 40%!",
                    commonTrap = "الخلط بين ربط المكثفات وربط المقاومات — المكثفات على التفرع تُجمع، وعلى التسلسل تجمع مقلوباتها!",
                    checkQuestion = "ما قيمة ثابت الزمن لتناقص الطاقة إلى نصف قيمتها الأعظمية في تفريغ RC؟",
                    checkOptions = listOf("t = (τ/2)·ln(2)", "t = τ·ln(2)", "t = τ", "t = 5τ"),
                    checkCorrectIndex = 0,
                    checkExplanation = "E_C(t) = E_max·e^(−2t/τ) = E_max/2 ⇒ 2t/τ = ln(2) ⇒ t = (τ/2)·ln(2)."
                ),
                MathLessonStep(
                    id = "pc_l2",
                    title = "الوشيعة ثنائي القطب RL: إقامة التيار والمقاومة الداخلية r",
                    body = "• توتر الوشيعة غير المثالية: u_b = L·(di/dt) + r·i (أما المثالية فـ r = 0).\n• عند إقامة التيار (غلق القاطعة مع مولد E): u_b + u_R = E ⇒ L·(di/dt) + (R + r)·i = E.\n• الحل: i(t) = I₀·(1 − e^(−t/τ)) حيث I₀ = E / (R + r) و τ = L / (R + r).\n• في النظام الدائم (t ≥ 5τ): di/dt = 0 ⇒ i = I₀ ، u_b = r·I₀ (الوشيعة تسلك سلوك ناقل أومي مقاومته r!).\n• لتحديد r من المنحنى: r = u_b(دائم) / I₀ أو R + r = E / I₀.",
                    formula = "di/dt + (1/τ)·i = E/L  ⇒  i(t) = I₀·(1 − e^(−t/τ))  |  I₀ = E/(R+r)",
                    quickExample = "عند t = 0 أثناء إقامة التيار: i(0) = 0 (الوشيعة تعاكس تغيّر التيار!) وبالتالي u_b(0) = E.",
                    funnyTip = "الفرق بين المكثفة والوشيعة في النظام الدائم: «المكثفة = قاطعة مفتوحة (i=0)» ، «الوشيعة المثالية = سلك ناقل (u_b=0)!»",
                    commonTrap = "نسيان المقاومة الداخلية r للوشيعة عند حساب I₀ أو τ!",
                    checkQuestion = "ما هو ثابت الزمن τ لدارة RL مقاومتها الكلية (R + r)؟",
                    checkOptions = listOf("L / (R + r)", "L·(R + r)", "(R + r) / L", "√(L·R)"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في الوشيعة τ = L / R_total (بالثانية)."
                ),
                MathLessonStep(
                    id = "pc_l_rl_off",
                    title = "انقطاع التيار في RL، الطاقة المغناطيسية، وصمام الأمان (Diode)",
                    body = "• عند فتح القاطعة فجأة (انقطاع التيار): تنهار شدة التيار بسرعة كبيرة فتصبح |di/dt| ضخمة جداً، ما يولد توتراً تحريضياً فائقاً قد يتسبب في شرارة كهربائية تُتلف القاطعة!\n• الحل: توصيل «صمام ثنائي» (Diode) بالتفرع مع الوشيعة (في جهة معاكسة لمولد E) لتأمين مسار آمن للتيار التحريضي أثناء الانقطاع!\n• المعادلة التفاضلية أثناء الانقطاع: L·(di/dt) + (R + r)·i = 0 ⇒ i(t) = I₀·e^(−t/τ).\n• الطاقة المغناطيسية المخزنة: E_L(t) = ½·L·i²(t) (وتبلغ أعظمها ½·L·I₀² في النظام الدائم).",
                    formula = "انقطاع RL: i(t) = I₀·e^(−t/τ)  |  E_L = ½·L·i²",
                    quickExample = "يمكن تعيين الذاتية L من τ = L/(R+r) ⇒ L = τ·(R+r) بوحدة الهنري (H).",
                    funnyTip = "دور الصمام الثنائي في RL: «يفتح طريق الهروب للتيار التحريضي عند فتح القاطعة فلا تحترق!»",
                    commonTrap = "كتابة u_R(t) = R·i(t) بوجود المولد أثناء الانقطاع أو نسيان الـ ½ في E_L = ½·L·i²!",
                    checkQuestion = "لماذا نركّب صماماً ثنائياً بالتفرع مع الوشيعة في دارة RL؟",
                    checkOptions = listOf("لمنع الشرارة الكهربائية وحماية القاطعة عند فتح الدارة", "لزيادة شدة I₀", "لتخزين شحنة موجبة", "لإلغاء المقاومة r"),
                    checkCorrectIndex = 0,
                    checkExplanation = "يسمح الصمام بمرور تيار التفريغ التحريضي للوشيعة بأمان عند فتح القاطعة."
                ),
                MathLessonStep(
                    id = "pc_l_graph",
                    title = "استغلال المنحنيات، راسم الاهتزاز المهبطي، والتحليل البُعدي",
                    body = "• راسم الاهتزاز المهبطي يقيس التوتر بين المدخل والأرضي؛ إذا أردنا عرض u_C و u_R في آن واحد نضع الأرضي بينهما ونعكس إشارة أحدهما (INV).\n• طريقة المماس عند t = 0: تقاطع المماس مع المستقيم المقارب الأفقي يعطي τ مباشرة.\n• طريقة النسبة: u_C(τ) = 0.63·E (شحن)، u_C(τ) = 0.37·E (تفريغ).\n• التحليل البُعدي الإلزامي: [τ = RC] = ([U]/[I])·([I]·[T]/[U]) = [T] ، [τ = L/R] = ([U]·[T]/[I]) / ([U]/[I]) = [T].",
                    formula = "ln(u_C) = −(1/τ)·t + ln(E)  ⇒  الميل = −1/τ!",
                    quickExample = "في المعادلات اللوغاريتمية للكهرباء: استخرج قيمة τ من ميل المستقيم = −1/τ ثم احسب C = τ/R أو L = τ(R+r).",
                    funnyTip = "القاعدة الذهبية للتحقق السريع: «دائماً احصل على τ بوحدة الثانية (s) في التحليل البُعدي!»",
                    commonTrap = "الخلط بين E (القوة المحركة للمولد) و E_C (الطاقة المخزنة) — راقب الرمز والسياق!",
                    checkQuestion = "ما هو ميل المستقيم الممثل لتغيرات ln(u_C) بدلالة t أثناء تفريغ مكثفة؟",
                    checkOptions = listOf("−1 / τ", "+1 / τ", "−τ", "E / R"),
                    checkCorrectIndex = 0,
                    checkExplanation = "بأخذ ln للطرفين في u_C(t) = E·e^(−t/τ) نجد ln(u_C) = −(1/τ)·t + ln(E)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "pc_e1", unitId = uid, title = "تحديد سعة المكثفة C والطاقة الأعظمية",
                    difficulty = ExerciseDifficulty.EASY, tag = "RC • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "دارة RC تتكون من مولد E = 10 V ومقاومة R = 1 kΩ، فكان ثابت الزمن τ = 0.2 s.",
                    formulaDisplay = "τ = R·C  |  E_max = (1/2)·C·E²",
                    subQuestions = listOf("احسب سعة المكثفة C.", "احسب الطاقة الأعظمية المخزنة فيها."),
                    hints = listOf("R = 1000 Ω، و C = τ / R."),
                    solutionSteps = listOf(
                        "C = τ / R = 0.2 / 1000 = 2×10⁻⁴ F = 200 µF.",
                        "E_max = 0.5 × 2×10⁻⁴ × 10² = 0.01 J = 10 mJ."
                    ),
                    finalAnswer = "C = 200 µF ، و E_max = 10 mJ."
                ),
                MathExercise(
                    id = "pc_e2", unitId = uid, title = "حساب المقاومة الداخلية r والذاتية L لوشيعة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "RL • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "دارة RL تحوي مولداً E = 12 V ومقاومة R = 50 Ω. في النظام الدائم بلغت شدة التيار I₀ = 0.2 A وثابت الزمن τ = 5 ms.",
                    formulaDisplay = "I₀ = E/(R+r) | L = τ·(R+r)",
                    subQuestions = listOf("احسب r.", "احسب الذاتية L بالهنري (H)."),
                    hints = listOf("R + r = 12 / 0.2 = 60 Ω."),
                    solutionSteps = listOf(
                        "R + r = E / I₀ = 12 / 0.2 = 60 Ω ⇒ r = 60 − 50 = 10 Ω.",
                        "L = τ × (R + r) = 0.005 × 60 = 0.3 H."
                    ),
                    finalAnswer = "r = 10 Ω ، L = 0.3 H."
                ),
                MathExercise(
                    id = "pc_e3", unitId = uid, title = "تحديد سعة مكثفة من التفريغ اللوغاريتمي",
                    difficulty = ExerciseDifficulty.HARD, tag = "RC • لوغاريتمي",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "أثناء تفريغ مكثفة عبر R = 2 kΩ، أعطى بيان ln(u_C) = f(t) مستقيماً ميله −5 s⁻¹.",
                    formulaDisplay = "الميل = −1/τ ⇒ τ = 0.2 s | C = τ / R",
                    subQuestions = listOf("استنتج ثابت الزمن τ.", "احسب السعة C بالميكروفاراد."),
                    hints = listOf("−1/τ = −5 ⇒ τ = 1/5 = 0.2 s."),
                    solutionSteps = listOf(
                        "−1/τ = −5 ⇒ τ = 0.2 s.",
                        "C = 0.2 / 2000 = 10⁻⁴ F = 100 µF."
                    ),
                    finalAnswer = "τ = 0.2 s ، C = 100 µF."
                ),
                MathExercise(
                    id = "pc_e4", unitId = uid, title = "حساب الطاقة المغناطيسية الأعظمية في الوشيعة",
                    difficulty = ExerciseDifficulty.EASY, tag = "طاقة RL • باك",
                    streams = BacStream.SCIENTIFIC_ONLY,
                    statement = "وشيعة ذاتيتها L = 0.4 H يجتازها في النظام الدائم تيار I₀ = 0.5 A.",
                    formulaDisplay = "E_L(max) = ½·L·I₀²",
                    subQuestions = listOf("احسب الطاقة الأعظمية المخزنة فيها."),
                    hints = listOf("0.5 × 0.4 × 0.25."),
                    solutionSteps = listOf("E_L = 0.5 × 0.4 × (0.5)² = 0.05 J = 50 mJ."),
                    finalAnswer = "E_L = 50 mJ."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "pc_q1", unitId = uid, question = "عند بلوغ النظام الدائم في دارة شحن RC، تكون شدة التيار i تساوي:", options = listOf("0", "E/R", "C·E", "E"), correctIndex = 0, explanation = "المكثفة المشحونة تماماً تمنع مرور التيار المستمر (قاطعة مفتوحة)."),
                MathQuizQuestion(id = "pc_q2", unitId = uid, question = "متى نعتبر المكثفة قد شُحنت عملياً بنسبة ≈ 99%؟", options = listOf("عند t = 5τ", "عند t = τ", "عند t = 0.5τ", "عند t = 2τ"), correctIndex = 0, explanation = "1 − e⁻⁵ ≈ 0.993 (أكثر من 99%)."),
                MathQuizQuestion(id = "pc_q3", unitId = uid, question = "التحليل البعدي لثابت الزمن τ هو:", options = listOf("[T] (الزمن)", "[M]", "[L]", "[I]"), correctIndex = 0, explanation = "ثابت الزمن يُقاس بالثانية في كل من RC و RL."),
                MathQuizQuestion(id = "pc_q4", unitId = uid, question = "الطاقة الأعظمية المخزنة في وشيعة ذاتيتها L:", options = listOf("(1/2)·L·I₀²", "L·I₀", "C·U²", "(1/2)·R·I₀²"), correctIndex = 0, explanation = "قانون الطاقة المغناطيسية: E_L = ½ L i²."),
                MathQuizQuestion(id = "pc_q5", unitId = uid, question = "السعة المكافئة لمكثفتين C₁ و C₂ مربوطتين على التفرع (التوازي) هي:", options = listOf("C₁ + C₂", "C₁·C₂/(C₁+C₂)", "|C₁ − C₂|", "2·C₁"), correctIndex = 0, explanation = "في التفرع تُجمع السعات مباشرة (عكس المقاومات!)."),
                MathQuizQuestion(id = "pc_q6", unitId = uid, question = "ما هو دور المكثفة عند لحظة بداية الشحن (t = 0) إذا كانت فارغة تماماً؟", options = listOf("سلك ناقل (u_C = 0 و i = E/R)", "قاطعة مفتوحة (i = 0)", "مولد توتر 2E", "مقاومة لانهائية"), correctIndex = 0, explanation = "توتّر المكثفة مستمر فلا يقفز فوراً ويبدأ من الصفر."),
                MathQuizQuestion(id = "pc_q7", unitId = uid, question = "ما هي قيمة التوتر u_C عند t = τ في عملية تفريغ مكثفة؟", options = listOf("0.37·E", "0.63·E", "0.5·E", "0"), correctIndex = 0, explanation = "e⁻¹ ≈ 0.368 ≈ 0.37."),
                MathQuizQuestion(id = "pc_q8", unitId = uid, question = "عند بلوغ النظام الدائم في دارة RL بوشيعة مثالية (r = 0)، يكون التوتر u_b:", options = listOf("0", "E", "E/2", "R·I₀"), correctIndex = 0, explanation = "di/dt = 0 و r = 0 ⇒ u_b = 0 (تسلك سلوك سلك ناقل!)."),
                MathQuizQuestion(id = "pc_q9", unitId = uid, question = "عبارة زمن نصف الشحن t₁/₂ في دارة RC هي:", options = listOf("τ·ln(2)", "τ/2", "5τ", "2τ"), correctIndex = 0, explanation = "u_C = E/2 ⇒ e^(−t/τ) = 1/2 ⇒ t₁/₂ = τ·ln(2) ≈ 0.69τ."),
                MathQuizQuestion(id = "pc_q10", unitId = uid, question = "ما وحدة الذاتية L للوشيعة في النظام الدولي؟", options = listOf("الهنري (H)", "الفاراد (F)", "الأوم (Ω)", "التسلا (T)"), correctIndex = 0, explanation = "L تُقاس بالهنري (H) و C بالفاراد (F)."),
                MathQuizQuestion(id = "pc_q11", unitId = uid, question = "عند تزايد شدة التيار في دارة RL، تكون قيمة الطاقة E_L عند t = τ:", options = listOf("≈ 0.40·E_max", "≈ 0.63·E_max", "≈ 0.50·E_max", "≈ 0.99·E_max"), correctIndex = 0, explanation = "(0.63)² ≈ 0.397 ≈ 40%."),
                MathQuizQuestion(id = "pc_q12", unitId = uid, question = "منحنى الشحن i(t) في دارة RC يأخذ شكلاً:", options = listOf("متناقصاً أسّياً من E/R نحو 0", "متزايداً نحو E/R", "ثابتاً", "جيبياً"), correctIndex = 0, explanation = "مع امتلاء المكثفة ينخفض تيار الشحن تدريجياً حتى ينعدم في النظام الدائم.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "pc_f1", unitId = uid, category = "RC", title = "ثابت الزمن وطاقة المكثفة", formula = "τ = R·C  |  E_C = (1/2)·C·u_C²", memoryTrick = "عند t = τ: 63% شحن / 37% تفريغ • النظام الدائم عند 5τ."),
                MathFormulaCard(id = "pc_f2", unitId = uid, category = "RL", title = "ثابت الزمن وطاقة الوشيعة", formula = "τ = L/(R+r)  |  E_L = (1/2)·L·i²", memoryTrick = "لا تنس المقاومة الداخلية r للوشيعة غير المثالية!"),
                MathFormulaCard(id = "pc_f3", unitId = uid, category = "شحن/تفريغ", title = "حلول RC الجاهزة", formula = "شحن: E(1−e^(−t/τ)) | تفريغ: E·e^(−t/τ)", memoryTrick = "تيار التفريغ مسبوق بإشارة ناقص (−)!"),
                MathFormulaCard(id = "pc_f4", unitId = uid, category = "ربط", title = "تجميع المكثفات", formula = "تفرع: C_eq = C₁+C₂ | تسلسل: 1/C_eq = 1/C₁+1/C₂", memoryTrick = "عكس قانون تجميع المقاومات تماماً!"),
                MathFormulaCard(id = "pc_f5", unitId = uid, category = "بيانات", title = "الطاقة ونصف الشحن", formula = "t₁/₂ = τ·ln(2) | E_C(τ شحن) ≈ 0.40·E_max", memoryTrick = "المربع يحوّل 0.63 إلى 0.40!"),
                MathFormulaCard(id = "pc_f6", unitId = uid, category = "أبعاد", title = "التحليل البُعدي", formula = "[R·C] = [L/R] = [T] (ثانية)", memoryTrick = "تأكد دوماً من وحدة µF → 10⁻⁶ F و mH → 10⁻³ H!")
            )
        )
    }
}
