package com.example.teacher

object BacMathSpaceAndDiffUnit {
    val unit = MathUnit(
        id = "bac_space_diff",
        order = 8,
        title = "الهندسة في الفضاء، التفاضلية والإحصاء",
        shortTitle = "فضاء • تفاضل • إحصاء",
        subtitle = "الجداء السلمي في الفضاء، المستوي والمستقيم، y'=ay+b، والانحدار الخطي (تسيير)",
        accentHex = 0xFF0D9488,
        accentDarkHex = 0xFF0F766E,
        symbolBadge = "3D•y'",
        estimatedMinutes = 70,
        streams = BacStream.SCIENTIFIC_AND_GEST,
        funIntro = "الختام مسك! دروس قصيرة ونقاطها جاهزة في الجيب: المعادلة التفاضلية تتحل في سطرين، الفضاء معادلاته خطية، والإحصاء للتسيير أحلى نقطة مضمونة!",
        lessons = listOf(
            MathLessonStep(
                id = "sd_l1",
                title = "الجداء السلمي في الفضاء ومعادلة المستوي",
                body = "في معلم متعامد ومتجانس: u⃗(x,y,z)·v⃗(x',y',z') = xx' + yy' + zz'. شعاعان متعامدان ⇔ جداءهما السلمي 0. كل مستوٍ (P) له شعاع ناظمي n⃗(a,b,c) ≠ 0⃗ ومعادلته الديكارتية ax + by + cz + d = 0.",
                formula = "u⃗·v⃗ = xx' + yy' + zz'  |  (P) : ax + by + cz + d = 0",
                funnyTip = "الشعاع الناظمي n⃗ هو 'الشرطي' الواقف عمودي على المستوي! معادلة المستوي تفضحلك إحداثياته مباشرة: معاملات x, y, z.",
                commonTrap = "لا تنسَ أن d نجدها بتعويض نقطة A ∈ (P) في ax+by+cz+d=0 (وليس بضرب a·x_A فقط!).",
                quickExample = "مستوٍ يشمل A(1,0,2) وناظمي n⃗(2,−1,3): 2(x−1) − 1(y−0) + 3(z−2) = 0 ⇒ 2x − y + 3z − 8 = 0.",
                checkQuestion = "ما الشعاع الناظمي للمستوي (P): 3x − y + 5z − 2 = 0 ؟",
                checkOptions = listOf("(3, -1, 5)", "(3, 1, 5)", "(3, -1, -2)", "(-3, 1, 5)"),
                checkCorrectIndex = 0,
                checkExplanation = "معاملات x, y, z بالترتيب: a=3, b=−1, c=5."
            ),
            MathLessonStep(
                id = "sd_l2",
                title = "المسافة بين نقطة ومستوٍ ومعادلة سطح الكرة",
                body = "المسافة بين نقطة M₀(x₀,y₀,z₀) ومستوٍ (P): ax+by+cz+d=0 هي d(M₀,P) = |ax₀+by₀+cz₀+d| / √(a²+b²+c²). وسطوح الكرة التي مركزها Ω(x₀,y₀,z₀) ونصف قطرها R معادلتها (x−x₀)² + (y−y₀)² + (z−z₀)² = R². يكون (P) مماساً للكرة ⇔ d(Ω,P) = R.",
                formula = "d(M₀,P) = |ax₀+by₀+cz₀+d| / √(a²+b²+c²)  |  (x-x₀)²+(y-y₀)²+(z-z₀)² = R²",
                funnyTip = "القيمة المطلقة في البسط مهمة جداً لأن المسافة عمرها ما تكون سالبة!",
                commonTrap = "لإيجاد تقاطع كرة ومستوٍ: إذا d(Ω,P) < R فالتقاطع دائرة نصف قطرها r = √(R² − d²) (فيثاغورس!).",
                quickExample = "المسافة بين O(0,0,0) والمستوي 2x − y + 2z − 6 = 0 هي |−6|/√(4+1+4) = 6/3 = 2.",
                checkQuestion = "ما مركز ونصف قطر سطح الكرة (x−1)² + (y+2)² + z² = 9 ؟",
                checkOptions = listOf("Ω(1, -2, 0) و R = 3", "Ω(-1, 2, 0) و R = 3", "Ω(1, -2, 0) و R = 9", "Ω(1, 2, 0) و R = 3"),
                checkCorrectIndex = 0,
                checkExplanation = "نعكس إشارة الأعداد داخل الأقواس، و R = √9 = 3."
            ),
            MathLessonStep(
                id = "sd_l3",
                title = "التمثيل الوسيطي لمستقيم في الفضاء وتقاطعه مع مستوٍ",
                body = "المستقيم (Δ) المار بـ A(x₀,y₀,z₀) وشعاع توجيهه u⃗(α,β,γ) تمثيله الوسيطي: x = x₀ + αt، y = y₀ + βt، z = z₀ + γt (t ∈ ℝ). لإيجاد نقطة تقاطعه مع مستوٍ (P)، نعوّض x, y, z بدلالة t داخل معادلة المستوي ونحلها لإيجاد t، ثم نعيد التعويض.",
                formula = "x = x₀ + αt ,  y = y₀ + βt ,  z = z₀ + γt   (t ∈ ℝ)",
                funnyTip = "الوسيط t مثل زر تشغيل الفيديو: كل ما تغير t تتحرك النقطة على طول المستقيم!",
                commonTrap = "إذا وجدت معادلة مثل 0·t = 5 فلا تقاطع (المستقيم يوازي المستوي تماماً).",
                quickExample = "مستقيم (x=1+t, y=2t, z=1−t) و (P): x+y+z=4 ⇒ (1+t)+2t+(1−t)=4 ⇒ 2t=2 ⇒ t=1 ⇒ النقطة (2,2,0).",
                checkQuestion = "أي شعاع توجيه للمستقيم: x = 2 − 3t , y = t , z = 4 + 5t ؟",
                checkOptions = listOf("(-3, 1, 5)", "(2, 0, 4)", "(3, 1, 5)", "(-3, 0, 5)"),
                checkCorrectIndex = 0,
                checkExplanation = "معاملات الوسيط t هي (−3, 1, 5)."
            ),
            MathLessonStep(
                id = "sd_l4",
                title = "المعادلات التفاضلية y' = ay + b (نقطة سهلة!)",
                body = "الحل العام للمعادلة التفاضلية y' = ay (a ≠ 0) هو y(x) = C·e^(ax) حيث C ∈ ℝ. وللمعادلة y' = ay + b (a ≠ 0) الحل العام هو y(x) = C·e^(ax) − b/a. وإيجاد قيمة C يتم فوراً باستعمال الشرط الابتدائي y(x₀) = y₀.",
                formula = "y' = ay + b  ⇒  y(x) = C·e^(ax) - b/a   (C ∈ ℝ)",
                funnyTip = "تحقّق من الحل دائماً بالاشتقاق! إذا اشتقّيت y وخرجت لك ay + b فأنت ضمنت العلامة الكاملة!",
                commonTrap = "انتبه لإشارة −b/a! إذا كانت y' = 2y − 6 فإن b = −6 إذن −b/a = +3 (أي y = Ce^(2x) + 3).",
                quickExample = "حل y' = 3y − 6 مع y(0) = 5: y = Ce^(3x) + 2. y(0)=5 ⇒ C+2=5 ⇒ C=3 ⇒ y = 3e^(3x) + 2.",
                checkQuestion = "ما الحل العام للمعادلة التفاضلية y' = −2y + 4 ؟",
                checkOptions = listOf("y = C·e^(-2x) + 2", "y = C·e^(-2x) - 2", "y = C·e^(2x) + 2", "y = C·e^(-2x) + 4"),
                checkCorrectIndex = 0,
                checkExplanation = "−b/a = −4/(−2) = +2 ⇒ y = C·e^(-2x) + 2."
            ),
            MathLessonStep(
                id = "sd_l5",
                title = "الإحصاء والانحدار الخطي (خاص بشعبة تسيير واقتصاد)",
                body = "لسلسلة إحصائية مزدوجة (xᵢ, yᵢ): النقطة المتوسطة G(x̄, ȳ) حيث x̄ = Σxᵢ/N و ȳ = Σyᵢ/N. معادلة مستقيم الانحدار بالمربعات الصغرى y = ax + b حيث a = Cov(X,Y) / V(X) = [Σ(xᵢ−x̄)(yᵢ−ȳ)] / [Σ(xᵢ−x̄)²] و b = ȳ − a·x̄ (يمر حتماً بالنقطة G!).",
                formula = "y = ax + b  |  a = Cov(X,Y) / V(X)  |  b = ȳ - a·x̄",
                funnyTip = "مستقيم الانحدار عنده صديقة وفية ديما يجوز عليها: النقطة المتوسطة G(x̄, ȳ)!",
                commonTrap = "إذا طُلب منك التقدير لقيمة x كبيرة خارج الجدول، عوض في معادلة المستقيم y = ax + b وقرّب كما يطلب السؤال.",
                quickExample = "إذا x̄ = 4، ȳ = 10، و a = 2 ⇒ b = 10 − 2(4) = 2 ⇒ مستقيم الانحدار y = 2x + 2.",
                checkQuestion = "يمر مستقيم الانحدار بالمربعات الصغرى y = ax + b حتماً بـ:",
                checkOptions = listOf("النقطة المتوسطة G(x̄, ȳ)", "المبدأ O(0, 0)", "النقطة (1, a)", "أول نقطة في الجدول"),
                checkCorrectIndex = 0,
                checkExplanation = "لأن b = ȳ − a·x̄ يعني ȳ = a·x̄ + b ⇒ G ∈ (D)."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "sd_ex1",
                unitId = "bac_space_diff",
                title = "معادلة مستوٍ من 3 نقط ومسافة نقطة عنه",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "هندسة في الفضاء",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "في الفضاء، نعتبر A(1,0,0)، B(0,2,0)، C(0,0,2) و D(2,2,2).",
                formulaDisplay = "A(1,0,0) | B(0,2,0) | C(0,0,2) | D(2,2,2)",
                subQuestions = listOf(
                    "تحقّق أن n⃗(2, 1, 1) عمودي على AB⃗ و AC⃗.",
                    "استنتج المعادلة الديكارتية للمستوي (ABC).",
                    "احسب المسافة بين D والمستوي (ABC)."
                ),
                hints = listOf("AB⃗(−1, 2, 0) و AC⃗(−1, 0, 2)."),
                solutionSteps = listOf(
                    "n⃗·AB⃗ = 2(−1)+1(2)+1(0) = 0، و n⃗·AC⃗ = 2(−1)+1(0)+1(2) = 0.",
                    "2(x−1) + 1(y) + 1(z) = 0 ⇒ (ABC): 2x + y + z − 2 = 0.",
                    "d(D, ABC) = |4 + 2 + 2 − 2| / √(4+1+1) = 6 / √6 = √6."
                ),
                finalAnswer = "(ABC): 2x + y + z − 2 = 0 | d = √6."
            ),
            MathExercise(
                id = "sd_ex2",
                unitId = "bac_space_diff",
                title = "تقاطع مستقيم ومستوٍ في الفضاء",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "سؤال كلاسيكي",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "المستقيم (Δ): x = 1 + t, y = −1 + 2t, z = 3 − t. والمستوي (P): 2x + y + z − 6 = 0.",
                formulaDisplay = "Δ ∩ P = ?",
                subQuestions = listOf(
                    "بيّن أن (Δ) يقطع (P) في نقطة وحيدة I.",
                    "عيّن إحداثيات النقطة I."
                ),
                hints = listOf("عوّض إحداثيات Δ في معادلة P لإيجاد t."),
                solutionSteps = listOf(
                    "2(1+t) + (−1+2t) + (3−t) − 6 = 0 ⇔ 3t − 2 = 0 ⇒ حل وحيد t = 2/3.",
                    "x = 1 + 2/3 = 5/3، y = −1 + 4/3 = 1/3، z = 3 − 2/3 = 7/3."
                ),
                finalAnswer = "I(5/3, 1/3, 7/3)."
            ),
            MathExercise(
                id = "sd_ex3",
                unitId = "bac_space_diff",
                title = "معادلة سطح كرة ومستوٍ مماس",
                difficulty = ExerciseDifficulty.HARD,
                tag = "بكالوريا علوم/رياضيات",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "(S) سطح كرة معادلته x² + y² + z² − 2x + 4y − 4 = 0.",
                formulaDisplay = "x² + y² + z² - 2x + 4y - 4 = 0",
                subQuestions = listOf(
                    "عيّن مركز Ω ونصف قطر R لسطح الكرة (S).",
                    "بيّن أن المستوي (P): x − 2y + 2z + 4 = 0 مماس للكرة (S)."
                ),
                hints = listOf("أكمل المربع: x²−2x = (x−1)²−1 و y²+4y = (y+2)²−4."),
                solutionSteps = listOf(
                    "(x−1)² + (y+2)² + z² = 4 + 1 + 4 = 9 ⇒ المركز Ω(1, −2, 0) ونصف القطر R = 3.",
                    "d(Ω, P) = |1 − 2(−2) + 0 + 4| / √(1+4+4) = |9| / 3 = 3 = R ⇒ (P) مماس للكرة (S)!"
                ),
                finalAnswer = "Ω(1,-2,0), R=3 | d(Ω,P) = 3 = R (مماس)."
            ),
            MathExercise(
                id = "sd_ex4",
                unitId = "bac_space_diff",
                title = "حل معادلة تفاضلية y' = ay + b بشرط ابتدائي",
                difficulty = ExerciseDifficulty.EASY,
                tag = "نقطة مضمونة",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر المعادلة التفاضلية (E): 2y' + y = 6.",
                formulaDisplay = "2y' + y = 6   |   y(0) = 10",
                subQuestions = listOf(
                    "اكتب (E) على الشكل y' = ay + b.",
                    "جد الحل العام للمعادلة (E).",
                    "جد الحل الخاص f الذي يحقق f(0) = 10."
                ),
                hints = listOf("اقسم كل المعادلة على 2 أولاً!"),
                solutionSteps = listOf(
                    "y' = −(1/2)y + 3 (a = −1/2, b = 3).",
                    "−b/a = −3 / (−1/2) = 6 ⇒ y(x) = C·e^(-x/2) + 6.",
                    "f(0) = C + 6 = 10 ⇒ C = 4 ⇒ f(x) = 4e^(-x/2) + 6."
                ),
                finalAnswer = "f(x) = 4e^(-x/2) + 6."
            ),
            MathExercise(
                id = "sd_ex5",
                unitId = "bac_space_diff",
                title = "معادلة تفاضلية بمحلول خاص دالة تآلفية",
                difficulty = ExerciseDifficulty.HARD,
                tag = "تقني + رياضيات",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر (E): y' − 2y = 4x.",
                formulaDisplay = "(E) : y' - 2y = 4x",
                subQuestions = listOf(
                    "عيّن عددين حقيقيين a و b بحيث g(x) = ax + b حل لـ (E).",
                    "بيّن أن f حل لـ (E) ⇔ (f − g) حل لـ y' = 2y.",
                    "استنتج الحل العام لـ (E)."
                ),
                hints = listOf("g'(x) = a ⇒ عوض a − 2(ax+b) = 4x."),
                solutionSteps = listOf(
                    "−2ax + (a − 2b) = 4x ⇒ −2a = 4 أي a = −2، و −2 − 2b = 0 أي b = −1. إذن g(x) = −2x − 1.",
                    "(f−g)' = f' − g' = (2f+4x) − (2g+4x) = 2(f−g).",
                    "f(x) − g(x) = C·e^(2x) ⇒ f(x) = C·e^(2x) − 2x − 1."
                ),
                finalAnswer = "f(x) = C·e^(2x) − 2x − 1 (C ∈ ℝ)."
            ),
            MathExercise(
                id = "sd_ex6",
                unitId = "bac_space_diff",
                title = "تطبيق فيزيائي: تفريغ مكثّفة أو تبريد كوب قهوة",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "فيزياء + رياضيات",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "تبرد قهوة درجة حرارتها θ(t) وفق المعادلة θ'(t) = −0.1(θ(t) − 20) مع θ(0) = 90°C.",
                formulaDisplay = "θ'(t) = -0.1θ(t) + 2   |   θ(0) = 90",
                subQuestions = listOf(
                    "جد عبارة θ(t) بدلالة t.",
                    "احسب lim(t→+∞) θ(t) وفسّرها فيزيائياً."
                ),
                hints = listOf("−b/a = −2/(−0.1) = 20."),
                solutionSteps = listOf(
                    "θ(t) = C·e^(-0.1t) + 20. مع θ(0)=90 ⇒ C = 70 ⇒ θ(t) = 70e^(-0.1t) + 20.",
                    "عند +∞: e^(-0.1t) → 0 ⇒ lim θ(t) = 20°C (درجة حرارة الغرفة!)."
                ),
                finalAnswer = "θ(t) = 70e^(-0.1t) + 20 | النهاية = 20°C."
            ),
            MathExercise(
                id = "sd_ex7",
                unitId = "bac_space_diff",
                title = "مسألة الإحصاء والانحدار الخطي (تسيير واقتصاد)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "باك تسيير 100%",
                streams = setOf(BacStream.GEST),
                statement = "يمثّل الجدول رقم الأعمال yᵢ (بالمليون) خلال السنة xᵢ: (1, 10)، (2, 13)، (3, 15)، (4, 18)، (5, 24).",
                formulaDisplay = "x = {1,2,3,4,5}  |  y = {10,13,15,18,24}",
                subQuestions = listOf(
                    "احسب إحداثيي النقطة المتوسطة G(x̄, ȳ).",
                    "احسب التباين V(X) والتغاير Cov(X,Y).",
                    "استنتج معادلة مستقيم الانحدار y = ax + b وقدّر رقم الأعمال في السنة x = 7."
                ),
                hints = listOf("x̄ = 3 و ȳ = 80/5 = 16."),
                solutionSteps = listOf(
                    "x̄ = 15/5 = 3، ȳ = (10+13+15+18+24)/5 = 16 ⇒ G(3, 16).",
                    "V(X) = [(−2)²+(−1)²+0²+1²+2²]/5 = 10/5 = 2. Cov(X,Y) = [(−2)(−6)+(−1)(−3)+0+(1)(2)+(2)(8)]/5 = (12+3+0+2+16)/5 = 33/5 = 6.6.",
                    "a = 6.6 / 2 = 3.3 | b = 16 − 3.3(3) = 6.1 ⇒ y = 3.3x + 6.1. عند x = 7: y = 23.1 + 6.1 = 29.2 مليون."
                ),
                finalAnswer = "G(3,16) | y = 3.3x + 6.1 | عند x=7: 29.2 مليون."
            ),
            MathExercise(
                id = "sd_ex8",
                unitId = "bac_space_diff",
                title = "مسافة وتقاطع مستويين في الفضاء",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "علوم + تقني",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر المستويين (P₁): x + y − z + 1 = 0 و (P₂): 2x − y + z − 4 = 0.",
                formulaDisplay = "P₁ : x+y-z+1=0  |  P₂ : 2x-y+z-4=0",
                subQuestions = listOf(
                    "بيّن أن المستويين متقاطعان.",
                    "جد التمثيل الوسيطي لمستقيم تقاطعهما (Δ)."
                ),
                hints = listOf("الناظميان n₁(1,1,−1) و n₂(2,−1,1) غير مرتبطين خطياً. اجمع المعادلتين!"),
                solutionSteps = listOf(
                    "2/1 ≠ −1/1 ⇒ غير متوازيين ⇒ متقاطعان وفق مستقيم (Δ).",
                    "بجمع المعادلتين: 3x − 3 = 0 ⇒ x = 1. نضع z = t ⇒ y = t − 2. إذن Δ: (x=1, y=−2+t, z=t)."
                ),
                finalAnswer = "متقاطعان وفق Δ: x=1, y=−2+t, z=t (t ∈ ℝ)."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("sd_q1", "bac_space_diff", "ما الجداء السلمي للشعاعين u(2,−1,3) و v(1,4,2)؟", "", listOf("4", "12", "-2", "6"), 0, "2(1) + (−1)(4) + 3(2) = 2 − 4 + 6 = 4.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q2", "bac_space_diff", "شعاعان متعامدان في الفضاء إذا وفقط إذا كان جداءهما السلمي:", "", listOf("0", "1", "-1", "2"), 0, "cos(90°) = 0 ⇒ u⃗·v⃗ = 0.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q3", "bac_space_diff", "الشعاع الناظمي للمستوي 2x − 3z + 5 = 0 هو:", "", listOf("(2, 0, -3)", "(2, -3, 5)", "(2, -3, 0)", "(0, 2, -3)"), 0, "معامل y معدوم (=0)!", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q4", "bac_space_diff", "المسافة بين المبدأ O و المستوي x + 2y + 2z − 9 = 0 هي:", "", listOf("3", "9", "1", "√9/2"), 0, "|−9| / √(1+4+4) = 9/3 = 3.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q5", "bac_space_diff", "سطح الكرة x² + y² + z² = 25 مركزه O ونصف قطره:", "", listOf("5", "25", "√5", "10"), 0, "R = √25 = 5.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q6", "bac_space_diff", "ما الحل العام للمعادلة y' = 5y ؟", "", listOf("C·e^(5x)", "5e^x + C", "C·e^(-5x)", "5x + C"), 0, "القاعدة الأساسية لـ y' = ay.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q7", "bac_space_diff", "ما الحل العام للمعادلة y' = 2y − 6 ؟", "", listOf("C·e^(2x) + 3", "C·e^(2x) - 3", "C·e^(2x) + 6", "C·e^(-2x) + 3"), 0, "−b/a = −(−6)/2 = +3.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q8", "bac_space_diff", "ما الحل الخاص لـ y' = 3y بحيث y(0) = −2 ؟", "", listOf("-2e^(3x)", "2e^(3x)", "-2e^(-3x)", "e^(3x) - 3"), 0, "y(0) = C·e⁰ = C = −2.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q9", "bac_space_diff", "المستوى (P): z = 0 في الفضاء يمثّل:", "", listOf("المستوى (xOy)", "محور (Oz)", "النقطة O", "المستوى (xOz)"), 0, "جميع النقط التي ارتفاعها z = 0 تقع في (xOy).", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q10", "bac_space_diff", "المستويان x+y+z=1 و 2x+2y+2z=5:", "", listOf("متوازيان ومنفصلان", "منطبقان", "متعامدان", "متقاطعان وفق مستقيم"), 0, "نفس الناظمي (متناسبان) والثابت غير متناسب (5 ≠ 2).", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q11", "bac_space_diff", "في الإحصاء، يمر مستقيم الانحدار بالمربعات الصغرى حتماً بالنقطة:", "", listOf("G(x̄, ȳ)", "O(0, 0)", "(0, x̄)", "(ȳ, 0)"), 0, "النقطة المتوسطة G دائماً تقع على مستقيم الانحدار.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("sd_q12", "bac_space_diff", "معامل التوجيه a في مستقيم الانحدار y = ax + b يساوي:", "", listOf("Cov(X,Y) / V(X)", "V(X) / Cov(X,Y)", "x̄ / ȳ", "ȳ - ax̄"), 0, "القانون الرسمي للانحدار الخطي.", streams = setOf(BacStream.GEST)),
            MathQuizQuestion("sd_q13", "bac_space_diff", "إذا كان مستقيم يوازي مستوياً فإن u⃗·n⃗ =", "", listOf("0", "1", "-1", "2"), 0, "شعاع التوجيه يكون عمودياً على الشعاع الناظمي للمستوي!", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q14", "bac_space_diff", "الدالة y(x) = 3e^(-x) + 4 هي حل للمعادلة:", "", listOf("y' + y = 4", "y' - y = 4", "y' + y = -4", "y' = 4y"), 0, "y' = −3e^(-x) ⇒ y' + y = 4!", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q15", "bac_space_diff", "إذا كان d(Ω, P) < R، فتقاطع الكرة (Ω,R) والمستوي (P) هو:", "", listOf("دائرة نصف قطرها √(R²-d²)", "نقطة وحيدة", "مجموعة خالية", "كرة أصغر"), 0, "دائرة نصف قطرها من فيثاغورس r = √(R² − d²).", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("sd_q16", "bac_space_diff", "إذا كان Cov(X,Y) > 0 فالميل a في مستقيم الانحدار يكون:", "", listOf("موجباً (تطور تصاعدي)", "سالباً", "معدوماً", "غير معرّف"), 0, "لأن V(X) > 0 دائماً فإشارة a هي إشارة التغاير.", streams = setOf(BacStream.GEST))
        ),
        formulas = listOf(
            MathFormulaCard("sd_f1", "bac_space_diff", "فضاء", "الجداء السلمي", "u⃗·v⃗ = xx' + yy' + zz'", "التعامد ⇔ الجداء السلمي = 0.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("sd_f2", "bac_space_diff", "فضاء", "معادلة المستوي", "ax + by + cz + d = 0  (n⃗(a,b,c))", "معاملات x, y, z هي الناظمي.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("sd_f3", "bac_space_diff", "فضاء", "المسافة نقطة-مستوٍ", "d = |ax₀+by₀+cz₀+d| / √(a²+b²+c²)", "القيمة المطلقة فوق، طويلة الناظمي تحت.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("sd_f4", "bac_space_diff", "فضاء", "سطح الكرة", "(x-x₀)²+(y-y₀)²+(z-z₀)² = R²", "اعكس إشارات الداخل وخذ الجذر للخارج.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("sd_f5", "bac_space_diff", "تفاضلية", "المعادلة من الرتبة 1", "y' = ay + b ⇒ y = C·e^(ax) - b/a", "تحقّق دائماً باشتقاق الحل النهائي!", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("sd_f6", "bac_space_diff", "إحصاء", "النقطة المتوسطة", "G(x̄, ȳ)  |  x̄ = Σxᵢ/N", "مستقيم الانحدار يمر دائماً بـ G.", setOf(BacStream.GEST)),
            MathFormulaCard("sd_f7", "bac_space_diff", "إحصاء", "مستقيم الانحدار", "a = Cov(X,Y)/V(X)  |  b = ȳ - a·x̄", "المتغير التابع y = ax + b.", setOf(BacStream.GEST))
        )
    )
}
