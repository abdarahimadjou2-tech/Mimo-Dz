package com.example.teacher

object BacMathFinanceGestUnit {
    val unit = MathUnit(
        id = "bac_gest_finance",
        order = 9,
        title = "الرياضيات المالية ودوال التسيير والاقتصاد",
        shortTitle = "رياضيات مالية",
        subtitle = "الفوائد البسيطة والمركبة، القيمة الحالية، الدفعات، دالة التكلفة، الربح والمرونة",
        accentHex = 0xFF0F766E,
        accentDarkHex = 0xFF115E59,
        symbolBadge = "Cₙ•%",
        estimatedMinutes = 65,
        streams = setOf(BacStream.GEST, BacStream.SCI),
        funIntro = "يا أصحاب تسيير واقتصاد! هنا الفلوس تتحول لمتتاليات ودوال! بمجرد تفهم (1 + t)ⁿ راك فهمت نصّ الباك ونتا تشرب قهوة!",
        lessons = listOf(
            MathLessonStep(
                id = "gf_l1",
                title = "الفائدة البسيطة vs الفائدة المركبة",
                body = "في الفائدة البسيطة I = C₀ · t · n تُحسب الفائدة دوماً على رأس المال الابتدائي C₀ (متتالية حسابية أساسها C₀·t). أما في الفائدة المركبة فتُضاف الفائدة لرأس المال في نهاية كل فترة، فتصبح القيمة المكتسبة Cₙ = C₀ · (1 + t)ⁿ (متتالية هندسية أساسها q = 1 + t!).",
                formula = "بسيطة: Cₙ = C₀(1 + n·t)   |   مركبة: Cₙ = C₀·(1 + t)ⁿ",
                funnyTip = "الفائدة البسيطة = تزيد كل عام بنفس الدينار. الفائدة المركبة = 'فايدة تلد فايدة' وتكبر كيما كرة الثلج (متتالية هندسية!).",
                commonTrap = "لا تنسَ تحويل النسبة المئوية! إذا كانت 5% اكتب t = 0.05 (وليس 5!).",
                quickExample = "C₀ = 100,000 دج بنسبة 10% لمدة 3 سنوات: بسيطة = 130,000 | مركبة = 100,000×(1.1)³ = 133,100 دج.",
                checkQuestion = "مبلغ 10,000 دج وُظف بفائدة مركبة 5% لمدة سنتين، ما قيمته المكتسبة؟",
                checkOptions = listOf("11,025 دج", "11,000 دج", "10,500 دج", "12,000 دج"),
                checkCorrectIndex = 0,
                checkExplanation = "10,000 × (1.05)² = 10,000 × 1.1025 = 11,025 دج."
            ),
            MathLessonStep(
                id = "gf_l2",
                title = "إيجاد المدة n باستعمال اللوغاريتم ln",
                body = "عندما نعرف رأس المال الابتدائي C₀ والنهائي Cₙ ومعدل الفائدة t ونبحث عن المدة n: نحل C₀(1 + t)ⁿ = Cₙ، فنقسم على C₀ ثم ندخل الدالة ln على الطرفين لينزل الأس n: n = ln(Cₙ / C₀) / ln(1 + t). وبما أن n عدد سنوات صحيح نأخذ عادةً القيمة المقرّبة للأعلى (إذا كان السؤال 'ابتداءً من أي سنة يتجاوز...').",
                formula = "n = ln(Cₙ / C₀) / ln(1 + t)",
                funnyTip = "مضاعفة رأس المال (Cₙ = 2C₀) ما تحتاجش تعرف C₀ أصلاً! t = ln(2) / ln(1+t) مباشرة!",
                commonTrap = "إذا كان t = 0.08 ووجدت n = 9.006 سنة، ليتجاوز المبلغ يجب أخذ 10 سنوات وليس 9!",
                quickExample = "لمضاعفة مبلغ بمعدل 7%: n = ln(2)/ln(1.07) ≈ 0.693/0.0677 ≈ 10.24 ⇒ بعد 11 سنة.",
                checkQuestion = "في معادلة مضاعفة رأس المال (1 + t)ⁿ = 2، الحل هو:",
                checkOptions = listOf("n = ln(2) / ln(1 + t)", "n = 2 / (1 + t)", "n = ln(1 + t) / ln(2)", "n = e^(2t)"),
                checkCorrectIndex = 0,
                checkExplanation = "بإدخال ln على الطرفين: n·ln(1+t) = ln(2) ⇒ n = ln(2)/ln(1+t)."
            ),
            MathLessonStep(
                id = "gf_l3",
                title = "القيمة الحالية والدفعات الثابتة (مجموع متتالية هندسية)",
                body = "القيمة الحالية لمبلغ مستقبلي Cₙ هي C₀ = Cₙ·(1 + t)⁻ⁿ. وإذا دفعنا دفعة ثابتة a كل سنة لمدة n سنة بنفس المعدل t، فإن القيمة المكتسبة Vₙ هي مجموع حدود متتالية هندسية: Vₙ = a · [(1 + t)ⁿ − 1] / t.",
                formula = "C₀ = Cₙ(1 + t)⁻ⁿ   |   Vₙ = a · [(1 + t)ⁿ - 1] / t",
                funnyTip = "الدفعات الثابتة ليست قانوناً جديداً تحفظه! هي حرفياً مجموع المتتالية الهندسية S = u₀(qⁿ−1)/(q−1) مع q = 1+t و q−1 = t!",
                commonTrap = "تأكّد هل الدفعة في نهاية الفترة (n حدّ) أم بداية الفترة (يُضرب الناتج في (1+t)).",
                quickExample = "توفير 10,000 دج كل نهاية سنة لمدة 5 سنوات بمعدل 6%: V₅ = 10,000×(1.06⁵−1)/0.06 ≈ 56,371 دج.",
                checkQuestion = "في قانون القيمة المكتسبة لدفعات ثابتة Vₙ = a·[(1+t)ⁿ − 1] / t، قيمة q هي:",
                checkOptions = listOf("1 + t", "t", "1 - t", "tⁿ"),
                checkCorrectIndex = 0,
                checkExplanation = "الأساس الهندسي للمعاملة المالية هو دوماً q = 1 + t."
            ),
            MathLessonStep(
                id = "gf_l4",
                title = "دالة التكلفة الإجمالية، المتوسطة، الحدية، والربح",
                body = "في التسيير والاقتصاد: التكلفة الإجمالية C(q) لإنتاج q وحدة. التكلفة المتوسطة C_M(q) = C(q) / q. التكلفة الحدية C_m(q) ≈ C'(q) (مشتقة التكلفة!). دالة الإيراد (المداخيل) R(q) = p · q (حيث p سعر الوحدة). دالة الربح B(q) = R(q) − C(q). أعظم ربح يكون عندما B'(q) = 0 (أي سعر الوحدة = التكلفة الحدية!).",
                formula = "C_M(q) = C(q)/q  |  C_m(q) = C'(q)  |  B(q) = R(q) - C(q)",
                funnyTip = "نقطة التعادل (عتبة المردودية) = لما الربح يساوي 0، يعني R(q) = C(q) — لا رابح لا خاسر!",
                commonTrap = "أوعك تخلط بين التكلفة المتوسطة C(q)/q والتكلفة الحدية C'(q)! الأولى قسمة والثانية مشتقة.",
                quickExample = "إذا C(q) = q² + 10q + 100 و سعر البيع 50: B(q) = 50q − (q²+10q+100) = −q²+40q−100. B'(q)=−2q+40=0 ⇒ q=20.",
                checkQuestion = "يتحقق أعظم ربح لمؤسسة عادةً عندما يكون:",
                checkOptions = listOf("B'(q) = 0 مع B تغير إشارتها من + إلى −", "C(q) = 0", "R(q) = 0", "C_M(q) أكبر ما يمكن"),
                checkCorrectIndex = 0,
                checkExplanation = "أعظم ربح هو قيمة حدية كبرى للدالة B(q)، أي عند انعدام B'(q) وتغير إشارتها من موجب إلى سالب."
            ),
            MathLessonStep(
                id = "gf_l5",
                title = "النمو النسبي ومرونة دالة f (مهم في تسيير!)",
                body = "مرونة الدالة f بالنسبة للمتغير x عند x₀ تُعرَّف بالعلاقة E(x) = x · f'(x) / f(x) (نسبة التغير النسبي لـ f إلى التغير النسبي لـ x). إذا كان |E(x)| > 1 نقول إن الطلب مرن، وإذا كان |E(x)| < 1 فالطلب قليل المرونة.",
                formula = "E(x) = x · f'(x) / f(x)",
                funnyTip = "المرونة تقيس 'حساسية' الزبائن! لو ترفع السعر بـ 1% والمرونة −3، المبيعات تهبط بـ 3%!",
                commonTrap = "لا تنسَ الضرب في x! كثير من التلاميذ يكتبون f'(x)/f(x) فقط وينسون x.",
                quickExample = "لدالة الطلب f(p) = 100/p²: f'(p) = −200/p³ ⇒ E(p) = p·(−200/p³)/(100/p²) = −2 (مرن).",
                checkQuestion = "ما مرونة الدالة f(x) = 5·e^(0.2x) ؟",
                checkOptions = listOf("0.2x", "0.2", "5x", "e^(0.2x)"),
                checkCorrectIndex = 0,
                checkExplanation = "f'(x) = 0.2·f(x)، إذن E(x) = x·f'(x)/f(x) = 0.2x."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "gf_ex1",
                unitId = "bac_gest_finance",
                title = "مقارنة توظيفين ماليين (بسيط vs مركب)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "باك تسيير",
                streams = setOf(BacStream.GEST, BacStream.SCI),
                statement = "وضع شخص مبلغ 200,000 دج في بنك لمدة 4 سنوات بمعدل سنوي 6%.",
                formulaDisplay = "C₀ = 200,000 دج  |  t = 0.06  |  n = 4",
                subQuestions = listOf(
                    "احسب القيمة المكتسبة بنظام الفائدة البسيطة.",
                    "احسب القيمة المكتسبة بنظام الفائدة المركبة.",
                    "كم يربح زيادةً في المركبة مقارنة بالبسيطة؟"
                ),
                hints = listOf("1.06⁴ ≈ 1.262477."),
                solutionSteps = listOf(
                    "بسيطة: C₄ = 200,000 × (1 + 4×0.06) = 200,000 × 1.24 = 248,000 دج.",
                    "مركبة: C₄ = 200,000 × (1.06)⁴ ≈ 200,000 × 1.262477 ≈ 252,495 دج.",
                    "الفرق = 252,495 − 248,000 = 4,495 دج زيادةً!"
                ),
                finalAnswer = "بسيطة: 248,000 | مركبة: ≈ 252,495 | الفرق: ≈ 4,495 دج."
            ),
            MathExercise(
                id = "gf_ex2",
                unitId = "bac_gest_finance",
                title = "متى يتضاعف رأس المال؟ (معادلة ln)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "متكرر في الباك",
                streams = setOf(BacStream.GEST, BacStream.SCI),
                statement = "يُوظَّف مبلغ C₀ بفائدة مركبة سنوية معدلها 8%.",
                formulaDisplay = "C₀ · (1.08)ⁿ ≥ 2·C₀",
                subQuestions = listOf(
                    "اكتب المتراجحة التي تعبّر عن مضاعفة رأس المال.",
                    "احسب أصغر عدد سنوات صحيح n لتحقيق ذلك (ln 2 ≈ 0.693، ln 1.08 ≈ 0.077)."
                ),
                hints = listOf("اختزل C₀ أولاً من الطرفين!"),
                solutionSteps = listOf(
                    "1.08ⁿ ≥ 2 ⇔ n·ln(1.08) ≥ ln(2).",
                    "n ≥ 0.693 / 0.077 = 9 ⇒ ابتداءً من السنة 9 (للتحقّق: 1.08⁹ ≈ 1.999، و 1.08¹⁰ ≈ 2.159؛ بالقيم الدقيقة ln2/ln1.08 = 9.006 ⇒ السنة 10!)."
                ),
                finalAnswer = "n = 10 سنوات (بالقيم الدقيقة يتجاوز الضعف في السنة 10)."
            ),
            MathExercise(
                id = "gf_ex3",
                unitId = "bac_gest_finance",
                title = "مسألة التكلفة والربح الأعظم لمؤسسة (BAC GEST)",
                difficulty = ExerciseDifficulty.BAC,
                tag = "موضوع بكالوريا تسيير",
                streams = setOf(BacStream.GEST),
                statement = "تنتج مؤسسة q قطعة وتبلغ تكلفتها الإجمالية C(q) = q³ − 12q² + 50q + 100، وتُباع كل قطعة بسعر 50 دج.",
                formulaDisplay = "C(q) = q³ - 12q² + 50q + 100  |  p = 50",
                subQuestions = listOf(
                    "اكتب عبارة الإيراد R(q) ثم دالة الربح B(q).",
                    "احسب B'(q) وادرس إشارتها على [0, 12].",
                    "استنتج الكمية q التي تحقق أعظم ربح واحسب قيمة هذا الربح."
                ),
                hints = listOf("B(q) = 50q − C(q) = −q³ + 12q² − 100."),
                solutionSteps = listOf(
                    "R(q) = 50q ⇒ B(q) = 50q − (q³−12q²+50q+100) = −q³ + 12q² − 100.",
                    "B'(q) = −3q² + 24q = −3q(q − 8). موجبة على ]0, 8[ وسالبة على ]8, 12].",
                    "أعظم ربح عند q = 8 قطع: B(8) = −512 + 768 − 100 = 156 دج."
                ),
                finalAnswer = "q = 8 قطع | الربح الأعظم = 156 دج."
            ),
            MathExercise(
                id = "gf_ex4",
                unitId = "bac_gest_finance",
                title = "تخفيض متكرر (استهلاك قيمة سيارة بنسبة 15%)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "متتالية هندسية",
                streams = setOf(BacStream.GEST, BacStream.SCI),
                statement = "اشترى تاجر شاحنة بـ 4,000,000 دج. تفقد 15% من قيمتها كل سنة.",
                formulaDisplay = "Vₙ = 4,000,000 × (0.85)ⁿ",
                subQuestions = listOf(
                    "بيّن أن (Vₙ) متتالية هندسية وعين أساسها.",
                    "احسب قيمتها بعد 3 سنوات.",
                    "احسب ln(0.5)/ln(0.85) لتعرف بعد كم سنة تفقد أكثر من نصف ثمنها."
                ),
                hints = listOf("فقدان 15% يعني تبقى 85% = 0.85."),
                solutionSteps = listOf(
                    "Vₙ₊₁ = (1 − 0.15)Vₙ = 0.85·Vₙ ⇒ هندسية أساسها q = 0.85.",
                    "V₃ = 4,000,000 × (0.85)³ = 4,000,000 × 0.614125 = 2,456,500 دج.",
                    "0.85ⁿ < 0.5 ⇒ n > ln(0.5)/ln(0.85) ≈ (−0.693)/(−0.1625) ≈ 4.26 ⇒ بعد 5 سنوات!"
                ),
                finalAnswer = "q = 0.85 | V₃ = 2,456,500 دج | بعد 5 سنوات."
            ),
            MathExercise(
                id = "gf_ex5",
                unitId = "bac_gest_finance",
                title = "حساب الدفعات الثابتة لشراء حاسوب أو سيارة",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تسيير واقتصاد",
                streams = setOf(BacStream.GEST),
                statement = "يودع تلميذ 5,000 دج في نهاية كل سنة لمدة 4 سنوات بفائدة مركبة 5%.",
                formulaDisplay = "V₄ = 5,000 × (1.05⁴ - 1) / 0.05",
                subQuestions = listOf(
                    "احسب القيمة المكتسبة في نهاية السنة الرابعة (1.05⁴ ≈ 1.2155).",
                    "احسب مجموع الفوائد التي تحصل عليها."
                ),
                hints = listOf("إجمالي ما أودعه من جيبه = 4 × 5,000 = 20,000 دج."),
                solutionSteps = listOf(
                    "V₄ = 5,000 × (0.2155 / 0.05) = 5,000 × 4.31 = 21,550 دج.",
                    "الفوائد = 21,550 − 20,000 = 1,550 دج."
                ),
                finalAnswer = "V₄ ≈ 21,550 دج | الفوائد ≈ 1,550 دج."
            ),
            MathExercise(
                id = "gf_ex6",
                unitId = "bac_gest_finance",
                title = "حساب التكلفة المتوسطة الدنيا (كفاءة الإنتاج)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "باك تسيير",
                streams = setOf(BacStream.GEST),
                statement = "التكلفة الإجمالية لإنتاج q طن هي C(q) = q² + 10q + 100 (مع q ∈ [1, 30]).",
                formulaDisplay = "C_M(q) = C(q) / q = q + 10 + 100/q",
                subQuestions = listOf(
                    "اكتب عبارة التكلفة المتوسطة C_M(q) ثم احسب مشتقتها C'_M(q).",
                    "عيّن الكمية q التي تجعل التكلفة المتوسطة أصغر ما يمكن."
                ),
                hints = listOf("مشتقة 100/q هي −100/q²."),
                solutionSteps = listOf(
                    "C_M(q) = q + 10 + 100/q ⇒ C'_M(q) = 1 − 100/q² = (q² − 100)/q².",
                    "تنعدم على [1, 30] عند q = 10: متناقصة على [1,10] ومتزايدة على [10,30]. الصغرى هي C_M(10) = 10+10+10 = 30."
                ),
                finalAnswer = "q = 10 أطنان | أصغر تكلفة متوسطة = 30."
            ),
            MathExercise(
                id = "gf_ex7",
                unitId = "bac_gest_finance",
                title = "مرونة الطلب بالنسبة للسعر",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تحليل اقتصادي",
                streams = setOf(BacStream.GEST),
                statement = "دالة الطلب على منتج هي D(p) = 200 − 4p (حيث p السعر ∈ ]0, 50[).",
                formulaDisplay = "E(p) = p · D'(p) / D(p)",
                subQuestions = listOf(
                    "اكتب عبارة المرونة E(p).",
                    "احسب E(20) و E(30) وفسّر أين يكون الطلب مرناً."
                ),
                hints = listOf("D'(p) = −4."),
                solutionSteps = listOf(
                    "E(p) = p·(−4)/(200−4p) = −p/(50−p).",
                    "E(20) = −20/30 ≈ −0.67 (|E|<1 قليل المرونة). E(30) = −30/20 = −1.5 (|E|>1 مرن جداً!)."
                ),
                finalAnswer = "E(p) = −p/(50−p) | عند 30 يكون الطلب مرناً."
            ),
            MathExercise(
                id = "gf_ex8",
                unitId = "bac_gest_finance",
                title = "التكلفة الحدية وتفسيرها",
                difficulty = ExerciseDifficulty.EASY,
                tag = "أساسي تسيير",
                streams = setOf(BacStream.GEST),
                statement = "تُعطى التكلفة بـ C(q) = 0.5q² + 20q + 500.",
                formulaDisplay = "C_m(q) = C'(q)",
                subQuestions = listOf(
                    "احسب عبارة التكلفة الحدية C_m(q).",
                    "احسب C_m(40) وقارنها بـ C(41) − C(40)."
                ),
                hints = listOf("C'(q) = q + 20."),
                solutionSteps = listOf(
                    "C_m(q) = C'(q) = q + 20 ⇒ C_m(40) = 60.",
                    "C(41)−C(40) = [0.5(1681)+820+500] − [800+800+500] = 2160.5 − 2100 = 60.5 (قريبة جداً من 60!)."
                ),
                finalAnswer = "C_m(40) = 60 | التكلفة الفعلية للوحدة 41 = 60.5."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("gf_q1", "bac_gest_finance", "القانون الصحيح للقيمة المكتسبة بالفائدة المركبة هو:", "", listOf("C₀·(1 + t)ⁿ", "C₀·(1 + n·t)", "C₀·tⁿ", "C₀ + n·t"), 0, "الفائدة المركبة تتضاعف هندسياً بالمعامل (1 + t)ⁿ.", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q2", "bac_gest_finance", "نسبة التطور المقابلة لزيادة 12% هي:", "", listOf("1.12", "0.12", "0.88", "12"), 0, "الزيادة بـ t%: نضرب في (1 + t/100) = 1.12.", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q3", "bac_gest_finance", "نسبة التطور المقابلة لتخفيض 20% هي:", "", listOf("0.80", "1.20", "0.20", "-0.20"), 0, "التخفيض بـ t%: نضرب في (1 − t/100) = 0.80.", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q4", "bac_gest_finance", "إذا زاد سعر منتج بـ 10% ثم انخفض بـ 10%، النتيجة النهائية:", "", listOf("انخفاض بـ 1%", "لا يتغيّر أبداً", "زيادة بـ 1%", "انخفاض بـ 2%"), 0, "1.10 × 0.90 = 0.99 ⇒ انخفاض بـ 1% (فخ مشهور!).", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q5", "bac_gest_finance", "التكلفة الحدية C_m(q) تساوي:", "", listOf("C'(q)", "C(q)/q", "R(q) - C(q)", "q·C(q)"), 0, "التكلفة الحدية هي مشتقة دالة التكلفة الإجمالية.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q6", "bac_gest_finance", "التكلفة المتوسطة C_M(q) تساوي:", "", listOf("C(q) / q", "C'(q)", "q / C(q)", "C(q) - R(q)"), 0, "هي تكلفة الوحدة الواحدة في المتوسط: التكلفة ÷ الكمية.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q7", "bac_gest_finance", "دالة الربح B(q) تُكتب:", "", listOf("R(q) - C(q)", "C(q) - R(q)", "R(q) + C(q)", "R(q) / C(q)"), 0, "الربح = المداخيل ناقص التكاليف.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q8", "bac_gest_finance", "عتبة المردودية (نقطة التعادل) تتحقق عندما:", "", listOf("R(q) = C(q)", "R(q) = 0", "C'(q) = 0", "B(q) أعظمية"), 0, "عندما يتساوى الإيراد والتكلفة يكون الربح 0.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q9", "bac_gest_finance", "قانون مرونة الدالة f بالنسبة لـ x هو:", "", listOf("x · f'(x) / f(x)", "f'(x) / f(x)", "f(x) / f'(x)", "x · f(x)"), 0, "نسبة التغير النسبي في f إلى التغير النسبي في x.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q10", "bac_gest_finance", "القيمة الحالية لمبلغ Cₙ يُقبض بعد n سنة بمعدل t هي:", "", listOf("Cₙ·(1 + t)⁻ⁿ", "Cₙ·(1 + t)ⁿ", "Cₙ / (n·t)", "Cₙ·t⁻ⁿ"), 0, "نرجع بالزمن للوراء فنقسم على (1+t)ⁿ.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q11", "bac_gest_finance", "معدل زيادة 50% ثم تخفيض كم يرد السعر لأصله؟", "", listOf("33.3% تقريباً", "50%", "25%", "40%"), 0, "1.5 × x = 1 ⇒ x = 2/3 ≈ 0.667 ⇒ تخفيض 33.3%!", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q12", "bac_gest_finance", "في الفائدة البسيطة، إذا كانت C₀ = 50000 و t = 10% فالفائدة السنوية:", "", listOf("5,000 دج", "500 دج", "55,000 دج", "10,000 دج"), 0, "50,000 × 0.10 = 5,000 دج سنوياً.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q13", "bac_gest_finance", "إذا كانت مرونة الطلب |E| = 2.5 فإن الطلب يُوصَف بأنه:", "", listOf("مرن", "قليل المرونة", "منعدم المرونة", "ثابت"), 0, "|E| > 1 يعني أن الطلب حساس ومرن.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q14", "bac_gest_finance", "القيمة المكتسبة بزيادة 25% مرتين متتاليتين تعادل زيادة واحدة بنسبة:", "", listOf("56.25%", "50%", "62.5%", "45%"), 0, "1.25 × 1.25 = 1.5625 ⇒ +56.25%!", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q15", "bac_gest_finance", "إذا كانت D(x) = 3x فإن مرونتها E(x) تساوي:", "", listOf("1", "3", "x", "0"), 0, "x · 3 / (3x) = 1 دوماً!", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q16", "bac_gest_finance", "في الفوائد المركبة، أساس المتتالية الهندسية (Cₙ) هو:", "", listOf("1 + t", "t", "C₀", "1 - t"), 0, "Cₙ₊₁ = (1+t)·Cₙ.", streams = setOf(BacStream.GEST, BacStream.SCI)),
            MathQuizQuestion("gf_q17", "bac_gest_finance", "القيمة الثابتة في دالة التكلفة C(q) = aq + b تمثل:", "", listOf("التكاليف الثابتة (عند q=0)", "الربح الأعظم", "سعر البيع", "الكمية المثلى"), 0, "عند عدم إنتاج أي وحدة C(0) = b (الكراء، التأمين...).", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("gf_q18", "bac_gest_finance", "إذا C'(q) > R'(q) عند كمية q فإن زيادة الإنتاج بوحدة:", "", listOf("تُنقص الربح", "تزيد الربح", "لا تغيّر الربح", "تصفر التكلفة"), 0, "B'(q) = R'(q) − C'(q) < 0 ⇒ الربح متناقص.", streams = setOf(BacStream.GEST))
        ),
        formulas = listOf(
            MathFormulaCard("gf_f1", "bac_gest_finance", "فوائد", "الفائدة البسيطة", "Cₙ = C₀(1 + n·t)", "متتالية حسابية: نفس الفائدة كل سنة.", setOf(BacStream.GEST, BacStream.SCI)),
            MathFormulaCard("gf_f2", "bac_gest_finance", "فوائد", "الفائدة المركبة", "Cₙ = C₀·(1 + t)ⁿ", "متتالية هندسية أساسها q = 1+t.", setOf(BacStream.GEST, BacStream.SCI)),
            MathFormulaCard("gf_f3", "bac_gest_finance", "فوائد", "إيجاد المدة n", "n = ln(Cₙ / C₀) / ln(1 + t)", "للمضاعفة: ln(2) / ln(1+t).", setOf(BacStream.GEST, BacStream.SCI)),
            MathFormulaCard("gf_f4", "bac_gest_finance", "دفعات", "القيمة الحالية", "C₀ = Cₙ·(1 + t)⁻ⁿ", "تُرجِع المبلغ المستقبلي لقيمته اليوم.", setOf(BacStream.GEST)),
            MathFormulaCard("gf_f5", "bac_gest_finance", "دفعات", "الدفعات الثابتة", "Vₙ = a·[(1 + t)ⁿ - 1] / t", "مجموع متتالية هندسية أساسها 1+t.", setOf(BacStream.GEST)),
            MathFormulaCard("gf_f6", "bac_gest_finance", "تسيير", "التكلفة المتوسطة", "C_M(q) = C(q) / q", "تكلفة القطعة الواحدة = القسمة على q.", setOf(BacStream.GEST)),
            MathFormulaCard("gf_f7", "bac_gest_finance", "تسيير", "التكلفة الحدية", "C_m(q) = C'(q)", "التكلفة الحدية = المشتقة!", setOf(BacStream.GEST)),
            MathFormulaCard("gf_f8", "bac_gest_finance", "تسيير", "دالة الربح", "B(q) = R(q) - C(q)", "أعظم ربح عند B'(q)=0.", setOf(BacStream.GEST)),
            MathFormulaCard("gf_f9", "bac_gest_finance", "مرونة", "مرونة الدالة", "E(x) = x·f'(x) / f(x)", "لا تنسَ الضرب في x في البسط.", setOf(BacStream.GEST))
        )
    )
}
