
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object LowpolyLitePattern:PatternRenderer{
override val type=PatternType.LOWPOLY_LITE

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val step = min(w, h) / 6f
                var y = 0f
                while (y < h + step) {
                    var x = 0f
                    while (x < w + step) {
                        val x2 = x + step
                        val y2 = y + step
                        val mid = Offset(
                            x + step / 2f + rnd.nextFloat() * 30f,
                            y + step / 2f + rnd.nextFloat() * 30f
                        )
                        drawLine(b, Offset(x, y), mid, 4f)
                        drawLine(b, mid, Offset(x2, y), 4f)
                        drawLine(b, mid, Offset(x, y2), 4f)
                        drawLine(b, mid, Offset(x2, y2), 4f)
                        x += step
                    }
                    y += step
                }
            }
        }


}

