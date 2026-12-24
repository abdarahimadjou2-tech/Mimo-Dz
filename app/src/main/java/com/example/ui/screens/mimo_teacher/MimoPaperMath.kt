package com.example.ui.screens.mimo_teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean, print-grade Paper Mathematics Renderer for Algerian BAC students.
 *
 * Key design principle (zero scrambled text!):
 *  1. Arabic prose ALWAYS renders in natural, single-baseline RTL `Text(...)` with clean
 *     normalized math glyphs (`×`, `−`, `⇒`, `⇔`, `→`).
 *  2. Complex textbook expressions (stacked fractions `a/b`, stacked limits `lim` with `x→...`,
 *     stretched radicals `√(...)`, integrals `∫` with stacked bounds, vectors `AB⃗`, overbars `z̄`)
 *     are placed on their OWN isolated LTR display line (`CenterVertically`), horizontally
 *     scrollable when wide—just like an official printed Algerian Baccalaureate exam sheet!
 */

private val NotebookPaperBg = Color(0xFFFFFDF7)
private val NotebookLineColor = Color(0xFFD6E4F5)
private val NotebookMarginRed = Color(0xFFEFA5A5)
private val NotebookInkBlue = Color(0xFF0F2B66)
private val NotebookBorder = Color(0xFFCBD5E1)
private val DisplayMathBg = Color(0xFFF8FAFC)
private val DisplayMathBorder = Color(0xFFE2E8F0)

private val arabicCharRegex = Regex("[\u0600-\u06FF]")
private val mathDateRegex = Regex("^\\d{4}/\\d{1,2}(?:/\\d{1,2})?$")

private val unicodeSupMap = mapOf(
    '⁰' to '0', '¹' to '1', '²' to '2', '³' to '3', '⁴' to '4',
    '⁵' to '5', '⁶' to '6', '⁷' to '7', '⁸' to '8', '⁹' to '9',
    '⁺' to '+', '⁻' to '-', '⁼' to '=', '⁽' to '(', '⁾' to ')',
    'ⁿ' to 'n', 'ˣ' to 'x', 'ʸ' to 'y', 'ᵃ' to 'a', 'ᵇ' to 'b',
    'ᶜ' to 'c', 'ᵈ' to 'd', 'ᵉ' to 'e', 'ᵏ' to 'k', 'ᵐ' to 'm',
    'ᵖ' to 'p', 'ʳ' to 'r', 'ˢ' to 's', 'ᵗ' to 't', 'ᵘ' to 'u',
    'ᵛ' to 'v', 'ⁱ' to 'i'
)

private val unicodeSubMap = mapOf(
    '₀' to '0', '₁' to '1', '₂' to '2', '₃' to '3', '₄' to '4',
    '₅' to '5', '₆' to '6', '₇' to '7', '₈' to '8', '₉' to '9',
    '₊' to '+', '₋' to '-', 'ₙ' to 'n', 'ₖ' to 'k', 'ₘ' to 'm',
    'ₚ' to 'p', 'ₓ' to 'x', 'ᵢ' to 'i', 'ⱼ' to 'j', 'ₐ' to 'a',
    'ₑ' to 'e', 'ₒ' to 'o', 'ᵣ' to 'r', 'ᵤ' to 'u', 'ᵥ' to 'v'
)

private val mathSetSymbols = setOf('ℕ', 'ℤ', 'ℚ', 'ℝ', 'ℂ')

internal fun containsArabic(text: String): Boolean = arabicCharRegex.containsMatchIn(text)

/** Returns true if a string contains complex 2D textbook notation worth putting on its own LTR line. */
internal fun hasComplexDisplayMath(text: String): Boolean {
    if (text.isEmpty()) return false
    if (mathDateRegex.matches(text.trim())) return false
    return text.contains("lim(") ||
        text.contains("lim (") ||
        text.contains("∫") ||
        text.contains("√(") ||
        text.contains("√[") ||
        text.contains("^(") ||
        text.contains("_") ||
        text.contains('\u20D7') ||
        hasFractionSlash(text)
}

private fun hasFractionSlash(text: String): Boolean {
    var idx = text.indexOf('/')
    while (idx != -1) {
        val before = text.getOrNull(idx - 1)
        val after = text.getOrNull(idx + 1)
        // Skip Arabic words separated by `/` like "علوم/تقني" or "خويا/ختي"
        val isArabicPair = (before != null && before in '\u0600'..'\u06FF') ||
            (after != null && after in '\u0600'..'\u06FF')
        if (!isArabicPair) {
            return true
        }
        idx = text.indexOf('/', idx + 1)
    }
    return false
}

/** Quick check so plain Arabic prose skips parsing completely. */
internal fun hasPaperMathNotation(text: String): Boolean {
    if (text.isEmpty()) return false
    for (c in text) {
        if (c == '/' || c == '^' || c == '_' || c == '√' || c == '∫' || c == '∑' || c == 'Σ' ||
            c == '→' || c == '⇒' || c == '⇔' || c == '≡' || c == '≠' || c == '≤' || c == '≥' ||
            c == '±' || c == '·' || c == '∞' || c == 'π' || c == 'θ' || c == 'Δ' || c == 'ω' ||
            c == 'α' || c == 'β' || c == '∈' || c == '∉' || c == '∀' || c == '∃' || c == '∪' ||
            c == '∩' || c == '⊂' || c == '\u0304' || c == '\u20D7' ||
            c in unicodeSupMap || c in unicodeSubMap || c in mathSetSymbols
        ) {
            return true
        }
    }
    return text.contains("lim") || text.contains("->") || text.contains("=>")
}

/** Sealed AST for textbook paper math layout. */
internal sealed class PaperMathNode {
    data class TextRun(val text: String, val italic: Boolean = false) : PaperMathNode()
    data class Fraction(val num: List<PaperMathNode>, val den: List<PaperMathNode>) : PaperMathNode()
    data class Power(val base: List<PaperMathNode>, val exp: List<PaperMathNode>) : PaperMathNode()
    data class Subscript(val base: List<PaperMathNode>, val sub: List<PaperMathNode>) : PaperMathNode()
    data class Radical(val inner: List<PaperMathNode>) : PaperMathNode()
    data class Limit(val under: List<PaperMathNode>) : PaperMathNode()
    data class Integral(val lower: List<PaperMathNode> = emptyList(), val upper: List<PaperMathNode> = emptyList()) : PaperMathNode()
    data class Overbar(val inner: List<PaperMathNode>) : PaperMathNode()
    data class Vector(val inner: List<PaperMathNode>) : PaperMathNode()
    data class Group(val inner: List<PaperMathNode>, val open: String = "(", val close: String = ")") : PaperMathNode()
}

internal data class MixedMathSegment(val isArabic: Boolean, val text: String)

/** Represents a clean display block: either natural RTL Arabic prose OR a pure LTR textbook formula line. */
internal sealed class StructuredMathLine {
    data class Prose(val text: String) : StructuredMathLine()
    data class Equation(val formula: String) : StructuredMathLine()
}

/**
 * Cleanly normalizes raw string symbols to Algerian paper typography while keeping
 * nonzero set notations like `ℝ*` and `ℂ*` intact.
 */
internal fun normalizePaperMathText(raw: String): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder(raw.length + 8)
    var i = 0
    while (i < raw.length) {
        val c = raw[i]
        when {
            raw.startsWith("<=>", i) -> {
                sb.append(" ⇔ ")
                i += 3
            }
            raw.startsWith("=>", i) -> {
                sb.append(" ⇒ ")
                i += 2
            }
            raw.startsWith("->", i) -> {
                sb.append("→")
                i += 2
            }
            c == '·' -> {
                sb.append("×")
                i++
            }
            c == '*' -> {
                val prev = if (i > 0) raw[i - 1] else '\u0000'
                if (prev in mathSetSymbols) sb.append('*') else sb.append("×")
                i++
            }
            else -> {
                sb.append(c)
                i++
            }
        }
    }
    return sb.toString().replace(Regex("\\s{2,}"), " ").trim()
}

/**
 * Splits a formula string on ` | ` only when NOT inside absolute value bars like `|x - 1|`.
 */
internal fun splitIndependentFormulas(raw: String): List<String> {
    if (!raw.contains(" | ")) return listOf(raw.trim())
    return raw.split(Regex("\\s+\\|\\s+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

private fun findMatchingBracket(s: String, openIdx: Int): Int {
    val open = s[openIdx]
    val close = when (open) {
        '(' -> ')'
        '[' -> ']'
        '{' -> '}'
        else -> return -1
    }
    var depth = 0
    for (i in openIdx until s.length) {
        if (s[i] == open) depth++
        else if (s[i] == close) {
            depth--
            if (depth == 0) return i
        }
    }
    return -1
}

private fun isWordLikeChar(c: Char): Boolean {
    return c.isLetterOrDigit() || c == 'π' || c == 'θ' || c == 'ω' || c == 'α' ||
        c == 'β' || c == 'Δ' || c == '∞' || c == 'δ' || c == 'λ'
}

private fun isMathRelationSplit(node: PaperMathNode): Boolean {
    if (node !is PaperMathNode.TextRun) return false
    val t = node.text.trim()
    return t in setOf(
        "=", "≠", "≡", "≤", "≥", "<", ">", "⇒", "⇔", "→",
        "+", "-", "−", "±", ",", ";", ":", "×", "∈", "∉", "∪", "∩", "⊂",
        "،", "؛", "؟", "!", "?"
    )
}

private fun isTrailingPunctuation(c: Char, next: Char?): Boolean {
    return c == '،' || c == '؛' || c == '؟' || c == '!' || c == '?' ||
        (c == '.' && (next == null || !next.isDigit()))
}

/**
 * Splits a mixed Arabic+Math string cleanly into non-scrambled alternating RTL/LTR chunks.
 */
internal fun tokenizeMixedArabicMath(input: String): List<MixedMathSegment> {
    val text = input.trim()
    if (text.isEmpty()) return emptyList()
    if (!containsArabic(text)) return listOf(MixedMathSegment(isArabic = false, text = text))

    val arabicPhraseRegex = Regex("([\u0600-\u06FF\u064B-\u065F]+(?:[\\s،؛؟!.:]+[\u0600-\u06FF\u064B-\u065F]+)*[،؛؟!.:]*)")
    val rawParts = mutableListOf<MixedMathSegment>()
    var lastEnd = 0
    for (m in arabicPhraseRegex.findAll(text)) {
        if (m.range.first > lastEnd) {
            val chunk = text.substring(lastEnd, m.range.first).trim()
            if (chunk.isNotEmpty()) rawParts.add(MixedMathSegment(isArabic = false, text = chunk))
        }
        rawParts.add(MixedMathSegment(isArabic = true, text = m.value.trim()))
        lastEnd = m.range.last + 1
    }
    if (lastEnd < text.length) {
        val chunk = text.substring(lastEnd).trim()
        if (chunk.isNotEmpty()) rawParts.add(MixedMathSegment(isArabic = false, text = chunk))
    }

    val cleaned = mutableListOf<MixedMathSegment>()
    for (seg in rawParts) {
        val t = seg.text
        if (!seg.isArabic) {
            val onlyPunct = t.all { it in setOf('(', ')', '[', ']', '{', '}', '.', ',', ':', ';', '!', '?', '،', '؛', '؟', '«', '»', '"', '\'', '-', '—', '•') }
            if (onlyPunct && t.length <= 2) {
                cleaned.add(MixedMathSegment(isArabic = true, text = t))
                continue
            }
            var core = t
            var lead = ""
            var trail = ""
            while (core.isNotEmpty() && core.first() in setOf('،', '؛', '؟', '«', '»', '•', ':')) {
                lead += core.first()
                core = core.substring(1).trimStart()
            }
            while (core.isNotEmpty()) {
                val last = core.last()
                val isTrailDot = last == '.' && (core.length < 2 || !core[core.length - 2].isDigit())
                if (last in setOf('،', '؛', '؟', '!', '?', '«', '»', ':') || isTrailDot) {
                    trail = last + trail
                    core = core.dropLast(1).trimEnd()
                } else break
            }
            if (lead.isNotEmpty()) cleaned.add(MixedMathSegment(isArabic = true, text = lead))
            if (core.isNotEmpty()) cleaned.add(MixedMathSegment(isArabic = false, text = core))
            if (trail.isNotEmpty()) cleaned.add(MixedMathSegment(isArabic = true, text = trail))
        } else {
            cleaned.add(seg)
        }
    }

    val merged = mutableListOf<MixedMathSegment>()
    for (seg in cleaned) {
        if (seg.text.isEmpty()) continue
        if (seg.isArabic && merged.isNotEmpty() && merged.last().isArabic) {
            val prev = merged.removeAt(merged.lastIndex)
            merged.add(MixedMathSegment(isArabic = true, text = "${prev.text} ${seg.text}"))
        } else {
            merged.add(seg)
        }
    }
    return merged
}

/**
 * Converts any mixed Arabic + Math paragraph into a clean vertical stack of:
 *  - Smooth native RTL Arabic `Prose` lines (zero scrambling!)
 *  - Isolated centered LTR `Equation` lines (for stacked fractions, limits, integrals, radicals)
 *
 * Simple math symbols inside Arabic prose stay inline in clean normalized Unicode so paragraphs
 * read naturally like a real Algerian BAC exam booklet.
 */
internal fun extractStructuredMathLines(raw: String): List<StructuredMathLine> {
    val text = raw.trim()
    if (text.isEmpty()) return emptyList()
    if (!containsArabic(text)) {
        return listOf(StructuredMathLine.Equation(text))
    }
    if (!hasComplexDisplayMath(text)) {
        return listOf(StructuredMathLine.Prose(normalizeArabicProseMath(text)))
    }

    val segments = tokenizeMixedArabicMath(text)
    val lines = mutableListOf<StructuredMathLine>()
    val proseBuffer = StringBuilder()

    fun flushProse() {
        val p = proseBuffer.toString().replace(Regex("\\s{2,}"), " ").trim()
        if (p.isNotEmpty() && !p.all { it in setOf(':', '،', '؛', '.', '•') }) {
            lines.add(StructuredMathLine.Prose(normalizeArabicProseMath(p)))
        }
        proseBuffer.clear()
    }

    for (seg in segments) {
        if (seg.isArabic) {
            if (proseBuffer.isNotEmpty()) proseBuffer.append(' ')
            proseBuffer.append(seg.text)
        } else if (hasComplexDisplayMath(seg.text)) {
            flushProse()
            lines.add(StructuredMathLine.Equation(seg.text))
        } else {
            // Simple inline math token (e.g. "x = 1", "eˣ > 0", "α") stays smoothly in prose!
            if (proseBuffer.isNotEmpty()) proseBuffer.append(' ')
            proseBuffer.append(normalizePaperMathText(seg.text))
        }
    }
    flushProse()
    return lines
}

internal fun normalizeArabicProseMath(text: String): String {
    return text
        .replace("·", "×")
        .replace("<=>", "⇔")
        .replace("=>", "⇒")
        .replace("->", "→")
        .replace(Regex("\\s{2,}"), " ")
        .trim()
}

/** Parse a compact LTR math expression string into structured PaperMathNode AST. */
internal fun parsePaperMath(raw: String): List<PaperMathNode> {
    val normalized = normalizePaperMathText(raw)
    if (normalized.isEmpty()) return emptyList()
    if (mathDateRegex.matches(normalized)) {
        return listOf(PaperMathNode.TextRun(normalized, italic = false))
    }

    val s = normalized
    val atoms = mutableListOf<PaperMathNode>()
    var i = 0
    while (i < s.length) {
        val c = s[i]

        // Combining right arrow above (vector notation: AB⃗, AC⃗, u⃗, DM⃗)
        if (c == '\u20D7' && atoms.isNotEmpty()) {
            val vecChars = mutableListOf<PaperMathNode>()
            while (atoms.isNotEmpty()) {
                val last = atoms.last()
                if (last is PaperMathNode.TextRun && last.text.isNotEmpty() && last.text.all { it.isLetter() } &&
                    last.text !in setOf("lim", "ln", "exp", "cos", "sin", "tan", "arg", "mod", "PGCD", "PPCM")
                ) {
                    vecChars.add(0, atoms.removeAt(atoms.lastIndex))
                } else break
            }
            if (vecChars.isNotEmpty()) atoms.add(PaperMathNode.Vector(vecChars))
            i++
            continue
        }

        // Combining overline for conjugate z̄
        if (i + 1 < s.length && s[i + 1] == '\u0304') {
            atoms.add(PaperMathNode.Overbar(listOf(PaperMathNode.TextRun(c.toString(), italic = c.isLetter()))))
            i += 2
            continue
        }

        // Limit notation: lim(x→+∞), lim(n→+∞), lim(0⁺), lim(+∞)
        if (s.startsWith("lim(", i) || s.startsWith("lim (", i)) {
            val openIdx = s.indexOf('(', i)
            val end = findMatchingBracket(s, openIdx)
            if (end != -1) {
                val rawUnder = s.substring(openIdx + 1, end).trim()
                val isStandaloneExpr = !rawUnder.contains("→") &&
                    (rawUnder.contains("/") || (rawUnder.contains("x") && !rawUnder.startsWith("x→") && rawUnder.length > 3))
                if (!isStandaloneExpr) {
                    val prettyUnder = if (!rawUnder.contains("→") &&
                        (rawUnder.contains("∞") || rawUnder == "0" || rawUnder == "0⁺" || rawUnder == "0⁻")
                    ) {
                        "→$rawUnder"
                    } else rawUnder
                    atoms.add(PaperMathNode.Limit(parsePaperMath(prettyUnder)))
                    i = end + 1
                    continue
                }
            }
        }

        // Integral notation: ∫_a^b, ∫₀¹, ∫₀^(π/2), ∫₀^(e−1), ∫₋ₐᵃ, ∫₁ᵉ
        if (c == '∫') {
            var j = i + 1
            var lower = emptyList<PaperMathNode>()
            var upper = emptyList<PaperMathNode>()

            if (j < s.length && s[j] == '_') {
                j++
                if (j < s.length && s[j] == '(') {
                    val end = findMatchingBracket(s, j)
                    if (end != -1) {
                        lower = parsePaperMath(s.substring(j + 1, end))
                        j = end + 1
                    }
                } else {
                    val start = j
                    while (j < s.length && s[j] != '^' && !s[j].isWhitespace()) j++
                    lower = parsePaperMath(s.substring(start, j))
                }
            } else if (j < s.length && s[j] in unicodeSubMap) {
                val sb = StringBuilder()
                while (j < s.length && s[j] in unicodeSubMap) {
                    sb.append(unicodeSubMap[s[j]])
                    j++
                }
                lower = parsePaperMath(sb.toString())
            }

            if (j < s.length && s[j] == '^') {
                j++
                if (j < s.length && s[j] == '(') {
                    val end = findMatchingBracket(s, j)
                    if (end != -1) {
                        upper = parsePaperMath(s.substring(j + 1, end))
                        j = end + 1
                    }
                } else {
                    val start = j
                    while (j < s.length && !s[j].isWhitespace()) j++
                    upper = parsePaperMath(s.substring(start, j))
                }
            } else if (j < s.length && s[j] in unicodeSupMap) {
                val sb = StringBuilder()
                while (j < s.length && s[j] in unicodeSupMap) {
                    sb.append(unicodeSupMap[s[j]])
                    j++
                }
                upper = parsePaperMath(sb.toString())
            }

            atoms.add(PaperMathNode.Integral(lower, upper))
            i = j
            continue
        }

        // Radical: √(...), √[...], √|...|, or √atom
        if (c == '√') {
            var j = i + 1
            if (j < s.length && (s[j] == '(' || s[j] == '[')) {
                val end = findMatchingBracket(s, j)
                if (end != -1) {
                    atoms.add(PaperMathNode.Radical(parsePaperMath(s.substring(j + 1, end))))
                    i = end + 1
                    continue
                }
            }
            if (j < s.length && s[j] == '|') {
                val end = s.indexOf('|', j + 1)
                if (end != -1) {
                    atoms.add(PaperMathNode.Radical(listOf(PaperMathNode.Group(parsePaperMath(s.substring(j + 1, end)), "|", "|"))))
                    i = end + 1
                    continue
                }
            }
            val start = j
            while (j < s.length && isWordLikeChar(s[j])) j++
            if (j > start) {
                atoms.add(PaperMathNode.Radical(parsePaperMath(s.substring(start, j))))
                i = j
                continue
            }
            atoms.add(PaperMathNode.TextRun("√"))
            i++
            continue
        }

        // Explicit superscript ^(...) or ^token
        if (c == '^' && atoms.isNotEmpty()) {
            var j = i + 1
            val expNodes = if (j < s.length && s[j] == '(') {
                val end = findMatchingBracket(s, j)
                if (end != -1) {
                    j = end + 1
                    parsePaperMath(s.substring(i + 2, end))
                } else emptyList()
            } else {
                val start = j
                while (j < s.length && (isWordLikeChar(s[j]) || s[j] == '-' || s[j] == '−' || s[j] == '+' || s[j] in unicodeSubMap)) j++
                parsePaperMath(s.substring(start, j))
            }
            if (expNodes.isNotEmpty()) {
                val prev = atoms.removeAt(atoms.lastIndex)
                atoms.add(PaperMathNode.Power(listOf(prev), expNodes))
                i = j
                continue
            }
        }

        // Explicit subscript _(...) or _token
        if (c == '_' && atoms.isNotEmpty()) {
            var j = i + 1
            val subNodes = if (j < s.length && s[j] == '(') {
                val end = findMatchingBracket(s, j)
                if (end != -1) {
                    j = end + 1
                    parsePaperMath(s.substring(i + 2, end))
                } else emptyList()
            } else {
                val start = j
                while (j < s.length && (s[j].isLetterOrDigit() || s[j] in unicodeSubMap || s[j] == '+' || s[j] == '-' || s[j] == '−')) j++
                parsePaperMath(s.substring(start, j))
            }
            if (subNodes.isNotEmpty()) {
                val prev = atoms.removeAt(atoms.lastIndex)
                atoms.add(PaperMathNode.Subscript(listOf(prev), subNodes))
                i = j
                continue
            }
        }

        // Unicode superscript sequence -> real raised Power!
        if (c in unicodeSupMap && atoms.isNotEmpty()) {
            val sb = StringBuilder()
            var j = i
            while (j < s.length && s[j] in unicodeSupMap) {
                sb.append(unicodeSupMap[s[j]])
                j++
            }
            val prev = atoms.removeAt(atoms.lastIndex)
            atoms.add(PaperMathNode.Power(listOf(prev), parsePaperMath(sb.toString())))
            i = j
            continue
        }

        // Unicode subscript sequence -> real lowered Subscript!
        if (c in unicodeSubMap && atoms.isNotEmpty()) {
            val sb = StringBuilder()
            var j = i
            while (j < s.length && s[j] in unicodeSubMap) {
                sb.append(unicodeSubMap[s[j]])
                j++
            }
            val prev = atoms.removeAt(atoms.lastIndex)
            atoms.add(PaperMathNode.Subscript(listOf(prev), parsePaperMath(sb.toString())))
            i = j
            continue
        }

        // Bracketed groups: (...), [...], {...}
        if (c == '(' || c == '[' || c == '{') {
            val end = findMatchingBracket(s, i)
            if (end != -1) {
                val close = s[end].toString()
                val inner = s.substring(i + 1, end)
                atoms.add(PaperMathNode.Group(parsePaperMath(inner), c.toString(), close))
                i = end + 1
                continue
            }
        }

        // Fraction slash marker
        if (c == '/') {
            atoms.add(PaperMathNode.TextRun("/"))
            i++
            continue
        }

        // Whitespace
        if (c.isWhitespace()) {
            if (atoms.isNotEmpty() && (atoms.last() as? PaperMathNode.TextRun)?.text != " ") {
                atoms.add(PaperMathNode.TextRun(" "))
            }
            i++
            continue
        }

        // Known upright math operators / functions
        val matchedFunc = listOf("PGCD", "PPCM", "ln", "exp", "cos", "sin", "tan", "arg", "mod", "lim", "Re", "Im", "rad").firstOrNull { fn ->
            s.startsWith(fn, i) && (i + fn.length >= s.length || !s[i + fn.length].isLetter())
        }
        if (matchedFunc != null) {
            atoms.add(PaperMathNode.TextRun(matchedFunc, italic = false))
            i += matchedFunc.length
            continue
        }

        val nextChar = if (i + 1 < s.length) s[i + 1] else null
        if (isTrailingPunctuation(c, nextChar)) {
            atoms.add(PaperMathNode.TextRun(c.toString(), italic = false))
            i++
            continue
        }

        if (c in listOf('=', '≠', '≡', '≤', '≥', '<', '>', '⇒', '⇔', '+', '-', '−', '±', ',', ';', ':', '×', '→', '∈', '∉', '∀', '∃', '∪', '∩', '⊂')) {
            atoms.add(PaperMathNode.TextRun(if (c == '-') "−" else c.toString()))
            i++
            continue
        }

        if (c.isDigit() || (c == '.' && nextChar != null && nextChar.isDigit())) {
            val start = i
            while (i < s.length && (s[i].isDigit() || (s[i] == '.' && i + 1 < s.length && s[i + 1].isDigit()))) i++
            atoms.add(PaperMathNode.TextRun(s.substring(start, i), italic = false))
            continue
        }

        if (c.isLetter() && c.code < 0x0600) {
            atoms.add(PaperMathNode.TextRun(c.toString(), italic = c !in mathSetSymbols))
            i++
            continue
        }

        atoms.add(PaperMathNode.TextRun(c.toString(), italic = false))
        i++
    }

    return collapseFractions(atoms)
}

private fun isFractionBoundary(node: PaperMathNode): Boolean {
    if (node is PaperMathNode.TextRun) {
        val t = node.text
        if (t == " " || t == ".") return true
    }
    return isMathRelationSplit(node)
}

private fun collapseFractions(input: List<PaperMathNode>): List<PaperMathNode> {
    val result = mutableListOf<PaperMathNode>()
    var i = 0
    while (i < input.size) {
        val node = input[i]
        if (node is PaperMathNode.TextRun && node.text == "/") {
            while (result.isNotEmpty() && (result.last() as? PaperMathNode.TextRun)?.text == " ") {
                result.removeAt(result.lastIndex)
            }
            val num = mutableListOf<PaperMathNode>()
            while (result.isNotEmpty()) {
                val last = result.last()
                if (isFractionBoundary(last)) break
                num.add(0, result.removeAt(result.lastIndex))
            }
            var j = i + 1
            while (j < input.size && (input[j] as? PaperMathNode.TextRun)?.text == " ") j++
            val den = mutableListOf<PaperMathNode>()
            while (j < input.size) {
                val next = input[j]
                if (isFractionBoundary(next)) break
                den.add(next)
                j++
            }
            if (num.isNotEmpty() && den.isNotEmpty()) {
                val cleanNum = if (num.size == 1 && num[0] is PaperMathNode.Group &&
                    ((num[0] as PaperMathNode.Group).open == "(" || (num[0] as PaperMathNode.Group).open == "[")
                ) {
                    (num[0] as PaperMathNode.Group).inner
                } else num
                val cleanDen = if (den.size == 1 && den[0] is PaperMathNode.Group &&
                    ((den[0] as PaperMathNode.Group).open == "(" || (den[0] as PaperMathNode.Group).open == "[")
                ) {
                    (den[0] as PaperMathNode.Group).inner
                } else den
                result.add(PaperMathNode.Fraction(cleanNum, cleanDen))
                i = j
                continue
            } else {
                result.addAll(num)
                result.add(node)
                result.addAll(den)
                i = j
                continue
            }
        } else {
            result.add(node)
            i++
        }
    }
    return result
}

/**
 * Clean, zero-scramble text + display-math renderer.
 *  - Pure Arabic or simple prose -> smooth native RTL `Text(...)` with clean symbols.
 *  - Pure math expression (quiz option, formula) -> centered/aligned LTR textbook `Row`.
 *  - Mixed prose with complex math (fractions, limits, integrals, radicals) -> clean vertical
 *    stack of smooth RTL Arabic prose + dedicated centered LTR equation box!
 */
@Composable
fun MimoPaperMathText(
    text: String,
    color: Color = Color(0xFF1E293B),
    mathColor: Color = NotebookInkBlue,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    mathFontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Start,
    isHistGeo: Boolean = false,
    lineHeight: TextUnit = TextUnit.Unspecified,
    modifier: Modifier = Modifier
) {
    if (text.isEmpty()) return
    if (isHistGeo || !hasPaperMathNotation(text)) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            lineHeight = lineHeight,
            modifier = modifier
        )
        return
    }

    val lines = remember(text) { extractStructuredMathLines(text) }

    // Fast path 1: single clean RTL prose paragraph (zero FlowRow scrambling!)
    if (lines.size == 1 && lines[0] is StructuredMathLine.Prose) {
        Text(
            text = (lines[0] as StructuredMathLine.Prose).text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight else (fontSize.value + 7f).sp,
            modifier = modifier
        )
        return
    }

    // Fast path 2: pure math expression (e.g. quiz option like `π/3`, `lim(x→0) (eˣ−1)/x`)
    if (lines.size == 1 && lines[0] is StructuredMathLine.Equation) {
        val formula = (lines[0] as StructuredMathLine.Equation).formula
        val nodes = remember(formula) { parsePaperMath(formula) }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = when (textAlign) {
                    TextAlign.Center -> Arrangement.Center
                    TextAlign.End -> Arrangement.End
                    else -> Arrangement.Start
                }
            ) {
                RenderPaperMathNodes(
                    nodes = nodes,
                    color = mathColor,
                    fontSize = fontSize,
                    fontWeight = mathFontWeight
                )
            }
        }
        return
    }

    // Structured multi-line path: crisp RTL prose lines + clean isolated LTR equation boxes!
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = when (textAlign) {
            TextAlign.Center -> Alignment.CenterHorizontally
            else -> Alignment.Start
        }
    ) {
        lines.forEach { line ->
            when (line) {
                is StructuredMathLine.Prose -> {
                    Text(
                        text = line.text,
                        color = color,
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        textAlign = textAlign,
                        lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight else (fontSize.value + 7f).sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is StructuredMathLine.Equation -> {
                    MimoDisplayEquationPill(
                        formula = line.formula,
                        inkColor = mathColor,
                        fontSize = (fontSize.value + 1f).sp,
                        fontWeight = mathFontWeight
                    )
                }
            }
        }
    }
}

/** Crisp, textbook-style centered LTR equation container (no heavy notebook clutter). */
@Composable
fun MimoDisplayEquationPill(
    formula: String,
    inkColor: Color = NotebookInkBlue,
    fontSize: TextUnit = 15.5.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    val nodes = remember(formula) { parsePaperMath(formula) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = DisplayMathBg,
        border = BorderStroke(1.dp, DisplayMathBorder)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RenderPaperMathNodes(
                        nodes = nodes,
                        color = inkColor,
                        fontSize = fontSize,
                        fontWeight = fontWeight
                    )
                }
            }
        }
    }
}

/** Pure LTR inline math expression (great for Lab chips like `π/4`, `1/x`, `eˣ`). */
@Composable
fun MimoInlineMath(
    formula: String,
    color: Color = NotebookInkBlue,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    val nodes = remember(formula) { parsePaperMath(formula) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RenderPaperMathNodes(
                nodes = nodes,
                color = color,
                fontSize = fontSize,
                fontWeight = fontWeight
            )
        }
    }
}

/**
 * Renders standalone featured formulas inside a warm, ruled Algerian notebook paper card ("ورقة الكراس").
 * Handles History/Geography non-math strings gracefully by keeping RTL Arabic clean!
 */
@Composable
fun MimoNotebookFormulaCard(
    formula: String,
    accentColor: Color = NotebookInkBlue,
    title: String? = null,
    isHistGeo: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (formula.isBlank()) return

    val lines = remember(formula) { splitIndependentFormulas(formula) }
    val resolvedInk = if (accentColor == Color(0xFF1877F2)) NotebookInkBlue else accentColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isHistGeo) Color(0xFFFFFBEB) else NotebookPaperBg)
            .border(
                BorderStroke(1.dp, if (isHistGeo) Color(0xFFFCD34D).copy(alpha = 0.7f) else NotebookBorder),
                RoundedCornerShape(14.dp)
            )
            .drawBehind {
                if (!isHistGeo) {
                    val spacing = 22.dp.toPx()
                    var y = spacing
                    while (y < size.height) {
                        drawLine(
                            color = NotebookLineColor.copy(alpha = 0.5f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                        y += spacing
                    }
                    val marginX = 22.dp.toPx()
                    drawLine(
                        color = NotebookMarginRed.copy(alpha = 0.7f),
                        start = Offset(marginX, 0f),
                        end = Offset(marginX, size.height),
                        strokeWidth = 1.5f
                    )
                }
            }
            .padding(
                start = if (isHistGeo) 12.dp else 30.dp,
                end = 12.dp,
                top = if (compact) 8.dp else 12.dp,
                bottom = if (compact) 8.dp else 12.dp
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 9.dp),
            horizontalAlignment = if (isHistGeo) Alignment.CenterHorizontally else Alignment.Start
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    color = accentColor.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }

            if (isHistGeo) {
                Text(
                    text = formula,
                    color = Color(0xFF78350F),
                    fontSize = if (compact) 13.sp else 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                lines.forEach { line ->
                    val hasArabic = containsArabic(line)
                    if (hasArabic) {
                        MimoPaperMathText(
                            text = line,
                            color = Color(0xFF1E293B),
                            mathColor = resolvedInk,
                            fontSize = if (compact) 13.5.sp else 15.sp,
                            fontWeight = FontWeight.Bold,
                            mathFontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        val nodes = remember(line) { parsePaperMath(line) }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RenderPaperMathNodes(
                                        nodes = nodes,
                                        color = resolvedInk,
                                        fontSize = if (compact) 14.5.sp else 16.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderPaperMathNodes(
    nodes: List<PaperMathNode>,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Bold
) {
    nodes.forEach { node ->
        when (node) {
            is PaperMathNode.TextRun -> {
                val isOp = node.text in setOf("=", "≠", "≡", "≤", "≥", "<", ">", "⇒", "⇔", "+", "−", "±", "×", "→", "∈", "∉", "∪", "∩")
                Text(
                    text = if (isOp) " ${node.text} " else node.text,
                    color = color,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
                    fontFamily = if (node.italic) FontFamily.Serif else FontFamily.SansSerif,
                    maxLines = 1
                )
            }
            is PaperMathNode.Fraction -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(IntrinsicSize.Max)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 3.dp)
                    ) {
                        RenderPaperMathNodes(
                            nodes = node.num,
                            color = color,
                            fontSize = fontSize * 0.80f,
                            fontWeight = fontWeight
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(vertical = 1.5.dp)
                            .fillMaxWidth()
                            .widthIn(min = 18.dp)
                            .height(1.5.dp)
                            .background(color)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 3.dp)
                    ) {
                        RenderPaperMathNodes(
                            nodes = node.den,
                            color = color,
                            fontSize = fontSize * 0.80f,
                            fontWeight = fontWeight
                        )
                    }
                }
            }
            is PaperMathNode.Power -> {
                Row(verticalAlignment = Alignment.Top) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                        RenderPaperMathNodes(nodes = node.base, color = color, fontSize = fontSize, fontWeight = fontWeight)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 5.dp)) {
                        RenderPaperMathNodes(nodes = node.exp, color = color, fontSize = fontSize * 0.68f, fontWeight = fontWeight)
                    }
                }
            }
            is PaperMathNode.Subscript -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 2.dp)) {
                        RenderPaperMathNodes(nodes = node.base, color = color, fontSize = fontSize, fontWeight = fontWeight)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 5.dp)) {
                        RenderPaperMathNodes(nodes = node.sub, color = color, fontSize = fontSize * 0.68f, fontWeight = fontWeight)
                    }
                }
            }
            is PaperMathNode.Radical -> {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .height(IntrinsicSize.Min)
                ) {
                    Canvas(modifier = Modifier.width(10.dp).fillMaxHeight()) {
                        val p = Path().apply {
                            moveTo(0f, size.height * 0.56f)
                            lineTo(size.width * 0.30f, size.height * 0.90f)
                            lineTo(size.width, size.height * 0.06f)
                        }
                        drawPath(
                            path = p,
                            color = color,
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .background(color)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp)
                        ) {
                            RenderPaperMathNodes(nodes = node.inner, color = color, fontSize = fontSize * 0.94f, fontWeight = fontWeight)
                        }
                    }
                }
            }
            is PaperMathNode.Limit -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 3.dp)
                ) {
                    Text(
                        text = "lim",
                        color = color,
                        fontSize = fontSize * 0.94f,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RenderPaperMathNodes(nodes = node.under, color = color, fontSize = fontSize * 0.64f, fontWeight = fontWeight)
                    }
                }
            }
            is PaperMathNode.Integral -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "∫",
                        color = color,
                        fontSize = fontSize * 1.48f,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Normal
                    )
                    if (node.lower.isNotEmpty() || node.upper.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier.padding(start = 1.dp)
                        ) {
                            if (node.upper.isNotEmpty()) {
                                Row { RenderPaperMathNodes(nodes = node.upper, color = color, fontSize = fontSize * 0.60f, fontWeight = fontWeight) }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (node.lower.isNotEmpty()) {
                                Row { RenderPaperMathNodes(nodes = node.lower, color = color, fontSize = fontSize * 0.60f, fontWeight = fontWeight) }
                            }
                        }
                    }
                }
            }
            is PaperMathNode.Overbar -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(IntrinsicSize.Max)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(min = 10.dp).height(1.4.dp).background(color))
                    Row(modifier = Modifier.padding(horizontal = 1.dp)) {
                        RenderPaperMathNodes(nodes = node.inner, color = color, fontSize = fontSize, fontWeight = fontWeight)
                    }
                }
            }
            is PaperMathNode.Vector -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(IntrinsicSize.Max).padding(horizontal = 1.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(5.dp)) {
                        val y = size.height * 0.6f
                        drawLine(color, Offset(0f, y), Offset(size.width, y), 1.4.dp.toPx(), StrokeCap.Round)
                        drawLine(color, Offset(size.width, y), Offset(size.width - 3.5.dp.toPx(), y - 2.5.dp.toPx()), 1.4.dp.toPx(), StrokeCap.Round)
                        drawLine(color, Offset(size.width, y), Offset(size.width - 3.5.dp.toPx(), y + 2.5.dp.toPx()), 1.4.dp.toPx(), StrokeCap.Round)
                    }
                    Row(modifier = Modifier.padding(horizontal = 1.dp)) {
                        RenderPaperMathNodes(nodes = node.inner, color = color, fontSize = fontSize, fontWeight = fontWeight)
                    }
                }
            }
            is PaperMathNode.Group -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(node.open, color = color, fontSize = fontSize * 1.04f, fontWeight = FontWeight.Bold)
                    RenderPaperMathNodes(nodes = node.inner, color = color, fontSize = fontSize, fontWeight = fontWeight)
                    Text(node.close, color = color, fontSize = fontSize * 1.04f, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Renders an authentic Algerian BAC "جدول التغيرات" (Variation Table) right on notebook paper!
 */
@Composable
fun MimoVariationTableCard(
    title: String,
    xValues: List<String>,
    signSegments: List<String>,
    variationPoints: List<Pair<String, Boolean>>, // value to isHigh
    accentColor: Color = NotebookInkBlue,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NotebookPaperBg,
        border = BorderStroke(1.2.dp, NotebookBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MimoPaperMathText(
                text = title,
                color = accentColor,
                mathColor = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                mathFontWeight = FontWeight.ExtraBold
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF475569))
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Box(
                            modifier = Modifier.width(48.dp).fillMaxHeight().border(0.5.dp, Color(0xFF94A3B8)).padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("x", fontStyle = FontStyle.Italic, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = NotebookInkBlue)
                        }
                        Row(
                            modifier = Modifier.weight(1f).border(0.5.dp, Color(0xFF94A3B8)).padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            xValues.forEach { xv ->
                                MimoInlineMath(formula = xv, color = NotebookInkBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Box(
                            modifier = Modifier.width(48.dp).fillMaxHeight().border(0.5.dp, Color(0xFF94A3B8)).padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("f'(x)", fontStyle = FontStyle.Italic, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = NotebookInkBlue, fontSize = 12.sp)
                        }
                        Row(
                            modifier = Modifier.weight(1f).border(0.5.dp, Color(0xFF94A3B8)).padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            signSegments.forEach { seg ->
                                Text(
                                    seg,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = when (seg) {
                                        "+" -> Color(0xFF059669)
                                        "−", "-" -> Color(0xFFDC2626)
                                        else -> Color(0xFF475569)
                                    }
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                        Box(
                            modifier = Modifier.width(48.dp).fillMaxHeight().border(0.5.dp, Color(0xFF94A3B8)).padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("f(x)", fontStyle = FontStyle.Italic, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = NotebookInkBlue, fontSize = 12.sp)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().border(0.5.dp, Color(0xFF94A3B8))) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val count = variationPoints.size
                                if (count >= 2) {
                                    val padX = 28.dp.toPx()
                                    val usableW = size.width - padX * 2
                                    for (idx in 0 until count - 1) {
                                        val x1 = padX + usableW * (idx.toFloat() / (count - 1)) + 18.dp.toPx()
                                        val x2 = padX + usableW * ((idx + 1).toFloat() / (count - 1)) - 18.dp.toPx()
                                        val y1 = if (variationPoints[idx].second) 18.dp.toPx() else size.height - 18.dp.toPx()
                                        val y2 = if (variationPoints[idx + 1].second) 18.dp.toPx() else size.height - 18.dp.toPx()
                                        drawLine(
                                            color = accentColor,
                                            start = Offset(x1, y1),
                                            end = Offset(x2, y2),
                                            strokeWidth = 2.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                        val dir = if (y2 < y1) -1f else 1f
                                        drawLine(accentColor, Offset(x2, y2), Offset(x2 - 8.dp.toPx(), y2), 2.dp.toPx(), StrokeCap.Round)
                                        drawLine(accentColor, Offset(x2, y2), Offset(x2 - 2.dp.toPx(), y2 - dir * 8.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.matchParentSize().padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                variationPoints.forEach { (label, isHigh) ->
                                    Box(
                                        modifier = Modifier.fillMaxHeight(),
                                        contentAlignment = if (isHigh) Alignment.TopCenter else Alignment.BottomCenter
                                    ) {
                                        MimoInlineMath(
                                            formula = label,
                                            color = accentColor,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
