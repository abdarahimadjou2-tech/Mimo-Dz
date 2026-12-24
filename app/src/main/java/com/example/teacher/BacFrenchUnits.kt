package com.example.teacher

/**
 * Complete Algerian BAC French ("اللغة الفرنسية") — 4 exhaustive textbook-grade units
 * 16 detailed lessons • 12 BAC worked exercises • 32 quiz questions • 16 formula/template cards
 * Covering ALL 6 streams (LANG coef 5, PHILO coef 3, SCI/MATH/TECH/GESTION coef 2).
 */
object BacFrenchUnits {

    val units: List<MathUnit> = listOf(
        historicalTextUnit(),
        argumentativeTextUnit(),
        grammarAndAppealUnit(),
        compteRenduUnit()
    )

    private fun historicalTextUnit(): MathUnit {
        val uid = "fr_hist"
        return MathUnit(
            id = uid, order = 1,
            title = "Le texte historique (النص التاريخي)",
            shortTitle = "Texte historique",
            subtitle = "الحيادية • الأزمنة • Indices • Nominalisation • التضمين",
            accentHex = 0xFF2563EB, accentDarkHex = 0xFF1E40AF,
            symbolBadge = "FR", estimatedMinutes = 80, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.FRENCH,
            funIntro = "النص التاريخي هو الركيزة الأولى في بكالوريا الجزائر! أتقن صفة الكاتب (historien vs témoin)، الغاية التواصلية (visée)، قيم الأزمنة، والمؤشرات اللغوية لتحصد نقاط البناء الفكري كاملة.",
            lessons = listOf(
                MathLessonStep(
                    id = "frh_l1", title = "خصائص النص التاريخي ودور الكاتب (Historien vs Témoin)",
                    body = "كاتب النص التاريخي إما:\n• مؤرخ موضوعي (Historien objectif): يغيب ضمير المتكلم (je/nous) ويستعمل الغائب (il/ils/on) وأفعالاً محايدة ومصادر موثّقة.\n• شاهد ذاتي (Témoin subjectif): يستعمل (je/nous/mon/notre) وألفاظاً تقديرية (mélioratifs أو péjoratifs).\nالغاية التواصلية (Visée communicative): Informer sur un fait historique / Commémorer et rendre hommage aux martyrs / Dénoncer et condamner les crimes coloniaux / Expliquer les causes d'un événement.",
                    formula = "Type : historique | Visée : informer / rendre hommage / dénoncer / commémorer",
                    quickExample = "«Le 1er novembre 1954, le peuple algérien a déclenché la révolution.» (مؤرخ موضوعي، غايته الإخبار والتذكير).",
                    funnyTip = "إذا ذكر النص أسماء شهداء وتضحيات ← Visée = rendre hommage aux martyrs! وإذا ذكر التعذيب والمجازر ← Dénoncer les crimes!",
                    commonTrap = "الخلط بين مؤرخ موضوعي (historien objectif) وكاتب شاهد (témoin subjectif — يستعمل 'je/nous').",
                    checkQuestion = "ما هي الـ visée communicative لنص يصف جرائم التعذيب الاستعمارية؟",
                    checkOptions = listOf("Dénoncer / condamner les crimes coloniaux", "Faire rire le lecteur", "Donner une recette de cuisine", "Vendre un produit"),
                    checkCorrectIndex = 0,
                    checkExplanation = "عندما يبرز الكاتب بشاعة الجرائم فغايته الفضح والإدانة (dénoncer / condamner)."
                ),
                MathLessonStep(
                    id = "frh_l2", title = "قيم الأزمنة في السرد التاريخي (Présent, Passé simple, Imparfait)",
                    body = "• Le présent historique (de narration): يجعل الحدث الماضي حيّاً كأنه يقع أمامنا الآن (actualiser les faits et les rendre vivants).\n• Le passé simple / passé composé: لسرد الأحداث الرئيسية المنتهية والمتعاقبة (actions brèves, achevées et successives).\n• L'imparfait: للوصف والخلفية الزمنية والعادات والأحداث الطويلة غير المنتهية (description, arrière-plan, habitude).\n• Le plus-que-parfait: لحدث أقدم وقع قبل حدث ماضٍ آخر (antériorité dans le passé).",
                    formula = "Présent de narration = actualiser | Passé simple = faits achevés | Imparfait = description",
                    quickExample = "«En 1956, le congrès de la Soummam se tient en Kabylie.» — حاضر سردي يُحيي الحدث.",
                    funnyTip = "إذا سألوك في الباك: Quelle est la valeur du présent? الجواب الذهبي الثابت: Présent historique (de narration) pour actualiser et rendre les faits plus vivants!",
                    commonTrap = "نسيان كتابة «actualiser» أو «rendre vivant» في جواب قيمة زمن الحاضر، أو اعتبار 'imparfait' للأحداث المتتالية!",
                    checkQuestion = "ما هو دور 'le présent de narration' في النص التاريخي؟",
                    checkOptions = listOf("Actualiser les événements et les rendre vivants", "Exprimer un doute", "Donner un ordre", "Parler uniquement du futur"),
                    checkCorrectIndex = 0,
                    checkExplanation = "يعطي القارئ إحساساً بالمعايشة المباشرة للحدث التاريخي (actualisation)."
                ),
                MathLessonStep(
                    id = "frh_l3", title = "الموضوعية والذاتية (La modalisation et le lexique mélioratif/péjoratif)",
                    body = "تظهر ذاتية الكاتب (subjectivité) عبر:\n1) ضمائر المتكلم والمخاطب (je, nous, me, mon, notre).\n2) الصفات والألفاظ التقديرية (lexique mélioratif): héroïque, courageux, glorieux, noble.\n3) الصفات والألفاظ التحقيرية (lexique péjoratif): barbare, atroce, sanglant, inhumain, odieux.\n4) أفعال الرأي والمشاعر: je crois, nous estimons, hélas, malheureusement, sans doute.\nأما غيابها مع الأرقام والتواريخ والأسماء الدقيقة = موضوعية (objectivité).",
                    formula = "Mélioratif = valoriser (+) | Péjoratif = dévaloriser / dénoncer (−) | Absence de jugement = objectif",
                    quickExample = "«Ce combat héroïque» (mélioratif) vs «Cette répression barbare» (péjoratif).",
                    funnyTip = "أبرز علامات الحياد: الجمل الاسمية، المبني للمجهول (La ville est libérée)، والضمير غير الشخصي (Il est à noter que / On sait que).",
                    commonTrap = "الظن أن الكاتب «موضوعي تماماً» رغم وجود صفات مثل 'horrible massacre' أو 'vaillants combattants'!",
                    checkQuestion = "إلى أي حقل ينتمي التعبير «cette répression sauvage et sanglante»؟",
                    checkOptions = listOf("Lexique péjoratif (تحقيري لفضح الاستعمار)", "Lexique mélioratif (تقديري)", "Un connecteur de temps", "Une voix passive"),
                    checkCorrectIndex = 0,
                    checkExplanation = "كلمتا sauvage وsanglante تحقيريتان تدينان القمع الاستعماري وتثبتان ذاتية الكاتب."
                ),
                MathLessonStep(
                    id = "frh_l4", title = "الاسمية (La nominalisation) والتكرار المعجمي (Champ lexical)",
                    body = "سؤال متكرر في كل بكالوريا: حوّل الجملة الفعلية إلى جملة اسمية (phrase nominale) لتصيغ عنواناً أو تلخّص فكرة!\nنحول الفعل إلى اسم باستخدام اللواحق: -tion (libérer → libération)، -ment (déclencher → déclenchement)، -age (saboter → sabotage)، -ure (torturer → torture)، -ance / -ence (résister → résistance).\nأما Champ lexical فهو مجموعة كلمات تنتمي لنفس الفكرة (مثال: guerre, arme, bataille, combattant, martyr = champ lexical de la révolution/guerre).",
                    formula = "Verbe → Nom : -tion / -ment / -age / -ance / -ure (مع حذف الفعل المصرف)",
                    quickExample = "«L'armée coloniale a détruit le village.» → «La destruction du village par l'armée coloniale.»",
                    funnyTip = "العنوان المثالي لنص تاريخي في الباك هو غالباً جملة اسمية قصيرة بدون فعل مصرف!",
                    commonTrap = "إبقاء فعل مصرّف داخل جملة يُطلب جعلها اسمية (nominalisation)!",
                    checkQuestion = "ما هو التحويل الاسمي الصحيح للفعل 'déclencher'؟",
                    checkOptions = listOf("Le déclenchement", "La déclenchation", "Le déclenchage", "La déclenchure"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الفعل déclencher يُحوّل إلى اسم باللاحقة -ment: le déclenchement (اندلاع)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "frh_e1", unitId = uid, title = "تحديد نوع النص وغايته (Visée)",
                    difficulty = ExerciseDifficulty.EASY, tag = "فهم • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "نص يروي بطولات العربي بن مهيدي عام 1957 بلسان مؤرخ دون استعمال الضمير je.",
                    formulaDisplay = "Objectivité + Hommage",
                    subQuestions = listOf("هل الكاتب حاضر في النص؟ وما هي الغاية؟"),
                    hints = listOf("غياب je = موضوعية/حضور ضمني."),
                    solutionSteps = listOf(
                        "الكاتب غائب (il est absent / objectif) لأنه لم يستعمل ضمائر المتكلم.",
                        "الغاية: Informer sur le combat de Larbi Ben M'hidi et lui rendre hommage."
                    ),
                    finalAnswer = "Auteur objectif — visée informative et commémorative (hommage)."
                ),
                MathExercise(
                    id = "frh_e2", unitId = uid, title = "تحويل الجمل الفعلية إلى اسمية (Nominalisation)",
                    difficulty = ExerciseDifficulty.EASY, tag = "معجم • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "حوّل الجملتين إلى عناوين اسمية:\n1) Le peuple algérien a résisté courageusement.\n2) Les accords d'Évian ont été signés en mars 1962.",
                    formulaDisplay = "résister → résistance | signer → signature",
                    subQuestions = listOf("اكتب العنوان الاسمي لكل جملة بدون فعل."),
                    hints = listOf("احذف الفعل وأبقِ المضاف إليه بعد de/du."),
                    solutionSteps = listOf(
                        "1) La résistance courageuse du peuple algérien.",
                        "2) La signature des accords d'Évian en mars 1962."
                    ),
                    finalAnswer = "1) La résistance courageuse... | 2) La signature des accords d'Évian..."
                ),
                MathExercise(
                    id = "frh_e3", unitId = uid, title = "تحديد قيمة الأزمنة والمؤشرات الزمنية",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "أزمنة • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "«Le 8 mai 1945, la population défile pacifiquement à Sétif. La répression fut terrible.»",
                    formulaDisplay = "défile (présent historique) | fut (passé simple)",
                    subQuestions = listOf("حدّد قيمة 'défile' ثم قيمة 'fut'."),
                    hints = listOf("الحاضر في حادثة 1945 له قيمة سردية خاصة."),
                    solutionSteps = listOf(
                        "«défile»: présent historique (de narration) — sert à actualiser les faits et les rendre vivants.",
                        "«fut»: passé simple — exprime une action brève, achevée et marquante dans le passé."
                    ),
                    finalAnswer = "défile: présent de narration | fut: passé simple d'événement achevé."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "frh_q1", unitId = uid, question = "أي عبارة تعني «التكريم/تخليد الذكرى» في هدف النص؟", options = listOf("Rendre hommage", "Critiquer un film", "Convaincre d'acheter", "Donner un conseil médical"), correctIndex = 0, explanation = "Rendre hommage aux héros / martyrs = تكريم الأبطال والشهداء."),
                MathQuizQuestion(id = "frh_q2", unitId = uid, question = "ماذا يسمى النص إذا استعمل الكاتب «je» لأنه عاش الثورة بنفسه؟", options = listOf("Témoignage (شهادة حية)", "Recette", "Publicité", "Conte fantastique"), correctIndex = 0, explanation = "يصبح الكاتب شاهداً (témoin) وليس مجرد مؤرخ حيادي."),
                MathQuizQuestion(id = "frh_q3", unitId = uid, question = "ما هو الاسم المشتق من الفعل 'libérer'؟", options = listOf("La libération", "Le libèrement", "Le libérage", "La libérure"), correctIndex = 0, explanation = "libérer → la libération (التحرير)."),
                MathQuizQuestion(id = "frh_q4", unitId = uid, question = "أي زمن يُستعمل للوصف وتصوير الخلفية في النص التاريخي؟", options = listOf("L'imparfait", "Le futur simple", "L'impératif", "Le conditionnel présent"), correctIndex = 0, explanation = "L'imparfait يعبّر عن الوصف والمدة والعادة في الماضي."),
                MathQuizQuestion(id = "frh_q5", unitId = uid, question = "الصفة 'héroïque' تنتمي إلى:", options = listOf("Lexique mélioratif (تقديري)", "Lexique péjoratif (تحقيري)", "Un indicateur temporel", "Une préposition"), correctIndex = 0, explanation = "héroïque صفة إيجابية تعظم شجاعة الأبطال."),
                MathQuizQuestion(id = "frh_q6", unitId = uid, question = "أي كلمة لا تنتمي إلى الحقل المعجمي 'la guerre'؟", options = listOf("La cuisine", "Le combat", "Le martyr", "La bataille"), correctIndex = 0, explanation = "cuisine دخيلة على حقل الحرب والثورة."),
                MathQuizQuestion(id = "frh_q7", unitId = uid, question = "عندما يذكر المؤرخ تاريخ 1 نوفمبر 1954 وأرقام الخسائر، فهذا يثبت:", options = listOf("Son objectivité et sa rigueur historique", "Son humour", "Sa colère", "Sa fiction"), correctIndex = 0, explanation = "التواريخ والأرقام والمصادر من أقوى دلائل الموضوعية."),
                MathQuizQuestion(id = "frh_q8", unitId = uid, question = "ما قيمة الزمن 'plus-que-parfait' في السرد؟", options = listOf("L'antériorité par rapport à un autre fait passé", "Le futur proche", "L'ordre direct", "La description actuelle"), correctIndex = 0, explanation = "يدل على حدث أقدم من حدث ماضٍ آخر.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "frh_f1", unitId = uid, category = "Visée", title = "أشهر 3 غايات للنص التاريخي", formula = "Informer • Dénoncer • Rendre hommage", memoryTrick = "أخبر ← افضح ← كرّم!"),
                MathFormulaCard(id = "frh_f2", unitId = uid, category = "Temps", title = "قيم الأزمنة الأربعة", formula = "Présent=actualiser | PS=achevé | Imparfait=description | PQP=antériorité", memoryTrick = "أربع إجابات ثابتة في كل بكالوريا!"),
                MathFormulaCard(id = "frh_f3", unitId = uid, category = "Lexique", title = "أهم لواحق Nominalisation", formula = "libérer→libération | déclencher→déclenchement | résister→résistance", memoryTrick = "احفظ -tion / -ment / -ance / -ure!"),
                MathFormulaCard(id = "frh_f4", unitId = uid, category = "Objectivité", title = "دلائل الموضوعية vs الذاتية", formula = "موضوعي: il/on + dates + chiffres | ذاتي: je/nous + mélioratif/péjoratif", memoryTrick = "نظرة واحدة على الضمائر والصفات تحسم السؤال!")
            )
        )
    }

    private fun argumentativeTextUnit(): MathUnit {
        val uid = "fr_arg"
        return MathUnit(
            id = uid, order = 2,
            title = "Le texte argumentatif (النص الحجاجي)",
            shortTitle = "Argumentatif",
            subtitle = "Thèse • Arguments • Articulateurs • Concession • Réfutation",
            accentHex = 0xFF1D4ED8, accentDarkHex = 0xFF1E3A8A,
            symbolBadge = "THÈSE", estimatedMinutes = 75, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.FRENCH,
            funIntro = "النص الحجاجي مباراة منطقية واضحة: أطروحة الكاتب (thèse)، الحجج (arguments)، الأمثلة (exemples)، والروابط المنطقية (connecteurs logiques) التي تضمن لك 2 إلى 3 نقاط سهلة!",
            lessons = listOf(
                MathLessonStep(
                    id = "fra_l1", title = "بنية النص الحجاجي والروابط المنطقية (Connecteurs logiques)",
                    body = "يتكوّن النص الحجاجي من: موقف الكاتب (la thèse) + الحجج (les arguments) + الأمثلة الموضّحة (les exemples).\n• الترتيب (classement): D'abord, Ensuite, En outre, Enfin.\n• السبب (cause): Car, Parce que, Puisque, Grâce à (+إيجابي), À cause de (+سلبي).\n• النتيجة (conséquence): Donc, Par conséquent, C'est pourquoi, Ainsi, Alors.\n• التعارض (opposition): Mais, Cependant, Pourtant, En revanche, Or.\n• الهدف (but): Pour, Afin de, Dans le but de.",
                    formula = "Mais / Pourtant = Opposition | Car / Grâce à = Cause | Donc / C'est pourquoi = Conséquence",
                    quickExample = "«Bien que la guerre soit finie, les séquelles restent.» (Concession — استدراك).",
                    funnyTip = "الفرق بين 'grâce à' و'à cause de': الأولى لسبب إيجابي (نجح بفضل عمله)، والثانية لسبب سلبي (رسب بسبب الكسل)!",
                    commonTrap = "الخلط بين Cause (لأن: parce que / car) وConséquence (لذلك: donc / par conséquent).",
                    checkQuestion = "ماذا يعبر الرابط المنطقي 'Par conséquent'؟",
                    checkOptions = listOf("La conséquence (النتيجة)", "La cause (السبب)", "L'opposition", "L'addition"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Par conséquent = donc = بالنتيجة / لذلك."
                ),
                MathLessonStep(
                    id = "fra_l2", title = "الاستدراك (La concession) والشرط (La condition)",
                    body = "• الاستدراك (Concession): قبول فكرة جزئياً ثم مخالفتها!\n  - مع subjonctif: Bien que + subjonctif / Quoique + subjonctif.\n  - مع indicatif: Même si + indicatif / Certes... mais.\n  - مع اسم: Malgré + nom / En dépit de + nom.\n• الشرط (Condition): À condition que (+subj), Pourvu que (+subj), Si + présent → futur.",
                    formula = "Bien que + Subj | Malgré + Nom | Certes... mais | À condition que + Subj",
                    quickExample = "«Bien qu'il soit jeune, il est très sage.» = «Malgré sa jeunesse, il est très sage.»",
                    funnyTip = "إذا رأيت 'Bien que' و'Malgré' في سؤال إعادة الصياغة: انتبه فقط لما بعدهما (فعل مصرّف = Bien que، اسم = Malgré)!",
                    commonTrap = "كتابة 'Malgré qu'il soit...' — خطأ فادح في اللغة الفرنسية الرسمية! استبدلها بـ Bien que.",
                    checkQuestion = "ما التركيب النحوي الصحيح بعد 'Malgré'؟",
                    checkOptions = listOf("Un nom / groupe nominal (مثال: Malgré la pluie)", "Un verbe au futur", "Un verbe au subjonctif", "Une phrase complète avec 'que'"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Malgré يأتي بعدها دائماً اسم فقط (Malgré + Nom)، مثل: malgré son âge."
                ),
                MathLessonStep(
                    id = "fra_l3", title = "الدحض والتفنيد (La réfutation) والأطروحة المعاكسة",
                    body = "في النص الحجاجي الجدلي (débat)، يبدأ الكاتب بعرض رأي الخصوم (thèse réfutée / adversaire) بأفعال مثل: Certains pensent que... / On prétend que... / Il est vrai que... ثم يدحضه ويعارضه بـ: Mais en réalité... / Or, il est faux de croire que... / Pourtant... ليثبت أطروحته هو (thèse défendue).",
                    formula = "Certains pensent que (thèse réfutée) → Mais en réalité (thèse défendue)",
                    quickExample = "«Certains disent que la lecture est inutile; or, elle développe l'esprit critique.»",
                    funnyTip = "كلمة 'Certains / On prétend / Il paraît que' غالباً تمهّد لرأي يريد الكاتب نقده وليس تبنّيه!",
                    commonTrap = "اختيار رأي الخصوم كـ'thèse de l'auteur' لمجرد أنه ذُكر في الفقرة الأولى!",
                    checkQuestion = "أي عبارة تشير غالباً إلى عرض رأي الخصم تمهيداً لدحضه؟",
                    checkOptions = listOf("Certains prétendent que...", "J'affirme catégoriquement que...", "En conclusion, il faut...", "Sans aucun doute, je soutiens..."),
                    checkCorrectIndex = 0,
                    checkExplanation = "فعل 'prétendre' (يدّعي) يعبّر عن مسافة ورفض واضح لرأي الطرف الآخر."
                ),
                MathLessonStep(
                    id = "fra_l4", title = "الفرق بين Convaincre و Persuader وأنواع الحجج",
                    body = "• Convaincre (إقناع عقلي منطقي): باستعمال الإحصائيات والأدلة العلمية والمنطقية.\n• Persuader (إقناع عاطفي): باستعمال المشاعر والأمثلة المؤثرة والأساليب البلاغية.\nأنواع الحجج: حجة منطقية (argument logique)، حجة سلطة/اقتباس (d'autorité — قول فيلسوف/خبير)، حجة واقعية (par l'exemple / chiffre)، وحجة قيمية أخلاقية.",
                    formula = "Convaincre = Raison (عقل) | Persuader = Sentiment (عاطفة)",
                    quickExample = "ذكر قول أينشتاين أو إحصائية اليونسكو = Argument d'autorité!",
                    funnyTip = "في الـ Visée لنص حجاجي اكتب الاثنتين معاً: «Convaincre et persuader le lecteur que...» لتحمي نقطتك!",
                    commonTrap = "الخلط بين حجة المثال (un exemple concret) وحجة السلطة (citation d'un expert/institution).",
                    checkQuestion = "عندما يستشهد الكاتب بقول فيلسوف أو تقرير للأمم المتحدة، فهذه حجة:",
                    checkOptions = listOf("Un argument d'autorité", "Un argument par l'absurde", "Une négation", "Une voix passive"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الاستناد إلى خبير أو منظمة رسمية يسمى حجة سلطة (argument d'autorité)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "fra_e1", unitId = uid, title = "تحديد العلاقة المنطقية (Cause / Conséquence / Opposition)",
                    difficulty = ExerciseDifficulty.EASY, tag = "روابط • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "حدد العلاقة: «Il lit beaucoup, c'est pourquoi il maîtrise la langue.»",
                    formulaDisplay = "c'est pourquoi = Conséquence",
                    subQuestions = listOf("استبدلها برابط مشابه واستنتج العلاقة."),
                    hints = listOf("جرب 'donc'."),
                    solutionSteps = listOf(
                        "العلاقة: النتيجة (la conséquence).",
                        "البديل: donc / par conséquent / alors."
                    ),
                    finalAnswer = "La conséquence (النتيجة)."
                ),
                MathExercise(
                    id = "fra_e2", unitId = uid, title = "التحويل بين 'Bien que' و'Malgré'",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "استدراك • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "أعد صياغة الجملة باستعمال 'Malgré':\n«Bien que les difficultés soient nombreuses, il a réussi son bac.»",
                    formulaDisplay = "Bien que + verbe → Malgré + nom",
                    subQuestions = listOf("حوّل الجملة الفعلية بعد Bien que إلى اسم بعد Malgré."),
                    hints = listOf("les difficultés nombreuses → malgré les nombreuses difficultés."),
                    solutionSteps = listOf(
                        "«Malgré les nombreuses difficultés, il a réussi son bac.»"
                    ),
                    finalAnswer = "Malgré les nombreuses difficultés, il a réussi son bac."
                ),
                MathExercise(
                    id = "fra_e3", unitId = uid, title = "التمييز بين الأطروحة المدافع عنها والمرفوضة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "فهم • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "«On prétend que les réseaux sociaux isolent les jeunes. Or, bien utilisés, ils facilitent le partage du savoir.»",
                    formulaDisplay = "Thèse réfutée vs Thèse défendue",
                    subQuestions = listOf("استخرج الموقف المرفوض وموقف الكاتب وأداة الربط الفاصلة."),
                    hints = listOf("انتبه لـ 'On prétend' و'Or'."),
                    solutionSteps = listOf(
                        "الموقف المرفوض: les réseaux sociaux isolent les jeunes.",
                        "موقف الكاتب: ils facilitent le partage du savoir.",
                        "أداة الربط: Or (opposition / réfutation)."
                    ),
                    finalAnswer = "مرفوض: العزلة | مدافع عنه: تسهيل نشر المعرفة | الرابط: Or."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "fra_q1", unitId = uid, question = "أي من الروابط التالية يعبر عن التعارض (Opposition)؟", options = listOf("Cependant / Pourtant", "De plus / En outre", "Car / Puisque", "Donc / Alors"), correctIndex = 0, explanation = "Cependant و Pourtant تعنيان «لكن / ومع ذلك»."),
                MathQuizQuestion(id = "fra_q2", unitId = uid, question = "غاية النص الحجاجي (La visée) دائماً تقريباً هي:", options = listOf("Convaincre et persuader le lecteur", "Raconter un conte de fées", "Donner un horaire de train", "Énumérer des dates sans avis"), correctIndex = 0, explanation = "Convaincre (إقناع بالعقل) و Persuader (إقناع بالعاطفة)."),
                MathQuizQuestion(id = "fra_q3", unitId = uid, question = "أي رابط يُستعمل للتعبير عن سبب إيجابي؟", options = listOf("Grâce à", "À cause de", "Malgré", "Afin de"), correctIndex = 0, explanation = "Grâce à = بفضل (نتيجة إيجابية)."),
                MathQuizQuestion(id = "fra_q4", unitId = uid, question = "ما الصيغة المطلوبة للفعل بعد 'Bien que'؟", options = listOf("Le subjonctif", "Le futur simple", "Le passé simple", "L'infinitif"), correctIndex = 0, explanation = "Bien que يتطلب دائماً زمن subjonctif."),
                MathQuizQuestion(id = "fra_q5", unitId = uid, question = "ماذا يفيد الرابط 'Dans le but de'؟", options = listOf("Le but (الهدف)", "La cause", "La concession", "La conséquence"), correctIndex = 0, explanation = "Dans le but de = afin de = بهدف / من أجل."),
                MathQuizQuestion(id = "fra_q6", unitId = uid, question = "الفرق بين 'Convaincre' و'Persuader':", options = listOf("Convaincre بالعقل والمنطق، Persuader بالعاطفة", "هما متضادان تماماً في المعنى", "Persuader خاصة بالنص التاريخي فقط", "Convaincre تعني السرد"), correctIndex = 0, explanation = "الأولى تعتمد البرهان المنطقي والثانية تخاطب المشاعر."),
                MathQuizQuestion(id = "fra_q7", unitId = uid, question = "ما وظيفة 'D'abord, Ensuite, Enfin' في النص الحجاجي؟", options = listOf("Structurer et ordonner les arguments", "Exprimer un doute", "Raconter un rêve", "Former un passif"), correctIndex = 0, explanation = "تسمى articulateurs de classement / d'énumération."),
                MathQuizQuestion(id = "fra_q8", unitId = uid, question = "أي جملة تعبّر عن نتيجة (Conséquence)؟", options = listOf("Il pleut donc nous restons à la maison.", "Nous restons car il pleut.", "Malgré la pluie, nous sortons.", "Pour réussir, il révise."), correctIndex = 0, explanation = "الرابط 'donc' يقدّم النتيجة.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "fra_f1", unitId = uid, category = "Connecteurs", title = "ملخص الروابط المنطقية", formula = "Cause: car | Conséq: donc | Oppos: mais/cependant | Concess: bien que", memoryTrick = "نقطتان مضمونتان في كل بكالوريا!"),
                MathFormulaCard(id = "fra_f2", unitId = uid, category = "Concession", title = "الفرق بين Bien que و Malgré", formula = "Bien que + Subjonctif | Malgré + Nom | Même si + Indicatif", memoryTrick = "لا تكتب أبداً Malgré que!"),
                MathFormulaCard(id = "fra_f3", unitId = uid, category = "Cause", title = "سبب إيجابي vs سلبي", formula = "Grâce à (+إيجابي) | À cause de (−سلبي) | Parce que + S+V", memoryTrick = "راقب هل النتيجة مفيدة أم ضارة!"),
                MathFormulaCard(id = "fra_f4", unitId = uid, category = "Arguments", title = "خريطة الحجاج", formula = "Thèse → Arguments (logique/autorité/exemple) → Réfutation → Conclusion", memoryTrick = "احفظ كلمة: T-A-R-C!")
            )
        )
    }

    private fun grammarAndAppealUnit(): MathUnit {
        val uid = "fr_grammar"
        return MathUnit(
            id = uid, order = 3,
            title = "Grammaire essentielle & L'appel (القواعد + نص النداء)",
            shortTitle = "Grammaire & Appel",
            subtitle = "Voix passive • Discours indirect • Subjonctif • L'appel",
            accentHex = 0xFF3B82F6, accentDarkHex = 0xFF1D4ED8,
            symbolBadge = "GRAM", estimatedMinutes = 70, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.FRENCH,
            funIntro = "سؤال التحويل إلى Voix passive والـ Discours indirect ونص النداء (L'appel / texte exhortatif) من أكثر الأسئلة ثباتاً في البكالوريا!",
            lessons = listOf(
                MathLessonStep(
                    id = "frg_l1", title = "Voix active → Voix passive (قاعدة المطابقة الكاملة)",
                    body = "نبدّل المفعول به (COD) مكان الفاعل، ثم نصرّف 'être' في نفس زمن فعل الجملة الأصلية + participe passé (مع المطابقة في النوع والعدد) + par + الفاعل الأصلي:\n• Présent: est / sont + PP\n• Passé composé: a été / ont été + PP\n• Imparfait: était / étaient + PP\n• Futur simple: sera / seront + PP\nانتبه: مع 'On' نحذف (par on).",
                    formula = "Présent: est/sont + PP | PC: a/ont été + PP | Imparfait: était + PP | Futur: sera + PP",
                    quickExample = "«Les soldats ont libéré la ville.» → «La ville a été libérée par les soldats.»",
                    funnyTip = "لا تنس أبداً الـ e للتأنيث أو s للجمع في نهاية الـ participe passé بعد 'être'!",
                    commonTrap = "تغيير زمن الفعل عند التحويل للمبني للمجهول أو كتابة 'par on'!",
                    checkQuestion = "ما التحويل الصحيح لـ: «L'auteur écrit une lettre.» إلى Voix passive؟",
                    checkOptions = listOf("Une lettre est écrite par l'auteur.", "Une lettre a été écrite par l'auteur.", "Une lettre sera écrite.", "Une lettre était écrite."),
                    checkCorrectIndex = 0,
                    checkExplanation = "écrit في المضارع ← est écrite (مع e للتأنيث)."
                ),
                MathLessonStep(
                    id = "frg_l2", title = "Discours direct → Discours indirect (تطابق الأزمنة والظروف)",
                    body = "إذا كان فعل القول في المضارع (il dit que)، لا تتغير الأزمنة.\nأما إذا كان فعل القول في الماضي (il a dit / il déclara que)، نغيّر:\n• Présent → Imparfait\n• Passé composé → Plus-que-parfait\n• Futur simple → Conditionnel présent\n• Impératif → de + infinitif\nومؤشرات الزمن: hier→la veille | aujourd'hui→ce jour-là | demain→le lendemain | ici→là.",
                    formula = "Présent→Imparfait | PC→PQP | Futur→Conditionnel | Impératif→de+inf",
                    quickExample = "Il a ordonné : « Sortez ! » → Il a ordonné de sortir.",
                    funnyTip = "تذكّر فقط: في المضارع 'ما تبدلش الزمن'، في الماضي 'ارجع خطوة لوراء'!",
                    commonTrap = "نسيان تحويل الضمائر وصفات الملكية (je→il, nous→ils, notre→leur) مع الزمن!",
                    checkQuestion = "عند التحويل من المباشر إلى غير المباشر (فعل قول في الماضي)، يتحول 'Futur simple' إلى:",
                    checkOptions = listOf("Conditionnel présent", "Imparfait", "Plus-que-parfait", "Passé simple"),
                    checkCorrectIndex = 0,
                    checkExplanation = "مثال: 'nous gagnerons' → 'qu'ils gagneraient'."
                ),
                MathLessonStep(
                    id = "frg_l3", title = "نص النداء (L'appel / Le texte exhortatif)",
                    body = "يهدف نص النداء إلى حثّ القارئ على التحرك وتغيير الوضع (inciter / exhorter à agir). بنيته ثلاثية:\n1) عرض الواقع السلبي (Constat négatif).\n2) ضرورة التغيير (Nécessité du changement).\n3) النداء المباشر للفعل (L'exhortation).\nأدواته: Impératif (Agissons! Protégez!), Verbes de modalité (devoir, falloir, pouvoir), Verbes performatifs (j'appelle à, j'exhorte à, j'invite à), Pronom 'nous / vous'.",
                    formula = "L'appel = Constat + Nécessité + Exhortation (devoir/falloir/impératif/nous)",
                    quickExample = "«Il faut protéger l'environnement. Agissons tous ensemble !»",
                    funnyTip = "Visée d'un appel دائماً: Inciter / exhorter les lecteurs à (فعل إيجابي)!",
                    commonTrap = "اعتبار نص النداء مجرد نص حجاجي عادي وإهمال الإشارة إلى وظيفة الـ exhortation!",
                    checkQuestion = "ما هي الفئة الفعلية في جملة «Nous devons protéger la nature»؟",
                    checkOptions = listOf("Un verbe de modalité (devoir) exprimant l'obligation", "Un verbe au passé simple", "Un verbe pronominal", "Un participe passé"),
                    checkCorrectIndex = 0,
                    checkExplanation = "أفعال devoir وfalloir هي verbes de modalité تعبّر عن الإلزام والضرورة."
                ),
                MathLessonStep(
                    id = "frg_l4", title = "التعويض بالضمائر (Pronoms / Substituts) لتجنّب التكرار",
                    body = "سؤال مضمون في البكالوريا: «À qui / À quoi renvoie le pronom souligné ?»\n• الضمائر الشخصية: il/elle/ils/elles تعود على اسم سبقها مباشرة (antécédent) مطابق في النوع والعدد.\n• y يعود على مكان أو (à + شيء).\n• en يعود على (de + شيء) أو كمية.\n• الذي/التي: qui (فاعل)، que (مفعول به)، où (مكان/زمان)، dont (مع de).",
                    formula = "y = à + chose/lieu | en = de + chose/quantité | qui = sujet | que = COD",
                    quickExample = "«L'Algérie est un pays riche; il faut la préserver.» (la = l'Algérie).",
                    funnyTip = "دائماً ارجع سطراً أو سطرين للوراء وجرّب استبدال الضمير بالاسم — إذا استقام المعنى فهو الجواب الصحيح!",
                    commonTrap = "الخلط بين 'leur' (مفعول به قبل الفعل) و'leurs' (صفة ملكية قبل اسم جمع).",
                    checkQuestion = "على ماذا يعود الضمير 'en' في الجملة: «La solidarité est précieuse; tout le monde en parle.»؟",
                    checkOptions = listOf("La solidarité (parler de la solidarité)", "Tout le monde", "Le lieu", "Le temps"),
                    checkCorrectIndex = 0,
                    checkExplanation = "فعل parler يستعمل معه de (parler de)، لذا يعوضه الضمير en."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "frg_e1", unitId = uid, title = "التحويل إلى Discours indirect",
                    difficulty = ExerciseDifficulty.EASY, tag = "قواعد • سريع",
                    streams = BacStream.ALL_STREAMS,
                    statement = "حوّل: Il a déclaré : « Nous défendons notre pays. »",
                    formulaDisplay = "présent → imparfait (فعل القول في الماضي)",
                    subQuestions = listOf("اكتب الجملة في Discours indirect."),
                    hints = listOf("nous → ils ، notre → leur ، défendons → défendaient."),
                    solutionSteps = listOf("Il a déclaré qu'ils défendaient leur pays."),
                    finalAnswer = "Il a déclaré qu'ils défendaient leur pays."
                ),
                MathExercise(
                    id = "frg_e2", unitId = uid, title = "تحويل Voix active → Voix passive (Passé composé + On)",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "قواعد • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "حوّل: «On a organisé une campagne de solidarité.»",
                    formulaDisplay = "PC → a été + PP (avec accord)",
                    subQuestions = listOf("اكتب الجملة في المبني للمجهول بدون 'par on'."),
                    hints = listOf("campagne مفرد مؤنث ← organisée."),
                    solutionSteps = listOf("Une campagne de solidarité a été organisée."),
                    finalAnswer = "Une campagne de solidarité a été organisée."
                ),
                MathExercise(
                    id = "frg_e3", unitId = uid, title = "تحديد خطوات نص النداء (L'appel)",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "نداء • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "«La pollution menace nos océans. Il est urgent de réagir. Agissons dès aujourd'hui !»",
                    formulaDisplay = "Constat → Nécessité → Exhortation",
                    subQuestions = listOf("فكّك النص القصير إلى أجزائه الثلاثة مع ذكر الوسيلة اللغوية."),
                    hints = listOf("الأمر 'Agissons' هو جوهر النداء."),
                    solutionSteps = listOf(
                        "Constat: La pollution menace nos océans.",
                        "Nécessité: Il est urgent de réagir.",
                        "Exhortation: Agissons dès aujourd'hui ! (impératif présent, 1re pers. pluriel)."
                    ),
                    finalAnswer = "ثلاثية النداء مكتملة + صيغة الأمر."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "frg_q1", unitId = uid, question = "عند التحويل من Discours direct إلى indirect (فعل القول في الماضي)، يتحول 'demain' إلى:", options = listOf("Le lendemain", "La veille", "Aujourd'hui", "Hier"), correctIndex = 0, explanation = "hier → la veille • demain → le lendemain • aujourd'hui → ce jour-là."),
                MathQuizQuestion(id = "frg_q2", unitId = uid, question = "ما المبني للمجهول الصحيح لـ: «Les élèves préparent le projet»؟", options = listOf("Le projet est préparé par les élèves.", "Le projet a été préparé par les élèves.", "Le projet sera préparé.", "Le projet était préparé."), correctIndex = 0, explanation = "المضارع préparent → est préparé."),
                MathQuizQuestion(id = "frg_q3", unitId = uid, question = "أي نوع من الأفعال يُستعمل في 'J'exhorte les jeunes à étudier'؟", options = listOf("Verbe performatif (أدائي)", "Verbe d'état", "Verbe impersonnel", "Auxiliaire"), correctIndex = 0, explanation = "أفعال appeler, inviter, exhorter تنجز الفعل بمجرد نطقها (performatifs)."),
                MathQuizQuestion(id = "frg_q4", unitId = uid, question = "عند التحويل من المباشر إلى غير المباشر، تتحول الجملة الأمرية «Écoutez !» إلى:", options = listOf("d'écouter", "qu'écoutez", "si écoutez", "écoutait"), correctIndex = 0, explanation = "فعل الأمر يتحول إلى: de + مصدر الفعل (infinitif)."),
                MathQuizQuestion(id = "frg_q5", unitId = uid, question = "في جملة «Il a pris la décision; elle a été respectée»، يعود الضمير 'elle' على:", options = listOf("la décision", "il", "un lieu", "rien"), correctIndex = 0, explanation = "مطابقة النوع والعدد: la décision (مفرد مؤنث)."),
                MathQuizQuestion(id = "frg_q6", unitId = uid, question = "الهدف الرئيسي (visée) لنص النداء (L'appel) هو:", options = listOf("Inciter / exhorter le lecteur à agir", "Décrire un paysage ancien", "Donner une biographie", "Faire un calcul"), correctIndex = 0, explanation = "النداء يدعو صراحة إلى الفعل والتغيير."),
                MathQuizQuestion(id = "frg_q7", unitId = uid, question = "تحويل 'hier' في discours indirect (مع فعل قول في الماضي):", options = listOf("La veille", "Le lendemain", "Ce jour-là", "Plus tard"), correctIndex = 0, explanation = "hier (الأمس) → la veille (اليوم السابق)."),
                MathQuizQuestion(id = "frg_q8", unitId = uid, question = "في التحويل إلى voix passive، إذا كان الفاعل 'On' فإننا:", options = listOf("نحذف 'par on' تماماً", "نكتب 'par ils'", "نكتب 'par nous'", "لا نحول الجملة"), correctIndex = 0, explanation = "الضمير غير المعين On يُحذف في المبني للمجهول.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "frg_f1", unitId = uid, category = "Discours", title = "تحويل مؤشرات الزمن", formula = "hier→la veille | aujourd'hui→ce jour-là | demain→le lendemain", memoryTrick = "ممتازة لحفظ أسئلة التحويل بسرعة!"),
                MathFormulaCard(id = "frg_f2", unitId = uid, category = "Passif", title = "أزمنة Voix passive", formula = "Prés: est+PP | PC: a été+PP | Imp: était+PP | Fut: sera+PP", memoryTrick = "لا تنس المطابقة (accord) مع المفعول به الجديد!"),
                MathFormulaCard(id = "frg_f3", unitId = uid, category = "Appel", title = "مؤشرات نص النداء", formula = "Impératif + Verbes de modalité (devoir/falloir) + Performatifs (j'exhorte)", memoryTrick = "ثلاثية تمنحك نقطة الإقناع في الباك!"),
                MathFormulaCard(id = "frg_f4", unitId = uid, category = "Pronoms", title = "سلسلة الإحالة", formula = "y=à+lieu/chose | en=de+chose | qui=sujet | que=COD", memoryTrick = "مفتاح أسئلة الترابط النصي!")
            )
        )
    }

    private fun compteRenduUnit(): MathUnit {
        val uid = "fr_cr"
        return MathUnit(
            id = uid, order = 4,
            title = "قالب Le Compte rendu objectif + critique + الإنتاج الكتابي (6/6)",
            shortTitle = "Compte rendu",
            subtitle = "القالب الجاهز • Objectif & Critique • أفعال النقل • الإنتاج",
            accentHex = 0xFF1E40AF, accentDarkHex = 0xFF1E3A8A,
            symbolBadge = "C.R", estimatedMinutes = 65, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.FRENCH,
            funIntro = "الـ Compte rendu هو أضمن علامة في الفرنسية! قالب واضح تحفظه اليوم وتطبقه على أي نص (تاريخي، حجاجي، أو نداء) فتضمن 4 إلى 5.5 من 6!",
            lessons = listOf(
                MathLessonStep(
                    id = "frc_l1", title = "القالب السحري لـ Le compte rendu objectif (مضمون لجميع الشعب)",
                    body = "1) Accroche (بطاقة الهوية): Ce texte [historique / argumentatif / exhortatif], intitulé «...», est écrit par [auteur], extrait de [source], paru le [date]. Il traite du thème de [...] dans le but de [visée].\n2) Résumé (تلخيص الأفكار بالترتيب بضمير الغائب وزمن الحاضر):\n- D'abord, l'auteur affirme que...\n- Ensuite, il explique / ajoute que...\n- Par ailleurs, il souligne que...\n- Enfin, il conclut que...",
                    formula = "Type + Titre + Auteur + Source + Thème + Visée ← ثم أفكار الكاتب بالترتيب!",
                    quickExample = "استعمل دائماً الغائب والحاضر: L'auteur montre que... / Il dénonce... / Il invite à...",
                    funnyTip = "لا تعبّر عن رأيك الشخصي أبداً في Le compte rendu objectif (موضوعي فقط)!",
                    commonTrap = "نسخ جمل كاملة من النص أو إضافة 'Je pense que...' داخل Compte rendu objectif!",
                    checkQuestion = "ما هي العبارة الممنوعة في Le compte rendu objectif؟",
                    checkOptions = listOf("Je pense que / À mon avis", "L'auteur affirme que", "Ce texte est écrit par", "D'abord, Ensuite, Enfin"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الرأي الشخصي يظهر فقط في الجزء الثالث لـ Compte rendu critique."
                ),
                MathLessonStep(
                    id = "frc_l2", title = "قالب التلخيص حسب نوع النص (Historique vs Argumentatif vs Appel)",
                    body = "• في النص التاريخي: يبدأ بـ «Ce texte historique relate...». أفعال النقل: raconte, évoque, rappelle, rend hommage, dénonce.\n• في النص الحجاجي: «Ce texte argumentatif aborde le débat de...». أفعال النقل: défend la thèse selon laquelle, soutient, démontre, réfute.\n• في نص النداء: «Ce texte exhortatif lance un appel pour...». أفعال النقل: constate, avertit, exhorte, invite les lecteurs à.",
                    formula = "Historique→relate/dénonce | Arg→soutient/réfute | Appel→exhorte/invite",
                    quickExample = "تجنّب تكرار كلمة 'dit' 5 مرات؛ نوّع بأفعال النقل (affirme, précise, souligne, conclut).",
                    funnyTip = "تنويع أفعال النقل (verbes introducteurs) يرفع علامة الأسلوب فوراً عند المصحح!",
                    commonTrap = "استعمال 'Ce texte est historique' ثم تلخيصه بعبارات نداء أو رأي شخصي.",
                    checkQuestion = "ما أنسب فعل نقل لنص تاريخي يكشف جرائم استعمارية؟",
                    checkOptions = listOf("Dénonce / condamne", "Invite à acheter", "Rêve", "Chante"),
                    checkCorrectIndex = 0,
                    checkExplanation = "dénoncer و condamner مثاليان للنصوص التاريخية التي تدين العنف."
                ),
                MathLessonStep(
                    id = "frc_l3", title = "الـ Compte rendu critique (الجزء الثالث للنقد الشخصي)",
                    body = "بعد المقدمة والتلخيص الموضوعي، نضيف فقرة ثالثة للتقييم والنقد (Critique):\n«En ce qui concerne la forme, le texte est bien structuré et le vocabulaire est clair / accessible. Quant au fond, le sujet est d'une grande importance car... Je partage l'avis de l'auteur puisqu'il montre que... Toutefois, il aurait pu aborder...»",
                    formula = "Critique = Forme (structure/langue) + Fond (importance/actualité) + Avis argumenté",
                    quickExample = "حتى في الرأي الشخصي، اكتب بلغة بسيطة ومبررة (car / parce que).",
                    funnyTip = "العلمي يكتب Objectif فقط، والأدبي/اللغات يضيف فقرة Critique ثالثة!",
                    commonTrap = "الكتابة السطحية مثل 'Ce texte est très bien' بدون تعليل في الشكل والمضمون.",
                    checkQuestion = "ما العنصران الأساسيان في فقرة التقييم (la critique)؟",
                    checkOptions = listOf("La forme (الشكل) et le fond (المضمون)", "العنوان والتاريخ فقط", "قائمة التواريخ", "ترجمة النص للعربية"),
                    checkCorrectIndex = 0,
                    checkExplanation = "التقييم الاحترافي يشمل لغة وبنية النص (forme) وقيمة أفكاره (fond)."
                ),
                MathLessonStep(
                    id = "frc_l4", title = "أخطاء تحرمك من العلامة الكاملة في التعبير الكتابي",
                    body = "تحقق قبل تسليم الورقة من 6 نقاط:\n1) هل ذكرت 4 عناصر الهوية في المقدمة (نوع، عنوان، كاتب، مصدر/تاريخ)؟\n2) هل حافظت على ضمير الغائب (il/l'auteur) وزمن الحاضر (présent)؟\n3) هل أعدت صياغة الأفكار دون نقل جمل كاملة (plagiat/copier-coller)؟\n4) هل استعملت روابط واضحة (D'abord, Ensuite, Par ailleurs, Enfin)؟\n5) هل احترمت الحجم المطلوب (نحو ثلث النص تقريباً)؟\n6) هل راجعت الحروف الكبيرة وعلامات الترقيم والتأنيث/الجمع؟",
                    formula = "Objectivité + Reformulation + Présent + Connecteurs + Orthographe = 5.5/6",
                    quickExample = "استبدل الجمل الطويلة بجمل قصيرة سليمة: Sujet + Verbe + Complément.",
                    funnyTip = "الـ copier-coller من النص قد ينزل علامتك إلى 1/6 — بدّل الكلمات بمرادفات بسيطة!",
                    commonTrap = "استعمال 'je' في البداية ثم 'il' في الوسط، أو الخلط بين الماضي والحاضر.",
                    checkQuestion = "ما أكبر خطأ يؤدي إلى خصم كبير في الـ Compte rendu؟",
                    checkOptions = listOf("Copier-coller des phrases entières du texte", "Utiliser des connecteurs logiques", "Écrire au présent", "Citer le nom de l'auteur"),
                    checkCorrectIndex = 0,
                    checkExplanation = "إعادة الصياغة (la reformulation) شرط أساسي في تصحيح البكالوريا."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "frc_e1", unitId = uid, title = "بناء مقدمة Compte rendu جاهزة",
                    difficulty = ExerciseDifficulty.EASY, tag = "تعبير • مضمون",
                    streams = BacStream.ALL_STREAMS,
                    statement = "اكتب مقدمة Compte rendu لنص بعنوان «La bataille d'Alger» لمحمود بوعياد.",
                    formulaDisplay = "Accroche النموذجية",
                    subQuestions = listOf("املأ القالب الرسمي بالمعلومات."),
                    hints = listOf("اذكر العنوان والكاتب والفكرة العامة والهدف."),
                    solutionSteps = listOf(
                        "Ce texte historique, intitulé «La bataille d'Alger», a été écrit par Mahmoud Bouayed. L'auteur aborde le thème de la lutte urbaine à Alger dans le but d'informer le lecteur et de rendre hommage aux combattants."
                    ),
                    finalAnswer = "مقدمة نموذجية تحصد النقطة الكاملة في الإطار الشكلي."
                ),
                MathExercise(
                    id = "frc_e2", unitId = uid, title = "إعادة صياغة فكرة (Reformulation)",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "أسلوب • باك",
                    streams = BacStream.ALL_STREAMS,
                    statement = "أعد صياغة الجملة بأسلوب مختصر للـ Compte rendu: «Les jeunes doivent lire des livres régulièrement car cela améliore leur vocabulaire et leur pensée.»",
                    formulaDisplay = "جملة أصلية → إعادة صياغة بـ l'auteur",
                    subQuestions = listOf("لخّص الفكرة دون نسخ حرفي."),
                    hints = listOf("استعمل 'souligne l'importance de...'"),
                    solutionSteps = listOf(
                        "L'auteur souligne l'importance de la lecture régulière pour enrichir le lexique et l'esprit des jeunes."
                    ),
                    finalAnswer = "L'auteur souligne l'importance de la lecture régulière..."
                ),
                MathExercise(
                    id = "frc_e3", unitId = uid, title = "اختيار أفعال النقل المناسبة لثلاث فقر",
                    difficulty = ExerciseDifficulty.EASY, tag = "تعبير • سريع",
                    streams = BacStream.ALL_STREAMS,
                    statement = "رتب 3 أفعال نقل لفقرة البداية، الوسط، والخاتمة.",
                    formulaDisplay = "D'abord + Ensuite + Enfin",
                    subQuestions = listOf("املأ الفراغات بأفعال متنوعة في الحاضر."),
                    hints = listOf("affirme / explique / conclut."),
                    solutionSteps = listOf(
                        "D'abord, l'auteur affirme que... Ensuite, il explique que... Enfin, il conclut que..."
                    ),
                    finalAnswer = "affirme → explique → conclut."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "frc_q1", unitId = uid, question = "في الـ Compte rendu objectif نستخدم زمن:", options = listOf("Présent de l'indicatif", "Futur antérieur", "Impératif", "Subjonctif uniquement"), correctIndex = 0, explanation = "أفعال التقديم والنقل (affirme, explique, montre) تكون دائماً في الحاضر."),
                MathQuizQuestion(id = "frc_q2", unitId = uid, question = "أي عبارة تُعد الأنسب لختم تلخيص أفكار الكاتب؟", options = listOf("Enfin, l'auteur conclut que...", "Bonjour à tous...", "À mon avis...", "Hier j'ai vu..."), correctIndex = 0, explanation = "تربط آخر فكرة للكاتب بشكل منطقي ومحايد."),
                MathQuizQuestion(id = "frc_q3", unitId = uid, question = "الفرق بين Compte rendu objectif و critique هو:", options = listOf("إضافة فقرة التقييم والرأي الشخصي في الـ critique", "كتابة critique بالعربية", "عدم ذكر اسم الكاتب في critique", "لا فرق بينهما"), correctIndex = 0, explanation = "النقد الشخصي يضاف فقط في Compte rendu critique."),
                MathQuizQuestion(id = "frc_q4", unitId = uid, question = "ما الحجم المثالي لـ Compte rendu مقارنة بالنص الأصلي؟", options = listOf("نحو ثلث (1/3) حجم النص تقريباً", "أطول من النص الأصلي", "سطر واحد فقط", "نسخ كل فقرات النص"), correctIndex = 0, explanation = "التلخيص يحذف التفاصيل والأمثلة الزائدة."),
                MathQuizQuestion(id = "frc_q5", unitId = uid, question = "ما الضمير المعتمد أثناء سرد أفكار الكاتب؟", options = listOf("La 3e personne (il / l'auteur)", "La 1re personne (je)", "La 2e personne (tu)", "Vous"), correctIndex = 0, explanation = "يجب الحفاظ على الحياد باستخدام الغائب."),
                MathQuizQuestion(id = "frc_q6", unitId = uid, question = "أي فعل نقل يناسب فقرة يشرح فيها الكاتب الأسباب؟", options = listOf("Il explique / précise", "Il danse", "Il chante", "Il commande"), correctIndex = 0, explanation = "expliquer و préciser يعبّران عن الشرح والتفصيل."),
                MathQuizQuestion(id = "frc_q7", unitId = uid, question = "قبل تسليم ورقة الفرنسية، أهم مراجعة في التعبير هي:", options = listOf("تجنب النسخ الحرفي وفحص التأنيث/الجمع والأفعال", "حذف المقدمة", "تبديل العنوان", "حذف علامات الترقيم"), correctIndex = 0, explanation = "إعادة الصياغة وسلامة اللغة هما مفتاح العلامة الكاملة."),
                MathQuizQuestion(id = "frc_q8", unitId = uid, question = "في مقدمة Compte rendu، ماذا نعني بـ 'La visée'؟", options = listOf("الهدف التواصلي الذي يسعى إليه الكاتب", "عدد أسطر النص", "ثمن الجريدة", "مدينة ولادة القارئ"), correctIndex = 0, explanation = "الغاية قد تكون informer, rendre hommage, dénoncer, convaincre, أو inciter à agir.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "frc_f1", unitId = uid, category = "قالب", title = "جمل الإنقاذ لـ Compte rendu", formula = "L'auteur affirme que... • Ensuite, il explique que... • Enfin, il conclut que...", memoryTrick = "احفظها عن ظهر قلب — تحصد لك 4–5 نقاط في أي موضوع!"),
                MathFormulaCard(id = "frc_f2", unitId = uid, category = "مقدمة", title = "بطاقة الهوية (Accroche)", formula = "Ce texte [type], intitulé «...», écrit par [auteur], extrait de [source], vise à [...]", memoryTrick = "5 معلومات = نقطة كاملة في المقدمة!"),
                MathFormulaCard(id = "frc_f3", unitId = uid, category = "أفعال", title = "بنك أفعال النقل", formula = "affirme • soutient • souligne • dénonce • exhorte • conclut", memoryTrick = "لا تكرر الفعل 'dit' أكثر من مرة!"),
                MathFormulaCard(id = "frc_f4", unitId = uid, category = "Critique", title = "هيكل الفقرة النقدية", formula = "Forme (langue/structure) + Fond (importance) + Avis personnel argumenté", memoryTrick = "أساس العلامة الكاملة في اللغات والآداب!")
            )
        )
    }
}
