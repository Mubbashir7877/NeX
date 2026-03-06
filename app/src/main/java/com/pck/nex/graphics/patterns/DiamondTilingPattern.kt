
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object DiamondTilingPattern:PatternRenderer{
override val type=PatternType.DIAMOND_TILING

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
                        val cx = x
                        val cy = y
                        drawLine(b, Offset(cx, cy - s / 2f), Offset(cx + s / 2f, cy), 5f)
                        drawLine(b, Offset(cx + s / 2f, cy), Offset(cx, cy + s / 2f), 5f)
                        drawLine(b, Offset(cx, cy + s / 2f), Offset(cx - s / 2f, cy), 5f)
                        drawLine(b, Offset(cx - s / 2f, cy), Offset(cx, cy - s / 2f), 5f)
                        x += s
                    }
                    y += s
                }
            }


}
}
