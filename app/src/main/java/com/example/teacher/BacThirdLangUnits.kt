package com.example.teacher

/**
 * Complete Algerian BAC Third Foreign Language ("اللغة الأجنبية الثالثة") — 3 full units
 * Covering Spanish (Español), German (Deutsch), and Italian (Italiano) for LANG stream (coef 4).
 */
object BacThirdLangUnits {

    private val langOnly = setOf(BacStream.LANG)

    val units: List<MathUnit> = listOf(spanishUnit(), germanUnit(), italianUnit())

    private fun spanishUnit(): MathUnit {
        val uid = "tl_spanish"
        return MathUnit(
            id = uid, order = 1,
            title = "Español (الإسبانية): الأزمنة + Ser/Estar + التعبير الكتابي",
            shortTitle = "Español",
            subtitle = "Ser/Estar • Pretérito • Subjuntivo • Por/Para • Redacción",
            accentHex = 0xFFBE185D, accentDarkHex = 0xFF831843,
            symbolBadge = "ES", estimatedMinutes = 75, streams = langOnly,
            subject = BacSubject.THIRD_LANG,
            funIntro = "¡Hola campeón! معامل 4 في اللغات الأجنبية يرفع المعدل بقوة: اضبط Ser/Estar والأزمنة الأساسية وأسلوب غير المباشر وقالب Redacción لتحصد 18/20!",
            lessons = listOf(
                MathLessonStep(
                    id = "tls_l1", title = "الفرق الذهبي بين SER و ESTAR و Por vs Para",
                    body = "• SER: الهوية، الجنسية، المهنة، الوصف الدائم، المادة، الوقت والتاريخ.\n• ESTAR: الموقع الجغرافي، الحالة المؤقتة، المشاعر، والفعل المستمر (estar + gerundio).\n• Por = السبب، المدة، الوسيلة، السعر، التبادل.\n• Para = الهدف/الغاية، المستفيد، الاتجاه، الأجل الزمني، الرأي (Para mí).",
                    formula = "SER = دائم (هوّية/مهنة) | ESTAR = مؤقت أو موقع (مكان/حالة)",
                    quickExample = "«Soy argelino (SER). Estoy en Argel (ESTAR). Estudio para aprobar.»",
                    funnyTip = "تذكّر الاختصار المشهور: PLACE لـ ESTAR (Position, Location, Action, Condition, Emotion) و DOCTOR لـ SER!",
                    commonTrap = "استعمال SER للموقع الجغرافي! الموقع يأخذ دائماً ESTAR (حتى لو كان ثابتاً مثل المدن والبلدان).",
                    checkQuestion = "ما الفعل الصحيح في جملة: «Madrid ___ en España.»؟",
                    checkOptions = listOf("está (ESTAR)", "es (SER)", "son", "tiene"),
                    checkCorrectIndex = 0,
                    checkExplanation = "للموقع الجغرافي نستخدم دائماً الفعل ESTAR حتى لو كان المكان ثابتاً."
                ),
                MathLessonStep(
                    id = "tls_l2", title = "الماضي البسيط (Indefinido) مقابل الماضي الناقص (Imperfecto)",
                    body = "• Pretérito Indefinido: حدث منتهٍ ومحدد في الماضي مع دلائل مثل (ayer, el año pasado, en 1962, una vez).\n• Pretérito Imperfecto: وصف الأشخاص والأماكن، العادة المتكررة في الماضي، أو الحدث المستمر الذي يقطعه حدث آخر (antes, siempre, todos los días, mientras).\n• عند الجمع بينهما: الخلفية المستمرة في Imperfecto والحدث المفاجئ القاطع في Indefinido.",
                    formula = "Imperfecto (خلفية/عادة) + Indefinido (حدث مفاجئ/منتهٍ)",
                    quickExample = "«Mientras estudiaba (Imperfecto), sonó (Indefinido) el teléfono.»",
                    funnyTip = "تخيّل الفيلم: Imperfecto هو الديكور والإضاءة، و Indefinido هو لحظة الأكشن!",
                    commonTrap = "تصريف أفعال مثل (ir, ser, hacer, tener, decir) بقاعدة منتظمة في Indefinido — هذه أفعال شاذة يجب حفظ جذورها (fui, hice, tuve, dije).",
                    checkQuestion = "أي زمن نختاره بعد الدليل «ayer por la tarde»؟",
                    checkOptions = listOf("Pretérito Indefinido", "Pretérito Imperfecto", "Futuro Simple", "Presente de Subjuntivo"),
                    checkCorrectIndex = 0,
                    checkExplanation = "الدليل «ayer» يحدد وقتاً منتهياً في الماضي فنستخدم Pretérito Indefinido."
                ),
                MathLessonStep(
                    id = "tls_l3", title = "الشرطي (Subjuntivo) والأدوات الشرطية في البكالوريا",
                    body = "نستخدم Presente de Subjuntivo بعد:\n• الرغبة والتمني: querer que, desear que, esperar que, ojalá.\n• المشاعر والآراء الشخصية: me alegra que, es importante que, es necesario que.\n• النفي/الشك: no creo que, dudo que.\n• أدوات الغاية والزمن المستقبلي: para que, antes de que, cuando (+ مستقبل).\nالقاعدة: أفعال -AR تأخذ نهايات (-e, -es, -e, -emos, -en) وأفعال -ER/-IR تأخذ (-a, -as, -a, -amos, -an).",
                    formula = "أفعال -AR → -e / -es / -e  |  أفعال -ER/-IR → -a / -as / -a",
                    quickExample = "«Espero que apruebes (aprobar) el bachillerato.» • «No creo que venga (venir).»",
                    funnyTip = "قاعدة التبديل العكسي: «في Subjuntivo، الـ A تصبح E والـ E تصبح A!»",
                    commonTrap = "نسيان استخدام Indicativo مع الجملة المثبتة «creo que + Indicativo» واستعمال Subjuntivo فقط بعد النفي «no creo que + Subjuntivo»!",
                    checkQuestion = "ما التصريف الصحيح للفعل (hablar) في جملة: «Es necesario que tú ___ español.»؟",
                    checkOptions = listOf("hables", "hablas", "hablaste", "hablarás"),
                    checkCorrectIndex = 0,
                    checkExplanation = "بعد «es necesario que» نستخدم Subjuntivo: الفعل hablar (-AR) مع tú يصبح hables."
                ),
                MathLessonStep(
                    id = "tls_l4", title = "الأمر (Imperativo)، الضمائر المتصلة، والكلام غير المباشر",
                    body = "• الأمر المثبت: توضع الضمائر في آخر الفعل (¡Dime!, ¡Hazlo!, ¡Estúdialo!).\n• الأمر المنفي: نستخدم Subjuntivo والضمائر قبل الفعل (¡No me digas!, ¡No lo hagas!).\n• الكلام غير المباشر (Estilo indirecto): إذا كان فعل القول في الحاضر (dice que) لا تتغير الأزمنة؛ أما إذا كان في الماضي (dijo que) فالحاضر → Imperfecto والمستقبل → Condicional والـ Indefinido → Pluscuamperfecto.",
                    formula = "dijo que: Presente → Imperfecto | Futuro → Condicional | ayer → el día anterior",
                    quickExample = "Dijo: «Mañana viajaré.» → Dijo que al día siguiente viajaría.",
                    funnyTip = "احفظ زوج التحويلات الزمنية: hoy → aquel día • mañana → al día siguiente • ayer → el día anterior!",
                    commonTrap = "عدم تغيير الضمائر الشخصية (yo → él/ella, mi → su) عند التحويل إلى الكلام غير المباشر.",
                    checkQuestion = "كيف نحول «Estudio ahora» بعد «Él dijo que...»؟",
                    checkOptions = listOf("estudiaba entonces", "estudiará ahora", "estudia ayer", "estudié entonces"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في الكلام المنقول بالماضي: الحاضر يتحول إلى Imperfecto و ahora تتحول إلى entonces."
                ),
                MathLessonStep(
                    id = "tls_l5", title = "قالب Redacción الذهبي للعلامة الكاملة في التعبير الكتابي",
                    body = "الهيكل الموصى به (12–15 سطراً) لمواضيع البكالوريا (التعليم، التكنولوجيا، البيئة، التسامح، السياحة، العادات):\n1) المقدمة (Introducción): En la actualidad, el tema de ... es muy importante en nuestra sociedad.\n2) العرض (Desarrollo): Por un lado, ... Además, ... Por otro lado, ... Sin embargo, ...\n3) الخاتمة (Conclusión): En conclusión, pienso que debemos ... para construir un futuro mejor.",
                    formula = "مقدمة (En la actualidad) + رأي أول (Por un lado) + تعارض (Sin embargo) + خاتمة (En conclusión)",
                    quickExample = "«A mi modo de ver, las nuevas tecnologías facilitan la educación, pero es necesario usarlas con responsabilidad.»",
                    funnyTip = "استعمال 4 روابط متماسكة + زمن صحيح + فكرة واضحة = قفزة فورية إلى 4/5 أو 5/5 في الوضعية!",
                    commonTrap = "الكتابة بجمل متقطعة بدون علامات ترقيم أو تكرار «y... y... y...» أو نسيان الـ ñ وفتحات التعجب/الاستفهام (¡ ¿).",
                    checkQuestion = "أي رابط يُستعمل لتقديم حجة مخالفة أو تعارض؟",
                    checkOptions = listOf("Sin embargo", "Además", "En conclusión", "Por ejemplo"),
                    checkCorrectIndex = 0,
                    checkExplanation = "Sin embargo = ومع ذلك / لكن (للتعارض والاستدراك)."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "tls_e1", unitId = uid, title = "اختيار Por / Para وإكمال Redacción",
                    difficulty = ExerciseDifficulty.EASY, tag = "قواعد • إسبانية",
                    streams = langOnly,
                    statement = "اختر: Estudio español (por / para) aprobar el bachillerato.",
                    formulaDisplay = "para + infinitivo (الهدف)",
                    subQuestions = listOf("أكمل الجملة مع التعليل."),
                    hints = listOf("الجملة تعبر عن الغاية والهدف."),
                    solutionSteps = listOf("Estudio español PARA aprobar el bachillerato (لأن para تعبر عن الهدف + مصدر)."),
                    finalAnswer = "para aprobar."
                ),
                MathExercise(
                    id = "tls_e2", unitId = uid, title = "التفريق بين Pretérito Indefinido و Imperfecto",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "أزمنة • باك",
                    streams = langOnly,
                    statement = "صرّف الفعلين بين قوسين: Ayer, cuando yo (caminar) por la calle, (encontrar) a mi profesor.",
                    formulaDisplay = "Imperfecto (فعل مستمر) + Indefinido (فعل قاطع)",
                    subQuestions = listOf("حدد الفعل المستمر والفعل القاطع.", "صرّف كل فعل مع الضمير yo."),
                    hints = listOf("«المشي» كان مستمراً، و«الالتقاء بالأستاذ» حدث فجأة."),
                    solutionSteps = listOf(
                        "المشي كان الحدث الخلفي المستمر ⇒ caminar → caminaba (Imperfecto).",
                        "اللقاء كان الحدث القاطع المحدد بـ ayer ⇒ encontrar → encontré (Indefinido)."
                    ),
                    finalAnswer = "caminaba / encontré."
                ),
                MathExercise(
                    id = "tls_e3", unitId = uid, title = "التحويل إلى الكلام غير المباشر (Estilo indirecto)",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "باك • تحويل",
                    streams = langOnly,
                    statement = "حوّل: La profesora dijo: «Mañana tendréis un examen difícil.»",
                    formulaDisplay = "Futuro → Condicional | mañana → al día siguiente",
                    subQuestions = listOf("طبّق تغييرات الزمن والضمائر والظروف الزمنية."),
                    hints = listOf("tendréis يخاطب التلاميذ (vosotros)؛ عند النقل يصبح ellos/nosotros حسب السياق."),
                    solutionSteps = listOf(
                        "تغيير الظرف: mañana → al día siguiente.",
                        "تحويل المستقبل البسيط (tendréis) إلى Condicional (tendrían / tendríamos).",
                        "الناتج: La profesora dijo que al día siguiente tendríamos un examen difícil."
                    ),
                    finalAnswer = "...que al día siguiente tendríamos un examen difícil."
                ),
                MathExercise(
                    id = "tls_e4", unitId = uid, title = "توظيف Subjuntivo والأمر المنفي",
                    difficulty = ExerciseDifficulty.HARD, tag = "Subjuntivo • باك",
                    streams = langOnly,
                    statement = "صرّف الأفعال: 1) Ojalá (tener, tú) suerte. 2) ¡No (salir, tú) tarde!",
                    formulaDisplay = "Ojalá + Subjuntivo | No + Subjuntivo (أمر منفي)",
                    subQuestions = listOf("اكتب التصريف الصحيح للجملتين."),
                    hints = listOf("تذكر أن tener و salir من أفعال -go في حاضر yo: tengo / salgo."),
                    solutionSteps = listOf(
                        "tener → tengo → Subjuntivo: tengas.",
                        "salir → salgo → الأمر المنفي: ¡No salgas!"
                    ),
                    finalAnswer = "tengas / salgas."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "tls_q1", unitId = uid, question = "أي أداة تستخدم للتعبير عن الهدف مع الفعل في المصدر؟", options = listOf("Para", "Por", "Sin", "Pero"), correctIndex = 0, explanation = "para + infinitivo = من أجل / لكي."),
                MathQuizQuestion(id = "tls_q2", unitId = uid, question = "ما الفعل الصحيح في: «La fiesta ___ en mi casa.»؟", options = listOf("es", "está", "son", "están"), correctIndex = 0, explanation = "لإقامة حدث أو حفلة نستخدم SER (es)، خلافاً للموقع الجغرافي الدائم لشيء مادي (está)."),
                MathQuizQuestion(id = "tls_q3", unitId = uid, question = "أي فعل يأخذ Presente de Subjuntivo بعده؟", options = listOf("No creo que", "Creo que", "Es verdad que", "Sé que"), correctIndex = 0, explanation = "أفعال الرأي واليقين المنفية (no creo que) تطلب Subjuntivo."),
                MathQuizQuestion(id = "tls_q4", unitId = uid, question = "تحويل «ayer» في الكلام غير المباشر بالماضي هو:", options = listOf("el día anterior", "al día siguiente", "aquel día", "en ese momento"), correctIndex = 0, explanation = "ayer → el día anterior ، و mañana → al día siguiente."),
                MathQuizQuestion(id = "tls_q5", unitId = uid, question = "ما معنى الرابط «Sin embargo»؟", options = listOf("ومع ذلك / لكن", "بالإضافة إلى ذلك", "أخيراً", "لأن"), correctIndex = 0, explanation = "Sin embargo أداة تعارض تعني لكن أو رغم ذلك."),
                MathQuizQuestion(id = "tls_q6", unitId = uid, question = "الأمر المنفي الصحيح للفعل (hacer) مع tú هو:", options = listOf("No hagas", "No haces", "No haz", "No hiciste"), correctIndex = 0, explanation = "الأمر المنفي يطابق دائماً Presente de Subjuntivo: hacer → hago → hagas."),
                MathQuizQuestion(id = "tls_q7", unitId = uid, question = "تُستعمل «por» في جملة:", options = listOf("Gracias ___ tu ayuda.", "Este libro es ___ ti.", "Salgo ___ Madrid.", "Estudio ___ ser médico."), correctIndex = 0, explanation = "للشكر والسبب نستخدم دائماً por: Gracias por tu ayuda.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "tls_f1", unitId = uid, category = "Español", title = "SER vs ESTAR", formula = "SER (هوية/مهنة/وقت/حدث) | ESTAR (مكان/حالة/gerundio)", memoryTrick = "PLACE لـ ESTAR و DOCTOR لـ SER!"),
                MathFormulaCard(id = "tls_f2", unitId = uid, category = "قواعد", title = "Por vs Para", formula = "Por = سبب/مدة/وسيلة/شكر | Para = هدف/مستفيد/رأي/أجل", memoryTrick = "Para = سهم نحو المستقبل والهدف!"),
                MathFormulaCard(id = "tls_f3", unitId = uid, category = "أزمنة", title = "Indefinido vs Imperfecto", formula = "Imperfecto (عادة/وصف/خلفية) | Indefinido (حدث منتهٍ/قاطع)", memoryTrick = "مientras + Imperfecto + Indefinido!"),
                MathFormulaCard(id = "tls_f4", unitId = uid, category = "Subjuntivo", title = "القاعدة العكسية للـ Subjuntivo", formula = "AR → -e, -es, -e | ER/IR → -a, -as, -a", memoryTrick = "ابدأ دائماً من تصريف yo في الحاضر ثم احذف -o!"),
                MathFormulaCard(id = "tls_f5", unitId = uid, category = "تعبير", title = "روابط Redacción الأساسية", formula = "En primer lugar • Además • Sin embargo • En conclusión", memoryTrick = "استعمل 4 روابط على الأقل لترفع علامة الأسلوب!")
            )
        )
    }

    private fun germanUnit(): MathUnit {
        val uid = "tl_german"
        return MathUnit(
            id = uid, order = 2,
            title = "Deutsch (الألمانية): حالات الإعراب + Perfekt + الفقرة الجاهزة",
            shortTitle = "Deutsch",
            subtitle = "Nominativ/Akk/Dativ • Perfekt • Nebensatz • Passiv • Aufsatz",
            accentHex = 0xFF9D174D, accentDarkHex = 0xFF831843,
            symbolBadge = "DE", estimatedMinutes = 75, streams = langOnly,
            subject = BacSubject.THIRD_LANG,
            funIntro = "Hallo! قواعد الألمانية منطقية كالرياضيات: احفظ قاعدة Verb على الموقع الثاني (Position 2) ونهاية الجملة بعد weil، واضبط الجدول الذهبي للإعراب!",
            lessons = listOf(
                MathLessonStep(
                    id = "tld_l1", title = "موقع الفعل في الجملة (Hauptsatz vs weil / dass / obwohl)",
                    body = "• الجملة العادية (Hauptsatz): الفعل المصرّف دائماً في الموقع الثاني (Position 2).\n• إذا بدأنا بظرف زمان أو مكان، يأتي الفعل فوراً في [2] والفاعل في [3] (Inversion).\n• الجملة الفرعية بعد (weil / dass / wenn / obwohl): الفعل المصرّف ينتقل إلى آخر الجملة!\n• قاعدة Tekamolo لترتيب الظروف: Temporal (متى) → Kausal (لماذا) → Modal (كيف) → Lokal (أين).",
                    formula = "Hauptsatz: الفعل [2] | Nebensatz (weil/dass/obwohl): الفعل [الأخير]",
                    quickExample = "«Heute lerne ich Deutsch, weil es wichtig ist.»",
                    funnyTip = "القاعدة الشهيرة: «weil و dass و obwohl تركل الفعل إلى آخر السطر!»",
                    commonTrap = "وضع الفعل في الموقع الثاني مباشرة بعد weil أو نسيان الفاصلة (,) قبل أداة الربط!",
                    checkQuestion = "أين يقع الفعل المصرّف في جملة تبدأ بـ 'weil'؟",
                    checkOptions = listOf("في نهاية الجملة", "في الموقع الأول", "في الموقع الثاني", "يُحذف تماماً"),
                    checkCorrectIndex = 0,
                    checkExplanation = "أدوات الربط (weil, dass, wenn, obwohl) ترسل الفعل المصرف إلى آخر الجملة."
                ),
                MathLessonStep(
                    id = "tld_l2", title = "حالات الإعراب الأربعة: Nominativ، Akkusativ، Dativ، Genitiv",
                    body = "• Nominativ (الفاعل): der / die / das / die.\n• Akkusativ (المفعول المباشر أو بعد für, ohne, durch, gegen, um): المذكر فقط يتغير (der→den ، ein→einen).\n• Dativ (المفعول غير المباشر أو بعد mit, nach, aus, zu, bei, von, seit): der→dem ، die→der ، das→dem ، الجمع→den (+n في نهاية الاسم).\n• حروف الجر المتغيرة (in, an, auf, unter, über): حركة (Wohin?) = Akkusativ | سكون (Wo?) = Dativ.",
                    formula = "der → den (Akk) → dem (Dat) → des (Gen) | الجمع في Dativ: den ...-n",
                    quickExample = "«Ich gebe dem (Dat) Freund den (Akk) Stift.»",
                    funnyTip = "احفظ نهاية المذكر عبر أغنية الحروف: r – n – m – s (der, den, dem, des)!",
                    commonTrap = "نسيان إضافة (-n) لاسم الجمع في حالة Dativ (مثلاً: mit den Kindern وليس Kinder)!",
                    checkQuestion = "أي حالة إعرابية تأتي بعد حرف الجر «mit» دائماً؟",
                    checkOptions = listOf("Dativ", "Akkusativ", "Nominativ", "Genitiv"),
                    checkCorrectIndex = 0,
                    checkExplanation = "حروف (mit, nach, aus, zu, bei, von, seit) تحكم دائماً حالة Dativ."
                ),
                MathLessonStep(
                    id = "tld_l3", title = "الماضي المركب (Perfekt) والماضي البسيط (Präteritum)",
                    body = "• تكوين Perfekt: haben أو sein (في الموقع 2) + Partizip II (في نهاية الجملة).\n• نختار «sein» مع أفعال الحركة وتغير المكان (gehen, fahren, kommen, fliegen) وأفعال تغير الحالة (aufstehen, einschlafen, sterben) بالإضافة إلى sein, bleiben, werden.\n• باقي الأفعال المتعدية تأخذ «haben» (machen→gemacht, lernen→gelernt, schreiben→geschrieben).\n• Präteritum يُستخدم خاصةً مع الأفعال المساعدة (war, hatte) وأفعال المودال (konnte, musste, wollte).",
                    formula = "Perfekt = haben / sein [2] + ... + Partizip II [الأخير]",
                    quickExample = "«Ich bin nach Algier gefahren.» • «Wir haben die Übung gemacht.»",
                    funnyTip = "القوس الزمني في الألمانية: «المساعد يمسك بداية الجملة، و Partizip II يغلق الباب في الآخر!»",
                    commonTrap = "استعمال haben مع أفعال الحركة مثل gehen أو kommen — الصحيح: bin gegangen / bin gekommen!",
                    checkQuestion = "أي فعل مساعد يأخذه الفعل «fahren» في زمن Perfekt؟",
                    checkOptions = listOf("sein (bin gefahren)", "haben (habe gefahren)", "werden (werde gefahren)", "dürfen"),
                    checkCorrectIndex = 0,
                    checkExplanation = "fahren فعل حركة وتغير مكان، لذلك يُصاغ في Perfekt مع الفعل المساعد sein."
                ),
                MathLessonStep(
                    id = "tld_l4", title = "المبني للمجهول (Passiv) وأفعال المودال (Modalverben)",
                    body = "• أفعال المودال (können, müssen, sollen, dürfen, wollen, mögen): تأتي مصرفّة في الموقع 2 وتُرسل الفعل الأساسي إلى آخر الجملة بصيغة المصدر (Infinitiv).\n• المبني للمجهول (Vorgangspassiv): يتم بـ werden + Partizip II.\n  - حاضر: Das Buch wird gelesen.\n  - ماضي (Präteritum): Das Buch wurde gelesen.\n• الفاعل الحقيقي في Passiv يُسبق بـ «von + Dativ» للأشخاص أو «durch + Akkusativ» للوسيلة.",
                    formula = "Passiv = werden (wird / wurde) + ... + Partizip II",
                    quickExample = "«Die Schüler lösen die Aufgabe.» → «Die Aufgabe wird von den Schülern gelöst.»",
                    funnyTip = "مفتاح Passiv كلمة واحدة: «werden = يُـ / تـُ» في كل الأزمنة!",
                    commonTrap = "تحويل الفاعل الأصلي مباشرة دون نقله إلى حالة Dativ بعد «von»!",
                    checkQuestion = "ما هي صيغة Passiv في الحاضر لجملة «Die Aufgabe ___ gelöst.»؟",
                    checkOptions = listOf("wird", "wurde", "hat", "ist gewesen"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في Passiv الحاضر المفرد نستعمل يتمّ: wird + Partizip II."
                ),
                MathLessonStep(
                    id = "tld_l5", title = "قالب التعبير الكتابي (Aufsatz) لأهم مواضيع البكالوريا",
                    body = "مواضيع الباك المتكررة: البيئة (Umwelt)، التكنولوجيا (Internet/Handy)، التعليم والعمل (Bildung/Beruf)، الثقافة والتبادل (Kultur/Reisen).\n• المقدمة: Heute ist das Thema ... sehr wichtig. Viele Menschen sprechen darüber.\n• العرض: Einerseits hat es viele Vorteile, zum Beispiel ... Andererseits gibt es auch Nachteile, weil ...\n• الخاتمة: Meiner Meinung nach müssen wir ... , damit unsere Zukunft besser wird.",
                    formula = "Einerseits (من جهة) + Andererseits (من جهة أخرى) + Meiner Meinung nach (برأيي)",
                    quickExample = "«Meiner Meinung nach ist das Internet sehr nützlich, aber man muss es richtig nutzen.»",
                    funnyTip = "تذكّر كتابة أول حرف من كل اسم (Nomen) بالحرف الكبير Grossbuchstabe — عليها نقاط مجانية!",
                    commonTrap = "كتابة الأسماء بحروف صغيرة أو نسيان وضع الفعل في نهاية الجملة بعد weil / dass / damit!",
                    checkQuestion = "ماذا يجب أن نفعله دائماً بأول حرف من الأسماء (Nomen) في الألمانية؟",
                    checkOptions = listOf("كتابته كبيراً (Groß)", "كتابته صغيراً دائماً", "حذف الـ Artikel", "تلوينه"),
                    checkCorrectIndex = 0,
                    checkExplanation = "في الألمانية كل اسم (مثل Schule, Buch, Leben) يبدأ وجوباً بحرف كبير."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "tld_e1", unitId = uid, title = "ترتيب جملة مع weil",
                    difficulty = ExerciseDifficulty.EASY, tag = "Deutsch • باك",
                    streams = langOnly,
                    statement = "رتّب: Er bleibt zu Hause, weil (ist / er / krank).",
                    formulaDisplay = "weil + Subjekt + ... + Verb",
                    subQuestions = listOf("أعد ترتيب الجملة بشكل صحيح."),
                    hints = listOf("ضع 'ist' في الآخر."),
                    solutionSteps = listOf("Er bleibt zu Hause, weil er krank ist."),
                    finalAnswer = "weil er krank ist."
                ),
                MathExercise(
                    id = "tld_e2", unitId = uid, title = "تحويل جملة من الحاضر إلى Perfekt",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "Perfekt • باك",
                    streams = langOnly,
                    statement = "حوّل إلى Perfekt: Ich (gehen) gestern ins Kino und (sehen) einen Film.",
                    formulaDisplay = "gehen → bin gegangen | sehen → habe gesehen",
                    subQuestions = listOf("اختر المساعد الصحيح وصِغ Partizip II."),
                    hints = listOf("gehen حركة (sein)، و sehen متعدٍ (haben)."),
                    solutionSteps = listOf(
                        "Ich bin gestern ins Kino gegangen.",
                        "und (ich) habe einen Film gesehen."
                    ),
                    finalAnswer = "bin gegangen / habe gesehen."
                ),
                MathExercise(
                    id = "tld_e3", unitId = uid, title = "تطبيق Akkusativ و Dativ في نفس الجملة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "إعراب • باك",
                    streams = langOnly,
                    statement = "أكمل بأدوات التعريف الصحيحة: Der Lehrer erklärt (___) Schüler (der) (___) Grammatik (die).",
                    formulaDisplay = "Dativ (der → dem) | Akkusativ (die → die)",
                    subQuestions = listOf("حدد من هو المفعول غير المباشر ومن هو المباشر."),
                    hints = listOf("يشرح لِمَن؟ للتلميذ (Dativ). يشرح ماذا؟ القواعد (Akkusativ)."),
                    solutionSteps = listOf(
                        "dem Schüler (Dativ مذكر).",
                        "die Grammatik (Akkusativ مؤنث)."
                    ),
                    finalAnswer = "dem Schüler / die Grammatik."
                ),
                MathExercise(
                    id = "tld_e4", unitId = uid, title = "تحويل جملة إلى المبني للمجهول (Passiv)",
                    difficulty = ExerciseDifficulty.HARD, tag = "Passiv • باك",
                    streams = langOnly,
                    statement = "حوّل إلى Passiv (Präsens): Die Jugendlichen schützen die Natur.",
                    formulaDisplay = "Objekt (Nom) + wird/werden + von + Dativ + Partizip II",
                    subQuestions = listOf("طبّق خطوات Passiv الكاملة."),
                    hints = listOf("die Natur مفرد ⇒ wird. الفاعل جمع في Dativ ⇒ von den Jugendlichen."),
                    solutionSteps = listOf("Die Natur wird von den Jugendlichen geschützt."),
                    finalAnswer = "Die Natur wird von den Jugendlichen geschützt."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "tld_q1", unitId = uid, question = "في حالة Akkusativ، تتحول أداة المذكر 'der' إلى:", options = listOf("den", "dem", "des", "die"), correctIndex = 0, explanation = "المذكر وحده يتغير في Akkusativ: der→den ، ein→einen."),
                MathQuizQuestion(id = "tld_q2", unitId = uid, question = "ما الأداة الصحيحة للاسم المذكر 'Lehrer' بعد حرف الجر 'zu'؟", options = listOf("dem (zum)", "den", "des", "der"), correctIndex = 0, explanation = "zu يحكم دائماً Dativ: der→dem (zu + dem = zum)."),
                MathQuizQuestion(id = "tld_q3", unitId = uid, question = "أي من هذه الأفعال يأخذ المساعد 'sein' في زمن Perfekt؟", options = listOf("aufstehen", "kaufen", "lesen", "spielen"), correctIndex = 0, explanation = "aufstehen يدل على تغير حالة/حركة فيأخذ sein: ist aufgestanden."),
                MathQuizQuestion(id = "tld_q4", unitId = uid, question = "في جملة «Ich gehe in ___ Schule (die)» (حركة نحو المدرسة)، نضع:", options = listOf("die (Akkusativ)", "der (Dativ)", "dem", "des"), correctIndex = 0, explanation = "السؤال Wohin? (إلى أين) يعني حركة ⇒ Akkusativ (die)."),
                MathQuizQuestion(id = "tld_q5", unitId = uid, question = "أي أداة ربط لا تغيّر موقع الفعل (يظل الفعل في الموقع 2)؟", options = listOf("denn", "weil", "dass", "obwohl"), correctIndex = 0, explanation = "أدوات (und, aber, oder, denn, sondern) في الموقع 0 ولا ترسل الفعل للآخر."),
                MathQuizQuestion(id = "tld_q6", unitId = uid, question = "ما هو Partizip II للفعل «schreiben»؟", options = listOf("geschrieben", "geschreibt", "schreibte", "geschreiben"), correctIndex = 0, explanation = "schreiben فعل قوي (starkes Verb): schreiben → schrieb → geschrieben."),
                MathQuizQuestion(id = "tld_q7", unitId = uid, question = "في المبني للمجهول (Passiv)، تُترجم «بواسطة المعلم» إلى:", options = listOf("vom Lehrer", "für den Lehrer", "mit dem Lehrer", "nach Lehrer"), correctIndex = 0, explanation = "الفاعل العاقل في Passiv يُسبق بـ von + Dativ: von dem = vom.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "tld_f1", unitId = uid, category = "Deutsch", title = "تحويل المذكر der", formula = "Nom: der | Akk: den | Dat: dem | Gen: des", memoryTrick = "احفظ: r - n - m - s!"),
                MathFormulaCard(id = "tld_f2", unitId = uid, category = "حروف الجر", title = "ADUSO مقابل Nebensatz", formula = "ADUSO (aber, denn, und, sondern, oder) = موقع 0 | weil/dass/obwohl = الفعل آخر", memoryTrick = "denn مريحة (الفعل في 2)، أما weil فتركل الفعل!"),
                MathFormulaCard(id = "tld_f3", unitId = uid, category = "حروف الجر", title = "حروف Dativ الثابتة", formula = "aus • bei • mit • nach • seit • von • zu", memoryTrick = "احفظها كأغنية واحدة — كلها Dativ بلا استثناء!"),
                MathFormulaCard(id = "tld_f4", unitId = uid, category = "أزمنة", title = "معادلة Perfekt و Passiv", formula = "Perfekt: haben/sein + P.II | Passiv: werden + P.II", memoryTrick = "P.II دائماً يقفل نهاية الجملة!"),
                MathFormulaCard(id = "tld_f5", unitId = uid, category = "تعبير", title = "روابط Aufsatz الأساسية", formula = "Einerseits • Andererseits • Trotzdem • Meiner Meinung nach", memoryTrick = "لا تنس الحرف الكبير لأول كل اسم!")
            )
        )
    }

    private fun italianUnit(): MathUnit {
        val uid = "tl_italian"
        return MathUnit(
            id = uid, order = 3,
            title = "Italiano (الإيطالية): Passato prossimo + حروف الجر + التعبير",
            shortTitle = "Italiano",
            subtitle = "Essere/Avere • Imperfetto • Pronomi • Preposizioni • Composizione",
            accentHex = 0xFFDB2777, accentDarkHex = 0xFF9D174D,
            symbolBadge = "IT", estimatedMinutes = 70, streams = langOnly,
            subject = BacSubject.THIRD_LANG,
            funIntro = "Ciao campione! الإيطالية من أمتع اللغات وأسهلها لحصد 19/20 — اضبط Essere/Avere، حروف الجر المدمجة، والضمائر المباشرة!",
            lessons = listOf(
                MathLessonStep(
                    id = "tli_l1", title = "Passato prossimo: Essere أم Avere؟ والمطابقة",
                    body = "• مع أفعال الحركة والتغير والحالة والأفعال الانعكاسية (andare, venire, partire, arrivare, nascere, essere, diventare, svegliarsi) نستعمل ESSERE مع مطابقة اسم المفعول (-o/-a/-i/-e).\n• مع أغلب الأفعال المتعدية (mangiare, leggere, studiare, fare, scrivere) نستعمل AVERE بلا مطابقة مع الفاعل.\n• أفعال شاذة مشهورة: fare→fatto ، leggere→letto ، scrivere→scritto ، vedere→visto ، prendere→preso.",
                    formula = "andare/venire → essere (+مطابقة) | mangiare/studiare → avere",
                    quickExample = "«Maria è andata a scuola.» vs «Maria ha studiato la lezione.»",
                    funnyTip = "تذكّر: «مع essere كلنا نطابق النوع والعدد، ومع avere الفاعل لا يتغير!»",
                    commonTrap = "نسيان تغيير نهاية -o إلى -a أو -i أو -e مع الفعل المساعد essere ومع الأفعال الانعكاسية!",
                    checkQuestion = "ما هي الصيغة الصحيحة لـ 'Sara went' بالإيطالية؟",
                    checkOptions = listOf("Sara è andata", "Sara ha andato", "Sara è andato", "Sara ha andata"),
                    checkCorrectIndex = 0,
                    checkExplanation = "andare فعل حركة يأخذ essere مع مطابقة المؤنث (andata)."
                ),
                MathLessonStep(
                    id = "tli_l2", title = "Imperfetto مقابل Passato prossimo",
                    body = "• Imperfetto (-avo, -evo, -ivo): وصف في الماضي، عادة متكررة (sempre, di solito, ogni giorno)، أو حدث مستمر (mentre).\n• Passato prossimo: حدث منتهٍ، مفاجئ، أو محدد بوقت (ieri, una volta, l'anno scorso).\n• فعل شاذ مهم في Imperfetto: essere → ero, eri, era, eravamo, eravate, erano.",
                    formula = "mentre + Imperfetto (خلفية) + Passato prossimo (حدث قاطع)",
                    quickExample = "«Mentre dormivo (Imperfetto), è arrivato (Passato prossimo) mio fratello.»",
                    funnyTip = "كلما رأيت «mentre» فاعرف أن Imperfetto هو الجار المباشر لها!",
                    commonTrap = "استعمال Passato prossimo لوصف العمر أو الطقس في الماضي (الصح: Avevo 15 anni / Faceva freddo).",
                    checkQuestion = "أي صيغة صحيحة في جملة: «Quando ___ piccolo, giocavo a calcio.»؟",
                    checkOptions = listOf("ero (Imperfetto)", "sono stato", "sarò", "sarei"),
                    checkCorrectIndex = 0,
                    checkExplanation = "وصف المرحلة العمرية والطفولة في الماضي يتطلب دائماً Imperfetto."
                ),
                MathLessonStep(
                    id = "tli_l3", title = "حروف الجر البسيطة والمدمجة (Preposizioni articolate)",
                    body = "• مع المدن دائماً «a»: vado a Roma, abito a Algeri.\n• مع البلدان والقارات دائماً «in»: vado in Italia, vivo in Algeria.\n• الدمج الشائع: a+il=al ، a+la=alla ، di+il=del ، in+il=nel ، su+il=sul ، da+il=dal.\n• «da» = منذ أو من عند (للأشخاص: vado dal medico). «per» = من أجل أو نحو.",
                    formula = "a + مدينة  |  in + بلد/قارة  |  da + شخص (عند)",
                    quickExample = "«Vado in Italia, precisamente a Milano, per studiare.»",
                    funnyTip = "القاعدة الثابتة: «الدولة الكبيرة تأخذ in، والمدينة الصغيرة تأخذ a!»",
                    commonTrap = "قول «vado a Algeria» أو «vado in Roma» — اعكسها فوراً!",
                    checkQuestion = "أي حرف جر نستعمله في جملة: «Domani parto ___ Francia.»؟",
                    checkOptions = listOf("in (per)", "a", "su", "di"),
                    checkCorrectIndex = 0,
                    checkExplanation = "مع أسماء البلدان نستخدم حرف الجر «in» (ومع الفعل partire يمكن أيضاً «per» للوجهة)."
                ),
                MathLessonStep(
                    id = "tli_l4", title = "الضمائر المباشرة والمدمجة والمستقبل (Futuro semplice)",
                    body = "• الضمائر المباشرة (lo, la, li, le) توضع قبل الفعل المصرف: «Leggi il libro? Sì, lo leggo.»\n• مع Passato prossimo + ضمائر المباشر (lo, la, li, le)، يجب مطابقة اسم المفعول: «Hai comprato la casa? Sì, l'ho comprata.»\n• المستقبل البسيط (Futuro): نهايات واحدة لجميع المجموعات (-rò, -rai, -rà, -remo, -rete, -ranno) وتتحول -are إلى -er- (parlerò).",
                    formula = "lo/la/li/le + avere + P.P. (مطابق!) | Futuro: -rò, -rai, -rà...",
                    quickExample = "«Hai visto le ragazze? Sì, le ho viste!»",
                    funnyTip = "انطق المستقبل بحماس — كل ضمير «io» ينتهي بـ «ò» مشدودة!",
                    commonTrap = "نسيان مطابقة اسم المفعول عندما يسبق الضمير (lo/la/li/le) الفعل المساعد avere!",
                    checkQuestion = "ما الإجابة الصحيحة على: «Hai letto i libri? Sì, ___ ho letti.»؟",
                    checkOptions = listOf("li", "lo", "la", "le"),
                    checkCorrectIndex = 0,
                    checkExplanation = "«i libri» جمع مذكر فيقابله الضمير المباشر «li» مع مطابقة اسم المفعول (letti)."
                ),
                MathLessonStep(
                    id = "tli_l5", title = "قالب التعبير الكتابي (Composizione) للإيطالية في البكالوريا",
                    body = "الهيكل المثالي (10–14 سطراً):\n• المقدمة: Oggi, il tema di ... è molto importante nella nostra vita.\n• العرض: Prima di tutto, ... Inoltre, ... D'altra parte, ... Però, ...\n• الخاتمة: In conclusione, secondo me dobbiamo ... per avere un futuro migliore.",
                    formula = "Prima di tutto • Inoltre • D'altra parte • In conclusione",
                    quickExample = "«Secondo me, lo studio delle lingue straniere apre molte porte nel mondo.»",
                    funnyTip = "نوّع الروابط وتجنّب ترجمة «في رأيي» حرفياً؛ استعمل «Secondo me» أو «A mio parere»!",
                    commonTrap = "الخلط بين «però» (لكن) و «perciò» (لذلك) أو إهمال علامات النبرة على è / più / però!",
                    checkQuestion = "أي تعبير يعني «من ناحية أخرى»؟",
                    checkOptions = listOf("D'altra parte", "Prima di tutto", "Per esempio", "In conclusione"),
                    checkCorrectIndex = 0,
                    checkExplanation = "D'altra parte = من جهة أخرى / من ناحية أخرى."
                )
            ),
            exercises = listOf(
                MathExercise(
                    id = "tli_e1", unitId = uid, title = "اختيار Essere أو Avere مع المطابقة",
                    difficulty = ExerciseDifficulty.EASY, tag = "Italiano • باك",
                    streams = langOnly,
                    statement = "أكمل: I ragazzi (essere/avere) (arrivare) presto.",
                    formulaDisplay = "arrivare → essere + جمع مذكر (-i)",
                    subQuestions = listOf("صرف الجملة في passato prossimo."),
                    hints = listOf("I ragazzi جمع مذكر ← arrivati."),
                    solutionSteps = listOf("I ragazzi sono arrivati presto."),
                    finalAnswer = "sono arrivati."
                ),
                MathExercise(
                    id = "tli_e2", unitId = uid, title = "حروف الجر المدمجة مع المدن والبلدان",
                    difficulty = ExerciseDifficulty.EASY, tag = "Preposizioni • باك",
                    streams = langOnly,
                    statement = "أكمل: Vivo ___ Algeria, ___ Costantina, e ogni mattina vado ___ scuola.",
                    formulaDisplay = "in + بلد | a + مدينة | a scuola",
                    subQuestions = listOf("ضع حرف الجر الصحيح في كل فراغ."),
                    hints = listOf("Algeria بلد، Costantina مدينة، scuola تعبير ثابت مع a."),
                    solutionSteps = listOf("Vivo IN Algeria, A Costantina, e vado A scuola."),
                    finalAnswer = "in / a / a."
                ),
                MathExercise(
                    id = "tli_e3", unitId = uid, title = "استبدال المفعول بضمير مباشر مع المطابقة",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "Pronomi • باك",
                    streams = langOnly,
                    statement = "أجب مستعملاً ضميراً مناسباً: Hai mangiato le mele?",
                    formulaDisplay = "le mele → le + ho mangiate",
                    subQuestions = listOf("أعد صياغة الإجابة مع مطابقة اسم المفعول."),
                    hints = listOf("le mele جمع مؤنث ⇒ ضمير le ونهاية اسم المفعول -e."),
                    solutionSteps = listOf("Sì, le ho mangiate."),
                    finalAnswer = "Sì, le ho mangiate."
                ),
                MathExercise(
                    id = "tli_e4", unitId = uid, title = "المقارنة بين Imperfetto و Passato prossimo",
                    difficulty = ExerciseDifficulty.MEDIUM, tag = "أزمنة • باك",
                    streams = langOnly,
                    statement = "صرّف الفعلين: Mentre io (leggere), il telefono (suonare).",
                    formulaDisplay = "mentre + Imperfetto + Passato prossimo",
                    subQuestions = listOf("حدد الفعل المستمر والحدث المفاجئ."),
                    hints = listOf("القراءة مستمرة (leggevo) والرنين مفاجئ (ha suonato)."),
                    solutionSteps = listOf("Mentre io leggevo, il telefono ha suonato."),
                    finalAnswer = "leggevo / ha suonato."
                )
            ),
            quizzes = listOf(
                MathQuizQuestion(id = "tli_q1", unitId = uid, question = "ما الفعل المساعد الصحيح للفعل 'studiare' في الماضي المركب؟", options = listOf("Avere (ho studiato)", "Essere (sono studiato)", "Fare", "Potere"), correctIndex = 0, explanation = "studiare فعل متعدٍ يأخذ دائماً المساعد avere."),
                MathQuizQuestion(id = "tli_q2", unitId = uid, question = "اسم المفعول (Participio passato) للفعل الشاذ «scrivere» هو:", options = listOf("scritto", "scrivuto", "scrivato", "scrivito"), correctIndex = 0, explanation = "scrivere فعل شاذ واسم مفعوله scritto."),
                MathQuizQuestion(id = "tli_q3", unitId = uid, question = "دمج حرف الجر «a» مع أداة التعريف «la» يعطي:", options = listOf("alla", "dalla", "nella", "sulla"), correctIndex = 0, explanation = "a + la = alla."),
                MathQuizQuestion(id = "tli_q4", unitId = uid, question = "أي جملة تستعمل حرف الجر الصحيح مع اسم المدينة؟", options = listOf("Abito a Venezia.", "Abito in Venezia.", "Abito su Venezia.", "Abito da Venezia."), correctIndex = 0, explanation = "مع المدن نستعمل دائماً حرف الجر «a»."),
                MathQuizQuestion(id = "tli_q5", unitId = uid, question = "ما صيغة المستقبل (Futuro semplice) للفعل «parlare» مع io؟", options = listOf("parlerò", "parlarò", "parlavo", "parlai"), correctIndex = 0, explanation = "في المستقبل البسيط تتحول -are إلى -er- ثم نضيف نهايات المستقبل (-ò)."),
                MathQuizQuestion(id = "tli_q6", unitId = uid, question = "الضمير المباشر المناسب لاستبدال «la macchina» هو:", options = listOf("la", "lo", "li", "le"), correctIndex = 0, explanation = "la macchina مفرد مؤنث ⇒ الضمير المباشر هو «la»."),
                MathQuizQuestion(id = "tli_q7", unitId = uid, question = "ماذا يعني الرابط «Perciò»؟", options = listOf("لذلك / بناءً على ذلك", "لكن", "أولاً", "رغم أن"), correctIndex = 0, explanation = "Perciò تعبر عن النتيجة وتعني لذلك.")
            ),
            formulas = listOf(
                MathFormulaCard(id = "tli_f1", unitId = uid, category = "Italiano", title = "Passato prossimo", formula = "حركة/حالة = essere (+مطابقة) | متعدّي = avere", memoryTrick = "مع essere طابِق دائماً: -o / -a / -i / -e!"),
                MathFormulaCard(id = "tli_f2", unitId = uid, category = "حروف الجر", title = "a / in / da", formula = "a + مدينة | in + دولة | da + شخص/منذ", memoryTrick = "Vado IN Italia, A Roma, DAL medico!"),
                MathFormulaCard(id = "tli_f3", unitId = uid, category = "ضمائر", title = "الضمائر المباشرة مع الماضي", formula = "lo/la/li/le + avere + P.P. مطابق", memoryTrick = "l'ho vista • li ho letti • le ho comprate!"),
                MathFormulaCard(id = "tli_f4", unitId = uid, category = "أزمنة", title = "أشهر اسم مفعول شاذ", formula = "fare→fatto | dire→detto | leggere→letto | vedere→visto", memoryTrick = "هذه الأربعة تتكرر في كل بكالوريا!"),
                MathFormulaCard(id = "tli_f5", unitId = uid, category = "تعبير", title = "روابط Composizione", formula = "Prima di tutto • Inoltre • D'altra parte • In conclusione", memoryTrick = "لا تنس النبرة في: è، più، però، così!")
            )
        )
    }
}
