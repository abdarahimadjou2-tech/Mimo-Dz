package com.example.data

import com.example.model.AlgerianData

object CommunityChatsSeedData {

    private data class DarjaTopic(
        val opener: String,
        val reply1: String,
        val question2: String,
        val answer2: String,
        val studentNote: String,
        val teacherTip: String,
        val studentA: String,
        val studentB: String,
        val studentC: String,
        val teacherUid: String
    )

    private val cohortTopics: Map<String, DarjaTopic> = mapOf(
        "3AS_SCI" to DarjaTopic(
            opener = "السلام عليكم خاوتي تاع علوم تجريبية! واش راكم مع مراجعة الدوال الأسية والفيزياء؟",
            reply1 = "وعليكم السلام أمين! والله الحمد لله رانا نجاهدو، البارح كملت سلسلة الميكانيك وطاحتلي فكرة واعرة.",
            question2 = "صح خويا، في تمارين السقوط الشاقولي وقتاش نهملو دافعة أرخميدس؟",
            answer2 = "إذا قالك في نص التمرين الكتلة الحجمية للهواء مهملة أمام الجسم أو عطاك حجم صغير بزاف، نعتبر السقوط حرّ! ربي يوفقنا.",
            studentNote = "راني بديت نلخص وحدة تركيب البروتين، لي خصو مخطط يكتب هنا برك 🙌",
            teacherTip = "بالتوفيق أبنائي في شعبة علوم تجريبية! ركزوا على منهجية الإجابة في العلوم والفيزياء، كل خطوة عليها تنقيط في الباك.",
            studentA = "dz_comm_01", studentB = "dz_comm_02", studentC = "dz_comm_08", teacherUid = "dz_comm_16"
        ),
        "3AS_MATH" to DarjaTopic(
            opener = "أهلين خاوتي الماتيلام 📐 شكون بدأ يحل مواضيع الباك في الأعداد المركبة والموافقات؟",
            reply1 = "أهلاً يوسف! أنا اليوم برك كملت موضوع 2021، التحويلات النقطية والدوران جاوني شابين بزاف.",
            question2 = "خويا سؤال سريع: في القسمة في Z، وقتاش نستعملو مبرهنة بيزو مباشرة؟",
            answer2 = "كي تشوف PGCD(a,b)=1 ويطلبك تثبت وجود ثنائية (u,v) تحقق au+bv=1! تكتبها في سطرين.",
            studentNote = "ما تنساوش القوى الصحيحة للعدد التخيلي i²=-1 تاني، يربحونا وقت كبير.",
            teacherTip = "أحسنتم شباب الرياضيات! نظموا أوراق المحاولات قبل البدء بالبرهان في البكالوريا، التنظيم نصف الحل.",
            studentA = "dz_comm_03", studentB = "dz_comm_09", studentC = "dz_comm_01", teacherUid = "dz_comm_15"
        ),
        "3AS_TECH" to DarjaTopic(
            opener = "سلام صحاب التقني الرياضي ⚡ واش راكم مع الهندسة والميكانيك والكهرباء؟",
            reply1 = "وعليكم السلام مريم! رانا غارقين في العدّادات والقلابات بصح بدات تتضح الأمور.",
            question2 = "شكون عندو ملخص مليح تاع عزم العطالة والانحناء البسيط؟",
            answer2 = "هاني حطيت ملخص منشور في شعبتنا دوكا، شوفيه راهو فيه القوانين بالوحدات!",
            studentNote = "يعطيك الصحة، المادة هاذي معاملها 6 لازم نضمنوها فوق 16 بإذن الله.",
            teacherTip = "تلاميذ التقني الرياضي: راجعوا جيداً تحويل الوحدات في الفيزياء والتكنولوجيا، بالتوفيق للجميع!",
            studentA = "dz_comm_04", studentB = "dz_comm_03", studentC = "dz_comm_01", teacherUid = "dz_comm_16"
        ),
        "3AS_GEST" to DarjaTopic(
            opener = "صباح النور صحاب تسيير واقتصاد 📊 كيفاش راهي المحاسبة معاكم هاذ السمانة؟",
            reply1 = "أهلاً أنيس! والله الاهتلاكات والمؤونات ولات تجيني ساهلة بعد ما حليت 4 تمارين ورا بعض.",
            question2 = "في جدول حساب النتائج حسب الطبيعة، مجموع الحسابات 60-61-62 يعطينا الاستهلاكات؟",
            answer2 = "إيه نعم! والفرق بين الإنتاج (70..74) والاستهلاكات (60..62) هو القيمة المضافة للاستغلال مباشرة.",
            studentNote = "ربي يبارك فيك، نركزو تاني على الميزانية الوظيفية والاحتمالات.",
            teacherTip = "ممتاز يا تلاميذ التسيير! تدربوا دائماً على الآلة الحاسبة ومراجعة الحساب مرتين في أعمال نهاية السنة.",
            studentA = "dz_comm_05", studentB = "dz_comm_01", studentC = "dz_comm_02", teacherUid = "dz_comm_23"
        ),
        "3AS_PHILO" to DarjaTopic(
            opener = "السلام عليكم صحاب آداب وفلسفة 📚 شحال حفظتو مقالة لحد الآن؟",
            reply1 = "وعليكم السلام لينة! أنا نفهم الفكرة والأقوال الفلسفية ونبني المقال بأسلوب شخصي، خير من الحفظ الحرفي.",
            question2 = "صح! بصح في الاستقصاء بالوضع، كيفاش نديرو إبطال أطروحة الخصوم؟",
            answer2 = "تفندها بنقد منطقي وتبين بلي النظرية العكسية أهملت جانب مهم من المشكلة، بلا ما تطول بزاف.",
            studentNote = "يعطيك الصحة، وتاني الشعر المهجري والمديح ساهلين في الأدب العربي!",
            teacherTip = "أحسنتم! تذكروا أن الفلسفة فهم وحجاج قبل كل شيء، استشهدوا بأقوال دقيقة ومفسرة.",
            studentA = "dz_comm_06", studentB = "dz_comm_11", studentC = "dz_comm_07", teacherUid = "dz_comm_19"
        ),
        "3AS_LANG" to DarjaTopic(
            opener = "مرحباً صحاب اللغات الأجنبية 🌍! كيفاش راكم مع الإسبانية والألمانية والإنجليزية؟",
            reply1 = "أهلاً مهدي! رانا نحفظو المصطلحات تاع الحضارات القديمة والأخلاق في العمل.",
            question2 = "شكون يعرف قاعدة Reported Speech كي يكون فعل القول في الماضي؟",
            answer2 = "ترجع الزمن خطوة للوراء: Present -> Past، Past -> Past Perfect، و will تولي would!",
            studentNote = "هايلة! وما ننساوش نكتبو فقرة كل يومين باش يدنا تسرح في التعبير.",
            teacherTip = "برافو تلاميذ اللغات! القراءة اليومية لفقرات قصيرة تحسن مستواكم في كل اللغات بسرعة.",
            studentA = "dz_comm_07", studentB = "dz_comm_06", studentC = "dz_comm_02", teacherUid = "dz_comm_20"
        ),
        "2AS_SCI" to DarjaTopic(
            opener = "سلام أصحاب 2AS علوم تجريبية ✨ واش راكم مع الاشتقاقية والفيزياء؟",
            reply1 = "وعليكم السلام نور الهدى! الحمد لله رانا نحاولو نبنيو قاعدة صحيحة للباك من دوك.",
            question2 = "في حساب معادلة المماس عند x0، نكتبو y = f'(x0)(x - x0) + f(x0) صح؟",
            answer2 = "نعم صحيح 100%! وتأكدي دائماً من حساب العدد المشتق f'(x0) صحيح.",
            studentNote = "يعطيك الصحة بلال، رانا متعاونين في بجاية وعنابة 💪",
            teacherTip = "مواصلة موفقة لتلاميذ الثانية ثانوي! اجتهدوا في الدوال والنقل العصبي فهي أساس السنة النهائية.",
            studentA = "dz_comm_08", studentB = "dz_comm_09", studentC = "dz_comm_10", teacherUid = "dz_comm_17"
        ),
        "2AS_MATH" to DarjaTopic(
            opener = "أهلاً صحاب 2AS رياضيات 📘 كاش أفكار في المرجح والزوايا الموجهة؟",
            reply1 = "أهلاً بلال! رانا نحلو تمارين الهندسة التحليلية والمرجح في المستوي.",
            question2 = "إذا كان مجموع المعاملات معدوم، الشعاع αMA + βMB يكون مستقل عن M صح؟",
            answer2 = "إيه ثابت يساوي αBA أو حسب النقط، وما نقدرش نعرف مرجح أصلاً كي يكون المجموع صفر!",
            studentNote = "هايل التركيز تاعكم خاوتي، نكملو هكذا!",
            teacherTip = "شعبة الرياضيات في 2AS تحتاج حبّ التحدي وحل مسائل متنوعة، بالتوفيق!",
            studentA = "dz_comm_09", studentB = "dz_comm_08", studentC = "dz_comm_03", teacherUid = "dz_comm_15"
        ),
        "2AS_TECH" to DarjaTopic(
            opener = "سلام تلاميذ 2AS تقني رياضي! واش دارت فيكم التكنولوجيا والناقلية؟",
            reply1 = "أهلاً! الحمد لله الرسم الصناعي والناقلية الكهربائية بدينا نتعودو عليهم.",
            question2 = "في جدول الناقلية الشاردية، كيفاش نحولو التركيز لـ mol/m³؟",
            answer2 = "تضرب القيمة بالمول/لتر في 1000 مباشرة! ساهلة.",
            studentNote = "صحيت، هاذي الغلطة لي تطيّح النص تاع القسم في الفرض.",
            teacherTip = "أحرصوا على دقة الوحدات والرسم النظيف في جميع فروض التقني الرياضي.",
            studentA = "dz_comm_04", studentB = "dz_comm_09", studentC = "dz_comm_08", teacherUid = "dz_comm_16"
        ),
        "2AS_GEST" to DarjaTopic(
            opener = "سلام أصحاب 2AS تسيير واقتصاد! كيفاش جاتكم المحاسبة والميزانية لأول مرة؟",
            reply1 = "في الأول تبان غريبة، بصح غير تفهم الأصول والخصوم والمدين والدائن تولي ممتعة بزاف!",
            question2 = "المشتريات والمخزونات تدخل في الصنف 3 صح؟",
            answer2 = "نعم الصنف 3 للمخزونات، والصنف 4 لحسابات الغير كيما الزبائن والموردين.",
            studentNote = "التنظيم في الحسابات يخليك تحب المادة هاذي.",
            teacherTip = "تلاميذ 2AS تسيير: احفظوا المدونة الرئيسية للأصناف من 1 إلى 7 منذ البداية لتسهيل المحاسبة.",
            studentA = "dz_comm_05", studentB = "dz_comm_10", studentC = "dz_comm_11", teacherUid = "dz_comm_23"
        ),
        "2AS_PHILO" to DarjaTopic(
            opener = "أهلاً صحاب 2AS آداب وفلسفة 📖 واش رايكم في أول دروس الفلسفة؟",
            reply1 = "والله مادة جديدة بصح تخليك تفكر بعمق وتناقش الأفكار بأسلوب راقي.",
            question2 = "ما هو الفرق بين الشك المنهجي عند ديكارت والشك المذهبي؟",
            answer2 = "الشك المنهجي وسيلة للوصول إلى اليقين، أما المذهبي فهو غاية في حد ذاته!",
            studentNote = "شرح مختصر ومفيد بزاف، يعطيك الصحة!",
            teacherTip = "تلاميذ 2AS آداب وفلسفة: اقرأوا النصوص الفلسفية بتأنٍ ودوّنوا المصطلحات الجديدة.",
            studentA = "dz_comm_06", studentB = "dz_comm_11", studentC = "dz_comm_07", teacherUid = "dz_comm_19"
        ),
        "2AS_LANG" to DarjaTopic(
            opener = "مرحباً صحاب 2AS لغات أجنبية! كيفاش راكم تتأقلمو مع اللغة الثالثة؟",
            reply1 = "بدينا بشوية بالتحية والأفعال الأساسية، ومع الممارسة يومياً بدينا نفهمو الجمل.",
            question2 = "أحسن طريقة لحفظ تصريف الأفعال الشاذة في الإنجليزية؟",
            answer2 = "تجمعهم في مجموعات متشابهة في النطق كيما sing/sang/sung، يترسخو في نهار واحد!",
            studentNote = "فكرة واعرة، راح نجربها الليلة إن شاء الله.",
            teacherTip = "استمعوا كثيراً للنطق الصحيح ولا تخجلوا من التحدث باللغات الأجنبية يومياً.",
            studentA = "dz_comm_07", studentB = "dz_comm_06", studentC = "dz_comm_10", teacherUid = "dz_comm_20"
        ),
        "1AS_SCI" to DarjaTopic(
            opener = "سلام صحاب البروميار أني علوم وتكنولوجيا! كيفاش جاكم الانتقال للثانوي؟",
            reply1 = "أهلاً شيماء! الجو في الليسي هايل بصح لازم نوجدو رواحنا مليح من الفرض الأول.",
            question2 = "شكون فهم درس القيمة المطلقة والمسافة والمجال في الرياضيات؟",
            answer2 = "ساهلة: |x - c| هي المسافة بين x و c! ارسم مستقيم عددي تتحل وحدها.",
            studentNote = "رسم المستقيم العددي صح يوضح كلش، بارك الله فيك.",
            teacherTip = "مرحباً بتلاميذ السنة الأولى ثانوي! نظموا وقتكم من الأسبوع الأول وواظبوا على حل التمارين.",
            studentA = "dz_comm_10", studentB = "dz_comm_08", studentC = "dz_comm_09", teacherUid = "dz_comm_15"
        ),
        "1AS_LIT" to DarjaTopic(
            opener = "أهلين خاوتي تاع 1AS جذع مشترك آداب 🌴 واش راكم مع الأدب والتاريخ؟",
            reply1 = "أهلاً زكريا! رانا نقراو شعر الفروسية والكرم في العصر الجاهلي، نصوص شابة بزاف.",
            question2 = "كيفاش نخرجو نمط النص والحجج في البناء الفكري؟",
            answer2 = "شوفو الأفعال والمؤشرات: إذا فيها أمر ونهي راهو إيعازي/توجيهي، وإذا فيه أسباب ونتائج راهو تفسيري أو حجاجي.",
            studentNote = "يعطيك الصحة، شرح مبسط بزاف!",
            teacherTip = "بداية موفقة لأدبيي السنة الأولى ثانوي! اهتموا بالرصيد اللغوي والمطالعة المستمرة.",
            studentA = "dz_comm_11", studentB = "dz_comm_06", studentC = "dz_comm_10", teacherUid = "dz_comm_18"
        ),
        "4AM" to DarjaTopic(
            opener = "السلام عليكم أبطال البيام 4AM 🎓! شكون راهو يراجع معانا للفروض و BEM؟",
            reply1 = "وعليكم السلام إيناس! رانا هنا بقوة من ورقلة وسطيف وكل الولايات 🇩🇿",
            question2 = "خاوتي، في الرياضيات متطابقات شهيرة: (a-b)² تساوي a² - 2ab + b² صح؟",
            answer2 = "إيه نعم، ديما تخلط للناس في إشارة +b²، مليح لي راجعتيها!",
            studentNote = "هدفنا نجيبو البيام بامتياز ونفرحو والدينا إن شاء الله ❤️",
            teacherTip = "أبطال الرابعة متوسط: الحل اليومي لتمرين رياضيات وتمارين عربية يضمن لكم التفوق في شهادة BEM!",
            studentA = "dz_comm_12", studentB = "dz_comm_13", studentC = "dz_comm_10", teacherUid = "dz_comm_24"
        ),
        "3AM" to DarjaTopic(
            opener = "سلام خاوتي تاع 3AM! واش راكم مع الكسور وموازنة المعادلات؟",
            reply1 = "أهلاً رياض! الحمد لله، غير الرياضيات لي تحب تركيز كبير في الأعداد الناطقة.",
            question2 = "كي نقسمو كسر على كسر، نضربو الأول في مقلوب الثاني صح؟",
            answer2 = "بالضبط! (a/b) ÷ (c/d) = (a/b) × (d/c). ما تغلطش خلاص!",
            studentNote = "يعطيك الصحة، دوك نكمل سلسلة التمارين.",
            teacherTip = "تلاميذ الثالثة متوسط: السنة القادمة هي BEM، اجعلوا هذا العام سنة التأسيس القوي!",
            studentA = "dz_comm_13", studentB = "dz_comm_12", studentC = "dz_comm_14", teacherUid = "dz_comm_24"
        ),
        "2AM" to DarjaTopic(
            opener = "أهلاً تلاميذ الثانية متوسط 2AM 📖 كيفاش راكم مع الدروس الجديدة؟",
            reply1 = "أهلاً هبة! كلش راهو ساهل وممتع، اليوم قرينا التناظر المركزي والمدور.",
            question2 = "كيفاش نرسمو نظيرة قطعة مستقيم بالنسبة لنقطة O؟",
            answer2 = "نرسمو نظيري طرفي القطعة بالنسبة للنقطة O بحيث O تكون منتصف كل منهما، ونوصلو بيناتهم!",
            studentNote = "بسيطة بالمسطرة والمدور، يعطيك الصحة!",
            teacherTip = "بارك الله فيكم أبنائي في 2AM! حافظوا على نظافة الكراس والتركيز في القسم.",
            studentA = "dz_comm_14", studentB = "dz_comm_13", studentC = "dz_comm_12", teacherUid = "dz_comm_18"
        ),
        "1AM" to DarjaTopic(
            opener = "مرحباً بجدد المتوسط 1AM! كيفاش جاكم الطور المتوسط والأساتذة الجدد؟",
            reply1 = "في الأول كنا خايفين شوية، بصح دوك تعودنا وولينا نعرفو كل أستاذ ومادته!",
            question2 = "واش أهم حاجة نركزو عليها في الرياضيات الأولى متوسط؟",
            answer2 = "جدول الضرب والأعداد العشرية ورسم المستقيمات المتعامدة والمتوازية بدقة.",
            studentNote = "إن شاء الله نجيبو معدلات ملاح كامل في الفصل الأول 🌟",
            teacherTip = "أهلاً بأصغر أبطالنا في MIMO DZ! نظموا محفظتكم وراجعوا دروسكم يومياً ولو لنصف ساعة.",
            studentA = "dz_comm_14", studentB = "dz_comm_13", studentC = "dz_comm_12", teacherUid = "dz_comm_24"
        )
    )

    val cohortMessages: List<SeedChatMessageSpec> = buildList {
        AlgerianData.allChatCohorts.forEach { cohort ->
            val topic = cohortTopics[cohort.id] ?: cohortTopics.getValue("3AS_SCI")
            val idPrefix = "dz_msg_${cohort.id}"
            val m1Id = "${idPrefix}_1"
            val m2Id = "${idPrefix}_2"
            val m3Id = "${idPrefix}_3"
            val m4Id = "${idPrefix}_4"
            val m5Id = "${idPrefix}_5"
            val m6Id = "${idPrefix}_6"

            val aName = CommunitySeedPersonas.byUid[topic.studentA]?.fullName ?: "تلميذ"
            val bName = CommunitySeedPersonas.byUid[topic.studentB]?.fullName ?: "تلميذ"

            add(
                SeedChatMessageSpec(
                    id = m1Id,
                    cohortId = cohort.id,
                    authorUid = topic.studentA,
                    content = topic.opener,
                    reactions = mapOf(topic.studentB to "👋", topic.teacherUid to "❤️")
                )
            )
            add(
                SeedChatMessageSpec(
                    id = m2Id,
                    cohortId = cohort.id,
                    authorUid = topic.studentB,
                    content = topic.reply1,
                    replyToId = m1Id,
                    replyToAuthorUid = topic.studentA,
                    replyToPreview = topic.opener.take(80),
                    reactions = mapOf(topic.studentA to "👍")
                )
            )
            add(
                SeedChatMessageSpec(
                    id = m3Id,
                    cohortId = cohort.id,
                    authorUid = topic.studentC,
                    content = topic.question2,
                    reactions = mapOf(topic.studentA to "🔥")
                )
            )
            add(
                SeedChatMessageSpec(
                    id = m4Id,
                    cohortId = cohort.id,
                    authorUid = topic.studentA,
                    content = topic.answer2,
                    replyToId = m3Id,
                    replyToAuthorUid = topic.studentC,
                    replyToPreview = topic.question2.take(80),
                    reactions = mapOf(topic.studentC to "❤️", topic.teacherUid to "👏")
                )
            )
            add(
                SeedChatMessageSpec(
                    id = m5Id,
                    cohortId = cohort.id,
                    authorUid = topic.studentB,
                    content = topic.studentNote,
                    reactions = mapOf(topic.studentC to "👍")
                )
            )
            add(
                SeedChatMessageSpec(
                    id = m6Id,
                    cohortId = cohort.id,
                    authorUid = topic.teacherUid,
                    content = topic.teacherTip,
                    replyToId = m5Id,
                    replyToAuthorUid = topic.studentB,
                    replyToPreview = topic.studentNote.take(80),
                    reactions = mapOf(topic.studentA to "❤️", topic.studentB to "🙏", topic.studentC to "🔥")
                )
            )
        }
    }

    private fun teacherLeadForSubject(subject: String): Pair<String, String> = when {
        subject.contains("رياضيات") -> "dz_comm_15" to "dz_comm_24"
        subject.contains("فيزياء") -> "dz_comm_16" to "dz_comm_15"
        subject.contains("علوم طبيعية") -> "dz_comm_17" to "dz_comm_16"
        subject.contains("لغة عربية") -> "dz_comm_18" to "dz_comm_19"
        subject.contains("فلسفة") -> "dz_comm_19" to "dz_comm_18"
        subject.contains("لغات") -> "dz_comm_20" to "dz_comm_18"
        subject.contains("تاريخ") -> "dz_comm_21" to "dz_comm_22"
        subject.contains("إسلامية") -> "dz_comm_22" to "dz_comm_18"
        subject.contains("تسيير") -> "dz_comm_23" to "dz_comm_15"
        subject.contains("هندسة") -> "dz_comm_16" to "dz_comm_15"
        else -> "dz_comm_15" to "dz_comm_16"
    }

    // Populate ALL 22 Teacher Subject Groups (11 subjects x 2 cycles: CEM & SEC)
    val teacherGroupMessages: List<SeedChatMessageSpec> = buildList {
        AlgerianData.subjects.forEach { subject ->
            val (leadUid, peerUid) = teacherLeadForSubject(subject)
            val leadName = CommunitySeedPersonas.byUid[leadUid]?.fullName ?: "أستاذ"
            listOf("CEM" to "التعليم المتوسط", "SEC" to "التعليم الثانوي").forEach { (cycleCode, cycleLabel) ->
                val groupId = "TG_${AlgerianData.subjectAsciiCode(subject)}_$cycleCode"
                val m1 = "dz_tg_${groupId}_1"
                val m2 = "dz_tg_${groupId}_2"
                val m3 = "dz_tg_${groupId}_3"
                val opener = "السلام عليكم زملائي أساتذة $subject ($cycleLabel)، كيف تسير وتيرة الدروس حسب التدرج السنوي في ولاياتكم؟"
                val reply = "وعليكم السلام أستاذ! نحن نسير وفق التدرج بشكل منتظم، ونركز حالياً على تحضير نماذج فروض شاملة لتثبيت المكتسبات."
                val closing = "بارك الله فيكم جميعاً على التعاون وتبادل الخبرات البيداغوجية لصالح تلاميذنا في كامل الجزائر 🇩🇿"
                add(
                    SeedChatMessageSpec(
                        id = m1,
                        cohortId = groupId,
                        authorUid = leadUid,
                        content = opener,
                        reactions = mapOf(peerUid to "👋")
                    )
                )
                add(
                    SeedChatMessageSpec(
                        id = m2,
                        cohortId = groupId,
                        authorUid = peerUid,
                        content = reply,
                        replyToId = m1,
                        replyToAuthorUid = leadUid,
                        replyToPreview = opener.take(80),
                        reactions = mapOf(leadUid to "👍")
                    )
                )
                add(
                    SeedChatMessageSpec(
                        id = m3,
                        cohortId = groupId,
                        authorUid = leadUid,
                        content = closing,
                        reactions = mapOf(peerUid to "❤️")
                    )
                )
            }
        }
    }
}
