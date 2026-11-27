package com.example.data

import com.example.model.UserRole

data class SeedPersona(
    val uid: String,
    val shortId: String,
    val firstName: String,
    val lastName: String,
    val role: UserRole,
    val wilayaCode: Int,
    val wilayaName: String,
    val level: String = "",
    val stream: String = "",
    val cycle: String = "",
    val subject: String = "",
    val cohortKey: String,
    val bio: String,
    val followersCount: Long,
    val followingCount: Long,
    val postsCount: Long
) {
    val fullName: String get() = "$firstName $lastName"
    val verifiedTeacher: Boolean get() = role == UserRole.TEACHER
}

data class SeedPostSpec(
    val id: String,
    val authorUid: String,
    val cohortKey: String,
    val wilayaCode: Int,
    val subjectTag: String,
    val title: String,
    val postType: String,
    val content: String,
    val likesCount: Long,
    val comment1AuthorUid: String,
    val comment1Text: String,
    val comment2AuthorUid: String,
    val comment2Text: String,
    val comment3AuthorUid: String = "",
    val comment3Text: String = ""
)

data class SeedChatMessageSpec(
    val id: String,
    val cohortId: String,
    val authorUid: String,
    val content: String,
    val replyToId: String = "",
    val replyToAuthorUid: String = "",
    val replyToPreview: String = "",
    val reactions: Map<String, String> = emptyMap()
)

data class SeedAnnouncementSpec(
    val id: String,
    val title: String,
    val message: String,
    val priority: String
)

object CommunitySeedPersonas {

    private fun s(
        uid: String,
        shortId: String,
        firstName: String,
        lastName: String,
        wilayaCode: Int,
        wilayaName: String,
        level: String,
        stream: String,
        cohortKey: String,
        bio: String,
        followers: Long,
        following: Long,
        posts: Long
    ) = SeedPersona(
        uid = uid, shortId = shortId, firstName = firstName, lastName = lastName,
        role = UserRole.STUDENT, wilayaCode = wilayaCode, wilayaName = wilayaName,
        level = level, stream = stream, cohortKey = cohortKey, bio = bio,
        followersCount = followers, followingCount = following, postsCount = posts
    )

    private fun t(
        uid: String,
        shortId: String,
        firstName: String,
        lastName: String,
        wilayaCode: Int,
        wilayaName: String,
        cycle: String,
        subject: String,
        cohortKey: String,
        bio: String,
        followers: Long,
        following: Long,
        posts: Long
    ) = SeedPersona(
        uid = uid, shortId = shortId, firstName = firstName, lastName = lastName,
        role = UserRole.TEACHER, wilayaCode = wilayaCode, wilayaName = wilayaName,
        cycle = cycle, subject = subject, cohortKey = cohortKey, bio = bio,
        followersCount = followers, followingCount = following, postsCount = posts
    )

    val personas: List<SeedPersona> = listOf(
        // v1 Students (dz_comm_01..14)
        s("dz_comm_01", "DZ-CM01", "أمين", "بن علي", 16, "16 الجزائر", "3AS", "علوم تجريبية", "3AS_SCI",
            "تلميذ بكالوريا علوم تجريبية، نحب نشارك ملخصات الرياضيات والفيزياء 🇩🇿", 342L, 85L, 12L),
        s("dz_comm_02", "DZ-CM02", "سيرين", "بوزيد", 31, "31 وهران", "3AS", "علوم تجريبية", "3AS_SCI",
            "وهران الباهية | هدفنا معدل 17 في الباك إن شاء الله ✨", 298L, 110L, 9L),
        s("dz_comm_03", "DZ-CM03", "يوسف", "منصوري", 25, "25 قسنطينة", "3AS", "رياضيات", "3AS_MATH",
            "شعبة رياضيات قسنطينة • نعاونو بعضانا في الأعداد المركبة والميكانيك 📐", 264L, 62L, 10L),
        s("dz_comm_04", "DZ-CM04", "مريم", "قادري", 19, "19 سطيف", "3AS", "تقني رياضي", "3AS_TECH",
            "تقني رياضي هندسة كهربائية • سطيف العالي ⚡", 219L, 74L, 8L),
        s("dz_comm_05", "DZ-CM05", "أنيس", "زروقي", 9, "09 البليدة", "3AS", "تسيير واقتصاد", "3AS_GEST",
            "تسيير واقتصاد | المحاسبة والاقتصاد لعبتنا 📊", 195L, 58L, 8L),
        s("dz_comm_06", "DZ-CM06", "لينة", "بلحاج", 5, "05 باتنة", "3AS", "آداب وفلسفة", "3AS_PHILO",
            "آداب وفلسفة • منهجية المقالات الجدلية والأدب العربي 📚", 231L, 91L, 9L),
        s("dz_comm_07", "DZ-CM07", "مهدي", "تومي", 15, "15 تيزي وزو", "3AS", "لغات أجنبية", "3AS_LANG",
            "لغات أجنبية (إنجليزية، فرنسية، إسبانية) • تيزي وزو 🌍", 187L, 66L, 7L),
        s("dz_comm_08", "DZ-CM08", "نور الهدى", "عيساوي", 6, "06 بجاية", "2AS", "علوم تجريبية", "2AS_SCI",
            "ثانية ثانوي علوم تجريبية | نبنيو أساس صحيح للباك من دوك 💪", 172L, 79L, 7L),
        s("dz_comm_09", "DZ-CM09", "بلال", "حمادي", 23, "23 عنابة", "2AS", "رياضيات", "2AS_MATH",
            "2AS رياضيات عنابة • المرجح والاشتقاقية والنهايات 📘", 149L, 50L, 6L),
        s("dz_comm_10", "DZ-CM10", "شيماء", "خالدي", 13, "13 تلمسان", "1AS", "جذع مشترك علوم وتكنولوجيا", "1AS_SCI",
            "أولى ثانوي جذع مشترك علوم | نتبادلو الفروض والملخصات ✨", 184L, 77L, 8L),
        s("dz_comm_11", "DZ-CM11", "زكريا", "مرزوق", 7, "07 بسكرة", "1AS", "جذع مشترك آداب", "1AS_LIT",
            "جذع مشترك آداب • بسكرة الزيبان 🌴", 127L, 48L, 6L),
        s("dz_comm_12", "DZ-CM12", "إيناس", "رحماني", 30, "30 ورقلة", "4AM", "", "4AM",
            "رابعة متوسط BEM | نراجعو مع بعض الدوال والمعادلات 🎓", 275L, 95L, 11L),
        s("dz_comm_13", "DZ-CM13", "رياض", "صحراوي", 18, "18 جيجل", "3AM", "", "3AM",
            "ثالثة متوسط • نحب الفيزياء والرياضيات ✏️", 136L, 44L, 6L),
        s("dz_comm_14", "DZ-CM14", "هبة الله", "بن عمر", 2, "02 الشلف", "2AM", "", "2AM",
            "ثانية متوسط • الشلف 📖", 114L, 39L, 5L),

        // v1 Teachers (dz_comm_15..24)
        t("dz_comm_15", "DZ-TC15", "أ. كمال", "حداد", 16, "16 الجزائر", "ثانوي", "رياضيات", "3AS_MATH",
            "أستاذ رياضيات بالتعليم الثانوي • خبرة 12 سنة في تحضير البكالوريا", 1420L, 34L, 18L),
        t("dz_comm_16", "DZ-TC16", "أ. سارة", "براهيمي", 31, "31 وهران", "ثانوي", "فيزياء", "3AS_SCI",
            "أستاذة علوم فيزيائية ثانوي • ملخصات الميكانيك والكهرباء والأحماض", 1280L, 29L, 15L),
        t("dz_comm_17", "DZ-TC17", "أ. توفيق", "بن موسى", 25, "25 قسنطينة", "ثانوي", "علوم طبيعية", "3AS_SCI",
            "أستاذ علوم الطبيعة والحياة • منهجية الإجابة العلمية الدقيقة للبكالوريا", 1190L, 25L, 14L),
        t("dz_comm_18", "DZ-TC18", "أ. نادية", "جاب الله", 19, "19 سطيف", "متوسط", "لغة عربية", "4AM",
            "أستاذة لغة عربية للتعليم المتوسط • مرافقة تلاميذ BEM في الإعراب والوضعية الإدماجية", 980L, 31L, 13L),
        t("dz_comm_19", "DZ-TC19", "أ. عبد الحق", "لعمري", 26, "26 المدية", "ثانوي", "فلسفة", "3AS_PHILO",
            "أستاذ فلسفة ثانوي • بناء المقال الجدلي والاستقصاء بالوضع خطوة بخطوة", 890L, 22L, 12L),
        t("dz_comm_20", "DZ-TC20", "أ. صبرينة", "مزياني", 15, "15 تيزي وزو", "ثانوي", "لغات أجنبية", "3AS_LANG",
            "أستاذة لغات أجنبية ثانوي • نصائح الفقرة والقواعد للباك والطور الثانوي", 845L, 24L, 11L),
        t("dz_comm_21", "DZ-TC21", "أ. رشيد", "قاسمي", 28, "28 المسيلة", "متوسط", "تاريخ وجغرافيا", "4AM",
            "أستاذ تاريخ وجغرافيا متوسط • خرائط ذهنية وتواريخ معلمية مبسطة", 760L, 19L, 10L),
        t("dz_comm_22", "DZ-TC22", "أ. إيمان", "بن يوسف", 47, "47 غرداية", "ثانوي", "علوم إسلامية", "3AS_SCI",
            "أستاذة علوم إسلامية ثانوي • تبسيط المقاصد والميراث والفوائد الشرعية", 930L, 27L, 11L),
        t("dz_comm_23", "DZ-TC23", "أ. مراد", "طالبي", 34, "34 برج بوعريريج", "ثانوي", "تسيير مالي واقتصاد", "3AS_GEST",
            "أستاذ تسيير محاسبي ومالي • تحضير شامل لتلاميذ التسيير والاقتصاد", 710L, 18L, 10L),
        t("dz_comm_24", "DZ-TC24", "أ. فتيحة", "عماري", 10, "10 البويرة", "متوسط", "رياضيات", "4AM",
            "أستاذة رياضيات متوسط • تبسيط الهندسة والحساب الحرفي من 1AM إلى 4AM", 1050L, 26L, 14L),

        // v2 Expanded Students across Algeria (dz_comm_25..36)
        s("dz_comm_25", "DZ-CM25", "ياسين", "بوعلام", 17, "17 الجلفة", "3AS", "علوم تجريبية", "3AS_SCI",
            "باك 2026 أحرار ونظاميين • الجلفة | نعاون خاوتي في المراجعة اليومية 🔥", 312L, 98L, 9L),
        s("dz_comm_26", "DZ-CM26", "ريم", "شريف", 21, "21 سكيكدة", "3AS", "لغات أجنبية", "3AS_LANG",
            "سكيكدة 🌊 | عاشقة الأدب واللغات الحية، هدفنا إمتياز في الباك", 246L, 84L, 7L),
        s("dz_comm_27", "DZ-CM27", "وليد", "بلقاسم", 27, "27 مستغانم", "3AS", "تقني رياضي", "3AS_TECH",
            "هندسة مدنية مستغانم 🏗️ | مخططات وتطبيقات الروافد والمقاومة", 208L, 71L, 7L),
        s("dz_comm_28", "DZ-CM28", "كنزة", "سعدي", 35, "35 بومرداس", "3AS", "تسيير واقتصاد", "3AS_GEST",
            "بومرداس • مراجعة شاملة في الاقتصاد والمناجمنت والقانون 📈", 224L, 69L, 8L),
        s("dz_comm_29", "DZ-CM29", "أيوب", "مرابطي", 39, "39 الوادي", "3AS", "رياضيات", "3AS_MATH",
            "وادي سوف 🌴 | تحديات في الحساب والتكامل والاحتمالات", 253L, 64L, 8L),
        s("dz_comm_30", "DZ-CM30", "ملاك", "دحماني", 42, "42 تيبازة", "3AS", "آداب وفلسفة", "3AS_PHILO",
            "تيبازة • تحضير البكالوريا في الفلسفة والتاريخ والأدب ✍️", 215L, 77L, 7L),
        s("dz_comm_31", "DZ-CM31", "آدم", "قريشي", 8, "08 بشار", "2AS", "تقني رياضي", "2AS_TECH",
            "ثانية ثانوي تقني رياضي بشار • الهندسة الميكانيكية والتكنولوجيا ⚙️", 164L, 53L, 6L),
        s("dz_comm_32", "DZ-CM32", "ياسمين", "بن داود", 22, "22 سيدي بلعباس", "2AS", "تسيير واقتصاد", "2AS_GEST",
            "2AS تسيير سيدي بلعباس • محاسبة ومصطلحات اقتصادية 💼", 158L, 61L, 5L),
        s("dz_comm_33", "DZ-CM33", "حمزة", "عمراني", 14, "14 تيارت", "4AM", "", "4AM",
            "رابعة متوسط تيارت | شعارنا النجاح في شهادة التعليم المتوسط 💪", 238L, 88L, 8L),
        s("dz_comm_34", "DZ-CM34", "سلمى", "بوزيان", 1, "01 أدرار", "2AS", "لغات أجنبية", "2AS_LANG",
            "أدرار الواحة 🌺 | ثانية ثانوي لغات: إنجليزية وإسبانية", 142L, 57L, 5L),
        s("dz_comm_35", "DZ-CM35", "أنس", "حجيمي", 43, "43 ميلة", "1AM", "", "1AM",
            "أولى متوسط ميلة • نحب العلوم والمعلوماتية والرياضيات 🎒", 118L, 42L, 5L),
        s("dz_comm_36", "DZ-CM36", "أسماء", "لكحل", 29, "29 معسكر", "2AS", "آداب وفلسفة", "2AS_PHILO",
            "معسكر • ثانية ثانوي آداب وفلسفة، نشارككم ملخصاتي اليومية 🌸", 167L, 63L, 6L),

        // v2 Expanded Verified Teachers (dz_comm_37..42)
        t("dz_comm_37", "DZ-TC37", "أ. ياسمين", "بن خليفة", 16, "16 الجزائر", "ثانوي", "لغة عربية", "3AS_PHILO",
            "أستاذة الأدب العربي للتعليم الثانوي • البناء الفكري واللغوي والتقويم النقدي", 1120L, 28L, 14L),
        t("dz_comm_38", "DZ-TC38", "أ. حسام", "لخضاري", 35, "35 بومرداس", "ثانوي", "معلوماتية", "1AS_SCI",
            "أستاذ إعلام آلي ومعلوماتية • الخوارزميات والبرمجة وتوجيه الشباب للتخصصات الرقمية", 940L, 33L, 12L),
        t("dz_comm_39", "DZ-TC39", "أ. بلال", "شرقي", 5, "05 باتنة", "ثانوي", "هندسة ميكانيكية / كهربائية / مدنية", "3AS_TECH",
            "أستاذ الهندسة الكهربائية والميكانيكية • مرافقة تلاميذ التقني الرياضي", 865L, 21L, 11L),
        t("dz_comm_40", "DZ-TC40", "أ. سامية", "موفق", 23, "23 عنابة", "متوسط", "فيزياء", "4AM",
            "أستاذة العلوم الفيزيائية متوسط • تجارب وبروتوكولات مخبرية مبسطة للبيام", 910L, 24L, 11L),
        t("dz_comm_41", "DZ-TC41", "أ. نبيل", "سالمي", 11, "11 تمنراست", "متوسط", "لغات أجنبية", "4AM",
            "أستاذ اللغة الإنجليزية والفرنسية متوسط • تطوير التعبير الكتابي من الصفر", 785L, 19L, 10L),
        t("dz_comm_42", "DZ-TC42", "أ. خديجة", "تواتي", 48, "48 غليزان", "ثانوي", "تاريخ وجغرافيا", "3AS_SCI",
            "أستاذة التاريخ والجغرافيا ثانوي • حفظ الخرائط والشخصيات والمصطلحات بذكاء", 1080L, 26L, 13L)
    )

    val byUid: Map<String, SeedPersona> = personas.associateBy { it.uid }

    val announcements: List<SeedAnnouncementSpec> = listOf(
        SeedAnnouncementSpec(
            id = "dz_ann_01",
            title = "مرحباً بكم في منصة MIMO DZ التعليمية 🇩🇿",
            message = "بالتوفيق لجميع تلاميذ المتوسط والثانوي وأساتذتنا الكرام! يمكنكم مشاركة الملخصات، طرح الأسئلة في شعبتكم، والتفاعل باحترام في الدردشات.",
            priority = "IMPORTANT"
        ),
        SeedAnnouncementSpec(
            id = "dz_ann_02",
            title = "تحضير شهادة التعليم المتوسط والبكالوريا",
            message = "استفيدوا من منشورات الأساتذة الموثقين وغرف المراجعة المباشرة، ولا تنسوا حفظ الملخصات المهمة في المفضلة للعودة إليها قبل الاختبارات.",
            priority = "NORMAL"
        ),
        SeedAnnouncementSpec(
            id = "dz_ann_03",
            title = "مساحة خاصة بأساتذة كل مادة ومستوى",
            message = "الأساتذة الأفاضل: تم تفعيل مجموعاتكم التخصصية حسب المادة والمستوى (متوسط / ثانوي) لتبادل التدرجات ونماذج الفروض.",
            priority = "NORMAL"
        ),
        SeedAnnouncementSpec(
            id = "dz_ann_04",
            title = "جديد: قسم المنشورات العامة للجميع 🌍",
            message = "يمكنكم الآن نشر النصائح المنهجية، جداول المراجعة، وتوجيهات الأساتذة في قسم المنشورات العامة ليراها كل التلاميذ والأساتذة عبر 58 ولاية!",
            priority = "IMPORTANT"
        ),
        SeedAnnouncementSpec(
            id = "dz_ann_05",
            title = "رفع حتى 4 صور مضغوطة في المنشور الواحد 📸",
            message = "أصبح بإمكانكم إرفاق حتى 4 صور للتمارين أو الملخصات في منشور واحد بضغط ذكي وخفيف جداً على الأنترنت، مع تصفح فوري وسريع.",
            priority = "NORMAL"
        )
    )
}
