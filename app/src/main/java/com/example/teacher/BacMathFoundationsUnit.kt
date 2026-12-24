package com.example.teacher

object BacMathFoundationsUnit {
    val unit = MathUnit(
        id = "bac_foundations",
        order = 10,
        title = "الأساسيات الذهبية: Δ، الإشارة، المثلثات والقيمة المطلقة",
        shortTitle = "أساسيات الباك",
        subtitle = "كل ما تحتاجه لتتقن المعادلات، المتراجحات، جدول الإشارة، النسب المثلثية والإحصاء",
        accentHex = 0xFF4F46E5,
        accentDarkHex = 0xFF3730A3,
        symbolBadge = "Δ•π",
        estimatedMinutes = 55,
        streams = BacStream.ALL_STREAMS,
        funIntro = "بزاف تلاميذ يضيعو نقاط الباك مشي في الدوال الصعبة… بل في إشارة Δ ولا cos(π/3)! هادي هي علبة الأدوات السرية اللي تصلّح لك كل الأساسيات في ساعة وحدة!",
        lessons = listOf(
            MathLessonStep(
                id = "fd_l1",
                title = "المعادلات من الدرجة 2 والمميّز Δ وجدول الإشارة",
                body = "للمعادلة ax² + bx + c = 0 (a ≠ 0)، نحسب المميّز Δ = b² − 4ac. إذا Δ > 0: جذران x₁,₂ = (−b ± √Δ)/(2a)، والإشارة: نفس إشارة a خارج الجذرين، وعكس a داخلهما! إذا Δ = 0: جذر مضاعف x₀ = −b/(2a) والإشارة دوماً نفس a. إذا Δ < 0: لا جذور حقيقية والإشارة دوماً نفس a.",
                formula = "Δ = b² - 4ac   |   مجموع الجذرين = -b/a   |   جداؤهما = c/a",
                funnyTip = "القاعدة السحرية اللي ما تتنساش: «خارج الجذرين مثل a، وداخلهما عكس a»! وإذا ما فيش جذور، الـ a تحكم وحدها!",
                commonTrap = "أسهل حيلة لتجنب Δ: إذا a+b+c = 0 فالجذر الأول 1 والثاني c/a! وإذا a−b+c = 0 فالأول −1 والثاني −c/a!",
                quickExample = "x² − 5x + 4 = 0: بما أن 1−5+4 = 0 فالجذران 1 و 4 فوراً بدون Δ!",
                checkQuestion = "ما حلا المعادلة 2x² − 5x + 3 = 0 (باستعمال حيلة a+b+c=0)؟",
                checkOptions = listOf("1 و 3/2", "-1 و 3/2", "1 و -3/2", "2 و 3"),
                checkCorrectIndex = 0,
                checkExplanation = "2 − 5 + 3 = 0 ⇒ الجذر الأول 1 والثاني c/a = 3/2!"
            ),
            MathLessonStep(
                id = "fd_l2",
                title = "الدائرة المثلثية والقيم الشهيرة (cos, sin, tan)",
                body = "الزوايا الشهيرة في الباك: 0، π/6 (30°)، π/4 (45°)، π/3 (60°)، π/2 (90°). تذكّر أن cos²θ + sin²θ = 1، وأن cos(−θ) = cos θ (زوجية) و sin(−θ) = −sin θ (فردية). ومشتقة sin هي cos، ومشتقة cos هي −sin!",
                formula = "sin(π/6)=1/2 | sin(π/4)=√2/2 | sin(π/3)=√3/2 | cos²θ+sin²θ=1",
                funnyTip = "احفظ sin بالعدّ من 0 إلى 4 تحت الجذر على 2: √0/2, √1/2, √2/2, √3/2, √4/2! والـ cos اعكس الترتيب فقط!",
                commonTrap = "مشتقة cos(x) هي −sin(x) (مع سالب!) أما مشتقة sin(x) فهي +cos(x).",
                quickExample = "cos(π/3) = 1/2، sin(π/3) = √3/2، tan(π/3) = √3.",
                checkQuestion = "ما قيمة cos(π/6) + sin(π/3) ؟",
                checkOptions = listOf("√3", "1", "√2", "1/2"),
                checkCorrectIndex = 0,
                checkExplanation = "√3/2 + √3/2 = √3."
            ),
            MathLessonStep(
                id = "fd_l3",
                title = "القيمة المطلقة والمسافة على المستقيم العددي",
                body = "القيمة المطلقة |x| تساوي x إذا x ≥ 0، وتساوي −x إذا x < 0. وهي هندسياً المسافة بين x و 0: |x − a| = r ⇔ x = a+r أو x = a−r. و |x − a| ≤ r ⇔ x ∈ [a−r, a+r].",
                formula = "|x - a| ≤ r ⇔ a - r ≤ x ≤ a + r",
                funnyTip = "القيمة المطلقة مثل 'غسالة الإشارة السالبة': أي حاجة تدخل سالبة تخرج موجبة وبيضاء!",
                commonTrap = "جذر x² ليس x! بل √(x²) = |x|! (لو x = −5 فالجذر 5 وليس −5).",
                quickExample = "|x − 3| ≤ 2 ⇔ 1 ≤ x ≤ 5 ⇔ x ∈ [1, 5].",
                checkQuestion = "ما مجموعة حلول المتراجحة |x + 1| ≤ 3 ؟",
                checkOptions = listOf("[-4, 2]", "[-2, 4]", "[-3, 3]", "]-∞, 2]"),
                checkCorrectIndex = 0,
                checkExplanation = "−3 ≤ x + 1 ≤ 3 ⇒ −4 ≤ x ≤ 2."
            ),
            MathLessonStep(
                id = "fd_l4",
                title = "المتطابقات الشهيرة والتحليل السريع",
                body = "أهم أربع متطابقات لربح الوقت: (a+b)² = a² + 2ab + b²، (a−b)² = a² − 2ab + b²، a² − b² = (a−b)(a+b)، و a³ − b³ = (a−b)(a² + ab + b²). وتحويل x² + px إلى الشكل النموذجي (x + p/2)² − (p/2)² يحل معادلات الدوائر والقطع المكافئ.",
                formula = "a² - b² = (a-b)(a+b)   |   x²+px = (x+p/2)² - p²/4",
                funnyTip = "تبي تكتب x² + 6x كشكل نموذجي؟ اقسم الـ 6 على 2 (=3): (x+3)² − 9 في ثانية!",
                commonTrap = "(a + b)² ≠ a² + b²! إياك تقتل الحد الأوسط 2ab!",
                quickExample = "x² − 16 = (x−4)(x+4). و x² + 8x − 5 = (x+4)² − 21.",
                checkQuestion = "ما الشكل النموذجي لـ x² − 6x + 5 ؟",
                checkOptions = listOf("(x - 3)² - 4", "(x - 3)² + 4", "(x - 6)² - 31", "(x + 3)² - 4"),
                checkCorrectIndex = 0,
                checkExplanation = "(x−3)² − 9 + 5 = (x−3)² − 4."
            ),
            MathLessonStep(
                id = "fd_l5",
                title = "حل جملة معادلتين وميل مستقيم ومعادلة مستقيم",
                body = "معادلة المستقيم المار من A(x₁,y₁) و B(x₂,y₂) (x₁≠x₂): ميله a = (y₂−y₁)/(x₂−x₁) ثم y = a(x−x₁)+y₁. مستقيمان متوازيان ⇔ لهما نفس الميل (a=a'). مستقيمان متعامدان (في معلم متعامد ومتجانس) ⇔ a·a' = −1!",
                formula = "a = (y₂ - y₁) / (x₂ - x₁)   |   تعامد ⇔ a · a' = -1",
                funnyTip = "إذا ميل المستقيم الأول 2، فالعمودي عليه اقلبه واعكس إشارته: −1/2!",
                commonTrap = "لا تقسم x₂−x₁ فوق! دائماً فرق التراتيب (y) فوق، وفرق الفواصل (x) تحت.",
                quickExample = "ميل المستقيم المار من (1,2) و (3,8) هو (8−2)/(3−1) = 6/2 = 3.",
                checkQuestion = "ما ميل المستقيم العمودي على المستقيم y = 3x − 4 ؟",
                checkOptions = listOf("-1/3", "1/3", "-3", "3"),
                checkCorrectIndex = 0,
                checkExplanation = "3 × a' = −1 ⇒ a' = −1/3."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "fd_ex1",
                unitId = "bac_foundations",
                title = "دراسة إشارة ثلاثي حدود وحل متراجحة",
                difficulty = ExerciseDifficulty.EASY,
                tag = "أساسيات الكل",
                streams = BacStream.ALL_STREAMS,
                statement = "ادرس إشارة P(x) = −x² + 4x − 3 ثم حل المتراجحة P(x) ≥ 0.",
                formulaDisplay = "P(x) = -x² + 4x - 3 ≥ 0",
                subQuestions = listOf(
                    "جد جذري P(x) (استعمل حيلة a+b+c=0!).",
                    "استنتج مجموعة حلول P(x) ≥ 0."
                ),
                hints = listOf("a=−1, b=4, c=−3 ⇒ a+b+c=0."),
                solutionSteps = listOf(
                    "بما أن −1 + 4 − 3 = 0 فالجذران x₁ = 1 و x₂ = (−3)/(−1) = 3.",
                    "a = −1 < 0 ⇒ موجب داخل الجذرين [1, 3] وسالب خارجهما ⇒ S = [1, 3]."
                ),
                finalAnswer = "S = [1, 3]."
            ),
            MathExercise(
                id = "fd_ex2",
                unitId = "bac_foundations",
                title = "جدول إشارة كسر ناطق (الأساس لجدول التغيرات)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "آداب + علمي",
                streams = BacStream.ALL_STREAMS,
                statement = "حل في ℝ المتراجحة (x − 2) / (x + 1) ≤ 0.",
                formulaDisplay = "(x - 2) / (x + 1) ≤ 0",
                subQuestions = listOf(
                    "عيّن القيمة الممنوعة والقيمة التي تعدم البسط.",
                    "شكّل جدول الإشارة واستنتج S."
                ),
                hints = listOf("انتبه للمجال المفتوح عند القيمة الممنوعة x = −1!"),
                solutionSteps = listOf(
                    "القيمة الممنوعة x = −1، البسط ينعدم عند x = 2.",
                    "الإشارة: (+) على ]−∞,−1[، (−) على ]−1,2[، (+) على ]2,+∞[ ⇒ S = ]−1, 2]."
                ),
                finalAnswer = "S = ]−1, 2]."
            ),
            MathExercise(
                id = "fd_ex3",
                unitId = "bac_foundations",
                title = "معادلة مثلثية بسيطة في [0, 2π]",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "مثلثات",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "حل في [0, 2π] المعادلة 2·cos(x) − √3 = 0.",
                formulaDisplay = "cos(x) = √3 / 2",
                subQuestions = listOf(
                    "اكتب cos(x) بدلالة زاوية شهيرة.",
                    "عيّن الحلين في [0, 2π]."
                ),
                hints = listOf("cos(π/6) = √3/2، والزاوية المقابلة هي 2π − π/6."),
                solutionSteps = listOf(
                    "cos(x) = cos(π/6) ⇒ x = π/6 + 2kπ أو x = −π/6 + 2kπ.",
                    "في [0, 2π]: S = {π/6, 11π/6}."
                ),
                finalAnswer = "S = {π/6, 11π/6}."
            ),
            MathExercise(
                id = "fd_ex4",
                unitId = "bac_foundations",
                title = "حل معادلة ومتراجحة بالقيمة المطلقة",
                difficulty = ExerciseDifficulty.EASY,
                tag = "أساسيات",
                streams = BacStream.ALL_STREAMS,
                statement = "حل في ℝ: (1) |2x − 4| = 6  |  (2) |x − 1| < 4.",
                formulaDisplay = "|2x - 4| = 6   |   |x - 1| < 4",
                subQuestions = listOf(
                    "حل المعادلة (1).",
                    "حل المتراجحة (2) واكتب S على شكل مجال."
                ),
                hints = listOf("في (1): إما 2x−4 = 6 أو 2x−4 = −6."),
                solutionSteps = listOf(
                    "(1): 2x−4=6 ⇒ x=5، أو 2x−4=−6 ⇒ x=−1 ⇒ S = {−1, 5}.",
                    "(2): −4 < x−1 < 4 ⇒ −3 < x < 5 ⇒ S = ]−3, 5[."
                ),
                finalAnswer = "(1) {-1, 5}  |  (2) ]-3, 5[."
            ),
            MathExercise(
                id = "fd_ex5",
                unitId = "bac_foundations",
                title = "حل جملة معادلتين (تقاطع مستقيمين)",
                difficulty = ExerciseDifficulty.EASY,
                tag = "آداب + تسيير + علمي",
                streams = BacStream.ALL_STREAMS,
                statement = "أوجد نقطة تقاطع المستقيمين (D₁): 2x + y = 7 و (D₂): x − y = 2.",
                formulaDisplay = "2x + y = 7  و  x - y = 2",
                subQuestions = listOf(
                    "استعمل طريقة الجمع لإيجاد x.",
                    "احسب y واكتب إحداثيات نقطة التقاطع I."
                ),
                hints = listOf("اجمع المعادلتين مباشرة! y يطير مع −y!"),
                solutionSteps = listOf(
                    "3x = 9 ⇒ x = 3.",
                    "من الثانية: 3 − y = 2 ⇒ y = 1 ⇒ I(3, 1)."
                ),
                finalAnswer = "I(3, 1)."
            ),
            MathExercise(
                id = "fd_ex6",
                unitId = "bac_foundations",
                title = "معادلة مستقيم موازٍ ومستقيم عمودي",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "هندسة تحليلية",
                streams = BacStream.ALL_STREAMS,
                statement = "ليكن (D): y = 2x − 1 والنقطة A(1, 5).",
                formulaDisplay = "A(1, 5)  |  (D) : y = 2x - 1",
                subQuestions = listOf(
                    "جد معادلة المستقيم (D₁) المار بـ A والموازي لـ (D).",
                    "جد معادلة المستقيم (D₂) المار بـ A والعمودي على (D)."
                ),
                hints = listOf("الموازي ميله 2، والعمودي ميله −1/2."),
                solutionSteps = listOf(
                    "(D₁): y = 2(x − 1) + 5 = 2x + 3.",
                    "(D₂): y = −(1/2)(x − 1) + 5 = −0.5x + 5.5."
                ),
                finalAnswer = "(D₁): y = 2x+3  |  (D₂): y = -0.5x + 5.5."
            ),
            MathExercise(
                id = "fd_ex7",
                unitId = "bac_foundations",
                title = "حيلة المتطابقات: حل معادلة مضاعفة التربيع",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "رياضيات + تقني + علوم",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "حل في ℝ المعادلة x⁴ − 5x² + 4 = 0.",
                formulaDisplay = "تغيير متغير: X = x² ≥ 0",
                subQuestions = listOf(
                    "ضع X = x² وحل المعادلة من الدرجة 2.",
                    "استنتج الحلول الأربعة لـ x."
                ),
                hints = listOf("1 − 5 + 4 = 0 ⇒ X=1 أو X=4."),
                solutionSteps = listOf(
                    "X² − 5X + 4 = 0 ⇒ X = 1 أو X = 4 (كلاهما موجب!).",
                    "x² = 1 ⇒ x = ±1. x² = 4 ⇒ x = ±2 ⇒ S = {−2, −1, 1, 2}."
                ),
                finalAnswer = "S = {-2, -1, 1, 2}."
            ),
            MathExercise(
                id = "fd_ex8",
                unitId = "bac_foundations",
                title = "تبسيط عبارات مثلثية شهيرة",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "مثلثات",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "احسب دون آلة حاسبة: A = cos(π/3)·sin(π/6) + sin²(π/4).",
                formulaDisplay = "cos(π/3)sin(π/6) + sin²(π/4)",
                subQuestions = listOf("عوّض كل قيمة شهيرة وبسّط الكسر النهائي."),
                hints = listOf("cos(π/3)=1/2، sin(π/6)=1/2، sin(π/4)=√2/2."),
                solutionSteps = listOf(
                    "A = (1/2)(1/2) + (√2/2)² = 1/4 + 2/4 = 3/4."
                ),
                finalAnswer = "A = 3/4."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("fd_q1", "bac_foundations", "إذا كان a + b + c = 0 في ax² + bx + c = 0 فأحد الجذرين هو حتماً:", "", listOf("1", "-1", "0", "a"), 0, "عوض x=1: a(1)²+b(1)+c = a+b+c = 0!"),
            MathQuizQuestion("fd_q2", "bac_foundations", "إذا كان Δ < 0 فإن إشارة ax² + bx + c هي:", "", listOf("نفس إشارة a دائماً", "عكس إشارة a دائماً", "موجبة دائماً", "سالبة دائماً"), 0, "لأن ثلاثي الحدود لا ينعدم أبداً في ℝ."),
            MathQuizQuestion("fd_q3", "bac_foundations", "ما قيمة √((−7)²) ؟", "", listOf("7", "-7", "49", "-49"), 0, "√(x²) = |x| ⇒ |−7| = 7!"),
            MathQuizQuestion("fd_q4", "bac_foundations", "ما قيمة cos(π/3) ؟", "", listOf("1/2", "√3/2", "√2/2", "1"), 0, "cos(60°) = 1/2."),
            MathQuizQuestion("fd_q5", "bac_foundations", "ما قيمة sin(π/4) ؟", "", listOf("√2/2", "1/2", "√3/2", "1"), 0, "عند 45° يتساوى sin و cos وكلاهما √2/2."),
            MathQuizQuestion("fd_q6", "bac_foundations", "ما قيمة cos²(17°) + sin²(17°) ؟", "", listOf("1", "0", "2", "17"), 0, "متطابقة فيثاغورس المثلثية: دوماً 1!"),
            MathQuizQuestion("fd_q7", "bac_foundations", "تحليل العبارة x² − 9 هو:", "", listOf("(x - 3)(x + 3)", "(x - 3)²", "(x + 3)²", "x(x - 9)"), 0, "فرق مربعين: a²−b² = (a−b)(a+b)."),
            MathQuizQuestion("fd_q8", "bac_foundations", "ما قيمة (−2)³ ؟", "", listOf("-8", "8", "-6", "6"), 0, "(−2)(−2)(−2) = −8 (أس فردي يحفظ الإشارة السالبة!)."),
            MathQuizQuestion("fd_q9", "bac_foundations", "ما قيمة (−2)⁴ ؟", "", listOf("16", "-16", "8", "-8"), 0, "أس زوجي يجعل النتيجة موجبة: +16."),
            MathQuizQuestion("fd_q10", "bac_foundations", "ما قيمة 5⁰ (لأي عدد غير معدوم)؟", "", listOf("1", "0", "5", "غير معرّف"), 0, "كل عدد غير معدوم أس 0 يساوي 1!"),
            MathQuizQuestion("fd_q11", "bac_foundations", "ما قيمة 2⁻³ ؟", "", listOf("1/8", "-8", "-6", "1/6"), 0, "a⁻ⁿ = 1/aⁿ ⇒ 1/2³ = 1/8."),
            MathQuizQuestion("fd_q12", "bac_foundations", "ميل المستقيم y = −4x + 7 هو:", "", listOf("-4", "7", "4", "-7"), 0, "معامل x هو الميل (معامل التوجيه)."),
            MathQuizQuestion("fd_q13", "bac_foundations", "الترتيب إلى المبدأ للمستقيم y = 3x − 5 هو:", "", listOf("-5", "3", "5", "0"), 0, "هو قيمة y عندما x = 0."),
            MathQuizQuestion("fd_q14", "bac_foundations", "المسافة بين −3 و +4 على المستقيم العددي هي:", "", listOf("7", "1", "-7", "12"), 0, "|4 − (−3)| = |7| = 7."),
            MathQuizQuestion("fd_q15", "bac_foundations", "مشتقة الدالة cos(x) هي:", "", listOf("-sin(x)", "sin(x)", "-cos(x)", "tan(x)"), 0, "تذكّر الإشارة السالبة عند اشتقاق cos!"),
            MathQuizQuestion("fd_q16", "bac_foundations", "مجموع جذري المعادلة 2x² − 6x + 5 = 0 (إن وجدا) يساوي:", "", listOf("3", "-3", "5/2", "6"), 0, "−b/a = −(−6)/2 = 3."),
            MathQuizQuestion("fd_q17", "bac_foundations", "حل المتراجحة −2x > 6 هو:", "", listOf("x < -3", "x > -3", "x > 3", "x < 3"), 0, "عند القسمة على عدد سالب نعكس اتجاه المتراجحة!"),
            MathQuizQuestion("fd_q18", "bac_foundations", "ما قيمة tan(π/4) ؟", "", listOf("1", "0", "√3", "1/2"), 0, "sin(π/4)/cos(π/4) = 1."),
            MathQuizQuestion("fd_q19", "bac_foundations", "معادلة المستقيم العمودي على محور الفواصل والمار من (2, 5) هي:", "", listOf("x = 2", "y = 5", "y = 2x", "x = 5"), 0, "مستقيم عمودي يقطع محور الفواصل دوماً عند x = 2."),
            MathQuizQuestion("fd_q20", "bac_foundations", "ما قيمة 1/2 + 1/3 ؟", "", listOf("5/6", "2/5", "1/6", "3/2"), 0, "توحيد المقامات: 3/6 + 2/6 = 5/6!")
        ),
        formulas = listOf(
            MathFormulaCard("fd_f1", "bac_foundations", "درجة 2", "المميز Δ", "Δ = b² - 4ac  |  x = (-b ± √Δ)/(2a)", "خارج الجذرين نفس a، داخلهما عكس a."),
            MathFormulaCard("fd_f2", "bac_foundations", "درجة 2", "حيلة الجذر السريع", "a+b+c=0 ⇒ x₁=1, x₂=c/a", "أسرع من حساب Δ بعشر مرات!"),
            MathFormulaCard("fd_f3", "bac_foundations", "مثلثات", "فيثاغورس المثلثي", "cos²θ + sin²θ = 1  |  tan θ = sin/cos", "مشتقة sin=cos | مشتقة cos=-sin."),
            MathFormulaCard("fd_f4", "bac_foundations", "مثلثات", "القيم الشهيرة", "sin(π/6, π/4, π/3) = √1/2, √2/2, √3/2", "الـ cos نفس السطر بالمقلوب!"),
            MathFormulaCard("fd_f5", "bac_foundations", "قيمة مطلقة", "المتراجحة", "|x - a| ≤ r ⇔ a - r ≤ x ≤ a + r", "المسافة بين x و a أصغر من r."),
            MathFormulaCard("fd_f6", "bac_foundations", "جذور وقوى", "فخ الجذر التربيعي", "√(x²) = |x|  |  a⁻ⁿ = 1/aⁿ", "الجذر عمره ما يخرج سالباً."),
            MathFormulaCard("fd_f7", "bac_foundations", "جبر", "المتطابقات", "(a±b)² = a²±2ab+b²  |  a²-b² = (a-b)(a+b)", "إياك تنسى 2ab!"),
            MathFormulaCard("fd_f8", "bac_foundations", "مستقيم", "الميل والتعامد", "a = (y₂-y₁)/(x₂-x₁)  |  تعامد ⇔ a·a' = -1", "اقلب واعكس الإشارة لتجد العمودي."),
            MathFormulaCard("fd_f9", "bac_foundations", "متراجحات", "القسمة على سالب", "إذا ضربت أو قسمت على سالب: اعكس < ⇔ >", "الغلطة رقم 1 في كل الاختبارات!")
        )
    )
}
