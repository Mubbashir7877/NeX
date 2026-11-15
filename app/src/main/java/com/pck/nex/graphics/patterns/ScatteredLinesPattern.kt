
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object ScatteredLinesPattern : PatternRenderer {
    override val type = PatternType.SCATTERED_LINES

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val rnd = Random(background.seed)
            val a = background.a
            val b = background.b

            val lineLen = min(w, h) / 8f
            val sw = lineLen * 0.12f

            repeat(120) {
                val cx = rnd.nextFloat() * w
                val cy = rnd.nextFloat() * h
                val angle = rnd.nextFloat() * PI.toFloat()
                val dx = cos(angle) * lineLen / 2f
                val dy = sin(angle) * lineLen / 2f
                drawLine(b, Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), sw)
            }
        }
    }
}
