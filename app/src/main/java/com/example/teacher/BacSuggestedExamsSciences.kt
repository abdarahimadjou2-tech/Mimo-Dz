package com.example.teacher

/**
 * 8 Complete `/20` Suggested Algerian Baccalaureate Exam Papers (Scientific & Technical Streams):
 *  - 2 Full Physics Exams (`full_phy_1`, `full_phy_2`) — SCI, MATH, TECH (210 min)
 *  - 2 Full Natural Sciences Exams (`full_ns_1`, `full_ns_2`) — SCI, MATH (240 min)
 *  - 2 Full Gestion/Economics/Law Exams (`full_ge_1`, `full_ge_2`) — GEST (270 min)
 *  - 2 Full Technology Exams (`full_tech_1`, `full_tech_2`) — TECH (270 min)
 */
object BacSuggestedExamsSciences {

    val exams: List<BacFullSuggestedExam> = listOf(
        physicsExam1(),
        physicsExam2(),
        naturalSciExam1(),
        naturalSciExam2(),
        gestionEcoExam1(),
        gestionEcoExam2(),
        technologyExam1(),
        technologyExam2()
    )

    // ────────────────────────── PHYSICS (2 exams × 20 pts) ──────────────────────────

    private fun physicsExam1() = BacFullSuggestedExam(
        id = "full_phy_1",
        editionBadge = "الموضوع المقترح 01 • فيزياء • عقبة بن نافع",
        title = "أكسدة-إرجاع + ثنائي القطب RC + السقوط الشاقولي والأقمار",
        stream = BacStream.SCI,
        durationMinutes = 210,
        coefficient = 5,
        accentHex = 0xFF7C3AED,
        subject = BacSubject.PHYSICS,
        allStreams = BacStream.SCIENTIFIC_ONLY,
        goldenIdeas = listOf(
            "في الكيمياء: جدول التقدم يضمن لك 40% من علامة التمرين قبل أي حساب للسرعة.",
            "في RC وRL: دائماً تحقّق من التجانس البُعدي لثابت الزمن [τ] = [R]·[C] = T.",
            "في الميكانيك: عيّن الجملة + المرجع الغاليلي + القوى المطبقة قبل كتابة ΣF = m·a.",
            "سرعة القمر الصناعي في المدار الدائري مستقلة تماماً عن كتلته: v = √(G·M_T / r)."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "phy1_ex1",
                code = "التمرين الأول • 6 نقاط",
                title = "المتابعة الزمنية لتحوّل أكسدة-إرجاع (I⁻ مع H₂O₂)",
                totalPoints = 6f,
                streams = BacStream.SCIENTIFIC_ONLY,
                topicBadge = "كيمياء • أكسدة-إرجاع",
                accentHex = 0xFF7C3AED,
                difficultyLabel = "أساسي مضمون",
                intro = "نمزج حجماً V₁ = 100 mL من يود البوتاسيوم (C₁ = 0.2 mol/L) مع V₂ = 100 mL من الماء الأكسجيني (C₂ = 0.1 mol/L) بوجود H⁺ بوفرة.",
                parts = listOf(
                    BacExamPart(
                        label = "الدراسة الكيميائية والحركية",
                        questions = listOf(
                            BacExamQuestion("1", "اكتب المعادلتين النصفيتين ثم معادلة التفاعل المنمذج.", "H₂O₂/H₂O  |  I₂/I⁻", 1.5f, "الإرجاع: H₂O₂ + 2H⁺ + 2e⁻ = 2H₂O\nالأكسدة: 2I⁻ = I₂ + 2e⁻", "H₂O₂ + 2I⁻ + 2H⁺ → I₂ + 2H₂O"),
                            BacExamQuestion("2", "أنجز جدول التقدم وحدد المتفاعل المحد و x_max.", "V_T = 200 mL", 1.5f, "n₁ = 0.02 mol ، n₂ = 0.01 mol.\nمقارنة: n₁/2 = 0.01 و n₂/1 = 0.01 ⇒ المزيج ستوكيومتري.", "x_max = 0.01 mol = 10 mmol"),
                            BacExamQuestion("3", "عرّف السرعة الحجمية للتفاعل واكتب عبارتها بدلالة [I₂].", "", 1.5f, "السرعة الحجمية هي مشتقة التقدم بالنسبة للزمن مقسومة على الحجم الكلي V_T، وبما أن n(I₂) = x فإن [I₂] = x/V_T.", "v_vol(t) = d[I₂]/dt"),
                            BacExamQuestion("4", "عرّف زمن نصف التفاعل t₁/₂ وبيّن أثر رفع درجة الحرارة عليه.", "", 1.5f, "هو الزمن اللازم لبلوغ التقدم نصف قيمته النهائية x(t₁/₂) = x_f/2. رفع الحرارة عامل حركي يسرّع التصادمات الفعالة فينقص t₁/₂ دون تغيير x_max.", "")
                        )
                    )
                ),
                gradingTip = "لا تنس كتابة الوحدات في النتائج النهائية (mol، mol·L⁻¹·min⁻¹) لأن كل وحدة منسية تُكلف 0.25 نقطة."
            ),
            BacOfficialExamPaper(
                id = "phy1_ex2",
                code = "التمرين الثاني • 7 نقاط",
                title = "دراسة شحن مكثفة عبر ثنائي القطب RC",
                totalPoints = 7f,
                streams = BacStream.SCIENTIFIC_ONLY,
                topicBadge = "كهرباء • RC",
                accentHex = 0xFF5B21B6,
                difficultyLabel = "مستوى بكالوريا",
                intro = "نحقق دارة على التسلسل تضم مولداً مثالياً للتوتر E = 12 V، ناقلاً أومياً R = 2 kΩ، ومكثفة سعتها C فارغة عند t = 0.",
                parts = listOf(
                    BacExamPart(
                        label = "المعادلة التفاضلية والطاقة",
                        questions = listOf(
                            BacExamQuestion("1", "بتطبيق قانون جمع التوترات جد المعادلة التفاضلية بدلالة u_C(t).", "u_R + u_C = E", 2f, "نعوض u_R = R·i = R·C·du_C/dt في قانون جمع التوترات.", "R·C·du_C/dt + u_C = E"),
                            BacExamQuestion("2", "تحقق أن u_C(t) = E(1 − e^(−t/τ)) حل للمعادلة وحدد عبارة τ.", "", 1.5f, "نشتق: du_C/dt = (E/τ)·e^(−t/τ)، ثم نعوض فتُختزل المقادير من أجل τ = R·C.", "τ = R·C"),
                            BacExamQuestion("3", "احسب سعة المكثفة C علماً أن τ = 0.2 s، واستنتج المدة اللازمة للشحن الكلي.", "", 1.5f, "C = τ/R = 0.2 / 2000 = 100 μF. يُعدّ الشحن تاماً عند t ≈ 5τ.", "C = 100 μF  |  t_f ≈ 1.0 s"),
                            BacExamQuestion("4", "احسب الطاقة الكهربائية العظمى المخزنة في المكثفة عند النظام الدائم.", "E_C = (1/2)·C·u_C²", 2f, "في النظام الدائم u_C = E = 12 V ⇒ E_C(max) = 0.5 × 10⁻⁴ × 144.", "E_C(max) = 7.2 mJ")
                        )
                    )
                ),
                gradingTip = "المماس للمنحنى u_C(t) عند t = 0 يقطع المستقيم المقارب u_C = E عند الفاصلة t = τ."
            ),
            BacOfficialExamPaper(
                id = "phy1_ex3",
                code = "التمرين الثالث • 7 نقاط",
                title = "حركة قمر صناعي حول الأرض وقوانين كيبلر",
                totalPoints = 7f,
                streams = BacStream.SCIENTIFIC_ONLY,
                topicBadge = "ميكانيك • أقمار",
                accentHex = 0xFF6D28D9,
                difficultyLabel = "كلاسيكي ذهبي",
                intro = "يدور قمر صناعي كتلته m في مدار دائري على ارتفاع h عن سطح الأرض نصف قطرها R_T وكتلتها M_T.",
                parts = listOf(
                    BacExamPart(
                        label = "القوة المركزية والقانون الثالث لكيبلر",
                        questions = listOf(
                            BacExamQuestion("1", "عرّف المرجع الجيومركزي واذكر شرط اعتباره غاليلياً.", "", 1.5f, "مبدؤه مركز الأرض ومحاوره متجهة نحو 3 نجوم ثابتة؛ يُعدّ غاليلياً عندما تكون مدة الدراسة قصيرة جداً مقارنة بدور الأرض حول الشمس (سنة).", ""),
                            BacExamQuestion("2", "بتطبيق القانون الثاني لنيوتن بيّن أن الحركة دائرية منتظمة وجد عبارة السرعة v.", "r = R_T + h", 2.5f, "القوة الوحيدة هي قوة الجذب العام نحو المركز: a_t = 0 (منتظمة) و a_n = v²/r = G·M_T/r².", "v = √(G·M_T / (R_T + h))"),
                            BacExamQuestion("3", "برهن عبارة الدور المداري T وأثبت القانون الثالث لكيبلر.", "T = 2π·r / v", 2f, "نعوض عبارة v في T ثم نربّع الطرفين فنحصل على نسبة ثابتة مستقلة عن القمر.", "T² / r³ = 4π² / (G·M_T) = ثابت"),
                            BacExamQuestion("4", "اذكر شروط اعتبار قمر صناعي جيو-مستقراً (ساكناً بالنسبة للأرض).", "", 1f, "يدور في مستوى خط الاستواء، في نفس جهة دوران الأرض حول محورها، وبدور مداري T ≈ 24 h.", "")
                        )
                    )
                ),
                gradingTip = "لا تختصر معادلة الإسقاط على المحور الناظمي قبل كتابة F = G·M_T·m / r² و a_n = v²/r."
            )
        )
    )

    private fun physicsExam2() = BacFullSuggestedExam(
        id = "full_phy_2",
        editionBadge = "الموضوع المقترح 02 • فيزياء • عقبة بن نافع",
        title = "الأحماض والأسس + التحولات النووية + ثنائي القطب RL",
        stream = BacStream.MATH,
        durationMinutes = 270,
        coefficient = 6,
        accentHex = 0xFF5B21B6,
        subject = BacSubject.PHYSICS,
        allStreams = BacStream.SCIENTIFIC_ONLY,
        goldenIdeas = listOf(
            "في الأحماض والأسس: إذا كان τ_f < 1 فالحمض ضعيف وتفاعل انحلاله غير تام.",
            "عند نصف التكافؤ (V_b = V_bE / 2) تكون pH = pKa مباشرة!",
            "في النووي: قانون سودي يفرض حفظ العدد A وحفظ الشحنة Z قبل أي حساب للطاقة.",
            "الطاقة المحررة ΔE في التفاعل النووي تحسب من النقص الكتلي × 931.5 MeV/u."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "phy2_ex1",
                code = "التمرين الأول • 7 نقاط",
                title = "معايرة حمض ضعيف (الإيثانويك) بأساس قوي",
                totalPoints = 7f,
                streams = BacStream.SCIENTIFIC_ONLY,
                topicBadge = "أحماض وأسس",
                accentHex = 0xFF7C3AED,
                difficultyLabel = "مستوى بكالوريا",
                intro = "نعاير حجماً V_a = 20 mL من حمض الإيثانويك CH₃COOH تركيزه C_a بمحلول هيدروكسيد الصوديوم تركيزه C_b = 0.1 mol/L. نقطة التكافؤ: V_bE = 15 mL.",
                parts = listOf(
                    BacExamPart(
                        label = "المعايرة وثابت الحموضة Ka",
                        questions = listOf(
                            BacExamQuestion("1", "اكتب معادلة تفاعل المعايرة واستنتج التركيز C_a.", "C_a·V_a = C_b·V_bE", 2f, "CH₃COOH + OH⁻ → CH₃COO⁻ + H₂O.\nC_a = (0.1 × 15) / 20.", "C_a = 0.075 mol/L"),
                            BacExamQuestion("2", "احسب نسبة التقدم النهائي τ_f لمحلول الحمض علماً أن pH = 2.95.", "τ_f = [H₃O⁺]_f / C_a", 2f, "[H₃O⁺]_f = 10^(−2.95) ≈ 1.12×10⁻³ mol/L.\nτ_f = 1.12×10⁻³ / 0.075 ≈ 0.015 < 1 (حمض ضعيف).", "τ_f ≈ 1.5%"),
                            BacExamQuestion("3", "عرّف نقطة نصف التكافؤ واستنتج قيمة pKa للثنائية.", "", 1.5f, "عند إضافة V_b = V_bE/2 = 7.5 mL يتساوى التركيزان [A⁻] = [AH] وبالتالي pH = pKa ≈ 4.8.", "pKa = pH(V_bE/2) = 4.8"),
                            BacExamQuestion("4", "حدد الصفة الغالبة إذا كان pH المحلول يساوي 6.0.", "", 1.5f, "بما أن pH (6.0) > pKa (4.8) فإن الصفة الأساسية CH₃COO⁻ هي الغالبة.", "")
                        )
                    )
                ),
                gradingTip = "استعمل علاقة هندرسون: pH = pKa + log([A⁻]/[AH]) لتبرير الصفة الغالبة بشكل رياضي قاطع."
            ),
            BacOfficialExamPaper(
                id = "phy2_ex2",
                code = "التمرين الثاني • 6 نقاط",
                title = "النشاط الإشعاعي وقانون التناقص + الطاقة النووية",
                totalPoints = 6f,
                streams = BacStream.SCIENTIFIC_ONLY,
                topicBadge = "تحولات نووية",
                accentHex = 0xFF6D28D9,
                difficultyLabel = "نقاط مضمونة",
                intro = "نواة مشعة تتفكك وفق النمط β⁻ بثابت زمني τ = 1/λ ونصف عمر t₁/₂.",
                parts = listOf(
                    BacExamPart(
                        label = "سودي والتأريخ والطاقة",
                        questions = listOf(
                            BacExamQuestion("1", "اكتب معادلة تفكك الكربون 14 (⁶C¹⁴ → ⁷N¹⁴ + e⁻) وحدد القانون المستعمل.", "", 1.5f, "قوانين الانحفاظ لسودي: حفظ A (14 = 14 + 0) وحفظ Z (6 = 7 − 1). الجسيم المنبعث إلكترون.", "₁₄⁶C → ¹⁴₇N + ⁰₋₁e"),
                            BacExamQuestion("2", "أثبت العلاقة بين نصف العمر t₁/₂ وثابت التفكك λ.", "N(t) = N₀·e^(−λt)", 1.5f, "عند t = t₁/₂ لدينا N = N₀/2 ⇒ e^(−λ·t₁/₂) = 1/2 ⇒ ln(2) = λ·t₁/₂.", "t₁/₂ = ln(2) / λ"),
                            BacExamQuestion("3", "احسب عمر عينة أثرية بقي فيها 25% من نشاطها الابتدائي (t₁/₂ = 5730 سنة).", "", 1.5f, "A(t)/A₀ = 1/4 = (1/2)² ⇒ t = 2 × t₁/₂ = 11460 سنة.", "t = 11 460 سنة"),
                            BacExamQuestion("4", "اذكر الفرق بين الانشطار النووي والاندماج النووي مع مثال لكل منهما.", "", 1.5f, "الانشطار: تكسير نواة ثقيلة (مثل U-235) بنترون إلى نواتين أخف. الاندماج: اتحاد نواتين خفيفتين (D + T → He) لتكوين نواة أثقل.", "")
                        )
                    )
                ),
                gradingTip = "في تمارين التأريخ، تذكّر أن A(t) = λ·N(t) لذا النسبة A(t)/A₀ = N(t)/N₀."
            ),
            BacOfficialExamPaper(
                id = "phy2_ex3",
                code = "التمرين الثالث • 7 نقاط",
                title = "تطبيقات ثنائي القطب RL والوشيعة الحقيقية",
                totalPoints = 7f,
                streams = BacStream.SCIENTIFIC_ONLY,
                topicBadge = "كهرباء • RL",
                accentHex = 0xFF4C1D95,
                difficultyLabel = "تحدي متفوقين",
                intro = "تتكون دارة من مولد E = 10 V، ناقل أومي R = 90 Ω، ووشيعة (L, r = 10 Ω). نغلق القاطعة عند t = 0.",
                parts = listOf(
                    BacExamPart(
                        label = "ظهور التيار والطاقة المغناطيسية",
                        questions = listOf(
                            BacExamQuestion("1", "اكتب المعادلة التفاضلية بدلالة شدة التيار i(t).", "R_T = R + r", 2f, "بتطبيق قانون جمع التوترات: u_b + u_R = E ⇒ L·di/dt + (R + r)·i = E.", "di/dt + ((R+r)/L)·i = E/L"),
                            BacExamQuestion("2", "احسب شدة التيار الأعظمي I₀ في النظام الدائم.", "", 1.5f, "عند النظام الدائم di/dt = 0 ⇒ I₀ = E / (R + r) = 10 / 100.", "I₀ = 0.1 A"),
                            BacExamQuestion("3", "أوجد الذاتية L علماً أن ثابت الزمن τ = 10 ms.", "τ = L / (R + r)", 1.5f, "L = τ × (R + r) = 0.01 × 100 = 1 H.", "L = 1.0 H"),
                            BacExamQuestion("4", "احسب الطاقة المغناطيسية العظمى المخزنة في الوشيعة.", "E_L = (1/2)·L·I₀²", 2f, "E_L(max) = 0.5 × 1.0 × (0.1)² = 0.005 J = 5 mJ.", "E_L(max) = 5 mJ")
                        )
                    )
                ),
                gradingTip = "انتبه لمقاومة الوشيعة الداخلية r: دائماً استعمل المقاومة الكلية R_T = R + r في I₀ و τ."
            )
        )
    )

    // ────────────────────────── NATURAL SCIENCES (2 exams × 20 pts) ──────────────────────────

    private fun naturalSciExam1() = BacFullSuggestedExam(
        id = "full_ns_1",
        editionBadge = "الموضوع المقترح 01 • علوم طبيعية • عقبة بن نافع",
        title = "تركيب البروتين + النشاط الإنزيمي + المناعة الخلوية والخلطية",
        stream = BacStream.SCI,
        durationMinutes = 240,
        coefficient = 6,
        accentHex = 0xFF059669,
        subject = BacSubject.NATURAL_SCI,
        allStreams = setOf(BacStream.SCI, BacStream.MATH),
        goldenIdeas = listOf(
            "في التحليل: قسّم الإجابة إلى 3 خطوات صارمة (التعريف بالوثيقة ← الملاحظة الدقيقة ← الاستنتاج).",
            "في النص العلمي: مقدمة + إشكالية ← عرض علمي مترابط بمصطلحات دقيقة ← خاتمة.",
            "لا تخلط بين الطفرة في الـ ADN (تغيّر ثلاثية) وأثرها المباشر على بنية البروتين ووظيفته.",
            "في المناعة: LT4 هي المايسترو؛ تفرز IL-2 لتحفيز كلّ من LB (خلطية) وLT8 (خلوية)."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ns1_ex1",
                code = "التمرين الأول • 5 نقاط",
                title = "استرجاع المعارف: آليات تركيب البروتين (نص علمي)",
                totalPoints = 5f,
                streams = setOf(BacStream.SCI, BacStream.MATH),
                topicBadge = "تركيب البروتين",
                accentHex = 0xFF059669,
                difficultyLabel = "أساسي مضمون",
                intro = "يؤدي تركيب البروتين دوراً أساسياً في حياة الخلية، انطلاقاً من المعلومة الوراثية المحمولة في النواة.",
                parts = listOf(
                    BacExamPart(
                        label = "البيانات والنص العلمي",
                        questions = listOf(
                            BacExamQuestion("1", "سمّ مرحلتي تركيب البروتين وحدد مقر حدوث كل مرحلة والعضية الأساسية.", "", 2f, "• الاستنساخ: في النواة، بتدخل إنزيم ARN بوليميراز لإنتاج ARNm.\n• الترجمة: في الهيولى، بتدخل الريبوزوم وARNt لإنتاج متعدد ببتيد.", ""),
                            BacExamQuestion("2", "اكتب نصاً علمياً موجزاً تشرح فيه كيف تنتقل المعلومة الوراثية من المورثة إلى بروتين وظيفي.", "", 3f, "مقدمة وإشكالية (0.5ن) + استنساخ ARNm وخروجه عبر الثقوب النووية (1ن) + تنشيط الأحماض الأمينية والترجمة (بداية، استطالة، نهاية عند رامزة التوقف) واكتساب البنية الفراغية (1ن) + خاتمة (0.5ن).", "")
                        )
                    )
                ),
                gradingTip = "في النص العلمي تُخصم نقاط إن نسيت كتابة الإشكالية أو الخاتمة أو ذكرت مصطلحات عامية."
            ),
            BacOfficialExamPaper(
                id = "ns1_ex2",
                code = "التمرين الثاني • 7 نقاط",
                title = "النشاط الإنزيمي وأثر درجة الحرارة والـ pH والتثبيط",
                totalPoints = 7f,
                streams = setOf(BacStream.SCI, BacStream.MATH),
                topicBadge = "الإنزيمات",
                accentHex = 0xFF047857,
                difficultyLabel = "استدلال علمي",
                intro = "يدرس هذا التمرين تأثير مثبّط دوائي يشبه الركيزة على سرعة التفاعل المحفّز بإنزيم نوعي.",
                parts = listOf(
                    BacExamPart(
                        label = "التحليل والتفسير",
                        questions = listOf(
                            BacExamQuestion("1", "عرّف الموقع الفعال للإنزيم واذكر خصائصه الأساسية.", "", 2f, "تجويف صغير مكون من أحماض أمينية محددة عدداً ونوعاً وترتيباً؛ يضم موقع تثبيت وموقع تحفيز ويحقق تكاملاً بنيوياً مع الركيزة.", ""),
                            BacExamQuestion("2", "فسّر انخفاض السرعة عند إضافة مادة تشبه الركيزة، وكيف نسترجع النشاط؟", "", 2.5f, "التثبيط تنافسي: ينافس المثبط الركيزة على الموقع الفعال. نرفع تركيز الركيزة [S] فترجح كفة ارتباطها ويعود النشاط لقيمته العظمى.", ""),
                            BacExamQuestion("3", "قارن بين أثر درجة الحرارة المرتفعة جداً (80°C) والمنخفضة (4°C) على الإنزيم.", "", 2.5f, "• عند 80°C: تخريب غير عكوس للبنية الفراغية وكسر الروابط (لا يعود النشاط بالتبريد).\n• عند 4°C: تثبيط عكوس بسبب قلة الحركة الجزيئية (يعود النشاط عند التسخين للدرجة المثلى).", "")
                        )
                    )
                ),
                gradingTip = "استخدم عبارة «التكامل البنيوي المحفَّز» و«تشكّل المعقد ES» في كل تفسير إنزيمي."
            ),
            BacOfficialExamPaper(
                id = "ns1_ex3",
                code = "التمرين الثالث • 8 نقاط",
                title = "المسعى العلمي: التعاون الخلوي في الاستجابة المناعية",
                totalPoints = 8f,
                streams = setOf(BacStream.SCI, BacStream.MATH),
                topicBadge = "مناعة",
                accentHex = 0xFF10B981,
                difficultyLabel = "مسعى علمي",
                intro = "نُحلل تجربة زراعة خلايا لمفاوية (LB وLT4 وLT8) مع بلعميات كبيرة (CPA) بوجود مستضد فيروسي.",
                parts = listOf(
                    BacExamPart(
                        label = "الفرضيات والآلية التكاملية",
                        questions = listOf(
                            BacExamQuestion("1", "اقترح فرضيتين تفسّران عدم تشكّل الأجسام المضادة عند غياب الخلايا LT4.", "", 2f, "الفرضية 1: الخلايا LT4 تفرز مادة كيميائية (IL-2) ضرورية لتحفيز وتكاثر LB.\nالفرضية 2: يتم تماس مباشر بين LT4 وLB ينشّط التمايز إلى بلازموسيت.", ""),
                            BacExamQuestion("2", "بيّن دور كل من CPA وLT4 وIL-2 في انطلاق الاستجابتين الخلطية والخلوية.", "", 3f, "البلعمية CPA تعرض محدد المستضد على CMH II وتفرز IL-1 لتنشيط LT4، فتتحول إلى LTh مفرزة لـ IL-2 الذي يحفز تكاثر وتمايز LB (بلازموسيت/أجسام مضادة) وLT8 (LTC تقتل الخلايا المصابة).", ""),
                            BacExamQuestion("3", "وضّح سبب انهيار المناعة النوعية عند المصابين بفيروس VIH.", "", 3f, "يستهدف فيروس VIH الخلايا LT4 (يحمل بروتين gp120 متكامل مع CD4) ويدمرها، فتغيب إشارة IL-2 وتتعطل كلّ من الاستجابة الخلطية والخلوية وتظهر الأمراض الانتهازية.", "")
                        )
                    )
                ),
                gradingTip = "لا تقل أبداً «تأكل الجسم المضاد المستضد»؛ الصواب: «تبطل مفعوله وتشكّل معقداً مناعياً يُبلعم»."
            )
        )
    )

    private fun naturalSciExam2() = BacFullSuggestedExam(
        id = "full_ns_2",
        editionBadge = "الموضوع المقترح 02 • علوم طبيعية • عقبة بن نافع",
        title = "النقل المشبكي والسموم + التركيب الضوئي والتنفس",
        stream = BacStream.SCI,
        durationMinutes = 240,
        coefficient = 6,
        accentHex = 0xFF047857,
        subject = BacSubject.NATURAL_SCI,
        allStreams = setOf(BacStream.SCI, BacStream.MATH),
        goldenIdeas = listOf(
            "المشبك المنبه يعتمد على دخول Na⁺ (توليد PPSE) والمثبط على دخول Cl⁻ (توليد PPSI).",
            "المخدر أو السم قد يوقف: القنوات المبوبة فولتياً، أو تحرير الوسيط، أو تفكيكه في الشق المشبكي.",
            "التركيب الضوئي: كيموضوئية (التيلاكوئيد، O₂، ATP+NADPH) ثم كيموحيوية (الستروما، حلقة كالفن).",
            "في مخطط التركيب: ارسم الأسهم بوضوح واكتب المقر + المدخلات + المخرجات لكل مرحلة."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ns2_ex1",
                code = "التمرين الأول • 6 نقاط",
                title = "آلية الإدماج العصبي وتأثير المبلغات",
                totalPoints = 6f,
                streams = setOf(BacStream.SCI, BacStream.MATH),
                topicBadge = "اتصال عصبي",
                accentHex = 0xFF059669,
                difficultyLabel = "أساسي مضمون",
                intro = "يتلقى العصبون المحرك عدة رسائل عصبية منبهة ومثبطة في آن واحد على مستوى جسمه الخلوي.",
                parts = listOf(
                    BacExamPart(
                        label = "التمييز بين PPSE وPPSI والإدماج",
                        questions = listOf(
                            BacExamQuestion("1", "قارن بين المشبك المنبه والمثبط من حيث الأيونات المتدخلة والتسجيل الكهربائي.", "", 3f, "• المنبه (الأستيل كولين): دخول Na⁺ ← زوال استقطاب (PPSE).\n• المثبط (GABA): دخول Cl⁻ ← فرط استقطاب (PPSI).", ""),
                            BacExamQuestion("2", "اشرح الإدماج الفضائي والزماني ومتى ينتشر كمون العمل.", "", 3f, "تجمع الإشارات في الجسم الخلوي (القطعة الابتدائية SI)؛ فإذا بلغت المحصلة العتبة (−55 mV) ينطلق كمون عمل عبر المحور الأسطواني.", "")
                        )
                    )
                ),
                gradingTip = "اكتب دائماً «زوال استقطاب» أو «فرط استقطاب» وسمِّ الشاردة المسؤولة (Na⁺ أو Cl⁻)."
            ),
            BacOfficialExamPaper(
                id = "ns2_ex2",
                code = "التمرين الثاني • 7 نقاط",
                title = "تأثير مبيد أو سم عصبي على المشبك الكولينيرجي",
                totalPoints = 7f,
                streams = setOf(BacStream.SCI, BacStream.MATH),
                topicBadge = "سموم ومشابك",
                accentHex = 0xFF047857,
                difficultyLabel = "استدلال علمي",
                intro = "مادة دوائية تُدعى (A) تمنع تفكك الأستيل كولين في الشق المشبكي بينما مادة (B) تمنع تثبته على المستقبلات.",
                parts = listOf(
                    BacExamPart(
                        label = "تفسير الآثار الفيزيولوجية",
                        questions = listOf(
                            BacExamQuestion("1", "اشرح ماذا يحدث للعضلة عند حقن المادة (A).", "", 3.5f, "بقاء الأستيل كولين في الشق المشبكي يؤدي إلى استمرار انفتاح قنوات Na⁺ الكيميائية، فتنقل تواترات متلاحقة وتصاب العضلة بشلل تشنجي (انقباض دائم).", ""),
                            BacExamQuestion("2", "اشرح ماذا يحدث عند حقن المادة (B) (مثل الكورار).", "", 3.5f, "منافسة الأستيل كولين على المستقبل الغشائي تمنع فتح قنوات Na⁺ فلا يتشكل PPSE ولا ينتشر كمون عمل، فتصاب العضلة بشلل ارتخائي.", "")
                        )
                    )
                ),
                gradingTip = "فرّق بدقة بين الشلل التشنجي (زيادة تنبيه) والشلل الارتخائي (غياب التنبيه)."
            ),
            BacOfficialExamPaper(
                id = "ns2_ex3",
                code = "التمرين الثالث • 7 نقاط",
                title = "المرحلة الكيموضوئية والكيموحيوية للتركيب الضوئي",
                totalPoints = 7f,
                streams = setOf(BacStream.SCI, BacStream.MATH),
                topicBadge = "طاقة • تركيب ضوئي",
                accentHex = 0xFF10B981,
                difficultyLabel = "شامل ومقترح",
                intro = "ينقسم التركيب الضوئي إلى مرحلتين متكاملتين داخل الصانعة الخضراء.",
                parts = listOf(
                    BacExamPart(
                        label = "التكامل بين المرحلتين",
                        questions = listOf(
                            BacExamQuestion("1", "لخّص نواتج المرحلة الكيموضوئية ومقرها.", "", 3f, "المقر: أغشية التيلاكوئيد. يتم التحلل الضوئي للماء وطرح O₂ وتوليد ATP و NADPH,H⁺ بفضل تدرج البروتونات H⁺ عبر الكرية المذنبة.", ""),
                            BacExamQuestion("2", "بيّن كيف تعتمد حلقة كالفن (الكيموحيوية) على نواتج المرحلة الأولى.", "", 4f, "المقر: الستروما (الحشوة). يتم تثبيت CO₂ على RuBP بفضل إنزيم RuBisCO ثم إرجاعه وتركيب السكريات باستعمال الطاقة ATP والمرجع NADPH,H⁺.", "")
                        )
                    )
                ),
                gradingTip = "تذكّر أن ATP وNADPH,H⁺ يُستعملان في الستروما فيُرجعان ADP+Pi وNADP⁺ للتيلاكوئيد."
            )
        )
    )

    // ────────────────────────── GESTION / ECO / LAW (2 exams × 20 pts) ──────────────────────────

    private fun gestionEcoExam1() = BacFullSuggestedExam(
        id = "full_ge_1",
        editionBadge = "الموضوع المقترح 01 • تسيير واقتصاد • عقبة بن نافع",
        title = "الاهتلاكات وتدنية القيم + التمويل + الاقتصاد والقانون",
        stream = BacStream.GEST,
        durationMinutes = 270,
        coefficient = 6,
        accentHex = 0xFF0891B2,
        subject = BacSubject.GESTION_ECO,
        allStreams = setOf(BacStream.GEST),
        goldenIdeas = listOf(
            "في المحاسبة: القسط السنوي الخطي A = V_o / n = V_o × t%؛ ولا تنس التناسب الزمني بالأشهر!",
            "إذا ظهر خسارة قيمة PV: يتم تعديل القسط الجديد ليصبح A_new = VNC_بعد_الخسارة / السنوات المتبقية.",
            "احرص على ذكر أرقام الحسابات SCF (مثل 681، 2815، 2915) في القيود المحاسبية.",
            "في الاقتصاد والقانون: التعريف المختصر + التعداد المنظم يضمن لك العلامة الكاملة."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ge1_ex1",
                code = "الجزء الأول • 12 نقطة",
                title = "محاسبة: أعمال نهاية السنة (الاهتلاك الخطي وخسارة القيمة)",
                totalPoints = 12f,
                streams = setOf(BacStream.GEST),
                topicBadge = "محاسبة • SCF",
                accentHex = 0xFF0891B2,
                difficultyLabel = "أساسي مضمون",
                intro = "اقتنت مؤسسة آلة صناعية (215) بتاريخ 01/01/2023 بقيمة V_o = 1 000 000 دج لمدة منفعة n = 5 سنوات (اهتلاك خطي).",
                parts = listOf(
                    BacExamPart(
                        label = "جدول الاهتلاك والقيود",
                        questions = listOf(
                            BacExamQuestion("1", "احسب معدل الاهتلاك الخطي t والقسط السنوي A.", "t = 100 / n", 3f, "t = 100 / 5 = 20%.\nA = 1 000 000 × 0.20 = 200 000 دج.", "A = 200 000 دج"),
                            BacExamQuestion("2", "احسب ΣA و VNC بتاريخ 31/12/2024 (بعد سنتين).", "", 3f, "ΣA(2024) = 200 000 × 2 = 400 000 دج.\nVNC = 1 000 000 − 400 000 = 600 000 دج.", "VNC = 600 000 دج"),
                            BacExamQuestion("3", "إذا قدّر سعر البيع الصافي PVN بتاريخ 31/12/2024 بمبلغ 510 000 دج، اختبر خسارة القيمة.", "PV = VNC − PVN", 3f, "PV = 600 000 − 510 000 = 90 000 دج (توجد خسارة قيمة).", "PV = 90 000 دج"),
                            BacExamQuestion("4", "سجّل قيدي الاهتلاك وخسارة القيمة بتاريخ 31/12/2024.", "", 3f, "• الاهتلاك: من حـ/681 إلى حـ/2815 بمبلغ 200 000 دج.\n• خسارة القيمة: من حـ/681 إلى حـ/2915 بمبلغ 90 000 دج.", "")
                        )
                    )
                ),
                gradingTip = "اكتب دائماً تاريخ القيد واسم الحساب إلى جانب رقمه لضمان النقطة الكاملة."
            ),
            BacOfficialExamPaper(
                id = "ge1_ex2",
                code = "الجزء الثاني • 8 نقاط",
                title = "الاقتصاد والمناجمنت + القانون",
                totalPoints = 8f,
                streams = setOf(BacStream.GEST),
                topicBadge = "اقتصاد وقانون",
                accentHex = 0xFF0E7490,
                difficultyLabel = "نقاط مضمونة",
                intro = "أسئلة تطبيقية قصيرة من منهاج التسيير والاقتصاد.",
                parts = listOf(
                    BacExamPart(
                        label = "مفاهيم الاقتصاد والقانون",
                        questions = listOf(
                            BacExamQuestion("1", "عرّف التضخم واذكر نوعين من أنواعه وآثاره السلبية.", "", 4f, "الارتفاع المستمر والملموس في المستوى العام للأسعار مع انخفاض القوة الشرائية للنقود. الأنواع: تضخم الطلب، تضخم التكاليف، تضخم جامح. الآثار: تآكل الأجور والادخار وتراجع قيمة العملة.", ""),
                            BacExamQuestion("2", "ميّز بين عقد البيع وعقد العمل واذكر أركان عقد البيع.", "", 4f, "عقد البيع ينقل ملكية شيء مقابل ثمن؛ أركانه: التراضي، المحل (المبيع والثمن)، السبب. عقد العمل يربط عاملاً بصاحب عمل مقابل أجر وتحت تبعية وإشراف.", "")
                        )
                    )
                ),
                gradingTip = "التفريق بين «أركان العقد» و«آثاره» نقطة يتكرر السؤال عنها كل عام."
            )
        )
    )

    private fun gestionEcoExam2() = BacFullSuggestedExam(
        id = "full_ge_2",
        editionBadge = "الموضوع المقترح 02 • تسيير واقتصاد • عقبة بن نافع",
        title = "الميزانية الوظيفية وتحليل الملاءة + التجارة الخارجية والبطالة",
        stream = BacStream.GEST,
        durationMinutes = 270,
        coefficient = 6,
        accentHex = 0xFF0E7490,
        subject = BacSubject.GESTION_ECO,
        allStreams = setOf(BacStream.GEST),
        goldenIdeas = listOf(
            "رأس المال العامل FRNG = الموارد الدائمة − الاستخدامات الثابتة = (AC − PC).",
            "الاحتياج BFR = الأصول المتداولة (خارج الخزينة) − الخصوم المتداولة (خارج الخزينة).",
            "الخزينة الصافية TN = FRNG − BFR = خزينة الأصول − خزينة الخصوم (تحقّق دائماً من التطابق!).",
            "إذا كانت TN > 0 فالتوازن المالي مريح ومؤسسة قادرة على السداد القصير الأجل."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ge2_ex1",
                code = "الجزء الأول • 12 نقطة",
                title = "الميزانية الوظيفية وحساب FRNG و BFR و TN",
                totalPoints = 12f,
                streams = setOf(BacStream.GEST),
                topicBadge = "تحليل مالي",
                accentHex = 0xFF0891B2,
                difficultyLabel = "مستوى بكالوريا",
                intro = "من الميزانية الوظيفية: موارد دائمة = 800 000، استخدامات ثابتة = 600 000، AC خارج الخزينة = 300 000، PC خارج الخزينة = 180 000، خزينة الأصول = 120 000، خزينة الخصوم = 40 000.",
                parts = listOf(
                    BacExamPart(
                        label = "مؤشرات التوازن المالي",
                        questions = listOf(
                            BacExamQuestion("1", "احسب رأس المال العامل الصافي الإجمالي FRNG.", "FRNG = الموارد الدائمة − الاستخدامات الثابتة", 3f, "FRNG = 800 000 − 600 000 = +200 000 دج (موجب: الموارد الدائمة تغطي الاستخدامات الثابتة).", "FRNG = +200 000 دج"),
                            BacExamQuestion("2", "احسب الاحتياج في رأس المال العامل BFR.", "", 3f, "BFR = 300 000 − 180 000 = +120 000 دج (تحتاج المؤسسة إلى تمويل دورة الاستغلال).", "BFR = +120 000 دج"),
                            BacExamQuestion("3", "احسب الخزينة الصافية TN بطريقتين مختلفتين.", "TN = FRNG − BFR", 3f, "الطريقة 1: TN = 200 000 − 120 000 = +80 000 دج.\nالطريقة 2: TN = 120 000 − 40 000 = +80 000 دج.", "TN = +80 000 دج"),
                            BacExamQuestion("4", "علّق على الوضعية المالية للمؤسسة.", "", 3f, "الوضعية المالية متوازنة ومريحة لأن FRNG > 0 ويغطي بالكامل BFR مما حقق خزينة صافية موجبة.", "")
                        )
                    )
                ),
                gradingTip = "حساب TN بطريقتين هو تأمينك الذاتي ضد أي خطأ جمع أو طرح في الجدول!"
            ),
            BacOfficialExamPaper(
                id = "ge2_ex2",
                code = "الجزء الثاني • 8 نقاط",
                title = "البطالة + ميزان المدفوعات",
                totalPoints = 8f,
                streams = setOf(BacStream.GEST),
                topicBadge = "اقتصاد كلي",
                accentHex = 0xFF0E7490,
                difficultyLabel = "كلاسيكي ذهبي",
                intro = "دراسة أسباب البطالة وطرق علاجها ومكونات ميزان المدفوعات.",
                parts = listOf(
                    BacExamPart(
                        label = "مفاهيم الاقتصاد الكلي",
                        questions = listOf(
                            BacExamQuestion("1", "اذكر أربعة أنواع من البطالة مع تعريف مختصر لكل نوع.", "", 4f, "• الدورية (بسبب الكساد الاقتصادي).\n• الهيكلية (تغيّر بنية الاقتصاد).\n• التقنية (إحلال الآلة محل الإنسان).\n• الاحتكاكية (فترة الانتقال بين وظيفتين).", ""),
                            BacExamQuestion("2", "اشرح مكونات ميزان المدفوعات ومتى يكون في حالة فائض.", "", 4f, "يتكون من الميزان التجاري (سلع)، ميزان الخدمات، ميزان التحويلات، وميزان رؤوس الأموال. يكون في فائض عندما تفوق الإيرادات (المداخل) النفقات (المخارج).", "")
                        )
                    )
                ),
                gradingTip = "فرّق بين الميزان التجاري (السلع فقط) وميزان المدفوعات (السلع + الخدمات + رؤوس الأموال)."
            )
        )
    )

    // ────────────────────────── TECHNOLOGY (2 exams × 20 pts) ──────────────────────────

    private fun technologyExam1() = BacFullSuggestedExam(
        id = "full_techno_1",
        editionBadge = "الموضوع المقترح 01 • تقني رياضي • عقبة بن نافع",
        title = "تطبيقات الهندسة المدنية والهندسة الميكانيكية (الإنشاءات والمقاومة)",
        stream = BacStream.TECH,
        durationMinutes = 270,
        coefficient = 7,
        accentHex = 0xFFEA580C,
        subject = BacSubject.TECHNOLOGY,
        allStreams = setOf(BacStream.TECH),
        goldenIdeas = listOf(
            "في الهندسة المدنية: احرص على تطبيق شرط التوازن ΣF = 0 و ΣM = 0 قبل رسم T و M.",
            "الجهد المماسّي والانحناء: T(x) = dM/dx؛ أعظم عزم انحناء يحدث حيث ينعدم T(x)!",
            "في الميكانيك: نسبة التخفيض r = Z_قائد / Z_مقاد = ω_مقاد / ω_قائد.",
            "تحويل الوحدات (mm إلى m، و kN إلى N، و MPa = N/mm²) يحميك من 90% من الأخطاء."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "tech1_ex1",
                code = "الموضوع أ • 10 نقاط",
                title = "هندسة مدنية: عارضة محملة بانتظام ومقاومة المواد",
                totalPoints = 10f,
                streams = setOf(BacStream.TECH),
                topicBadge = "هندسة مدنية",
                accentHex = 0xFFEA580C,
                difficultyLabel = "مستوى بكالوريا",
                intro = "عارضة أفقية طولها L = 4 m ترتكز على مسندين A و B وتحمل قوة مركزة F = 20 kN في المنتصف.",
                parts = listOf(
                    BacExamPart(
                        label = "ردود الأفعال والانحناء",
                        questions = listOf(
                            BacExamQuestion("1", "احسب ردي الفعل R_A و R_B على المسندين.", "", 4f, "للتناظر: R_A = R_B = F/2 = 20/2 = 10 kN.", "R_A = R_B = 10 kN"),
                            BacExamQuestion("2", "جد قيمة الجهد القاطع T وعزم الانحناء الأعظمي M_max في المنتصف.", "M_max = F·L / 4", 6f, "في الجزء الأول: T = +10 kN وفي الثاني T = −10 kN.\nM_max = (20 × 4) / 4 = 20 kN·m.", "M_max = 20 kN·m")
                        )
                    )
                ),
                gradingTip = "في العارضة البسيطة المحملة بحمولة منتظمة q: احفظ M_max = q·L² / 8 للتحقق السريع!"
            ),
            BacOfficialExamPaper(
                id = "tech1_ex2",
                code = "الموضوع ب • 10 نقاط",
                title = "هندسة ميكانيكية: نقل الحركة بالمسننات والشد البسيط",
                totalPoints = 10f,
                streams = setOf(BacStream.TECH),
                topicBadge = "هندسة ميكانيكية",
                accentHex = 0xFF9A3412,
                difficultyLabel = "أساسي مضمون",
                intro = "متحرك ينقل الحركة عبر زوج مسننات (Z₁ = 20 سن، Z₂ = 60 سن) بسرعة دوران دخول N₁ = 1500 tr/min.",
                parts = listOf(
                    BacExamPart(
                        label = "نسبة النقل والإجهاد الناظمي",
                        questions = listOf(
                            BacExamQuestion("1", "احسب نسبة النقل r وسرعة دوران الخروج N₂.", "r = Z₁ / Z₂ = N₂ / N₁", 5f, "r = 20 / 60 = 1/3.\nN₂ = N₁ × r = 1500 × (1/3) = 500 tr/min.", "N₂ = 500 tr/min"),
                            BacExamQuestion("2", "احسب الإجهاد الناظمي σ لقضيب مقطعه S = 200 mm² يخضع لقوة شد N = 24 kN.", "σ = N / S", 5f, "نحول N = 24 000 N ⇒ σ = 24 000 / 200 = 120 N/mm² = 120 MPa.", "σ = 120 MPa")
                        )
                    )
                ),
                gradingTip = "تذكّر القاعدة الذهبية: 1 MPa = 1 N/mm² مباشرةً بدون أي تحويل إضافي!"
            )
        )
    )

    private fun technologyExam2() = BacFullSuggestedExam(
        id = "full_techno_2",
        editionBadge = "الموضوع المقترح 02 • تقني رياضي • عقبة بن نافع",
        title = "الهندسة الكهربائية (المغناطيسية والمتناوب) + هندسة الطرائق",
        stream = BacStream.TECH,
        durationMinutes = 270,
        coefficient = 7,
        accentHex = 0xFF9A3412,
        subject = BacSubject.TECHNOLOGY,
        allStreams = setOf(BacStream.TECH),
        goldenIdeas = listOf(
            "في الكهرباء: مثلث الاستطاعات P = U·I·cosφ و Q = U·I·sinφ و S = √(P²+Q²).",
            "تحسين معامل الاستطاعة cosφ إلى قيمة قريبة من 1 يقلّل من ضياع الطاقة في الخطوط!",
            "في هندسة الطرائق: راجع تسميات IUPAC للألكانات والألكينات والألكحولات والأسترات.",
            "الديناميكا الحرارية: تفاعل ناشر للحرارة ΔH < 0، ماص للحرارة ΔH > 0."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "tech2_ex1",
                code = "الموضوع أ • 10 نقاط",
                title = "هندسة كهربائية: الاستطاعة في التيار المتناوب وأشباه الموصلات",
                totalPoints = 10f,
                streams = setOf(BacStream.TECH),
                topicBadge = "هندسة كهربائية",
                accentHex = 0xFFEA580C,
                difficultyLabel = "مستوى بكالوريا",
                intro = "محرك كهربائي يغذى بتوتر متناوب فعال U = 230 V ويسحب تياراً I = 10 A بمعامل استطاعة cosφ = 0.8.",
                parts = listOf(
                    BacExamPart(
                        label = "مثلث الاستطاعات",
                        questions = listOf(
                            BacExamQuestion("1", "احسب الاستطاعة الظاهرية S والاستطاعة الفعالة P.", "S = U·I  |  P = S·cosφ", 5f, "S = 230 × 10 = 2300 VA.\nP = 2300 × 0.8 = 1840 W.", "P = 1840 W"),
                            BacExamQuestion("2", "احسب الاستطاعة الارتكاسية Q واذكر كيف نحسّن معامل الاستطاعة.", "Q = √(S² − P²)", 5f, "بما أن cosφ = 0.8 فإن sinφ = 0.6 ⇒ Q = 2300 × 0.6 = 1380 VAR.\nنحسّن cosφ بربط مكثفة على التفرع.", "Q = 1380 VAR")
                        )
                    )
                ),
                gradingTip = "استخدم المثلث الشهير (0.6 ، 0.8 ، 1) لتدقيق حساباتك بسرعة فائقة."
            ),
            BacOfficialExamPaper(
                id = "tech2_ex2",
                code = "الموضوع ب • 10 نقاط",
                title = "هندسة الطرائق: الكيمياء العضوية والديناميكا الحرارية",
                totalPoints = 10f,
                streams = setOf(BacStream.TECH),
                topicBadge = "هندسة الطرائق",
                accentHex = 0xFF9A3412,
                difficultyLabel = "شامل ومقترح",
                intro = "تطبيقات حول الأسترة والإنثالبي ΔH.",
                parts = listOf(
                    BacExamPart(
                        label = "الأسترة والإنثالبي",
                        questions = listOf(
                            BacExamQuestion("1", "اكتب معادلة تفاعل حمض الإيثانويك مع الإيثانول وسمِّ الإستر الناتج.", "", 5f, "CH₃COOH + CH₃CH₂OH ⇌ CH₃COOCH₂CH₃ + H₂O. الإستر الناتج: إيثانوات الإيثيل.", ""),
                            BacExamQuestion("2", "احسب ΔH_r لتفاعل انطلاقاً من إنثالبي التكوين وميّز نوع التفاعل.", "ΔH_r = ΣΔH_f(نواتج) − ΣΔH_f(متفاعلات)", 5f, "إذا كانت ΔH_r = −890 kJ/mol < 0 فالتفاعل ناشر للحرارة (احتراق مثالي)، وإذا > 0 فهو ماص للحرارة.", "")
                        )
                    )
                ),
                gradingTip = "في قانون هيس: انتبه لإشارة كل معامل ستوكيومتري واضرب ΔH_f فيه قبل الطرح."
            )
        )
    )
}
