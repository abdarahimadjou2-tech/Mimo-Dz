package com.example.ui.screens.mimo_teacher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teacher.BacSubject
import com.example.ui.theme.CardWhite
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sin

private enum class LabFunction(val label: String, val formulaHint: String, val xMin: Float, val xMax: Float, val color: Color) {
    EXP("eˣ", "f(x) = a·eˣ + b", -3.2f, 2.8f, Color(0xFF059669)),
    LN("ln(x)", "f(x) = a·ln(x) + b", 0.1f, 5.2f, Color(0xFF2563EB)),
    QUAD("x²", "f(x) = a·x² + b", -3.2f, 3.2f, Color(0xFF7C3AED)),
    INV("1/x", "f(x) = a/x + b", -4.2f, 4.2f, Color(0xFFEA580C)),
    SIN("sin(x)", "f(x) = a·sin(x) + b", -5.5f, 5.5f, Color(0xFFDB2777));

    fun eval(x: Float, a: Float, b: Float): Float? = when (this) {
        EXP -> a * exp(x.toDouble()).toFloat() + b
        LN -> if (x <= 0.02f) null else a * ln(x.toDouble()).toFloat() + b
        QUAD -> a * x * x + b
        INV -> if (abs(x) < 0.12f) null else a / x + b
        SIN -> a * sin(x.toDouble()).toFloat() + b
    }

    fun deriv(x: Float, a: Float): Float? = when (this) {
        EXP -> a * exp(x.toDouble()).toFloat()
        LN -> if (x <= 0.02f) null else a / x
        QUAD -> 2f * a * x
        INV -> if (abs(x) < 0.12f) null else -a / (x * x)
        SIN -> a * cos(x.toDouble()).toFloat()
    }
}

@Composable
fun MimoTeacherLabsView(
    subject: BacSubject = BacSubject.MATH,
    onOpenGpa: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (subject.isHistGeo) {
        MimoTeacherHistGeoLabsView(subject = subject, modifier = modifier)
        return
    }
    if (!subject.isStrictMath) {
        SubjectStrategyToolkitCard(subject = subject, onOpenGpa = onOpenGpa, modifier = modifier)
        return
    }
    var selectedLab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "📈 الدوال والمماس",
        "🎯 الأعداد المركبة",
        "⏰ ساعة الموافقات",
        "🔁 المتتاليات",
        "∫ التكامل والمساحة"
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(tabs.size) { index ->
                val active = selectedLab == index
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedLab = index }
                        .testTag("lab_tab_$index"),
                    color = if (active) RoyalBlue else CardWhite,
                    border = if (active) null else androidx.compose.foundation.BorderStroke(1.dp, DividerGray),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = tabs[index],
                        color = if (active) Color.White else SlateText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        when (selectedLab) {
            0 -> FunctionTangentLabCard()
            1 -> ComplexUnitCircleLabCard()
            2 -> ModuloClockLabCard()
            3 -> SequenceVisualizerLabCard()
            else -> IntegralRiemannLabCard()
        }
    }
}

@Composable
private fun FunctionTangentLabCard() {
    var selectedFunc by remember { mutableStateOf(LabFunction.EXP) }
    var paramA by remember { mutableFloatStateOf(1f) }
    var paramB by remember { mutableFloatStateOf(0f) }
    var x0 by remember { mutableFloatStateOf(1f) }

    val safeX0 = when (selectedFunc) {
        LabFunction.LN -> x0.coerceIn(0.25f, 4.5f)
        LabFunction.INV -> if (abs(x0) < 0.4f) 0.8f else x0.coerceIn(-3.5f, 3.5f)
        else -> x0.coerceIn(selectedFunc.xMin + 0.3f, selectedFunc.xMax - 0.3f)
    }
    val fx0 = selectedFunc.eval(safeX0, paramA, paramB) ?: 0f
    val fpx0 = selectedFunc.deriv(safeX0, paramA) ?: 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "مختبر الدوال والمشتقة والمماس",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SlateText
            )
            Text(
                text = "حرّك النقطة x₀ وشوف المماس f'(x₀) يتحرك مباشرة على المنحنى!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LabFunction.entries) { fn ->
                    val active = fn == selectedFunc
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedFunc = fn
                                x0 = if (fn == LabFunction.LN) 1.0f else 0.6f
                            }
                            .testTag("lab_fn_${fn.name.lowercase()}"),
                        color = if (active) fn.color else InputBackground,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        MimoInlineMath(
                            formula = fn.label,
                            color = if (active) Color.White else SlateText,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Formula & live readout pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoyalBlueContainer)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MimoInlineMath(
                    formula = selectedFunc.formulaHint,
                    color = RoyalBlue,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = String.format(Locale.US, "f(%.1f)=%.2f | f'=%.2f", safeX0, fx0, fpx0),
                    color = SlateText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }

            // Graph Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(220.dp).padding(10.dp)) {
                    val w = size.width
                    val h = size.height
                    val xMin = -4f
                    val xMax = 5f
                    val yMin = -4f
                    val yMax = 6f

                    fun mapX(x: Float) = ((x - xMin) / (xMax - xMin)) * w
                    fun mapY(y: Float) = h - ((y - yMin) / (yMax - yMin)) * h

                    // Subtle grid
                    for (gx in -3..4) {
                        val px = mapX(gx.toFloat())
                        drawLine(Color(0xFFE2E8F0), Offset(px, 0f), Offset(px, h), strokeWidth = 1f)
                    }
                    for (gy in -3..5) {
                        val py = mapY(gy.toFloat())
                        drawLine(Color(0xFFE2E8F0), Offset(0f, py), Offset(w, py), strokeWidth = 1f)
                    }

                    // Axes
                    val xAxisY = mapY(0f)
                    val yAxisX = mapX(0f)
                    drawLine(Color(0xFF64748B), Offset(0f, xAxisY), Offset(w, xAxisY), strokeWidth = 2.5f)
                    drawLine(Color(0xFF64748B), Offset(yAxisX, 0f), Offset(yAxisX, h), strokeWidth = 2.5f)

                    // Horizontal asymptote for EXP (y = b)
                    if (selectedFunc == LabFunction.EXP || selectedFunc == LabFunction.INV) {
                        val asymY = mapY(paramB).coerceIn(0f, h)
                        drawLine(
                            color = Color(0xFFEF4444).copy(alpha = 0.65f),
                            start = Offset(0f, asymY),
                            end = Offset(w, asymY),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                    }

                    // Function curve
                    val path = Path()
                    var drawing = false
                    val steps = 220
                    for (i in 0..steps) {
                        val x = xMin + (xMax - xMin) * i / steps
                        val y = selectedFunc.eval(x, paramA, paramB)
                        if (y == null || y < yMin - 3f || y > yMax + 3f) {
                            drawing = false
                            continue
                        }
                        val px = mapX(x)
                        val py = mapY(y)
                        if (!drawing) {
                            path.moveTo(px, py)
                            drawing = true
                        } else {
                            path.lineTo(px, py)
                        }
                    }
                    drawPath(path, color = selectedFunc.color, style = Stroke(width = 4.5f, cap = StrokeCap.Round))

                    // Tangent line at safeX0
                    val tX1 = safeX0 - 2.2f
                    val tY1 = fx0 + fpx0 * (tX1 - safeX0)
                    val tX2 = safeX0 + 2.2f
                    val tY2 = fx0 + fpx0 * (tX2 - safeX0)
                    drawLine(
                        color = VerifiedGold,
                        start = Offset(mapX(tX1), mapY(tY1)),
                        end = Offset(mapX(tX2), mapY(tY2)),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f))
                    )

                    // Point (x0, f(x0))
                    val pt = Offset(mapX(safeX0), mapY(fx0))
                    drawCircle(Color.White, radius = 10f, center = pt)
                    drawCircle(VerifiedGold, radius = 7f, center = pt)
                }
            }

            // Equation of tangent
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VerifiedGoldContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                MimoPaperMathText(
                    text = String.format(
                        Locale.US,
                        "معادلة المماس عند x₀=%.1f : y = %.2f·(x − %.1f) + %.2f",
                        safeX0, fpx0, safeX0, fx0
                    ),
                    color = SlateText,
                    mathColor = Color(0xFF0F2B66),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            // Sliders
            LabSliderRow("نقطة المماس x₀", String.format(Locale.US, "%.1f", safeX0), x0, -2.5f..3.8f, VerifiedGold) { x0 = it }
            LabSliderRow("المعامل a", String.format(Locale.US, "%.1f", paramA), paramA, -2f..2.5f, selectedFunc.color) { paramA = it }
            LabSliderRow("الإزاحة العمودية b", String.format(Locale.US, "%.1f", paramB), paramB, -2.5f..3f, RoyalBlue) { paramB = it }
        }
    }
}

@Composable
private fun ComplexUnitCircleLabCard() {
    var angleDeg by remember { mutableFloatStateOf(45f) }
    var modulus by remember { mutableFloatStateOf(1.5f) }
    val rad = angleDeg * PI / 180.0
    val re = modulus * cos(rad)
    val im = modulus * sin(rad)

    val specialLabel = when (angleDeg.toInt()) {
        0, 360 -> "0 (حقيقي موجب)"
        30 -> "π/6"
        45 -> "π/4"
        60 -> "π/3"
        90 -> "π/2 (تخيلي موجب)"
        120 -> "2π/3"
        135 -> "3π/4"
        150 -> "5π/6"
        180 -> "π (حقيقي سالب)"
        270 -> "-π/2 (تخيلي سالب)"
        else -> String.format(Locale.US, "%.2f rad", rad)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "مستوي أرغاند — الطويلة والعمدة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SlateText
            )
            Text(
                text = "شاهد كيف يتحوّل الشكل الجبري a + ib إلى الشكل الأسي r·e^(iθ)!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            // Quick angle chips
            val quickAngles = listOf(0 to "0", 30 to "π/6", 45 to "π/4", 60 to "π/3", 90 to "π/2", 180 to "π", 270 to "-π/2")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickAngles) { (deg, lbl) ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { angleDeg = deg.toFloat() },
                        color = if (abs(angleDeg - deg) < 2f) Color(0xFF7C3AED) else InputBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        MimoInlineMath(
                            formula = lbl,
                            color = if (abs(angleDeg - deg) < 2f) Color.White else SlateText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF5F3FF))
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(220.dp).padding(16.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val unitR = minOf(cx, cy) * 0.43f

                    // Axes
                    drawLine(Color(0xFF94A3B8), Offset(0f, cy), Offset(size.width, cy), 2f)
                    drawLine(Color(0xFF94A3B8), Offset(cx, 0f), Offset(cx, size.height), 2f)
                    // Unit circle (r=1)
                    drawCircle(Color(0xFF7C3AED).copy(alpha = 0.25f), radius = unitR, center = Offset(cx, cy), style = Stroke(2f))
                    // Current modulus circle
                    drawCircle(
                        Color(0xFF7C3AED).copy(alpha = 0.55f),
                        radius = unitR * modulus,
                        center = Offset(cx, cy),
                        style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                    )

                    val px = cx + (unitR * re).toFloat()
                    val py = cy - (unitR * im).toFloat()

                    // Projection dashed lines
                    drawLine(Color(0xFF059669), Offset(px, cy), Offset(px, py), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                    drawLine(Color(0xFF2563EB), Offset(cx, py), Offset(px, py), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))

                    // Vector Oz
                    drawLine(Color(0xFF7C3AED), Offset(cx, cy), Offset(px, py), 5f, cap = StrokeCap.Round)
                    drawCircle(Color.White, radius = 10f, center = Offset(px, py))
                    drawCircle(Color(0xFF7C3AED), radius = 7f, center = Offset(px, py))
                    drawCircle(Color(0xFF0F172A), radius = 4f, center = Offset(cx, cy))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoyalBlueContainer)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MimoPaperMathText(
                    text = String.format(Locale.US, "جبري: z = %.2f %s %.2fi", re, if (im >= 0) "+" else "−", abs(im)),
                    color = SlateText,
                    mathColor = Color(0xFF0F2B66),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                MimoPaperMathText(
                    text = String.format(Locale.US, "أسي: z = %.1f·e^(i·%s)", modulus, specialLabel),
                    color = Color(0xFF7C3AED),
                    mathColor = Color(0xFF7C3AED),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LabSliderRow("الطويلة r = |z|", String.format(Locale.US, "%.1f", modulus), modulus, 0.5f..2.0f, Color(0xFF7C3AED)) { modulus = it }
            LabSliderRow("الزاوية θ", "${angleDeg.toInt()}°", angleDeg, 0f..360f, RoyalBlue) { angleDeg = it }
        }
    }
}

@Composable
private fun ModuloClockLabCard() {
    var baseA by remember { mutableIntStateOf(3) }
    var modulusM by remember { mutableIntStateOf(5) }

    val cycle = remember(baseA, modulusM) {
        val list = mutableListOf<Int>()
        var current = 1 % modulusM
        var guard = 0
        do {
            list.add(current)
            current = (current * baseA) % modulusM
            guard++
        } while (current != 1 % modulusM && current !in list && guard < modulusM + 2)
        list
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MimoPaperMathText(
                text = "ساعة الموافقات ودورية بواقي aⁿ [m]",
                color = SlateText,
                mathColor = Color(0xFFEA580C),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "اختر الأساس a والترديد m وشوف الدور يظهر أمام عينيك!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("الأساس a:", fontWeight = FontWeight.Bold, color = SlateText, fontSize = 13.sp)
                listOf(2, 3, 4, 5, 7).forEach { value ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { baseA = value },
                        color = if (baseA == value) Color(0xFFEA580C) else InputBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "$value",
                            color = if (baseA == value) Color.White else SlateText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("الترديد m:", fontWeight = FontWeight.Bold, color = SlateText, fontSize = 13.sp)
                listOf(3, 4, 5, 7, 9).forEach { value ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { modulusM = value },
                        color = if (modulusM == value) RoyalBlue else InputBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "$value",
                            color = if (modulusM == value) Color.White else SlateText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Clock canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFF7ED))
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(220.dp).padding(16.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = minOf(cx, cy) * 0.78f

                    drawCircle(Color(0xFFEA580C).copy(alpha = 0.25f), radius = radius, center = Offset(cx, cy), style = Stroke(3f))

                    fun pointFor(rem: Int): Offset {
                        val theta = -PI / 2.0 + 2.0 * PI * rem / modulusM
                        return Offset(
                            cx + (radius * cos(theta)).toFloat(),
                            cy + (radius * sin(theta)).toFloat()
                        )
                    }

                    // Draw cycle jumps
                    for (i in cycle.indices) {
                        val from = pointFor(cycle[i])
                        val to = pointFor(cycle[(i + 1) % cycle.size])
                        drawLine(Color(0xFFEA580C), from, to, strokeWidth = 3.5f, cap = StrokeCap.Round)
                    }

                    // Draw numbers 0..m-1
                    val textPaint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 34f
                        isFakeBoldText = true
                    }
                    for (r in 0 until modulusM) {
                        val pt = pointFor(r)
                        val visited = r in cycle
                        drawCircle(
                            color = if (visited) Color(0xFFEA580C) else Color.White,
                            radius = 24f,
                            center = pt
                        )
                        drawCircle(
                            color = if (visited) Color(0xFF9A3412) else Color(0xFFCBD5E1),
                            radius = 24f,
                            center = pt,
                            style = Stroke(2.5f)
                        )
                        textPaint.color = if (visited) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#334155")
                        drawContext.canvas.nativeCanvas.drawText(r.toString(), pt.x, pt.y + 12f, textPaint)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldGreenContainer)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MimoPaperMathText(
                    text = "بواقي ${baseA}ⁿ بترديد $modulusM : " + cycle.joinToString(" ← "),
                    color = SlateText,
                    mathColor = Color(0xFF0F2B66),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (cycle.size == 1 && cycle[0] == 1) "ثابت دوماً عند 1! (دور = 1)" else "طول الدورة التقريبي: ${cycle.size} قيم",
                    fontWeight = FontWeight.Bold,
                    color = EmeraldGreen,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun LabSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    tint: Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = SlateText, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(8.dp))
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = tint, fontWeight = FontWeight.ExtraBold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint,
                inactiveTrackColor = DividerGray
            )
        )
    }
}

@Composable
private fun SubjectStrategyToolkitCard(
    subject: BacSubject,
    onOpenGpa: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val accent = Color(subject.accentHex)
    val checklistItems = remember(subject) {
        when (subject) {
            BacSubject.PHYSICS -> listOf(
                "تحويل كل الوحدات (mL→L، kN→N، mol/L→mol/m³) قبل التعويض",
                "ملء جدول التقدم وإيجاد المتفاعل المحد و x_max أولاً",
                "التحقق من ثابت الزمن τ ووحدته (s) في RC و RL",
                "تحديد الجملة والمرجع الغاليلي والقوى قبل قانون نيوتن"
            )
            BacSubject.NATURAL_SCI -> listOf(
                "التحليل 3 خطوات: عنوان الوثيقة ← ملاحظة دقيقة ← استنتاج",
                "في النص العلمي: مقدمة + إشكالية + عرض مترابط + خاتمة",
                "كتابة المصطلحات العلمية الدقيقة (CMH، IL-2، PPSE، RuBisCO)",
                "رسم المخططات بأسهم واضحة وتحديد المقر والمدخلات والمخرجات"
            )
            BacSubject.ARABIC -> listOf(
                "تدعيم كل إجابة في البناء الفكري بشاهد من النص",
                "التفريق بين إعراب المفردات وإعراب الجمل بعد الظرف (إذا/حين)",
                "ذكر نوع الصورة البيانية + شرحها + سرّها البلاغي",
                "تطبيق خطة الفقرة النقدية مع ذكر الرواد والخصائص"
            )
            BacSubject.PHILOSOPHY -> listOf(
                "احترام هيكلة المقالة (جدلية، استقصاء، مقارنة، تحليل نص)",
                "التمييز بين الدفاع عن أطروحة واحدة (استقصاء) وعرض موقفين (جدلية)",
                "توظيف قولين فلسفيين قصيرين في كل أطروحة",
                "بناء نقد موضوعي يبدأ بالمحاسن ثم يبيّن الحدود"
            )
            BacSubject.ISLAMIC -> listOf(
                "التمييز بين الحكم الشرعي (وجوب/تحريم) والفائدة (بيان/الحث على)",
                "ترتيب الضروريات الخمس: الدين ← النفس ← العقل ← النسل ← المال",
                "تطبيق قاعدة العلة في الربا (الثمنية أو الاقتيات والادخار)",
                "التحقق من الفرع الوارث والحجب قبل تقسيم التركة"
            )
            BacSubject.FRENCH -> listOf(
                "الابتعاد التام عن ضمير « je » في الـ Compte Rendu Objectif",
                "تحديد نوع النص وهدفه التواصلي (visée informative / argumentative)",
                "مراعاة مطابقة اسم المفعول عند التحويل للمبني للمجهول",
                "بناء جملة افتتاحية تتضمن العنوان والكاتب والمصدر والفكرة العامة"
            )
            BacSubject.ENGLISH -> listOf(
                "استخدام الماضي البسيط بعد It's high time و wish للأمنيات الحالية",
                "مراجعة نطق -ed الأخيرة (/t/، /d/، /ɪd/) وروابط السبب والنتيجة",
                "كتابة خطة للفقرة (مقدمة ← فقرتان بروابط ← خاتمة)",
                "التحقق من الأزمنة في المبني للمجهول والكلام المنقول"
            )
            BacSubject.GESTION_ECO -> listOf(
                "التحقق من التناسب الزمني بالأشهر في جدول الاهتلاك الخطي",
                "حساب الخزينة الصافية TN بطريقتين للتأكد من صحة الأرقام",
                "ذكر رقم الحساب SCF واسم الحساب وتاريخ القيد",
                "التفريق بين الميزان التجاري وميزان المدفوعات وأركان العقود"
            )
            BacSubject.TECHNOLOGY -> listOf(
                "تذكّر التحويل الذهبي: 1 MPa = 1 N/mm² بدون تعقيد",
                "تطبيق شروط التوازن ΣF=0 و ΣM=0 قبل رسم المخططات",
                "استعمال مثلث الاستطاعات (S, P, Q) وتحسين cosφ",
                "تدقيق المعاملات الستوكيومترية وتسميات الكيمياء العضوية"
            )
            BacSubject.THIRD_LANG -> listOf(
                "الإسبانية: SER للثابت، ESTAR للمكان والحالة المؤقتة",
                "الألمانية: في جمل weil / dass ينتقل الفعل المصرّف لنهاية الجملة",
                "الإيطالية: مطابقة اسم المفعول (-o/-a/-i/-e) مع الفعل المساعد essere",
                "بناء فقرة قصيرة بسيطة وسليمة القواعد باستخدام الروابط الأساسية"
            )
            else -> listOf("ابدأ بالأسئلة السهلة والمضمونة", "راجع وحدات القياس والإشارات", "خصّص 10 دقائق للمراجعة النهائية")
        }
    }
    var checkedState by remember(subject) { mutableStateOf(emptySet<Int>()) }

    Card(
        modifier = modifier.fillMaxWidth(),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${subject.emoji} حقيبة التفوّق — ${subject.shortLabelAr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateText
                    )
                    Text(
                        text = "قائمة مراجعة ذكية قبل يوم الامتحان (${checkedState.size}/${checklistItems.size})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            }

            checklistItems.forEachIndexed { idx, tip ->
                val done = idx in checkedState
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            checkedState = if (done) checkedState - idx else checkedState + idx
                        },
                    color = if (done) EmeraldGreenContainer else InputBackground,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = if (done) "✅" else "⬜", fontSize = 15.sp)
                        Text(
                            text = tip,
                            color = if (done) EmeraldGreen else SlateText,
                            fontSize = 12.5.sp,
                            fontWeight = if (done) FontWeight.Bold else FontWeight.SemiBold,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            if (onOpenGpa != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenGpa)
                        .testTag("lab_open_gpa_btn"),
                    color = accent,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "🧮 احسب معدلك في البكالوريا بالمعاملات الرسمية",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

