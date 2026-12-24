package com.example.teacher

/**
 * Complete Algerian BAC English ("اللغة الإنجليزية") — 4 exhaustive textbook-grade units
 * 16 detailed lessons • 12 BAC worked exercises • 32 quiz questions • 16 formula/template cards
 * Covering ALL 6 streams (LANG coef 5, PHILO coef 3, SCI/MATH/TECH/GESTION coef 2).
 */
object BacEnglishUnits {

    val units: List<MathUnit> = listOf(
        ethicsUnit(),
        foodSafetyUnit(),
        civilizationsAstronomyUnit(),
        pronunciationAndEssayUnit()
    )

    private fun ethicsUnit(): MathUnit {
        val uid = "en_ethics"
        return MathUnit(
            id = uid, order = 1,
            title = "Ethics in Business & Fighting Corruption",
            shortTitle = "Ethics & Business",
            subtitle = "Corruption • wish • unless • so...that • such...that • prefixes",
            accentHex = 0xFFDC2626, accentDarkHex = 0xFF991B1B,
            symbolBadge = "ETHICS", estimatedMinutes = 75, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.ENGLISH,
            funIntro = "وحدة Ethics in Business هي أشهر وحدة في بكالوريا الجزائر! قواعدها تتكرر حرفياً كل عام: wish, it's high time, unless, provided that, so...that, والـ prefixes السالبة!",
            lessons = listOf(
                MathLessonStep(
                    id = "ene_l1", title = "Grammar Gold: wish / it's high time / provided that / unless",
                    body = "• 'It's high time / It's about time + S + Past Simple' (حان الوقت لـ...).\n• 'I wish + S + Past Simple' (تمنّي في الحاضر) / 'had + V3' (ندم على الماضي) / 'would + V' (رغبة في المستقبل مع he/she/they).\n• 'Provided that / Providing that / As long as' = بشرط أن (+ Present Simple → Future).\n• 'Unless' = If ... not (إلا إذا).",
                    formula = "It's high time + S + V(ed) | Unless = If... not | I wish + past (present wish)",
                    quickExample = "«It's high time governments fought corruption.»",
                    funnyTip = "إذا رأيت 'It's high time' أو 'I wish' وبعدها حاضر، ارجع خطوة للماضي فوراً (Backshift)!",
                    commonTrap = "وضع 'not' بعد 'unless' مباشرة! Unless أصلاً منفية!",
                    checkQuestion = "Which sentence is grammatically correct?",
                    checkOptions = listOf("It's high time citizens fought bribery.", "It's high time citizens fight bribery.", "Unless you don't work, you fail.", "I wish I can fly yesterday."),
                    checkCorrectIndex = 0,
                    checkExplanation = "After 'It's high time + subject', always use the past simple tense."
                ),
                MathLessonStep(
                    id = "ene_l2", title = "Expressing Result: so...that vs such...that",
                    body = "• 'so + adjective/adverb + that + clause' (جدّاً لدرجة أن).\n• 'such + (a/an) + adjective + noun + that + clause'.\nمثال للفرق:\n- Corruption is **so** dangerous **that** it destroys the economy.\n- Corruption is **such a** dangerous problem **that** it destroys the economy.",
                    formula = "so + Adj/Adv + that | such + (a/an) + Adj + Noun + that",
                    quickExample = "«Fake medicines are so harmful that governments must ban them.»",
                    funnyTip = "إذا كان بعد الفراغ صفة فقط = SO. إذا كان بعد الفراغ (a/an + صفة + اسم) أو (صفة + اسم جمع) = SUCH!",
                    commonTrap = "كتابة 'so a big problem' أو 'such dangerous that' — تفقده نقطة التحويل!",
                    checkQuestion = "Choose the right form: 'Bribery is ___ serious issue that everyone must fight it.'",
                    checkOptions = listOf("such a", "so", "so a", "such"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'serious issue' is a singular countable noun phrase (Adj + Noun), so use 'such a'."
                ),
                MathLessonStep(
                    id = "ene_l3", title = "Key Vocabulary: Corruption, Bribery, Counterfeiting & Whistleblowing",
                    body = "• Bribery (الرشوة) • Embezzlement (الاختلاس) • Nepotism (المحسوبية) • Money laundering (غسيل الأموال) • Tax evasion (التهرب الضريبي) • Counterfeiting / Forgery (التزوير وتقليد السلع) • Fraud (الاحتيال) • Whistleblower (المبلّغ عن الفساد) • Honesty / Integrity (النزاهة) • Accountability (المساءلة).",
                    formula = "Unethical practices: bribery, fraud, nepotism, embezzlement, counterfeiting",
                    quickExample = "«A whistleblower reports illegal or corrupt practices inside a company.»",
                    funnyTip = "مفردات هذه الوحدة تنقذك أيضاً في كتابة فقرة مكافحة الفساد والغش في الامتحانات!",
                    commonTrap = "الخلط بين 'embezzlement' (سرقة أموال الشركة التي تعمل بها) و'bribery' (دفع مال للحصول على خدمة غير قانونية).",
                    checkQuestion = "What is 'nepotism'?",
                    checkOptions = listOf("Giving jobs unfairly to relatives or friends (المحسوبية)", "Selling fake shoes", "Paying taxes honestly", "Saving money in a bank"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Nepotism = favouritism shown to family or friends in employment."
                ),
                MathLessonStep(
                    id = "ene_l4", title = "Word Formation: Negative Prefixes & Noun/Adj Suffixes",
                    body = "سؤال شبه ثابت في كل بكالوريا (Divide into prefix + root + suffix أو Give opposites):\n• Prefixes للسلب: il- (before l: illegal, illiterate) • im- (before p/m: impossible, immoral) • ir- (before r: irresponsible, irregular) • in- (inefficient, inaccurate) • un- (unfair, unethical) • dis- (dishonest, disappear).\n• Suffixes للاسم: -tion, -ment, -ity, -ness, -ship. للصفة: -ful, -less, -able, -ic, -al.",
                    formula = "l→il | p/m→im | r→ir | other: un-/in-/dis-",
                    quickExample = "honest → dishonest | moral → immoral | legal → illegal | responsible → irresponsible",
                    funnyTip = "احفظ الثلاثي السريع للحرف الأول: L=il، P/M=im، R=ir!",
                    commonTrap = "كتابة 'unlegal' أو 'inmoral' — القاعدة الصوتية تحكم اختيار البادئة.",
                    checkQuestion = "What is the correct opposite of 'responsible'?",
                    checkOptions = listOf("irresponsible", "unresponsible", "imresponsible", "disresponsible"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Words starting with 'r' normally take the negative prefix 'ir-'."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "ene_e1", unitId = uid, title = "Rewrite sentences using 'unless' and 'I wish'",
                    difficulty = ExerciseDifficulty.EASY, tag = "Grammar • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Rewrite: (1) If governments don't pass strict laws, corruption will spread. (2) I regret cheating.",
                    formulaDisplay = "unless = if not  |  regret → I wish I had not + V3",
                    subQuestions = listOf("Rewrite both sentences accurately."),
                    hints = listOf("Delete 'don't' when using 'unless'."),
                    solutionSteps = listOf(
                        "(1) Unless governments pass strict laws, corruption will spread.",
                        "(2) I wish I hadn't cheated."
                    ),
                    finalAnswer = "Exact BAC transformation style!"
                ),
                MathExercise(
                    id = "ene_e2", unitId = uid, title = "Combine sentences with 'so...that' / 'such...that'",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "Result • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Combine: (1) Counterfeiting is dangerous. Consumers may lose their lives. (2) It is a widespread phenomenon. All countries fight it.",
                    formulaDisplay = "so + Adj + that | such a + Adj + Noun + that",
                    subQuestions = listOf("Combine both pairs cleanly."),
                    hints = listOf("Pair 1 has only an adjective; pair 2 has 'a widespread phenomenon'."),
                    solutionSteps = listOf(
                        "(1) Counterfeiting is so dangerous that consumers may lose their lives.",
                        "(2) It is such a widespread phenomenon that all countries fight it."
                    ),
                    finalAnswer = "so dangerous that | such a widespread phenomenon that."
                ),
                MathExercise(
                    id = "ene_e3", unitId = uid, title = "Divide words into prefix + root + suffix",
                    difficulty = ExerciseDifficulty.EASY, tag = "Morphology • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Complete the table for: dishonesty, illegally, corruption, irresponsible.",
                    formulaDisplay = "Prefix | Root | Suffix",
                    subQuestions = listOf("Split each word into its morphemes."),
                    hints = listOf("Some words have no prefix (e.g. corruption)."),
                    solutionSteps = listOf(
                        "dishonesty = dis- + honest + -y",
                        "illegally = il- + legal + -ly",
                        "corruption = Ø + corrupt + -ion",
                        "irresponsible = ir- + response/repons + -ible"
                    ),
                    finalAnswer = "Exact morpheme breakdown."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "ene_q1", unitId = uid, question = "What does 'counterfeiting' mean?", options = listOf("Forging/imitating products illegally (التزوير)", "Honest trading", "Recycling waste", "Teaching ethics"), correctIndex = 0, explanation = "Counterfeiting = producing fake/imitation goods like fake medicines or brands."),
                MathQuizQuestion(id = "ene_q2", unitId = uid, question = "'Provided that' expresses:", options = listOf("Condition (الشرط)", "Contrast", "Time", "Purpose"), correctIndex = 0, explanation = "Provided that = as long as = only if."),
                MathQuizQuestion(id = "ene_q3", unitId = uid, question = "Choose the right form: 'I wish I ___ harder for last year's exam.'", options = listOf("had studied", "study", "will study", "am studying"), correctIndex = 0, explanation = "Regret about a past action uses 'I wish + had + V3'."),
                MathQuizQuestion(id = "ene_q4", unitId = uid, question = "What is the opposite of 'ethical'?", options = listOf("unethical", "ilethical", "irethical", "disethical"), correctIndex = 0, explanation = "The standard negative prefix for 'ethical' is 'un-'."),
                MathQuizQuestion(id = "ene_q5", unitId = uid, question = "Fill in: 'He spoke ___ quickly that nobody understood him.'", options = listOf("so", "such", "such a", "very"), correctIndex = 0, explanation = "'quickly' is an adverb with no noun after it, so use 'so...that'."),
                MathQuizQuestion(id = "ene_q6", unitId = uid, question = "A person who hides profits to avoid paying taxes commits:", options = listOf("Tax evasion", "Fair trade", "Charity", "Accounting"), correctIndex = 0, explanation = "Tax evasion = التهرب الضريبي."),
                MathQuizQuestion(id = "ene_q7", unitId = uid, question = "Rewrite: 'If you don't respect ethics, you will lose trust.' = '___ you respect ethics, you will lose trust.'", options = listOf("Unless", "Provided that", "Because", "Although"), correctIndex = 0, explanation = "Unless = If... not."),
                MathQuizQuestion(id = "ene_q8", unitId = uid, question = "What does 'embezzlement' mean?", options = listOf("Stealing funds entrusted to you at work (الاختلاس)", "Writing exams", "Importing food", "Giving charity"), correctIndex = 0, explanation = "Embezzlement is theft of money placed in one's trust.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "ene_f1", unitId = uid, category = "Grammar", title = "Ethics Grammar Trio", formula = "It's high time + V₂ | Provided that = condition | Unless = if...not", memoryTrick = "Always step ONE tense back after 'wish' and 'it's high time'!"),
                MathFormulaCard(id = "ene_f2", unitId = uid, category = "Result", title = "So vs Such", formula = "so + Adj/Adv + that | such + (a/an) + Adj + Noun + that", memoryTrick = "Look right before 'that' — noun means SUCH!"),
                MathFormulaCard(id = "ene_f3", unitId = uid, category = "Prefixes", title = "Negative Prefixes Map", formula = "l→il | p,m→im | r→ir | unfair/dishonest/inefficient", memoryTrick = "Just check the first letter of the root!"),
                MathFormulaCard(id = "ene_f4", unitId = uid, category = "Vocab", title = "Top Ethics Words", formula = "bribery • fraud • nepotism • embezzlement • counterfeiting • whistleblower", memoryTrick = "Use 3 of them in your BAC essay!")
            )
        )
    }

    private fun foodSafetyUnit(): MathUnit {
        val uid = "en_safety"
        return MathUnit(
            id = uid, order = 2,
            title = "Food Safety, Advertising & Consumers",
            shortTitle = "Food & Safety",
            subtitle = "GMOs • Obesity • Passive Voice • Cause/Effect • Modals • Quantifiers",
            accentHex = 0xFFB91C1C, accentDarkHex = 0xFF7F1D1D,
            symbolBadge = "SAFE", estimatedMinutes = 70, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.ENGLISH,
            funIntro = "وحدة الطعام الصحي والإعلانات والأمان الغذائي ممتعة جداً وكلماتها يومية ومباشرة — مثالية لكتابة وضعية إدماجية ممتازة!",
            lessons = listOf(
                MathLessonStep(
                    id = "ens_l1", title = "Cause vs. Result Connectors & Passive Voice",
                    body = "• Cause: because / since / as (+ clause S+V) | because of / due to / owing to (+ noun/V-ing).\n• Result: therefore / consequently / as a result / so / thus.\n• Passive: Object + be (same tense) + Past Participle (+ by Subject).\n  - Present: is/are + V3 • Past: was/were + V3 • Modal: can/must/will + be + V3.",
                    formula = "because + S+V | because of + Noun | Passive: be + V3",
                    quickExample = "«Fast food causes obesity.» → «Obesity is caused by fast food.»",
                    funnyTip = "الفرق بين because و because of: إذا كان بعدها جملة (فاعل+فعل) اختر because، وإذا اسم/V-ing اختر because of!",
                    commonTrap = "كتابة 'because of he ate...' — خطأ فادح!",
                    checkQuestion = "Choose the right connector: '___ his bad diet, he suffers from obesity.'",
                    checkOptions = listOf("Because of", "Because", "Since", "As"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'his bad diet' is a noun phrase, so we use 'Because of' / 'Due to'."
                ),
                MathLessonStep(
                    id = "ens_l2", title = "Modals of Possibility, Obligation & Advice",
                    body = "• Obligation: must / have to (يجب). Prohibition: mustn't (ممنوع).\n• Absence of obligation: don't have to / needn't (لا داعي).\n• Advice: should / ought to / had better + base verb (ينبغي أن).\n• Possibility / Doubt: may / might / could (قد/ربما).",
                    formula = "must = obligation | mustn't = forbidden | should/had better = advice | might = possibility",
                    quickExample = "«Consumers ought to read food labels carefully.»",
                    funnyTip = "تذكّر 'had better' معناها نصيحة قوية وليست ماضياً، ويتبعها فعل مجرد (base verb) بلا 'to'!",
                    commonTrap = "وضع 'to' بعد must / should / might / had better!",
                    checkQuestion = "Which sentence expresses strong advice?",
                    checkOptions = listOf("You had better avoid junk food.", "You mustn't buy vegetables.", "You might eat sugar.", "You didn't have to sleep."),
                    checkCorrectIndex = 0,
                    checkExplanation = "'had better + base verb' expresses strong practical advice."
                ),
                MathLessonStep(
                    id = "ens_l3", title = "Quantifiers & Gerund (V-ing) vs Infinitive (to + V)",
                    body = "• المعدود (Countable): many, few / a few.\n• غير المعدود (Uncountable): much, little / a little.\n• كلاهما: a lot of, plenty of, some, any, too much/many.\n• Gerund (-ing) بعد حروف الجر (of, in, about, without, after) وبعد أفعال (avoid, enjoy, stop, keep, suggest).\n• Infinitive (to + V) بعد (want, decide, refuse, agree, hope).",
                    formula = "many/few (countable) | much/little (uncountable) | Prep + V-ing",
                    quickExample = "«Too much sugar causes diabetes.» / «Avoid eating late at night.»",
                    funnyTip = "الـ fat و sugar و money و food كلها غير معدودة (uncountable) ← much / little!",
                    commonTrap = "كتابة 'too many sugar' أو 'avoid to eat' — الصحيح too much sugar و avoid eating!",
                    checkQuestion = "Choose the correct phrase: 'People should eat ___ vegetables and ___ junk food.'",
                    checkOptions = listOf("many / little", "much / few", "few / many", "little / much"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'vegetables' is countable (many), while 'junk food' is uncountable (little)."
                ),
                MathLessonStep(
                    id = "ens_l4", title = "Safety Vocabulary: Advertising, Organic Food & Health",
                    body = "• Junk food / Fast food (الوجبات السريعة) • Obesity / Overweight (السمنة) • Organic food (الطعام العضوي الطبيعي) • GMOs (الكائنات المعدّلة وراثياً) • Additives / Preservatives (الإضافات والمواد الحافظة) • Food poisoning (التسمم الغذائي) • Misleading ads (إعلانات مضللة) • Balanced diet (نظام غذائي متوازن) • Diabetes / Heart disease (السكري وأمراض القلب).",
                    formula = "Problem: junk food, additives, misleading ads → Solution: balanced diet, organic food, sports",
                    quickExample = "«Advertisers often target children with colourful, misleading commercials.»",
                    funnyTip = "احفظ زوج (المشكلة/الحل) هذا لتكتب أي فقرة عن الصحة والإعلان في 5 دقائق!",
                    commonTrap = "ترجمة كلمة 'preservatives' بمعنى خطأ — معناها «مواد حافظة» تضاف للأغذية المصنعة.",
                    checkQuestion = "What does 'organic food' refer to?",
                    checkOptions = listOf("Natural food grown without chemical pesticides", "Food full of sugar", "Fast food from restaurants", "Artificial medicine"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Organic = طبيعي وعضوي بدون مبيدات كيميائية."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "ens_e1", unitId = uid, title = "Transform Active → Passive",
                    difficulty = ExerciseDifficulty.EASY, tag = "Passive • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Rewrite: «Companies manipulate young consumers with clever ads.»",
                    formulaDisplay = "Object + is/are + V3 + by...",
                    subQuestions = listOf("Put the sentence into the passive voice."),
                    hints = listOf("Start with 'Young consumers'."),
                    solutionSteps = listOf("Young consumers are manipulated by companies with clever ads."),
                    finalAnswer = "Young consumers are manipulated by companies with clever ads."
                ),
                MathExercise(
                    id = "ens_e2", unitId = uid, title = "Modal Passive Transformation",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "Passive • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Rewrite: «Governments must ban harmful food additives.»",
                    formulaDisplay = "Object + must be + V3 + by...",
                    subQuestions = listOf("Put the sentence into the passive voice."),
                    hints = listOf("Keep 'must' and add 'be' + V3."),
                    solutionSteps = listOf("Harmful food additives must be banned by governments."),
                    finalAnswer = "Harmful food additives must be banned by governments."
                ),
                MathExercise(
                    id = "ens_e3", unitId = uid, title = "Join clauses with 'Because of' vs 'Because'",
                    difficulty = ExerciseDifficulty.EASY, tag = "Connectors • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Rewrite using 'due to': «Many teens suffer from obesity because they consume too much fast food.»",
                    formulaDisplay = "because + clause → due to + noun/V-ing",
                    subQuestions = listOf("Turn the clause into a noun phrase after 'due to'."),
                    hints = listOf("'consuming too much fast food' or 'the excessive consumption of fast food'."),
                    solutionSteps = listOf("Many teens suffer from obesity due to consuming too much fast food."),
                    finalAnswer = "due to consuming too much fast food."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "ens_q1", unitId = uid, question = "What does 'GMOs' stand for?", options = listOf("Genetically Modified Organisms", "Global Marketing Offices", "Good Morning Organizations", "General Medical Order"), correctIndex = 0, explanation = "GMOs = الكائنات المعدّلة وراثياً."),
                MathQuizQuestion(id = "ens_q2", unitId = uid, question = "Passive of 'Ads influence children':", options = listOf("Children are influenced by ads.", "Children were influenced by ads.", "Children will be influenced.", "Children influence ads."), correctIndex = 0, explanation = "Present simple active → is/are + V3."),
                MathQuizQuestion(id = "ens_q3", unitId = uid, question = "Choose the right quantifier: 'Too ___ sugar is bad for your teeth.'", options = listOf("much", "many", "few", "a few"), correctIndex = 0, explanation = "'sugar' is an uncountable noun."),
                MathQuizQuestion(id = "ens_q4", unitId = uid, question = "After 'avoid', the verb takes:", options = listOf("-ing (gerund: avoid eating)", "to + verb", "past simple", "will + verb"), correctIndex = 0, explanation = "Verbs like avoid, enjoy, stop take gerund (-ing)."),
                MathQuizQuestion(id = "ens_q5", unitId = uid, question = "Which connector introduces a RESULT?", options = listOf("Consequently / Therefore", "Due to", "Since", "Although"), correctIndex = 0, explanation = "Consequently = لذلك / نتيجة لذلك."),
                MathQuizQuestion(id = "ens_q6", unitId = uid, question = "What is the opposite of 'healthy'?", options = listOf("unhealthy", "dishealthy", "imhealthy", "ilhealthy"), correctIndex = 0, explanation = "Prefix 'un-' forms unhealthy."),
                MathQuizQuestion(id = "ens_q7", unitId = uid, question = "'You ___ smoke inside a hospital.' (prohibition)", options = listOf("mustn't", "don't have to", "might", "shouldn't have"), correctIndex = 0, explanation = "mustn't expresses strict prohibition."),
                MathQuizQuestion(id = "ens_q8", unitId = uid, question = "What does 'misleading' mean in advertising?", options = listOf("Giving a false or deceptive impression (مضلّل)", "Very honest", "Cheap", "Healthy"), correctIndex = 0, explanation = "Misleading ads trick consumers into buying bad products.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "ens_f1", unitId = uid, category = "Connectors", title = "Because vs Because of", formula = "because/since + S+V | because of/due to + Noun phrase", memoryTrick = "One quick look at what follows the blank gives you the mark!"),
                MathFormulaCard(id = "ens_f2", unitId = uid, category = "Passive", title = "Passive Voice Quick Map", formula = "Pres: is/are+V3 | Past: was/were+V3 | Modal: must/can be+V3", memoryTrick = "Always keep the SAME tense!"),
                MathFormulaCard(id = "ens_f3", unitId = uid, category = "Quantifiers", title = "Countable vs Uncountable", formula = "many/few (countable) | much/little (uncountable)", memoryTrick = "sugar, money, water, food = MUCH!"),
                MathFormulaCard(id = "ens_f4", unitId = uid, category = "Modals", title = "Modals Cheat Sheet", formula = "must=obligation | mustn't=ban | should/had better=advice | may/might=maybe", memoryTrick = "Always followed by bare infinitive!")
            )
        )
    }

    private fun civilizationsAstronomyUnit(): MathUnit {
        val uid = "en_civ_astro"
        return MathUnit(
            id = uid, order = 3,
            title = "Astronomy, Ancient Civilizations & Reported Speech",
            shortTitle = "Astro. & Speech",
            subtitle = "Astronomy (SCI) • Civilizations • Conditionals • Reported Speech",
            accentHex = 0xFF991B1B, accentDarkHex = 0xFF7F1D1D,
            symbolBadge = "CIV", estimatedMinutes = 75, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.ENGLISH,
            funIntro = "وحدة Astronomy (للعلميين والتقنيين) وCivilizations (للآداب واللغات) مع قاعدتي Conditionals و Reported Speech الثابتتين في كل بكالوريا!",
            lessons = listOf(
                MathLessonStep(
                    id = "enc_l1", title = "Conditionals (Types 0, 1, 2, 3) & Used to / Had to",
                    body = "• Type 0 (facts): If + Present → Present.\n• Type 1 (possible): If + Present → will + V.\n• Type 2 (imaginary): If + Past Simple → would + V.\n• Type 3 (past regret): If + had + V3 → would have + V3.\n• Civilizations past habit: 'Ancient Greeks used to / had to / were able to...'.",
                    formula = "T1: pres→will | T2: past→would | T3: had+V3→would have+V3",
                    quickExample = "«If ancient civilizations had not traded, they wouldn't have flourished.»",
                    funnyTip = "تذكّر: لا توجد 'will' أو 'would' مباشرة بعد 'If' في جملة الشرط أبداً!",
                    commonTrap = "الخلط بين Type 2 (would + V) وType 3 (would have + V3).",
                    checkQuestion = "Which conditional form matches Type 2?",
                    checkOptions = listOf("If I studied more, I would get 18.", "If I study more, I would get 18.", "If I studied more, I will get 18.", "If I had studied, I will get 18."),
                    checkCorrectIndex = 0,
                    checkExplanation = "Type 2 = If + Past Simple, ... would + base verb."
                ),
                MathLessonStep(
                    id = "enc_l2", title = "Reported Speech (Direct → Indirect)",
                    body = "عندما يكون فعل القول في الماضي (said / asked / told):\n• Present Simple → Past Simple • Past Simple → Past Perfect (had + V3) • will → would • can → could • must → had to.\n• الأسئلة: نضيف 'if/whether' لأسئلة Yes/No أو نحتفظ بكلمة السؤال (where/why) مع ترتيب جملة عادية (S + V).\n• الأوامر: told/asked someone + to / not to + verb.",
                    formula = "pres→past | past→had+V3 | will→would | Yes/No Q → if + S + V",
                    quickExample = "She asked: «Do you like space?» → She asked if I liked space.",
                    funnyTip = "في السؤال غير المباشر: لا تستعمل علامة الاستفهام (?) ولا فعل مساعد (do/did)!",
                    commonTrap = "بقاء الترتيب الاستفهامي بعد 'if' (خطأ: asked if did I like ← صحيح: asked if I liked).",
                    checkQuestion = "Report: He said, «I will visit the observatory tomorrow.»",
                    checkOptions = listOf("He said that he would visit the observatory the next day.", "He said he will visit tomorrow.", "He said I would visit today.", "He says he visited yesterday."),
                    checkCorrectIndex = 0,
                    checkExplanation = "will → would • tomorrow → the next day / the following day."
                ),
                MathLessonStep(
                    id = "enc_l3", title = "Astronomy & Space Vocabulary (Scientific Streams)",
                    body = "• Solar system (المجموعة الشمسية) • Planet / Dwarf planet (كوكب) • Orbit / Revolve around (يدور حول) • Satellite / Probe (قمر صناعي / مسبار) • Telescope (تلسكوب) • Galaxy / Milky Way (مجرة / درب التبانة) • Gravity (الجاذبية) • Meteorite / Asteroid (نيزك / كويكب) • Eclipse (كسوف/خسوف) • Explore the universe (استكشاف الكون).",
                    formula = "Space facts use Present Simple: Planets orbit the Sun. Earth revolves around the Sun.",
                    quickExample = "«NASA sent a probe to explore Mars and look for signs of water.»",
                    funnyTip = "معرفة الفارق بين 'rotate' (يدور حول نفسه) و'revolve/orbit' (يدور حول الشمس) تفيدك في الفهم والفيزياء معاً!",
                    commonTrap = "استعمال 'was' مع حقائق علمية ثابتة — الحقائق الفلكية تُكتب في الحاضر البسيط!",
                    checkQuestion = "What instrument helps astronomers observe distant stars and galaxies?",
                    checkOptions = listOf("A telescope", "A microscope", "A compass", "A thermometer"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Telescope = مرقب فلكي للأجرام البعيدة."
                ),
                MathLessonStep(
                    id = "enc_l4", title = "Concession & Contrast + Expressing Purpose",
                    body = "• Contrast / Concession: Although / Though / Even though (+ S+V) | In spite of / Despite (+ Noun/V-ing) | However / Yet.\n• Purpose: to / in order to / so as to (+ base verb) | so that / in order that (+ S + can/could/may + V).",
                    formula = "Although + S+V | Despite + Noun/V-ing | in order to + V | so that + S+can+V",
                    quickExample = "«Scientists spend billions in order to discover new planets.»",
                    funnyTip = "لا تكتب أبداً 'Despite of' — دائماً 'Despite' بدون 'of'، أو 'In spite of' مع 'of'!",
                    commonTrap = "الخلط بين 'so as to + V' و'so that + S+V'.",
                    checkQuestion = "Choose the correct option: '___ the high cost, space exploration continues.'",
                    checkOptions = listOf("Despite", "Although", "Because", "Even though"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'the high cost' is a noun phrase, so use 'Despite' or 'In spite of'."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "enc_e1", unitId = uid, title = "Complete the conditional sentence",
                    difficulty = ExerciseDifficulty.EASY, tag = "Conditionals",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Put the verbs in brackets in the right tense: If scientists (discover) life on Mars, it (change) history.",
                    formulaDisplay = "Type 2 (imaginary present/future)",
                    subQuestions = listOf("Write the correct Type 2 form."),
                    hints = listOf("Past simple + would + verb."),
                    solutionSteps = listOf("If scientists discovered life on Mars, it would change history."),
                    finalAnswer = "discovered / would change."
                ),
                MathExercise(
                    id = "enc_e2", unitId = uid, title = "Transform Direct → Reported Speech",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "Speech • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Report: (1) «Why do nations spend money on space?» he asked. (2) «Don't waste resources,» the expert warned.",
                    formulaDisplay = "WH + S + V | warned + O + not to + V",
                    subQuestions = listOf("Convert both sentences accurately."),
                    hints = listOf("Drop 'do' and change 'spend' to past simple."),
                    solutionSteps = listOf(
                        "(1) He asked why nations spent money on space.",
                        "(2) The expert warned us not to waste resources."
                    ),
                    finalAnswer = "asked why nations spent | warned us not to waste."
                ),
                MathExercise(
                    id = "enc_e3", unitId = uid, title = "Rewrite using 'Despite' / 'So that'",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "Connectors • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Rewrite: «Although space travel is risky, astronauts dream of visiting Mars.» using 'Despite'.",
                    formulaDisplay = "Although + clause → Despite + V-ing/Noun",
                    subQuestions = listOf("Transform correctly."),
                    hints = listOf("'the risk of space travel' or 'space travel being risky'."),
                    solutionSteps = listOf("Despite the risks of space travel, astronauts dream of visiting Mars."),
                    finalAnswer = "Despite the risks of space travel, astronauts dream of visiting Mars."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "enc_q1", unitId = uid, question = "What does the word 'flourish' mean in Ancient Civilizations?", options = listOf("Prosper and grow successfully (ازدهرت)", "Collapse completely", "Disappear slowly", "Fight violently"), correctIndex = 0, explanation = "Flourish = thrive = prosper (ازدهر)."),
                MathQuizQuestion(id = "enc_q2", unitId = uid, question = "Identify the Type 3 conditional:", options = listOf("If they had worked, they would have succeeded.", "If they work, they will succeed.", "If they worked, they would succeed.", "If water boils, it evaporates."), correctIndex = 0, explanation = "Type 3 = If + had + V3, ... would have + V3."),
                MathQuizQuestion(id = "enc_q3", unitId = uid, question = "Report: She said, «I am reading about Saturn.»", options = listOf("She said she was reading about Saturn.", "She said she is reading about Saturn.", "She said I read about Saturn.", "She said she will read."), correctIndex = 0, explanation = "Present continuous (am reading) shifts to past continuous (was reading)."),
                MathQuizQuestion(id = "enc_q4", unitId = uid, question = "Which preposition pairs with 'in spite'?", options = listOf("of (in spite of)", "to", "for", "at"), correctIndex = 0, explanation = "In spite OF = Despite (without 'of')."),
                MathQuizQuestion(id = "enc_q5", unitId = uid, question = "What keeps planets in orbit around the Sun?", options = listOf("Gravity", "Electricity", "Sound", "Wind"), correctIndex = 0, explanation = "Gravitational force keeps planets orbiting the Sun."),
                MathQuizQuestion(id = "enc_q6", unitId = uid, question = "Choose the right purpose connector: 'She studies hard ___ pass the BAC.'", options = listOf("in order to", "so that", "despite", "although"), correctIndex = 0, explanation = "'in order to' is followed directly by a base verb."),
                MathQuizQuestion(id = "enc_q7", unitId = uid, question = "Change time word in reported speech: 'yesterday' becomes:", options = listOf("the day before / the previous day", "the next day", "that day", "now"), correctIndex = 0, explanation = "yesterday → the day before; tomorrow → the next day."),
                MathQuizQuestion(id = "enc_q8", unitId = uid, question = "What does 'collapse' mean regarding civilizations?", options = listOf("Fall down / decline suddenly (انهارت)", "Start building", "Celebrate", "Trade peacefully"), correctIndex = 0, explanation = "Collapse = fall / end suddenly.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "enc_f1", unitId = uid, category = "Conditionals", title = "The 3 Conditionals", formula = "T1: pres→will | T2: past→would | T3: had+V3→would have+V3", memoryTrick = "Never put 'will' or 'would' right after 'if'!"),
                MathFormulaCard(id = "enc_f2", unitId = uid, category = "Speech", title = "Reported Speech Shifts", formula = "pres→past | past→had+V3 | will→would | can→could | tomorrow→next day", memoryTrick = "No question mark (?) in reported questions!"),
                MathFormulaCard(id = "enc_f3", unitId = uid, category = "Contrast", title = "Although vs Despite", formula = "Although + S+V | Despite / In spite of + Noun/V-ing", memoryTrick = "Never write 'despite of'!"),
                MathFormulaCard(id = "enc_f4", unitId = uid, category = "Purpose", title = "Purpose Connectors", formula = "to / in order to / so as to + V | so that + S + can/may + V", memoryTrick = "Check if a subject follows the blank!")
            )
        )
    }

    private fun pronunciationAndEssayUnit(): MathUnit {
        val uid = "en_tricks_essay"
        return MathUnit(
            id = uid, order = 4,
            title = "Pronunciation (-ed / -s / Stress / Silent Letters) & Essay Template",
            shortTitle = "Pronun. & Essay",
            subtitle = "Final -ed/-s • Syllable Stress • Silent Letters • Ready Template",
            accentHex = 0xFF7F1D1D, accentDarkHex = 0xFF450A0A,
            symbolBadge = "/id/", estimatedMinutes = 65, streams = BacStream.ALL_STREAMS,
            subject = BacSubject.ENGLISH,
            funIntro = "نقاط النطق (final -ed, final -s, stress, silent letters) أسهل هدية في امتحان الإنجليزية، ومع قالب الفقرة الذهبي تضمن 5/6 في التعبير!",
            lessons = listOf(
                MathLessonStep(
                    id = "ent_l1", title = "Final -ed & Final -s Rules (100% Guaranteed Point!)",
                    body = "• Final -ed: /ɪd/ after /t, d/. /t/ after /p, k, f, s, ʃ, tʃ/. /d/ after all other sounds.\n• Final -s: /ɪz/ after /s, z, ʃ, ʒ, tʃ, dʒ/. /s/ after /p, t, k, f, θ/. /z/ after all other sounds.",
                    formula = "-ed → /ɪd/ (t,d) | /t/ (p,k,f,s,sh,ch) | /d/ (rest)",
                    quickExample = "wanted → /ɪd/ • worked → /t/ • played → /d/",
                    funnyTip = "تحفظ حروف /t/ لـ -ed بكلمة: «P-K-F-S-SH-CH» (صوت همس بلا اهتزاز الحنجرة)!",
                    commonTrap = "النظر إلى الحرف المكتوب بدل الصوت المنطوق (مثال: laughed ينتهي بصوت /f/ ← /t/)!",
                    checkQuestion = "How is the final -ed pronounced in 'decided'?",
                    checkOptions = listOf("/ɪd/", "/t/", "/d/", "/ɪz/"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'decide' ends in the /d/ sound, so -ed is pronounced /ɪd/."
                ),
                MathLessonStep(
                    id = "ent_l2", title = "Universal BAC Essay Template (5/5 Points)",
                    body = "• Introduction: Nowadays, [topic] has become a crucial issue. It affects society in many ways and deserves serious attention.\n• Body: First of all, ... (reason 1). Moreover, ... (reason 2). As a result, ... / For example, ...\n• Conclusion: To conclude, we must all cooperate to solve/promote [topic] for a better future.",
                    formula = "Topic sentence → 2–3 linking words (First, Moreover, Finally) → Conclusion",
                    quickExample = "احرص على ترك مسافة بداية الفقرة وعلامات الترقيم (Capital letter + Full stop).",
                    funnyTip = "الوضعية البسيطة الخالية من الأخطاء تربح نقاطاً أكثر من فقرة معقدة مليئة بالأخطاء!",
                    commonTrap = "نسيان أدوات الربط (First, Secondly, In addition, As a result, To sum up).",
                    checkQuestion = "Which linking expression introduces the conclusion?",
                    checkOptions = listOf("To sum up / All in all", "First of all", "Because of", "However"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'To sum up / In conclusion / All in all' smoothly open the closing sentence."
                ),
                MathLessonStep(
                    id = "ent_l3", title = "Syllable Stress & Silent Letters",
                    body = "• Stress on 2nd-to-last (penultimate) syllable: words ending in **-tion, -sion, -ic, -ial** (e.g., eduCAtion, ecoNOmic, inDUStrial).\n• Stress on 3rd-to-last syllable: words ending in **-cy, -ty, -phy, -gy, -al** (e.g., deMOcracy, phoTOgraphy, geOLogy, ethics).\n• Silent letters: **k** (know, knife), **w** (write, wrong), **b** (doubt, debt, climb), **h** (honest, hour), **t** (listen, castle), **g** (sign, foreign).",
                    formula = "-tion/-sion/-ic → BEFORE ending | -ty/-gy/-phy → 3rd from end",
                    quickExample = "Silent letters: **h**onest, **k**nowledge, dou**b**t, lis**t**en, forei**g**n.",
                    funnyTip = "عدّ المقاطع الصوتية بعدد حروف العلة المنطوقة (vowels) — كل مقطع له vowel واحدة!",
                    commonTrap = "إغفال silent 'b' في كلمة 'debt' أو 'doubt' وهما شائعتان في وحدة الفساد!",
                    checkQuestion = "Which letter is silent in the word 'honest'?",
                    checkOptions = listOf("h", "o", "n", "t"),
                    checkCorrectIndex = 0,
                    checkExplanation = "'honest' starts with a silent 'h', pronounced /ˈɒnɪst/."
                ),
                MathLessonStep(
                    id = "ent_l4", title = "Reading Comprehension Tricks (Questions, Reference & Title)",
                    body = "• True / False: انتبه لكلمات الفخ (only, never, all, always, must, rarely).\n• Reference words (it, they, their, which, who, this): ارجع للجملة السابقة وطابق المفرد/الجمع والعاقل/غير العاقل.\n• Finding synonyms (Closest in meaning): الكلمة البديلة لها نفس النوع النحوي (اسم = اسم، فعل = فعل، ماضي = ماضي، جمع = جمع).\n• General idea / Title: اقرأ الجملة الأولى والأخيرة من النص — غالباً تحملان العنوان الدقيق!",
                    formula = "Synonyms match grammar class (N=N, V=V, Adj=Adj, Plural=Plural)",
                    quickExample = "إذا طُلب مرادف 'important' فالإجابة صفة مثل 'crucial / essential' وليست اسماً!",
                    funnyTip = "لا تنس نسخ الجملة الصحيحة من النص حرفياً في أسئلة (Answer the questions) لتفادي الأخطاء الإملائية!",
                    commonTrap = "استخراج فعل مضارع كمرادف لفعل ماضٍ أو اسم مفرد كمرادف لجمع.",
                    checkQuestion = "If a text asks for a synonym of 'problems' (plural noun), the best match must be:",
                    checkOptions = listOf("Another plural noun (e.g. issues)", "An adjective (e.g. difficult)", "A verb (e.g. solve)", "An adverb (e.g. sadly)"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Synonyms always share the exact same part of speech and number."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "ent_e1", unitId = uid, title = "Classify final -ed pronunciation",
                    difficulty = ExerciseDifficulty.EASY, tag = "Pronunciation",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Classify: stopped, visited, cleaned, laughed.",
                    formulaDisplay = "/t/  |  /d/  |  /ɪd/",
                    subQuestions = listOf("Place each word in the right column."),
                    hints = listOf("laugh ends with /f/ sound!"),
                    solutionSteps = listOf(
                        "/ɪd/: visited",
                        "/t/: stopped, laughed",
                        "/d/: cleaned"
                    ),
                    finalAnswer = "visited (/ɪd/) • stopped/laughed (/t/) • cleaned (/d/)."
                ),
                MathExercise(
                    id = "ent_e2", unitId = uid, title = "Classify final -s pronunciation",
                    difficulty = ExerciseDifficulty.EASY, tag = "Pronunciation • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Classify: books, planets, boxes, companies, washes.",
                    formulaDisplay = "/s/  |  /z/  |  /ɪz/",
                    subQuestions = listOf("Place each word in its phonetic column."),
                    hints = listOf("boxes & washes end in sibilant sounds."),
                    solutionSteps = listOf(
                        "/s/: books, planets",
                        "/ɪz/: boxes, washes",
                        "/z/: companies"
                    ),
                    finalAnswer = "/s/: books, planets | /ɪz/: boxes, washes | /z/: companies."
                ),
                MathExercise(
                    id = "ent_e3", unitId = uid, title = "Spot the silent letter",
                    difficulty = ExerciseDifficulty.EASY, tag = "Phonetics • BAC",
                    streams = BacStream.ALL_STREAMS,
                    statement = "Underline the silent letter in: debt, listen, foreign, knowledge.",
                    formulaDisplay = "Silent consonants",
                    subQuestions = listOf("Identify the single unpronounced letter in each word."),
                    hints = listOf("Think of how you say each word out loud."),
                    solutionSteps = listOf(
                        "debt → b • listen → t • foreign → g • knowledge → k (and w)."
                    ),
                    finalAnswer = "b, t, g, k."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "ent_q1", unitId = uid, question = "How is the final -s pronounced in 'watches'?", options = listOf("/ɪz/", "/s/", "/z/", "/ɪd/"), correctIndex = 0, explanation = "Ends with /tʃ/ sound, so -s becomes /ɪz/."),
                MathQuizQuestion(id = "ent_q2", unitId = uid, question = "In 'educaTION', which syllable is stressed?", options = listOf("The syllable right before -tion (-CA-)", "The very first syllable", "The last syllable -tion", "No stress"), correctIndex = 0, explanation = "Words ending in -tion / -sion / -ic take stress on the penultimate syllable."),
                MathQuizQuestion(id = "ent_q3", unitId = uid, question = "How is the final -ed pronounced in 'washed'?", options = listOf("/t/", "/d/", "/ɪd/", "/ɪz/"), correctIndex = 0, explanation = "Ends in voiceless /ʃ/ sound, so -ed becomes /t/."),
                MathQuizQuestion(id = "ent_q4", unitId = uid, question = "Which letter is silent in 'doubt'?", options = listOf("b", "d", "t", "o"), correctIndex = 0, explanation = "The 'b' in doubt and debt is completely silent."),
                MathQuizQuestion(id = "ent_q5", unitId = uid, question = "In 'ecoNOmic', why is the stress on -NO-?", options = listOf("Because it ends with -ic (stress on penultimate syllable)", "Because it is a verb", "Because it has two letters", "Random choice"), correctIndex = 0, explanation = "-ic / -tion / -sion take stress right before the suffix."),
                MathQuizQuestion(id = "ent_q6", unitId = uid, question = "How is the final -s pronounced in 'maps'?", options = listOf("/s/", "/z/", "/ɪz/", "/t/"), correctIndex = 0, explanation = "Ends in /p/ sound, so -s is pronounced /s/."),
                MathQuizQuestion(id = "ent_q7", unitId = uid, question = "In a reading passage, 'their' always refers to:", options = listOf("A plural noun mentioned earlier", "A singular object", "A date", "An adjective"), correctIndex = 0, explanation = "'their' is a plural possessive determiner."),
                MathQuizQuestion(id = "ent_q8", unitId = uid, question = "Which linking word adds a second supporting idea in an essay?", options = listOf("Moreover / In addition", "To conclude", "Because of", "Unless"), correctIndex = 0, explanation = "Moreover / Furthermore / In addition add arguments smoothly.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "ent_f1", unitId = uid, category = "Stress", title = "Golden Stress Rule", formula = "-tion / -sion / -ic → stress on syllable BEFORE ending!", memoryTrick = "تحلّ نصف أسئلة الـ stress في ثانيتين: eduCAtion, ecoNOmic!"),
                MathFormulaCard(id = "ent_f2", unitId = uid, category = "Final -ed", title = "Final -ed Map", formula = "/ɪd/: t,d | /t/: p,k,f,s,sh,ch | /d/: all other sounds", memoryTrick = "Check the final SOUND, not letter (laughed=/f/→/t/)!"),
                MathFormulaCard(id = "ent_f3", unitId = uid, category = "Final -s", title = "Final -s Map", formula = "/ɪz/: s,z,sh,ch,dge | /s/: p,t,k,f,θ | /z/: rest", memoryTrick = "Sibilants always take /ɪz/!"),
                MathFormulaCard(id = "ent_f4", unitId = uid, category = "Essay", title = "3-Paragraph Essay Blueprint", formula = "Intro (issue) → Body (First, Moreover, Finally) → Conclusion (To sum up)", memoryTrick = "Clean grammar + clear linkers = 5/5!")
            )
        )
    }
}
