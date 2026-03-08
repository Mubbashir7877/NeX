
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.min
import kotlin.random.Random

object GridBlocksPattern:PatternRenderer{
override val type=PatternType.GRID_BLOCKS

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val cell = min(w, h) / 8f
                var y = 0f
                while (y < h) {
                    var x = 0f
                    while (x < w) {
                        if (rnd.nextFloat() > 0.55f) drawRect(b, topLeft = Offset(x, y), size = Size(cell, cell))
                        x += cell
                    }
                    y += cell
                }
            }


}
}
