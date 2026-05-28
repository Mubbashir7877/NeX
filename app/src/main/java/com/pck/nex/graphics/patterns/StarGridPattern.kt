
package com.pck.nex.graphics.patterns

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object StarGridPattern : PatternRenderer {
    override val type = PatternType.STAR_GRID

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val step = min(w, h) / 5f
            val outerR = step * 0.38f
            val innerR = outerR * 0.40f
            val sw = outerR * 0.10f

            var cy = step / 2f
            while (cy < h + step) {
                var cx = step / 2f
                while (cx < w + step) {
                    val path = Path()
                    for (i in 0..9) {
                        val angle = (-PI / 2.0 + i * PI / 5.0).toFloat()
                        val r = if (i % 2 == 0) outerR else innerR
                        val vx = cx + r * cos(angle)
                        val vy = cy + r * sin(angle)
                        if (i == 0) path.moveTo(vx, vy) else path.lineTo(vx, vy)
                    }
                    path.close()
                    drawPath(path, b, style = Stroke(width = sw))
                    cx += step
                }
                cy += step
            }
        }
    }
}
