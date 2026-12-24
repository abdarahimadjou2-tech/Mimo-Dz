package com.example.ui.screens.mimo_teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import java.util.Locale
import kotlin.math.roundToInt

private val HistGeoAmber = Color(0xFFB45309)
private val HistGeoAmberSoft = Color(0xFFFEF3C7)

private data class TimelineEventItem(
    val year: Int,
    val dateAr: String,
    val title: String,
    val track: String, // "العالم" أو "الجزائر"
    val detail: String,
    val hook: String
)

private val timelineEvents = listOf(
    TimelineEventItem(1945, "8 ماي 1945", "مجازر سطيف وقالمة وخراطة", "الجزائر", "استشهاد أكثر من 45 ألف جزائري وسقوط وهم النضال السياسي السلمي.", "بداية الوعي بالثورة المسلحة."),
    TimelineEventItem(1945, "24 أكتوبر 1945", "تأسيس هيئة الأمم المتحدة", "العالم", "بديل عصبة الأمم لحفظ السلم والأمن الدوليين.", "انطلاقة النظام الدولي بعد الحرب."),
    TimelineEventItem(1947, "15 فيفري 1947", "تأسيس المنظمة الخاصة (OS)", "الجزائر", "جناح سري بقيادة محمد بلوزداد للتحضير للعمل المسلح.", "الخطوة العملية قبل 1 نوفمبر."),
    TimelineEventItem(1947, "12 مارس 1947", "مبدأ ترومان", "العالم", "400 مليون دولار لليونان وتركيا لاحتواء الشيوعية.", "طلقة البداية للاستراتيجيات الأمريكية."),
    TimelineEventItem(1947, "5 جوان 1947", "مشروع مارشال", "العالم", "12.9 مليار دولار لإعادة إعمار أوروبا الغربية وربطها بالدولار.", "تذكر: ترومان مارس • مارشال جوان 47!"),
    TimelineEventItem(1947, "22 سبتمبر 1947", "مبدأ جدانوف", "العالم", "ردّ سوفياتي يقسم العالم لمعسكر شرقي ديمقراطي وغربي إمبريالي.", "أعقبه مكتب الكومنفورم في أكتوبر 47."),
    TimelineEventItem(1949, "25 جانفي 1949", "تأسيس مجلس الكوميكون", "العالم", "التكتل الاقتصادي للمعسكر الشرقي رداً على مشروع مارشال.", "الشتاء = اقتصاد شرقي!"),
    TimelineEventItem(1949, "4 أفريل 1949", "تأسيس حلف الناتو", "العالم", "حلف عسكري غربي في واشنطن بقيادة الو.م.أ.", "الربيع = عسكري غربي!"),
    TimelineEventItem(1953, "27 جويلية 1953", "هدنة بانمونجوم (كوريا)", "العالم", "نهاية الحرب الكورية وبقاء التقسيم عند خط عرض 38°.", "نفس سنة وفاة ستالين (مارس 53)."),
    TimelineEventItem(1954, "7 ماي 1954", "نصر ديان بيان فو (فيتنام)", "العالم", "هزيمة الجيش الفرنسي أمام الثوار الفيتناميين.", "دفعة معنوية قبل ثورتنا بـ 6 أشهر!"),
    TimelineEventItem(1954, "1 نوفمبر 1954", "اندلاع الثورة التحريرية المباركة", "الجزائر", "إصدار بيان أول نوفمبر وتفجير الثورة بقيادة FLN/ALN.", "اليوم الذي غيّر تاريخ الجزائر."),
    TimelineEventItem(1955, "18 أفريل 1955", "مؤتمر باندونغ (إندونيسيا)", "العالم", "انطلاقة التضامن الأفروآسيوي ومناهضة الاستعمار.", "الخطوبة قبل عرس بلغراد 61!"),
    TimelineEventItem(1955, "14 ماي 1955", "تأسيس حلف وارسو", "العالم", "ردّ سوفياتي عسكري موحد على الأحلاف الغربية.", "جاء بعد سياتو (54) وبغداد (فيفري 55)."),
    TimelineEventItem(1955, "20 أوت 1955", "هجومات الشمال القسنطيني", "الجزائر", "بقيادة زيغود يوسف لفك الحصار عن الأوراس وتدويل القضية.", "أول نوفمبر الثاني!"),
    TimelineEventItem(1956, "20 أوت 1956", "مؤتمر الصومام", "الجزائر", "تنظيم الثورة (CNRA + CCE + 6 ولايات تاريخية).", "20 أوت 55 ضربة • 20 أوت 56 تنظيم!"),
    TimelineEventItem(1956, "22 أكتوبر 1956", "القرصنة الجوية", "الجزائر", "اختطاف فرنسا لطائرة القادة الخمسة بين المغرب وتونس.", "أعقبتها إضراب الـ 8 أيام (جانفي 57)."),
    TimelineEventItem(1956, "29 أكتوبر 1956", "العدوان الثلاثي على مصر", "العالم", "بعد تأميم قناة السويس (26 جويلية)، أنذرت موسكو وواشنطن المعتدين.", "دور نادر للاتفاق السوفياتي–الأمريكي!"),
    TimelineEventItem(1958, "19 سبتمبر 1958", "تأسيس الحكومة المؤقتة GPRA", "الجزائر", "برئاسة فرحات عباس بالقاهرة لتعزيز الدبلوماسية الجزائرية.", "ردّت فرنسا بمشروعي أكتوبر 58."),
    TimelineEventItem(1958, "3 أكتوبر 1958", "مشروع قسنطينة", "الجزائر", "مشروع اقتصادي إغرائي لشارل ديغول لإبعاد الشعب عن الثورة.", "وتلاه سلم الشجعان في 23 أكتوبر 58."),
    TimelineEventItem(1960, "13 فيفري 1960", "تفجير رقان النووي", "الجزائر", "أول تجربة نووية فرنسية في الصحراء الجزائرية.", "جريمة بيئية وإنسانية تاريخية."),
    TimelineEventItem(1960, "11 ديسمبر 1960", "مظاهرات 11 ديسمبر", "الجزائر", "انتفاضة شعبية عارمة تؤكد تمسك الجزائريين بالاستقلال وجبهة التحرير.", "عجّلت بقبول فرنسا للمفاوضات."),
    TimelineEventItem(1961, "13 أوت 1961", "بناء جدار برلين", "العالم", "أزمة برلين الثانية ورمز الانقسام الأوروبي والألماني.", "سيبقى 28 سنة حتى 9 نوفمبر 1989."),
    TimelineEventItem(1961, "1 سبتمبر 1961", "مؤتمر بلغراد (عدم الانحياز)", "العالم", "التأسيس الرسمي لحركة عدم الانحياز ومبدأ الحياد الإيجابي.", "رباعي: تيتو، عبد الناصر، نهرو، سوكارنو."),
    TimelineEventItem(1961, "17 أكتوبر 1961", "مظاهرات باريس", "الجزائر", "قمع وحشي للمظاهرات السلمية للجالية الجزائرية في فرنسا.", "نقل صوت الثورة إلى قلب العاصمة الفرنسية."),
    TimelineEventItem(1962, "18 مارس 1962", "توقيع اتفاقيات إيفيان الثانية", "الجزائر", "إقرار وحدة التراب والصحراء ووقف إطلاق النار يوم 19 مارس.", "توقيع (18) → وقف النار (19)!"),
    TimelineEventItem(1962, "5 جويلية 1962", "استرجاع السيادة الوطنية", "الجزائر", "الاستقلال الرسمي للجزائر بعد استفتاء 1 جويلية (99.7%).", "نفس يوم دخول فرنسا سنة 1830!"),
    TimelineEventItem(1962, "أكتوبر 1962", "أزمة الصواريخ في كوبا", "العالم", "أخطر مواجهة في الحرب الباردة بين كينيدي وخروتشوف.", "أثمرت الخط الهاتفي الأحمر (20 جوان 1963)."),
    TimelineEventItem(1971, "24 فيفري 1971", "تأميم المحروقات بالجزائر", "الجزائر", "استكمال السيادة الاقتصادية الجزائرية في عهد بومدين.", "نفس يوم تأسيس الاتحاد العام للعمال (1956)!"),
    TimelineEventItem(1972, "26 ماي 1972", "اتفاقية سالت 1", "العالم", "اتفاق بين نيكسون وبريجنيف للحد من الأسلحة الاستراتيجية.", "ذروة الانفراج الدولي (مع هلسنكي 1975)."),
    TimelineEventItem(1973, "5 سبتمبر 1973", "مؤتمر الجزائر الرابع", "الجزائر", "منح حركة عدم الانحياز بعداً اقتصادياً (نظام عالمي عادل).", "رفع راية سيادة الشعوب على ثرواتها."),
    TimelineEventItem(1989, "9 نوفمبر 1989", "سقوط جدار برلين", "العالم", "نهاية رمزية للانقسام الأوروبي والحرب الباردة.", "بعده بشهر: قمة مالطا (3–4 ديسمبر 89)."),
    TimelineEventItem(1991, "25 ديسمبر 1991", "زوال الاتحاد السوفياتي", "العالم", "حل الكوميكون ووارسو (جوان/جويلية 91) ثم سقوط الاتحاد السوفياتي.", "بداية الأحادية القطبية بزعامة الو.م.أ.")
)

private data class GeoSlice(val label: String, val percent: Float, val color: Color)

private data class GeoDataset(
    val title: String,
    val unitNote: String,
    val slices: List<GeoSlice>
)

private val geoDatasets = listOf(
    GeoDataset(
        title = "صادرات القمح العالمية (تقديري)",
        unitNote = "بقية العالم مضافة لاكتمال 100%!",
        slices = listOf(
            GeoSlice("روسيا", 22f, Color(0xFFB45309)),
            GeoSlice("الاتحاد الأوروبي", 17f, Color(0xFF1877F2)),
            GeoSlice("كندا", 12f, Color(0xFF0D9488)),
            GeoSlice("أستراليا", 11f, Color(0xFF7C3AED)),
            GeoSlice("الو.م.أ", 10f, Color(0xFFDC2626)),
            GeoSlice("أوكرانيا", 8f, Color(0xFFF59E0B)),
            GeoSlice("بقية العالم", 20f, Color(0xFF64748B))
        )
    ),
    GeoDataset(
        title = "تركيبة صادرات نموذجية لاقتصاد ريعي",
        unitNote = "تمرين الدائرة النسبية الكلاسيكي",
        slices = listOf(
            GeoSlice("محروقات", 45f, Color(0xFF0F766E)),
            GeoSlice("منتوجات مصنّعة", 30f, Color(0xFF2563EB)),
            GeoSlice("مواد فلاحية", 15f, Color(0xFF16A34A)),
            GeoSlice("أخرى", 10f, Color(0xFF9333EA))
        )
    ),
    GeoDataset(
        title = "إنتاج الأرز العالمي (آسيا تهيمن!)",
        unitNote = "مثال فخ «بقية العالم = 35%»",
        slices = listOf(
            GeoSlice("الصين", 28f, Color(0xFFDC2626)),
            GeoSlice("الهند", 25f, Color(0xFFF59E0B)),
            GeoSlice("إندونيسيا", 7f, Color(0xFF10B981)),
            GeoSlice("فيتنام", 5f, Color(0xFF0284C7)),
            GeoSlice("بقية العالم", 35f, Color(0xFF64748B))
        )
    ),
    GeoDataset(
        title = "حصة التجارة العالمية (الثالوث)",
        unitNote = "أكثر من 70% لدى الثالوث الاقتصادي",
        slices = listOf(
            GeoSlice("الاتحاد الأوروبي", 29f, Color(0xFF1D4ED8)),
            GeoSlice("شرق آسيا", 24f, Color(0xFF059669)),
            GeoSlice("الو.م.أ وكندا", 19f, Color(0xFFB45309)),
            GeoSlice("بقية العالم", 28f, Color(0xFF64748B))
        )
    )
)

private data class MatchChallenge(
    val prompt: String,
    val hint: String,
    val correctPerson: String,
    val options: List<String>,
    val note: String
)

private val matchChallenges = listOf(
    MatchChallenge("صاحب عبارة «الستار الحديدي» (5 مارس 1946)", "رئيس وزراء بريطانيا الأسبق", "ونستون تشرشل", listOf("ونستون تشرشل", "هاري ترومان", "جورج مارشال", "دوايت أيزنهاور"), "أطلقها في خطاب فولتون بالولايات المتحدة."),
    MatchChallenge("صاحب مشروع إعمار أوروبا (5 جوان 1947)", "وزير خارجية أمريكي", "جورج مارشال", listOf("جورج مارشال", "جون كينيدي", "رونالد ريغان", "أندري جدانوف"), "12.9 مليار دولار لاحتواء الشيوعية في أوروبا."),
    MatchChallenge("مطلق مبادرة «التعايش السلمي» (1956)", "زعيم سوفياتي بعد ستالين", "نيكيتا خروتشوف", listOf("نيكيتا خروتشوف", "جوزيف ستالين", "ليونيد بريجنيف", "ميخائيل غورباتشوف"), "أطلقها في المؤتمر العشرين للحزب الشيوعي."),
    MatchChallenge("مهندس ومستضيف مؤتمر الصومام (20 أوت 1956)", "قائد سياسي للثورة الجزائرية", "عبان رمضان", listOf("عبان رمضان", "زيغود يوسف", "فرحات عباس", "مصطفى بن بولعيد"), "وحّد التيارات السياسية تحت راية FLN."),
    MatchChallenge("قائد هجومات الشمال القسنطيني (20 أوت 1955)", "خلف ديدوش مراد في الولاية الثانية", "زيغود يوسف", listOf("زيغود يوسف", "رابح بيطاط", "كريم بلقاسم", "أحمد بن بلة"), "فك الحصار عن الأوراس ودوّل القضية الجزائرية."),
    MatchChallenge("أول رئيس للحكومة المؤقتة GPRA (19 سبتمبر 1958)", "سياسي جزائري بارز", "فرحات عباس", listOf("فرحات عباس", "بن يوسف بن خدة", "هواري بومدين", "محمد بوضياف"), "تأسست الحكومة المؤقتة بالقاهرة سنة 1958."),
    MatchChallenge("مستضيف مؤتمر بلغراد لعدم الانحياز (1961)", "رئيس يوغسلافيا", "جوزيف بروز تيتو", listOf("جوزيف بروز تيتو", "أحمد سوكارنو", "جواهر لال نهرو", "جمال عبد الناصر"), "سوكارنو استضاف باندونغ، وتيتو استضاف بلغراد!"),
    MatchChallenge("صاحب «البريسترويكا والغلاسنوست» (1985)", "آخر رئيس للاتحاد السوفياتي", "ميخائيل غورباتشوف", listOf("ميخائيل غورباتشوف", "ليونيد بريجنيف", "جورج بوش الأب", "نيكيتا خروتشوف"), "إصلاحاته عجّلت بسقوط الاتحاد السوفياتي 1991."),
    MatchChallenge("الرئيس الأمريكي في قمة مالطا (ديسمبر 1989)", "أعلن نهاية الحرب الباردة", "جورج بوش الأب", listOf("جورج بوش الأب", "رونالد ريغان", "ريتشارد نيكسون", "دوايت أيزنهاور"), "التقى بغورباتشوف في مالطا 3–4 ديسمبر 1989."),
    MatchChallenge("صاحب مقولة «ألقوا بالثورة إلى الشارع يحتضنها الشعب»", "قائد الولاية الخامسة (وهران)", "العربي بن مهيدي", listOf("العربي بن مهيدي", "ديدوش مراد", "زيغود يوسف", "مصطفى بن بولعيد"), "أحد أعظم رموز الثورة التحريرية الجزائرية.")
)

@Composable
fun MimoTeacherHistGeoLabsView(
    subject: com.example.teacher.BacSubject = com.example.teacher.BacSubject.HISTORY,
    modifier: Modifier = Modifier
) {
    var selectedLab by remember(subject) {
        mutableIntStateOf(if (subject == com.example.teacher.BacSubject.GEOGRAPHY) 1 else 0)
    }
    val labAccent = Color(subject.accentHex)
    val tabs = listOf(
        "🕰️ الخط الزمني (45–91)",
        "📊 صانع الدائرة والأعمدة",
        "🎭 من صاحب الحدث؟"
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            itemsIndexed(tabs) { index, label ->
                val active = selectedLab == index
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedLab = index }
                        .testTag("hg_lab_tab_$index"),
                    color = if (active) labAccent else CardWhite,
                    border = if (active) null else BorderStroke(1.dp, DividerGray),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) Color.White else SlateText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        when (selectedLab) {
            0 -> HistTimelineLabCard()
            1 -> GeoChartMakerLabCard()
            else -> WhoDidItMatchLabCard()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistTimelineLabCard() {
    var trackFilter by remember { mutableStateOf("الكل") }
    val filtered = remember(trackFilter) {
        if (trackFilter == "الكل") timelineEvents
        else timelineEvents.filter { it.track == trackFilter }
    }
    var selectedIndex by remember(trackFilter) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
    val current = filtered[safeIndex]
    val trackColor = if (current.track == "الجزائر") EmeraldGreen else HistGeoAmber

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "🕰️ الخط الزمني التفاعلي (1945–1991)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SlateText
            )
            Text(
                text = "حرّك المؤشر باش تقارن أحداث العالم والثورة الجزائرية على نفس المحور الزمني!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("الكل", "العالم", "الجزائر").forEach { option ->
                    val active = trackFilter == option
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { trackFilter = option }
                            .testTag("timeline_filter_$option"),
                        color = if (active) {
                            if (option == "الجزائر") EmeraldGreen else HistGeoAmber
                        } else InputBackground,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = when (option) {
                                "الجزائر" -> "🇩🇿 الجزائر"
                                "العالم" -> "🌍 العالم"
                                else -> "📚 الكل (${timelineEvents.size})"
                            },
                            color = if (active) Color.White else SlateText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Timeline Progress Visual Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                val pad = 18.dp.toPx()
                val w = size.width - pad * 2
                val y = size.height / 2f
                drawLine(
                    color = Color(0xFFE2E8F0),
                    start = Offset(pad, y),
                    end = Offset(size.width - pad, y),
                    strokeWidth = 6.dp.toPx()
                )
                filtered.forEachIndexed { idx, ev ->
                    val ratio = ((ev.year - 1945).toFloat() / (1991 - 1945)).coerceIn(0f, 1f)
                    val cx = pad + w * ratio
                    val isCurrent = idx == safeIndex
                    val dotColor = if (ev.track == "الجزائر") EmeraldGreen else HistGeoAmber
                    drawCircle(
                        color = if (isCurrent) dotColor else dotColor.copy(alpha = 0.45f),
                        radius = if (isCurrent) 9.dp.toPx() else 4.dp.toPx(),
                        center = Offset(cx, y)
                    )
                    if (isCurrent) {
                        drawCircle(
                            color = Color.White,
                            radius = 3.5.dp.toPx(),
                            center = Offset(cx, y)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1945", style = MaterialTheme.typography.labelSmall, color = MutedSlate, fontWeight = FontWeight.Bold)
                Text("${safeIndex + 1} / ${filtered.size}", style = MaterialTheme.typography.labelSmall, color = trackColor, fontWeight = FontWeight.ExtraBold)
                Text("1991", style = MaterialTheme.typography.labelSmall, color = MutedSlate, fontWeight = FontWeight.Bold)
            }

            Slider(
                value = safeIndex.toFloat(),
                onValueChange = { selectedIndex = it.roundToInt().coerceIn(0, (filtered.size - 1).coerceAtLeast(0)) },
                valueRange = 0f..(filtered.size - 1).coerceAtLeast(1).toFloat(),
                colors = SliderDefaults.colors(thumbColor = trackColor, activeTrackColor = trackColor)
            )

            // Active Event Detail Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = trackColor.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, trackColor.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(999.dp), color = trackColor) {
                            Text(
                                text = current.dateAr,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (current.track == "الجزائر") "🇩🇿 مسار الجزائر" else "🌍 مسار العالم",
                            style = MaterialTheme.typography.labelSmall,
                            color = trackColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateText
                    )
                    Text(
                        text = current.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateText
                    )
                    Surface(shape = RoundedCornerShape(10.dp), color = VerifiedGoldContainer) {
                        Text(
                            text = "💡 حيلة الحفظ: ${current.hook}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF92400E),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = safeIndex > 0) { selectedIndex = (safeIndex - 1).coerceAtLeast(0) }
                        .testTag("timeline_prev_button"),
                    color = InputBackground,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "→ الحدث السابق",
                        color = if (safeIndex > 0) SlateText else MutedSlate,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = safeIndex < filtered.lastIndex) { selectedIndex = (safeIndex + 1).coerceAtMost(filtered.lastIndex) }
                        .testTag("timeline_next_button"),
                    color = trackColor,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "الحدث التالي ←",
                        color = if (safeIndex < filtered.lastIndex) Color.White else Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GeoChartMakerLabCard() {
    var datasetIndex by remember { mutableIntStateOf(0) }
    var isPieMode by remember { mutableStateOf(true) }
    val dataset = geoDatasets[datasetIndex]

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "📊 صانع الدائرة النسبية والأعمدة (منهجية الباك)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SlateText
            )
            Text(
                text = "اختر جدولاً جغرافياً جاهزاً وشاهد حساب الزوايا بالدرجات تلقائياً (النسبة × 3.6°).",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(geoDatasets) { idx, ds ->
                    val active = idx == datasetIndex
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { datasetIndex = idx }
                            .testTag("geo_ds_$idx"),
                        color = if (active) Color(0xFF0D9488) else InputBackground,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = ds.title.substringBefore(" ("),
                            color = if (active) Color.White else SlateText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(true to "🥧 دائرة نسبية (360°)", false to "📊 أعمدة بيانية").forEach { (pie, label) ->
                    val active = isPieMode == pie
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { isPieMode = pie }
                            .testTag(if (pie) "geo_mode_pie" else "geo_mode_bar"),
                        color = if (active) RoyalBlue else InputBackground,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else SlateText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Text(
                text = "العنوان: ${dataset.title}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SlateText,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            // Chart Drawing Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(InputBackground)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isPieMode) {
                    Canvas(modifier = Modifier.size(180.dp)) {
                        var startAngle = -90f
                        val diameter = size.minDimension - 12f
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        dataset.slices.forEach { slice ->
                            val sweep = slice.percent * 3.6f
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter)
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = 2.5f)
                            )
                            startAngle += sweep
                        }
                    }
                } else {
                    val maxPct = (dataset.slices.maxOfOrNull { it.percent } ?: 50f).coerceAtLeast(10f)
                    Canvas(modifier = Modifier.fillMaxWidth().height(175.dp)) {
                        val baseY = size.height - 16f
                        val usableH = size.height - 32f
                        val barCount = dataset.slices.size
                        val slotW = size.width / barCount
                        val barW = slotW * 0.56f
                        drawLine(
                            color = Color(0xFF94A3B8),
                            start = Offset(0f, baseY),
                            end = Offset(size.width, baseY),
                            strokeWidth = 3f
                        )
                        dataset.slices.forEachIndexed { idx, slice ->
                            val barH = (slice.percent / maxPct) * usableH
                            val left = idx * slotW + (slotW - barW) / 2f
                            drawRect(
                                color = slice.color,
                                topLeft = Offset(left, baseY - barH),
                                size = Size(barW, barH)
                            )
                        }
                    }
                }
            }

            // Legend with exact BAC angle formula
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                dataset.slices.forEach { slice ->
                    val angle = String.format(Locale.US, "%.1f°", slice.percent * 3.6f)
                    val halfAngle = String.format(Locale.US, "%.1f°", slice.percent * 1.8f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(slice.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = SlateText)
                        }
                        Text(
                            text = if (isPieMode) "${slice.percent.toInt()}% × 3.6 = $angle  (نصف: $halfAngle)" else "${slice.percent.toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MutedSlate
                        )
                    }
                }
            }

            Surface(shape = RoundedCornerShape(12.dp), color = RoyalBlueContainer, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "✓ ${dataset.unitNote} • لا تنسَ: العنوان + المفتاح + المقياس + الإطار!",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalBlue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun WhoDidItMatchLabCard() {
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }

    val challenge = matchChallenges[index % matchChallenges.size]
    val shuffledOptions = remember(index) { challenge.options.shuffled() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎭 لعبة: من صاحب الحدث؟",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(999.dp), color = EmeraldGreenContainer) {
                        Text(
                            "⭐ $score",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (combo >= 2) {
                        Surface(shape = RoundedCornerShape(999.dp), color = VerifiedGoldContainer) {
                            Text(
                                "🔥 x$combo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HistGeoAmberSoft,
                border = BorderStroke(1.dp, HistGeoAmber.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = challenge.prompt,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateText
                    )
                    Text(
                        text = "تلميح: ${challenge.hint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HistGeoAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shuffledOptions.forEachIndexed { optIdx, option ->
                    val isSelected = picked == option
                    val isCorrect = option == challenge.correctPerson
                    val bgColor = when {
                        picked == null -> InputBackground
                        isCorrect -> EmeraldGreenContainer
                        isSelected -> DangerRed.copy(alpha = 0.14f)
                        else -> InputBackground
                    }
                    val borderColor = when {
                        picked == null -> DividerGray
                        isCorrect -> EmeraldGreen
                        isSelected -> DangerRed
                        else -> DividerGray
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = picked == null) {
                                picked = option
                                if (option == challenge.correctPerson) {
                                    score++
                                    combo++
                                } else {
                                    combo = 0
                                }
                            }
                            .testTag("match_option_$optIdx"),
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = option,
                            color = if (picked != null && isCorrect) EmeraldGreen else SlateText,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            if (picked != null) {
                val ok = picked == challenge.correctPerson
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ok) EmeraldGreenContainer else VerifiedGoldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (ok) "صحّيت يا بطل! ${challenge.note}" else "معليش! الإجابة الصحيحة هي ${challenge.correctPerson}. ${challenge.note}",
                        color = if (ok) EmeraldGreen else Color(0xFF92400E),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Button(
                    onClick = {
                        index = (index + 1) % matchChallenges.size
                        picked = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("match_next_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = HistGeoAmber),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("التحدي التالي (${(index + 2).let { if (it > matchChallenges.size) 1 else it }}/${matchChallenges.size})", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
