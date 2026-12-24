package com.example.teacher

/**
 * Complete Algerian BAC Technology ("التكنولوجيا — الفروع الهندسية الأربعة") — 4 full units
 * Covering ALL 4 branches of TECH stream (coef 7!):
 *  1) الهندسة المدنية (Civil)
 *  2) الهندسة الميكانيكية (Mechanical)
 *  3) الهندسة الكهربائية (Electrical)
 *  4) هندسة الطرائق (Process Engineering)
 */
object BacTechnologyUnits {

    private val techOnly = setOf(BacStream.TECH)

    val units: List<MathUnit> = listOf(
        civilUnit(),
        mechanicalUnit(),
        electricalUnit(),
        processUnit()
    )

    private fun civilUnit(): MathUnit {
        val uid = "tech_civil"
        return MathUnit(
            id = uid, order = 1,
            title = "الهندسة المدنية: الشد والانضغاط، الانحناء البسيط، والخرسانة",
            shortTitle = "الهندسة المدنية",
            subtitle = "σ = N/S • المخططات T و M • الأنظمة المثلثية • الخرسانة • الطبوغرافيا",
            accentHex = 0xFFEA580C, accentDarkHex = 0xFF9A3412,
            symbolBadge = "σ=N/S", estimatedMinutes = 80, streams = techOnly,
            subject = BacSubject.TECHNOLOGY,
            funIntro = "يا بطل التقني رياضي (معامل 7!!)، الجسر لا يسقط طالما الإجهاد σ ≤ الإجهاد المسموح σ̄! هذه خلاصة مقاومة المواد والخرسانة والطبوغرافيا.",
            lessons = listOf(
                MathLessonStep(
                    id = "tc_l1", title = "شرط المقاومة في الشد والانضغاط وقانون هوك",
                    body = "الإجهاد الناظمي σ = N / S (بالميغاباسكال MPa = N/mm²). شرط المقاومة: σ ≤ σ̄ (أو [σ]). وقانون هوك يربط الإجهاد بالتشوه النسبي ε = ΔL / L₀ عبر معامل يونغ E، ومنه الاستطالة ΔL = (N · L₀) / (E · S).",
                    formula = "σ = N / S ≤ σ̄  |  σ = E · (ΔL / L₀)  |  1 MPa = 1 N/mm²",
                    quickExample = "عمود يحمل N = 200 kN = 200,000 N ومقطعه S = 10,000 mm² ⇒ σ = 20 MPa.",
                    funnyTip = "القاعدة الذهبية للوحدات في الهندسة المدنية: «نيوتن (N) مع ميليمتر² (mm²) = MPa مباشرة!»",
                    commonTrap = "نسيان تحويل القوة من kN إلى N (×1000) أو المساحة من cm² إلى mm² (×100)!",
                    checkQuestion = "ما هي الوحدة الناتجة مباشرة عند قسمة القوة بالـ N على المساحة بالـ mm²؟",
                    checkOptions = listOf("MPa (ميغاباسكال)", "Pa", "kPa", "Bar"),
                    checkCorrectIndex = 0,
                    checkExplanation = "1 N / 1 mm² = 10⁶ N / m² = 1 MPa."
                ),
                MathLessonStep(
                    id = "tc_l2", title = "الانحناء البسيط: ردود الأفعال ومخططا T و Mf",
                    body = "• لحساب ردود الأفعال (R_A, R_B) نطبق معادلات التوازن السكوني: ΣF_x = 0 ، ΣF_y = 0 ، ΣM/A = 0.\n• الجهد القاطع T(x): يقفز بمقدار الحمولة المركزة ويكون خطياً مع الحمولة الموزعة q.\n• العزم المنحني M_f(x): المشتق dM/dx = T(x)، لذا يبلغ M_f قيمته العظمى حيث ينعدم T(x)!\n• عارضة بسيطة طولها L وحمولة موزعة q: M_max = q·L² / 8. حمولة مركزة P في المنتصف: M_max = P·L / 4.",
                    formula = "q موزعة: M_max = qL² / 8  |  P بالوسط: M_max = PL / 4  |  σ_max = (|M_max| · y_max) / I_Gz",
                    quickExample = "عارضة L = 4 m عليها q = 10 kN/m ⇒ M_max = 10 × 16 / 8 = 20 kN·m.",
                    funnyTip = "تذكّر: «كلما عبر مخطط T خط الصفر، رسم M_f قمة جبل أو قاع وادي!»",
                    commonTrap = "عدم ضرب الحمولة الموزعة q في الطول (Q = q·L) وتركيزها في منتصف مجالها عند حساب العزم!",
                    checkQuestion = "في عارضة على مسندين بسيطين خاضعة لحمولة موزعة منتظمة q على كامل طولها L، ما قيمة M_max؟",
                    checkOptions = listOf("q·L² / 8", "q·L² / 4", "q·L / 2", "q·L² / 2"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الحالة القياسية للحمولة الموزعة تعطي مخطط قطع مكافئ ذروته q·L²/8 في المنتصف."
                ),
                MathLessonStep(
                    id = "tc_l3", title = "الأنظمة المثلثية (Treillis) وطريقة العقد",
                    body = "• شرط التعيين السكوني للنظام المثلثي: b = 2n − 3 (حيث b عدد القضبان و n عدد العقد).\n• طريقة عزل العقدة (Méthode des nœuds): نبدأ بعقدة لا يلتقي بها أكثر من قضيبين مجهولين ونطبق ΣF_x = 0 و ΣF_y = 0.\n• إشارة الجهد الداخلي: موجب (+) = شد (Traction)، سالب (−) = انضغاط (Compression).",
                    formula = "b = 2n − 3 (سكونياً معيَّن)  |  ΣF_x = 0 و ΣF_y = 0",
                    quickExample = "مثلث بسيط فيه n = 3 عقد و b = 3 قضبان: 2(3) − 3 = 3 ⇒ معيَّن سكونياً!",
                    funnyTip = "ارسم دائماً القوى خارجة من العقدة: إذا خرج الناتج موجباً فهو شد (T)، وإذا سالباً فهو انضغاط (C)!",
                    commonTrap = "البدء بعقدة بها 3 مجاهيل أو الخلط بين cos α و sin α في الإسقاط!",
                    checkQuestion = "متى يكون نظام مثلثي مسنود ببساطة ومزود بمسند مزدوج معيناً سكونياً؟",
                    checkOptions = listOf("b = 2n − 3", "b = n + 3", "b = 2n + 3", "b = 3n − 2"),
                    checkCorrectIndex = 0,
                    checkExplanation = "كل عقدة تعطي معادلتين (2n)، ومع 3 ردود أفعال خارجية يصبح الشرط b + 3 = 2n."
                ),
                MathLessonStep(
                    id = "tc_l4", title = "الخرسانة المسلحة (BAEL): التسليح بالانضغاط والشد",
                    body = "• في الخرسانة المسلحة (الشد): نهمل مقاومة الخرسانة للشد ونُسنده كلياً إلى الفولاذ!\n• مساحة التسليح المطلوبة في الشد البسيط: A_st ≥ N_u / σ_st (حيث σ_st = f_e / γ_s و γ_s = 1.15).\n• في الانضغاط البسيط: نأخذ معامل التخفيض α حسب النحافة λ، وتُحسب المساحة النظرية للخرسانة والفولاذ مع مراعاة شروط الحماية والتغليف.",
                    formula = "N_u = 1.35·G + 1.5·Q (ELU)  |  N_ser = G + Q (ELS)  |  σ_st = f_e / 1.15",
                    quickExample = "فولاذ FeE400 ⇒ σ_st = 400 / 1.15 ≈ 348 MPa.",
                    funnyTip = "الخرسانة بطلة في الانضغاط وضعيفة في الشد، لذلك نضع قضبان الفولاذ في الجهة المشدودة!",
                    commonTrap = "استعمال تركيبة G + Q في حالة الحد الأقصى (ELU) بدل 1.35G + 1.5Q!",
                    checkQuestion = "ما هي تركيبة التحميل في حالة الحد النهائي للمقاومة (ELU)؟",
                    checkOptions = listOf("1.35G + 1.5Q", "G + Q", "1.5G + 1.35Q", "2G + Q"),
                    checkCorrectIndex = 0,
                    checkExplanation = "المعامل 1.35 للأحمال الدائمة G و 1.5 للأحمال المتغيرة Q وفق BAEL."
                ),
                MathLessonStep(
                    id = "tc_l5", title = "الطبوغرافيا: التسوية المباشرة وحساب المناسيب والمساحات",
                    body = "• فرق المنسوب بين نقطتين: ΔZ = L_ar − L_av (القراءة الخلفية ناقص القراءة الأمامية).\n• منسوب النقطة B: Z_B = Z_A + ΔZ.\n• التحقق الإلزامي للجدول: ΣL_ar − ΣL_av = Z_fin − Z_init.\n• إحداثيات النقاط بالانحراف (Gisement): X_B = X_A + D·sin(G) ، Y_B = Y_A + D·cos(G).",
                    formula = "ΔZ = L_ar − L_av  |  Z_B = Z_A + ΔZ  |  ΣL_ar − ΣL_av = ΔZ_كلي",
                    quickExample = "Z_A = 100.00 m ، L_ar = 1.85 m ، L_av = 1.25 m ⇒ ΔZ = +0.60 m ⇒ Z_B = 100.60 m.",
                    funnyTip = "خلفية ناقص أمامية = صعود (+) أو نزول (−)! وتأكد من تطابق المجموع قبل مغادرة السؤال!",
                    commonTrap = "عكس sin و cos في الطبوغرافيا: تذكر أن الـ Gisement يُقاس من محور الشمال (Y) فـ X مع sin و Y مع cos!",
                    checkQuestion = "في الطبوغرافيا، كيف نتحقق من صحة جدول التسوية المباشرة؟",
                    checkOptions = listOf("ΣL_ar − ΣL_av = Z_fin − Z_init", "ΣL_ar + ΣL_av = 0", "L_ar × L_av = Z", "Z_fin = 2·Z_init"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الفرق بين مجموع القراءات الخلفية والأمامية يجب أن يساوي فرق المنسوب الكلي."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "tc_e1", unitId = uid, title = "التحقق من مقاومة عمود خرساني للانضغاط",
                    difficulty = ExerciseDifficulty.EASY, tag = "مدنية • RDM",
                    streams = techOnly,
                    statement = "عمود مساحته S = 400 cm² يخضع لقوة ضغط N = 600 kN. الإجهاد المسموح للخرسانة σ̄ = 18 MPa.",
                    formulaDisplay = "σ = N / S ≤ σ̄",
                    subQuestions = listOf("احسب σ وتحقق من شرط المقاومة."),
                    hints = listOf("N = 600,000 N ، S = 40,000 mm²."),
                    solutionSteps = listOf(
                        "σ = 600,000 / 40,000 = 15 MPa.",
                        "بما أن 15 MPa ≤ 18 MPa ← الشرط محقق والعمود مقاوم!"
                    ),
                    finalAnswer = "σ = 15 MPa ≤ 18 MPa (مقاوم)."
                ),
                MathExercise(
                    id = "tc_e2", unitId = uid, title = "حساب العزم الأعظمي وردود الأفعال لعارضة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "انحناء • باك",
                    streams = techOnly,
                    statement = "عارضة طولها L = 6 m على مسندين بسيطين A و B، تحمل حمولة موزعة q = 12 kN/m على كامل طولها.",
                    formulaDisplay = "R_A = R_B = qL / 2 | M_max = qL² / 8",
                    subQuestions = listOf("احسب R_A و R_B.", "احسب M_max في المنتصف."),
                    hints = listOf("بسبب التناظر يتقاسم المسندان الحمولة الكلية Q = 12 × 6."),
                    solutionSteps = listOf(
                        "Q = 12 × 6 = 72 kN ⇒ R_A = R_B = 36 kN.",
                        "M_max = (12 × 6²) / 8 = 432 / 8 = 54 kN·m."
                    ),
                    finalAnswer = "R_A = R_B = 36 kN ، M_max = 54 kN·m."
                ),
                MathExercise(
                    id = "tc_e3", unitId = uid, title = "حساب التسليح المشدود (BAEL) في حالة ELU",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "خرسانة • باك",
                    streams = techOnly,
                    statement = "رباط خرساني مشدود يخضع لـ G = 100 kN و Q = 80 kN. الفولاذ المستعمل FeE400 (γ_s = 1.15).",
                    formulaDisplay = "N_u = 1.35G + 1.5Q | A_st = N_u / σ_st",
                    subQuestions = listOf("احسب الجهد N_u.", "احسب مساحة التسليح A_st بالـ cm²."),
                    hints = listOf("σ_st = 400 / 1.15 = 347.8 MPa."),
                    solutionSteps = listOf(
                        "N_u = 1.35(100) + 1.5(80) = 135 + 120 = 255 kN = 255,000 N.",
                        "A_st = 255,000 / 347.8 ≈ 733 mm² = 7.33 cm²."
                    ),
                    finalAnswer = "N_u = 255 kN ، A_st ≈ 7.33 cm²."
                ),
                MathExercise(
                    id = "tc_e4", unitId = uid, title = "حساب منسوب نقطة باستخدام التسوية المباشرة",
                    difficulty = ExerciseDifficulty.EASY, tag = "طبوغرافيا • باك",
                    streams = techOnly,
                    statement = "منسوب النقطة A هو Z_A = 214.50 m. القراءة الخلفية على A هي 1.74 m، والأمامية على B هي 2.38 m.",
                    formulaDisplay = "ΔZ = L_ar − L_av | Z_B = Z_A + ΔZ",
                    subQuestions = listOf("احسب ΔZ ثم استنتج Z_B."),
                    hints = listOf("النتيجة سالبة أي أن B أخفض من A."),
                    solutionSteps = listOf(
                        "ΔZ = 1.74 − 2.38 = −0.64 m.",
                        "Z_B = 214.50 − 0.64 = 213.86 m."
                    ),
                    finalAnswer = "ΔZ = −0.64 m ، Z_B = 213.86 m."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "tc_q1", unitId = uid, question = "في عارضة على مسندين بسيطين خاضعة لحمولة مركزة في المنتصف، أين يكون العزم M_f أعظمياً؟", options = listOf("في منتصف العارضة (P·L / 4)", "عند المسند الأول", "عند المسند الثاني", "يساوي صفراً"), correctIndex = 0, explanation = "المخطط المثلثي للعزم يبلغ ذروته P·L/4 في الوسط."),
                MathQuizQuestion(id = "tc_q2", unitId = uid, question = "عند النقطة التي ينعدم فيها الجهد القاطع T(x)، يكون العزم المنحني M_f:", options = listOf("قيمة حدية عظمى أو صغرى", "صفراً دائماً", "غير معرف", "لانهائياً"), correctIndex = 0, explanation = "لأن dM/dx = T(x)، فانعدام المشتق يدل على نهاية عظمى أو صغرى لـ M_f."),
                MathQuizQuestion(id = "tc_q3", unitId = uid, question = "كم تساوي 50 cm² بالـ mm²؟", options = listOf("5000 mm²", "500 mm²", "50000 mm²", "0.5 mm²"), correctIndex = 0, explanation = "1 cm² = 100 mm² ومنه 50 × 100 = 5000 mm²."),
                MathQuizQuestion(id = "tc_q4", unitId = uid, question = "في الأنظمة المثلثية، الإشارة الموجبة (+) للجهد الداخلي في القضيب تعني:", options = listOf("شد (Traction)", "انضغاط (Compression)", "قص", "التواء"), correctIndex = 0, explanation = "حسب الاصطلاح الدولي: (+) شد و (−) انضغاط."),
                MathQuizQuestion(id = "tc_q5", unitId = uid, question = "معامل الأمان γ_s للفولاذ في الحالات العادية (BAEL) هو:", options = listOf("1.15", "1.50", "1.35", "2.00"), correctIndex = 0, explanation = "γ_s = 1.15 للفولاذ و γ_b = 1.50 للخرسانة في الحالة الدائمة."),
                MathQuizQuestion(id = "tc_q6", unitId = uid, question = "ما علاقة الاستطالة ΔL بقانون هوك في قضيب طوله L₀ ومقطعه S؟", options = listOf("ΔL = (N·L₀) / (E·S)", "ΔL = E·S / N", "ΔL = N·S / L₀", "ΔL = N / E"), correctIndex = 0, explanation = "من N/S = E·(ΔL/L₀) نستخرج ΔL = N·L₀ / (E·S)."),
                MathQuizQuestion(id = "tc_q7", unitId = uid, question = "في الطبوغرافيا، تُحسب الإحداثية الشرقية X_B انطلاقاً من X_A والانحراف G بالعلاقة:", options = listOf("X_A + D·sin(G)", "X_A + D·cos(G)", "X_A + D·tan(G)", "X_A − D/cos(G)"), correctIndex = 0, explanation = "الزاوية G تُقاس من الشمال Y، لذا sin(G) يعطي المركبة X.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "tc_f1", unitId = uid, category = "مدنية", title = "شرط المقاومة السريع", formula = "σ = N(N) / S(mm²) ≤ σ̄ (MPa)", memoryTrick = "لا تنس: kN × 10³ = N و cm² × 10² = mm²!"),
                MathFormulaCard(id = "tc_f2", unitId = uid, category = "انحناء", title = "العزوم الأعظمية القياسية", formula = "P بالوسط: PL/4 | q موزعة: qL²/8", memoryTrick = "حفظ هاتين الصيغتين يوفر لك 5 دقائق في الامتحان!"),
                MathFormulaCard(id = "tc_f3", unitId = uid, category = "مثلثية", title = "شرط التعيين السكوني", formula = "b = 2n − 3", memoryTrick = "المجهول + ردود الأفعال = 2 × عدد العقد!"),
                MathFormulaCard(id = "tc_f4", unitId = uid, category = "خرسانة", title = "تركيبات ELU و ELS", formula = "N_u = 1.35G + 1.5Q | N_ser = G + Q", memoryTrick = "ELU للانهيار (معاملات)، ELS للاستثمار!"),
                MathFormulaCard(id = "tc_f5", unitId = uid, category = "طبوغرافيا", title = "التحقق من التسوية", formula = "ΣL_ar − ΣL_av = Z_fin − Z_init", memoryTrick = "خلفية ناقص أمامية = فرق المنسوب!")
            )
        )
    }

    private fun mechanicalUnit(): MathUnit {
        val uid = "tech_mech"
        return MathUnit(
            id = uid, order = 2,
            title = "الهندسة الميكانيكية: التوافقات، التروس، الاستطاعة، و GRAFCET",
            shortTitle = "الهندسة الميكانيكية",
            subtitle = "التروس • التوافقات • P=C·ω • سلاسل الأبعاد • الهيدروليك",
            accentHex = 0xFFD97706, accentDarkHex = 0xFF92400E,
            symbolBadge = "P=Cω", estimatedMinutes = 80, streams = techOnly,
            subject = BacSubject.TECHNOLOGY,
            funIntro = "الميكانيك كلها 4 محاور مضمونة: نسبة التروس r، الاستطاعة P = C·ω، سلاسل الأبعاد، وقراءة التوافقات!",
            lessons = listOf(
                MathLessonStep(
                    id = "tm_l1", title = "نقل الحركة بالتروس ونسبة النقل r والاستطاعة",
                    body = "نسبة النقل r = N_sortie / N_entrée = (−1)^n · (Z_menantes / Z_menées) = Π(d_menantes) / Π(d_menées). والاستطاعة الميكانيكية P = C · ω حيث ω = 2π·N / 60 (rad/s). والمردود الكلي η = P_s / P_e = η₁ × η₂ × ...",
                    formula = "r = Π(Z_menantes) / Π(Z_menées)  |  P = C · ω  |  η = P_s / P_e",
                    quickExample = "ترس قائد Z₁ = 20 وترس منقاد Z₂ = 60 ⇒ r = 20/60 = 1/3 (مخفِّض للسرعة).",
                    funnyTip = "الترس الصغير يدور أسرع! والمردود الكلي لمراحل متتالية هو جداء المردودات: η = η₁ × η₂ × η₃.",
                    commonTrap = "التعويض بسرعة الدوران N (tr/min) مباشرة في P = C·ω دون تحويلها إلى rad/s!",
                    checkQuestion = "ما هي سرعة الدوران الزاوية ω لمحرك يدور بـ 600 tr/min؟",
                    checkOptions = listOf("20π rad/s", "600 rad/s", "10 rad/s", "100π rad/s"),
                    checkCorrectIndex = 0,
                    checkExplanation = "ω = 2π × 600 / 60 = 20π rad/s."
                ),
                MathLessonStep(
                    id = "tm_l2", title = "التوافقات (Ajustements) والخلوص والشد",
                    body = "• الحرف الكبير (مثل H7) يخص الثقب (Alésage)، والحرف الصغير (مثل g6, f7, p6) يخص العمود (Arbre).\n• التوافق بالخلوص (avec jeu): مثل H7/g6 أو H7/f7 — دائما J_min > 0.\n• التوافق بالشد (avec serrage): مثل H7/p6 أو H7/m6 — دائما J_max < 0.\n• حساب الخلوص: J_max = A_max − a_min ، J_min = A_min − a_max.",
                    formula = "J_max = A_max − a_min  |  J_min = A_min − a_max  |  IT_j = IT_A + IT_a",
                    quickExample = "ثقب 20 (+0.021 / 0) وعمود 20 (−0.007 / −0.020) ⇒ J_min = +0.007 ، J_max = +0.041 (خلوص!).",
                    funnyTip = "قاعدة التذكّر: «الحرف الكبير للثقب الكبير، والصغير للعمود الصغير!»",
                    commonTrap = "طرح A_max من a_max بدل a_min عند حساب أكبر خلوص J_max!",
                    checkQuestion = "كيف يُحسب أصغر خلوص J_min في توافق ثقب (A) مع عمود (a)؟",
                    checkOptions = listOf("A_min − a_max", "A_max − a_min", "A_max − a_max", "A_min + a_min"),
                    checkCorrectIndex = 0,
                    checkExplanation = "أصغر خلوص يتحقق عندما يكون الثقب في أصغر قطر والعمود في أكبر قطر."
                ),
                MathLessonStep(
                    id = "tm_l3", title = "مقاومة المواد في الميكانيك: القص والالتواء",
                    body = "• القص البسيط (Cisaillement): τ = T / S ≤ R_pg (حيث R_pg = R_eg / s).\n• الالتواء البسيط (Torsion) في عمود أسطواني: τ_max = (M_t / (I_0/v)) ≤ R_pg.\n• لعزم القصور القطبي لقرص قطره d: I_0 = π·d⁴ / 32 ، وبالتالي I_0/v = π·d³ / 16.",
                    formula = "τ = T / S ≤ R_pg (قص)  |  τ_max = 16·M_t / (π·d³) ≤ R_pg (التواء)",
                    quickExample = "خابور أو برغي تحت قص مزدوج ⇒ نقسم القوة على مقطعين: S_tot = 2·S!",
                    funnyTip = "في القص المزدوج لا تنس أن المقطع يقاوم مرتين (S × 2)!",
                    commonTrap = "الخلط بين الإجهاد الناظمي σ (الشد) وإجهاد القص τ (التماس) أو نسيان معامل الأمان s!",
                    checkQuestion = "ما هي قيمة المودول I_0/v لعمود دائري مصمت قطره d؟",
                    checkOptions = listOf("π·d³ / 16", "π·d⁴ / 32", "π·d² / 4", "π·d³ / 32"),
                    checkCorrectIndex = 0,
                    checkExplanation = "بما أن I_0 = π·d⁴/32 و v = d/2، فإن I_0/v = π·d³/16."
                ),
                MathLessonStep(
                    id = "tm_l4", title = "التحكم الهوائي والهيدروليكي (Vérins) و GRAFCET",
                    body = "• قوة دفع أسطوانة هوائية/هيدروليكية في الخروج: F_th = P · S = P · (π·D² / 4).\n• في الرجوع (بسبب وجود الساق d): F_r = P · (π·(D² − d²) / 4).\n• حساب سرعة الخروج بدلالة التدفق Q: v = Q / S.\n• في الموزعات الهوائية (Distributeurs): الرقم الأول = عدد المنافذ، الرقم الثاني = عدد الوضعيات (مثلاً 5/2 = 5 منافذ ووضعيتان).",
                    formula = "F = P · S  |  S_رجوع = π(D² − d²) / 4  |  1 bar = 10⁵ Pa = 0.1 MPa",
                    quickExample = "أسطوانة ضغطها P = 6 bar = 0.6 MPa ومساحتها S = 2000 mm² ⇒ F = 1200 N.",
                    funnyTip = "دائماً حوّل الضغط من bar إلى N/mm² بالقسمة على 10 (1 bar = 0.1 N/mm²)!",
                    commonTrap = "نسيان طرح مساحة الساق (π·d²/4) عند حساب قوة الرجوع!",
                    checkQuestion = "ماذا يمثل الرمز «5/2» في موزع هوائي؟",
                    checkOptions = listOf("5 منافذ ووضعيتان", "منفذان و5 وضعيات", "ضغط 5 بار لثانيتين", "5 أسطوانات"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الرقم الأول يشير لعدد الفتحات/المنافذ والثاني لعدد الوضعيات."
                ),
                MathLessonStep(
                    id = "tm_l5", title = "أسس دراسة التحضير (التصنيع و Contrat de phase)",
                    body = "• سرعة القطع في الخراطة: V_c = (π · D · N) / 1000 (m/min) ⇒ N = (1000 · V_c) / (π · D).\n• سرعة التغذية: V_f = f · N (mm/min) (حيث f التغذية بالدورة mm/tr).\n• زمن التشغيل: t_c = L_c / V_f.\n• مبدأ التموضع الإيزوستاتيكي (Mise en position): تقييد 6 درجات حرية (3 انتقال + 3 دوران) باستعمال 6 دبابيس (مثال 3-2-1).",
                    formula = "N = 1000·V_c / (π·D)  |  V_f = f·N  |  t_c = L / V_f",
                    quickExample = "D = 50 mm ، V_c = 157 m/min ⇒ N ≈ 1000 tr/min!",
                    funnyTip = "قاعدة التموضع 3-2-1: السطح الأكبر (3 دبابيس)، المرجع الجانبي (دبوسان)، الموقف (دبوس واحد)!",
                    commonTrap = "نسيان الضرب في 1000 في قانون N = 1000·V_c / (π·D) لأن D بالميليمتر و V_c بالمتر/دقيقة!",
                    checkQuestion = "كم درجة حرية تُقيدها نقطة التموضع الإيزوستاتيكي الكامل في الفضاء؟",
                    checkOptions = listOf("6 درجات حرية", "3 درجات حرية", "4 درجات حرية", "9 درجات حرية"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الجسم الصلب الحر يملك 3 انتقالات و 3 دورانات (المجموع 6)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "tm_e1", unitId = uid, title = "حساب نسبة النقل وعزم الخروج",
                    difficulty = ExerciseDifficulty.EASY, tag = "تروس • باك",
                    streams = techOnly,
                    statement = "محرك يعطي عزم C_e = 10 N·m وسرعة 1500 tr/min مربوط بمخفّض r = 1/5 ومردوده η = 0.9.",
                    formulaDisplay = "C_s = (η · C_e) / r",
                    subQuestions = listOf("احسب سرعة الخروج N_s وعزم الخروج C_s."),
                    hints = listOf("N_s = r · N_e."),
                    solutionSteps = listOf(
                        "N_s = (1/5) × 1500 = 300 tr/min.",
                        "C_s = 0.9 × 10 × 5 = 45 N·m."
                    ),
                    finalAnswer = "N_s = 300 tr/min ، C_s = 45 N·m."
                ),
                MathExercise(
                    id = "tm_e2", unitId = uid, title = "تحليل توافق واستخراج نوعه",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "توافقات • باك",
                    streams = techOnly,
                    statement = "لدينا توافق Ø30 H7/g6 بحيث الثقب (+0.021 / 0) والعمود (−0.007 / −0.020).",
                    formulaDisplay = "J_max = A_max − a_min | J_min = A_min − a_max",
                    subQuestions = listOf("احسب J_max و J_min ثم حدد نوع التوافق."),
                    hints = listOf("انتبه لإشارة السالب عند طرح قيم العمود."),
                    solutionSteps = listOf(
                        "J_max = 0.021 − (−0.020) = +0.041 mm.",
                        "J_min = 0 − (−0.007) = +0.007 mm.",
                        "بما أن J_max > 0 و J_min > 0 ⇒ توافق بخلوص (avec jeu)."
                    ),
                    finalAnswer = "J_min = +0.007 mm ، J_max = +0.041 mm (خلوص)."
                ),
                MathExercise(
                    id = "tm_e3", unitId = uid, title = "حساب قوة الدفع لأسطوانة هوائية",
                    difficulty = ExerciseDifficulty.EASY, tag = "هوائي • باك",
                    streams = techOnly,
                    statement = "أسطوانة قطر مكبسها D = 40 mm تعمل تحت ضغط هواء P = 6 bar (المردود 1).",
                    formulaDisplay = "F = P · (π·D² / 4)",
                    subQuestions = listOf("احسب القوة النظرية F بالنيوتن (N)."),
                    hints = listOf("P = 0.6 N/mm² ، S = π × 40² / 4 ≈ 1256.6 mm²."),
                    solutionSteps = listOf(
                        "S = 3.1416 × 1600 / 4 ≈ 1256.6 mm².",
                        "F = 0.6 × 1256.6 ≈ 754 N."
                    ),
                    finalAnswer = "F ≈ 754 N."
                ),
                MathExercise(
                    id = "tm_e4", unitId = uid, title = "حساب سرعة الدوران وزمن الخراطة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "تحضير • باك",
                    streams = techOnly,
                    statement = "قطعة قطرها D = 40 mm، سرعة القطع V_c = 125.6 m/min، التغذية f = 0.2 mm/tr وطول القطع L = 100 mm.",
                    formulaDisplay = "N = 1000·V_c / (π·D) | t_c = L / (f·N)",
                    subQuestions = listOf("احسب N ثم V_f وزمن القطع t_c."),
                    hints = listOf("π ≈ 3.14 ⇒ 125.6 / 3.14 = 40."),
                    solutionSteps = listOf(
                        "N = (1000 × 125.6) / (3.14 × 40) = 1000 tr/min.",
                        "V_f = 0.2 × 1000 = 200 mm/min.",
                        "t_c = 100 / 200 = 0.5 min = 30 s."
                    ),
                    finalAnswer = "N = 1000 tr/min ، t_c = 30 s."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "tm_q1", unitId = uid, question = "توافق 30 H7/g6 يُصنّف كتوافق:", options = listOf("بخلوص (بالتزلق / متحرك)", "بشد (بالكبس)", "غير قابل للتركيب", "مجهول"), correctIndex = 0, explanation = "المجال H7 مع العمود g6 يضمن دائماً خلوصاً موجباً."),
                MathQuizQuestion(id = "tm_q2", unitId = uid, question = "ما وحدة العزم الميكانيكي C في النظام الدولي؟", options = listOf("N·m", "N/mm²", "Watt", "rad/s"), correctIndex = 0, explanation = "العزم يساوي القوة (N) × الذراع (m)."),
                MathQuizQuestion(id = "tm_q3", unitId = uid, question = "في علبة تروس من مرحلتين مردودهما η₁ = 0.8 و η₂ = 0.9، المردود الكلي هو:", options = listOf("0.72", "1.70", "0.85", "0.10"), correctIndex = 0, explanation = "المردودات تُضرب ولا تُجمع: 0.8 × 0.9 = 0.72."),
                MathQuizQuestion(id = "tm_q4", unitId = uid, question = "كم تساوي 1 bar بـ N/mm² (MPa)؟", options = listOf("0.1 MPa", "10 MPa", "1 MPa", "100 MPa"), correctIndex = 0, explanation = "1 bar = 10⁵ Pa = 0.1×10⁶ Pa = 0.1 MPa."),
                MathQuizQuestion(id = "tm_q5", unitId = uid, question = "في سلسلة تروس خارجية متتالية عدد تعشيقاتها زوجي (n=2)، يكون اتجاه دوران عمود الخروج:", options = listOf("نفس اتجاه عمود الدخول", "معاكس لعمود الدخول", "عمودياً", "صفر"), correctIndex = 0, explanation = "كل تعشيقة خارجية تعكس الاتجاه: (−1)² = +1."),
                MathQuizQuestion(id = "tm_q6", unitId = uid, question = "التوافق H7/p6 يُستعمل عادة عندما نريد:", options = listOf("تركيباً ثابتاً بشد قوي", "انزلاقاً سهلاً", "تدوير يدوي حر", "فكاً متكرراً"), correctIndex = 0, explanation = "الرمز p6 يدل على قطر عمود أكبر من قطر الثقب H7 فيحدث شد."),
                MathQuizQuestion(id = "tm_q7", unitId = uid, question = "أي قانون يعطي سرعة دوران عمود الخراطة (tr/min)؟", options = listOf("N = 1000·V_c / (π·D)", "N = V_c · D", "N = π·D / V_c", "N = f · L"), correctIndex = 0, explanation = "لتحويل D من mm إلى m نضرب V_c في 1000.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "tm_f1", unitId = uid, category = "ميكانيك", title = "معادلات الاستطاعة والسرعة", formula = "P = C·ω  |  ω = π·N / 30  |  r = Z_قائد / Z_منقاد", memoryTrick = "لا تنس التحويل من tr/min إلى rad/s!"),
                MathFormulaCard(id = "tm_f2", unitId = uid, category = "توافقات", title = "حساب الخلوص الأعظمي والأصغري", formula = "J_max = A_max − a_min | J_min = A_min − a_max", memoryTrick = "الحرف الكبير للثقب والصغير للعمود!"),
                MathFormulaCard(id = "tm_f3", unitId = uid, category = "مقاومة", title = "القص والالتواء", formula = "τ = T / S (قص) | τ = 16·M_t / (π·d³) (التواء)", memoryTrick = "انتبه للقص المزدوج: S × 2!"),
                MathFormulaCard(id = "tm_f4", unitId = uid, category = "هوائي", title = "دفع الأسطوانة", formula = "F = P(MPa) · S(mm²) = F(N) | 1 bar = 0.1 MPa", memoryTrick = "قسم بار على 10 تحصل مباشرة على N/mm²!"),
                MathFormulaCard(id = "tm_f5", unitId = uid, category = "تحضير", title = "بارامترات القطع", formula = "N = 1000·V_c / (π·D) | V_f = f·N | t_c = L/V_f", memoryTrick = "الوحدات: D بالـ mm، V_c بالـ m/min!")
            )
        )
    }

    private fun electricalUnit(): MathUnit {
        val uid = "tech_elec"
        return MathUnit(
            id = uid, order = 3,
            title = "الهندسة الكهربائية: ثلاثي الطور، المحولات، المحركات و GRAFCET",
            shortTitle = "الهندسة الكهربائية",
            subtitle = "مثلث الاستطاعات • المحول • المحرك اللاتزامني • المنطق و GRAFCET",
            accentHex = 0xFFDC2626, accentDarkHex = 0xFF991B1B,
            symbolBadge = "3~", estimatedMinutes = 80, streams = techOnly,
            subject = BacSubject.TECHNOLOGY,
            funIntro = "ثلاثي الطور أسهل مما تتصور: احفظ √3 واستعمل مثلث الاستطاعات (P، Q، S) لتربط كل القوانين في رسمة واحدة!",
            lessons = listOf(
                MathLessonStep(
                    id = "te_l1", title = "النظام المتوازن ثلاثي الطور ومثلث الاستطاعات",
                    body = "• التوتر المركب U = √3 · V (مثلاً 400 V ≈ √3 × 230 V).\n• الاقتران نجمي (Y): I = J و U = √3·V.\n• الاقتران مثلثي (Δ): U = V و I = √3·J.\n• الاستطاعات: P = √3·U·I·cos(φ) (W) ، Q = √3·U·I·sin(φ) (var) ، S = √3·U·I (VA) = √(P² + Q²).",
                    formula = "P = √3·U·I·cos(φ)  |  Q = P·tan(φ)  |  S = √(P² + Q²)",
                    quickExample = "تحسين معامل الاستطاعة من cos(φ₁) إلى cos(φ₂): C = P·(tan φ₁ − tan φ₂) / (3·ω·U² في النجمي أو ω·U² في المثلثي).",
                    funnyTip = "الاقتران نجمي (Y): U = √3·V ، والاقتران مثلثي (Δ): I = √3·J!",
                    commonTrap = "جمع الاستطاعات الردية Q بدون مراعاة إشارتها (الحثية موجبة + والمكثفة سالبة −)!",
                    checkQuestion = "ما هي المعادلة الصحيحة للاستطاعة الفعالة في نظام متوازن ثلاثي الطور؟",
                    checkOptions = listOf("P = √3·U·I·cos(φ)", "P = U·I", "P = 3·U·I·sin(φ)", "P = U²/R فقط"),
                    checkCorrectIndex = 0,
                    checkExplanation = "وجود جذر 3 يميّز النظام ثلاثي الطور باستخدام القيم المركبة U و I."
                ),
                MathLessonStep(
                    id = "te_l2", title = "المحول الكهربائي أحادي الطور والمردود",
                    body = "• نسبة التحويل m = U₂₀ / U₁ = N₂ / N₁ = I₁ / I₂.\n• في تجربة الفراغ: نقيس ضياعات الحديد P_fer ≈ P₁₀.\n• في تجربة القصر (تحت توتر منخفض U₁cc): نقيس ضياعات النحاس P_cu ≈ P₁cc.\n• المردود الكلي: η = P₂ / (P₂ + P_fer + P_cu).",
                    formula = "m = N₂ / N₁ = U₂₀ / U₁  |  η = P₂ / (P₂ + P_fer + P_cu)",
                    quickExample = "إذا كان m < 1 فالمحول خافض للتوتر؛ وإذا m > 1 فالمحول رافع للتوتر.",
                    funnyTip = "التيار عكس التوتر واللفات: «حيث يرتفع التوتر ينخفض التيار لتبقى الاستطاعة محفوظة!»",
                    commonTrap = "عكس نسبة التيار في المحول! الصحيح هو N₂/N₁ = I₁/I₂.",
                    checkQuestion = "ماذا تقيس تجربة الدارة المفتوحة (الفراغ) في المحول؟",
                    checkOptions = listOf("ضياعات الحديد (P_fer)", "ضياعات النحاس (P_cu)", "المقاومة المكافئة R_s", "الانزلاق g"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في الفراغ I₂ = 0 و I₁ صغير جداً، لذلك تكون الضياعات أساساً ضياعات الحديد."
                ),
                MathLessonStep(
                    id = "te_l3", title = "المحرك اللاتزامني ثلاثي الطور (MAS)",
                    body = "• سرعة التزامن: n_s = f / p (tr/s) أو N_s = 60·f / p (tr/min)، حيث p عدد أزواج الأقطاب.\n• الانزلاق (Glissement): g = (n_s − n) / n_s (عدد بدون وحدة، غالباً 2%–6%).\n• العزم الكهرومغناطيسي: T_em = P_tr / Ω_s. العزم النافع: T_u = P_u / Ω.\n• حصيلة الاستطاعات: P_a → (P_js + P_fs) → P_tr → (P_jr = g·P_tr) → P_em → (P_m) → P_u.",
                    formula = "n_s = 60·f / p (tr/min)  |  g = (n_s − n) / n_s  |  P_jr = g · P_tr",
                    quickExample = "f = 50 Hz و p = 2 (محرك رباعي الأقطاب) ⇒ n_s = 60×50 / 2 = 1500 tr/min.",
                    funnyTip = "عدد الأقطاب 2p ≠ عدد أزواج الأقطاب p! «4 أقطاب تعني p = 2!»",
                    commonTrap = "التعويض بالسرعة n بـ tr/min في قانون العزم T_u = P_u / Ω دون تحويلها إلى rad/s!",
                    checkQuestion = "ما هي سرعة التزامن لمحرك لاتزامني بتردد 50 Hz وعدد أزواج أقطابه p = 2؟",
                    checkOptions = listOf("1500 tr/min", "3000 tr/min", "1000 tr/min", "750 tr/min"),
                    checkCorrectIndex = 0,
                    checkExplanation = "N_s = (60 × 50) / 2 = 1500 tr/min."
                ),
                MathLessonStep(
                    id = "te_l4", title = "التقويم (Redressement) والتضخيم (AOP)",
                    body = "• تقويم أحادي النوبة: U_moy = U_max / π.\n• تقويم ثنائي النوبة (جسر غرايتس 4 ثنائيات): U_moy = 2·U_max / π (حيث U_max = U_eff·√2).\n• المضخم العملياتي المثالي (AOP) في النظام الخطي: V⁺ = V⁻ و I⁺ = I⁻ = 0.\n  - عاكس (Inverseur): V_s = −(R₂/R₁)·V_e.\n  - غير عاكس (Non-inverseur): V_s = (1 + R₂/R₁)·V_e.",
                    formula = "جسر غرايتس: U_moy = 2·U_max / π  |  AOP عاكس: A_v = −R₂ / R₁",
                    quickExample = "في مضخم عاكس، إذا كانت R₂ = 10 kΩ و R₁ = 2 kΩ فإن V_s = −5·V_e.",
                    funnyTip = "الفرق في إشارة التكبير: «العاكس فيه ناقص (−R₂/R₁)، وغير العاكس فيه (1 + R₂/R₁)!»",
                    commonTrap = "نسيان ضرب التوتر الفعال U_eff في √2 للحصول على U_max قبل حساب U_moy!",
                    checkQuestion = "في مضخم عملياتي مثالي غير عاكس (Non-inverseur)، ما هو الكسب V_s / V_e؟",
                    checkOptions = listOf("1 + R₂/R₁", "−R₂/R₁", "R₁/R₂", "−1 − R₂/R₁"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في التركيب غير العاكس يرتبط المدخل (+) بالتوتر V_e ويكون التكبير موجباً وأكبر من 1."
                ),
                MathLessonStep(
                    id = "te_l5", title = "المنطق التوافقي والتعاقبي و GRAFCET",
                    body = "• معادلات التفعيل والتعطيل (معادلة المرحلة X_i في GRAFCET): X_i = (X_{i−1}·t + X_i) · X̄_{i+1}.\n• نبضات الساعة والعدّادات: القلاب JK ينقلب عندما J=K=1؛ والعداد الثنائي Modulo N يحتاج n قلابات بحيث 2ⁿ ≥ N.\n• مؤقت RC: τ = R·C ، والعتبة التقريبية للقلب المنطقي أو الشحن.",
                    formula = "X_i = (تنشيط + X_i) · تعطيـل̄  |  Modulo N: 2ⁿ ≥ N",
                    quickExample = "لبناء عداد Modulo 10 نحتاج n = 4 قلابات لأن 2³ = 8 < 10 ≤ 2⁴ = 16!",
                    funnyTip = "في GRAFCET: «تبقى المرحلة نشطة حتى تأتيها رصاصة التعطيل من المرحلة التالية X_{i+1}!»",
                    commonTrap = "كتابة المرحلة التالية دون النفي (Barre) في معادلة الذاكرة X_i!",
                    checkQuestion = "كم قلاباً نحتاج على الأقل لتصميم عداد عشري (Modulo 10)؟",
                    checkOptions = listOf("4 قلابات", "3 قلابات", "5 قلابات", "10 قلابات"),
                    checkCorrectIndex = 0,
                    checkExplanation = "2³ = 8 لا يكفي لتمثيل 10 حالات، لذا نحتاج 4 قلابات (2⁴ = 16 ≥ 10)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "te_e1", unitId = uid, title = "حساب نسبة التحويل في محول أحادي الطور",
                    difficulty = ExerciseDifficulty.EASY, tag = "محول • باك",
                    streams = techOnly,
                    statement = "محول مثالي يعمل تحت U₁ = 230 V وله N₁ = 1000 لفة و N₂ = 100 لفة.",
                    formulaDisplay = "m = N₂ / N₁ = U₂ / U₁",
                    subQuestions = listOf("احسب نسبة التحويل m وتوتر الثانوي U₂."),
                    hints = listOf("m = 100/1000 = 0.1."),
                    solutionSteps = listOf(
                        "m = 100 / 1000 = 0.1 (محول خافض).",
                        "U₂ = m × U₁ = 0.1 × 230 = 23 V."
                    ),
                    finalAnswer = "m = 0.1 ، U₂ = 23 V."
                ),
                MathExercise(
                    id = "te_e2", unitId = uid, title = "حساب الاستطاعة والتيار في محرك ثلاثي الطور",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "ثلاثي الطور • باك",
                    streams = techOnly,
                    statement = "محرك ثلاثي الطور يعمل على شبكة 400 V، استطاعته النافعة P_u = 6 kW، مردوده η = 0.8 ومعامل استطاعته cos(φ) = 0.8.",
                    formulaDisplay = "P_a = P_u / η | I = P_a / (√3·U·cos φ)",
                    subQuestions = listOf("احسب P_a الممتصة.", "احسب تيار الخط I."),
                    hints = listOf("√3 ≈ 1.732."),
                    solutionSteps = listOf(
                        "P_a = 6000 / 0.8 = 7500 W.",
                        "I = 7500 / (1.732 × 400 × 0.8) ≈ 13.53 A."
                    ),
                    finalAnswer = "P_a = 7.5 kW ، I ≈ 13.53 A."
                ),
                MathExercise(
                    id = "te_e3", unitId = uid, title = "حساب الانزلاق وضياعات جول في الدوار",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "محرك MAS • باك",
                    streams = techOnly,
                    statement = "محرك 50 Hz ذو 4 أقطاب يدور بسرعة n = 1440 tr/min، وتصله استطاعة P_tr = 5000 W.",
                    formulaDisplay = "g = (n_s − n)/n_s | P_jr = g · P_tr",
                    subQuestions = listOf("احسب p و n_s والانزلاق g.", "احسب ضياعات جول في الدوار P_jr."),
                    hints = listOf("4 أقطاب ⇒ p = 2."),
                    solutionSteps = listOf(
                        "n_s = 60×50 / 2 = 1500 tr/min.",
                        "g = (1500 − 1440) / 1500 = 0.04 = 4%.",
                        "P_jr = 0.04 × 5000 = 200 W."
                    ),
                    finalAnswer = "g = 4% ، P_jr = 200 W."
                ),
                MathExercise(
                    id = "te_e4", unitId = uid, title = "تصميم عداد ومعادلة مرحلة GRAFCET",
                    difficulty = ExerciseDifficulty.EASY, tag = "GRAFCET • باك",
                    streams = techOnly,
                    statement = "اكتب معادلة المرحلة X₂ إذا كانت المرحلة السابقة X₁ والشرط الانتقالي a والمرحلة التالية X₃.",
                    formulaDisplay = "X_i = (X_{i-1}·t + X_i) · X̄_{i+1}",
                    subQuestions = listOf("اكتب معادلة التفعيل والذاكرة والتعطيل لـ X₂."),
                    hints = listOf("التفعيل = X₁·a ، التعطيل = X̄₃."),
                    solutionSteps = listOf("X₂ = (X₁·a + X₂) · X̄₃."),
                    finalAnswer = "X₂ = (X₁·a + X₂) · X̄₃."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "te_q1", unitId = uid, question = "تُستعمل المكثفات على التوازي مع حمولة حثية من أجل:", options = listOf("رفع/تحسين معامل الاستطاعة cos(φ)", "زيادة المقاومة الداخلية", "خفض التردد", "توقف المحرك"), correctIndex = 0, explanation = "المكثف يمتص جزءاً من الاستطاعة الردية Q فيرفع cos(φ)."),
                MathQuizQuestion(id = "te_q2", unitId = uid, question = "في الاقتران المثلثي (Δ) لشبكة 230/400V، التوتر المطبق على كل ملف هو:", options = listOf("400 V (التوتر المركب U)", "230 V", "130 V", "690 V"), correctIndex = 0, explanation = "في المثلثي Δ يوصل كل ملف بين طورين فيخضع للتوتر المركب U."),
                MathQuizQuestion(id = "te_q3", unitId = uid, question = "ماذا تقيس الاستطاعة الظاهرية S؟", options = listOf("الفولت أمبير (VA)", "الواط (W)", "الفار (var)", "الأوم (Ω)"), correctIndex = 0, explanation = "وحدة S هي VA، ووحدة P هي W، ووحدة Q هي var."),
                MathQuizQuestion(id = "te_q4", unitId = uid, question = "في جسر غرايتس (تقويم ثنائي النوبة)، العلاقة بين التوتر المتوسط والأعظمي هي:", options = listOf("2·U_max / π", "U_max / π", "U_max / √2", "U_max / 2"), correctIndex = 0, explanation = "مضاعفة النوبات تضرب التوتر المتوسط في 2."),
                MathQuizQuestion(id = "te_q5", unitId = uid, question = "إذا كان لمحرك 6 أقطاب وتردد 50 Hz فإن سرعة التزامن تساوي:", options = listOf("1000 tr/min", "1500 tr/min", "3000 tr/min", "750 tr/min"), correctIndex = 0, explanation = "6 أقطاب تعني p = 3 أزواج: 60×50 / 3 = 1000 tr/min."),
                MathQuizQuestion(id = "te_q6", unitId = uid, question = "شرط الخطية في مضخم عملياتي (AOP) مثالي هو وجود:", options = listOf("تغذية عكسية نحو المدخل السالب (−)", "ربط المخرج بالمدخل (+)", "عدم وجود مقاومات", "تغذية مستمرة صفر"), correctIndex = 0, explanation = "التغذية المرتدة السالبة تبقي المضخم في النظام الخطي (V⁺ = V⁻)."),
                MathQuizQuestion(id = "te_q7", unitId = uid, question = "نسبة التحويل m في محول رافع للتوتر تحقق:", options = listOf("m > 1", "m < 1", "m = 0", "m < 0"), correctIndex = 0, explanation = "عندما يكون N₂ > N₁ يكون U₂ > U₁ وبالتالي m > 1.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "te_f1", unitId = uid, category = "كهرباء", title = "مثلث الاستطاعات ثلاثي الطور", formula = "P = S·cos(φ) | Q = S·sin(φ) | S = √3·U·I", memoryTrick = "المثلث القائم يحل كل أسئلة الشبكة الكهربائية!"),
                MathFormulaCard(id = "te_f2", unitId = uid, category = "اقتران", title = "نجمي (Y) ومثلثي (Δ)", formula = "Y: I=J ، U=√3·V | Δ: U=V ، I=√3·J", memoryTrick = "تذكّر أي مقدار يأخذ √3 في كل اقتران!"),
                MathFormulaCard(id = "te_f3", unitId = uid, category = "محرك", title = "السرعة والانزلاق", formula = "N_s = 60·f/p | g = (N_s−N)/N_s | P_jr = g·P_tr", memoryTrick = "لا تنس أن p = عدد الأقطاب ÷ 2!"),
                MathFormulaCard(id = "te_f4", unitId = uid, category = "إلكترونيك", title = "التقويم و AOP", formula = "غرايتس: 2U_max/π | عاكس: −R₂/R₁ | غير عاكس: 1+R₂/R₁", memoryTrick = "U_max = U_eff × √2 دائماً!"),
                MathFormulaCard(id = "te_f5", unitId = uid, category = "منطق", title = "معادلة المرحلة والعداد", formula = "X_i = (X_{i-1}·t + X_i)·X̄_{i+1} | 2ⁿ ≥ N", memoryTrick = "احسب قوى 2: 2,4,8,16,32!")
            )
        )
    }

    private fun processUnit(): MathUnit {
        val uid = "tech_process"
        return MathUnit(
            id = uid, order = 4,
            title = "هندسة الطرائق: الديناميكا الحرارية، الكيمياء العضوية، والليبيدات",
            shortTitle = "هندسة الطرائق",
            subtitle = "ΔH • ΔG و ΔS • الكيمياء العضوية • الليبيدات والتصبن • البوليمرات",
            accentHex = 0xFFF97316, accentDarkHex = 0xFFC2410C,
            symbolBadge = "ΔH", estimatedMinutes = 75, streams = techOnly,
            subject = BacSubject.TECHNOLOGY,
            funIntro = "قانون هس (Hess) مثل لعبة التركيب، وتفاعلات الكيمياء العضوية خريطة واحدة مترابطة! اضبط ΔG و ΔH والتصبن واضمن علامة ممتازة!",
            lessons = listOf(
                MathLessonStep(
                    id = "tp_l1", title = "قانون هس (أنثالبي التفاعل ΔH°) وطاقات الروابط",
                    body = "• باستخدام أنثالبي التكوين القياسي ΔH°_f: نواتج ناقص متفاعلات.\n• باستخدام طاقات الروابط D: متفاعلات ناقص نواتج (لأننا نكسر روابط المتفاعلات ونشكّل روابط النواتج!).\n• إذا كان ΔH < 0 فالتفاعل ناشر للحرارة (Exothermique)، وإذا ΔH > 0 فماص للحرارة (Endothermique).",
                    formula = "ΔH°_r = Σ ν·ΔH°_f(نواتج) − Σ ν·ΔH°_f(متفاعلات)",
                    quickExample = "ΔH = −285 kJ/mol ⇒ تفاعل ناشر للحرارة!",
                    funnyTip = "القاعدة: «نواتج ناقص متفاعلات» في أنثالبي التكوين، والعكس في طاقات الروابط!",
                    commonTrap = "نسيان ضرب أنثالبي كل مركب في معامله الستوكيومتري ν أو نسيان أن ΔH°_f للعنصر البسيط (O₂, H₂) يساوي الصفر!",
                    checkQuestion = "ما طبيعة التفاعل الكيميائي إذا كان ΔH° < 0؟",
                    checkOptions = listOf("ناشر للحرارة (Exothermique)", "ماص للحرارة", "متعادل حرارياً", "لا يحدث أبداً"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الإشارة السالبة تعني فقدان الجملة للحرارة نحو الوسط الخارجي."
                ),
                MathLessonStep(
                    id = "tp_l2", title = "المبدأ الثاني للديناميكا الحرارية: الإنتروبيا ΔS وطاقة غيبس ΔG",
                    body = "• الإنتروبيا S تقيس درجة العشوائية والاضطراب (الغاز أكثر اضطراباً من السائل، والسائل أكثر من الصلب).\n• أنثالبي غيبس الحر ΔG = ΔH − T·ΔS (بوحدة J أو kJ موحدة!).\n• تلقائية التحول: إذا ΔG < 0 (تلقائي/ناشر)، ΔG = 0 (في حالة توازن)، ΔG > 0 (غير تلقائي).",
                    formula = "ΔG = ΔH − T·ΔS  |  ΔG° = −R·T·ln(K)",
                    quickExample = "إذا ΔH < 0 و ΔS > 0 ⇒ ΔG < 0 دائماً (تفاعل تلقائي في جميع درجات الحرارة!).",
                    funnyTip = "حذارِ من الفخ الكلاسيكي: ΔH يعطى غالباً بـ kJ و ΔS بـ J/K — حوّل أحدهما قبل الطرح!",
                    commonTrap = "نسيان تحويل درجة الحرارة من °C إلى الكلفن (T = θ + 273)!",
                    checkQuestion = "متى يكون التفاعل تلقائياً عند درجة حرارة T؟",
                    checkOptions = listOf("ΔG < 0", "ΔG > 0", "ΔS = 0", "ΔH = T"),
                    checkCorrectIndex = 0,
                    checkExplanation = "شرط التلقائية تحت ضغط ودرجة حرارة ثابتين هو انخفاض الطاقة الحرة ΔG < 0."
                ),
                MathLessonStep(
                    id = "tp_l3", title = "الكيمياء العضوية: سلاسل التفاعل (ألكانات، ألكينات، كحولات، كيتونات)",
                    body = "• إماهة الألكين تعطي كحولاً (وفق قاعدة ماركوفنيكوف: الهيدروجين يتجه للكربون الأكثر هدرجة!).\n• أكسدة الكحول الأولي: تعطي ألدهيداً (أكسدة خفيفة) ثم حمضاً كربوكسيلياً (أكسدة عنيفة).\n• أكسدة الكحول الثانوي: تعطي كيتوناً. الكحول الثالثي: لا يتأكسد.\n• تفاعل الكاشف: محلول فهلنج و تولنز يتفاعلان مع الألدهيد فقط (وليس الكيتون!).",
                    formula = "ألكين + H₂O → كحول | كحول أولي + [O] → ألدهيد → حمض",
                    quickExample = "CH₂=CH-CH₃ + H₂O → CH₃-CH(OH)-CH₃ (2-بروبانول).",
                    funnyTip = "قاعدة ماركوفنيكوف الطريفة: «الغني يزداد غنى!» — الكربون الغني بالهيدروجين يأخذ الـ H الإضافي!",
                    commonTrap = "الخلط بين الألدهيد والكيتون في اختبار محلول فهلنج (الراسب الأحمر الآجوري للألدهيد فقط)!",
                    checkQuestion = "ما ناتج الأكسدة الخفيفة لكحول ثانوي؟",
                    checkOptions = listOf("كيتون", "ألدهيد", "حمض كربوكسيلي", "إستر"),
                    checkCorrectIndex = 0,
                    checkExplanation = "أكسدة الكحول الأولي تعطي ألدهيداً ثم حمضاً، أما الثانوي فيعطي كيتوناً فقط."
                ),
                MathLessonStep(
                    id = "tp_l4", title = "الليبيدات (الدسم)، الأحماض الدهنية، ومعاملات التصبن واليود",
                    body = "• الغليسيريد الثلاثي = غليسيرول + 3 أحماض دهنية.\n• مؤشر التصبن (I_s): كتلة KOH بـ (mg) اللازمة لتصبن 1 g من المادة الدسمة.\n• مؤشر اليود (I_i): كتلة اليود I₂ بـ (g) التي تثبت على 100 g من المادة الدسمة (يقيس درجة عدم التشبع = عدد الروابط الثنائية C=C!).\n• مؤشر الحموضة (I_a): كتلة KOH بـ (mg) اللازمة لتعديل الأحماض الدهنية الحرة في 1 g.",
                    formula = "I_s = (3 × 56 × 10³) / M_TG  |  n(C=C) = (I_i × M_TG) / (254 × 100)",
                    quickExample = "كلما ارتفع مؤشر اليود I_i، زاد عدد الروابط المضاعفة وأصبح الدسم أكثر سيولة (زيت نباتي)!",
                    funnyTip = "الأرقام السحرية: M(KOH) = 56 g/mol و M(I₂) = 254 g/mol — احفظهما كاسمك!",
                    commonTrap = "نسيان الضرب في 10³ في مؤشر التصبن (لأن I_s بالـ mg/g بينما M بالـ g/mol)!",
                    checkQuestion = "ماذا يقيس مؤشر اليود (I_i) في تحليل المواد الدسمة؟",
                    checkOptions = listOf("درجة عدم التشبع (الروابط الثنائية)", "طول السلسلة فقط", "نسبة الماء", "الحموضة الحرة"),
                    checkCorrectIndex = 0,
                    checkExplanation = "اليود I₂ ينضم إلى الروابط المضاعفة C=C، لذلك I_i يتناسب مع درجة عدم التشبع."
                ),
                MathLessonStep(
                    id = "tp_l5", title = "البوليمرات (البلمرة بالضم والتكاثف) وحساب درجة البلمرة",
                    body = "• البلمرة بالضم (Polyaddition): تحدث على مركبات غير مشبعة (روابط ثنائية) دون فقدان جزيئات صغيرة (مثل الإيثيلين ← PVC/PE).\n• البلمرة بالتكاثف (Polycondensation): تحدث بين جزيئين بوظيفتين مع طرح جزيء صغير كالماء H₂O أو HCl (مثل النايلون والبولي إستر).\n• درجة البلمرة المتوسطة: n = M_polymère / M_monomère.",
                    formula = "n = M_بـولـيمر / M_مـونـومـر  |  %عنصر = (كتلته في المونومر / M_مونومر) × 100%",
                    quickExample = "بولي إيثيلين M_p = 280,000 g/mol و M_m(C₂H₄) = 28 g/mol ⇒ n = 10,000.",
                    funnyTip = "النسبة المئوية للكلور أو الكربون ثابتة في المونومر وفي البوليمر تماماً!",
                    commonTrap = "الخلط بين البوليمر ذي النسبة المئوية المعلومة ومحاولة حساب M_p بدل M_m!",
                    checkQuestion = "أي نوع من البلمرة يُنتج جزيئات صغيرة مرافقة مثل H₂O؟",
                    checkOptions = listOf("البلمرة بالتكاثف (Polycondensation)", "البلمرة بالضم", "التصبن", "الاحتراق"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في التكاثف تتحد المونومرات ثنائية الوظيفة مع حذف جزيء بسيط كالماء."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "tp_e1", unitId = uid, title = "تحديد نوع التفاعل من ΔH°",
                    difficulty = ExerciseDifficulty.EASY, tag = "طرائق • سريع",
                    streams = techOnly,
                    statement = "احسب إشارة التفاعل إذا كان ΣΔH°(نواتج) = −500 kJ و ΣΔH°(متفاعلات) = −200 kJ.",
                    formulaDisplay = "ΔH° = نواتج − متفاعلات",
                    subQuestions = listOf("احسب ΔH° واستنتج طبيعة التفاعل."),
                    hints = listOf("−500 − (−200)."),
                    solutionSteps = listOf(
                        "ΔH° = −500 + 200 = −300 kJ < 0.",
                        "التفاعل ناشر للحرارة."
                    ),
                    finalAnswer = "ΔH° = −300 kJ (ناشر)."
                ),
                MathExercise(
                    id = "tp_e2", unitId = uid, title = "حساب أنثالبي غيبس وتحديد التلقائية",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "غيبس • باك",
                    streams = techOnly,
                    statement = "تفاعل له ΔH° = −92 kJ و ΔS° = −200 J/K عند درجة حرارة 27°C.",
                    formulaDisplay = "ΔG° = ΔH° − T·ΔS° (وحّد الوحدات!)",
                    subQuestions = listOf("حوّل T و ΔS° ثم احسب ΔG°.", "هل التفاعل تلقائي عند 27°C؟"),
                    hints = listOf("T = 27 + 273 = 300 K ، ΔS° = −0.2 kJ/K."),
                    solutionSteps = listOf(
                        "ΔG° = −92 − 300×(−0.2) = −92 + 60 = −32 kJ.",
                        "بما أن ΔG° < 0 ⇒ التفاعل تلقائي عند 27°C."
                    ),
                    finalAnswer = "ΔG° = −32 kJ (تلقائي)."
                ),
                MathExercise(
                    id = "tp_e3", unitId = uid, title = "حساب الكتلة المولية لغليسيريد ثلاثي من مؤشر التصبن",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "ليبيدات • باك",
                    streams = techOnly,
                    statement = "مادة دسمة (غليسيريد ثلاثي) مؤشر تصبنها I_s = 190 mg/g. علماً أن M(KOH) = 56 g/mol.",
                    formulaDisplay = "M_TG = (3 × 56 × 1000) / I_s",
                    subQuestions = listOf("احسب الكتلة المولية M_TG."),
                    hints = listOf("3×56×1000 = 168,000."),
                    solutionSteps = listOf("M_TG = 168,000 / 190 ≈ 884.2 g/mol."),
                    finalAnswer = "M_TG ≈ 884.2 g/mol."
                ),
                MathExercise(
                    id = "tp_e4", unitId = uid, title = "حساب درجة البلمرة المتوسطة n",
                    difficulty = ExerciseDifficulty.EASY, tag = "بوليمرات • باك",
                    streams = techOnly,
                    statement = "بوليمر PVC كتلته المولية المتوسطة 62,500 g/mol، وصيغة مونومره CH₂=CHCl (M = 62.5 g/mol).",
                    formulaDisplay = "n = M_polymère / M_monomère",
                    subQuestions = listOf("احسب درجة البلمرة n."),
                    hints = listOf("اقسم الكتلتين مباشرة."),
                    solutionSteps = listOf("n = 62,500 / 62.5 = 1000."),
                    finalAnswer = "n = 1000."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "tp_q1", unitId = uid, question = "العلاقة بين الإنتروبيا S والعشوائية هي أنه كلما زادت العشوائية (تحول سائل ← غاز):", options = listOf("تزداد الإنتروبيا (ΔS > 0)", "تنقص الإنتروبيا", "تساوي صفراً", "تتحول إلى كتلة"), correctIndex = 0, explanation = "الغاز أكثر اضطراباً وعشوائية من السائل والصلب."),
                MathQuizQuestion(id = "tp_q2", unitId = uid, question = "عند حساب ΔH° من طاقات الروابط D نستخدم القاعدة:", options = listOf("روابط المتفاعلات − روابط النواتج", "روابط النواتج − روابط المتفاعلات", "مجموع الكل", "الضرب فقط"), correctIndex = 0, explanation = "التكسير ماص (+) والتشكيل ناشر (−)، لذا المتفاعلات − النواتج."),
                MathQuizQuestion(id = "tp_q3", unitId = uid, question = "إذا كان ΔH < 0 و ΔS > 0 فإن التفاعل يكون:", options = listOf("تلقائياً في جميع درجات الحرارة", "غير تلقائي أبداً", "تلقائياً فقط في الحرارة العالية", "متزناً فقط"), correctIndex = 0, explanation = "ΔG = (−) − T(+) < 0 دائماً."),
                MathQuizQuestion(id = "tp_q4", unitId = uid, question = "الكاشف الذي يميّز الألدهيد عن الكيتون ويعطي راسباً أحمر آجورياً هو:", options = listOf("محلول فهلنج", "الـ DNPH", "اليود", "الماء المقطر"), correctIndex = 0, explanation = "الـ DNPH يكشف عنهما معاً، بينما محلول فهلنج وتولنز للألدهيد فقط."),
                MathQuizQuestion(id = "tp_q5", unitId = uid, question = "كم مولاً من KOH يلزم لتصبن مول واحد من غليسيريد ثلاثي؟", options = listOf("3 مول", "1 مول", "2 مول", "6 مول"), correctIndex = 0, explanation = "الغليسيريد الثلاثي يحوي 3 وظائف إستر فكل وظيفة تحتاج مولاً من KOH."),
                MathQuizQuestion(id = "tp_q6", unitId = uid, question = "في قاعدة ماركوفنيكوف، عند ضم HCl على البروبين يرتبط الهيدروجين H بالكربون:", options = listOf("الأكثر هدرجة (CH₂)", "الأقل هدرجة (CH)", "الطرفي المشبع", "أي كربون عشوائياً"), correctIndex = 0, explanation = "الغني بالهيدروجين يزداد غنى."),
                MathQuizQuestion(id = "tp_q7", unitId = uid, question = "درجة الحرارة 100°C تعادل بالكلفن (K):", options = listOf("373 K", "173 K", "273 K", "100 K"), correctIndex = 0, explanation = "T(K) = θ(°C) + 273 = 373 K.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "tp_f1", unitId = uid, category = "حرارية", title = "قانون غيبس (التلقائية)", formula = "ΔG = ΔH − T·ΔS  (ΔG < 0 ⇒ تلقائي)", memoryTrick = "دائماً حوّل درجة الحرارة إلى الكلفن و ΔS إلى kJ!"),
                MathFormulaCard(id = "tp_f2", unitId = uid, category = "حرارية", title = "قانون هس vs الروابط", formula = "تكوين: نواتج − متفاعلات | روابط: متفاعلات − نواتج", memoryTrick = "اعكس الطرح عند استعمال طاقات الروابط!"),
                MathFormulaCard(id = "tp_f3", unitId = uid, category = "عضوية", title = "أكسدة الكحولات", formula = "أولي → ألدهيد → حمض | ثانوي → كيتون | ثالثي → لا يتأكسد", memoryTrick = "فهلنج يميز الألدهيد بالراسب الأحمر الآجوري!"),
                MathFormulaCard(id = "tp_f4", unitId = uid, category = "ليبيدات", title = "مؤشر التصبن واليود", formula = "I_s = (3×56×1000)/M_TG | n(C=C) = (I_i·M_TG)/(254×100)", memoryTrick = "KOH = 56 g/mol و I₂ = 254 g/mol!"),
                MathFormulaCard(id = "tp_f5", unitId = uid, category = "بوليمرات", title = "درجة البلمرة", formula = "n = M_polymère / M_monomère", memoryTrick = "نسبة العنصر ثابتة في المونومر والبوليمر!")
            )
        )
    }
}
