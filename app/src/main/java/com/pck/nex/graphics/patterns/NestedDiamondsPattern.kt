
package com.pck.nex.graphics.patterns

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object NestedDiamondsPattern : PatternRenderer {
    override val type = PatternType.NESTED_DIAMONDS

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val cx = w / 2f
            val cy = h / 2f
            val maxR = hypot(w.toDouble(), h.toDouble()).toFloat() / 2f + min(w, h) * 0.1f
            val step = min(w, h) / 9f
            val sw = step * 0.07f

            var r = step
            while (r < maxR) {
                val path = Path()
                path.moveTo(cx,      cy - r)
                path.lineTo(cx + r,  cy)
                path.lineTo(cx,      cy + r)
                path.lineTo(cx - r,  cy)
                path.close()
                drawPath(path, b, style = Stroke(width = sw))
                r += step
            }
        }
    }
}
