
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object TriTilingPattern:PatternRenderer{
override val type=PatternType.TRI_TILING

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val s = min(w, h) / 8f
                var y = 0f
                while (y < h + s) {
                    var x = 0f
                    while (x < w + s) {
                        val up = ((x / s).toInt() + (y / s).toInt()) % 2 == 0
                        val p1 = Offset(x, y)
                        val p2 = Offset(x + s, y)
                        val p3 = if (up) Offset(x + s / 2f, y - s) else Offset(x + s / 2f, y + s)
                        drawLine(b, p1, p2, strokeWidth = 4f)
                        drawLine(b, p2, p3, strokeWidth = 4f)
                        drawLine(b, p3, p1, strokeWidth = 4f)
                        x += s
                    }
                    y += s
                }
            }


}
}
