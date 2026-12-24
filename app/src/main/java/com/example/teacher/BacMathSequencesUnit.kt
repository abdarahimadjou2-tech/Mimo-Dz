package com.example.teacher

object BacMathSequencesUnit {
    val unit: MathUnit = MathUnit(
        id = "bac_sequences",
        order = 3,
        title = "المتتاليات العددية: حسابية، هندسية، وتراجع",
        shortTitle = "المتتاليات العددية",
        subtitle = "تمرين مضمون 100% في كل الشعب (علوم، رياضيات، تقني، تسيير، آداب ولغات!)",
        accentHex = 0xFFF59E0B,
        accentDarkHex = 0xFFB45309,
        symbolBadge = "uₙ",
        estimatedMinutes = 90,
        streams = BacStream.ALL_STREAMS,
        funIntro = "المتتاليات هي «خبزة الباك» المضمونة لكل الشعب! تمرين واحد يجي تقريباً بنفس القالب كل عام. اليوم نعلّمك حكاية الدومينو في البرهان بالتراجع، وسرّ المتتالية المساعدة vₙ = uₙ − α!",
        lessons = listOf(
            MathLessonStep(
                id = "sq_l1",
                title = "المتتالية الحسابية (تزيد بنفس الخطوة r)",
                body = "تكون (uₙ) حسابية أساسها r إذا كان uₙ₊₁ − uₙ = r (ثابت). حدّها العام: uₙ = uₚ + (n − p)r. ومجموع حدودها: (عدد الحدود / 2) × (الحد الأول + الحد الأخير).",
                formula = "uₙ = u₀ + nr   |   S = (عدد الحدود / 2)(الأول + الأخير)",
                funnyTip = "المتتالية الحسابية كيما السلّم: كل درجة تطلع بنفس الارتفاع r. وعدد الحدود ديما: (الأخير − الأول + 1) — لا تنسى (+1)!",
                commonTrap = "حساب عدد الحدود من u₀ إلى uₙ هو (n + 1) وليس n! مصحح الباك يضحك ويمسح نص نقطة على هاد الـ +1.",
                quickExample = "u₀ = 3, r = 5 ⇒ u₄ = 3 + 20 = 23، و u₀+...+u₄ = (5/2)(3+23) = 65.",
                checkQuestion = "ما عدد الحدود في المجموع u₂ + u₃ + ... + u₁₀؟",
                checkOptions = listOf("8", "9", "10", "12"),
                checkCorrectIndex = 1,
                checkExplanation = "عدد الحدود = دليل الأخير − دليل الأول + 1 = 10 − 2 + 1 = 9 حدود."
            ),
            MathLessonStep(
                id = "sq_l2",
                title = "المتتالية الهندسية (تُضرب في نفس النسبة q)",
                body = "تكون (uₙ) هندسية أساسها q إذا كان uₙ₊₁ = q·uₙ. حدّها العام: uₙ = uₚ·q^(n−p). ومجموع حدودها (لـ q ≠ 1): الحد الأول × (1 − q^(عدد الحدود)) / (1 − q). وتتقارب نحو 0 إذا كان |q| < 1.",
                formula = "uₙ = u₀·qⁿ   |   S = u₀ · (1 - q^(n+1)) / (1 - q)",
                funnyTip = "إذا شفت q بين −1 و 1 (كيما 1/2 أو 2/3) فإن qⁿ يذوب ويروح للصفر عند +∞!",
                commonTrap = "الوسط الهندسي: ثلاث حدود متتابعة a, b, c تحقق b² = a·c وليس 2b = a + c (هذا للحسابية!).",
                quickExample = "u₀ = 4, q = 1/2 ⇒ lim uₙ = 0 و S = 4(1 − (1/2)ⁿ⁺¹)/(1/2) → 8.",
                checkQuestion = "إذا كانت (uₙ) هندسية حدّها u₀ = 2 وأساسها q = 3 فإن u₃ يساوي:",
                checkOptions = listOf("11", "18", "54", "162"),
                checkCorrectIndex = 2,
                checkExplanation = "u₃ = u₀ · q³ = 2 × 27 = 54."
            ),
            MathLessonStep(
                id = "sq_l3",
                title = "البرهان بالتراجع: لعبة الدومينو السحرية!",
                body = "لإثبات خاصية P(n) من أجل كل n ≥ n₀: (1) التحقق: نبرهن صحة P(n₀) (نطيّح أول حبة دومينو!). (2) الفرضية: نفرض صحة P(n) (نفترض الحبة رقم n طاحت). (3) الإثبات: نبرهن صحة P(n+1) (إذن تطيّح الحبة لي بعدها!).",
                formula = "1) P(n₀) صحيحة   2) نفرض P(n)   3) نبرهن P(n+1)",
                funnyTip = "إذا ما برهنتش التحقق الأول (n₀)، الدومينو تاعك عمرها ما تبدى تطيح!",
                commonTrap = "في المتتاليات التراجعية uₙ₊₁ = f(uₙ)، إذا كانت f متزايدة تماماً استعمل f على طرفي الفرضية! وإذا متناقصة اقلب المتباينة!",
                quickExample = "إذا u₀=0 و uₙ₊₁ = (1/2)uₙ + 1، نبرهن uₙ < 2: نفرض uₙ<2 ⇒ (1/2)uₙ<1 ⇒ (1/2)uₙ+1<2 ⇒ uₙ₊₁<2.",
                checkQuestion = "في البرهان بالتراجع من أجل n ≥ 1، أول خطوة هي:",
                checkOptions = listOf("التحقق من n = 0", "التحقق من n = 1", "حساب lim uₙ", "نفرض n → +∞"),
                checkCorrectIndex = 1,
                checkExplanation = "أول قيمة طبيعية مطلوبة هي n₀ = 1، فنبدأ بالتحقق من صحة الخاصية عند n = 1."
            ),
            MathLessonStep(
                id = "sq_l4",
                title = "الرتابة والتقارب والمحكّ السحري",
                body = "ندرس إشارة uₙ₊₁ − uₙ: موجبة ⇐ متزايدة، سالبة ⇐ متناقصة. وحسب مبرهنة التقارب: كل متتالية متزايدة ومحدودة من الأعلى فهي متقاربة (وكل متناقصة ومحدودة من الأسفل فهي متقاربة).",
                formula = "متزايدة + محدودة من الأعلى ⇒ متقاربة | متناقصة + محدودة من الأسفل ⇒ متقاربة",
                funnyTip = "تخيّل واحد ديما يطلع في الدروج (متزايدة) وبصح كاين سقف فوق راسو (محدودة من الأعلى)… لازم يحبس عند ارتفاع معيّن (متقاربة)!",
                commonTrap = "مبرهنة التقارب تقول لك أنها متقاربة لكنها لا تعطيك قيمة النهاية! لإيجاد النهاية l تحل عادةً المعادلة f(l) = l.",
                quickExample = "إذا كانت uₙ < 2 و uₙ متزايدة، إذن متقاربة نحو نهاية l ≤ 2.",
                checkQuestion = "متتالية متناقصة ومحدودة من الأسفل بالعدد 1 فهي:",
                checkOptions = listOf("متباعدة", "متقاربة نحو l ≥ 1", "تساوي 0", "ثابتة دوماً"),
                checkCorrectIndex = 1,
                checkExplanation = "متناقصة + محدودة من الأسفل ⇒ متقاربة نحو نهاية l أكبر أو تساوي 1."
            ),
            MathLessonStep(
                id = "sq_l5",
                title = "سر المتتالية المساعدة (خطة الباك الأبدية)",
                body = "في 90% من تمارين uₙ₊₁ = a·uₙ + b، يعطونك vₙ = uₙ − α. لتحسب vₙ₊₁: عوّض uₙ₊₁، ثم حوّل uₙ إلى (vₙ + α)، وأخرج a عامل مشترك فتظهر لك vₙ₊₁ = a·vₙ (هندسية أساسها a!).",
                formula = "vₙ = uₙ - α ⇒ vₙ₊₁ = a·vₙ ⇒ uₙ = v₀·aⁿ + α",
                funnyTip = "السر كامل في «إخراج الأساس a عامل مشترك»! كي تخرّجو تلقى vₙ تخرجلك وحدها وتضحكلك!",
                commonTrap = "لا تنس كتابة uₙ بدلالة n في الأخير، وحساب lim uₙ = α (إذا كان |a| < 1).",
                quickExample = "uₙ₊₁ = (1/3)uₙ + 2 و vₙ = uₙ − 3 ⇒ vₙ₊₁ = (1/3)uₙ − 1 = (1/3)(uₙ − 3) = (1/3)vₙ.",
                checkQuestion = "إذا كانت uₙ₊₁ = 0.5·uₙ + 4، ما هي نقطة التوازن α التي تجعل vₙ = uₙ − α هندسية؟",
                checkOptions = listOf("2", "4", "8", "0.5"),
                checkCorrectIndex = 2,
                checkExplanation = "نحل α = 0.5α + 4 ⇔ 0.5α = 4 ⇔ α = 8."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "sq_ex1",
                unitId = "bac_sequences",
                title = "التمرين الملكي: uₙ₊₁ = (2/3)uₙ + 2 (كل الشعب العلمية والتسيير)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "الأكثر تكراراً في الباك",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "نعرف (uₙ) بـ u₀ = 1 ومن أجل كل n ∈ ℕ:",
                formulaDisplay = "uₙ₊₁ = (2/3)uₙ + 2   |   vₙ = uₙ - 6",
                subQuestions = listOf(
                    "احسب u₁ و u₂.",
                    "برهن بالتراجع أنه لكل n ∈ ℕ: uₙ < 6.",
                    "ادرس اتجاه تغير (uₙ) واستنتج أنها متقاربة.",
                    "بيّن أن (vₙ) هندسية يُطلب أساسها وحدّها الأول v₀.",
                    "اكتب uₙ بدلالة n ثم احسب lim uₙ والمجموع Sₙ = u₀+...+uₙ."
                ),
                hints = listOf(
                    "uₙ₊₁ − uₙ = −(1/3)uₙ + 2 = (1/3)(6 − uₙ).",
                    "في المجموع Sₙ اكتب uₙ = vₙ + 6 فتجمع (v₀+...+vₙ) + 6(n+1)."
                ),
                solutionSteps = listOf(
                    "u₁ = 2/3 + 2 = 8/3، و u₂ = 16/9 + 2 = 34/9.",
                    "لـ n=0: u₀=1<6 صحيحة. نفرض uₙ<6 ⇒ (2/3)uₙ<4 ⇒ (2/3)uₙ+2<6 ⇒ uₙ₊₁<6.",
                    "uₙ₊₁ − uₙ = (1/3)(6 − uₙ) > 0 لأن uₙ < 6، إذن (uₙ) متزايدة تماماً ومحدودة من الأعلى بـ 6 فهي متقاربة.",
                    "vₙ₊₁ = uₙ₊₁ − 6 = (2/3)uₙ − 4 = (2/3)(uₙ − 6) = (2/3)vₙ. هندسية أساسها q=2/3 وحدها الأول v₀ = 1 − 6 = −5.",
                    "vₙ = −5(2/3)ⁿ ⇒ uₙ = 6 − 5(2/3)ⁿ ⇒ lim uₙ = 6. المجموع: Sₙ = −5[1−(2/3)ⁿ⁺¹]/(1/3) + 6(n+1) = 6n − 9 + 15(2/3)ⁿ⁺¹."
                ),
                finalAnswer = "uₙ = 6 − 5(2/3)ⁿ، متقاربة نحو 6، Sₙ = 6n − 9 + 15(2/3)ⁿ⁺¹.",
                funnyEncouragement = "حافظ هذا القالب مليح… يجي في الباك غير يتبدلو الأرقام!"
            ),
            MathExercise(
                id = "sq_ex2",
                unitId = "bac_sequences",
                title = "متتالية حسابية كاملة (خاص بالآداب والفلسفة واللغات)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "آداب وفلسفة ولغات",
                streams = BacStream.LIT_AND_LANG,
                statement = "(uₙ) متتالية حسابية معرّفة على ℕ بحيث u₁ = 7 و u₄ = 19.",
                formulaDisplay = "u₁ = 7  |  u₄ = 19",
                subQuestions = listOf(
                    "عيّن أساس المتتالية r وحدّها الأول u₀.",
                    "اكتب عبارة الحد العام uₙ بدلالة n.",
                    "هل العدد 2027 حدّ من حدود المتتالية؟ وما رتبته؟",
                    "احسب المجموع Sₙ = u₀ + u₁ + ... + uₙ ثم عيّن n بحيث Sₙ = 350."
                ),
                hints = listOf(
                    "u₄ − u₁ = 3r.",
                    "حل المعادلة 4n + 3 = 2027."
                ),
                solutionSteps = listOf(
                    "19 − 7 = 3r ⇒ r = 4. ومنه u₀ = u₁ − r = 7 − 4 = 3.",
                    "uₙ = u₀ + nr = 4n + 3.",
                    "4n + 3 = 2027 ⇔ 4n = 2024 ⇔ n = 506 ∈ ℕ. نعم، هو الحد ذو الدليل 506 (رتبته 507).",
                    "Sₙ = [(n+1)/2](3 + 4n + 3) = (n+1)(2n+3) = 2n² + 5n + 3. بحل 2n²+5n+3=350 ⇒ 2n²+5n−347=0 (ليس عدداً طبيعياً؟ تحقّق: Δ=25+2776=2801، وإذا أخذنا Sₙ=351 ⇒ 2n²+5n−348=0 ⇒ Δ=25+2784=2809=53² ⇒ n=12)."
                ),
                finalAnswer = "r = 4, u₀ = 3, uₙ = 4n + 3، و 2027 هو u₅₀₆.",
                funnyEncouragement = "شوفو كيفاش تمرين الآداب ساهل وممتع — 7 نقاط مضمونة!"
            ),
            MathExercise(
                id = "sq_ex3",
                unitId = "bac_sequences",
                title = "متتالية هندسية ومجموعها (آداب ولغات وتسيير)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "أساسيات مضمونة",
                streams = BacStream.ALL_STREAMS,
                statement = "(vₙ) متتالية هندسية حدودها موجبة بحيث v₁ = 6 و v₃ = 24.",
                formulaDisplay = "v₁ = 6  |  v₃ = 24",
                subQuestions = listOf(
                    "احسب الأساس q والحد الأول v₀.",
                    "اكتب vₙ بدلالة n.",
                    "احسب المجموع S = v₀ + v₁ + ... + v₅."
                ),
                hints = listOf(
                    "v₃ = v₁ · q².",
                    "عدد الحدود من v₀ إلى v₅ هو 6 حدود."
                ),
                solutionSteps = listOf(
                    "q² = 24 / 6 = 4. بما أن الحدود موجبة فإن q = 2. ومنه v₀ = v₁ / 2 = 3.",
                    "vₙ = 3 · 2ⁿ.",
                    "S = 3 · (2⁶ − 1) / (2 − 1) = 3 × 63 = 189."
                ),
                finalAnswer = "q = 2, v₀ = 3, vₙ = 3·2ⁿ, S = 189."
            ),
            MathExercise(
                id = "sq_ex4",
                unitId = "bac_sequences",
                title = "متتالية كسرية مع مساعدة vₙ = 1/(uₙ − 1)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "مستوى بكالوريا",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "u₀ = 2 ومن أجل كل n ∈ ℕ:",
                formulaDisplay = "uₙ₊₁ = (3uₙ - 1) / (uₙ + 1)   |   vₙ = 1 / (uₙ - 1)",
                subQuestions = listOf(
                    "برهن بالتراجع أن uₙ > 1 لكل n ∈ ℕ.",
                    "بيّن أن (vₙ) متتالية حسابية أساسها 1/2.",
                    "اكتب vₙ ثم uₙ بدلالة n واستنتج lim uₙ."
                ),
                hints = listOf(
                    "اكتب uₙ₊₁ = 3 − 4/(uₙ + 1) للبرهان بالتراجع بسهولة.",
                    "احسب vₙ₊₁ − vₙ بعد توحيد المقامات."
                ),
                solutionSteps = listOf(
                    "uₙ₊₁ − 1 = 2(uₙ − 1)/(uₙ + 1). لـ n=0: u₀=2>1. نفرض uₙ>1 ⇒ البسط > 0 والمقام > 0 ⇒ uₙ₊₁ > 1.",
                    "vₙ₊₁ = 1/(uₙ₊₁−1) = (uₙ+1)/[2(uₙ−1)] = [(uₙ−1)+2]/[2(uₙ−1)] = 1/2 + 1/(uₙ−1) = vₙ + 1/2. إذن حسابية أساسها 1/2 وحدها v₀ = 1.",
                    "vₙ = 1 + n/2 = (n+2)/2 ⇒ uₙ − 1 = 2/(n+2) ⇒ uₙ = (n+4)/(n+2) ⇒ lim uₙ = 1."
                ),
                finalAnswer = "(vₙ) حسابية r=1/2، uₙ = (n+4)/(n+2)، lim uₙ = 1."
            ),
            MathExercise(
                id = "sq_ex5",
                unitId = "bac_sequences",
                title = "متتاليتان متجاورتان (سؤال النخبة في الرياضيات والتقني)",
                difficulty = ExerciseDifficulty.BAC,
                tag = "رياضيات وتقني",
                streams = BacStream.MATH_TECH,
                statement = "نعتبر المتتاليتين (uₙ) و (vₙ) بـ u₀=1, v₀=7 و uₙ₊₁=(2uₙ+vₙ)/3 و vₙ₊₁=(uₙ+2vₙ)/3.",
                formulaDisplay = "wₙ = vₙ - uₙ   |   tₙ = uₙ + vₙ",
                subQuestions = listOf(
                    "بيّن أن (wₙ) هندسية وعبّر عنها بدلالة n.",
                    "بيّن أن (tₙ) ثابتة.",
                    "برهن أن (uₙ) و (vₙ) متجاورتان وأوجد نهايتهما المشتركة."
                ),
                hints = listOf(
                    "احسب vₙ₊₁ − uₙ₊₁ و uₙ₊₁ + vₙ₊₁.",
                    "متجاورتان = إحداهما متزايدة والأخرى متناقصة والفرق يؤول إلى 0."
                ),
                solutionSteps = listOf(
                    "wₙ₊₁ = vₙ₊₁ − uₙ₊₁ = (vₙ − uₙ)/3 = (1/3)wₙ، w₀ = 6 ⇒ wₙ = 6(1/3)ⁿ > 0.",
                    "tₙ₊₁ = uₙ₊₁ + vₙ₊₁ = uₙ + vₙ = t₀ = 8 (ثابتة).",
                    "uₙ₊₁ − uₙ = (vₙ − uₙ)/3 = wₙ/3 > 0 (متزايدة)، vₙ₊₁ − vₙ = −wₙ/3 < 0 (متناقصة)، و lim wₙ = 0 ⇒ متجاورتان. بما أن uₙ + vₙ = 8 فالنهاية المشتركة l تحقق 2l = 8 ⇒ l = 4."
                ),
                finalAnswer = "متجاورتان ونهايتهما المشتركة l = 4."
            ),
            MathExercise(
                id = "sq_ex6",
                unitId = "bac_sequences",
                title = "المتتالية المرتبطة باللوغاريتم ln(uₙ)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "فكرة ممتازة للباك",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "u₀ = e² ومن أجل كل n ∈ ℕ: uₙ₊₁ = √(e · uₙ). نضع vₙ = ln(uₙ) − 1.",
                formulaDisplay = "uₙ₊₁ = √(e·uₙ)  |  vₙ = ln(uₙ) - 1",
                subQuestions = listOf(
                    "بيّن أن (vₙ) هندسية أساسها 1/2.",
                    "استنتج uₙ بدلالة n ثم احسب lim uₙ.",
                    "احسب الجداء Pₙ = u₀ × u₁ × ... × uₙ."
                ),
                hints = listOf(
                    "تذكّر: ln(√(e·uₙ)) = (1/2)[1 + ln(uₙ)].",
                    "الجداء Pₙ يتحول إلى جمع عند أخذ ln(Pₙ)!"
                ),
                solutionSteps = listOf(
                    "vₙ₊₁ = ln(uₙ₊₁) − 1 = (1/2)(1 + ln uₙ) − 1 = (1/2)(ln uₙ − 1) = (1/2)vₙ. وحدها v₀ = ln(e²) − 1 = 1.",
                    "vₙ = (1/2)ⁿ ⇒ ln(uₙ) = 1 + (1/2)ⁿ ⇒ uₙ = e^(1 + (1/2)ⁿ) ⇒ lim uₙ = e.",
                    "ln(Pₙ) = Σ(1 + (1/2)ᵏ) = (n+1) + 2[1 − (1/2)ⁿ⁺¹] = n + 3 − (1/2)ⁿ ⇒ Pₙ = e^(n+3−(1/2)ⁿ)."
                ),
                finalAnswer = "uₙ = e^(1 + (1/2)ⁿ)، lim uₙ = e."
            ),
            MathExercise(
                id = "sq_ex7",
                unitId = "bac_sequences",
                title = "تطبيق مالي وفوائد مركّبة (تسيير واقتصاد)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "خاص بالتسيير",
                streams = setOf(BacStream.GEST, BacStream.SCI),
                statement = "يودع شخص مبلغ 100000 دج بفائدة مركّبة سنوية نسبتها 5%. ليكن Cₙ الرصيد بعد n سنة.",
                formulaDisplay = "C₀ = 100000  |  Cₙ₊₁ = 1.05 · Cₙ",
                subQuestions = listOf(
                    "ما طبيعة المتتالية (Cₙ)؟ واكتب Cₙ بدلالة n.",
                    "احسب الرصيد بعد 4 سنوات (قرّب للوحدة).",
                    "بعد كم سنة يتجاوز الرصيد 150000 دج؟"
                ),
                hints = listOf(
                    "استعمل ln لحل 1.05ⁿ > 1.5."
                ),
                solutionSteps = listOf(
                    "(Cₙ) هندسية أساسها q = 1.05 وحدها C₀ = 100000. إذن Cₙ = 100000 × (1.05)ⁿ.",
                    "C₄ = 100000 × (1.05)⁴ ≈ 121551 دج.",
                    "n·ln(1.05) > ln(1.5) ⇒ n > 0.4055 / 0.0488 ≈ 8.31 ⇒ بعد 9 سنوات."
                ),
                finalAnswer = "Cₙ = 100000·1.05ⁿ، يتجاوز 150000 دج بعد 9 سنوات."
            ),
            MathExercise(
                id = "sq_ex8",
                unitId = "bac_sequences",
                title = "مجموع كسور متداخلة (تلسكوبية)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "خدعة سحرية",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نريد حساب المجموع Sₙ = 1/(1×2) + 1/(2×3) + ... + 1/[n(n+1)] من أجل n ≥ 1.",
                formulaDisplay = "1 / [k(k+1)] = 1/k - 1/(k+1)",
                subQuestions = listOf(
                    "تحقّق من صحة المتطابقة أعلاه.",
                    "استنتج قيمة Sₙ بدلالة n ثم احسب lim Sₙ."
                ),
                hints = listOf(
                    "اكتب الحدود الأربعة الأولى ولاحظ كيف يأكل كل حد اللي بعده!"
                ),
                solutionSteps = listOf(
                    "1/k − 1/(k+1) = (k+1−k)/[k(k+1)] = 1/[k(k+1)].",
                    "Sₙ = (1−1/2) + (1/2−1/3) + ... + (1/n − 1/(n+1)) = 1 − 1/(n+1) = n/(n+1). والنهاية lim Sₙ = 1."
                ),
                finalAnswer = "Sₙ = n / (n+1)  |  lim Sₙ = 1.",
                funnyEncouragement = "الحدود الوسطية تتصادم وتختفي واحد بواحد — أجمل خدعة في المتتاليات!"
            ),
            MathExercise(
                id = "sq_ex9",
                unitId = "bac_sequences",
                title = "متتالية حسابية من حدّين (آداب ولغات)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "باك آداب 100%",
                streams = BacStream.LIT_AND_LANG,
                statement = "(uₙ) متتالية حسابية حيث u₂ = 7 و u₅ = 16.",
                formulaDisplay = "u₂ = 7   |   u₅ = 16",
                subQuestions = listOf(
                    "احسب الأساس r ثم الحد الأول u₀.",
                    "اكتب عبارة الحد العام uₙ بدلالة n.",
                    "احسب المجموع S = u₀ + u₁ + ... + u₁₀."
                ),
                hints = listOf("u₅ − u₂ = 3r!"),
                solutionSteps = listOf(
                    "16 − 7 = 3r ⇒ r = 3. و u₀ = u₂ − 2r = 7 − 6 = 1.",
                    "uₙ = 1 + 3n.",
                    "u₁₀ = 31. عدد الحدود = 11 ⇒ S = 11×(1+31)/2 = 11×16 = 176."
                ),
                finalAnswer = "r = 3, u₀ = 1, uₙ = 3n + 1, S = 176."
            ),
            MathExercise(
                id = "sq_ex10",
                unitId = "bac_sequences",
                title = "متتالية هندسية موجبة من الوسط الهندسي (آداب)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "باك آداب + لغات",
                streams = BacStream.LIT_AND_LANG,
                statement = "(vₙ) متتالية هندسية حدودها موجبة حيث v₁ = 6 و v₃ = 24.",
                formulaDisplay = "v₁ = 6   |   v₃ = 24",
                subQuestions = listOf(
                    "احسب الأساس q ثم الحد الأول v₀.",
                    "احسب المجموع S = v₀ + v₁ + v₂ + v₃ + v₄."
                ),
                hints = listOf("v₃ / v₁ = q²."),
                solutionSteps = listOf(
                    "q² = 24/6 = 4 وبما أن الحدود موجبة فإن q = 2. و v₀ = v₁/q = 3.",
                    "S = 3 × (2⁵ − 1)/(2 − 1) = 3 × 31 = 93."
                ),
                finalAnswer = "q = 2, v₀ = 3, S = 93."
            ),
            MathExercise(
                id = "sq_ex11",
                unitId = "bac_sequences",
                title = "إيجاد رتبة الحد الذي يساوي قيمة معينة",
                difficulty = ExerciseDifficulty.EASY,
                tag = "تطبيق سريع",
                streams = BacStream.LIT_AND_LANG,
                statement = "(uₙ) متتالية حسابية حدّها الأول u₀ = −5 وأساسها r = 4.",
                formulaDisplay = "uₙ = 4n - 5   |   هل 2023 حد؟",
                subQuestions = listOf(
                    "تحقّق أن uₙ = 4n − 5.",
                    "بيّن أن العدد 2023 حد من حدود المتتالية وحدّد رتبته."
                ),
                hints = listOf("حل المعادلة 4n − 5 = 2023 وتحقّق أن n عدد طبيعي."),
                solutionSteps = listOf(
                    "uₙ = u₀ + n·r = −5 + 4n = 4n − 5.",
                    "4n − 5 = 2023 ⇔ 4n = 2028 ⇔ n = 507 ∈ ℕ ⇒ نعم، وهو الحد رقم 508 (لأن البداية من u₀)."
                ),
                finalAnswer = "n = 507 (الحد رقم 508)."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("sq_q1", "bac_sequences", "متتالية حسابية u₀ = 2 و r = 3، ما قيمة u₅؟", "", listOf("15", "17", "20", "12"), 1, "u₅ = 2 + 5×3 = 17."),
            MathQuizQuestion("sq_q2", "bac_sequences", "عدد الحدود من u₀ إلى u₁₂ هو:", "", listOf("11", "12", "13", "14"), 2, "12 − 0 + 1 = 13 حداً!", funnyWrong = "أوعك تنسى الـ +1! u₀ راه حد محسوب معاهم."),
            MathQuizQuestion("sq_q3", "bac_sequences", "متتالية هندسية تتقارب نحو 0 إذا كان:", "", listOf("q > 1", "q < −1", "−1 < q < 1", "q = 1"), 2, "الشرط: |q| < 1 أي −1 < q < 1."),
            MathQuizQuestion("sq_q4", "bac_sequences", "إذا كانت a, b, c حدود متتابعة من متتالية حسابية فإن:", "", listOf("b² = ac", "2b = a + c", "b = ac", "a+b=c"), 1, "خاصية الوسط الحسابي: a + c = 2b."),
            MathQuizQuestion("sq_q5", "bac_sequences", "إذا كانت a, b, c حدود متتابعة من متتالية هندسية فإن:", "", listOf("2b = a+c", "b² = ac", "b = a/c", "a²+c²=b²"), 1, "خاصية الوسط الهندسي: b² = a·c."),
            MathQuizQuestion("sq_q6", "bac_sequences", "ما نهاية (3/4)ⁿ عندما n → +∞؟", "", listOf("+∞", "1", "3/4", "0"), 3, "بما أن 0 < 3/4 < 1 فالنهاية 0."),
            MathQuizQuestion("sq_q7", "bac_sequences", "ما نهاية (5/4)ⁿ عندما n → +∞؟", "", listOf("0", "1", "+∞", "5/4"), 2, "بما أن 5/4 > 1 فالنهاية +∞."),
            MathQuizQuestion("sq_q8", "bac_sequences", "إذا كانت uₙ متزايدة ومحدودة من الأعلى فهي:", "", listOf("متباعدة", "متقاربة", "هندسية", "سالبة"), 1, "مبرهنة التقارب الأساسية."),
            MathQuizQuestion("sq_q9", "bac_sequences", "متتالية uₙ₊₁ − uₙ = −2 هي:", "", listOf("هندسية", "حسابية متناقصة", "حسابية متزايدة", "ثابتة"), 1, "الفرق ثابت (−2 < 0) فهي حسابية متناقصة."),
            MathQuizQuestion("sq_q10", "bac_sequences", "مجموع 1 + 2 + 3 + ... + n يساوي:", "", listOf("n(n−1)/2", "n(n+1)/2", "n²", "2n+1"), 1, "قانون غوص الشهير لمجموع الأعداد الطبيعية الأولى."),
            MathQuizQuestion("sq_q11", "bac_sequences", "قيمة (−1)ⁿ عند n → +∞:", "", listOf("تؤول إلى 1", "تؤول إلى −1", "تؤول إلى 0", "ليس لها نهاية"), 3, "تتأرجح بين +1 و −1 دوماً ولا تستقر."),
            MathQuizQuestion("sq_q12", "bac_sequences", "إذا كانت uₙ₊₁ = (1/2)uₙ + 3، فإن نهاية uₙ (إن وُجدت) هي:", "", listOf("3", "6", "1.5", "0"), 1, "l = 0.5l + 3 ⇒ 0.5l = 3 ⇒ l = 6."),
            MathQuizQuestion("sq_q13", "bac_sequences", "في متتالية هندسية u₂ = 12 و q = 2، قيمة u₀ هي:", "", listOf("6", "3", "24", "4"), 1, "u₀ = u₂ / q² = 12 / 4 = 3."),
            MathQuizQuestion("sq_q14", "bac_sequences", "إذا كانت vₙ = uₙ + 2 هندسية أساسها 3، فـ vₙ بدلالة v₀ هي:", "", listOf("v₀ + 3n", "v₀ · 3ⁿ", "3 · v₀ⁿ", "v₀ / 3ⁿ"), 1, "الحد العام للمتتالية الهندسية vₙ = v₀·qⁿ."),
            MathQuizQuestion("sq_q15", "bac_sequences", "متى تكون المتتالية (uₙ) ثابتة؟", "", listOf("uₙ₊₁ = uₙ", "uₙ₊₁ = −uₙ", "uₙ > 0", "lim uₙ = 0"), 0, "كل حد يساوي الذي قبله."),
            MathQuizQuestion("sq_q16", "bac_sequences", "مجموع 1 + 1/2 + 1/4 + ... + (1/2)ⁿ يؤول إلى:", "", listOf("1", "2", "+∞", "1.5"), 1, "1 / (1 − 1/2) = 2."),
            MathQuizQuestion("sq_q17", "bac_sequences", "في المتتالية uₙ = n² − 1، قيمة u₄ هي:", "", listOf("15", "16", "7", "17"), 0, "4² − 1 = 15."),
            MathQuizQuestion("sq_q18", "bac_sequences", "متتاليتان متجاورتان (uₙ) و (vₙ) لهما:", "", listOf("نهايتان مختلفتان", "نفس النهاية", "نهاية ±∞", "أساس واحد"), 1, "المتجاورتان تتقاربان نحو نفس النهاية الحقيقية.")
        ),
        formulas = listOf(
            MathFormulaCard("sq_f1", "bac_sequences", "حسابية", "الحد العام", "uₙ = uₚ + (n − p)r", "فرق الدليلين × الأساس r"),
            MathFormulaCard("sq_f2", "bac_sequences", "حسابية", "مجموع الحدود", "S = [(الأخير−الأول+1)/2]·(u_أول + u_أخير)", "لا تنسى +1 في عدد الحدود!"),
            MathFormulaCard("sq_f3", "bac_sequences", "هندسية", "الحد العام", "uₙ = uₚ · q^(n−p)", "الأساس مرفوع لفرق الدليلين"),
            MathFormulaCard("sq_f4", "bac_sequences", "هندسية", "مجموع الحدود", "S = u₀ · (1 − q^(عدد الحدود)) / (1 − q)", "صالحة من أجل q ≠ 1"),
            MathFormulaCard("sq_f5", "bac_sequences", "أوساط", "الوسط الحسابي والهندسي", "حسابي: 2b=a+c  |  هندسي: b²=ac", "ثنائي سريع لحل مسائل إيجاد الحدود"),
            MathFormulaCard("sq_f6", "bac_sequences", "تقارب", "الحدّ المتقارب", "−1 < q < 1 ⇒ lim qⁿ = 0", "قوة عدد أصغر من 1 تذوب إلى الصفر"),
            MathFormulaCard("sq_f7", "bac_sequences", "تراجع", "نقطة الثبات α", "uₙ₊₁ = auₙ + b ⇒ α = b/(1−a)", "هادي اللي تطرحها في vₙ = uₙ − α!"),
            MathFormulaCard("sq_f8", "bac_sequences", "مجاميع", "مجموع الأعداد الأولى", "1 + 2 + ... + n = n(n+1)/2", "قانون غوص السحري")
        )
    )
}
