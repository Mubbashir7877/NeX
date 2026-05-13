
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object QuadsRandomPattern:PatternRenderer{
override val type=PatternType.QUADS_RANDOM

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val s = min(w, h) / 7f          // spacing
                val arm = s * 0.58f             // arm length
                val sw = 4f

                val dx = s * 0.5f
                val dy = s * 0.866f             // sqrt(3)/2 * s

                var row = -2
                while (row * dy < h + s) {
                    val y = row * dy
                    val offsetX = if (row % 2 == 0) 0f else dx

                    var col = -2
                    while (col * s < w + s) {
                        val x = col * s + offsetX

                        val cx = x
                        val cy = y

                        // Three arms at 120 degrees (hex grid)
                        val p0 = Offset(cx, cy)
                        val p1 = Offset(cx + arm, cy)
                        val p2 = Offset(cx - arm * 0.5f, cy - arm * 0.866f)
                        val p3 = Offset(cx - arm * 0.5f, cy + arm * 0.866f)

                        drawLine(b, p0, p1, sw)
                        drawLine(b, p0, p2, sw)
                        drawLine(b, p0, p3, sw)

                        col++
                    }
                    row++
                }
            }

}

}
