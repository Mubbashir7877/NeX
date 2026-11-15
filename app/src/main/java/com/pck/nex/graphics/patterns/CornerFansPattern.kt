
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object CornerFansPattern : PatternRenderer {
    override val type = PatternType.CORNER_FANS

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val step = min(w, h) / 8f
            val sw = step * 0.08f
            val maxR = hypot(w.toDouble(), h.toDouble()).toFloat()

            // (cornerX, cornerY, startAngle, sweepAngle)
            val corners = listOf(
                Offset(0f, 0f)  to Pair(0f,   90f),
                Offset(w,  0f)  to Pair(90f,  90f),
                Offset(0f, h)   to Pair(270f, 90f),
                Offset(w,  h)   to Pair(180f, 90f)
            )

            var r = step
            while (r < maxR) {
                for ((corner, angles) in corners) {
                    drawArc(
                        color = b,
                        startAngle = angles.first,
                        sweepAngle = angles.second,
                        useCenter = false,
                        topLeft = Offset(corner.x - r, corner.y - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = sw)
                    )
                }
                r += step
            }
        }
    }
}
