
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object RingsOffcenterPattern:PatternRenderer{
override val type=PatternType.RINGS_OFFCENTER

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                val cx = w * 0.5f
                val cy = h * 0.5f
                val rMax = min(w, h) * 0.95f

                val arms = 15                 // number of spiral blades
                val steps = 80                // radial resolution
                val sw = 9f

                var ad = 0
                while (ad < arms) {
                    val baseAngle = (ad.toFloat() / arms) * (Math.PI * 2).toFloat()

                    var i = 0
                    while (i < steps) {
                        val t0 = i.toFloat() / steps
                        val t1 = (i + 1).toFloat() / steps

                        val r0 = t0 * rMax
                        val r1 = t1 * rMax

                        // Spiral twist increases with radius
                        val ang0 = baseAngle + t0 * 1.8f
                        val ang1 = baseAngle + t1 * 1.8f

                        val p0 = Offset(
                            cx + cos(ang0) * r0,
                            cy + sin(ang0) * r0
                        )

                        val p1 = Offset(
                            cx + cos(ang1) * r1,
                            cy + sin(ang1) * r1
                        )

                        drawLine(b, p0, p1, strokeWidth = sw)

                        i++
                    }
                    ad++
                }
            }

}
}

