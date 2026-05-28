
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object PolkaVariedPattern : PatternRenderer {
    override val type = PatternType.POLKA_VARIED

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val rnd = Random(background.seed)
            val a = background.a
            val b = background.b

            val step = min(w, h) / 6f
            val maxR = step * 0.42f
            val minR = step * 0.10f

            var y = step / 2f
            while (y < h + step) {
                var x = step / 2f
                while (x < w + step) {
                    val r = minR + rnd.nextFloat() * (maxR - minR)
                    drawCircle(b, radius = r, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
    }
}
