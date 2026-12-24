package com.example.teacher

object BacMathArithmeticUnit {
    val unit = MathUnit(
        id = "bac_arithmetic",
        order = 7,
        title = "الحسابيات، الموافقات والقسمة في ℤ",
        shortTitle = "الموافقات و ℤ",
        subtitle = "القسمة الإقليدية، الموافقات ودورية البواقي، PGCD، بيزو، غوص، والمعادلات الديوفانتية",
        accentHex = 0xFFEA580C,
        accentDarkHex = 0xFFC2410C,
        symbolBadge = "≡ [n]",
        estimatedMinutes = 80,
        streams = setOf(BacStream.MATH, BacStream.TECH, BacStream.PHILO, BacStream.LANG),
        funIntro = "يا أصحاب آداب وفلسفة ولغات، ويا وحوش رياضيات وتقني رياضي! الموافقات هي رياضيات الساعة: 15:00 هي 3 مساءً بترديد 12! والله ممتعة كيما الألغاز!",
        lessons = listOf(
            MathLessonStep(
                id = "ar_l1",
                title = "القسمة الإقليدية في ℤ — شرط الباقي الذهبي",
                body = "لكل عدد صحيح a وعدد طبيعي غير معدوم b، يوجد زوج وحيد (q, r) من الأعداد الصحيحة بحيث a = b·q + r مع الشرط الصارم 0 ≤ r < b (الباقي دائماً موجب أو معدوم وأصغر تماماً من المقسوم عليه!).",
                formula = "a = b·q + r   مع   0 ≤ r < b",
                funnyTip = "الباقي سالب؟ ممنوع منعاً باتاً! زيدلو المقسوم عليه b حتى يولي بين 0 و b−1. مثلاً −2 mod 7؟ زيد 7 يعطيك 5!",
                commonTrap = "في قسمة −17 على 5: ليس q=−3 و r=−2! بل q=−4 و r=3 لأن −17 = 5×(−4) + 3 و 0 ≤ 3 < 5.",
                quickExample = "23 = 5×4 + 3 (باقي 3). و −23 = 5×(−5) + 2 (باقي 2).",
                checkQuestion = "ما باقي القسمة الإقليدية للعدد −13 على 5 ؟",
                checkOptions = listOf("2", "-3", "3", "4"),
                checkCorrectIndex = 0,
                checkExplanation = "−13 = 5×(−3) + 2، و 0 ≤ 2 < 5، إذن الباقي هو 2."
            ),
            MathLessonStep(
                id = "ar_l2",
                title = "الموافقات بترديد n (حساب الساعة!)",
                body = "نقول إن a ≡ b [n] إذا كان n يقسم (a − b)، أو ببساطة لهما نفس الباقي عند القسمة على n. وهي متوافقة مع الجمع والطرح والضرب والرفع إلى أس طبيعي: إذا a ≡ b [n] و c ≡ d [n] فإن a+c ≡ b+d، و a·c ≡ b·d، و aᵏ ≡ bᵏ [n].",
                formula = "a ≡ b [n] ⇔ n | (a - b)  |  aᵏ ≡ bᵏ [n]",
                funnyTip = "حيلة الباك الأسطورية: إذا كان العدد كبيراً قريب من مضاعف n، استبدله بـ −1! مثلاً 6 ≡ −1 [7]، ومنه 6²⁰²⁵ ≡ (−1)²⁰²⁵ = −1 ≡ 6 [7] في ثانيتين!",
                commonTrap = "احذر من القسمة في الموافقات! لا يمكنك اختزال c من ac ≡ bc [n] إلا إذا كان PGCD(c, n) = 1.",
                quickExample = "2026 ≡ 3 [7] لأن 2026 = 7×289 + 3.",
                checkQuestion = "إذا كان a ≡ 4 [7] و b ≡ 5 [7]، فما باقي قسمة a·b على 7 ؟",
                checkOptions = listOf("6", "20", "1", "2"),
                checkCorrectIndex = 0,
                checkExplanation = "a·b ≡ 4×5 = 20 [7]، و 20 = 7×2 + 6، إذن الباقي 6."
            ),
            MathLessonStep(
                id = "ar_l3",
                title = "دورية بواقي القوى aⁿ [m] (أضمن تمرين في الباك!)",
                body = "لحساب باقي aⁿ على m، نحسب a⁰, a¹, a², a³... بترديد m حتى نجد أول أس p > 0 يحقق aᵖ ≡ 1 [m]. عندها البواقي تدور بدور p! نحلل n = p·k + r فيكون aⁿ ≡ aʳ [m]. هذا يعطيك 100% من أسئلة 'بيّن أن A يقبل القسمة على m'.",
                formula = "إذا aᵖ ≡ 1 [m]  فإن  a^(pk + r) ≡ aʳ [m]",
                funnyTip = "بمجرد تشوف الـ 1 ظهر، وقف الحساب وارقص! الدورية لقيتها وخلاص!",
                commonTrap = "احذر أن تبدأ من n=0 وتنسى أن الدور هو أصغر p ≥ 1 يعطي 1 (وليس r نفسه).",
                quickExample = "بواقي 3ⁿ mod 5: 3⁰≡1، 3¹≡3، 3²≡4، 3³≡2، 3⁴≡1 ⇒ الدور 4. مثلاً 3²⁰²⁶ = 3^(4×506+2) ≡ 3² = 9 ≡ 4 [5].",
                checkQuestion = "ما باقي قسمة 2¹⁰⁰ على 3 ؟",
                checkOptions = listOf("1", "2", "0", "3"),
                checkCorrectIndex = 0,
                checkExplanation = "2 ≡ −1 [3] ⇒ 2¹⁰⁰ ≡ (−1)¹⁰⁰ = 1 [3]!"
            ),
            MathLessonStep(
                id = "ar_l4",
                title = "القاسم المشترك الأكبر PGCD وخوارزمية إقليدس",
                body = "خوارزمية إقليدس تعتمد على الخاصية PGCD(a, b) = PGCD(b, r) حيث r باقي قسمة a على b. نكرر القسمة حتى نصل إلى باقٍ معدوم: آخر باقٍ غير معدوم هو PGCD(a, b). ونقول عن a و b إنهما أوليان فيما بينهما إذا كان PGCD(a, b) = 1. وتوجد العلاقة PGCD(a,b)·PPCM(a,b) = |a·b|.",
                formula = "PGCD(a, b) = PGCD(b, r)  |  PGCD(a,b) × PPCM(a,b) = |a·b|",
                funnyTip = "في إقليدس: انظر دائماً لآخر رقم قبل الصفر، هذاك هو البطل PGCD!",
                commonTrap = "عددان أوليان فيما بينهما (مثل 8 و 9) لا يعني بالضرورة أنهما عددان أوليان!",
                quickExample = "PGCD(48, 18): 48=18×2+12، 18=12×1+6، 12=6×2+0 ⇒ PGCD = 6.",
                checkQuestion = "إذا كان PGCD(a, b) = 4 و PPCM(a, b) = 24 و a = 8، فما قيمة b ؟",
                checkOptions = listOf("12", "6", "16", "24"),
                checkCorrectIndex = 0,
                checkExplanation = "a·b = 4 × 24 = 96 ⇒ b = 96 / 8 = 12."
            ),
            MathLessonStep(
                id = "ar_l5",
                title = "مبرهنتا بيزو وغوص والمعادلة الديوفانتية ax + by = c",
                body = "بيزو: PGCD(a,b)=1 ⇔ يوجد صحيحان u,v بحيث au + bv = 1. غوص: إذا كان a يقسم bc و PGCD(a,b)=1 فإن a يقسم c. لحل ax + by = c في ℤ²: 1) تحقّق أن PGCD(a,b) يقسم c، 2) اختزل إن أمكن، 3) جد حلاً خاصاً (x₀, y₀)، 4) اطرح المعادلتين وطبّق غوص لتجد الحل العام.",
                formula = "ax + by = c  ⇒  a(x - x₀) = -b(y - y₀)  ⇒  x = x₀ + bk, y = y₀ - ak",
                funnyTip = "غوص يقولك: إذا كان a حاصلاً في bc وهو متخاصم مع b (PGCD=1)، معناه أكيد راه في c!",
                commonTrap = "لا تنسَ أن تكتب k ∈ ℤ، وتتحقّق أنك اختزلت المعادلة أولاً بـ d = PGCD(a,b) قبل تطبيق غوص!",
                quickExample = "3x − 5y = 1: حل خاص (2,1). إذن 3(x−2) = 5(y−1). بما أن PGCD(3,5)=1 حسب غوص: x = 5k+2 و y = 3k+1 (k ∈ ℤ).",
                checkQuestion = "إذا كان 5x = 7y (مع x, y ∈ ℤ)، فما الاستنتاج الصحيح حسب غوص؟",
                checkOptions = listOf("x = 7k و y = 5k (k ∈ ℤ)", "x = 5k و y = 7k", "x = 7 و y = 5 فقط", "x + y = 12"),
                checkCorrectIndex = 0,
                checkExplanation = "PGCD(5,7) = 1، إذن 7 يقسم x (أي x=7k) وبالتعويض 5(7k)=7y ⇒ y=5k."
            ),
            MathLessonStep(
                id = "ar_l6",
                title = "الأعداد الأولية ونظام التعداد ذي الأساس b",
                body = "العدد الأولي p ≥ 2 يقبل قاسمين فقط (1 و p). لاختبار أولية n، نقسمه فقط على الأعداد الأولية p ≤ √n. كل عدد طبيعي n ≥ 2 يُحلل وحيداً إلى جداء عوامل أولية، وعدد قواسمه الموجبة هو جداء (الأس + 1). في نظام التعداد بأساس b: (a_k...a_1a_0)_b = Σ aᵢ·bⁱ.",
                formula = "N = p₁^α₁ · p₂^α₂ ⇒ عدد القواسم = (α₁+1)(α₂+1)",
                funnyTip = "تبي تحسب عدد قواسم 360؟ حلّل 360 = 2³ × 3² × 5¹، زيد 1 لكل أس واضرب: (3+1)(2+1)(1+1) = 24 قاسماً!",
                commonTrap = "العدد 1 ليس أولياً! أصغر عدد أولي هو 2 (وهو الوحيد الزوجي).",
                quickExample = "العدد 97: √97 ≈ 9.8، الأعداد الأولية ≤ 9 هي 2, 3, 5, 7. لا يقسمه أي منها ⇒ 97 أولي.",
                checkQuestion = "كم عدد القواسم الطبيعية للعدد 12 = 2² × 3¹ ؟",
                checkOptions = listOf("6", "4", "3", "5"),
                checkCorrectIndex = 0,
                checkExplanation = "(2+1)(1+1) = 3 × 2 = 6 قواسم: {1, 2, 3, 4, 6, 12}."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "ar_ex1",
                unitId = "bac_arithmetic",
                title = "تمرين الموافقات الذهبي — آداب وفلسفة + لغات",
                difficulty = ExerciseDifficulty.EASY,
                tag = "باك آداب 100%",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "نعتبر العددين a = 2025 و b = 2026.",
                formulaDisplay = "a = 2025  |  b = 2026  |  بترديد 7",
                subQuestions = listOf(
                    "عيّن باقي قسمة كل من a و b على 7.",
                    "استنتج باقي قسمة a + b و a·b على 7.",
                    "بيّن أن b³ + 1 يقبل القسمة على 7."
                ),
                hints = listOf("2025 = 7×289 + 2."),
                solutionSteps = listOf(
                    "2025 = 7×289 + 2 ⇒ a ≡ 2 [7]. إذن b = a+1 ≡ 3 [7].",
                    "a+b ≡ 2+3 = 5 [7]. و a·b ≡ 2×3 = 6 [7].",
                    "b³ + 1 ≡ 3³ + 1 = 27 + 1 = 28 ≡ 0 [7] ⇒ b³ + 1 يقبل القسمة على 7."
                ),
                finalAnswer = "a ≡ 2 [7] | b ≡ 3 [7] | a+b ≡ 5 [7] | a·b ≡ 6 [7] | b³ + 1 ≡ 0 [7]."
            ),
            MathExercise(
                id = "ar_ex2",
                unitId = "bac_arithmetic",
                title = "دورية بواقي 3ⁿ على 5 وبرهان قابلية القسمة",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "متكرر في كل الباكات",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "ادرس حسب قيم العدد الطبيعي n بواقي القسمة الإقليدية للعدد 3ⁿ على 5.",
                formulaDisplay = "3ⁿ mod 5  |  n ∈ ℕ",
                subQuestions = listOf(
                    "احسب 3⁰, 3¹, 3², 3³, 3⁴ بترديد 5 واستنتج الدور.",
                    "عيّن باقي قسمة 3²⁰²⁶ على 5.",
                    "بيّن أن العدد A = 3^(4n+2) + 3^(4n+3) − 1 يقبل القسمة على 5 لكل n ∈ ℕ."
                ),
                hints = listOf("3⁴ = 81 ≡ 1 [5] إذن الدور p = 4."),
                solutionSteps = listOf(
                    "3⁰≡1، 3¹≡3، 3²≡4، 3³≡2، 3⁴≡1 [5] ⇒ الدور هو 4.",
                    "2026 = 4×506 + 2 ⇒ 3²⁰²⁶ ≡ 3² = 9 ≡ 4 [5].",
                    "A ≡ 4 + 2 − 1 = 5 ≡ 0 [5] ⇒ A مضاعف لـ 5 لكل n ∈ ℕ!"
                ),
                finalAnswer = "الدور 4 | باقي 3²⁰²⁶ هو 4 | A ≡ 0 [5]."
            ),
            MathExercise(
                id = "ar_ex3",
                unitId = "bac_arithmetic",
                title = "حل معادلة موافقة x + 4 ≡ 1 [7] و 3x ≡ 2 [7]",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "آداب + رياضيات",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "عيّن الأعداد الطبيعية x التي تحقق:",
                formulaDisplay = "(1) x + 4 ≡ 1 [7]   |   (2) 3x ≡ 2 [7]",
                subQuestions = listOf(
                    "حل الموافقة (1).",
                    "اضرب طرفي (2) في عدد مناسب لتتخلص من 3 وحلّها."
                ),
                hints = listOf("3×5 = 15 ≡ 1 [7]! اضرب الطرفين في 5."),
                solutionSteps = listOf(
                    "(1): x ≡ 1 − 4 = −3 ≡ 4 [7] ⇒ x = 7k + 4 (k ∈ ℕ).",
                    "(2): نضرب في 5 (أولي مع 7): 15x ≡ 10 [7] ⇔ x ≡ 3 [7] ⇒ x = 7k + 3 (k ∈ ℕ)."
                ),
                finalAnswer = "(1) x = 7k + 4 | (2) x = 7k + 3 (k ∈ ℕ)."
            ),
            MathExercise(
                id = "ar_ex4",
                unitId = "bac_arithmetic",
                title = "إثبات أن عددين أوليان فيما بينهما (متعلق بـ n)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "رياضيات + تقني",
                streams = BacStream.MATH_TECH,
                statement = "من أجل كل عدد طبيعي n، نضع a = 2n + 3 و b = 3n + 4.",
                formulaDisplay = "a = 2n + 3  |  b = 3n + 4",
                subQuestions = listOf(
                    "جد عددين صحيحين α و β بحيث αa + βb = 1.",
                    "استنتج أن PGCD(a, b) = 1 لكل n ∈ ℕ."
                ),
                hints = listOf("أزل n! اضرب الأولى في 3 والثانية في −2."),
                solutionSteps = listOf(
                    "3a − 2b = 3(2n+3) − 2(3n+4) = 6n+9 − 6n−8 = 1.",
                    "حسب مبرهنة بيزو: بما أن 3a − 2b = 1 فإن a و b أوليان فيما بينهما أي PGCD(a,b) = 1."
                ),
                finalAnswer = "3a − 2b = 1 ⇒ PGCD(a, b) = 1."
            ),
            MathExercise(
                id = "ar_ex5",
                unitId = "bac_arithmetic",
                title = "معادلة ديوفانتية 7x − 5y = 1 (شعبة رياضيات/تقني)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "باك رياضيات",
                streams = BacStream.MATH_TECH,
                statement = "نعتبر المعادلة (E): 7x − 5y = 1 حيث (x, y) ∈ ℤ².",
                formulaDisplay = "(E) : 7x - 5y = 1",
                subQuestions = listOf(
                    "بيّن أن المعادلة (E) تقبل حلولاً ثم جد حلاً خاصاً (x₀, y₀).",
                    "حل المعادلة (E) في ℤ².",
                    "عيّن الحلول التي تحقق 0 < x < 20."
                ),
                hints = listOf("جرّب x₀ = 3: 7(3) − 5(4) = 21 − 20 = 1!"),
                solutionSteps = listOf(
                    "PGCD(7,5)=1 يقسم 1 ⇒ توجد حلول. الحل الخاص (3, 4).",
                    "بالطرح: 7(x−3) = 5(y−4). حسب غوص وبما أن PGCD(7,5)=1: x−3 = 5k و y−4 = 7k ⇒ S = {(5k+3, 7k+4) / k ∈ ℤ}.",
                    "0 < 5k+3 < 20 ⇔ −0.6 < k < 3.4 ⇒ k ∈ {0, 1, 2, 3}. الحلول: (3,4)، (8,11)، (13,18)، (18,25)."
                ),
                finalAnswer = "S = {(5k+3, 7k+4)} | وللشرط: 4 أزواج."
            ),
            MathExercise(
                id = "ar_ex6",
                unitId = "bac_arithmetic",
                title = "دورية 2ⁿ على 7 ومعرفة باقي عدد ضخم",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "آداب + رياضيات",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "ادرس بواقي 2ⁿ بترديد 7.",
                formulaDisplay = "2ⁿ mod 7",
                subQuestions = listOf(
                    "عيّن دور بواقي 2ⁿ بترديد 7.",
                    "عيّن باقي قسمة 2¹⁰⁰⁰ على 7.",
                    "عيّن قيم n التي تجعل 2ⁿ + 3 يقبل القسمة على 7."
                ),
                hints = listOf("2³ = 8 ≡ 1 [7]!"),
                solutionSteps = listOf(
                    "2⁰≡1، 2¹≡2، 2²≡4، 2³≡1 [7] ⇒ الدور هو 3.",
                    "1000 = 3×333 + 1 ⇒ 2¹⁰⁰⁰ ≡ 2¹ = 2 [7].",
                    "2ⁿ + 3 ≡ 0 [7] ⇔ 2ⁿ ≡ −3 ≡ 4 [7] ⇔ n = 3k + 2 (k ∈ ℕ)."
                ),
                finalAnswer = "الدور 3 | باقي 2¹⁰⁰⁰ هو 2 | n = 3k + 2."
            ),
            MathExercise(
                id = "ar_ex7",
                unitId = "bac_arithmetic",
                title = "البحث عن n بحيث (n + 11) يقسمه (n + 2)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "لغز ذكي",
                streams = BacStream.MATH_TECH,
                statement = "عيّن جميع الأعداد الطبيعية n التي تجعل الكسر (n + 11) / (n + 2) عدداً طبيعياً.",
                formulaDisplay = "(n + 11) / (n + 2) ∈ ℕ",
                subQuestions = listOf(
                    "اكتب n + 11 بدلالة n + 2.",
                    "استنتج قواسم العدد 9 ثم قيم n الممكنة."
                ),
                hints = listOf("n + 11 = (n + 2) + 9."),
                solutionSteps = listOf(
                    "(n+11)/(n+2) = 1 + 9/(n+2).",
                    "ليكون عدداً طبيعياً يجب أن يقسم (n+2) العدد 9. قواسم 9 الموجبة: {1, 3, 9}.",
                    "n+2 = 1 ⇒ n=−1 (مرفوض). n+2=3 ⇒ n=1. n+2=9 ⇒ n=7."
                ),
                finalAnswer = "n ∈ {1, 7}."
            ),
            MathExercise(
                id = "ar_ex8",
                unitId = "bac_arithmetic",
                title = "اختبار أولية عدد والتحليل + عدد القواسم",
                difficulty = ExerciseDifficulty.EASY,
                tag = "أساسيات",
                streams = BacStream.MATH_TECH,
                statement = "حلّل العدد 180 إلى جداء عوامل أولية ثم أوجد عدد قواسمه واختبر أولية 101.",
                formulaDisplay = "180 = ?  |  هل 101 أولي؟",
                subQuestions = listOf(
                    "حلّل 180 إلى جداء عوامل أولية.",
                    "احسب عدد قواسمه الموجبة.",
                    "بيّن أن 101 عدد أولي."
                ),
                hints = listOf("√101 ≈ 10.05 ⇒ جرّب القسمة على 2, 3, 5, 7 فقط."),
                solutionSteps = listOf(
                    "180 = 18 × 10 = (2×3²)(2×5) = 2² × 3² × 5¹.",
                    "عدد القواسم = (2+1)(2+1)(1+1) = 3×3×2 = 18 قاسماً.",
                    "101 لا يقبل القسمة على 2 ولا 3 (1+0+1=2) ولا 5 ولا 7 (101=7×14+3) ⇒ 101 أولي."
                ),
                finalAnswer = "180 = 2²·3²·5 | 18 قاسماً | 101 أولي."
            ),
            MathExercise(
                id = "ar_ex9",
                unitId = "bac_arithmetic",
                title = "قابلية قسمة عبارة جبرية بترديد 5 (آداب وفلسفة)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "باك آداب 100%",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "نعتبر العددين a = 1446 و b = 2024.",
                formulaDisplay = "a ≡ ? [5]   |   b ≡ ? [5]",
                subQuestions = listOf(
                    "عيّن باقي قسمة a و b على 5 (مباشرة من رقم الآحاد!).",
                    "استنتج أن a + b يقبل القسمة على 5."
                ),
                hints = listOf("باقي القسمة على 5 يعتمد فقط على رقم الآحاد!"),
                solutionSteps = listOf(
                    "1446 رقم آحاده 6 ⇒ a ≡ 1 [5]. و 2024 رقم آحاده 4 ⇒ b ≡ 4 [5].",
                    "a + b ≡ 1 + 4 = 5 ≡ 0 [5] ⇒ يقبل القسمة على 5!"
                ),
                finalAnswer = "a ≡ 1 [5], b ≡ 4 [5], a + b ≡ 0 [5]."
            ),
            MathExercise(
                id = "ar_ex10",
                unitId = "bac_arithmetic",
                title = "تطبيق الموافقات: في أي يوم يوافق الحدث؟",
                difficulty = ExerciseDifficulty.EASY,
                tag = "مسألة ممتعة",
                streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH),
                statement = "إذا كان يوم 1 جوان يصادف الأحد، نريد معرفة اليوم الموافق بعد 100 يوم.",
                formulaDisplay = "100 ≡ ? [7]",
                subQuestions = listOf(
                    "احسب باقي قسمة 100 على 7.",
                    "استنتج اليوم المطلوب بعد 100 يوم."
                ),
                hints = listOf("الأسبوع يدور بترديد 7!"),
                solutionSteps = listOf(
                    "100 = 7 × 14 + 2 ⇒ 100 ≡ 2 [7].",
                    "بعد يومين من الأحد هو الثلاثاء!"
                ),
                finalAnswer = "الباقي 2 ⇒ يوم الثلاثاء."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("ar_q1", "bac_arithmetic", "ما باقي قسمة 29 على 6 ؟", "", listOf("5", "4", "1", "6"), 0, "29 = 6×4 + 5.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q2", "bac_arithmetic", "ما باقي قسمة −1 على 7 ؟", "", listOf("6", "-1", "1", "0"), 0, "−1 = 7×(−1) + 6، الباقي دائماً موجب في [0, 6].", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q3", "bac_arithmetic", "متى نقول إن a ≡ b [n] ؟", "", listOf("إذا كان n يقسم (a - b)", "إذا كان a = b", "إذا كان a يقسم b", "إذا كان n = a+b"), 0, "التعريف الرسمي للموافقة بترديد n.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q4", "bac_arithmetic", "ما قيمة 4¹⁰⁰ بترديد 5 ؟", "4¹⁰⁰ mod 5 = ?", listOf("1", "4", "0", "2"), 0, "4 ≡ −1 [5] ⇒ (−1)¹⁰⁰ = 1.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q5", "bac_arithmetic", "ما قيمة 4¹⁰¹ بترديد 5 ؟", "4¹⁰¹ mod 5 = ?", listOf("4", "1", "3", "2"), 0, "4 ≡ −1 [5] ⇒ (−1)¹⁰¹ = −1 ≡ 4 [5].", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q6", "bac_arithmetic", "ما هو PGCD(24, 36) ؟", "", listOf("12", "6", "72", "4"), 0, "أكبر قاسم مشترك بين 24 و 36 هو 12.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q7", "bac_arithmetic", "ما هو دور بواقي 2ⁿ بترديد 3 ؟", "", listOf("2", "3", "1", "4"), 0, "2⁰≡1, 2¹≡2, 2²≡1 [3] ⇒ الدور 2.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q8", "bac_arithmetic", "ما هو أصغر عدد أولي؟", "", listOf("2", "1", "3", "0"), 0, "العدد 1 ليس أولياً! الأصغر هو 2.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q9", "bac_arithmetic", "المعادلة 6x + 9y = 5 في ℤ²:", "", listOf("ليس لها حلول", "لها حل وحيد", "لها ما لا نهاية من الحلول", "حلها (1, -1)"), 0, "PGCD(6,9) = 3 لا يقسم 5 ⇒ مستحيلة في ℤ².", streams = BacStream.MATH_TECH),
            MathQuizQuestion("ar_q10", "bac_arithmetic", "إذا كان PGCD(a, b) = 1 فإن a و b:", "", listOf("أوليان فيما بينهما", "كلاهما أولي", "متساويان", "زوجيان"), 0, "تعريف الأوليين فيما بينهما (مثل 8 و 15).", streams = BacStream.MATH_TECH),
            MathQuizQuestion("ar_q11", "bac_arithmetic", "إذا كان x ≡ 3 [5]، ما باقي x² + 1 على 5 ؟", "", listOf("0", "1", "2", "4"), 0, "3² + 1 = 10 ≡ 0 [5]!", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q12", "bac_arithmetic", "كم عدد قواسم 2³ × 5² ؟", "", listOf("12", "6", "5", "8"), 0, "(3+1)(2+1) = 4×3 = 12.", streams = BacStream.MATH_TECH),
            MathQuizQuestion("ar_q13", "bac_arithmetic", "قيمة 7²⁰²⁵ + 7²⁰²⁴ بترديد 7 تساوي:", "", listOf("0", "1", "2", "6"), 0, "كل قوة موجبة لـ 7 توافق 0 بترديد 7!", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q14", "bac_arithmetic", "إذا كان a ≡ 0 [n] فإن a:", "", listOf("مضاعف للعدد n", "أولي مع n", "أصغر من n", "عدد فردي"), 0, "الباقي 0 يعني n يقسم a.", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q15", "bac_arithmetic", "ما باقي 10ⁿ بترديد 9 لأي n ∈ ℕ ؟", "", listOf("1", "0", "9", "نصف n"), 0, "10 ≡ 1 [9] ⇒ 10ⁿ ≡ 1ⁿ = 1 [9] دائماً (وهي قاعدة قابلية القسمة على 9!).", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q16", "bac_arithmetic", "العدد 51 هو عدد:", "", listOf("مركّب (3×17)", "أولي", "مربّع تام", "زوجي"), 0, "5+1 = 6 يقبل القسمة على 3 ⇒ 51 = 3×17 (فخ مشهور!).", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q17", "bac_arithmetic", "إذا كان اليوم الإثنين، فبعد 100 يوم سيكون:", "", listOf("الأربعاء", "الثلاثاء", "الخميس", "الإثنين"), 0, "100 = 7×14 + 2 ⇒ يومان بعد الإثنين = الأربعاء!", streams = setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathQuizQuestion("ar_q18", "bac_arithmetic", "ما هي مبرهنة بيزو؟", "", listOf("PGCD(a,b)=1 ⇔ ∃u,v: au+bv=1", "a | bc ⇒ a | c", "a = bq + r", "n! = n(n-1)!"), 0, "معادلة au+bv=1 هي توقيع مبرهنة بيزو.", streams = BacStream.MATH_TECH)
        ),
        formulas = listOf(
            MathFormulaCard("ar_f1", "bac_arithmetic", "قسمة", "القسمة الإقليدية", "a = b·q + r   (0 ≤ r < b)", "الباقي ممنوع يكون سالباً أو أكبر من b.", setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathFormulaCard("ar_f2", "bac_arithmetic", "موافقات", "حيلة الـ −1", "إذا a ≡ n-1 [n] فإن a ≡ -1 [n]", "سهّل بيها كل الأسس الضخمة في ثانيتين!", setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathFormulaCard("ar_f3", "bac_arithmetic", "موافقات", "دورية البواقي", "aᵖ ≡ 1 [m] ⇒ a^(pk+r) ≡ aʳ [m]", "أول أس يعطي 1 هو الدور p.", setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathFormulaCard("ar_f4", "bac_arithmetic", "قواسم", "إقليدس والجداء", "PGCD(a,b)=PGCD(b,r)  |  PGCD×PPCM = |ab|", "آخر باقٍ غير معدوم = PGCD.", setOf(BacStream.PHILO, BacStream.LANG, BacStream.MATH, BacStream.TECH)),
            MathFormulaCard("ar_f5", "bac_arithmetic", "مبرهنات", "بيزو", "PGCD(a,b)=1 ⇔ ∃(u,v)∈ℤ²: au+bv=1", "إذا تخلّصت من n بـ αa+βb=1 فقد ربحت!", BacStream.MATH_TECH),
            MathFormulaCard("ar_f6", "bac_arithmetic", "مبرهنات", "غوص", "a | bc  و  PGCD(a,b)=1  ⇒  a | c", "متخاصم مع b؟ معناه قاعد في c!", BacStream.MATH_TECH),
            MathFormulaCard("ar_f7", "bac_arithmetic", "معادلات", "شرط الديوفانتية", "ax+by=c تقبل حلاً ⇔ PGCD(a,b) | c", "تحقّق من الشرط قبل ما تتعب روحك.", BacStream.MATH_TECH),
            MathFormulaCard("ar_f8", "bac_arithmetic", "أولية", "عدد القواسم", "N=p₁^α₁·p₂^α₂ ⇒ (α₁+1)(α₂+1)", "زيد 1 لكل أس واضربهم.", BacStream.MATH_TECH)
        )
    )
}
