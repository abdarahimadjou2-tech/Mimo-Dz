package com.example.teacher

object BacMathExpLnUnit {
    val unit: MathUnit = MathUnit(
        id = "bac_exp_ln",
        order = 2,
        title = "الدالة الأسية eˣ واللوغاريتمية ln(x)",
        shortTitle = "الأسية واللوغاريتمية",
        subtitle = "الثنائي الذهبي تاع الباك — ما كاينش بكالوريا بلا eˣ و ln!",
        accentHex = 0xFF059669,
        accentDarkHex = 0xFF065F46,
        symbolBadge = "eˣ / ln",
        estimatedMinutes = 110,
        streams = BacStream.SCIENTIFIC_AND_GEST,
        funIntro = "السلام عليكم يا أبطال! الأسية eˣ واللوغاريتمية ln(x) كيما طوم وجيري — وحدة تلغي الأخرى! تفهم «قانون الغول والسلحفاة» تاع التزايد المقارن وتولي تحل تمارين الباك وانت مبتسم!",
        lessons = listOf(
            MathLessonStep(
                id = "el_l1",
                title = "الدالة الأسية eˣ: القوة اللي ما تعرفش السالب!",
                body = "الدالة الأسية معرّفة على ℝ وموجبة دوماً (eˣ > 0 مهما كان x!). تحقق خواص القوى: eᵃ⁺ᵇ = eᵃ·eᵇ، e⁻ˣ = 1/eˣ، و e⁰ = 1. مشتقتها نفسها (eˣ)' = eˣ ومشتقة eᵘ هي u'·eᵘ.",
                formula = "eˣ > 0  |  (eᵘ)' = u'·eᵘ  |  eᵃ·eᵇ = eᵃ⁺ᵇ",
                funnyTip = "الأسية هي أكثر دالة «متمردة ومتربية» في الوقت نفسه: مهما تعطيها عدد سالب (−1000000) ما تخرجلكش سالبة، ديما فوق محور الفواصل!",
                commonTrap = "أكبر غلطة: e^(a+b) ≠ eᵃ + eᵇ! الجمع في الأس يرجع ضرب، وليس جمع!",
                quickExample = "e^(2x+1) = e·(eˣ)² ومشتقتها 2e^(2x+1).",
                checkQuestion = "ما هي مجموعة حلول المعادلة eˣ = −3 في ℝ؟",
                checkOptions = listOf("{ln(3)}", "{−ln(3)}", "∅ (المجموعة الخالية)", "{0}"),
                checkCorrectIndex = 2,
                checkExplanation = "لأن eˣ > 0 دوماً من أجل كل x ∈ ℝ، يستحيل أن تساوي −3."
            ),
            MathLessonStep(
                id = "el_l2",
                title = "الدالة اللوغاريتمية ln(x): بنت الأصول الشرطية!",
                body = "معرّفة فقط على ]0, +∞[ (لازم اللي داخل ln يكون موجب تماماً!). تحوّل الضرب إلى جمع: ln(ab) = ln a + ln b، والقسمة إلى طرح، والأس إلى ضرب خارجها: ln(aⁿ) = n·ln a. ومشتقتها (ln u)' = u'/u.",
                formula = "ln(ab) = ln a + ln b  |  ln(u)' = u'/u  |  ln(eˣ) = x",
                funnyTip = "ديما قبل ما تحل معادلة فيها ln، دير «حاجز التفتيش» (مجموعة التعريف) باش ما تديش حل سالب ويسفّروك!",
                commonTrap = "أوعك تكتب ln(a + b) = ln a + ln b! الضرب يرجع جمع، والجمع يبقى كما هو!",
                quickExample = "حل ln(x−1) = 0 ⇒ الشرط x > 1، ثم x−1 = e⁰ = 1 ⇒ x = 2 (مقبول).",
                checkQuestion = "ما هي مشتقة الدالة f(x) = ln(x² + 1)؟",
                checkOptions = listOf("1 / (x²+1)", "2x / (x²+1)", "2x·ln(x²+1)", "1 / (2x)"),
                checkCorrectIndex = 1,
                checkExplanation = "نطبّق (ln u)' = u'/u مع u = x² + 1 و u' = 2x."
            ),
            MathLessonStep(
                id = "el_l3",
                title = "التزايد المقارن: قانون الغول، الراجل، والسلحفاة!",
                body = "عند +∞، السرعة هكذا: الأسية (eˣ = الغول) أسرع بكثير من كثير الحدود (xⁿ = الراجل)، وكثير الحدود أسرع بكثير من اللوغاريتم (ln x = السلحفاة)! أي غول على راجل = ∞، وسلحفاة على راجل = 0.",
                formula = "eˣ/xⁿ → +∞ | xⁿe⁻ˣ → 0 | ln(x)/xⁿ → 0 | xⁿln(x) → 0⁻ (عند 0⁺)",
                funnyTip = "تذكّر السباق الأسطوري في الجزائر: eˣ صاروخ، xⁿ طوموبيل، و ln(x) بيسكليت! اللي يقود السباق عند +∞ هو ديما الصاروخ!",
                commonTrap = "في lim(x→0⁺) x·ln(x) = 0 وليست −∞! لأن x يربح ln(x) عند 0⁺.",
                quickExample = "lim(x→+∞) (eˣ − x³) = lim eˣ(1 − x³/eˣ) = +∞(1 − 0) = +∞.",
                checkQuestion = "ما هي قيمة lim(x→−∞) x²·eˣ؟",
                checkOptions = listOf("+∞", "−∞", "0", "1"),
                checkCorrectIndex = 2,
                checkExplanation = "بالتزايد المقارن، الأسية تغلب القوى دائماً عند −∞ فتؤول النهاية إلى 0."
            ),
            MathLessonStep(
                id = "el_l4",
                title = "المعادلات والمتراجحات الأسية واللوغاريتمية بتغيير المتغير",
                body = "كي تلقى e^(2x) − 3eˣ + 2 = 0 أو (ln x)² − 3ln x + 2 = 0، ضع t = eˣ (مع t > 0!) أو t = ln x. حل المعادلة من الدرجة الثانية، ثم ارجع لـ x باستعمال ln أو exp!",
                formula = "t = eˣ (t>0) ⇒ at²+bt+c=0 ⇒ x = ln(t)",
                funnyTip = "هاد الطريقة هي «التنكر الذكي»: تلبس eˣ قناع t وتحلها كيما سنة ثانية، وبعدين تنحي القناع وتقولك الحل!",
                commonTrap = "إذا خرجلك t₁ = −1 و t₂ = 2 مع t = eˣ، لازم ترفض t₁ فوراً لأن eˣ > 0!",
                quickExample = "e^(2x) − 3eˣ + 2 = 0 ⇒ t=1 أو t=2 ⇒ x=0 أو x=ln(2).",
                checkQuestion = "حل المعادلة (ln x)² − 4 = 0 في ]0, +∞[ هو:",
                checkOptions = listOf("{2, −2}", "{e², e⁻²}", "{e²}", "{ln 2}"),
                checkCorrectIndex = 1,
                checkExplanation = "ln x = 2 أو ln x = −2 (هنا ln يأخذ قيم سالبة عادي!) إذن x = e² أو x = e⁻²."
            ),
            MathLessonStep(
                id = "el_l5",
                title = "نهايتان سحريتان بالعدد المشتق (هدايا الباك)",
                body = "هاتان النهايتان تتكرران تقريباً كل سنة في بكالوريا الجزائر: عند 0 نجد (eˣ − 1)/x → 1 و ln(1+x)/x → 1. استعملهما مباشرة أو بتغيير متغير u → 0.",
                formula = "lim(x→0) (eˣ - 1)/x = 1   |   lim(x→0) ln(1+x)/x = 1",
                funnyTip = "هذو «توأم النقاط السهلة» — وين تشوف (eˣ − 1) على x عند الصفر، صفّر مخك واكتب 1!",
                commonTrap = "لازم اللي في المقام يكون مطابق تماماً للي فوق الأس أو داخل ln (مثلاً (e^(3x)−1)/x = 3 × (e^(3x)−1)/(3x) → 3).",
                quickExample = "lim(x→0) ln(1 + 2x)/x = 2 × lim ln(1+2x)/(2x) = 2.",
                checkQuestion = "ما قيمة lim(x→0) (e^(4x) − 1) / (2x)؟",
                checkOptions = listOf("1", "2", "4", "1/2"),
                checkCorrectIndex = 1,
                checkExplanation = "نضرب ونقسم في 2: 2 × (e^(4x) − 1)/(4x) → 2 × 1 = 2."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "el_ex1",
                unitId = "bac_exp_ln",
                title = "دراسة دالة أسية مساعدة + دالة أصلية (نمط باك)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "كلاسيكي بكالوريا",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "الجزء الأول: نعتبر g(x) = 1 + (x − 1)eˣ على ℝ. الجزء الثاني: f(x) = x·eˣ − 2eˣ + x.",
                formulaDisplay = "g(x) = 1 + (x - 1)eˣ",
                subQuestions = listOf(
                    "احسب نهايتي g عند −∞ و +∞.",
                    "ادرس اتجاه تغير g وشكّل جدول تغيراتها.",
                    "استنتج إشارة g(x) من أجل كل x ∈ ℝ.",
                    "تحقّق أن f'(x) = g(x) واستنتج اتجاه تغير f."
                ),
                hints = listOf(
                    "عند −∞ انشر (x−1)eˣ = xeˣ − eˣ واستعمل التزايد المقارن.",
                    "احسب g'(x) = x·eˣ."
                ),
                solutionSteps = listOf(
                    "عند −∞: xeˣ → 0 و −eˣ → 0 إذن g(x) → 1. عند +∞: (x−1)→+∞ و eˣ→+∞ إذن +∞.",
                    "g'(x) = 1·eˣ + (x−1)eˣ = x·eˣ. إشارتها من إشارة x: سالبة على ]−∞,0[ وموجبة على ]0,+∞[. القيمة الصغرى هي g(0) = 1 − e⁰ = 0!",
                    "بما أن g(0) = 0 قيمة صغرى مطلقة فإن g(x) ≥ 0 لكل x ∈ ℝ.",
                    "f'(x) = (eˣ + x·eˣ) − 2eˣ + 1 = 1 + (x − 1)eˣ = g(x) ≥ 0، إذن f متزايدة تماماً على ℝ!"
                ),
                finalAnswer = "g(0) = 0 قيمة صغرى مطلقة إذن g(x) ≥ 0، والدالة f المقابلة لها متزايدة تماماً."
            ),
            MathExercise(
                id = "el_ex2",
                unitId = "bac_exp_ln",
                title = "مسألة شاملة في الدالة اللوغاريتمية (BAC SCI)",
                difficulty = ExerciseDifficulty.BAC,
                tag = "مستوى بكالوريا",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "نعتبر الدالة f المعرّفة على ]0, +∞[ بالعبارة:",
                formulaDisplay = "f(x) = x - 1 + ln(x) / x",
                subQuestions = listOf(
                    "احسب النهايات عند 0⁺ و +∞.",
                    "بيّن أن المستقيم (Δ): y = x − 1 مقارب مائل لـ (Cf) وادرس الوضعية النسبية.",
                    "بيّن أن f'(x) = (x² + 1 − ln x) / x² ثم استنتج إشارتها (علماً أن x² + 1 − ln x > 0).",
                    "بيّن أن f(x) = 0 تقبل حلاً وحيداً α = 1."
                ),
                hints = listOf(
                    "عند 0⁺: ln(x)/x = (1/x)·ln(x) → (+∞)(−∞) = −∞.",
                    "احسب f(1) مباشرة."
                ),
                solutionSteps = listOf(
                    "عند 0⁺: f(x) → −∞ (مقارب عمودي x=0). عند +∞: ln(x)/x → 0 إذن f(x) → +∞.",
                    "f(x) − (x−1) = ln(x)/x → 0 عند +∞، فالمستقيم (Δ): y = x−1 مقارب مائل. الوضعية: x∈]0,1[ تحت، x=1 يتقاطعان، x>1 فوق.",
                    "f'(x) = 1 + [(1/x)·x − ln x]/x² = 1 + (1 − ln x)/x² = (x² + 1 − ln x)/x² > 0 (لأن البسط موجب). فالدالة متزايدة تماماً.",
                    "f مستمرة ومتزايدة تماماً على ]0, +∞[ و f(1) = 1 − 1 + 0 = 0، إذن α = 1 هو الحل الوحيد."
                ),
                finalAnswer = "مقارب عمودي x=0، مائل y=x−1، f متزايدة تماماً والحل الوحيد α=1.",
                funnyEncouragement = "إذا فهمت هذا التمرين، راك فاهم 70% من مواضيع الباك تاع ln!"
            ),
            MathExercise(
                id = "el_ex3",
                unitId = "bac_exp_ln",
                title = "حل 4 معادلات ومتراجحات في الأسية",
                difficulty = ExerciseDifficulty.EASY,
                tag = "تسخين سريع",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "حل في ℝ المعادلات والمتراجحات التالية:",
                formulaDisplay = "(1) e^(2x) - eˣ - 2 = 0   |   (2) e^(3x-1) ≥ e^(x+3)",
                subQuestions = listOf(
                    "حل المعادلة (1) بتغيير المتغير t = eˣ.",
                    "حل المتراجحة (2).",
                    "حل المعادلة (3): 2·eˣ − 5 + 2·e⁻ˣ = 0."
                ),
                hints = listOf(
                    "في (3) اضرب جميع الأطراف في eˣ الموجب تماماً لتتخلص من e⁻ˣ."
                ),
                solutionSteps = listOf(
                    "بوضع t = eˣ > 0: t² − t − 2 = 0 ⇒ (t−2)(t+1)=0 ⇒ t=2 (و t=−1 مرفوض). إذن x = ln(2).",
                    "بما أن الأسية متزايدة تماماً: 3x − 1 ≥ x + 3 ⇔ 2x ≥ 4 ⇔ x ≥ 2. الحل: [2, +∞[.",
                    "بالضرب في eˣ: 2(eˣ)² − 5eˣ + 2 = 0 ⇒ t=2 أو t=1/2 ⇒ x = ln(2) أو x = −ln(2)."
                ),
                finalAnswer = "(1) {ln 2}  |  (2) [2, +∞[  |  (3) {−ln 2, ln 2}."
            ),
            MathExercise(
                id = "el_ex4",
                unitId = "bac_exp_ln",
                title = "حل معادلات ومتراجحات في اللوغاريتمية",
                difficulty = ExerciseDifficulty.EASY,
                tag = "احذر الشروط!",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "حل في ℝ:",
                formulaDisplay = "(1) ln(x-2) + ln(x+1) = ln(4)   |   (2) ln(2x-1) ≤ ln(x+3)",
                subQuestions = listOf(
                    "حدّد مجموعة تعريف المعادلة (1) ثم حلّها.",
                    "حدّد مجموعة تعريف المتراجحة (2) ثم حلّها."
                ),
                hints = listOf(
                    "يجب أن يكون x−2 > 0 و x+1 > 0 معاً، أي x > 2."
                ),
                solutionSteps = listOf(
                    "شرط (1): x > 2. المعادلة تكافئ (x−2)(x+1) = 4 ⇔ x² − x − 6 = 0 ⇔ (x−3)(x+2)=0. x=−2 مرفوض، x=3 مقبول.",
                    "شرط (2): 2x−1 > 0 و x+3 > 0 أي x > 1/2. ثم 2x−1 ≤ x+3 ⇔ x ≤ 4. بالتقاطع مع الشرط: S = ]1/2, 4]."
                ),
                finalAnswer = "(1) S = {3}  |  (2) S = ]1/2, 4]."
            ),
            MathExercise(
                id = "el_ex5",
                unitId = "bac_exp_ln",
                title = "نهايات التزايد المقارن (تحدي الـ 6 نهايات)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تقنيات سريعة",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "احسب النهايات الست التالية:",
                formulaDisplay = "A=lim(+∞) x·e⁻ˣ | B=lim(+∞) (eˣ−1)/(x+1) | C=lim(0⁺) x²·ln(x)",
                subQuestions = listOf(
                    "احسب A و B و C.",
                    "احسب D = lim(x→+∞) ln(x²+1)/x.",
                    "احسب E = lim(x→−∞) (e^(2x) − 3eˣ) / (eˣ + 1)."
                ),
                hints = listOf(
                    "في D اكتب ln(x²+1) = ln(x²(1+1/x²)) = 2ln(x) + ln(1+1/x²).",
                    "في E عند −∞: eˣ → 0 و e^(2x) → 0 مباشرة بلا عدم تعيين!"
                ),
                solutionSteps = listOf(
                    "A = 0 (بالتزايد المقارن). B = lim (eˣ/x)·[(1−e⁻ˣ)/(1+1/x)] = +∞. C = 0 (تزايد مقارن عند 0⁺).",
                    "D = lim [2ln(x)/x + ln(1+1/x²)/x] = 0 + 0 = 0.",
                    "E = (0 − 0)/(0 + 1) = 0."
                ),
                finalAnswer = "A=0 | B=+∞ | C=0 | D=0 | E=0."
            ),
            MathExercise(
                id = "el_ex6",
                unitId = "bac_exp_ln",
                title = "مركز تناظر دالة أسية مزدوجة",
                difficulty = ExerciseDifficulty.HARD,
                tag = "سؤال مشهور في الباك",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر الدالة f المعرّفة على ℝ بـ f(x) = (eˣ − 1) / (eˣ + 1).",
                formulaDisplay = "f(x) = (eˣ - 1) / (eˣ + 1)",
                subQuestions = listOf(
                    "بيّن أن الدالة f فردية وفسّر ذلك هندسياً.",
                    "احسب النهايتين عند −∞ و +∞ وفسّرهما.",
                    "بيّن أن f'(x) = 2eˣ / (eˣ + 1)² واستنتج أن f متزايدة تماماً.",
                    "اكتب معادلة المماس عند O(0,0)."
                ),
                hints = listOf(
                    "لحساب f(−x)، اضرب البسط والمقام في eˣ لتتخلص من e⁻ˣ."
                ),
                solutionSteps = listOf(
                    "f(−x) = (e⁻ˣ − 1)/(e⁻ˣ + 1) = (1 − eˣ)/(1 + eˣ) = −f(x). إذن f فردية والمبدأ O(0,0) مركز تناظر.",
                    "عند −∞: −1/1 = −1 (مقارب y=−1). عند +∞: (1−e⁻ˣ)/(1+e⁻ˣ) → 1 (مقارب y=1).",
                    "f'(x) = [eˣ(eˣ+1) − eˣ(eˣ−1)]/(eˣ+1)² = 2eˣ/(eˣ+1)² > 0.",
                    "f(0) = 0 و f'(0) = 2/4 = 1/2، إذن المماس عند O هو y = (1/2)x."
                ),
                finalAnswer = "f فردية، مقاربان y=−1 و y=1، متزايدة تماماً، المماس y = x/2."
            ),
            MathExercise(
                id = "el_ex7",
                unitId = "bac_exp_ln",
                title = "مسألة تفاعل كيميائي أو نمو أسي (تطبيق واقعي)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تسيير + علوم",
                streams = BacStream.SCIENTIFIC_AND_GEST,
                statement = "عدد البكتيريا في عيّنة يُعطى بعد t ساعة بالدالة N(t) = 100·e^(0.2t).",
                formulaDisplay = "N(t) = 100 · e^(0.2t)",
                subQuestions = listOf(
                    "ما هو العدد الابتدائي عند t = 0؟",
                    "بعد كم ساعة يتضاعف العدد ليصبح 200؟",
                    "بيّن أن سرعة النمو N'(t) متناسبة مع N(t)."
                ),
                hints = listOf(
                    "لحل e^(0.2t) = 2 أدخل ln على الطرفين."
                ),
                solutionSteps = listOf(
                    "N(0) = 100·e⁰ = 100 بكتيريا.",
                    "100·e^(0.2t) = 200 ⇔ e^(0.2t) = 2 ⇔ 0.2t = ln(2) ⇔ t = 5·ln(2) ≈ 3.47 ساعة.",
                    "N'(t) = 0.2 × 100·e^(0.2t) = 0.2·N(t)."
                ),
                finalAnswer = "100، يتضاعف بعد 5ln(2) ≈ 3.47 ساعة، N'(t) = 0.2·N(t)."
            ),
            MathExercise(
                id = "el_ex8",
                unitId = "bac_exp_ln",
                title = "دالة لوغاريتمية مركبة مع قيمة مطلقة",
                difficulty = ExerciseDifficulty.BAC,
                tag = "رياضيات وتقني",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر الدالة f(x) = ln(|x − 1| / |x + 1|).",
                formulaDisplay = "f(x) = ln|(x - 1) / (x + 1)|",
                subQuestions = listOf(
                    "حدّد مجموعة تعريف الدالة f.",
                    "بيّن أن f دالة فردية.",
                    "احسب مشتقة f(x) على كل مجال من مجموعة تعريفها."
                ),
                hints = listOf(
                    "تذكّر قاعدة مهمة جداً: مشتقة ln|u| هي دائماً u'/u!"
                ),
                solutionSteps = listOf(
                    "نحتاج x−1 ≠ 0 و x+1 ≠ 0، إذن Df = ℝ \\ {−1, 1}.",
                    "f(−x) = ln|(−x−1)/(−x+1)| = ln|(x+1)/(x−1)| = −ln|(x−1)/(x+1)| = −f(x). فهي فردية.",
                    "f(x) = ln|x−1| − ln|x+1| ⇒ f'(x) = 1/(x−1) − 1/(x+1) = 2 / (x² − 1)."
                ),
                finalAnswer = "Df = ℝ\\{−1,1}، فردية، f'(x) = 2/(x²−1)."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("el_q1", "bac_exp_ln", "مشتقة الدالة e^(−2x) هي:", "", listOf("e^(−2x)", "−2e^(−2x)", "2e^(−2x)", "−2eˣ"), 1, "(eᵘ)' = u'·eᵘ ⇒ −2·e^(−2x)."),
            MathQuizQuestion("el_q2", "bac_exp_ln", "قيمة ln(e⁵) تساوي:", "", listOf("5", "e⁵", "1", "5e"), 0, "ln و exp دالتان عكسيتان: ln(e⁵) = 5."),
            MathQuizQuestion("el_q3", "bac_exp_ln", "قيمة lim(x→+∞) ln(x) / x³ تساوي:", "", listOf("+∞", "1/3", "0", "−∞"), 2, "قوة x تغلب ln(x) عند +∞."),
            MathQuizQuestion("el_q4", "bac_exp_ln", "قيمة lim(x→0⁺) x·ln(x) تساوي:", "", listOf("−∞", "0", "1", "+∞"), 1, "نهاية شهيرة بالتزايد المقارن: تساوي 0."),
            MathQuizQuestion("el_q5", "bac_exp_ln", "مجموعة تعريف ln(4 − x) هي:", "", listOf("]4, +∞[", "]−∞, 4[", "[−4, 4]", "ℝ"), 1, "نحتاج 4 − x > 0 ⇔ x < 4."),
            MathQuizQuestion("el_q6", "bac_exp_ln", "أي عبارة تساوي ln(a) − ln(b) (لـ a,b>0)؟", "", listOf("ln(a−b)", "ln(a/b)", "ln(a)/ln(b)", "ln(ab)"), 1, "طرح اللوغاريتمات يساوي لوغاريتم القسمة."),
            MathQuizQuestion("el_q7", "bac_exp_ln", "حل المتراجحة eˣ < 1 في ℝ هو:", "", listOf("x < 1", "x < 0", "x > 0", "∅"), 1, "1 = e⁰ إذن eˣ < e⁰ ⇔ x < 0."),
            MathQuizQuestion("el_q8", "bac_exp_ln", "قيمة lim(x→+∞) eˣ / x¹⁰⁰ تساوي:", "", listOf("0", "1", "+∞", "100"), 2, "الأسية غول! تغلب حتى x¹⁰⁰ عند +∞."),
            MathQuizQuestion("el_q9", "bac_exp_ln", "مشتقة ln(5x) هي:", "", listOf("5/x", "1/(5x)", "1/x", "5"), 2, "u'/u = 5/(5x) = 1/x (أو ln(5)+ln(x) مشتقتها 1/x)."),
            MathQuizQuestion("el_q10", "bac_exp_ln", "قيمة e^(ln 7) تساوي:", "", listOf("1", "7", "ln 7", "e⁷"), 1, "من أجل a > 0 لدينا e^(ln a) = a."),
            MathQuizQuestion("el_q11", "bac_exp_ln", "حل المعادلة ln(x) = −1 هو:", "", listOf("−e", "1/e", "−1", "لا يوجد حل"), 1, "x = e⁻¹ = 1/e (موجب ومقبول!).", funnyWrong = "انتبه! ln(x) يقبل نتائج سالبة، فقط اللي لداخل (x) لازم موجب."),
            MathQuizQuestion("el_q12", "bac_exp_ln", "قيمة lim(x→0) (eˣ − 1) / x تساوي:", "", listOf("0", "e", "1", "+∞"), 2, "نهاية شهيرة بالعدد المشتق للدالة eˣ عند 0."),
            MathQuizQuestion("el_q13", "bac_exp_ln", "قيمة lim(x→0) ln(1 + x) / x تساوي:", "", listOf("0", "1", "−1", "+∞"), 1, "العدد المشتق للدالة ln(1+x) عند 0 هو 1/(1+0)=1."),
            MathQuizQuestion("el_q14", "bac_exp_ln", "إشارة ln(x) على المجال ]0, 1[ هي:", "", listOf("موجبة تماماً", "سالبة تماماً", "معدومة", "متغيرة"), 1, "ln(x) < 0 إذا كان 0 < x < 1، و ln(x) > 0 إذا كان x > 1."),
            MathQuizQuestion("el_q15", "bac_exp_ln", "مشتقة f(x) = x·eˣ هي:", "", listOf("eˣ", "(x+1)eˣ", "(x−1)eˣ", "x·eˣ"), 1, "جداء: 1·eˣ + x·eˣ = (x+1)eˣ."),
            MathQuizQuestion("el_q16", "bac_exp_ln", "قيمة ln(1/e²) تساوي:", "", listOf("2", "−2", "1/2", "−1/2"), 1, "ln(e⁻²) = −2."),
            MathQuizQuestion("el_q17", "bac_exp_ln", "قيمة e^(2ln 3) تساوي:", "", listOf("6", "9", "3", "27"), 1, "e^(2ln 3) = e^(ln 3²) = 9."),
            MathQuizQuestion("el_q18", "bac_exp_ln", "عند x → −∞، قيمة e^(x²) تؤول إلى:", "", listOf("0", "1", "+∞", "−∞"), 2, "لأن x² → +∞ فـ e^(+∞) = +∞!")
        ),
        formulas = listOf(
            MathFormulaCard("el_f1", "bac_exp_ln", "أسية", "خاصية الضرب", "e^(a+b) = eᵃ · eᵇ", "الجمع في السقف = ضرب في الأرض"),
            MathFormulaCard("el_f2", "bac_exp_ln", "أسية", "مشتقة الأسية", "(eᵘ)' = u' · eᵘ", "تشتق القبعة وتخلّي الدالة كيما راهي"),
            MathFormulaCard("el_f3", "bac_exp_ln", "أسية", "الأس السالب", "e⁻ˣ = 1 / eˣ", "تهبط للمقام باش تتنحّى الناقص"),
            MathFormulaCard("el_f4", "bac_exp_ln", "لوغاريتم", "الضرب والأس", "ln(ab)=ln a+ln b | ln(aⁿ)=n·ln a", "الضرب يفرّق لجمع، والأس ينزل قدّام"),
            MathFormulaCard("el_f5", "bac_exp_ln", "لوغاريتم", "مشتقة اللوغاريتم", "(ln u)' = u' / u", "مشتقة الداخل على الداخل نفسه"),
            MathFormulaCard("el_f6", "bac_exp_ln", "تزايد مقارن", "عند +∞", "eˣ/xⁿ → +∞  |  ln(x)/xⁿ → 0", "الغول > الراجل > السلحفاة"),
            MathFormulaCard("el_f7", "bac_exp_ln", "تزايد مقارن", "عند −∞ و 0⁺", "xⁿeˣ → 0 (−∞) | xⁿln(x) → 0 (0⁺)", "هنا ثاني e و x يربحو!"),
            MathFormulaCard("el_f8", "bac_exp_ln", "نهايات", "عند الصفر", "(eˣ−1)/x → 1  |  ln(1+x)/x → 1", "من أهم هدايا الباك في النهايات"),
            MathFormulaCard("el_f9", "bac_exp_ln", "إشارة", "إشارة ln(x)", "ln(x)<0 على ]0,1[ | ln(x)>0 على ]1,+∞[", "الواحد هو الفاصل: ln(1) = 0"),
            MathFormulaCard("el_f10", "bac_exp_ln", "قيم شهيرة", "قيم للحفظ", "e⁰=1 | e¹≈2.72 | ln(1)=0 | ln(e)=1", "لازم يكونو في جيبك قبل ما تدخل للامتحان")
        )
    )
}
