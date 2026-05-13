
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object WavesPattern:PatternRenderer{
override val type=PatternType.WAVES

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val step = w / 12f
                val amp = min(w, h) / 16f
                var y = amp
                while (y < h) {
                    var x = 0f
                    while (x < w) {
                        val y2 = y + sin((x / step) * 2f * PI.toFloat()) * amp
                        drawCircle(b, radius = 3.2f, center = Offset(x, y2))
                        x += 6f
                    }
                    y += amp * 1.4f
                }
            }


}
}
