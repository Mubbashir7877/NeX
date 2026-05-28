
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object CircuitTracesPattern : PatternRenderer {
    override val type = PatternType.CIRCUIT_TRACES

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val rnd = Random(background.seed)
            val a = background.a
            val b = background.b

            val grid = min(w, h) / 7f
            val sw = grid * 0.12f
            val dotR = sw * 1.4f

            val cols = (w / grid).toInt() + 1
            val rows = (h / grid).toInt() + 1

            repeat(40) {
                val x1 = rnd.nextInt(0, cols) * grid
                val y1 = rnd.nextInt(0, rows) * grid
                val len1 = grid * rnd.nextInt(1, 3)
                val len2 = grid * rnd.nextInt(1, 3)
                val x2 = if (rnd.nextBoolean()) x1 + len1 else x1 - len1
                val y3 = if (rnd.nextBoolean()) y1 + len2 else y1 - len2

                drawLine(b, Offset(x1, y1), Offset(x2, y1), sw)
                drawLine(b, Offset(x2, y1), Offset(x2, y3), sw)
                drawCircle(b, radius = dotR, center = Offset(x1, y1))
                drawCircle(b, radius = dotR, center = Offset(x2, y3))
            }
        }
    }
}
