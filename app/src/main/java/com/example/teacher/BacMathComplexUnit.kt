package com.example.teacher

object BacMathComplexUnit {
    val unit = MathUnit(
        id = "bac_complex",
        order = 5,
        title = "الأعداد المركبة والتحويلات النقطية",
        shortTitle = "الأعداد المركبة",
        subtitle = "الشكل الجبري، المثلثي، الأسي، دستور موافر، المعادلات، والتحويلات في المستوي",
        accentHex = 0xFF7C3AED,
        accentDarkHex = 0xFF5B21B6,
        symbolBadge = "i²=-1",
        estimatedMinutes = 90,
        streams = BacStream.SCIENTIFIC_ONLY,
        funIntro = "العدد التخيّلي i يبان لك غريب؟ والله غير أسهل من الكسور! فكّر فيه كيما مفتاح سحري كي يتربّع يعطيك −1، والباقي كامل رسم ودوران في الدائرة.",
        lessons = listOf(
            MathLessonStep(
                id = "cx_l1",
                title = "الشكل الجبري والمرافق — قاعدة i² = −1",
                body = "كل عدد مركب z يُكتب وحيداً على الشكل الجبري z = a + ib حيث a هو الجزء الحقيقي Re(z) و b هو الجزء التخيلي Im(z) (انتبه: Im(z) هو العدد الحقيقي b بدون i!). مرافقه هو z̄ = a − ib. لقسمة عددين مركبين نضرب البسط والمقام في مرافق المقام ليصبح المقام حقيقياً: a² + b².",
                formula = "z = a + ib  |  z̄ = a - ib  |  z·z̄ = a² + b²  |  i¹=i, i²=-1, i³=-i, i⁴=1",
                funnyTip = "قوى i تدور كيما المروحة كل 4 خطوات: اقسم الأس على 4 وشوف الباقي برك! i²⁰²⁶؟ 2026 mod 4 = 2 إذن i² = −1. أسهل منها ماكانش!",
                commonTrap = "إذا قالك ما هو الجزء التخيلي لـ z = 3 − 5i، إياك تكتب −5i! الجواب هو −5 فقط (عدد حقيقي).",
                quickExample = "1/(1+i) = (1−i)/((1+i)(1−i)) = (1−i)/2 = 1/2 − (1/2)i.",
                checkQuestion = "ما قيمة i²⁰²⁵ ؟",
                checkOptions = listOf("i", "-1", "-i", "1"),
                checkCorrectIndex = 0,
                checkExplanation = "2025 = 4×506 + 1، والباقي 1، إذن i²⁰²⁵ = i¹ = i."
            ),
            MathLessonStep(
                id = "cx_l2",
                title = "الطويلة والعمدة — الشكل المثلثي والأسي",
                body = "كل عدد مركب غير معدوم z = a + ib يمثَّل بنقطة M(a,b) أو شعاع. طولته هي r = |z| = √(a² + b²). عمدته θ = arg(z) هي الزاوية التي تحقق cos(θ) = a/r و sin(θ) = b/r. عندها نكتب الشكل المثلثي z = r(cos θ + i sin θ) والشكل الأسي z = r·e^(iθ).",
                formula = "|z| = √(a²+b²)  |  z = r(cos θ + i sin θ) = r·e^(iθ)",
                funnyTip = "الشكل الأسي هو تيربو الأعداد المركبة! في الضرب اجمع الزوايا، في القسمة اطرحهم، وفي الأس اضرب الزاوية في n. كأنه لوغاريتم متنكّر!",
                commonTrap = "احذر من الربع! مثلاً z = −1 − i: الربع الثالث! cos = −√2/2 و sin = −√2/2 إذن θ = −3π/4 (وليس π/4).",
                quickExample = "z = 1 + i√3: r = √(1+3) = 2، cos θ = 1/2 و sin θ = √3/2 ⇒ θ = π/3، إذن z = 2e^(iπ/3).",
                checkQuestion = "ما الشكل الأسي للعدد z = −2i ؟",
                checkOptions = listOf("2·e^(-iπ/2)", "2·e^(iπ/2)", "-2·e^(iπ/2)", "2·e^(iπ)"),
                checkCorrectIndex = 0,
                checkExplanation = "الطويلة r = |−2i| = 2، والنقطة (0,−2) تقع على المحور التخيلي السالب إذن العمدة −π/2."
            ),
            MathLessonStep(
                id = "cx_l3",
                title = "دستور موافر وصيغتا أولير (Euler)",
                body = "بدستور موافر: (cos θ + i sin θ)ⁿ = cos(nθ) + i sin(nθ) وهي حيلة ذهبية لمعرفة متى يكون zⁿ حقيقياً (nθ = kπ) أو تخيلياً صرفاً (nθ = π/2 + kπ). وبصيغتي أولير نحول e^(iθ) إلى cos و sin والعكس لإنجاز الإخطاط (linéarisation).",
                formula = "(r·e^(iθ))ⁿ = rⁿ·e^(inθ)  |  cos θ = (e^(iθ)+e^(-iθ))/2  |  sin θ = (e^(iθ)-e^(-iθ))/(2i)",
                funnyTip = "متى يكون zⁿ حقيقي؟ كي ما يبقاش عندو sin، يعني الزاوية تهبط على محور الفواصل (مضاعف π). وتخيلي صرف؟ كي يهبط على محور التراتيب (π/2 + kπ)!",
                commonTrap = "في صيغة sin(θ) المقام هو 2i وليس 2! بزاف ينساو الـ i في المقام وتطيح لهم الإشارة.",
                quickExample = "إذا كان z = e^(iπ/6) فإن z³ = e^(iπ/2) = i (تخيلي صرف) و z⁶ = e^(iπ) = −1 (حقيقي سالب).",
                checkQuestion = "إذا كان arg(z) = π/4، فما أصغر عدد طبيعي n ≥ 1 يجعل zⁿ حقيقياً سالباً؟",
                checkOptions = listOf("n = 4", "n = 2", "n = 8", "n = 1"),
                checkCorrectIndex = 0,
                checkExplanation = "لأن zⁿ حقيقي سالب ⇔ n·(π/4) ≡ π [2π] ⇒ أصغر قيمة هي n = 4 لأن 4×π/4 = π."
            ),
            MathLessonStep(
                id = "cx_l4",
                title = "المعادلات من الدرجة الثانية في ℂ والجذور التربيعية",
                body = "المعادلة az² + bz + c = 0 بمعاملات حقيقية ومميّز Δ < 0 لها حلان مركبان مترافقان: z₁ = (−b − i√|Δ|)/(2a) و z₂ = z̄₁. أما إذا كانت المعاملات مركبة فنحسب δ² = Δ بالطريقة الجبرية (x²−y² = Re، x²+y² = |Δ|، 2xy = Im).",
                formula = "Δ < 0 ⇒ z = (-b ± i√|Δ|) / (2a)",
                funnyTip = "مع Δ = −16 لا تقل 'مستحيل' كيما في 1AS! قول 'أرواح هنا يا i' واكتب δ = 4i!",
                commonTrap = "في المعادلات بمعاملات مركبة الحلان ليسا بالضرورة مترافقين! الترافق يُضمَن فقط عندما تكون a, b, c حقيقية.",
                quickExample = "z² − 2z + 5 = 0: Δ = 4 − 20 = −16 = (4i)² ⇒ الحلان 1 + 2i و 1 − 2i.",
                checkQuestion = "ما حلا المعادلة z² + 4z + 8 = 0 في ℂ ؟",
                checkOptions = listOf("-2 + 2i و -2 - 2i", "2 + 2i و 2 - 2i", "-4 + 2i و -4 - 2i", "-2 + 4i و -2 - 4i"),
                checkCorrectIndex = 0,
                checkExplanation = "Δ = 16 − 32 = −16 = (4i)²، إذن z = (−4 ± 4i)/2 = −2 ± 2i."
            ),
            MathLessonStep(
                id = "cx_l5",
                title = "التفسير الهندسي للطويلة والعمدة ومجموعة النقط",
                body = "إذا كانت A, B, C, D لواحقها z_A, z_B, z_C, z_D فإن: |z_B − z_A| = AB، و arg((z_C − z_A)/(z_B − z_A)) = (AB⃗, AC⃗). هذه القاعدة تحل 90% من أسئلة: مثلث قائم/متقايس الأضلاع، استقامية، ومجموعات النقط (دائرة أو محور قطعة).",
                formula = "AB = |z_B - z_A|  |  (AB⃗, AC⃗) = arg((z_C - z_A)/(z_B - z_A))",
                funnyTip = "شفت |z − z_A| = R؟ دائرة مركزها A ونصف قطرها R! شفت |z − z_A| = |z − z_B|؟ محور القطعة [AB]! احفظهم كيما اسمك.",
                commonTrap = "عندما يكون (z_C − z_A)/(z_B − z_A) = ±i فالمثلث ABC قائم ومتساوي الساقين في A (وليس فقط قائم!).",
                quickExample = "إذا كان (z_C − z_A)/(z_B − z_A) = e^(iπ/3) فإن AB = AC والزاوية π/3 ⇒ مثلث متقايس الأضلاع!",
                checkQuestion = "ما طبيعة مجموعة النقط M(z) حيث |z − 2 + i| = 3 ؟",
                checkOptions = listOf("دائرة مركزها Ω(2, -1) ونصف قطرها 3", "دائرة مركزها Ω(-2, 1) ونصف قطرها 3", "مستقيم معادلته y = 3", "محور قطعة مستقيم"),
                checkCorrectIndex = 0,
                checkExplanation = "|z − (2 − i)| = 3 تعني ΩM = 3 حيث Ω ذات اللاحقة 2 − i أي الإحداثيات (2, −1)."
            ),
            MathLessonStep(
                id = "cx_l6",
                title = "التحويلات النقطية: الانسحاب، التحاكي، الدوران، والتشابه",
                body = "كل تحويل بعبارة z' = az + b (حيث a ∈ ℂ* و b ∈ ℂ) هو تشابه مستوٍ مباشر: إذا كان a = 1 فهو انسحاب شعاعه b؛ إذا كان a ∈ ℝ*\\{1} فهو تحاكي نسبته a؛ إذا كان |a| = 1 و a ≠ 1 فهو دوران زاويته arg(a)؛ وإذا كان |a| ≠ 1 و a ∉ ℝ فهو تشابه مباشر نسبته k = |a| وزاويته θ = arg(a). وفي الحالات الثلاث الأخيرة المركز ω هو النقطة الصامدة: ω = b/(1−a).",
                formula = "z' = az + b  |  k = |a|  |  θ = arg(a)  |  ω = b / (1 - a)",
                funnyTip = "المركز هو النقطة 'الكسولة' اللي ما تتحركش: عوض z' = z = ω وتحلها في ثانية!",
                commonTrap = "إذا كان a = −2، هذا تحاكي نسبته −2 (وليس دوراناً ولا نسبة +2)! إذا كتبته كتشابه مباشر فنسبته 2 وزاويته π.",
                quickExample = "z' = iz + 1 − i: |i|=1 و arg(i)=π/2 ⇒ دوران زاويته π/2. مركزه ω = (1−i)/(1−i) = 1.",
                checkQuestion = "ما طبيعة التحويل z' = 2e^(iπ/3)·z + 1 ؟",
                checkOptions = listOf("تشابه مباشر نسبته 2 وزاويته π/3", "دوران زاويته π/3", "تحاكي نسبته 2", "انسحاب"),
                checkCorrectIndex = 0,
                checkExplanation = "هنا a = 2e^(iπ/3)، إذن |a| = 2 ≠ 1 و arg(a) = π/3 ⇒ تشابه مباشر نسبته 2 وزاويته π/3."
            )
        ),
        exercises = listOf(
            MathExercise(
                id = "cx_ex1",
                unitId = "bac_complex",
                title = "الحساب الجبري وتبسيط كسر مركب",
                difficulty = ExerciseDifficulty.EASY,
                tag = "تسخين كلاسيكي",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر العددين المركبين z₁ = 2 + i و z₂ = 1 − 3i.",
                formulaDisplay = "Z = z₁ / z₂  و  W = z₁² - z̄₂",
                subQuestions = listOf(
                    "اكتب Z = z₁/z₂ على الشكل الجبري.",
                    "احسب W = z₁² − z̄₂ ثم احسب |W|."
                ),
                hints = listOf("مرافق المقام z₂ هو 1 + 3i، و (1−3i)(1+3i) = 1² + 3² = 10."),
                solutionSteps = listOf(
                    "Z = (2+i)(1+3i)/10 = (2 + 6i + i − 3)/10 = (−1 + 7i)/10 = −1/10 + (7/10)i.",
                    "z₁² = (2+i)² = 4 + 4i − 1 = 3 + 4i. و z̄₂ = 1 + 3i.",
                    "W = (3+4i) − (1+3i) = 2 + i ⇒ |W| = √(4+1) = √5."
                ),
                finalAnswer = "Z = −1/10 + (7/10)i  |  W = 2 + i  |  |W| = √5."
            ),
            MathExercise(
                id = "cx_ex2",
                unitId = "bac_complex",
                title = "معادلة من الدرجة 3 في ℂ (جذر ظاهر + تحليل)",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "بكالوريا متكرر",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر كثير الحدود P(z) = z³ − 6z² + 13z − 10.",
                formulaDisplay = "P(z) = z³ - 6z² + 13z - 10",
                subQuestions = listOf(
                    "تحقّق أن z₀ = 2 جذر لـ P(z).",
                    "عيّن العددين الحقيقيين a و b بحيث P(z) = (z − 2)(z² + az + b).",
                    "حل المعادلة P(z) = 0 في ℂ."
                ),
                hints = listOf("بعد القسمة الإقليدية أو المطابقة، يجب أن تجد b = 5 لأن −2b = −10."),
                solutionSteps = listOf(
                    "P(2) = 8 − 24 + 26 − 10 = 0.",
                    "بالنشر: (z−2)(z²+az+b) = z³ + (a−2)z² + (b−2a)z − 2b ⇒ a−2 = −6 أي a = −4، و −2b = −10 أي b = 5.",
                    "حل z² − 4z + 5 = 0: Δ = 16 − 20 = −4 = (2i)² ⇒ z = 2 + i أو z = 2 − i."
                ),
                finalAnswer = "S = {2, 2 + i, 2 − i}."
            ),
            MathExercise(
                id = "cx_ex3",
                unitId = "bac_complex",
                title = "حساب cos(π/12) و sin(π/12) بالشكل المثلثي",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "حيلة ذكية",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "ليكن z₁ = 1 + i√3 و z₂ = 1 + i، ونضع Z = z₁ / z₂.",
                formulaDisplay = "Z = (1 + i√3) / (1 + i)",
                subQuestions = listOf(
                    "اكتب z₁ و z₂ و Z على الشكل الأسي.",
                    "اكتب Z على الشكل الجبري.",
                    "استنتج القيم المضبوطة لـ cos(π/12) و sin(π/12)."
                ),
                hints = listOf("π/3 − π/4 = π/12! قارن الجزء الحقيقي والتخيلي للشكلين."),
                solutionSteps = listOf(
                    "z₁ = 2e^(iπ/3) و z₂ = √2·e^(iπ/4) ⇒ Z = √2·e^(iπ/12).",
                    "Z = (1+i√3)(1−i)/2 = (1 + √3 + i(√3 − 1))/2.",
                    "بالمطابقة: √2·cos(π/12) = (1+√3)/2 ⇒ cos(π/12) = (√6+√2)/4، و sin(π/12) = (√6−√2)/4."
                ),
                finalAnswer = "cos(π/12) = (√6+√2)/4  |  sin(π/12) = (√6−√2)/4."
            ),
            MathExercise(
                id = "cx_ex4",
                unitId = "bac_complex",
                title = "تحديد طبيعة مثلث باستخدام النسبة",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "هندسة بالأعداد المركبة",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "النقط A, B, C لواحقها: z_A = 1 + i، z_B = 4 + 2i، و z_C = 4i.",
                formulaDisplay = "z_A = 1+i  |  z_B = 4+2i  |  z_C = 4i",
                subQuestions = listOf(
                    "احسب النسبة (z_C − z_A) / (z_B − z_A) على الشكل الجبري ثم الأسي.",
                    "استنتج بدقّة طبيعة المثلث ABC.",
                    "عيّن لاحقة النقطة D حتى يكون ABDC مربعاً."
                ),
                hints = listOf("احسب البسط والمقام: z_C − z_A = −1 + 3i، و z_B − z_A = 3 + i."),
                solutionSteps = listOf(
                    "z_C − z_A = −1 + 3i = i(3 + i) = i(z_B − z_A)!",
                    "إذن النسبة = i = e^(iπ/2)، أي AC = AB والزاوية (AB⃗, AC⃗) = π/2 ⇒ المثلث ABC قائم ومتساوي الساقين في A.",
                    "ABDC مربع ⇔ AB⃗ = CD⃗ ⇔ z_D − z_C = z_B − z_A ⇒ z_D = 4i + (3 + i) = 3 + 5i."
                ),
                finalAnswer = "المثلث قائم ومتساوي الساقين في A، و z_D = 3 + 5i."
            ),
            MathExercise(
                id = "cx_ex5",
                unitId = "bac_complex",
                title = "مجموعات النقط (دائرة + محور + نصف مستقيم)",
                difficulty = ExerciseDifficulty.HARD,
                tag = "تمارين الباك",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "عيّن مع التبرير مجموعات النقط M(z) في كل حالة:",
                formulaDisplay = "(E₁) |z-1+2i|=4  |  (E₂) |z-2i|=|z+1|  |  (E₃) arg(z-1)=π/3",
                subQuestions = listOf(
                    "حدّد المجموعة (E₁).",
                    "حدّد المجموعة (E₂).",
                    "حدّد المجموعة (E₃)."
                ),
                hints = listOf("ضع A(1,−2)، B(0,2)، C(−1,0)، D(1,0)."),
                solutionSteps = listOf(
                    "(E₁): |z − (1−2i)| = 4 ⇔ AM = 4 ⇒ دائرة مركزها A(1,−2) ونصف قطرها 4.",
                    "(E₂): BM = CM ⇒ محور القطعة [BC].",
                    "(E₃): (u⃗, DM⃗) = π/3 [2π] ⇒ نصف مستقيم مبدؤه D(1,0) (ما عدا D) يصنع زاوية π/3 مع محور الفواصل."
                ),
                finalAnswer = "(E₁) دائرة | (E₂) محور [BC] | (E₃) نصف مستقيم مفتوح من D."
            ),
            MathExercise(
                id = "cx_ex6",
                unitId = "bac_complex",
                title = "دستور موافر ومتى يكون zⁿ حقيقياً أو تخيلياً",
                difficulty = ExerciseDifficulty.HARD,
                tag = "تقني + رياضيات + علوم",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "نعتبر z = √3 + i.",
                formulaDisplay = "z = √3 + i",
                subQuestions = listOf(
                    "اكتب z على الشكل الأسي.",
                    "احسب z⁶ ثم استنتج قيمة z²⁰²⁴.",
                    "عيّن قيم العدد الطبيعي n التي يكون من أجلها zⁿ تخيلياً صرفاً."
                ),
                hints = listOf("2024 = 6×337 + 2."),
                solutionSteps = listOf(
                    "|z| = √(3+1) = 2، cos θ = √3/2 و sin θ = 1/2 ⇒ z = 2e^(iπ/6).",
                    "z⁶ = 2⁶·e^(iπ) = −64. وبما أن 2024 = 6×337 + 2 فإن z²⁰²⁴ = (z⁶)³³⁷·z² = (−64)³³⁷·4e^(iπ/3) = −2²⁰²⁴·e^(iπ/3).",
                    "zⁿ تخيلي صرف ⇔ nπ/6 = π/2 + kπ ⇔ n = 3 + 6k (k ∈ ℕ)."
                ),
                finalAnswer = "z = 2e^(iπ/6)، z⁶ = −64، zⁿ تخيلي صرف ⇔ n = 6k + 3."
            ),
            MathExercise(
                id = "cx_ex7",
                unitId = "bac_complex",
                title = "تحديد عناصر تشابه مباشر وتوظيفه",
                difficulty = ExerciseDifficulty.BAC,
                tag = "موضوع بكالوريا",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "ليكن التحويل S المعرّف بـ z' = (1 + i)z + 2.",
                formulaDisplay = "S : z' = (1 + i)z + 2",
                subQuestions = listOf(
                    "حدّد طبيعة S وعناصره المميّزة (المركز، النسبة، الزاوية).",
                    "عيّن لاحقة صورة النقطة A(1 − i) بالتحويل S.",
                    "عيّن صورة الدائرة (C) التي مركزها A ونصف قطرها 3."
                ),
                hints = listOf("المركز يحقق ω = (1+i)ω + 2 ⇔ −iω = 2 ⇔ ω = 2i."),
                solutionSteps = listOf(
                    "a = 1 + i = √2·e^(iπ/4) ⇒ تشابه مباشر نسبته k = √2 وزاويته θ = π/4.",
                    "المركز: ω = 2/(−i) = 2i.",
                    "z_A' = (1+i)(1−i) + 2 = 2 + 2 = 4 ⇒ A'(4,0).",
                    "صورة الدائرة هي دائرة مركزها A'(4,0) ونصف قطرها R' = k·R = 3√2."
                ),
                finalAnswer = "تشابه مركزه Ω(0,2)، نسبته √2، زاويته π/4، وصورة (C) دائرة مركزها A'(4,0) ونصف قطرها 3√2."
            ),
            MathExercise(
                id = "cx_ex8",
                unitId = "bac_complex",
                title = "إيجاد عبارة دوران من مركز وزاوية",
                difficulty = ExerciseDifficulty.MEDIUM,
                tag = "تطبيق مباشر",
                streams = BacStream.SCIENTIFIC_ONLY,
                statement = "R دوران مركزه Ω(1 + 2i) وزاويته −π/2.",
                formulaDisplay = "z' - ω = e^(iθ)(z - ω)",
                subQuestions = listOf(
                    "اكتب العبارة المركبة للدوران R.",
                    "احسب لاحقة B صورة A(3 + 2i) بالدوران R.",
                    "تحقّق أن المثلث ΩAB قائم ومتساوي الساقين في Ω."
                ),
                hints = listOf("e^(-iπ/2) = −i."),
                solutionSteps = listOf(
                    "z' − (1+2i) = −i(z − 1 − 2i) = −iz + i − 2 ⇒ z' = −iz − 1 + 3i.",
                    "z_B = −i(3+2i) − 1 + 3i = −3i + 2 − 1 + 3i = 1.",
                    "(z_B − ω)/(z_A − ω) = −i ⇒ ΩB = ΩA والزاوية −π/2."
                ),
                finalAnswer = "z' = −iz − 1 + 3i، و z_B = 1."
            ),
            MathExercise(
                id = "cx_ex9",
                unitId = "bac_complex",
                title = "مسألة توليفية: معادلة + مثلث + تحاكي (شعبة رياضيات)",
                difficulty = ExerciseDifficulty.BAC,
                tag = "تحدي أبطال",
                streams = BacStream.MATH_TECH,
                statement = "في المستوي المركب نضع z_A = 1، z_B = −1/2 + i√3/2، z_C = z̄_B.",
                formulaDisplay = "z_A = 1  |  z_B = e^(i2π/3)  |  z_C = e^(-i2π/3)",
                subQuestions = listOf(
                    "تحقّق أن z_A, z_B, z_C هي جذور المعادلة z³ − 1 = 0.",
                    "استنتج قيمة 1 + z_B + z_C.",
                    "بيّن أن المثلث ABC متقايس الأضلاع ومركزه O."
                ),
                hints = listOf("z³ − 1 = (z−1)(z²+z+1)."),
                solutionSteps = listOf(
                    "(e^(±i2π/3))³ = e^(±i2π) = 1 و 1³ = 1.",
                    "z_B و z_C يحققان z² + z + 1 = 0، وأيضاً مباشرة: 1 + (−1/2 + i√3/2) + (−1/2 − i√3/2) = 0.",
                    "|z_A|=|z_B|=|z_C|=1 والزوايا المركزية كلها 2π/3 ⇒ متقايس الأضلاع ومركز ثقله O."
                ),
                finalAnswer = "1 + z_B + z_C = 0، والمثلث ABC متقايس الأضلاع مركزه O."
            )
        ),
        quizzes = listOf(
            MathQuizQuestion("cx_q1", "bac_complex", "ما قيمة i³ ؟", "i³ = ?", listOf("-i", "i", "-1", "1"), 0, "i³ = i²·i = (−1)·i = −i.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q2", "bac_complex", "ما مرافق العدد z = −3 + 4i ؟", "", listOf("-3 - 4i", "3 - 4i", "3 + 4i", "4 - 3i"), 0, "نعكس إشارة الجزء التخيلي فقط!", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q3", "bac_complex", "ما الجزء التخيلي للعدد z = 5 − 7i ؟", "", listOf("-7", "-7i", "7", "5"), 0, "Im(z) عدد حقيقي بدون i وهو −7.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q4", "bac_complex", "ما طويلة العدد z = 3 − 4i ؟", "|3 - 4i| = ?", listOf("5", "7", "√7", "25"), 0, "√(3² + (−4)²) = √(9 + 16) = √25 = 5.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q5", "bac_complex", "ما عمدة العدد الحقيقي السالب −5 ؟", "arg(-5) = ?", listOf("π [2π]", "0 [2π]", "-π/2 [2π]", "π/2 [2π]"), 0, "يقع على نصف المحور السالب للفواصل.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q6", "bac_complex", "ما قيمة (1 + i)² ؟", "(1 + i)² = ?", listOf("2i", "2", "0", "-2i"), 0, "1 + 2i + i² = 1 + 2i − 1 = 2i.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q7", "bac_complex", "ما قيمة e^(iπ) + 1 ؟", "e^(iπ) + 1 = ?", listOf("0", "2", "-1", "i"), 0, "متطابقة أولير الأجمل في التاريخ: e^(iπ) = −1 ⇒ −1 + 1 = 0!", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q8", "bac_complex", "ما قيمة 1/i ؟", "1/i = ?", listOf("-i", "i", "-1", "1"), 0, "1/i = i/i² = i/(−1) = −i.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q9", "bac_complex", "ما هي z·z̄ لأي عدد z = a + ib ؟", "z·z̄ = ?", listOf("a² + b²", "a² - b²", "2a", "2ib"), 0, "a² − (ib)² = a² − (−b²) = a² + b² = |z|².", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q10", "bac_complex", "إذا كان arg(z₁) = π/3 و arg(z₂) = π/6 فإن arg(z₁·z₂) =", "", listOf("π/2", "π/18", "π/6", "π"), 0, "في الضرب نجمع العمد: π/3 + π/6 = π/2.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q11", "bac_complex", "إذا كان z' = z + 3 − 2i، فما نوع التحويل؟", "", listOf("انسحاب شعاعه u(3, -2)", "تحاكي نسبته 3", "دوران", "تشابه نسبته √13"), 0, "معامل z هو 1 إذن انسحاب لاحقة شعاعه b = 3 − 2i.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q12", "bac_complex", "إذا كان z' = −3z + 4، فما نوع التحويل؟", "", listOf("تحاكي نسبته −3 ومركزه 1", "دوران زاويته π", "انسحاب", "تناظر محوري"), 0, "a = −3 ∈ ℝ*\\{1} ⇒ تحاكي نسبته −3 ومركزه 4/(1−(−3)) = 1.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q13", "bac_complex", "ما قيمة |e^(iθ)| دائماً (لأي θ حقيقي)؟", "|e^(iθ)| = ?", listOf("1", "θ", "cos θ", "2"), 0, "√(cos²θ + sin²θ) = √1 = 1 دائماً.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q14", "bac_complex", "ما قيمة cos(π/3) + i·sin(π/3) ؟", "", listOf("1/2 + i√3/2", "√3/2 + i/2", "√2/2 + i√2/2", "-1/2 + i√3/2"), 0, "π/3 = 60° ⇒ cos = 1/2 و sin = √3/2.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q15", "bac_complex", "مجموعة النقط |z − 1| = |z + i| هي:", "", listOf("محور القطعة [AB] حيث A(1,0) و B(0,-1)", "دائرة مركزها O", "مستقيم يوازي المحورين", "نقطة واحدة"), 0, "AM = BM هي تعريف محور القطعة.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q16", "bac_complex", "إذا كان (z_C − z_A)/(z_B − z_A) = −2i، فالمثلث ABC:", "", listOf("قائم في A فقط", "قائم ومتساوي الساقين", "متقايس الأضلاع", "النقط على استقامة واحدة"), 0, "الطويلة 2 ≠ 1 إذن غير متساوي الساقين، والزاوية −π/2 إذن قائم في A.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q17", "bac_complex", "حل المعادلة z² + 9 = 0 في ℂ هو:", "", listOf("3i و -3i", "3 و -3", "9i و -9i", "لا يوجد حلول"), 0, "z² = −9 = (3i)² ⇒ z = ±3i.", streams = BacStream.SCIENTIFIC_ONLY),
            MathQuizQuestion("cx_q18", "bac_complex", "ما قيمة i⁴⁰ + i⁴¹ + i⁴² + i⁴³ ؟", "", listOf("0", "1", "i", "-1"), 0, "مجموع أربع قوى متتالية للعدد i يساوي دائماً 1 + i − 1 − i = 0!", streams = BacStream.SCIENTIFIC_ONLY)
        ),
        formulas = listOf(
            MathFormulaCard("cx_f1", "bac_complex", "أساسيات", "قاعدة القوى", "i² = -1  |  i³ = -i  |  i⁴ = 1", "باقي القسمة على 4 يحدّد كل شيء!", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f2", "bac_complex", "جبر", "المرافق والطويلة", "z·z̄ = |z|² = a² + b²", "اضرب أي كسر في مرافق المقام ليصفى!", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f3", "bac_complex", "مثلثي وأسي", "الشكل الأسي", "z = r(cos θ + i sin θ) = r·e^(iθ)", "الطويلة برا، والزاوية فوق الـ e.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f4", "bac_complex", "موافر وأولير", "دستور موافر", "(e^(iθ))ⁿ = e^(inθ) = cos(nθ) + i sin(nθ)", "الأس ينزل يضرب الزاوية.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f5", "bac_complex", "موافر وأولير", "صيغتا أولير", "cos θ = (e^(iθ)+e^(-iθ))/2  |  sin θ = (e^(iθ)-e^(-iθ))/(2i)", "الـ sin دائماً معه i في المقام!", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f6", "bac_complex", "معادلات", "المميز السالب", "Δ < 0 ⇒ z = (-b ± i√|Δ|) / (2a)", "استبدل السالب بـ i وكمّل عادي.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f7", "bac_complex", "هندسة", "المسافة والزاوية", "AB = |z_B-z_A|  |  (AB⃗,AC⃗) = arg((z_C-z_A)/(z_B-z_A))", "النهاية ناقص البداية!", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f8", "bac_complex", "تحويلات", "العبارة العامة", "z' = az + b  |  ω = b/(1-a)", "a=1 انسحاب | a حقيقي تحاكي | |a|=1 دوران | غير ذلك تشابه.", BacStream.SCIENTIFIC_ONLY),
            MathFormulaCard("cx_f9", "bac_complex", "مجموعات نقط", "دائرة ومحور", "|z-z_A|=R دائرة  |  |z-z_A|=|z-z_B| محور [AB]", "ثابت = دائرة، مساواة = محور.", BacStream.SCIENTIFIC_ONLY)
        )
    )
}
