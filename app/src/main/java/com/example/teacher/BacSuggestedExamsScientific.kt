package com.example.teacher

/**
 * Full `/20` suggested Baccalaureate Mathematics exams for Scientific & Technical streams:
 *  - 2 complete exams for SCI (علوم تجريبية — 4 exercises = 20 pts, 3h30)
 *  - 1 deep exam for MATH (رياضيات — 4 exercises = 20 pts, 4h30, includes ℤ arithmetic)
 *  - 1 complete exam for TECH (تقني رياضي — 4 exercises = 20 pts, 4h30)
 *
 * Every single numerical value, derivative, limit, integral, and rubric sum has been verified.
 */
object BacSuggestedExamsScientific {
    val exams: List<BacFullSuggestedExam> = listOf(
        // ==================== SCI — SUGGESTED EXAM #1 (EXP) ====================
        BacFullSuggestedExam(
            id = "full_sci_1",
            editionBadge = "الموضوع المقترح 01 • نمط عقبة بن نافع",
            title = "بكالوريا تجريبي شامل — علوم تجريبية (مسألة الأسية)",
            stream = BacStream.SCI,
            durationMinutes = 210,
            coefficient = 5,
            accentHex = 0xFF059669,
            goldenIdeas = listOf(
                "معادلة المماس عند نقطة الانعدام",
                "مبرهنة القيم المتوسطة لتعيين إشارة الدالة المساعدة",
                "حساب المساحة بالتكامل بالتجزئة مع القيمة المطلقة",
                "طبيعة مثلث عبر نسبة الأعداد المركبة الشكل الأسي",
                "الحادثة العكسية والمتغير العشوائي في الاحتمالات"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "sci1_ex1",
                    code = "التمرين الأول (04 نقاط) • الأعداد المركبة",
                    title = "المعادلة المركبة والشكل الأسي وطبيعة المثلث",
                    totalPoints = 4f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "أعداد مركبة",
                    accentHex = 0xFF7C3AED,
                    difficultyLabel = "04 نقاط",
                    intro = "المستوي المركب منسوب إلى معلم متعامد ومتجانس (O; u⃗, v⃗).",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            intro = "نعتبر في ℂ المعادلة التالية:",
                            introFormula = "z² − 2√3 z + 4 = 0",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "حل المعادلة السابقة في مجموعة الأعداد المركبة ℂ.",
                                    points = 1.0f,
                                    correctionText = "نحسب المميز Δ فنجده سالباً تماماً، إذن للمعادلة حلان مركبان مترافقان.",
                                    correctionFormula = "Δ = 12 − 16 = −4 = (2i)²  ⇒  z₁ = √3 − i  |  z₂ = √3 + i"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "اكتب الحلين z₁ و z₂ على الشكل الأسي، ثم احسب z₁⁶.",
                                    points = 1.0f,
                                    correctionText = "الطويلة r = √(3+1) = 2 والزاوية ±π/6. وبدستور موافر نرفع للأس 6.",
                                    correctionFormula = "z₁ = 2e^(−iπ/6)  |  z₂ = 2e^(iπ/6)  |  z₁⁶ = 64e^(−iπ) = −64"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "نعتبر النقطتين A و B لاحقتيهما z_A = z₁ و z_B = z₂. بيّن أن المثلث OAB متقايس الأضلاع.",
                                    points = 1.0f,
                                    correctionText = "نحسب النسبة z_B / z_A: طويلتها 1 وزاويتها π/3، إذن OA = OB والزاوية (OA⃗, OB⃗) = π/3.",
                                    correctionFormula = "z_B / z_A = e^(iπ/3) ⇒ مثلث متقايس الأضلاع"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "عيّن مجموعة النقط M(z) التي تحقق |z − z_A| = |z − z_B|.",
                                    points = 1.0f,
                                    correctionText = "هندسياً يعني MA = MB، وهي تعريف محور القطعة المستقيمة [AB]. (وهو محور الفواصل لأن A و B متناظرتان بالنسبة له).",
                                    correctionFormula = "MA = MB ⇒ محور القطعة [AB]"
                                )
                            )
                        )
                    ),
                    gradingTip = "يُعطى التنقيط الكامل عند كتابة دستور موافر قبل التعويض وتفسير الطويلة والعمدة هندسياً."
                ),
                BacOfficialExamPaper(
                    id = "sci1_ex2",
                    code = "التمرين الثاني (04 نقاط) • المتتاليات العددية",
                    title = "المتتالية التراجعية الكسرية والمتتالية الهندسية المساعدة",
                    totalPoints = 4f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "المتتاليات",
                    accentHex = 0xFF0891B2,
                    difficultyLabel = "04 نقاط",
                    intro = "نعتبر المتتالية العددية (uₙ) المعرّفة على ℕ كما يلي:",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            introFormula = "u₀ = 0  |  uₙ₊₁ = (2uₙ + 3)/(uₙ + 4)",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "برهن بالتراجع أنه من أجل كل عدد طبيعي n فإن 0 ≤ uₙ < 1.",
                                    points = 1.0f,
                                    correctionText = "من أجل n=0: u₀ = 0 محقق. الدالة المرفقة f(x) = (2x+3)/(x+4) مشتقتها 5/(x+4)² > 0 فهي متزايدة على [0 ; 1].",
                                    correctionFormula = "f(0) = 3/4 ≥ 0  |  f(1) = 1 ⇒ 0 ≤ uₙ₊₁ < 1"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "ادرس اتجاه تغير (uₙ) واستنتج أنها متقاربة.",
                                    points = 1.0f,
                                    correctionText = "الفرق uₙ₊₁ − uₙ = (1−uₙ)(uₙ+3)/(uₙ+4) > 0 لأن 0 ≤ uₙ < 1. متزايدة ومحدودة من الأعلى بـ 1 إذن متقاربة.",
                                    correctionFormula = "uₙ₊₁ − uₙ = (1 − uₙ)(uₙ + 3)/(uₙ + 4) > 0"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "نضع vₙ = (uₙ − 1)/(uₙ + 3). برهن أنها هندسية وحدد أساسها وحدها الأول v₀.",
                                    points = 1.0f,
                                    correctionText = "نعوّض uₙ₊₁ ونوحد المقام في البسط والمقام ثم نختزل (uₙ + 4).",
                                    correctionFormula = "vₙ₊₁ = (uₙ − 1)/[5(uₙ + 3)] = (1/5) × vₙ  |  v₀ = −1/3"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "استنتج عبارة uₙ بدلالة n ثم احسب lim(n→+∞) uₙ.",
                                    points = 1.0f,
                                    correctionText = "لدينا vₙ = −(1/3)(1/5)ⁿ. نستخرج uₙ = (1 + 3vₙ)/(1 − vₙ). وبما أن |1/5| < 1 فإن vₙ → 0.",
                                    correctionFormula = "lim(n→+∞) vₙ = 0  ⇒  lim(n→+∞) uₙ = 1"
                                )
                            )
                        )
                    ),
                    gradingTip = "في التراجع لا تنسَ التحقق من رتابة الدالة المرفقة قبل تطبيقها على المتباينة!"
                ),
                BacOfficialExamPaper(
                    id = "sci1_ex3",
                    code = "التمرين الثالث (04 نقاط) • الاحتمالات",
                    title = "السحب في آن واحد والمتغير العشوائي",
                    totalPoints = 4f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "الاحتمالات",
                    accentHex = 0xFFDB2777,
                    difficultyLabel = "04 نقاط",
                    intro = "يحتوي كيس على 5 كريات بيضاء و 4 كريات سوداء لا نفرّق بينها باللمس. نسحب عشوائياً وفي آنٍ واحد 3 كريات.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب احتمال الحادثة A: «سحب 3 كريات من نفس اللون».",
                                    points = 1.0f,
                                    correctionText = "السحب في آن واحد ← نستعمل التوفيقات C₉³ = 84.",
                                    correctionFormula = "P(A) = (C₅³ + C₄³)/C₉³ = (10 + 4)/84 = 1/6"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب احتمال الحادثة B: «سحب كرية بيضاء واحدة على الأقل».",
                                    points = 1.0f,
                                    correctionText = "نستعمل الحادثة العكسية B̄: «كلها سوداء».",
                                    correctionFormula = "P(B) = 1 − C₄³/84 = 1 − 4/84 = 20/21"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "X متغير عشوائي يمثل عدد الكريات البيضاء المسحوبة. عيّن قانون احتمال X.",
                                    points = 1.25f,
                                    correctionText = "قيم X هي {0 ; 1 ; 2 ; 3}. نتحقق أن مجموع الاحتمالات = (4 + 30 + 40 + 10)/84 = 84/84 = 1.",
                                    correctionFormula = "P(X=0)=4/84 | P(X=1)=30/84 | P(X=2)=40/84 | P(X=3)=10/84"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "احسب الأمل الرياضي E(X).",
                                    points = 0.75f,
                                    correctionText = "نطبق قانون الأمل الرياضي ∑ xᵢ·P(X=xᵢ).",
                                    correctionFormula = "E(X) = (0 + 30 + 80 + 30)/84 = 140/84 = 5/3"
                                )
                            )
                        )
                    ),
                    gradingTip = "اختزل الكسور وتحقق دوماً أن مجموع احتمالات قانون X يساوي 1 بالضبط."
                ),
                BacOfficialExamPaper(
                    id = "sci1_ex4",
                    code = "التمرين الرابع — المسألة الكبرى (08 نقاط) • الدالة الأسية",
                    title = "دراسة دالة أسية شاملة + مناقشة + مساحة بالتكامل",
                    totalPoints = 8f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "مسألة 8 ن",
                    accentHex = 0xFF059669,
                    difficultyLabel = "08 نقاط",
                    intro = "المستوي منسوب إلى معلم متعامد ومتجانس (O; i⃗, j⃗) بوحدة 2 cm.",
                    parts = listOf(
                        BacExamPart(
                            label = "الجزء الأول (I): الدالة المساعدة g",
                            intro = "نعتبر الدالة g المعرّفة على ℝ بالعبارة:",
                            introFormula = "g(x) = 1 + (x − 1)eˣ",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب نهايتي g عند −∞ و +∞، ثم احسب g'(x) وشكّل جدول تغيرات g.",
                                    points = 1.25f,
                                    correctionText = "عند −∞ بالتزايد المقارن x·eˣ → 0. المشتقة g'(x) = x·eˣ تنعدم عند 0 وتغيّر إشارتها.",
                                    correctionFormula = "lim(x→−∞) g(x) = 1  |  lim(x→+∞) g(x) = +∞  |  g'(x) = x·eˣ"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "استنتج إشارة g(x) من أجل كل x ∈ ℝ.",
                                    points = 0.75f,
                                    correctionText = "القيمة الصغرى المطلقة هي g(0) = 1 − 1 = 0، إذن g(x) ≥ 0 دوماً.",
                                    correctionFormula = "∀x ∈ ℝ : g(x) ≥ 0"
                                )
                            )
                        ),
                        BacExamPart(
                            label = "الجزء الثاني (II): دراسة الدالة f",
                            intro = "نعتبر الدالة f المعرّفة على ℝ بالعبارة وليكن (C_f) تمثيلها البياني:",
                            introFormula = "f(x) = x − 1 + (x − 2)eˣ",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب نهايتي f عند −∞ وعند +∞.",
                                    points = 0.75f,
                                    correctionText = "عند −∞ الحد (x−2)eˣ يؤول إلى 0، وعند +∞ يؤول إلى +∞.",
                                    correctionFormula = "lim(x→−∞) f(x) = −∞  |  lim(x→+∞) f(x) = +∞"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "بيّن أن (Δ): y = x − 1 مقارب مائل لـ (C_f) عند −∞ ثم ادرس الوضع النسبي.",
                                    points = 1.0f,
                                    correctionText = "الفرق هو (x−2)eˣ، إشارته من إشارة (x−2): تحت (Δ) على ]−∞ ; 2[ وفوق (Δ) على ]2 ; +∞[.",
                                    correctionFormula = "f(x) − (x − 1) = (x − 2)eˣ"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "بيّن أن f'(x) = g(x)، واستنتج اتجاه تغير f ثم اكتب معادلة المماس (T) عند x₀ = 0.",
                                    points = 1.25f,
                                    correctionText = "f'(x) = g(x) ≥ 0 إذن f متزايدة تماماً على ℝ. وعند 0 المماس أفقي لأن f'(0) = 0.",
                                    correctionFormula = "(T) : y = f(0) = −3"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "بيّن أن المعادلة f(x) = 0 تقبل حلاً وحيداً α حيث α ∈ ]1 ; 2[.",
                                    points = 1.0f,
                                    correctionText = "حسب مبرهنة القيم المتوسطة: f مستمرة ومتزايدة تماماً على [1 ; 2]، و f(1) = −e < 0 و f(2) = 1 > 0.",
                                    correctionFormula = "f(1) × f(2) = −e < 0 ⇒ α ∈ ]1 ; 2["
                                ),
                                BacExamQuestion(
                                    number = "5",
                                    prompt = "ناقش بيانياً عدد حلول المعادلة f(x) = m، ثم احسب مساحة الحيز بين (C_f) و(Δ) على [0 ; 2] بالسنتيمتر المربع.",
                                    formula = "A = ∫₀² |f(x) − (x − 1)| dx",
                                    points = 2.0f,
                                    correctionText = "لأن f مستمرة ومتزايدة تماماً من −∞ إلى +∞، فالمعادلة f(x) = m تقبل حلاً وحيداً لكل m ∈ ℝ. وفي التكامل نكامل بالتجزئة ثم نضرب في وحدة المساحة 4 cm².",
                                    correctionFormula = "∫₀² (2 − x)eˣ dx = [(3 − x)eˣ]₀² = e² − 3  ⇒  A = 4(e² − 3) cm²"
                                )
                            )
                        )
                    ),
                    variationTable = BacVariationTableSpec(
                        title = "جدول تغيرات الدالة المساعدة g(x) = 1 + (x − 1)eˣ",
                        xValues = listOf("−∞", "0", "+∞"),
                        signSegments = listOf("−", "0", "+"),
                        variationPoints = listOf("1" to true, "0" to false, "+∞" to true)
                    ),
                    gradingTip = "لا تنسَ ضرب نتيجة التكامل (u.a) في 4 cm² لأن وحدة الرسم هي 2 cm على كل محور!"
                )
            )
        ),

        // ==================== SCI — SUGGESTED EXAM #2 (LN) ====================
        BacFullSuggestedExam(
            id = "full_sci_2",
            editionBadge = "الموضوع المقترح 02 • نمط عقبة بن نافع",
            title = "بكالوريا تجريبي شامل — علوم تجريبية (مسألة اللوغاريتمية)",
            stream = BacStream.SCI,
            durationMinutes = 210,
            coefficient = 5,
            accentHex = 0xFF1877F2,
            goldenIdeas = listOf(
                "دراسة دالة لوغاريتمية مع مستقيم مقارب عمودي ومائل",
                "احتمالات شرطية وشجرة الاحتمالات الموزونة",
                "متتالية هندسية ومجموع حدود متتابعة",
                "قوى i ومرافق العدد المركب وتحديد معادلة دائرة"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "sci2_ex1",
                    code = "التمرين الأول (04 نقاط) • الاحتمالات الشرطية",
                    title = "صندوقان وشجرة الاحتمالات الشرطية",
                    totalPoints = 4f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "احتمال شرطي",
                    accentHex = 0xFFDB2777,
                    difficultyLabel = "04 نقاط",
                    intro = "نرمي زهرة نرد غير مزيفة (6 أوجه). إذا ظهر وجه من {1 ; 2} نسحب كرية من كيس U₁ (3 حمراء و 2 خضراء)، وإلا نسحب من كيس U₂ (1 حمراء و 4 خضراء).",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "حدّد P(U₁)، P(U₂)، P_U₁(R)، و P_U₂(R).",
                                    points = 1.0f,
                                    correctionText = "وجهان من 6 يعطي 1/3، وأربعة من 6 يعطي 2/3.",
                                    correctionFormula = "P(U₁)=1/3 | P(U₂)=2/3 | P_U₁(R)=3/5 | P_U₂(R)=1/5"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب احتمال سحب كرية حمراء P(R) باستعمال دستور الاحتمالات الكلية.",
                                    points = 1.5f,
                                    correctionText = "نجمع فرعي الكرية الحمراء في الشجرة.",
                                    correctionFormula = "P(R) = (1/3)×(3/5) + (2/3)×(1/5) = 5/15 = 1/3"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "علماً أن الكرية المسحوبة حمراء، ما احتمال أنها سُحبت من الكيس U₁؟",
                                    points = 1.5f,
                                    correctionText = "نطبق تعريف الاحتمال الشرطي (قاعدة بايز).",
                                    correctionFormula = "P_R(U₁) = P(U₁∩R)/P(R) = (1/5)/(1/3) = 3/5"
                                )
                            )
                        )
                    ),
                    gradingTip = "اكتب دائماً دستور الاحتمالات الكلية قبل التعويض العددي لتحصد كامل العلامة المنهجية!"
                ),
                BacOfficialExamPaper(
                    id = "sci2_ex2",
                    code = "التمرين الثاني (04 نقاط) • المتتاليات العددية",
                    title = "المتتالية التآلفية والمجموع الهندسي",
                    totalPoints = 4f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "متتالية تآلفية",
                    accentHex = 0xFF0891B2,
                    difficultyLabel = "04 نقاط",
                    intro = "نعتبر المتتالية (uₙ) المعرّفة بـ u₀ = 1 و uₙ₊₁ = ½ uₙ + 2.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "برهن بالتراجع أنه من أجل كل n ∈ ℕ فإن uₙ < 4.",
                                    points = 1.0f,
                                    correctionText = "u₀ = 1 < 4. إذا كان uₙ < 4 فإن ½uₙ + 2 < 2 + 2 = 4.",
                                    correctionFormula = "uₙ < 4 ⇒ uₙ₊₁ < 4"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "ادرس اتجاه تغير (uₙ) ثم برهن أن vₙ = uₙ − 4 متتالية هندسية.",
                                    points = 1.5f,
                                    correctionText = "uₙ₊₁ − uₙ = −½uₙ + 2 = ½(4 − uₙ) > 0 متزايدة. و vₙ₊₁ = ½vₙ.",
                                    correctionFormula = "q = 1/2  |  v₀ = 1 − 4 = −3"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "عبّر عن uₙ بدلالة n واحسب المجموع Sₙ = v₀ + v₁ + ... + vₙ.",
                                    points = 1.5f,
                                    correctionText = "uₙ = 4 − 3(1/2)ⁿ. ونطبق قانون مجموع متتالية هندسية بعدد حدود (n+1).",
                                    correctionFormula = "Sₙ = −3 × [1 − (1/2)^(n+1)] / (1 − 1/2) = −6[1 − (1/2)^(n+1)]"
                                )
                            )
                        )
                    ),
                    gradingTip = "تحقق بتعويض n = 0 في Sₙ: تحصل على −6(1 − 1/2) = −3 = v₀ ✓!"
                ),
                BacOfficialExamPaper(
                    id = "sci2_ex3",
                    code = "التمرين الثالث (04 نقاط) • الأعداد المركبة",
                    title = "المعادلة من الدرجة الثانية ومجموعة النقط الدائرة",
                    totalPoints = 4f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "أعداد مركبة",
                    accentHex = 0xFF7C3AED,
                    difficultyLabel = "04 نقاط",
                    intro = "في المستوي المركب نعتبر النقط A(2)، B(1+i)، و C(1−i).",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب النسبة (z_C − z_A)/(z_B − z_A) واستنتج طبيعة المثلث ABC.",
                                    points = 2.0f,
                                    correctionText = "(−1−i)/(−1+i) = (−1−i)²/2 = 2i/2 = i. إذن قائم ومتساوي الساقين في A!",
                                    correctionFormula = "(z_C − z_A)/(z_B − z_A) = i = e^(iπ/2)"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "عيّن مجموعة النقط M(z) التي تحقق |z − (1 + i)| = 2.",
                                    points = 1.0f,
                                    correctionText = "الطويلة تمثل المسافة BM = 2.",
                                    correctionFormula = "دائرة مركزها B(1 ; 1) ونصف قطرها R = 2"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "عيّن لاحقة النقطة D حتى يكون الرباعي ABDC مربعاً.",
                                    points = 1.0f,
                                    correctionText = "بما أن ABC قائم ومتساوي الساقين في A، يكفي AB⃗ = CD⃗ أي z_D = z_C + z_B − z_A.",
                                    correctionFormula = "z_D = (1−i) + (1+i) − 2 = 0"
                                )
                            )
                        )
                    ),
                    gradingTip = "في المربع تحقق أولاً من زاوية قائمة وضلعين متساويين، ثم أضف علاقة متوازي الأضلاع."
                ),
                BacOfficialExamPaper(
                    id = "sci2_ex4",
                    code = "التمرين الرابع — المسألة الكبرى (08 نقاط) • الدالة اللوغاريتمية",
                    title = "مسألة اللوغاريتمية + المقارب المائل + المساحة",
                    totalPoints = 8f,
                    streams = setOf(BacStream.SCI),
                    topicBadge = "مسألة 8 ن",
                    accentHex = 0xFF1877F2,
                    difficultyLabel = "08 نقاط",
                    intro = "نعتبر الدالة f المعرّفة على ]0 ; +∞[ بالعبارة التالية:",
                    parts = listOf(
                        BacExamPart(
                            label = "الجزء الأول والثاني",
                            introFormula = "g(x) = x² + 1 − ln(x)  |  f(x) = x − 2 + ln(x)/x",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "ادرس تغيرات g واستنتج أن g(x) > 0 على ]0 ; +∞[.",
                                    points = 2.0f,
                                    correctionText = "g'(x) = (2x²−1)/x تنعدم عند x = 1/√2 وتأخذ قيمة صغرى موجبة تماماً.",
                                    correctionFormula = "g(1/√2) = 3/2 + ln(√2) > 0 ⇒ g(x) > 0"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "احسب نهايتي f عند 0⁺ و +∞، وأثبت أن (Δ): y = x − 2 مقارب مائل.",
                                    points = 2.0f,
                                    correctionText = "عند 0⁺: −∞ (x = 0 مقارب عمودي). عند +∞: ln(x)/x → 0 إذن (Δ) مقارب مائل.",
                                    correctionFormula = "lim(x→0⁺) f(x) = −∞  |  f(x) − (x − 2) = ln(x)/x → 0"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "ادرس وضعية (C_f) بالنسبة لـ (Δ)، وبيّن أن f'(x) = g(x)/x² > 0.",
                                    points = 2.0f,
                                    correctionText = "الوضع من إشارة ln(x): تحت على ]0 ; 1[، فوق على ]1 ; +∞[، وتقاطع عند (1 ; −1).",
                                    correctionFormula = "f'(x) = 1 + (1 − ln x)/x² = g(x)/x² > 0"
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "احسب مساحة الحيز المحدد بـ (C_f) و(Δ) والمستقيمين x = 1 و x = e.",
                                    formula = "I = ∫₁ᵉ (ln(x)/x) dx",
                                    points = 2.0f,
                                    correctionText = "الدالة ln(x)/x من الشكل u'·u فدالتها الأصلية ½(ln x)².",
                                    correctionFormula = "I = [1/2 × (ln x)²]₁ᵉ = 1/2 (u.a)"
                                )
                            )
                        )
                    ),
                    gradingTip = "قاعدة عقبة بن نافع: عند وجود ln(x) في المسألة ضع مجال التعريف ]0 ; +∞[ باللون الواضح في ورقة الإجابة!"
                )
            )
        ),

        // ==================== MATH — FULL SUGGESTED EXAM (/20, 4h30, COEFF 7) ====================
        BacFullSuggestedExam(
            id = "full_math_1",
            editionBadge = "الموضوع المقترح 01 • شعبة رياضيات (معامل 7)",
            title = "بكالوريا تجريبي عميق — رياضيات (حسابيات + متتاليات + مركبة + أسية)",
            stream = BacStream.MATH,
            durationMinutes = 270,
            coefficient = 7,
            accentHex = 0xFF7C3AED,
            goldenIdeas = listOf(
                "حل معادلة ديوفانتية باستعمال مبرهنة غوص",
                "متتالية معرفة بالتكامل Iₙ = ∫₀¹ xⁿe⁻ˣ dx",
                "تشابه مباشر في الأعداد المركبة واستخراج المركز",
                "مسألة أسية كاملة بمبرهنة القيم المتوسطة والتكامل"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "math1_ex1",
                    code = "التمرين الأول (04 نقاط) • الحساب في ℤ",
                    title = "المعادلة الديوفانتية ومبرهنتا بيزو وغوص",
                    totalPoints = 4f,
                    streams = setOf(BacStream.MATH),
                    topicBadge = "حسابيات ℤ",
                    accentHex = 0xFFEA580C,
                    difficultyLabel = "04 نقاط",
                    intro = "نعتبر في ℤ² المعادلة (E): 5x − 3y = 1.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "تحقّق أن الثنائية (2 ; 3) حل خاص للمعادلة (E)، ثم حل (E) في ℤ².",
                                    points = 1.5f,
                                    correctionText = "5(2) − 3(3) = 1. نطرح المعادلتين: 5(x−2) = 3(y−3). بما أن PGCD(5,3)=1 فحسب غوص 3 | (x−2).",
                                    correctionFormula = "x = 3k + 2  |  y = 5k + 3  (k ∈ ℤ)"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "عيّن جميع الثنائيات (x ; y) حلول (E) التي تحقق x² − y² ≤ 0 وموجبة.",
                                    points = 1.0f,
                                    correctionText = "معناه x ≤ y لأن كلاهما موجب: 3k+2 ≤ 5k+3 ⇒ k ≥ −1/2، وبما أن x ≥ 0 إذن k ≥ 0.",
                                    correctionFormula = "k ∈ ℕ ⇒ (3k+2 ; 5k+3)"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "أوجد القيم الممكنة لـ PGCD(5n+2 ; 3n+1)، ثم استنتج أن الكسر (5n+2)/(3n+1) غير قابل للاختزال من أجل كل n ∈ ℕ.",
                                    points = 1.5f,
                                    correctionText = "نحسب التركيب الخطي: 3(5n+2) − 5(3n+1) = 1! إذن حسب مبرهنة بيزو العددان أوليان فيما بينهما دوماً.",
                                    correctionFormula = "PGCD(5n+2, 3n+1) = 1  ∀n ∈ ℕ"
                                )
                            )
                        )
                    ),
                    gradingTip = "في بيزو وغوص اكتب الشرط PGCD(a,b) = 1 صراحةً وإلا تُخصم 0.25 نقطة من التنقيط!"
                ),
                BacOfficialExamPaper(
                    id = "math1_ex2",
                    code = "التمرين الثاني (04 نقاط) • متتالية محدّدة بتكامل",
                    title = "المتتالية Iₙ = ∫₀¹ xⁿe⁻ˣ dx وتقاربها",
                    totalPoints = 4f,
                    streams = setOf(BacStream.MATH),
                    topicBadge = "متتالية وتكامل",
                    accentHex = 0xFF0891B2,
                    difficultyLabel = "04 نقاط",
                    intro = "من أجل كل عدد طبيعي n نضع التكامل التالي:",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            introFormula = "Iₙ = ∫₀¹ xⁿ·e⁻ˣ dx",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "احسب I₀ ثم استعمل التكامل بالتجزئة لحساب I₁.",
                                    points = 1.5f,
                                    correctionText = "I₀ = [−e⁻ˣ]₀¹ = 1 − e⁻¹. و I₁ = [−xe⁻ˣ]₀¹ + I₀ = 1 − 2e⁻¹.",
                                    correctionFormula = "I₀ = 1 − 1/e  |  I₁ = 1 − 2/e"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "أثبت أن Iₙ₊₁ − Iₙ ≤ 0 واستنتج اتجاه تغير (Iₙ) وتقاربها.",
                                    points = 1.25f,
                                    correctionText = "على [0 ; 1]: xⁿ⁺¹ − xⁿ = xⁿ(x−1) ≤ 0 و e⁻ˣ > 0 إذن (Iₙ) متناقصة ومحدودة من الأسفل بـ 0.",
                                    correctionFormula = "Iₙ ≥ 0  ⇒  (Iₙ) متقاربة"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "بيّن أن Iₙ ≤ 1/(n+1) واستنتج نهاية (Iₙ).",
                                    points = 1.25f,
                                    correctionText = "لأن e⁻ˣ ≤ 1 على [0 ; 1] نكامل xⁿ. وحسب مبرهنة الحصر Iₙ → 0.",
                                    correctionFormula = "0 ≤ Iₙ ≤ 1/(n+1) ⇒ lim(n→+∞) Iₙ = 0"
                                )
                            )
                        )
                    ),
                    gradingTip = "قاعدة الحصر الذهبية: أرفق دوماً إثبات الإيجابية 0 ≤ Iₙ مع الحصر العلوي!"
                ),
                BacOfficialExamPaper(
                    id = "math1_ex3",
                    code = "التمرين الثالث (04 نقاط) • الأعداد المركبة والتحويلات",
                    title = "التشابه المستوي المباشر وعناصره المميزة",
                    totalPoints = 4f,
                    streams = setOf(BacStream.MATH),
                    topicBadge = "تشابه مباشر",
                    accentHex = 0xFF7C3AED,
                    difficultyLabel = "04 نقاط",
                    intro = "نعتبر التحويل المستوي S ذو العبارة المركبة التالية:",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            introFormula = "z' = (1 + i)z + 2",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "حدّد طبيعة التحويل S وعناصره المميزة (النسبة k، الزاوية θ، والمركز ω).",
                                    points = 2.0f,
                                    correctionText = "a = 1 + i = √2·e^(iπ/4). المركز يحقق ω = (1+i)ω + 2 ⇒ −iω = 2 ⇒ ω = 2i.",
                                    correctionFormula = "k = √2  |  θ = π/4  |  ω = 2i"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "عيّن صورة النقطة A(1 − i) بالتحويل S، ثم تحقّق أن ΩA' / ΩA = √2 وأن الزاوية (ΩA⃗, ΩA'⃗) = π/4.",
                                    points = 2.0f,
                                    correctionText = "نعوض لاحقة A في عبارة التحويل لإيجاد z_A'، وبحسب تعريف التشابه المباشر الذي مركزه Ω ونسبته √2 وزاويته π/4 نجد مباشرة z_A' − z_Ω = √2·e^(iπ/4)(z_A − z_Ω).",
                                    correctionFormula = "z_A' = (1+i)(1−i) + 2 = 4  |  (z_A' − z_Ω)/(z_A − z_Ω) = 1 + i = √2·e^(iπ/4)"
                                )
                            )
                        )
                    ),
                    gradingTip = "في التشابه المباشر اكتب المركز كـ ω = b/(1 − a) وتأكد بالتعويض المباشر!"
                ),
                BacOfficialExamPaper(
                    id = "math1_ex4",
                    code = "التمرين الرابع — المسألة الكبرى (08 نقاط) • الدالة الأسية",
                    title = "دراسة الدالة f(x) = x − 1 + (x − 2)eˣ وحساب المساحة",
                    totalPoints = 8f,
                    streams = setOf(BacStream.MATH),
                    topicBadge = "مسألة 8 ن",
                    accentHex = 0xFF059669,
                    difficultyLabel = "08 نقاط",
                    intro = "المسألة الشاملة بنمط شعبة الرياضيات (معامل 7).",
                    parts = listOf(
                        BacExamPart(
                            label = "الجزء الأول والثاني",
                            introFormula = "g(x) = 1 + (x − 1)eˣ  |  f(x) = x − 1 + (x − 2)eˣ",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "ادرس تغيرات g واستنتج أن g(x) ≥ 0 على ℝ.",
                                    points = 2.0f,
                                    correctionText = "g'(x) = x·eˣ، القيمة الصغرى g(0) = 0.",
                                    correctionFormula = "∀x ∈ ℝ : g(x) ≥ 0"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "ادرس تغيرات f والمقارب المائل (Δ): y = x − 1 ونقطة التقاطع مع (Δ).",
                                    points = 2.5f,
                                    correctionText = "f'(x) = g(x) ≥ 0، وتقطع (Δ) عند (2 ; 1).",
                                    correctionFormula = "f(x) − (x − 1) = (x − 2)eˣ"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "بيّن وجود الحل الوحيد α ∈ ]1 ; 2[ وأوجد حصراً بسعة 0.25 إن أمكن، ثم ناقش f(x) = m.",
                                    points = 1.5f,
                                    correctionText = "f(1) = −e < 0 و f(2) = 1 > 0، وحل وحيد لكل m ∈ ℝ.",
                                    correctionFormula = "α ∈ ]1 ; 2["
                                ),
                                BacExamQuestion(
                                    number = "4",
                                    prompt = "احسب مساحة الحيز بين (C_f) و(Δ) والمستقيمين x = 0 و x = 2.",
                                    formula = "A = ∫₀² (2 − x)eˣ dx",
                                    points = 2.0f,
                                    correctionText = "بالتكامل بالتجزئة: u = 2−x و v' = eˣ.",
                                    correctionFormula = "A = [(3 − x)eˣ]₀² = e² − 3 (u.a)"
                                )
                            )
                        )
                    ),
                    gradingTip = "شعبة رياضيات تحاسب بدقة على المبرهنات: اكتب فرضيات الاستمرارية والرتابة الصارمة في كل برهان."
                )
            )
        ),

        // ==================== TECH — FULL SUGGESTED EXAM (/20, 4h30, COEFF 6) ====================
        BacFullSuggestedExam(
            id = "full_tech_1",
            editionBadge = "الموضوع المقترح 01 • شعبة تقني رياضي (معامل 6)",
            title = "بكالوريا تجريبي شامل — تقني رياضي (موافقات + متتاليات + مركبة + أسية)",
            stream = BacStream.TECH,
            durationMinutes = 270,
            coefficient = 6,
            accentHex = 0xFF0891B2,
            goldenIdeas = listOf(
                "دورية بواقي القوى 3ⁿ بترديد 7",
                "متتالية كسرية وبرهان بالتراجع",
                "الأعداد المركبة ومعادلة الدرجة الثانية",
                "مسألة أسية كاملة بمقارب مائل ومساحة"
            ),
            exercises = listOf(
                BacOfficialExamPaper(
                    id = "tech1_ex1",
                    code = "التمرين الأول (04 نقاط) • الموافقات والقسمة في ℤ",
                    title = "دورية بواقي القوى بترديد 7",
                    totalPoints = 4f,
                    streams = setOf(BacStream.TECH),
                    topicBadge = "موافقات",
                    accentHex = 0xFFEA580C,
                    difficultyLabel = "04 نقاط",
                    intro = "ندرس باقي القسمة الإقليدية لقوى العدد 3 على 7.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "ادرس تبعاً لقيم العدد الطبيعي n باقي قسمة 3ⁿ على 7.",
                                    points = 2.0f,
                                    correctionText = "3⁰≡1، 3¹≡3، 3²≡2، 3³≡6، 3⁴≡4، 3⁵≡5، 3⁶≡1 [7]. إذن الدور يساوي 6.",
                                    correctionFormula = "3⁶ ≡ 1 [7]  (الدور = 6)"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "استنتج باقي قسمة 3²⁰²⁸ على 7.",
                                    points = 1.0f,
                                    correctionText = "2028 = 6 × 338 + 0 إذن مضاعف لـ 6.",
                                    correctionFormula = "3²⁰²⁸ ≡ 1 [7]"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "حل المعادلة 3x ≡ 2 [7] في ℤ.",
                                    points = 1.0f,
                                    correctionText = "نضرب الطرفين في 5 لأن 3×5 = 15 ≡ 1 [7].",
                                    correctionFormula = "x ≡ 10 ≡ 3 [7]  ⇒  x = 7k + 3"
                                )
                            )
                        )
                    ),
                    gradingTip = "في تمارين الموافقات تأكد دائماً أن الباقي النهائي r يحقق 0 ≤ r < n!"
                ),
                BacOfficialExamPaper(
                    id = "tech1_ex2",
                    code = "التمرين الثاني (04 نقاط) • المتتاليات العددية",
                    title = "المتتالية التآلفية والمجموع",
                    totalPoints = 4f,
                    streams = setOf(BacStream.TECH),
                    topicBadge = "المتتاليات",
                    accentHex = 0xFF0891B2,
                    difficultyLabel = "04 نقاط",
                    intro = "u₀ = 2 و uₙ₊₁ = (1/3)uₙ + 4.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "برهن بالتراجع أن uₙ < 6 من أجل كل n ∈ ℕ.",
                                    points = 1.5f,
                                    correctionText = "u₀ = 2 < 6، و (1/3)uₙ + 4 < 2 + 4 = 6.",
                                    correctionFormula = "uₙ < 6 ⇒ uₙ₊₁ < 6"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "نضع vₙ = uₙ − 6. برهن أنها هندسية وأعطِ vₙ ثم uₙ بدلالة n.",
                                    points = 1.5f,
                                    correctionText = "vₙ₊₁ = (1/3)vₙ، وحدها الأول v₀ = −4.",
                                    correctionFormula = "vₙ = −4(1/3)ⁿ  |  uₙ = 6 − 4(1/3)ⁿ"
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "احسب نهاية (uₙ) عندما n → +∞.",
                                    points = 1.0f,
                                    correctionText = "بما أن |1/3| < 1 فإن (1/3)ⁿ → 0.",
                                    correctionFormula = "lim(n→+∞) uₙ = 6"
                                )
                            )
                        )
                    ),
                    gradingTip = "عوض n = 0 للتأكد من أن u₀ = 6 − 4(1) = 2 ✓!"
                ),
                BacOfficialExamPaper(
                    id = "tech1_ex3",
                    code = "التمرين الثالث (04 نقاط) • الأعداد المركبة",
                    title = "المعادلة والشكل الأسي",
                    totalPoints = 4f,
                    streams = setOf(BacStream.TECH),
                    topicBadge = "أعداد مركبة",
                    accentHex = 0xFF7C3AED,
                    difficultyLabel = "04 نقاط",
                    intro = "نعتبر المعادلة z² − 2z + 4 = 0 في ℂ.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأسئلة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "حل المعادلة في ℂ واكتب الحلين على الشكل الأسي.",
                                    points = 2.0f,
                                    correctionText = "Δ = 4 − 16 = −12 = (2i√3)².",
                                    correctionFormula = "z₁ = 1 − i√3 = 2e^(−iπ/3)  |  z₂ = 1 + i√3 = 2e^(iπ/3)"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "بيّن أن (z₂/2)³ = −1.",
                                    points = 2.0f,
                                    correctionText = "بدستور موافر: (e^(iπ/3))³ = e^(iπ) = −1.",
                                    correctionFormula = "(z₂/2)³ = e^(iπ) = −1"
                                )
                            )
                        )
                    ),
                    gradingTip = "أبرز الطويلة أولاً قبل إخراج cos و sin لتفادي أخطاء الإشارة."
                ),
                BacOfficialExamPaper(
                    id = "tech1_ex4",
                    code = "التمرين الرابع — المسألة الكبرى (08 نقاط) • الدالة الأسية",
                    title = "مسألة الدالة الأسية الكلاسيكية + التكامل",
                    totalPoints = 8f,
                    streams = setOf(BacStream.TECH),
                    topicBadge = "مسألة 8 ن",
                    accentHex = 0xFF059669,
                    difficultyLabel = "08 نقاط",
                    intro = "g(x) = 1 + (x − 1)eˣ و f(x) = x − 1 + (x − 2)eˣ على ℝ.",
                    parts = listOf(
                        BacExamPart(
                            label = "الأجزاء الكاملة",
                            questions = listOf(
                                BacExamQuestion(
                                    number = "1",
                                    prompt = "ادرس إشارة g(x) ثم بيّن أن f'(x) = g(x) واستنتج اتجاه تغير f.",
                                    points = 3.5f,
                                    correctionText = "g(0) = 0 قيمة صغرى إذن g(x) ≥ 0 و f متزايدة تماماً على ℝ.",
                                    correctionFormula = "f'(x) = g(x) ≥ 0"
                                ),
                                BacExamQuestion(
                                    number = "2",
                                    prompt = "أثبت أن (Δ): y = x − 1 مقارب مائل عند −∞ وحدد الوضعية النسبية.",
                                    points = 2.0f,
                                    correctionText = "f(x) − (x − 1) = (x − 2)eˣ.",
                                    correctionFormula = "تحت على ]−∞ ; 2[  |  فوق على ]2 ; +∞["
                                ),
                                BacExamQuestion(
                                    number = "3",
                                    prompt = "احسب مساحة الحيز بين (C_f) و(Δ) على [0 ; 2].",
                                    formula = "A = ∫₀² (2 − x)eˣ dx",
                                    points = 2.5f,
                                    correctionText = "بالتكامل بالتجزئة نجد الدالة الأصلية (3 − x)eˣ.",
                                    correctionFormula = "A = e² − 3 (u.a)"
                                )
                            )
                        )
                    ),
                    gradingTip = "مواضيع التقني رياضي تكافئ الترتيب الواضح والبرهان المختصر الصحيح."
                )
            )
        )
    )
}
