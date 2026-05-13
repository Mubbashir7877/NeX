
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object ArcsPattern:PatternRenderer{
override val type=PatternType.ARCS

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val center = Offset(w / 2f, h / 2f)
                val rStep = min(w, h) / 12f
                var r = rStep
                while (r < min(w, h)) {
                    drawCircle(
                        b.copy(alpha = 0.35f),
                        r,
                        center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f)
                    )
                    r += rStep
                }
            }


}
}
