
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.random.Random

object HStripesPattern:PatternRenderer{
override val type=PatternType.H_STRIPES

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val step = h / 7f
                val thick = h / 38f
                var y = 0f
                while (y < h) {
                    drawRect(b, topLeft = Offset(0f, y), size = Size(w, thick))
                    y += step
                }
            }


}
}
