
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

object SunburstPattern:PatternRenderer{
override val type=PatternType.SUNBURST

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val center = Offset(w / 2f, h / 2f)
                val rays = 40
                val len = hypot(w.toDouble(), h.toDouble()).toFloat()
                for (i in 0 until rays) {
                    val ang = (i.toFloat() / rays) * 2f * PI.toFloat()
                    val end = Offset(center.x + cos(ang) * len, center.y + sin(ang) * len)
                    drawLine(b.copy(alpha = 0.6f), center, end, strokeWidth = 6f)
                }
            }


}
}
