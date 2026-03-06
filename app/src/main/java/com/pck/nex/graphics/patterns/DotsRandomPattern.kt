
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object DotsRandomPattern:PatternRenderer{
override val type=PatternType.DOTS_RANDOM

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                repeat(120) {
                    val x = rnd.nextFloat() * w
                    val y = rnd.nextFloat() * h
                    val r = (min(w, h) / 90f) + rnd.nextFloat() * (min(w, h) / 70f)
                    drawCircle(b, r, center = Offset(x, y))
                }
            }


}
}
