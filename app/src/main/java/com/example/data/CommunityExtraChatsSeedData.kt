package com.example.data

import com.example.model.AlgerianData

object CommunityExtraChatsSeedData {

    private val bespokeCohortMessages: Map<String, List<Triple<String, String, Int>>> = mapOf(
        // Triple(authorUid, content, replyToRelativeStepBackOr0)
        "3AS_SCI" to listOf(
            Triple("dz_comm_25", "السلام عليكم من الجلفة 👋 راني لحقت بيكم دوكا، واش من وحدة راكم واصلين فيها في العلوم؟", 0),
            Triple("dz_comm_02", "مرحباً ياسين! رانا في المناعة والإنزيمات، والباقي يراجعو في تركيب البروتين.", 1),
            Triple("dz_comm_01", "خاوتي لي عندو رسم تخطيطي شباب للمشبك العصبي يحطولنا نصائحو هنا ✍️", 0),
            Triple("dz_comm_17", "تذكروا في رسومات العلوم وضع العنوان + البيانات المرقمة + السهم الدال على اتجاه الرسالة العصبية.", 1),
            Triple("dz_comm_25", "صح أستاذ توفيق! السهم ينحي اللبس تاع المصحح خاصة في النقل المشبكي.", 1),
            Triple("dz_comm_02", "شكون حلّ بكالوريا 2023 الموضوع الثاني في الفيزياء تاع الأسترة والـ pH؟", 0),
            Triple("dz_comm_01", "أنا حلّيته البارح، الفكرة تاع الكسر الإجمالي للتركيز عند التكافؤ شابة بزاف!", 1),
            Triple("dz_comm_16", "ممتاز يا أمين! انتبهوا أيضاً لتمثيل المنحنى البياني pH = f(Vb) وتحديد نقطة نصف التكافؤ بدقة.", 1),
            Triple("dz_comm_25", "خاوتي في الدالة اللوغاريتمية، وقتاش نختازلو ln(e^x)؟ ديما نخلط ساعات كي تكون داخل جذر 😅", 0),
            Triple("dz_comm_15", "ln(e^x) = x دائماً لأي x حقيقي لأن الدالتين متعاكستان! أما e^(ln x) = x فتتطلب x > 0.", 1),
            Triple("dz_comm_25", "بارك الله فيك أستاذ كمال، كتبت الشرط x > 0 في كراس الأخطاء!", 1),
            Triple("dz_comm_02", "رانا حطينا في العامة خطة Pomodoro 50/10 لي يحب يجربها معانا هاذ السمانة 🔥", 0),
            Triple("dz_comm_01", "جربتها اليوم في الفيزياء وكملت 3 تمارين ميكانيك بلا تعب!", 1),
            Triple("dz_comm_22", "لا تنسوا تخصيص 20 دقيقة يومياً للعلوم الإسلامية ومقاصد الشريعة حتى تتراكم العلامات الكاملة.", 0),
            Triple("dz_comm_02", "إن شاء الله أستاذة إيمان، الشريعة والتاريخ دايماً يرفدولنا المعدل فوق 17 ✨", 1),
            Triple("dz_comm_25", "بالتوفيق للجميع غدوة صباحا في الفروض، رقدو بكري خاوتي 🇩🇿", 0)
        ),
        "3AS_MATH" to listOf(
            Triple("dz_comm_29", "سلام صحاب وادي سوف والشرق والغرب 📐 شكون يحل معايا تمرين احتمالات بكالوريا؟", 0),
            Triple("dz_comm_03", "أهلاً أيوب! ابعث فكرة التمرين رانا واجدين، خاصة تاع السحب المتتالي دون إرجاع.", 1),
            Triple("dz_comm_29", "إذا كان الصندوق فيه 4 كرات حمراء و3 بيضاء، احتمال سحب كرتين من نفس اللون شحال؟", 1),
            Triple("dz_comm_03", "تستعمل التوفيقات C(4,2)+C(3,2) على C(7,2) = (6+3)/21 = 9/21 = 3/7 👌", 1),
            Triple("dz_comm_15", "أحسنت يا يوسف! والطريقة الثانية هي شجرة الاحتمالات الشرطية وكلاهما يوصل لنفس النتيجة.", 1),
            Triple("dz_comm_29", "يا شيخ وفي القسمة في Z، كيفاش نعرفو بلي a يقسم b كي تكون فيها n متغير؟", 0),
            Triple("dz_comm_15", "تحسب باقي قسمة التعبير حسب بواقي n بترديد المقسوم عليه في جدول دوري، أو تحولها لمطابقة.", 1),
            Triple("dz_comm_09", "رانا نتبعو في نقاشكم من 2AS رياضيات، تحفزونا بزاف للعام الجاي 🔥", 0),
            Triple("dz_comm_03", "مرحباً بلال! ركز مليح في المرجح والدوال هاذ العام يجيك الباك ساهل بزاف.", 1),
            Triple("dz_comm_16", "تلاميذ الرياضيات: تمرين الأقمار الصناعية يحتاج حفظ عبارة السرعة المدارية v = √(GM/r) ومعرفة استخراجها.", 0),
            Triple("dz_comm_29", "أستاذة سارة نستخرجها بمساواة قوة الجذب العام مع m.v²/r في ثانية!", 1),
            Triple("dz_comm_03", "ما تنساوش أيضاً القذيفة والاهتزازات في البكالوريا تاع الماتيلام.", 0),
            Triple("dz_comm_19", "في الفلسفة تاعكم ركزوا على مقالة الرياضيات (أصل المفاهيم الرياضية والنتائج المطلقة vs النسبية).", 0),
            Triple("dz_comm_29", "والله أستاذ عبد الحق هاذي أمتع مقالة لشعبة الرياضيات!", 1),
            Triple("dz_comm_03", "نشوفوكم في غرف المراجعة المباشرة الليلة على 8 إن شاء الله 📘", 0),
            Triple("dz_comm_15", "بالتوفيق لأبطال الرياضيات، هدفنا 19 و 20 في البكالوريا بإذن الله!", 1)
        ),
        "3AS_PHILO" to listOf(
            Triple("dz_comm_30", "مساء الخير من تيبازة 🌸 شكون راهو يراجع مقالة العادة والإرادة اليوم؟", 0),
            Triple("dz_comm_06", "أهلاً ملاك! أنا كملت موقف السلب والإيجاب في العادة، مثال ديكارت وآلان واضح بزاف.", 1),
            Triple("dz_comm_30", "هل نزيدو قول أرسطو 'العادة طبيعة ثانية' في طرح المشكلة ولا في الموقف الأول؟", 1),
            Triple("dz_comm_19", "في الموقف المدافع عن إيجابيات العادة يا ملاك، أو في التمهيد العام كمدخل ذكي للمشكلة!", 1),
            Triple("dz_comm_37", "ولا تنسوا في الأدب العربي التفريق بين النزعة الإنسانية والنزعة الوطنية عند شعراء المهجر.", 0),
            Triple("dz_comm_06", "أستاذة ياسمين، إيليا أبو ماضي وميخائيل نعيمة ديما عندهم النزعة التفاؤلية والإنسانية صح؟", 1),
            Triple("dz_comm_37", "نعم 100%! أضيفي إليها الرومانسية وتوظيف عناصر الطبيعة كرمز للمشاعر.", 1),
            Triple("dz_comm_30", "خاوتي في التاريخ كيفاش تحفظو تواريخ مؤتمرات عدم الانحياز والقمم العربية؟", 0),
            Triple("dz_comm_42", "اربطوا كل مؤتمر بمكانه وسنته في بطاقة صغيرة: باندونغ 1955، بلغراد 1961، الجزائر 1973!", 1),
            Triple("dz_comm_06", "يعطيك الصحة أستاذة خديجة، مؤتمر الجزائر 1973 ديما يطيح في الفروض 🇩🇿", 1),
            Triple("dz_comm_36", "أختي لينة نحتاجو نصائحكم للمراجعة من دوك في 2AS آداب!", 0),
            Triple("dz_comm_30", "اقراو بزاف كتب وقصص وحلو مواضيع تحليل نصوص، هذا لي يفرق في الباك!", 1),
            Triple("dz_comm_07", "ومقالات اللغة الإنجليزية والفرنسية في الحضارات القديمة تعاون حتى في الثقافة العامة.", 0),
            Triple("dz_comm_06", "صح مهدي، الحضارات القديمة والأخلاق مواضيع مشتركة وممتعة.", 1),
            Triple("dz_comm_19", "تذكروا: لا توجد مقالة محفوظة مسبقاً دون فهم الإشكال! اقرأوا السؤال حتى آخر كلمة.", 0),
            Triple("dz_comm_30", "كلام مريح ومشجع أستاذ، ليلتكم سعيدة يا مبدعي الآداب والفلسفة ✍️", 1)
        ),
        "4AM" to listOf(
            Triple("dz_comm_33", "سلام أبطال البيام من تيارت 🎓 واش راهي المعنويات هاذ السمانة؟", 0),
            Triple("dz_comm_12", "أهلاً حمزة! المعنويات عالية بزاف، اليوم راجعت كامل درس القاسم المشترك الأكبر PGCD.", 1),
            Triple("dz_comm_33", "خوارزمية إقليدس بالطرح ولا بالقسمة أسرع؟ أنا نفضل القسمة المتتابعة!", 1),
            Triple("dz_comm_24", "القسمة الإقليدية المتتابعة أسرع وأضمن للأرقام الكبيرة يا حمزة! ولا تنسَ التحقق في النهاية.", 1),
            Triple("dz_comm_12", "أستاذة فتيحة، في التبسيط تاع الجذور √75 نكتبوها 5√3 مباشرة بعد تفكيك 25×3؟", 0),
            Triple("dz_comm_24", "نعم تماماً! احفظوا المربعات التامة (4، 9، 16، 25، 36، 49، 64، 81، 100) وتولي ساهلة في ثانية.", 1),
            Triple("dz_comm_33", "وفي الفيزياء تاع الشوارد، كيفاش نفرقو بين الكشف على شاردتي Cl- و Fe2+؟", 0),
            Triple("dz_comm_40", "نترات الفضة تعطي راسباً أبيض يسودّ بالضوء مع Cl-، وهيدروكسيد الصوديوم يعطي راسباً أخضر مع Fe2+!", 1),
            Triple("dz_comm_12", "الألوان في الفيزياء لازم نحفظوهم كيما اسمنا، يعطيك الصحة أستاذة سامية 🙏", 1),
            Triple("dz_comm_41", "وفي الإنجليزية راجعوا المقارنة using (as ... as) و (more ... than) لوصف المعالم!", 0),
            Triple("dz_comm_33", "شكراً أستاذ نبيل، كتبت أمثلة على القصبة وتيمقاد للوضعية الإدماجية.", 1),
            Triple("dz_comm_18", "في اللغة العربية: انتبهوا للعدد والمعدود والتمييز والبدل، فهي دروس شبه دائمة في شهادة BEM.", 0),
            Triple("dz_comm_12", "البدل المطابق بعد اسم الإشارة المعرّف بأل ساهل بزاف في الاستخراج!", 1),
            Triple("dz_comm_21", "وفي التاريخ ركزوا على الخريطة والمناطق العسكرية الخمس ثم السادسة بعد الصومام.", 0),
            Triple("dz_comm_33", "هدفنا كلنا نفرحو والدينا بشهادة التعليم المتوسط بمعدل فوق 16 يا رب 🤲", 0),
            Triple("dz_comm_12", "آمين يا رب، واصلو المراجعة اليومية وما تنساوش تحفظو الملخصات في المفضلة ❤️", 1)
        )
    )

    private fun cohortExtraBatch(
        cohortId: String,
        labelAr: String,
        aUid: String,
        bUid: String,
        cUid: String,
        tUid: String,
        t2Uid: String
    ): List<Triple<String, String, Int>> {
        bespokeCohortMessages[cohortId]?.let { return it }
        val isMiddle = cohortId.endsWith("AM")
        val examHint = if (isMiddle) "للفروض وشهادة المتوسط" else "للفروض والتحضير للبكالوريا"
        return listOf(
            Triple(cUid, "السلام عليكم خاوتي تاع $labelAr! دخلتو تراجعو اليوم ولا مزال؟ 😅", 0),
            Triple(aUid, "وعليكم السلام! رانا هنا نحلو تمارين $examHint، كل يوم شوية باش ما يتراكمش علينا.", 1),
            Triple(bUid, "صحيت! أهم حاجة الاستمرارية، ساعة مركزة كل يوم دير المعجزات في المعدل.", 1),
            Triple(cUid, "شكون جرب طريقة 'كراس الأخطاء' اللي هدرو عليها في المنشورات العامة؟", 0),
            Triple(aUid, "أنا بديتها الأسبوع اللي فات، كل غلطة في الفرض نكتبها مع التصحيح والحمد لله ما نعاودهاش!", 1),
            Triple(tUid, "مبادرة ممتازة في $labelAr! المراجعة الذكية للأخطاء ترفع العلامات بأسرع وقت.", 1),
            Triple(bUid, "شيخ، واش هو أحسن تقسيم وقت بين الحفظ والفهم في هاذ الفصل؟", 0),
            Triple(tUid, "الصباح الباكر للحفظ والفهم اللغوي، والمساء لحل تمارين الرياضيات والعلوم والتطبيقات.", 1),
            Triple(cUid, "يعطيك الصحة أستاذ، نطبقوها من غدوة إن شاء الله 🙏", 1),
            Triple(aUid, "خاوتي لي يحتاج ملخص درس اليوم راني حطيتو في المنشورات، طلعو عليه!", 0),
            Triple(bUid, "بارك الله فيك، دوكا نضرب عليه طلة ونحفظو في المفضلة ⭐", 1),
            Triple(t2Uid, "تذكير مهم لتلاميذ $labelAr: لا تنسوا كتابة الوحدات والتبرير الكامل في أوراق الإجابة.", 0),
            Triple(cUid, "ملاحظة في وقتها أستاذ، ساعات تضيع نصف نقطة غير على جال الوحدة أو التعليل.", 1),
            Triple(aUid, "رانا متعاونين بين كل الولايات في الجزائر، مرحبا بأي سؤال هنا 🇩🇿", 0),
            Triple(bUid, "ربي يوفقنا كامل ويفرح والدينا بأحسن المعدلات هاذ العام 🤲", 1),
            Triple(tUid, "بالتوفيق أبنائي، أنا متواجد هنا للإجابة على كل استفساراتكم المنهجية!", 1)
        )
    }

    private fun participantsForCohort(cohortId: String): List<String> = when {
        cohortId == "3AS_SCI" -> listOf("dz_comm_01", "dz_comm_02", "dz_comm_25", "dz_comm_16", "dz_comm_17")
        cohortId == "3AS_MATH" -> listOf("dz_comm_03", "dz_comm_29", "dz_comm_09", "dz_comm_15", "dz_comm_16")
        cohortId == "3AS_TECH" -> listOf("dz_comm_04", "dz_comm_27", "dz_comm_31", "dz_comm_39", "dz_comm_15")
        cohortId == "3AS_GEST" -> listOf("dz_comm_05", "dz_comm_28", "dz_comm_32", "dz_comm_23", "dz_comm_15")
        cohortId == "3AS_PHILO" -> listOf("dz_comm_06", "dz_comm_30", "dz_comm_36", "dz_comm_19", "dz_comm_37")
        cohortId == "3AS_LANG" -> listOf("dz_comm_07", "dz_comm_26", "dz_comm_34", "dz_comm_20", "dz_comm_37")
        cohortId == "2AS_SCI" -> listOf("dz_comm_08", "dz_comm_01", "dz_comm_25", "dz_comm_17", "dz_comm_16")
        cohortId == "2AS_MATH" -> listOf("dz_comm_09", "dz_comm_03", "dz_comm_29", "dz_comm_15", "dz_comm_16")
        cohortId == "2AS_TECH" -> listOf("dz_comm_31", "dz_comm_04", "dz_comm_27", "dz_comm_39", "dz_comm_15")
        cohortId == "2AS_GEST" -> listOf("dz_comm_32", "dz_comm_05", "dz_comm_28", "dz_comm_23", "dz_comm_15")
        cohortId == "2AS_PHILO" -> listOf("dz_comm_36", "dz_comm_06", "dz_comm_30", "dz_comm_19", "dz_comm_37")
        cohortId == "2AS_LANG" -> listOf("dz_comm_34", "dz_comm_07", "dz_comm_26", "dz_comm_20", "dz_comm_41")
        cohortId == "1AS_SCI" -> listOf("dz_comm_10", "dz_comm_08", "dz_comm_35", "dz_comm_38", "dz_comm_15")
        cohortId == "1AS_LIT" -> listOf("dz_comm_11", "dz_comm_06", "dz_comm_36", "dz_comm_18", "dz_comm_41")
        cohortId == "4AM" -> listOf("dz_comm_12", "dz_comm_33", "dz_comm_13", "dz_comm_24", "dz_comm_40")
        cohortId == "3AM" -> listOf("dz_comm_13", "dz_comm_12", "dz_comm_33", "dz_comm_24", "dz_comm_40")
        cohortId == "2AM" -> listOf("dz_comm_14", "dz_comm_13", "dz_comm_35", "dz_comm_18", "dz_comm_24")
        else -> listOf("dz_comm_35", "dz_comm_14", "dz_comm_13", "dz_comm_24", "dz_comm_18")
    }

    // Adds messages _7.._22 (16 more messages) per cohort -> 22 messages total in ALL 18 cohorts!
    val cohortMessages: List<SeedChatMessageSpec> = buildList {
        AlgerianData.allChatCohorts.forEach { cohort ->
            val p = participantsForCohort(cohort.id)
            val batch = cohortExtraBatch(cohort.id, cohort.labelAr, p[0], p[1], p[2], p[3], p[4])
            val idPrefix = "dz_msg_${cohort.id}"
            batch.forEachIndexed { idx, (authorUid, text, replyBack) ->
                val msgNum = 7 + idx
                val msgId = "${idPrefix}_$msgNum"
                val replySpec = if (replyBack > 0 && idx - replyBack >= 0) {
                    val target = batch[idx - replyBack]
                    Triple("${idPrefix}_${msgNum - replyBack}", target.first, target.second.take(80))
                } else {
                    Triple("", "", "")
                }
                val reactor = p[(idx + 1) % p.size]
                val reactor2 = p[(idx + 3) % p.size]
                val reactions = if (idx % 2 == 0) {
                    mapOf(reactor to "👍", reactor2 to "❤️")
                } else {
                    mapOf(reactor to "🔥")
                }
                add(
                    SeedChatMessageSpec(
                        id = msgId,
                        cohortId = cohort.id,
                        authorUid = authorUid,
                        content = text,
                        replyToId = replySpec.first,
                        replyToAuthorUid = replySpec.second,
                        replyToPreview = replySpec.third,
                        reactions = reactions
                    )
                )
            }
        }
    }

    private fun teacherTripleForSubject(subject: String): Triple<String, String, String> = when {
        subject.contains("رياضيات") -> Triple("dz_comm_15", "dz_comm_24", "dz_comm_38")
        subject.contains("فيزياء") -> Triple("dz_comm_16", "dz_comm_40", "dz_comm_39")
        subject.contains("علوم طبيعية") -> Triple("dz_comm_17", "dz_comm_40", "dz_comm_22")
        subject.contains("لغة عربية") -> Triple("dz_comm_18", "dz_comm_37", "dz_comm_19")
        subject.contains("فلسفة") -> Triple("dz_comm_19", "dz_comm_37", "dz_comm_42")
        subject.contains("لغات") -> Triple("dz_comm_20", "dz_comm_41", "dz_comm_37")
        subject.contains("تاريخ") -> Triple("dz_comm_21", "dz_comm_42", "dz_comm_22")
        subject.contains("إسلامية") -> Triple("dz_comm_22", "dz_comm_18", "dz_comm_42")
        subject.contains("تسيير") -> Triple("dz_comm_23", "dz_comm_15", "dz_comm_42")
        subject.contains("هندسة") -> Triple("dz_comm_39", "dz_comm_16", "dz_comm_15")
        else -> Triple("dz_comm_38", "dz_comm_15", "dz_comm_16")
    }

    // Adds messages _4.._21 (18 more messages) to EVERY teacher group -> 21 messages total per group!
    val teacherGroupMessages: List<SeedChatMessageSpec> = buildList {
        AlgerianData.subjects.forEach { subject ->
            val (t1, t2, t3) = teacherTripleForSubject(subject)
            listOf("CEM" to "التعليم المتوسط", "SEC" to "التعليم الثانوي").forEach { (cycleCode, cycleLabel) ->
                val groupId = "TG_${AlgerianData.subjectAsciiCode(subject)}_$cycleCode"
                val script: List<Pair<String, String>> = listOf(
                    t2 to "أستاذ، هل لديكم مقترح لوضعية إدماجية جديدة في $subject لطور $cycleLabel؟",
                    t1 to "نعم، ركزت هذا الفصل على دمج الجانب التطبيقي اليومي مع المكتسبات القبلية للوحدة.",
                    t3 to "فكرة رائعة! التلميذ يتفاعل أكثر عندما يرى أثر المادة في الحياة الواقعية.",
                    t2 to "لاحظت أيضاً تحسن مستوى التلاميذ في $subject بعد نشر الملخصات المختصرة في المنصة.",
                    t1 to "صحيح، كثير من التلاميذ من ولايات الجنوب والهضاب استفادوا من الشروحات المبسطة هنا.",
                    t3 to "ما هي الملاحظة الأكثر تكراراً أثناء تصحيح الفرض الأول لديكم في $cycleLabel؟",
                    t2 to "التسرع وعدم قراءة السؤال كاملاً، بالإضافة إلى نسيان خطوات المنهجية والتعليل.",
                    t1 to "لذلك نوصي دائماً بتخصيص 5 دقائق في الحصة لقراءة الأسئلة وتحليل الكلمات المفتاحية.",
                    t3 to "هل ننسق موضوع فرض تجريبي مشترك بين الأساتذة لتلاميذ $subject؟",
                    t1 to "موافق تماماً! سأشارككم جدول الأهداف والأخطاء الشائعة غداً إن شاء الله.",
                    t2 to "ممتاز، سأعدّ قائمة التمارين المتدرجة من السهل إلى الصعب لدعم الفروق الفردية.",
                    t3 to "لا ننسَ أيضاً توجيه التلاميذ الأقل مستوى بتمارين دعم بسيطة لبناء الثقة.",
                    t1 to "نعم، تشجيع المتعثر وتصويب خطئه بلطف يغير مساره الدراسي بالكامل.",
                    t2 to "شكراً زملائي على هذه الروح التربوية العالية في مجموعة أساتذة $subject ($cycleLabel) 🙏",
                    t3 to "هل هناك تعديل في توقيت المراجعة الجماعية الأسبوعية في غرف الأساتذة؟",
                    t1 to "نحافظ على موعد الجمعة مساءً كالمعتاد حتى يناسب جميع الولايات 🇩🇿",
                    t2 to "تم التسجيل، سنكون في الموعد مع التلاميذ بإذن الله.",
                    t3 to "بارك الله في جهودكم جميعاً، معاً نحو موسم دراسي متميز ومثمر."
                )
                script.forEachIndexed { idx, (author, content) ->
                    val num = 4 + idx
                    val msgId = "dz_tg_${groupId}_$num"
                    val prevId = if (idx > 0 && idx % 3 == 1) "dz_tg_${groupId}_${num - 1}" else ""
                    val prevAuthor = if (prevId.isNotBlank()) script[idx - 1].first else ""
                    val prevText = if (prevId.isNotBlank()) script[idx - 1].second.take(80) else ""
                    val reactor = if (author == t1) t2 else t1
                    add(
                        SeedChatMessageSpec(
                            id = msgId,
                            cohortId = groupId,
                            authorUid = author,
                            content = content,
                            replyToId = prevId,
                            replyToAuthorUid = prevAuthor,
                            replyToPreview = prevText,
                            reactions = mapOf(reactor to if (idx % 2 == 0) "👍" else "❤️")
                        )
                    )
                }
            }
        }
    }
}
