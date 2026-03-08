
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.random.Random

object VStripesPattern:PatternRenderer{
override val type=PatternType.V_STRIPES

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val step = w / 10f
                val thick = w / 28f
                var x = 0f
                while (x < w) {
                    drawRect(b, topLeft = Offset(x, 0f), size = Size(thick, h))
                    x += step
                }
            }


}
}
