package com.dreamdiffusion.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.ui.theme.DreamColors

private val bustFullTokenRegex = Regex(
    "(?i)\\b(breast|breasts|bust|busty|bustline|cleavage|bosom|decolletage|décolletage)\\b"
)

private val bustChestSpanRegex = Regex(
    "(?i)\\b(?:(?:extra|very|flat|full|fuller|large|small|modest|medium|heavy|broad|narrow|wide|upper|lower|soft|firm|high-set|low-set|relaxed|shallow|proportionate|voluptuous)\\s+)*chest(?:\\s+(?:placement|fullness))?\\b"
)

private val weightWrapperStartRegex = Regex("^[\\(\\[]+")
private val weightWrapperEndRegex = Regex("(?::\\s*[0-9]+(?:\\.[0-9]+)?)?[\\)\\]]+$")

private fun unwrapWeight(token: String): String {
    var s = token.trim()
    while (true) {
        val next = weightWrapperStartRegex.replace(weightWrapperEndRegex.replace(s, ""), "").trim()
        if (next == s) return s
        s = next
    }
}

/**
 * Highlights breast/bust-related segments of a prompt in green while preserving exact
 * 1:1 character offsets (safe for both Text display and VisualTransformation).
 */
fun buildHighlightedPrompt(
    text: String,
    bustColor: Color = DreamColors.BustGreen,
    baseColor: Color? = null,
    boldBust: Boolean = true,
    softBackground: Color? = null
): AnnotatedString = buildAnnotatedString {
    append(text)
    if (baseColor != null && text.isNotEmpty()) {
        addStyle(SpanStyle(color = baseColor), 0, text.length)
    }
    if (text.isEmpty()) return@buildAnnotatedString

    val bustStyle = SpanStyle(
        color = bustColor,
        fontWeight = if (boldBust) FontWeight.SemiBold else null,
        background = softBackground ?: Color.Unspecified
    )
    val knownKeys = PromptChipCatalog.bustHighlightTokenKeys

    var segStart = 0
    val n = text.length
    while (segStart <= n) {
        val commaIdx = text.indexOf(',', segStart)
        val segEnd = if (commaIdx == -1) n else commaIdx

        var tStart = segStart
        while (tStart < segEnd && text[tStart].isWhitespace()) tStart++
        var tEnd = segEnd
        while (tEnd > tStart && text[tEnd - 1].isWhitespace()) tEnd--

        if (tEnd > tStart) {
            val raw = text.substring(tStart, tEnd)
            val unwrapped = unwrapWeight(raw)
            val normKey = PromptChipCatalog.normalizeTokenKey(unwrapped)
            if (normKey in knownKeys || bustFullTokenRegex.containsMatchIn(raw)) {
                addStyle(bustStyle, tStart, tEnd)
            } else {
                for (m in bustChestSpanRegex.findAll(raw)) {
                    addStyle(bustStyle, tStart + m.range.first, tStart + m.range.last + 1)
                }
            }
        }
        if (commaIdx == -1) break
        segStart = commaIdx + 1
    }
}

fun buildOptionTitleWithSubLabel(
    label: String,
    subLabel: String?,
    subLabelColor: Long?,
    baseColor: Color? = null
): AnnotatedString {
    val cleanLabel = label.replace("\n", " ")
    if (subLabel.isNullOrBlank()) {
        return buildAnnotatedString {
            append(cleanLabel)
            if (baseColor != null && cleanLabel.isNotEmpty()) {
                addStyle(SpanStyle(color = baseColor), 0, cleanLabel.length)
            }
        }
    }
    return buildAnnotatedString {
        append(cleanLabel)
        if (baseColor != null && cleanLabel.isNotEmpty()) {
            addStyle(SpanStyle(color = baseColor), 0, cleanLabel.length)
        }
        append(" ")
        val start = length
        append(subLabel)
        val subColor = subLabelColor?.let(::Color) ?: baseColor
        if (subColor != null) {
            addStyle(SpanStyle(color = subColor, fontWeight = FontWeight.Bold), start, length)
        }
    }
}

class BustPromptVisualTransformation(
    private val bustColor: Color = DreamColors.BustGreen,
    private val softBackground: Color = DreamColors.BustGreenSoft
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = buildHighlightedPrompt(
                text = text.text,
                bustColor = bustColor,
                softBackground = softBackground
            ),
            offsetMapping = OffsetMapping.Identity
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BustPromptVisualTransformation) return false
        return bustColor == other.bustColor && softBackground == other.softBackground
    }

    override fun hashCode(): Int = 31 * bustColor.hashCode() + softBackground.hashCode()
}
