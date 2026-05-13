package com.pck.nex.ui

import androidx.compose.ui.graphics.Color
import com.pck.nex.graphics.ContrastUtils

data class UiColors(
    val text: Color,
    val outline: Color,

    // Backgrounds for UI surfaces
    val panelFill: Color,
    val fieldFill: Color,
    val buttonFill: Color,

    val buttonText: Color
)

/**
 * Backwards-compatible solid-color version.
 */
fun uiColorsForBase(base: Color): UiColors {
    return uiColorsForBase(base, base)
}

/**
 * Dual-color aware version.
 *
 * Chooses black or white text based on the WORST contrast across both
 * background colors, then strengthens translucent surfaces when the
 * contrast margin is weaker.
 */
fun uiColorsForBase(baseA: Color, baseB: Color): UiColors {
    val (text, score) = ContrastUtils.bestTextOnDualWithScore(baseA, baseB)

    val panelAlpha: Float
    val fieldAlpha: Float
    val buttonAlpha: Float

    when {
        score >= 7.0 -> {
            panelAlpha = 0.24f
            fieldAlpha = 0.30f
            buttonAlpha = 0.38f
        }
        score >= 4.5 -> {
            panelAlpha = 0.30f
            fieldAlpha = 0.38f
            buttonAlpha = 0.48f
        }
        else -> {
            panelAlpha = 0.38f
            fieldAlpha = 0.48f
            buttonAlpha = 0.60f
        }
    }

    return UiColors(
        text = text,
        outline = text,
        panelFill = text.copy(alpha = panelAlpha),
        fieldFill = text.copy(alpha = fieldAlpha),
        buttonFill = text.copy(alpha = buttonAlpha),
        buttonText = text
    )
}