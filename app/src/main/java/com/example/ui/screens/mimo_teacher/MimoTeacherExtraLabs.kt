package com.example.ui.screens.mimo_teacher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun SequenceVisualizerLabCard() {
    var u0 by remember { mutableFloatStateOf(1f) }
    var a by remember { mutableFloatStateOf(0.6f) }
    var b by remember { mutableFloatStateOf(2f) }

    val terms = remember(u0, a, b) {
        val list = mutableListOf(u0)
        var curr = u0
        repeat(9) {
            curr = (a * curr + b).coerceIn(-40f, 40f)
            list.add(curr)
        }
        list
    }
    val fixedPoint = if (abs(1f - a) > 0.05f) b / (1f - a) else null
    val statusText = when {
        abs(a) < 1f && fixedPoint != null -> String.format(Locale.US, "متقاربة نحو النقطة الصامدة l = %.2f", fixedPoint)
        abs(a - 1f) < 0.04f -> "متتالية حسابية أساسها r = ${String.format(Locale.US, "%.1f", b)}"
        a < -1f -> "متباعدة ومتناوبة الإشارة!"
        else -> "متباعدة نحو ∞!"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MimoPaperMathText(
                text = "مولّد المتتاليات التراجعية uₙ₊₁ = a·uₙ + b",
                color = SlateText,
                mathColor = Color(0xFF0F2B66),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "غيّر المعامل a وشوف كيفاش الحدود تقترب من النهاية l أو تنفجر!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            // Quick presets
            val presets = listOf(
                Triple("متقاربة", 0.5f, 3f),
                Triple("متناوبة", -0.7f, 3f),
                Triple("حسابية", 1.0f, 1.5f),
                Triple("متباعدة", 1.3f, 0.5f)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { (label, pa, pb) ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                a = pa
                                b = pb
                                u0 = 1f
                            },
                        color = if (abs(a - pa) < 0.05f && abs(b - pb) < 0.1f) Color(0xFF0891B2) else InputBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (abs(a - pa) < 0.05f && abs(b - pb) < 0.1f) Color.White else SlateText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Bar Chart Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFECFEFF))
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(210.dp).padding(16.dp)) {
                    val w = size.width
                    val h = size.height
                    val allVals = if (fixedPoint != null && fixedPoint in -40f..40f) terms + fixedPoint else terms
                    val minVal = min(0f, allVals.minOrNull() ?: 0f)
                    val maxVal = max(1f, allVals.maxOrNull() ?: 1f)
                    val span = (maxVal - minVal).coerceAtLeast(1f)

                    fun mapY(v: Float) = h - ((v - minVal) / span) * h
                    val zeroY = mapY(0f)

                    drawLine(Color(0xFF64748B), Offset(0f, zeroY), Offset(w, zeroY), strokeWidth = 2f)

                    if (fixedPoint != null && abs(a) < 1f) {
                        val fy = mapY(fixedPoint).coerceIn(0f, h)
                        drawLine(
                            color = Color(0xFFDC2626),
                            start = Offset(0f, fy),
                            end = Offset(w, fy),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                        )
                    }

                    val slotW = w / terms.size
                    val barW = slotW * 0.56f
                    terms.forEachIndexed { idx, v ->
                        val cx = idx * slotW + (slotW - barW) / 2f
                        val vy = mapY(v)
                        val top = min(vy, zeroY)
                        val heightPx = max(4f, abs(zeroY - vy))
                        drawRoundRect(
                            color = if (v >= 0) Color(0xFF0891B2) else Color(0xFFEA580C),
                            topLeft = Offset(cx, top),
                            size = Size(barW, heightPx),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                }
            }

            Surface(
                color = if (abs(a) < 1f) EmeraldGreenContainer else VerifiedGoldContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(statusText, fontWeight = FontWeight.ExtraBold, color = SlateText, style = MaterialTheme.typography.bodySmall)
                    MimoPaperMathText(
                        text = String.format(Locale.US, "u₀=%.1f | u₁=%.1f | u₂=%.1f | u₉=%.2f | S₉=%.1f", terms[0], terms[1], terms[2], terms[9], terms.sum()),
                        color = MutedSlate,
                        mathColor = SlateText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            ExtraLabSlider("الحد الأول u₀", String.format(Locale.US, "%.1f", u0), u0, -5f..10f, RoyalBlue) { u0 = it }
            ExtraLabSlider("المعامل a", String.format(Locale.US, "%.2f", a), a, -1.2f..1.4f, Color(0xFF0891B2)) { a = it }
            ExtraLabSlider("الثابت b", String.format(Locale.US, "%.1f", b), b, -3f..5f, EmeraldGreen) { b = it }
        }
    }
}

private enum class IntegralFunc(val label: String, val formula: String, val color: Color) {
    QUAD("x²", "f(x) = x²", Color(0xFF059669)),
    EXP("eˣ", "f(x) = eˣ", Color(0xFF2563EB)),
    INV("1/x", "f(x) = 1/x (x>0)", Color(0xFFEA580C)),
    SIN("sin+1.2", "f(x) = sin(x) + 1.2", Color(0xFF7C3AED));

    fun f(x: Double): Double = when (this) {
        QUAD -> x * x
        EXP -> exp(x)
        INV -> 1.0 / x.coerceAtLeast(0.15)
        SIN -> sin(x) + 1.2
    }

    fun exactIntegral(a: Double, b: Double): Double = when (this) {
        QUAD -> (b * b * b - a * a * a) / 3.0
        EXP -> exp(b) - exp(a)
        INV -> ln(b.coerceAtLeast(0.15)) - ln(a.coerceAtLeast(0.15))
        SIN -> (-cos(b) + 1.2 * b) - (-cos(a) + 1.2 * a)
    }
}

@Composable
fun IntegralRiemannLabCard() {
    var fn by remember { mutableStateOf(IntegralFunc.QUAD) }
    var upperB by remember { mutableFloatStateOf(2.0f) }
    var rects by remember { mutableIntStateOf(10) }

    val lowerA = if (fn == IntegralFunc.INV) 0.5 else 0.0
    val safeB = upperB.toDouble().coerceIn(lowerA + 0.4, if (fn == IntegralFunc.EXP) 2.2 else 3.0)
    val dx = (safeB - lowerA) / rects
    val riemannArea = remember(fn, safeB, rects) {
        var sum = 0.0
        for (i in 0 until rects) {
            val xm = lowerA + (i + 0.5) * dx
            sum += fn.f(xm) * dx
        }
        sum
    }
    val exactArea = fn.exactIntegral(lowerA, safeB)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "مختبر التكامل والمساحة تحت المنحنى",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SlateText
            )
            Text(
                text = "زيد عدد المستطيلات n وشوف المساحة التقريبية تقرب من التكامل الدقيق!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IntegralFunc.entries) { item ->
                    val active = item == fn
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { fn = item },
                        color = if (active) item.color else InputBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        MimoInlineMath(
                            formula = item.label,
                            color = if (active) Color.White else SlateText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF0FDF4))
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(210.dp).padding(16.dp)) {
                    val w = size.width
                    val h = size.height
                    val xMin = 0.0
                    val xMax = if (fn == IntegralFunc.EXP) 2.4 else 3.2
                    val yMax = when (fn) {
                        IntegralFunc.QUAD -> 9.5
                        IntegralFunc.EXP -> 10.0
                        IntegralFunc.INV -> 3.0
                        IntegralFunc.SIN -> 2.8
                    }
                    fun mapX(x: Double) = ((x - xMin) / (xMax - xMin) * w).toFloat()
                    fun mapY(y: Double) = (h - (y / yMax) * h).toFloat()

                    // Riemann midpoint rectangles
                    for (i in 0 until rects) {
                        val xLeft = lowerA + i * dx
                        val xm = xLeft + dx / 2.0
                        val yVal = fn.f(xm).coerceIn(0.0, yMax)
                        val px = mapX(xLeft)
                        val rw = mapX(xLeft + dx) - px
                        val top = mapY(yVal)
                        drawRect(
                            color = fn.color.copy(alpha = 0.25f),
                            topLeft = Offset(px, top),
                            size = Size(rw.coerceAtLeast(1f), h - top)
                        )
                        drawRect(
                            color = fn.color.copy(alpha = 0.55f),
                            topLeft = Offset(px, top),
                            size = Size(rw.coerceAtLeast(1f), h - top),
                            style = Stroke(1.2f)
                        )
                    }

                    // Smooth curve
                    val path = Path()
                    val steps = 120
                    for (i in 0..steps) {
                        val x = (if (fn == IntegralFunc.INV) 0.35 else 0.0) + (xMax - (if (fn == IntegralFunc.INV) 0.35 else 0.0)) * i / steps
                        val y = fn.f(x).coerceIn(0.0, yMax)
                        if (i == 0) path.moveTo(mapX(x), mapY(y)) else path.lineTo(mapX(x), mapY(y))
                    }
                    drawPath(path, color = fn.color, style = Stroke(width = 4.5f, cap = StrokeCap.Round))

                    // Baseline
                    drawLine(Color(0xFF475569), Offset(0f, h), Offset(w, h), strokeWidth = 2.5f)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoyalBlueContainer)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("مجموع المستطيلات", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                    Text(String.format(Locale.US, "%.4f u.a", riemannArea), fontWeight = FontWeight.ExtraBold, color = fn.color)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("التكامل الدقيق ∫", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                    Text(String.format(Locale.US, "%.4f u.a", exactArea), fontWeight = FontWeight.ExtraBold, color = SlateText)
                }
            }

            ExtraLabSlider("الحد الأعلى b", String.format(Locale.US, "%.1f", safeB), upperB, 0.9f..3.0f, fn.color) { upperB = it }
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("عدد المستطيلات n", style = MaterialTheme.typography.labelLarge, color = SlateText, fontWeight = FontWeight.SemiBold)
                    Text("$rects", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, fontWeight = FontWeight.ExtraBold)
                }
                Slider(
                    value = rects.toFloat(),
                    onValueChange = { rects = it.toInt() },
                    valueRange = 4f..36f,
                    colors = SliderDefaults.colors(thumbColor = RoyalBlue, activeTrackColor = RoyalBlue, inactiveTrackColor = DividerGray)
                )
            }
        }
    }
}

@Composable
private fun ExtraLabSlider(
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
            colors = SliderDefaults.colors(thumbColor = tint, activeTrackColor = tint, inactiveTrackColor = DividerGray)
        )
    }
}
