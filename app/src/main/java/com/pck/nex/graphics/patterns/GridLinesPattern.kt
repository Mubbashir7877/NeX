
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object GridLinesPattern:PatternRenderer{
override val type=PatternType.GRID_LINES

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b


                val step = min(w, h) / 10f
                var x = 0f
                while (x < w) {
                    drawLine(b, Offset(x, 0f), Offset(x, h), 3f)
                    x += step
                }
                var y = 0f
                while (y < h) {
                    drawLine(b, Offset(0f, y), Offset(w, y), 3f)
                    y += step
                }
            }

}
}
