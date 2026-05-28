
package com.pck.nex.graphics.patterns

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object HexagonGridPattern : PatternRenderer {
    override val type = PatternType.HEXAGON_GRID

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val r = min(w, h) / 7f
            val colStep = sqrt(3f) * r
            val rowStep = 1.5f * r
            val sw = r * 0.09f

            var row = 0
            var cy = 0f
            while (cy < h + r) {
                val xOffset = if (row % 2 == 1) colStep / 2f else 0f
                var cx = xOffset - colStep
                while (cx < w + colStep) {
                    val path = Path()
                    for (i in 0..5) {
                        val angle = (PI / 6.0 + i * PI / 3.0).toFloat()
                        val vx = cx + r * cos(angle)
                        val vy = cy + r * sin(angle)
                        if (i == 0) path.moveTo(vx, vy) else path.lineTo(vx, vy)
                    }
                    path.close()
                    drawPath(path, b, style = Stroke(width = sw))
                    cx += colStep
                }
                cy += rowStep
                row++
            }
        }
    }
}
