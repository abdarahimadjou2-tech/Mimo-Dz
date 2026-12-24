package com.example.ui.screens.mimo_teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.teacher.MathMascotMood
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float
)

/**
 * Interactive graph-paper / ruled-paper scratchpad ("مسودة الكراس") so students can write
 * equations, sketch curves, and work out steps with their finger just like on real exam paper.
 */
@Composable
fun MimoScratchpadDialog(
    studentName: String,
    pinnedTitle: String = "مسودة الكراس",
    pinnedFormula: String = "",
    onDismiss: () -> Unit
) {
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    var penColorIndex by remember { mutableIntStateOf(0) }
    var isGridPaper by remember { mutableStateOf(true) }

    val penColors = listOf(
        Color(0xFF0F2B66) to "زرقاء",
        Color(0xFF0F172A) to "أسود",
        Color(0xFFDC2626) to "أحمر",
        Color(0xFF047857) to "أخضر"
    )
    val currentColor = penColors[penColorIndex].first

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(22.dp),
            color = CardWhite,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        MimoTeacherMascot(mood = MathMascotMood.HAPPY, size = 38.dp)
                        Column {
                            Text(
                                text = "✏️ مسودة الكراس • $pinnedTitle",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateText,
                                maxLines = 1
                            )
                            Text(
                                text = "جرّب تحل بيدك يا $studentName… الكتابة تثبّت الفهم!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_scratchpad_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق المسودة", tint = SlateText)
                    }
                }

                // Pinned formula preview on notebook card
                if (pinnedFormula.isNotBlank()) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                        MimoNotebookFormulaCard(
                            formula = pinnedFormula,
                            compact = true
                        )
                    }
                }

                // Toolbar: Pen colors + paper toggle + undo + clear
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        penColors.forEachIndexed { idx, (color, label) ->
                            val selected = idx == penColorIndex
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color(0xFFFBBF24) else DividerGray,
                                        shape = CircleShape
                                    )
                                    .clickable { penColorIndex = idx }
                                    .testTag("scratch_pen_$idx")
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { isGridPaper = !isGridPaper }
                                .testTag("scratch_grid_toggle"),
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isGridPaper) "مربعات" else "سطور",
                                color = RoyalBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                            modifier = Modifier.testTag("scratch_undo_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "تراجع", tint = SlateText)
                        }
                        IconButton(
                            onClick = { strokes.clear(); activePoints.clear() },
                            modifier = Modifier.testTag("scratch_clear_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "مسح الورقة", tint = Color(0xFFDC2626))
                        }
                    }
                }

                // Actual drawable notebook canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFDF7))
                        .border(BorderStroke(1.2.dp, Color(0xFFCBD5E1)), RoundedCornerShape(16.dp))
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentColor) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        activePoints.clear()
                                        activePoints.add(start)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        activePoints.add(change.position)
                                    },
                                    onDragEnd = {
                                        if (activePoints.isNotEmpty()) {
                                            strokes.add(DrawStroke(activePoints.toList(), currentColor, 5.5f))
                                            activePoints.clear()
                                        }
                                    },
                                    onDragCancel = {
                                        activePoints.clear()
                                    }
                                )
                            }
                    ) {
                        val step = 26.dp.toPx()
                        // Horizontal blue lines
                        var y = step
                        while (y < size.height) {
                            drawLine(
                                color = Color(0xFFD6E4F5),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.2f
                            )
                            y += step
                        }
                        // Vertical grid lines (graph paper mode)
                        if (isGridPaper) {
                            var x = step
                            while (x < size.width) {
                                drawLine(
                                    color = Color(0xFFD6E4F5).copy(alpha = 0.65f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f
                                )
                                x += step
                            }
                        }
                        // Classic red margin line on the left
                        val marginX = 34.dp.toPx()
                        drawLine(
                            color = Color(0xFFEFA5A5),
                            start = Offset(marginX, 0f),
                            end = Offset(marginX, size.height),
                            strokeWidth = 2f
                        )

                        // Completed strokes
                        strokes.forEach { stroke ->
                            if (stroke.points.size == 1) {
                                drawCircle(stroke.color, stroke.widthPx / 2f, stroke.points.first())
                            } else if (stroke.points.size > 1) {
                                val path = Path().apply {
                                    moveTo(stroke.points[0].x, stroke.points[0].y)
                                    for (i in 1 until stroke.points.size) {
                                        lineTo(stroke.points[i].x, stroke.points[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = stroke.color,
                                    style = Stroke(width = stroke.widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }

                        // Active dragging stroke
                        if (activePoints.size > 1) {
                            val path = Path().apply {
                                moveTo(activePoints[0].x, activePoints[0].y)
                                for (i in 1 until activePoints.size) {
                                    lineTo(activePoints[i].x, activePoints[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = currentColor,
                                style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    if (strokes.isEmpty() && activePoints.isEmpty()) {
                        Text(
                            text = "اكتب حسابك هنا بإصبعك كيما في ورقة الباك…",
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}
