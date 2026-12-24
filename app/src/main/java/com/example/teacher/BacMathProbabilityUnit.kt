package com.example.teacher

object BacMathProbabilityUnit {
    val unit = MathUnit(
        id = "bac_probability",
        order = 6,
        title = "الاحتمالات والعدّ والمتغيرات العشوائية",
        shortTitle = "الاحتمالات والعدّ",
        subtitle = "القوائم، الترتيبات، التوفيقات، شجرة الاحتمالات، الاستقلال، والأمل الرياضي",
        accentHex = 0xFFDB2777,
        accentDarkHex = 0xFF9D174D,
        symbolBadge = "P(A)",
        estimatedMinutes = 75,
        streams = BacStream.SCIENTIFIC_AND_GEST,
        funIntro = "الاحتمالات هي نقطة مضمونة في الباك بشرط تفهم جملة وحدة: هل السحب بالإرجاع؟ بدون إرجاع؟ ولا في آنٍ واحد؟ كي تفرّق بيناتهم تدي 4/4 ونتا تضحك!",
        lessons = listOf(
            MathLessonStep(
                id = "pr_l1",
                title = "أنواع السحب الثلاثة: القوائم، الترتيبات، التوفيقات",
                body = "لاختيار p عنصر من بين n عنصر: 1) في آنٍ واحد (لا ترتيب ولا تكرار) ← التوفيقة C(n,p) = n!/[p!(n−p)!]. 2) على التوالي بدون إرجاع (ترتيب مهم، لا تكرار) ← الترتيبة A(n,p) = n!/(n−p)!. 3) على التوالي بالإرجاع (ترتيب مهم مع تكرار) ← القائمة nᵖ.",
                formula = "في آنٍ واحد: C(n,p)  |  بدون إرجاع: A(n,p)  |  بالإرجاع: nᵖ",
                funnyTip = "الطريقة الجزائرية للفهم: 'في آنٍ واحد' = تخطف الكرات كامل في قبضة وحدة (توفيقة C). 'بدون إرجاع' = كل وحدة تخرج ما توليش (ترتيبة A). 'بالإرجاع' = تخرجها وتصور معها وترجعها للكيس (nᵖ)!",
                commonTrap = "إذا نسيت تضرب في عدد التبديلات (معامل الترتيب) في السحب على التوالي (مثلاً كرة حمراء وخضراء = حمراء ثم خضراء أو خضراء ثم حمراء، ×2!) يضيع نصف الحل.",
                quickExample = "سحب 3 كرات من كيس فيه 10 كرات: في آنٍ واحد C(10,3)=120 | بدون إرجاع A(10,3)=720 | بالإرجاع 10³=1000.",
                checkQuestion = "نسحب كرتين في آنٍ واحد من كيس به 5 كرات، كم عدد الحالات الممكنة؟",
                checkOptions = listOf("10", "20", "25", "12"),
                checkCorrectIndex = 0,
                checkExplanation = "في آنٍ واحد ⇒ توفيقة: C(5,2) = (5×4)/2 = 10."
            ),
            MathLessonStep(
                id = "pr_l2",
                title = "خصائص الاحتمال والحدث المعاكس",
                body = "لأي حادثتين A و B في تجربة متساوية الاحتمال: 0 ≤ P(A) ≤ 1، و P(A) = عدد الحالات الملائمة / عدد الحالات الكلية. احتمال الحادثة المعاكسة P(Ā) = 1 − P(A). واحتمال الاتحاد P(A ∪ B) = P(A) + P(B) − P(A ∩ B).",
                formula = "P(Ā) = 1 - P(A)  |  P(A ∪ B) = P(A) + P(B) - P(A ∩ B)",
                funnyTip = "كل ما تقرأ كلمة «على الأقل واحدة» في التمرين، اضحك وقول: أهلا بيك يا الحادثة المعاكسة 'ولا واحدة' = 1 − P(0)!",
                commonTrap = "لا تكتب P(A ∪ B) = P(A) + P(B) إلا إذا كانت الحادثتان غير متلائمتين (تقاطعهما ∅).",
                quickExample = "احتمال نجاحه 0.8 ⇒ احتمال عدم نجاحه 0.2. وإذا P(A)=0.5, P(B)=0.4, P(A∩B)=0.2 ⇒ P(A∪B)=0.7.",
                checkQuestion = "إذا كان P(A) = 0.6 و P(B) = 0.5 و P(A ∪ B) = 0.9، فما قيمة P(A ∩ B) ؟",
                checkOptions = listOf("0.2", "0.1", "0.3", "0.4"),
                checkCorrectIndex = 0,
                checkExplanation = "P(A∩B) = P(A)+P(B)−P(A∪B) = 0.6 + 0.5 − 0.9 = 0.2."
            ),
            MathLessonStep(
                id = "pr_l3",
                title = "الاحتمال الشرطي وشجرة الاحتمالات والاحتمالات الكلية",
                body = "احتمال وقوع B علماً أن A قد وقعت هو P_A(B) = P(A ∩ B) / P(A). في شجرة الاحتمالات: مجموع الفروع الخارجة من نفس العقدة يساوي 1، واحتمال المسار يساوي جداء احتمالات فروعه، واحتمال حادثة نهائية B يساوي مجموع احتمالات كل المسارات المؤدية إلى B (دستور الاحتمالات الكلية).",
                formula = "P_A(B) = P(A ∩ B) / P(A)  |  P(B) = P(A)·P_A(B) + P(Ā)·P_Ā(B)",
                funnyTip = "شجرة الاحتمالات مثل خريطة الطريق: اضرب وأنت تمشي في الغصن، واجمع كي تجمع الغصون!",
                commonTrap = "اقرأ السؤال بتركيز: 'علماً أن الكرة حمراء، ما احتمال أن تكون من الصندوق 1؟' هذا P_R(U₁) وليس P_U₁(R)!",
                quickExample = "صندوق A به احتمال 0.4 ونسبة نجاح 0.8، وصندوق B به احتمال 0.6 ونسبة نجاح 0.5 ⇒ احتمال النجاح الكلي = 0.4×0.8 + 0.6×0.5 = 0.62.",
                checkQuestion = "إذا كان P(A) = 0.5 و P_A(B) = 0.4، فما قيمة P(A ∩ B) ؟",
                checkOptions = listOf("0.2", "0.9", "0.8", "0.1"),
                checkCorrectIndex = 0,
                checkExplanation = "P(A∩B) = P(A)·P_A(B) = 0.5 × 0.4 = 0.2."
            ),
            MathLessonStep(
                id = "pr_l4",
                title = "الاستقلال (Indépendance) وتكرار التجارب",
                body = "تكون الحادثتان A و B مستقلتين إذا وفقط إذا كان P(A ∩ B) = P(A) × P(B) (أو P_A(B) = P(B)). انتبه: الاستقلال يختلف عن عدم التلاؤم! عدم التلاؤم يعني A ∩ B = ∅ (مستحيل يقعان معاً)، أما الاستقلال يعني وقوع أحدهما لا يؤثر في احتمال الآخر.",
                formula = "A و B مستقلتان ⇔ P(A ∩ B) = P(A) × P(B)",
                funnyTip = "رمية الزهر الأولى ما تعرفش واش طاح في الثانية — هادي هي الحوادث المستقلة!",
                commonTrap = "إذا كان P(A) > 0 و P(B) > 0 وحادثتان متنافيتان (P(A∩B)=0)، فهما غير مستقلتين أبداً!",
                quickExample = "إذا P(A)=0.4 و P(B)=0.5 ومستقلتان: P(A∩B) = 0.2 و P(A∪B) = 0.7.",
                checkQuestion = "P(A) = 0.3 و P(B) = 0.4، و P(A ∩ B) = 0.12. هل الحادثتان A و B:",
                checkOptions = listOf("مستقلتان", "متنافيتان", "متعاكستان", "غير مستقلتين"),
                checkCorrectIndex = 0,
                checkExplanation = "0.3 × 0.4 = 0.12 = P(A ∩ B) ⇒ مستقلتان تماماً."
            ),
            MathLessonStep(
                id = "pr_l5",
                title = "المتغير العشوائي: قانون الاحتمال، E(X)، V(X)، σ(X)",
                body = "المتغير العشوائي X يربط كل نتيجة بعدد حقيقي xᵢ باحتمال pᵢ بحيث Σpᵢ = 1 (تحقّق من ذلك دائماً!). الأمل الرياضي (المتوسط) E(X) = Σ xᵢ·pᵢ. التباين V(X) = Σ xᵢ²·pᵢ − [E(X)]². الانحراف المعياري σ(X) = √V(X). وإذا كان Y = aX + b فإن E(Y) = aE(X)+b و V(Y) = a²V(X).",
                formula = "E(X) = Σ xᵢpᵢ  |  V(X) = Σ xᵢ²pᵢ - [E(X)]²  |  σ(X) = √V(X)",
                funnyTip = "التباين V(X) والانحراف المعياري مستحيل يخرجوا سالبين! إذا خرج لك V(X) < 0، احبس واش راك تدير وشوف حسابك!",
                commonTrap = "في V(aX + b) الـ b تطير والـ a تتربّع: V(aX+b) = a²·V(X)!",
                quickExample = "X ∈ {0, 10} باحتمالات {0.6, 0.4}: E(X)=4، Σxᵢ²pᵢ = 40، V(X) = 40 − 16 = 24، σ(X) = √24.",
                checkQuestion = "إذا كان مجموع الاحتمالات في جدول قانون X هو 1، وكان E(X) = 5، فما E(2X − 3) ؟",
                checkOptions = listOf("7", "10", "13", "4"),
                checkCorrectIndex = 0,
                checkExplanation = "E(2X − 3) = 2·E(X) − 3 = 2(5) − 3 = 7."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "pr_ex1",
                unitId = "bac_probability",
                title = "كيس الكرات الكلاسيكي — في آنٍ واحد",
                difficulty = ExerciseDifficulty.EASY,
                tag = "أساسي في الباك",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "يحتوي كيس على 4 كرات حمراء و 3 خضراء و 2 سوداء (المجموع 9 كرات متماثلة). نسحب 3 كرات في آنٍ واحد.",
                formulaDisplay = "4R + 3V + 2N = 9  |  سحب 3 كرات في آنٍ واحد",
                subQuestions = listOf(
                    "احسب احتمال A: «الكرات الثلاث حمراء».",
                    "احسب احتمال B: «الحصول على كرة واحدة من كل لون».",
                    "احسب احتمال C: «الحصول على كرة سوداء على الأقل»."
                ),
                hints = listOf("عدد الحالات الكلية C(9,3) = 84. استعمل الحادثة المعاكسة لـ C!"),
                solutionSteps = listOf(
                    "عدد الحالات الكلية: C(9,3) = (9×8×7)/6 = 84.",
                    "P(A) = C(4,3)/84 = 4/84 = 1/21.",
                    "P(B) = [C(4,1)×C(3,1)×C(2,1)] / 84 = (4×3×2)/84 = 24/84 = 2/7.",
                    "C̄ = «لا توجد أي كرة سوداء» (3 كرات من 7) ⇒ P(C) = 1 − C(7,3)/84 = 1 − 35/84 = 49/84 = 7/12."
                ),
                finalAnswer = "P(A) = 1/21 | P(B) = 2/7 | P(C) = 7/12."
            ),
            MathExercise(
                id = "pr_ex2",
                unitId = "bac_probability",
                title = "مقارنة السحب على التوالي: بدون إرجاع vs بالإرجاع",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تثبيت التفرقة",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "كيس فيه 5 كرات بيضاء و 3 حمراء. نسحب كرتين على التوالي.",
                formulaDisplay = "5B + 3R = 8  |  سحب كرتين على التوالي",
                subQuestions = listOf(
                    "بدون إرجاع: ما احتمال أن تكون الكرتان من لونين مختلفين؟",
                    "بالإرجاع: ما احتمال أن تكون الكرتان من لونين مختلفين؟"
                ),
                hints = listOf("لونان مختلفان = (بيضاء ثم حمراء) أو (حمراء ثم بيضاء)، يعني ×2!"),
                solutionSteps = listOf(
                    "بدون إرجاع: الكل A(8,2) = 56. الملائم = 2×(5×3) = 30 ⇒ P = 30/56 = 15/28.",
                    "بالإرجاع: الكل 8² = 64. الملائم = 2×(5×3) = 30 ⇒ P = 30/64 = 15/32."
                ),
                finalAnswer = "بدون إرجاع: 15/28 | بالإرجاع: 15/32."
            ),
            MathExercise(
                id = "pr_ex3",
                unitId = "bac_probability",
                title = "شجرة الاحتمالات — مسألة الصندوقين (بايز)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "مشهور جداً",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "لدينا صندوقان U₁ و U₂. نختار U₁ باحتمال 1/3 و U₂ باحتمال 2/3. U₁ يحوي 2 بيضاء و 3 حمراء، و U₂ يحوي 4 بيضاء و 1 حمراء. نسحب كرة واحدة.",
                formulaDisplay = "P(U₁)=1/3, P_U₁(B)=2/5  |  P(U₂)=2/3, P_U₂(B)=4/5",
                subQuestions = listOf(
                    "احسب احتمال أن تكون الكرة المسحوبة بيضاء P(B).",
                    "علماً أن الكرة بيضاء، ما احتمال أنها سُحبت من الصندوق U₁؟"
                ),
                hints = listOf("استعمل دستور الاحتمالات الكلية ثم P_B(U₁) = P(U₁ ∩ B) / P(B)."),
                solutionSteps = listOf(
                    "P(B) = (1/3)(2/5) + (2/3)(4/5) = 2/15 + 8/15 = 10/15 = 2/3.",
                    "P_B(U₁) = (2/15) / (10/15) = 2/10 = 1/5."
                ),
                finalAnswer = "P(B) = 2/3 | P_B(U₁) = 1/5."
            ),
            MathExercise(
                id = "pr_ex4",
                unitId = "bac_probability",
                title = "المتغير العشوائي في لعبة سحب كرات",
                difficulty = ExerciseDifficulty.HARD,
                tag = "سؤال كامل 4 نقاط",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "كيس فيه 3 كرات بيضاء (تربح 100 دج للكرة) و 2 سوداء (تخسر 50 دج للكرة). نسحب كرتين في آنٍ واحد وليكن X الربح الإجمالي.",
                formulaDisplay = "3B (+100) + 2N (-50)  |  سحب 2 معاً",
                subQuestions = listOf(
                    "عيّن القيم الممكنة للمتغير العشوائي X.",
                    "أعطِ قانون احتمال X وتحقّق من Σpᵢ = 1.",
                    "احسب الأمل الرياضي E(X) وفسّر النتيجة."
                ),
                hints = listOf("عدد الحالات C(5,2) = 10. الحالات: BB, BN, NN."),
                solutionSteps = listOf(
                    "BB → +200 | BN → +100−50 = +50 | NN → −100.",
                    "P(X=200) = C(3,2)/10 = 3/10 | P(X=50) = 3×2/10 = 6/10 | P(X=−100) = C(2,2)/10 = 1/10. المجموع = 10/10 = 1.",
                    "E(X) = 200(0.3) + 50(0.6) − 100(0.1) = 60 + 30 − 10 = +80 دج (اللعبة رابحة في المتوسط)."
                ),
                finalAnswer = "X ∈ {-100, 50, 200} | E(X) = 80 دج."
            ),
            MathExercise(
                id = "pr_ex5",
                unitId = "bac_probability",
                title = "مخطط اختبار طبي (احتمال شرطي واقعي)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تسيير + علوم",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "في مجتمع ما، 10% مصابون بمرض ما. اختبار كشف يعطي نتيجة إيجابية لدى 90% من المصابين ولدى 5% من غير المصابين.",
                formulaDisplay = "P(M)=0.1, P_M(+)=0.9, P_M̄(+)=0.05",
                subQuestions = listOf(
                    "احسب احتمال أن تكون نتيجة الاختبار إيجابية P(+).",
                    "إذا كانت نتيجة شخص إيجابية، ما احتمال أنه مصاب فعلاً؟"
                ),
                hints = listOf("مجموع فرعي M و M̄ يساوي 1 (0.1 و 0.9)."),
                solutionSteps = listOf(
                    "P(+) = 0.1×0.9 + 0.9×0.05 = 0.09 + 0.045 = 0.135.",
                    "P_+(M) = 0.09 / 0.135 = 90/135 = 2/3 ≈ 66.7%."
                ),
                finalAnswer = "P(+) = 0.135 | P_+(M) = 2/3."
            ),
            MathExercise(
                id = "pr_ex6",
                unitId = "bac_probability",
                title = "لجان وأشخاص — عدّ بدون تكرار",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تمارين العدّ",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "فوج يضم 6 تلاميذ ذكور و 4 إناث. نريد تكوين لجنة من 3 أعضاء.",
                formulaDisplay = "6 ذكور + 4 إناث = 10  |  لجنة من 3",
                subQuestions = listOf(
                    "كم لجنة يمكن تشكيلها إجمالاً؟",
                    "كم لجنة تضم بالضبط تلميذة واحدة؟",
                    "كم لجنة تضم الرئيس، نائبه، وأمين الصندوق (مهام مختلفة)؟"
                ),
                hints = listOf("في السؤال 3 توجد مهام محددة ⇒ الترتيب مهم (ترتيبة A)!"),
                solutionSteps = listOf(
                    "بلا مهام: C(10,3) = (10×9×8)/6 = 120 لجنة.",
                    "تلميذة واحدة + ذَكَرَين: C(4,1)×C(6,2) = 4 × 15 = 60 لجنة.",
                    "بمهام مختلفة: A(10,3) = 10 × 9 × 8 = 720 لجنة."
                ),
                finalAnswer = "120 | 60 | 720."
            ),
            MathExercise(
                id = "pr_ex7",
                unitId = "bac_probability",
                title = "تباين وانحراف معياري + متغير Y = 2X + 1",
                difficulty = ExerciseDifficulty.HARD,
                tag = "تثبيت القوانين",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "جدول قانون احتمال X: x₁=0 (p=0.2)، x₂=1 (p=0.5)، x₃=2 (p=0.3).",
                formulaDisplay = "X: (0, 0.2) | (1, 0.5) | (2, 0.3)",
                subQuestions = listOf(
                    "احسب E(X) و V(X) و σ(X).",
                    "نضع Y = 3X − 2. احسب E(Y) و V(Y)."
                ),
                hints = listOf("V(aX+b) = a²·V(X)."),
                solutionSteps = listOf(
                    "E(X) = 0(0.2) + 1(0.5) + 2(0.3) = 1.1.",
                    "Σxᵢ²pᵢ = 0 + 0.5 + 4(0.3) = 1.7 ⇒ V(X) = 1.7 − (1.1)² = 1.7 − 1.21 = 0.49 ⇒ σ(X) = √0.49 = 0.7.",
                    "E(Y) = 3(1.1) − 2 = 1.3، و V(Y) = 9 × 0.49 = 4.41."
                ),
                finalAnswer = "E(X)=1.1, V(X)=0.49, σ(X)=0.7 | E(Y)=1.3, V(Y)=4.41."
            ),
            MathExercise(
                id = "pr_ex8",
                unitId = "bac_probability",
                title = "استقلال حادثتين ومتغير برنولي متكرر",
                difficulty = ExerciseDifficulty.BAC,
                tag = "موضوع بكالوريا",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "يرمي لاعب سهماً 3 مرات مستقلة. احتمال إصابته للهدف في كل رمية هو p = 2/3.",
                formulaDisplay = "n = 3  |  p = 2/3  |  q = 1/3",
                subQuestions = listOf(
                    "ما احتمال أن يصيب الهدف 3 مرات متتالية؟",
                    "ما احتمال أن يصيب الهدف مرة واحدة على الأقل؟",
                    "احسب احتمال أن يصيب الهدف مرتين بالضبط."
                ),
                hints = listOf("مرتين بالضبط = C(3,2)·p²·q¹."),
                solutionSteps = listOf(
                    "P(3) = (2/3)³ = 8/27.",
                    "P(≥1) = 1 − P(0) = 1 − (1/3)³ = 1 − 1/27 = 26/27.",
                    "P(2) = C(3,2)·(2/3)²·(1/3) = 3 × 4/9 × 1/3 = 12/27 = 4/9."
                ),
                finalAnswer = "8/27 | 26/27 | 4/9."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("pr_q1", "bac_probability", "سحب 3 كرات «في آنٍ واحد» من 8 يُحسب بـ:", "", listOf("C(8,3) = 56", "A(8,3) = 336", "8³ = 512", "3⁸"), 0, "في آنٍ واحد = لا ترتيب ولا تكرار = توفيقة C(8,3).", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q2", "bac_probability", "ما قيمة C(n,0) دائماً؟", "C(n,0) = ?", listOf("1", "0", "n", "n!"), 0, "طريقة واحدة لاختيار لا شيء: ∅.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q3", "bac_probability", "ما قيمة 4! (عاملي 4)؟", "4! = ?", listOf("24", "12", "16", "10"), 0, "4 × 3 × 2 × 1 = 24.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q4", "bac_probability", "ما قيمة 0! ؟", "0! = ?", listOf("1", "0", "غير معرّف", "-1"), 0, "اصطلاحاً وبرهانياً: 0! = 1.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q5", "bac_probability", "إذا كان P(A) = 0.25 فما قيمة P(Ā) ؟", "", listOf("0.75", "0.25", "1.25", "0.5"), 0, "P(Ā) = 1 − 0.25 = 0.75.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q6", "bac_probability", "ما قيمة C(6,2) ؟", "", listOf("15", "30", "12", "36"), 0, "(6×5)/2 = 15.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q7", "bac_probability", "ما قيمة A(5,2) ؟", "", listOf("20", "10", "25", "120"), 0, "5 × 4 = 20.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q8", "bac_probability", "في شجرة الاحتمالات، مجموع احتمالات الفروع من نفس العقدة يساوي:", "", listOf("1", "0", "0.5", "2"), 0, "لأنها تشكل تجزئة للحوادث الممكنة من تلك العقدة.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q9", "bac_probability", "إذا كان A و B مستقلتين و P(A)=0.5 و P(B)=0.4 فإن P(A∩B) =", "", listOf("0.2", "0.9", "0.1", "0.45"), 0, "P(A∩B) = 0.5 × 0.4 = 0.2.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q10", "bac_probability", "القانون الصحيح لـ V(aX + b) هو:", "", listOf("a²·V(X)", "a·V(X) + b", "a·V(X)", "a²·V(X) + b"), 0, "الإزاحة b لا تغيّر التشتت، والضرب في a يضرب التباين في a².", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q11", "bac_probability", "احتمال ظهور «وجه» مرتين في رميتي قطعة نقدية متوازنة هو:", "", listOf("1/4", "1/2", "3/4", "1/3"), 0, "(1/2)×(1/2) = 1/4.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q12", "bac_probability", "إذا كان V(X) = 16 فإن الانحراف المعياري σ(X) =", "", listOf("4", "256", "8", "-4"), 0, "σ(X) = √V(X) = √16 = 4.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q13", "bac_probability", "مقولة «على الأقل واحدة» في الاحتمالات نحسبها عادةً بـ:", "", listOf("1 - P(ولا واحدة)", "P(واحدة فقط)", "P(الكل)", "2·P(واحدة)"), 0, "الحادثة المعاكسة لـ ≥1 هي 0.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q14", "bac_probability", "إذا كان P(A) = 0.4 و P(B) = 0.3 و A,B متنافيتين (تقاطعهما ∅)، فما P(A∪B)؟", "", listOf("0.7", "0.12", "0.58", "0.1"), 0, "لأنهما متنافيتان فإن P(A∩B)=0، إذن 0.4+0.3=0.7.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q15", "bac_probability", "كم عدد الأعداد من 3 أرقام مختلفة يمكن تكوينها من {1,2,3,4}؟", "", listOf("24", "64", "4", "12"), 0, "ترتيب مهم بلا تكرار ⇒ A(4,3) = 4×3×2 = 24.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q16", "bac_probability", "العلاقة بين C(n,p) و C(n,n−p) هي:", "", listOf("C(n,p) = C(n,n-p)", "C(n,p) = 2·C(n,n-p)", "متعاكستان في الإشارة", "مجموعهما 1"), 0, "اختيار p عنصر يكافئ ترك n−p عنصر.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q17", "bac_probability", "إذا كان P(A∩B)=0.15 و P(A)=0.5 فإن P_A(B) =", "", listOf("0.3", "0.075", "0.65", "0.35"), 0, "P_A(B) = 0.15 / 0.5 = 0.3.", streams = BacStream.SCIENTIFIC_AND_GEST),
            MathQuizQuestion("pr_q18", "bac_probability", "أي قيمة التالية مستحيل أن تكون احتمالاً لحادثة؟", "", listOf("1.2", "0", "1", "0.001"), 0, "الاحتمال محصور دوماً بين 0 و 1.", streams = BacStream.SCIENTIFIC_AND_GEST)
        ),
        formulas = listOf(
            MathFormulaCard("pr_f1", "bac_probability", "عدّ", "التوفيقة", "C(n,p) = n! / [p!(n-p)!]", "سحب في آنٍ واحد (بلا ترتيب وبلا تكرار).", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f2", "bac_probability", "عدّ", "الترتيبة والقائمة", "A(n,p) = n!/(n-p)!  |  القائمة = nᵖ", "بدون إرجاع ← A | بالإرجاع ← nᵖ.", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f3", "bac_probability", "أساسيات", "الاتحاد والمعاكسة", "P(A∪B)=P(A)+P(B)-P(A∩B)  |  P(Ā)=1-P(A)", "«على الأقل» = 1 − «لا شيء».", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f4", "bac_probability", "شرطي", "الاحتمال الشرطي", "P_A(B) = P(A∩B) / P(A)", "«علماً أن» هو الحرف الذي في الأسفل!", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f5", "bac_probability", "شرطي", "الاحتمالات الكلية", "P(B) = P(A)·P_A(B) + P(Ā)·P_Ā(B)", "اجمع احتمالات كل المسارات نحو B.", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f6", "bac_probability", "استقلال", "شرط الاستقلال", "P(A∩B) = P(A)·P(B)", "الاستقلال = الضرب يساوي التقاطع.", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f7", "bac_probability", "متغير عشوائي", "الأمل الرياضي", "E(X) = Σ xᵢ·pᵢ", "متوسط الربح أو القيمة على المدى الطويل.", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f8", "bac_probability", "متغير عشوائي", "التباين والانحراف", "V(X) = Σ xᵢ²pᵢ - [E(X)]²  |  σ = √V(X)", "مربع المتوقع أقل من متوقع المربع ⇒ V ≥ 0 دائماً.", BacStream.SCIENTIFIC_AND_GEST),
            MathFormulaCard("pr_f9", "bac_probability", "متغير عشوائي", "تغيير خطي", "E(aX+b)=aE(X)+b  |  V(aX+b)=a²V(X)", "الثابت b يموت في التباين!", BacStream.SCIENTIFIC_AND_GEST)
        )
    )
}
