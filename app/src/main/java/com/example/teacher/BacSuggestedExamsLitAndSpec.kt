package com.example.teacher

/**
 * 10 Complete `/20` Suggested Algerian Baccalaureate Exam Papers (Literary, Common Core & Languages):
 *  - 2 Full Arabic Literature Exams (`full_ar_1`, `full_ar_2`) — ALL streams (210 min)
 *  - 2 Full Philosophy Exams (`full_ph_1`, `full_ph_2`) — ALL streams (240 min)
 *  - 2 Full Islamic Sciences Exams (`full_is_1`, `full_is_2`) — ALL streams (150 min)
 *  - 1 Full French Exam (`full_fr_1`) — ALL streams (150 min)
 *  - 1 Full English Exam (`full_en_1`) — ALL streams (150 min)
 *  - 2 Full Third Language Exams (`full_tl_1` Spanish, `full_tl_2` German/Italian) — LANG (180 min)
 */
object BacSuggestedExamsLitAndSpec {

    val exams: List<BacFullSuggestedExam> = listOf(
        arabicExam1(),
        arabicExam2(),
        philosophyExam1(),
        philosophyExam2(),
        islamicExam1(),
        islamicExam2(),
        frenchExam1(),
        englishExam1(),
        thirdLangExam1(),
        thirdLangExam2()
    )

    // ────────────────────────── ARABIC LITERATURE (2 exams × 20 pts) ──────────────────────────

    private fun arabicExam1() = BacFullSuggestedExam(
        id = "full_ar_1",
        editionBadge = "الموضوع المقترح 01 • لغة عربية • عقبة بن نافع",
        title = "شعر المهجر والإنسانية + الإعراب والصور البيانية + وضعية إدماجية",
        stream = BacStream.PHILO,
        durationMinutes = 210,
        coefficient = 6,
        accentHex = 0xFF0F766E,
        subject = BacSubject.ARABIC,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "في البناء الفكري: اشرح بأسلوبك الخاص ولا تنسَ التمثيل من النص (كل إجابة بلا شاهد تفقد نصف النقطة!).",
            "ميّز بين «إعراب المفردات» و«إعراب الجمل»: إذا أمكن تأويل الجملة بمفرد فيُعرف محلها فوراً.",
            "الصورة البيانية: اذكر نوعها + شرحها + سرّ بلاغتها (التجسيد/التشخيص/الإيجاز).",
            "خصائص المدرسة المهجرية (الرابطة القلمية): النزعة الإنسانية، التفاؤل، توظيف الطبيعة، البساطة."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ar1_ex1",
                code = "البناء الفكري • 8 نقاط",
                title = "فهم قصيدة مهجرية (إيليا أبو ماضي) والالتزام الإنساني",
                totalPoints = 8f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "شعر المهجر",
                accentHex = 0xFF0F766E,
                difficultyLabel = "أساسي مضمون",
                intro = "«كن بلسماً إن صار دهرك أرقماً / وحلاوةً إن صار غيرك علقما» — قصيدة في التسامح والنزعة الإنسانية.",
                parts = listOf(
                    BacExamPart(
                        label = "أسئلة الفهم والنزعة والنمط",
                        questions = listOf(
                            BacExamQuestion("1", "إلى أي شيء يدعو الشاعر في هذا البيت؟ وما الدافع الإنساني وراءه؟", "", 2f, "يدعو إلى التسامح والإحسان رغم أذى الآخرين، بدافع النزعة الإنسانية ونبذ الكراهية لبناء مجتمع متضامن.", ""),
                            BacExamQuestion("2", "اذكر ثلاث خصائص للرابطة القلمية ومثّل لكل منها من المنهج.", "", 3f, "• النزعة الإنسانية (محبة البشر).\n• توظيف الطبيعة الحية.\n• البساطة والوضوح وسهولة الألفاظ.", ""),
                            BacExamQuestion("3", "حدد النمط الغالب في الأبيات مع مؤشرين مع التمثيل.", "", 3f, "النمط الإيعازي (الأمري) التوجيهي. مؤشراته: أفعال الأمر («كن»، «أحبب»)، النداء، وأدوات التوكيد/النصح.", "")
                        )
                    )
                ),
                gradingTip = "في سؤال النمط لا تكتفِ بتسميته؛ اذكر المؤشر + المثال من النص حرفياً."
            ),
            BacOfficialExamPaper(
                id = "ar1_ex2",
                code = "البناء اللغوي • 6 نقاط",
                title = "الإعراب والبلاغة والاتساق والانسجام",
                totalPoints = 6f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "قواعد وبلاغة",
                accentHex = 0xFF115E59,
                difficultyLabel = "مستوى بكالوريا",
                intro = "تحليل لغوي وبلاغي لبيت إيليا أبو ماضي.",
                parts = listOf(
                    BacExamPart(
                        label = "إعراب وصور بيانية",
                        questions = listOf(
                            BacExamQuestion("1", "أعرب «بلسماً» وإعراب جملة «صار دهرك أرقماً».", "", 3f, "• بلسماً: خبر (كن) منصوب وعلامة نصبه الفتحة الظاهرة.\n• جملة (صار دهرك أرقماً): فعلية في محل جر مضاف إليه لأنها وقعت بعد الظرف (إن/حين/إذا).", ""),
                            BacExamQuestion("2", "اشرح الصورة البيانية «كن بلسماً» واذكر أثرها البلاغي.", "", 3f, "تشبيه بليغ (شبّه الإنسان المخاطب بالبلسم الشافي وحذف الأداة ووجه الشبه). أثره: الإيجاز وتقريب المعنى وترسيخ قيمة التسامح.", "")
                        )
                    )
                ),
                gradingTip = "الفرق بين التشبيه البليغ والاستعارة التصريحية: في البليغ المشبه والمشبه به كلاهما مذكور في الجملة!"
            ),
            BacOfficialExamPaper(
                id = "ar1_ex3",
                code = "التقويم النقدي / الوضعية • 6 نقاط",
                title = "فقرة نقدية حول أدب المهجر ووظيفته الإنسانية",
                totalPoints = 6f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "وضعية إدماجية",
                accentHex = 0xFF0D9488,
                difficultyLabel = "تعبير منهجي",
                intro = "اكتب فقرة (10–12 سطراً) تشرح فيها دور شعراء المهجر في تجديد القصيدة العربية الحديثة.",
                parts = listOf(
                    BacExamPart(
                        label = "عناصر التقييم",
                        questions = listOf(
                            BacExamQuestion("1", "تحديد الرواد (جبران، نعيمة، أبو ماضي) والتجديد في الشكل والمضمون.", "", 3f, "كسروا رتابة القافية الموحدة أحياناً، ابتعدوا عن الغريب، وركزوا على القيم الإنسانية والحنين للوطن.", ""),
                            BacExamQuestion("2", "سلامة اللغة والتنظيم (مقدمة + عرض + خاتمة + شواهد).", "", 3f, "ربط الفقرات بأدوات الاتساق (لذلك، إضافة إلى، غير أن) مع خلو النص من الأخطاء الإملائية والنحوية.", "")
                        )
                    )
                ),
                gradingTip = "اذكر اسماً لشاعرين ومجموعة الرابطة القلمية (1920 بنيويورك) لتحصد نقاط التقويم النقدي كاملة."
            )
        )
    )

    private fun arabicExam2() = BacFullSuggestedExam(
        id = "full_ar_2",
        editionBadge = "الموضوع المقترح 02 • لغة عربية • عقبة بن نافع",
        title = "الشعر السياسي التحرري (الثورة الجزائرية) + الالتزام + لو وإذا",
        stream = BacStream.SCI,
        durationMinutes = 150,
        coefficient = 3,
        accentHex = 0xFF115E59,
        subject = BacSubject.ARABIC,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "«إذا» تدل غالباً على ظرف لما يُستقبل من الزمن، وإذا تلاها اسم مرفوع يعرب فاعلاً لفعل محذوف!",
            "«لو» حرف امتناع لامتناع وجوابها لا محل له من الإعراب.",
            "ظاهرة الالتزام تعني تسخير الأديب قلمه لخدمة قضايا وطنه وأمته كالثورة الجزائرية وفلسطين.",
            "الفرق بين الرمز الديني والتاريخي والأسطوري سؤال شائع في الشعب العلمية والأدبية."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ar2_ex1",
                code = "البناء الفكري • 10 نقاط",
                title = "مفدي زكرياء: شعر الثورة الجزائرية والالتزام الوطني",
                totalPoints = 10f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "شعر سياسي تحرري",
                accentHex = 0xFF0F766E,
                difficultyLabel = "شامل ومقترح",
                intro = "تحليل نص ثوري لمفدي زكرياء يمجّد نوفمبر ويؤكد وحدة المصير المغاربي.",
                parts = listOf(
                    BacExamPart(
                        label = "الالتزام والعاطفة",
                        questions = listOf(
                            BacExamQuestion("1", "عرّف ظاهرة الالتزام وبيّن تجليها في النص.", "", 4f, "انخراط الأديب في قضايا وطنه وتبني معاناة شعبه مع اقتراح الحلول؛ ويتجلى في تمجيد الثورة، فضح الاستعمار، والدعوة للوحدة.", ""),
                            BacExamQuestion("2", "ما العاطفتان البارزتان في قصائد الثورة التحريرية؟", "", 3f, "عاطفة الفخر والاعتزاز بالثورة والشهداء، وعاطفة الغضب والرفض القاطع للاستعمار الفرنسي.", ""),
                            BacExamQuestion("3", "اذكر ثلاثة من أبرز شعراء الثورة الجزائرية وفلسطين.", "", 3f, "مفدي زكرياء، محمد العيد آل خليفة، صالح خرفي (الجزائر)، ومحمود درويش ونزار قباني (فلسطين والعرب).", "")
                        )
                    )
                ),
                gradingTip = "ميّز بين النزعة الوطنية (داخل بلد الشاعر) والنزعة القومية (تشمل الأمة العربية جمعاء)."
            ),
            BacOfficialExamPaper(
                id = "ar2_ex2",
                code = "البناء اللغوي • 10 نقاط",
                title = "إعراب إذا ولو + الاتساق المعجمي + المحسنات البديعية",
                totalPoints = 10f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "إذا ولو • بلاغة",
                accentHex = 0xFF115E59,
                difficultyLabel = "نقاط مضمونة",
                intro = "تطبيقات نحوية وبلاغية متكررة في كل بكالوريا.",
                parts = listOf(
                    BacExamPart(
                        label = "القواعد والبديع",
                        questions = listOf(
                            BacExamQuestion("1", "أعرب: «إذا الشعبُ يوماً أراد الحياةَ».", "", 4f, "• إذا: ظرف لما يستقبل من الزمن مبني على السكون في محل نصب مفعول فيه (مضاف).\n• الشعبُ: فاعل لفعل محذوف يفسّره المذكور بعده مرفوع بالضمة.", ""),
                            BacExamQuestion("2", "اذكر أثر الطباق والمقابلة والتصريع في القصيدة.", "", 3f, "الطباق والمقابلة يوضّحان المعنى ويبرزان التضاد؛ والتصريع يضفي نغماً موسيقياً عذباً في مطلع القصيدة.", ""),
                            BacExamQuestion("3", "حدد نوع الأسلوب في «لا تيأسوا من النصر» وغرضه البلاغي.", "", 3f, "أسلوب إنشائي طلبي بصيغة النهي، غرضه البلاغي: النصح والحث والتشجيع على الصمود.", "")
                        )
                    )
                ),
                gradingTip = "كل جملة تقع بعد «إذا» الظرفية تعرب في محل جر مضاف إليه بدون استثناء!"
            )
        )
    )

    // ────────────────────────── PHILOSOPHY (2 exams × 20 pts) ──────────────────────────

    private fun philosophyExam1() = BacFullSuggestedExam(
        id = "full_ph_1",
        editionBadge = "الموضوع المقترح 01 • فلسفة • عقبة بن نافع",
        title = "مقالة جدلية: هل الحقيقة العلمية مطلقة أم نسبية؟",
        stream = BacStream.PHILO,
        durationMinutes = 240,
        coefficient = 6,
        accentHex = 0xFF6D28D9,
        subject = BacSubject.PHILOSOPHY,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "الجدلية: طرح المشكلة (4ن) + القضية (4ن) + النقيض (4ن) + التركيب (4ن) + الخاتمة (4ن) = 20/20!",
            "النقد ليس سبّاً أو رفضاً أعمى؛ بل اذكر محاسن الموقف أولاً ثم حدوده بموضوعية.",
            "قائمة الفلاسفة الجاهزين للموضوع: ديكارت، لابلاس، نيوتن (مطلق) vs باشلار، أينشتاين، بوبر (نسبي).",
            "في التركيب لا تقل «كلاهما صحيح» بلا تفسير؛ بل صغ معادلة علمية متكاملة (الحقيقة تقترب تدريجياً)."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ph1_ex1",
                code = "طرح المشكلة والموقف الأول • 8 نقاط",
                title = "التمهيد والعناد الفلسفي + أطروحة الحتمية والمطلقية",
                totalPoints = 8f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "مقالة جدلية",
                accentHex = 0xFF6D28D9,
                difficultyLabel = "منهجية كاملة",
                intro = "هل المعرفة العلمية ثابتة ومطلقة أم متغيرة ونسبية؟",
                parts = listOf(
                    BacExamPart(
                        label = "طرح المشكلة + القضية + النقد",
                        questions = listOf(
                            BacExamQuestion("1", "طرح المشكلة (التمهيد + إبراز العناد + السؤال).", "", 4f, "العلم يبحث عن قوانين الكون؛ انقسم الفلاسفة بين من يرى الحقيقة العلمية مطلقة ومن يراها نسبية. فهل تتسم نتائج العلم بالثبات والمطلقية أم بالتغير والنسبية؟", ""),
                            BacExamQuestion("2", "القضية: الحقيقة العلمية مطلقة (مع الحجج والأمثلة والنقد).", "", 4f, "أنصارها: نيوتن، لابلاس، كلود برنار. الحجج: نجاح المنهج التجريبي، مبدأ الحتمية، ودقة الحسابات الرياضية.\nالنقد: بالغت هذه النظرة؛ فقد أثبتت الفيزياء الحديثة (الكم والنسبية) حدود القوانين الكلاسيكية.", "")
                        )
                    )
                ),
                gradingTip = "لا تُهمل صياغة السؤال في آخر المقدمة، وإلا تفقد علامة طرح المشكلة كاملة!"
            ),
            BacOfficialExamPaper(
                id = "ph1_ex2",
                code = "النقيض والتركيب والخاتمة • 12 نقطة",
                title = "أطروحة النسبية + التركيب + حل المشكلة",
                totalPoints = 12f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "الحجة والنقد والتركيب",
                accentHex = 0xFF4C1D95,
                difficultyLabel = "تقييم 20/20",
                intro = "بناء النصف الثاني للمقالة الجدلية بإحكام.",
                parts = listOf(
                    BacExamPart(
                        label = "النقيض + التركيب + الخاتمة",
                        questions = listOf(
                            BacExamQuestion("1", "نقيض القضية: الحقيقة العلمية نسبية وتاريخية (مع النقد).", "", 4f, "أنصارها: غاستون باشلار («العلم تاريخ من الأخطاء المصححة»)، أينشتاين، كارل بوبر (قابلية التكذيب). الحجج: تطور الأدوات، مبدأ الارتياب لهايزنبرغ.\nالنقد: الإفراط في النسبية قد يؤدي للشك ويقلل من موثوقية التطبيقات التكنولوجية.", ""),
                            BacExamQuestion("2", "التركيب (تجاوز التعارض).", "", 4f, "الحقيقة العلمية ليست مطلقة جامدة ولا نسبية عشوائية، بل هي «موضوعية تقريبية» تنمو وتتصحح بتراكم المعارف والأبحاث.", ""),
                            BacExamQuestion("3", "حل المشكلة (الخاتمة).", "", 4f, "نستنتج أن قيمة العلم تكمن تحديداً في قدرته على مراجعة نفسه واكتساب دقة أكبر باستمرار.", "")
                        )
                    )
                ),
                gradingTip = "الاستشهاد بقول قصير واحد لكل أطروحة (مثل باشلار أو لابلاس) يرفع علامتك فوراً بـ 2 إلى 3 نقاط."
            )
        )
    )

    private fun philosophyExam2() = BacFullSuggestedExam(
        id = "full_ph_2",
        editionBadge = "الموضوع المقترح 02 • فلسفة • عقبة بن نافع",
        title = "مقالة استقصاء بالوضع: دافع عن أن أساس الأخلاق هو الواجب العقلي",
        stream = BacStream.SCI,
        durationMinutes = 180,
        coefficient = 2,
        accentHex = 0xFF4C1D95,
        subject = BacSubject.PHILOSOPHY,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "الفرق الجوهري بين الجدلية والاستقصاء: في الاستقصاء أنت «محامٍ» يدافع عن أطروحة واحدة!",
            "خطوات الاستقصاء: طرح المشكلة + الإشارة إلى خطأ الخصوم + الدفاع + تفنيد الخصوم + الخاتمة.",
            "احفظ أقوال كانط في الواجب: «اعمل بحيث تعامل الإنسانية في شخصك وفي غيرك كغاية لا كوسيلة».",
            "خصوم كانط هم: النفعيون (بنتام، ستيوارت ميل) والاجتماعيون (دوركايم)."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "ph2_ex1",
                code = "طرح المشكلة وعرض الأطروحة • 10 نقاط",
                title = "منهجية الدفاع (كانط والواجب العقلي)",
                totalPoints = 10f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "استقصاء بالوضع",
                accentHex = 0xFF6D28D9,
                difficultyLabel = "منهجية صارمة",
                intro = "قيل: «الأخلاق تقوم على الواجب العقلي المطلق». دافع عن صحة هذه الأطروحة.",
                parts = listOf(
                    BacExamPart(
                        label = "المدخل وعرض منطق الأطروحة",
                        questions = listOf(
                            BacExamQuestion("1", "طرح المشكلة (فكرة شائعة نقيضة + نقيضها + السؤال).", "", 4f, "يظن البعض أن الأخلاق نسبية وتابعة للمنفعة، إلا أن هناك أطروحة تؤكد أنها قائمة على العقل والواجب. فكيف يمكن إثبات صحة هذه الأطروحة والدفاع عنها؟", ""),
                            BacExamQuestion("2", "عرض منطق الأطروحة (موقف كانط والأمر القطعي).", "", 6f, "أخلاق الواجب تنبع من الإرادة الخيّرة والأمر القطعي غير المشروط بالنتائج أو اللذة؛ لأنها ثابتة وعالمية وتحفظ كرامة الإنسان.", "")
                        )
                    )
                ),
                gradingTip = "في الاستقصاء لا تقل «نعم/لا» في السؤال؛ الصيغة الصحيحة: «كيف نبرهن على صحة…»."
            ),
            BacOfficialExamPaper(
                id = "ph2_ex2",
                code = "نقد الخصوم والدفاع الشخصي والخاتمة • 10 نقاط",
                title = "تفنيد المذهب النفعي والاجتماعي",
                totalPoints = 10f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "تفنيد وخاتمة",
                accentHex = 0xFF4C1D95,
                difficultyLabel = "مستوى بكالوريا",
                intro = "استكمال الدفاع وإغلاق المقالة باستنتاج منطقي.",
                parts = listOf(
                    BacExamPart(
                        label = "نقد الخصوم وحل المشكلة",
                        questions = listOf(
                            BacExamQuestion("1", "عرض منطق الخصوم (النفعيين/الاجتماعيين) ثم تفنيدهم.", "", 6f, "يرى النفعيون أن الخير هو اللذة والمنفعة (بنتام). نرد عليهم بأن المنفعة متغيرة وأنانية وتبرّر الخيانة متى حققت ربحاً، بينما الواجب يحمي العدالة للجميع.", ""),
                            BacExamQuestion("2", "حل المشكلة (التأكيد النهائي).", "", 4f, "إذن هذه الأطروحة سليمة ومنطقية، لأن أساس الأخلاق الصلب هو الواجب العقلي الكوني لا الهوى ولا المصلحة الزائلة.", "")
                        )
                    )
                ),
                gradingTip = "إياك أن تكتب «نقد الأطروحة» التي تدافع عنها في الاستقصاء — انقد الخصوم فقط!"
            )
        )
    )

    // ────────────────────────── ISLAMIC SCIENCES (2 exams × 20 pts) ──────────────────────────

    private fun islamicExam1() = BacFullSuggestedExam(
        id = "full_is_1",
        editionBadge = "الموضوع المقترح 01 • علوم إسلامية • عقبة بن نافع",
        title = "العقيدة ومقاصد الشريعة + الميراث والربا + مصادر التشريع",
        stream = BacStream.SCI,
        durationMinutes = 150,
        coefficient = 2,
        accentHex = 0xFF15803D,
        subject = BacSubject.ISLAMIC,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "القاعدة الذهبية لتمييز الربا: الذهب والفضة (والنقود) علة التحريم = الثمنية؛ والمطعومات = الاقتيات والادخار.",
            "أسهل طريقة لحل الميراث: اكتب أصحاب الفروض أولاً ثم تحقق من الحجب ثم الباقي للعصبة!",
            "إذا اجتمعت الكليات الخمس في الترتيب: الدين ← النفس ← العقل ← النسل ← المال.",
            "القياس يقوم على 4 أركان: الأصل، الفرع، الحكم الشرعي، والعلة الجامعة بينهما."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "is1_ex1",
                code = "الجزء الأول • 12 نقطة",
                title = "تحليل آية: العقيدة الإسلامية ومقاصد الشريعة",
                totalPoints = 12f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "عقيدة ومقاصد",
                accentHex = 0xFF15803D,
                difficultyLabel = "أساسي مضمون",
                intro = "دراسة نص قرآني يتناول وسائل تثبيت العقيدة ومقاصد الشريعة الضرورية.",
                parts = listOf(
                    BacExamPart(
                        label = "استخراج الأحكام والفوائد",
                        questions = listOf(
                            BacExamQuestion("1", "اذكر ثلاث وسائل من القرآن لتثبيت العقيدة الإسلامية.", "", 4f, "• التذكير بمراقبة الله وقدرته.\n• إثارة العقل والوجدان.\n• مناقشة الانحرافات ورسم الصور المحببة للمؤمنين والمنفرة للكافرين.", ""),
                            BacExamQuestion("2", "رتّب الضروريات الخمس واذكر مثالاً لحفظ كل مقصد.", "", 4f, "1) الدين (العبادات/الجهاد) 2) النفس (تحريم القتل/القصاص) 3) العقل (تحريم الخمر) 4) النسل (الزواج وتحريم الزنا) 5) المال (البيع وتحريم السرقة والربا).", ""),
                            BacExamQuestion("3", "استخرج من الآية حكمين شرعيين وفائدتين تربويتين.", "", 4f, "الأحكام تبدأ بـ (وجوب/تحريم/إباحة)؛ الفوائد تبدأ بـ (بيان/الحث على/التحذير من/أهمية).", "")
                        )
                    )
                ),
                gradingTip = "لا تكتب الحكم والفائدة بنفس الصيغة؛ الحكم يتضمن طلباً (وجوب/تحريم) والفائدة إخبارية تربوية."
            ),
            BacOfficialExamPaper(
                id = "is1_ex2",
                code = "الجزء الثاني • 8 نقاط",
                title = "الربا + الميراث التطبيقي",
                totalPoints = 8f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "فقه ومعاملات",
                accentHex = 0xFF166534,
                difficultyLabel = "نقاط مضمونة",
                intro = "مسألة معاملة مالية ومسألة ميراث كلاسيكية.",
                parts = listOf(
                    BacExamPart(
                        label = "أمثلة الربا وتوزيع التركة",
                        questions = listOf(
                            BacExamQuestion("1", "بيّن نوع الربا في: (أ) 100g ذهب بـ 120g ذهب حالّاً، (ب) 100 دج بـ 100 دج مؤجلاً.", "", 4f, "• (أ): ربا الفضل (زيادة في البدلين مع اتحاد الجنس والعلة).\n• (ب): ربا النسيئة (تأخير في القبض بين جنسين متحدي العلة).", ""),
                            BacExamQuestion("2", "توفي رجل وترك: زوجة، وابناً، وبنتاً. بيّن نصيب كل وارث.", "", 4f, "• الزوجة: الثمن (1/8) لوجود الفرع الوارث.\n• الابن والبنت: الباقي تعصيباً (للذكر مثل حظ الأنثيين: 7/24 للبنت و14/24 للابن).", "")
                        )
                    )
                ),
                gradingTip = "في الميراث: تذكّر شرط وجود الفرع الوارث — ينقل الزوجة من 1/4 إلى 1/8 والزوج من 1/2 إلى 1/4!"
            )
        )
    )

    private fun islamicExam2() = BacFullSuggestedExam(
        id = "full_is_2",
        editionBadge = "الموضوع المقترح 02 • علوم إسلامية • عقبة بن نافع",
        title = "الرسالات السماوية + مصادر التشريع (الإجماع والقياس والمصلحة المرسلة)",
        stream = BacStream.PHILO,
        durationMinutes = 150,
        coefficient = 2,
        accentHex = 0xFF166534,
        subject = BacSubject.ISLAMIC,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "الإسلام مهيمن على الرسالات السابقة ومصدّق لها في أصل العقيدة (التوحيد).",
            "شروط العمل بالمصلحة المرسلة: أن تكون معقولة، عامة، وموافقة لمقاصد الشريعة.",
            "أركان القياس: 1) الأصل 2) الفرع 3) حكم الأصل 4) العلة المشتركة.",
            "الصحة النفسية والجسمية في القرآن تتحقق بـ: الفهم السليم للوجود، التزكية، والتكاليف المتوازنة."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "is2_ex1",
                code = "الجزء الأول • 10 نقاط",
                title = "مصادر التشريع الإسلامي وتطبيقاتها المعاصرة",
                totalPoints = 10f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "أصول الفقه",
                accentHex = 0xFF15803D,
                difficultyLabel = "مستوى بكالوريا",
                intro = "التمييز بين الإجماع والقياس والمصلحة المرسلة.",
                parts = listOf(
                    BacExamPart(
                        label = "تعريف وتمثيل",
                        questions = listOf(
                            BacExamQuestion("1", "عرّف القياس واذكر أركانه على مثال قياس المخدرات على الخمر.", "", 5f, "الأصل: الخمر. الفرع: المخدرات. حكم الأصل: التحريم. العلة: الإسكار وإذهاب العقل ⇒ حكم الفرع: التحريم.", ""),
                            BacExamQuestion("2", "مثّل لكل من الإجماع والمصلحة المرسلة.", "", 5f, "• الإجماع: إجماع الصحابة على جمع القرآن في مصحف واحد.\n• المصلحة المرسلة: توثيق عقود الزواج رسمياً وقانون المرور.", "")
                        )
                    )
                ),
                gradingTip = "انتبه: لا قياس في العبادات المحضة؛ إنما يُطبّق في المعاملات حيث تُعقل العلة."
            ),
            BacOfficialExamPaper(
                id = "is2_ex2",
                code = "الجزء الثاني • 10 نقاط",
                title = "موقف القرآن من العقل + الرسالات السماوية + الوقف",
                totalPoints = 10f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "عقل ورسالات ووقف",
                accentHex = 0xFF166534,
                difficultyLabel = "شامل ومقترح",
                intro = "أهم الأسئلة النظرية المباشرة.",
                parts = listOf(
                    BacExamPart(
                        label = "أهمية العقل ووحدة الرسالات",
                        questions = listOf(
                            BacExamQuestion("1", "بيّن علاقة الإسلام بالرسالات السماوية السابقة (اليهودية والنصرانية).", "", 5f, "وحدة المصدر (الله) ووحدة الغاية (التوحيد)؛ والإسلام خاتم ومصحّح للتحريفات ومهيمن وميسّر للأحكام.", ""),
                            BacExamQuestion("2", "اذكر ثلاثة آثار اقتصادية واجتماعية للوقف في الإسلام.", "", 5f, "تحقيق التكافل الاجتماعي، تمويل التعليم والصحة، القضاء على الفقر، وتنمية الثروة الوطنية المستدامة.", "")
                        )
                    )
                ),
                gradingTip = "في سؤال الوقف اذكر آثاره في الجانبين: النفسي/الروحي والاقتصادي/الاجتماعي."
            )
        )
    )

    // ────────────────────────── FRENCH (1 full exam × 20 pts) ──────────────────────────

    private fun frenchExam1() = BacFullSuggestedExam(
        id = "full_fr_1",
        editionBadge = "الموضوع المقترح 01 • فرنسية • عقبة بن نافع",
        title = "Texte historique (Guerre d'Algérie) + Compréhension + Compte rendu",
        stream = BacStream.SCI,
        durationMinutes = 150,
        coefficient = 2,
        accentHex = 0xFF2563EB,
        subject = BacSubject.FRENCH,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "Dans le texte historique : la visée communicative est TOUJOURS informative (et parfois commémorative).",
            "Pour le Compte Rendu Objectif : N'utilise JAMAIS « je », reformule avec « l'auteur évoque / souligne / montre ».",
            "Maîtrise les temps : présent de narration, passé simple, passé composé, et voix passive.",
            "Une phrase d'accroche propre + 2 parties synthétiques = au moins 5/6 en production écrite !"
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "fr1_ex1",
                code = "Compréhension • 14 pts",
                title = "Texte historique sur le 1er Novembre 1954",
                totalPoints = 14f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "Français • Compréhension",
                accentHex = 0xFF2563EB,
                difficultyLabel = "أساسي مضمون",
                intro = "Un texte relatant le déclenchement de la révolution algérienne et la mobilisation du peuple.",
                parts = listOf(
                    BacExamPart(
                        label = "Questions de compréhension et langue",
                        questions = listOf(
                            BacExamQuestion("1", "Quel est le thème du texte et sa visée communicative ?", "", 4f, "Le thème : la guerre de libération nationale. La visée : informer et rendre hommage aux martyrs (devoir de mémoire).", ""),
                            BacExamQuestion("2", "Relevez deux mots du champ lexical de la « révolution » et la valeur du présent.", "", 4f, "Champ lexical : combat, indépendance, martyrs, liberté. Valeur : présent historique (de narration) pour actualiser les faits.", ""),
                            BacExamQuestion("3", "Transformez à la voix passive : « Le peuple a libéré le pays. »", "", 3f, "« Le pays a été libéré par le peuple. » (Conserver le même temps : passé composé !)", ""),
                            BacExamQuestion("4", "À qui renvoie le pronom « ils » et donnez un synonyme de « libérer ».", "", 3f, "« ils » renvoie aux moudjahidine / Algériens. Synonyme : affranchir / émanciper.", "")
                        )
                    )
                ),
                gradingTip = "Vérifie toujours l'accord du participe passé avec « être » à la voix passive !"
            ),
            BacOfficialExamPaper(
                id = "fr1_ex2",
                code = "Production écrite • 6 pts",
                title = "Compte Rendu Objectif du texte",
                totalPoints = 6f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "Compte rendu",
                accentHex = 0xFF1E40AF,
                difficultyLabel = "نقاط مضمونة",
                intro = "Rédigez le compte rendu objectif du texte (env. 100 mots) pour un journal scolaire.",
                parts = listOf(
                    BacExamPart(
                        label = "Structure modèle",
                        questions = listOf(
                            BacExamQuestion("1", "Accroche (Titre + auteur + source + type + thème + visée).", "", 2.5f, "Dans ce texte historique intitulé « ... », écrit par [auteur] et extrait de [source], il est question de ... afin d'informer les lecteurs sur...", ""),
                            BacExamQuestion("2", "Résumé des idées essentielles à la 3ème personne.", "", 3.5f, "D'abord, l'auteur rappelle que... Ensuite, il souligne que... Enfin, il conclut en affirmant que...", "")
                        )
                    )
                ),
                gradingTip = "Respecte l'objectivité totale : zéro avis personnel, zéro « je pense », uniquement ce que dit l'auteur."
            )
        )
    )

    // ────────────────────────── ENGLISH (1 full exam × 20 pts) ──────────────────────────

    private fun englishExam1() = BacFullSuggestedExam(
        id = "full_en_1",
        editionBadge = "الموضوع المقترح 01 • إنجليزية • عقبة بن نافع",
        title = "Ethics in Business (Corruption) + Grammar + Essay Writing",
        stream = BacStream.SCI,
        durationMinutes = 150,
        coefficient = 2,
        accentHex = 0xFFDC2626,
        subject = BacSubject.ENGLISH,
        allStreams = BacStream.ALL_STREAMS,
        goldenIdeas = listOf(
            "Ethics in Business / Safety First / Civilizations / Astronomy are the 4 golden themes!",
            "Always learn the connector rules: Although/Despite, So...that / Such...that, Unless = If...not.",
            "For 'wish' / 'it's high time': always shift the verb ONE tense back (past simple for present wishes!).",
            "Essay plan: Introduction + thesis → 2 cohesive body paragraphs (First, Moreover) → Conclusion."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "en1_ex1",
                code = "Part 1: Reading • 15 pts",
                title = "Text Comprehension & Language (Ethics in Business)",
                totalPoints = 15f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "English • Reading",
                accentHex = 0xFFDC2626,
                difficultyLabel = "أساسي مضمون",
                intro = "A short expository article explaining how corruption and bribery harm developing economies.",
                parts = listOf(
                    BacExamPart(
                        label = "Comprehension & Grammar Tasks",
                        questions = listOf(
                            BacExamQuestion("1", "Identify the type of text and say if 'Bribery encourages fair competition' is True/False.", "", 4f, "Type: expository / newspaper article. Statement: FALSE (bribery destroys fair competition and hurts honest businesses).", ""),
                            BacExamQuestion("2", "Complete sentence (b) so it means the same as (a): 'Governments must fight corruption.'", "", 4f, "b) Corruption must be fought by governments. (Modal passive: modal + be + past participle!)", ""),
                            BacExamQuestion("3", "Rewrite using 'It's high time': 'People should stop giving bribes.'", "", 4f, "It's high time people stopped giving bribes. (Use Past Simple after It's high time!)", ""),
                            BacExamQuestion("4", "Give the noun and adjective of 'corrupt' and classify 'helped / ended / stopped' (final -ed).", "", 3f, "Noun: corruption • Adj: corrupt / corrupted.\n• /t/: helped, stopped  • /ɪd/: ended.", "")
                        )
                    )
                ),
                gradingTip = "Final -ed rule: /t/ after (p, k, f, s, sh, ch), /ɪd/ after (t, d), and /d/ everywhere else!"
            ),
            BacOfficialExamPaper(
                id = "en1_ex2",
                code = "Part 2: Writing • 5 pts",
                title = "Essay: How to Fight Corruption in Society",
                totalPoints = 5f,
                streams = BacStream.ALL_STREAMS,
                topicBadge = "English • Writing",
                accentHex = 0xFF991B1B,
                difficultyLabel = "نقاط مضمونة",
                intro = "Write a short composition (80–120 words) proposing solutions to eliminate corruption.",
                parts = listOf(
                    BacExamPart(
                        label = "Model Essay Framework",
                        questions = listOf(
                            BacExamQuestion("1", "Introduction (define corruption and state the danger).", "", 1.5f, "Corruption is a dangerous phenomenon that threatens economic development and social justice...", ""),
                            BacExamQuestion("2", "Body & Conclusion (laws + education + transparency).", "", 3.5f, "First, governments should pass strict laws to punish bribe-takers. Second, schools must teach moral values and honesty. Finally, promoting transparency ensures a healthier, fairer society.", "")
                        )
                    )
                ),
                gradingTip = "Keep sentences clear, use linking words (First, Moreover, Therefore, In conclusion), and check spelling!"
            )
        )
    )

    // ────────────────────────── THIRD LANGUAGE (2 full exams × 20 pts) ──────────────────────────

    private fun thirdLangExam1() = BacFullSuggestedExam(
        id = "full_tl_1",
        editionBadge = "الموضوع المقترح 01 • إسبانية • عقبة بن نافع",
        title = "Comprensión (El medio ambiente / La educación) + Gramática + Redacción",
        stream = BacStream.LANG,
        durationMinutes = 180,
        coefficient = 4,
        accentHex = 0xFFBE185D,
        subject = BacSubject.THIRD_LANG,
        allStreams = setOf(BacStream.LANG),
        goldenIdeas = listOf(
            "En español: diferencia bien entre SER (identidad/permanente) y ESTAR (ubicación/estado temporal).",
            "Revisa la concordancia de tiempos: Pretérito indefinido vs Imperfecto y el Subjuntivo tras 'espero que'.",
            "En la redacción: usa conectores sencillos (Primero, Además, Sin embargo, En conclusión).",
            "Las notas de la tercera lengua suben tu media rápidamente en la rama de lenguas."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "tl1_ex1",
                code = "Parte 1 • 14 pts",
                title = "Comprensión del texto y Gramática española",
                totalPoints = 14f,
                streams = setOf(BacStream.LANG),
                topicBadge = "Español • Bac",
                accentHex = 0xFFBE185D,
                difficultyLabel = "أساسي مضمون",
                intro = "Texto sobre la importancia de la educación y la protección del medio ambiente.",
                parts = listOf(
                    BacExamPart(
                        label = "Comprensión y verbos",
                        questions = listOf(
                            BacExamQuestion("1", "Completa con SER o ESTAR: 'La escuela ___ en el centro y ___ muy grande.'", "", 5f, "«está» (ubicación) y «es» (cualidad permanente).", ""),
                            BacExamQuestion("2", "Conjuga en subjuntivo: 'Espero que los jóvenes (cuidar) ___ el planeta.'", "", 4f, "cuide / cuiden → Espero que los jóvenes «cuiden» el planeta.", ""),
                            BacExamQuestion("3", "Da el antónimo de 'contaminar' y el sinónimo de 'importante'.", "", 5f, "Antónimo: limpiar / proteger. Sinónimo: esencial / fundamental.", "")
                        )
                    )
                ),
                gradingTip = "Siempre revisa el género y número del adjetivo en español (el planeta contaminado / la tierra protegida)."
            ),
            BacOfficialExamPaper(
                id = "tl1_ex2",
                code = "Parte 2 • 6 pts",
                title = "Expresión escrita: Proteger el medio ambiente",
                totalPoints = 6f,
                streams = setOf(BacStream.LANG),
                topicBadge = "Redacción",
                accentHex = 0xFF831843,
                difficultyLabel = "نقاط مضمونة",
                intro = "Escribe un párrafo breve (60–80 palabras) sobre cómo proteger nuestro entorno.",
                parts = listOf(
                    BacExamPart(
                        label = "Plan y vocabulario",
                        questions = listOf(
                            BacExamQuestion("1", "Introducción + dos soluciones prácticas + conclusión.", "", 6f, "El medio ambiente es nuestro hogar común. Primero, debemos reciclar y ahorrar agua. Además, es necesario plantar árboles. En conclusión, todos somos responsables del futuro del planeta.", "")
                        )
                    )
                ),
                gradingTip = "Usa frases cortas y claras para evitar errores de concordancia verbal."
            )
        )
    )

    private fun thirdLangExam2() = BacFullSuggestedExam(
        id = "full_tl_2",
        editionBadge = "الموضوع المقترح 02 • ألمانية وإيطالية • عقبة بن نافع",
        title = "قواعد اللغة الألمانية (Weil / Perfekt) والإيطالية (Passato Prossimo)",
        stream = BacStream.LANG,
        durationMinutes = 180,
        coefficient = 4,
        accentHex = 0xFF831843,
        subject = BacSubject.THIRD_LANG,
        allStreams = setOf(BacStream.LANG),
        goldenIdeas = listOf(
            "الألمانية: في جملة weil / dass يقفز الفعل المصرّف إلى نهاية الجملة تماماً!",
            "الألمانية: مع أفعال الحركة وتغير الحالة نستخدم sein في الماضي المركب (Perfekt).",
            "الإيطالية: Passato Prossimo مع avere أو essere (+ مطابقة التذكير والتأنيث مع essere).",
            "هذه البطاقات تساعدك في تثبيت أهم فخين في البكالوريا للغتين الألمانية والإيطالية."
        ),
        exercises = listOf(
            BacOfficialExamPaper(
                id = "tl2_ex1",
                code = "القسم أ • 10 نقاط",
                title = "اللغة الألمانية: ترتيب الجملة والماضي المركب",
                totalPoints = 10f,
                streams = setOf(BacStream.LANG),
                topicBadge = "Deutsch • Bac",
                accentHex = 0xFFBE185D,
                difficultyLabel = "تطبيقي مباشر",
                intro = "تحويل جملتين أساسيتين باستعمال weil و Perfekt.",
                parts = listOf(
                    BacExamPart(
                        label = "Grammatik",
                        questions = listOf(
                            BacExamQuestion("1", "اربط الجملتين بـ weil: 'Ich lerne Deutsch. Ich liebe die Sprache.'", "", 5f, "Ich lerne Deutsch, weil ich die Sprache liebe. (انتقل الفعل liebe إلى آخر الجملة!)", ""),
                            BacExamQuestion("2", "حوّل إلى Perfekt: 'Er geht nach Algier.'", "", 5f, "Er ist nach Algier gegangen. (فعل حركة ← نستخدم ist + Partizip II في النهاية.)", "")
                        )
                    )
                ),
                gradingTip = "لا تنس كتابة الفاصلة (,) قبل weil و dass في اللغة الألمانية!"
            ),
            BacOfficialExamPaper(
                id = "tl2_ex2",
                code = "القسم ب • 10 نقاط",
                title = "اللغة الإيطالية: Passato Prossimo والكتابة الوظيفية",
                totalPoints = 10f,
                streams = setOf(BacStream.LANG),
                topicBadge = "Italiano • Bac",
                accentHex = 0xFF831843,
                difficultyLabel = "نقاط مضمونة",
                intro = "تطبيقات أساسية في الإيطالية لتفادي أخطاء المطابقة.",
                parts = listOf(
                    BacExamPart(
                        label = "Grammatica",
                        questions = listOf(
                            BacExamQuestion("1", "صرف الفعل andare مع Maria في Passato Prossimo.", "", 5f, "Maria è andata a scuola. (مطابقة مع المؤنث المفرد: andat-a!)", ""),
                            BacExamQuestion("2", "اكتب جملتين لتعريف نفسك وأحلامك بالإيطالية.", "", 5f, "Mi chiamo Amine e studio lingue straniere. Vorrei diventare traduttore e viaggiare nel mondo.", "")
                        )
                    )
                ),
                gradingTip = "مع essere تتغير نهاية اسم المفعول: -o (مذكر)، -a (مؤنث)، -i (جمع مذكر)، -e (جمع مؤنث)."
            )
        )
    )
}
