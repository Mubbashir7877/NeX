
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object ConcentricCirclesPattern:PatternRenderer{
override val type=PatternType.CONCENTRIC_CIRCLES

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val s = min(w, h) / 7f            // cell size
                val arm = s * 0.38f               // half-length of cross arms
                val cap = s * 0.22f               // T cap half-width
                val sw = 4f

                var y = -s
                while (y < h + s) {
                    var x = -s
                    while (x < w + s) {
                        val cx = x + s * 0.5f
                        val cy = y + s * 0.5f

                        // Base cross
                        val left  = Offset(cx - arm, cy)
                        val right = Offset(cx + arm, cy)
                        val up    = Offset(cx, cy - arm)
                        val down  = Offset(cx, cy + arm)

                        drawLine(b, left, right, strokeWidth = sw)
                        drawLine(b, up, down, strokeWidth = sw)

                        // Alternate T-caps per cell to create a “cross-tee” rhythm
                        val parity = ((x / s).toInt() + (y / s).toInt()) and 1
                        if (parity == 0) {
                            // Top and Right get T-caps
                            val topA = Offset(up.x - cap, up.y)
                            val topB = Offset(up.x + cap, up.y)
                            drawLine(b, topA, topB, strokeWidth = sw)

                            val rightA = Offset(right.x, right.y - cap)
                            val rightB = Offset(right.x, right.y + cap)
                            drawLine(b, rightA, rightB, strokeWidth = sw)
                        } else {
                            // Bottom and Left get T-caps
                            val botA = Offset(down.x - cap, down.y)
                            val botB = Offset(down.x + cap, down.y)
                            drawLine(b, botA, botB, strokeWidth = sw)

                            val leftA = Offset(left.x, left.y - cap)
                            val leftB = Offset(left.x, left.y + cap)
                            drawLine(b, leftA, leftB, strokeWidth = sw)
                        }

                        x += s
                    }
                    y += s
                }
            }

}

}
