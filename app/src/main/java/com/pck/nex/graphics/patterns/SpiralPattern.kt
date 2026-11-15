
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object SpiralPattern : PatternRenderer {
    override val type = PatternType.SPIRAL

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val cx = w / 2f
            val cy = h / 2f
            val maxR = hypot(w.toDouble(), h.toDouble()).toFloat() * 0.55f
            val gap = min(w, h) / 36f
            val dotR = gap * 0.24f
            val step = 0.18f

            var theta = 0f
            while (true) {
                val r = gap * theta / (2f * PI.toFloat())
                if (r > maxR) break
                drawCircle(b, radius = dotR, center = Offset(cx + r * cos(theta), cy + r * sin(theta)))
                theta += step
            }
        }
    }
}
