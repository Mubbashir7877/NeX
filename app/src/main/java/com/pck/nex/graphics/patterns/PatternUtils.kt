package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

fun stripe(
    scope: DrawScope,
    step: Float,
    angleRad: Float,
    thick: Float,
    color: androidx.compose.ui.graphics.Color
) {
    with(scope) {

        val w = size.width
        val h = size.height

        val diag = hypot(w.toDouble(), h.toDouble()).toFloat()
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)

        var t = -diag

        while (t < diag * 2f) {

            val x0 = t * cosA
            val y0 = t * sinA

            drawLine(
                color = color,
                start = Offset(x0, y0),
                end = Offset(
                    x0 + diag * cosA - diag * sinA,
                    y0 + diag * sinA + diag * cosA
                ),
                strokeWidth = thick
            )

            t += step
        }
    }
}